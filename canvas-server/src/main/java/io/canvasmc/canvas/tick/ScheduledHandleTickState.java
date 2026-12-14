package io.canvasmc.canvas.tick;

import io.canvasmc.canvas.GlobalConfiguration;
import io.papermc.paper.threadedregions.RegionizedServer;
import io.papermc.paper.threadedregions.TickRegionScheduler;
import io.papermc.paper.threadedregions.TickRegions;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.network.protocol.game.ClientboundTickingStatePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.NonNull;

// Note: if anything is Long.MIN_VALUE, it isn't set
public final class ScheduledHandleTickState {
    public static final long UNSET = Long.MIN_VALUE;

    // this ensures we process actions in a synchronized manner that means we can
    // ensure the state stays consistent throughout the tick
    private final ConcurrentLinkedQueue<Action> actionQueue = new ConcurrentLinkedQueue<>();
    final TickRegionScheduler.RegionScheduleHandle scheduleHandle;

    private long tickCountToSprintTo = UNSET;
    private long startSprintNanos = UNSET;
    private long lastTickTimeEndNanos = UNSET;

    private boolean runsGameElements = true;

    // set once this state is retired, actions posted to it are then handed to the states replacing it
    private volatile List<ScheduledHandleTickState> successors;
    private final AtomicInteger forwarding = new AtomicInteger();

    public ScheduledHandleTickState(TickRegionScheduler.RegionScheduleHandle scheduleHandle) {
        this.scheduleHandle = scheduleHandle;
    }

    public static void sendStateToAllPlayers() {
        for (final ServerPlayer serverPlayer : MinecraftServer.getServer().getPlayerList().players) {
            serverPlayer.getBukkitEntity().taskScheduler.scheduleOrExecute((ServerPlayer entityPlayer) -> {
                entityPlayer.level().getCurrentWorldData().regionData.getRegionSchedulingHandle().getTickManager().sendStateToPlayer(entityPlayer);
            });
        }
    }

    public boolean doesRunGameElements() {
        return runsGameElements;
    }

    public boolean isEntityFrozen(Entity entity) {
        return !doesRunGameElements() && !(entity instanceof Player) && entity.countPlayerPassengers() <= 0;
    }

    public boolean isSprinting() {
        return tickCountToSprintTo != UNSET;
    }

    public long tickStart(long nanos) {
        // process all actions first
        processAllActions();

        // check if overloaded
        if (lastTickTimeEndNanos != UNSET && lastTickTimeEndNanos + TickRegionScheduler.getTimeBetweenTicks() + (GlobalConfiguration.getInstance().regionScheduler.overloadedLogMillis * 1_000_000L) <= nanos) {
            // missed deadline to be considered "overloaded"
            double seconds = (nanos - (lastTickTimeEndNanos + TickRegionScheduler.getTimeBetweenTicks())) / 1_000_000_000.0;
            String formatted = String.format("%.2f", seconds);
            if (scheduleHandle instanceof RegionizedServer.GlobalTickTickHandle) {
                TickRegionScheduler.LOGGER.warn("Global tick missed deadline by {}s! Is the scheduler overloaded?", formatted);
            }
            else if (scheduleHandle instanceof TickRegions.ConcreteRegionTickHandle regionTickHandle)
                TickRegionScheduler.LOGGER.warn("Region surrounding {} in level \"{}\" missed deadline by {}s! Is the scheduler overloaded?",
                    regionTickHandle.region.region.getCenterChunk(), regionTickHandle.region.world.dimension().identifier().getPath(), formatted);
        }

        return tickSprint();
    }

    public static void carry(final ScheduledHandleTickState from, final List<ScheduledHandleTickState> into) {
        for (final ScheduledHandleTickState state : into) {
            if (!from.runsGameElements) state.postAction(new Action.Pause());
            if (from.isSprinting()) state.postAction(new Action.ExtendSprint(from.tickCountToSprintTo - from.scheduleHandle.getCurrentTick()));
        }
        from.successors = into;
        from.forwardActions();
    }

    public void postAction(@NonNull Action action) {
        actionQueue.add(action);
        if (successors != null) forwardActions();
    }

    private void forwardActions() {
        // one thread forwards at a time, so actions reach the successors in the order they were posted
        if (forwarding.getAndIncrement() != 0) return;
        do {
            Action action;
            while ((action = actionQueue.poll()) != null) {
                for (final ScheduledHandleTickState successor : successors) successor.postAction(action);
            }
        } while (forwarding.decrementAndGet() != 0);
    }

    public void tickEnd(long nanos) {
        lastTickTimeEndNanos = nanos;
    }

    public void sendStateToPlayer(@NonNull ServerPlayer player) {
        player.connection.send(new ClientboundTickingStatePacket(TickRegionScheduler.getTickRate(), !runsGameElements));
    }

    private void processAllActions() {
        boolean processed = false;
        Action action;
        while ((action = actionQueue.poll()) != null) {
            action.apply(this);
            processed = true;
        }
        // if we processed updates, send the new updates to the client
        if (processed) {
            sendStateToAllPlayers();
        }
    }

    private void pause() {
        runsGameElements = false;
    }

    private void play() {
        runsGameElements = true;
    }

    private void extendSprinting(final long howLongInTicks) {
        if (howLongInTicks <= 0) return;
        if (tickCountToSprintTo == UNSET) {
            startSprinting(howLongInTicks);
            return;
        }
        tickCountToSprintTo = Math.max(tickCountToSprintTo, scheduleHandle.getCurrentTick() + howLongInTicks);
    }

    private void startSprinting(long howLongInTicks) {
        if (howLongInTicks <= 0) {
            // not executing any sprint time, expired
            return;
        }
        tickCountToSprintTo = scheduleHandle.getCurrentTick() + howLongInTicks;
        startSprintNanos = System.nanoTime();
    }

    private void forceStopSprinting() {
        if (tickCountToSprintTo == UNSET) return;
        // if we aren't currently sprinting, we set the target to the current tick
        // and then tick to clear the state
        tickCountToSprintTo = scheduleHandle.getCurrentTick();
        tickSprint();
    }

    private long tickSprint() {
        if (tickCountToSprintTo != UNSET) {
            if (scheduleHandle.getCurrentTick() >= tickCountToSprintTo) {
                // we passed the sprint deadline, clear sprint state
                tickCountToSprintTo = UNSET;
                TickRegionScheduler.LOGGER.info("Schedule handle {} finished tick sprint in {}ms",
                    getString(),
                    TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startSprintNanos)
                );
                startSprintNanos = UNSET;
            }
            // we return 1L instead of 0L like Vanilla because this is used for division
            // later, and we can't divide by 0
            return 1L;
        }
        return TickRegionScheduler.getTimeBetweenTicks();
    }

    private @NonNull String getString() {
        return scheduleHandle instanceof RegionizedServer.GlobalTickTickHandle ? "Global tick" : "Region around " + scheduleHandle.region.region.getCenterChunk();
    }

    @Override
    public String toString() {
        return "ScheduledHandleTickState{" +
            "tickCountToSprintTo=" + tickCountToSprintTo +
            ", startSprintNanos=" + startSprintNanos +
            ", scheduleHandle=" + getString() +
            "}";
    }

    public interface Action {
        void apply(ScheduledHandleTickState state);

        record StartSprinting(long howLongInTicks) implements Action {
            @Override
            public void apply(final @NonNull ScheduledHandleTickState state) {
                state.startSprinting(howLongInTicks);
            }
        }

        record ExtendSprint(long howLongInTicks) implements Action {
            @Override
            public void apply(final ScheduledHandleTickState state) {
                state.extendSprinting(howLongInTicks);
            }
        }

        class StopSprinting implements Action {
            @Override
            public void apply(final @NonNull ScheduledHandleTickState state) {
                state.forceStopSprinting();
            }
        }

        class Pause implements Action {
            @Override
            public void apply(final @NonNull ScheduledHandleTickState state) {
                state.pause();
            }
        }

        class Play implements Action {
            @Override
            public void apply(final @NonNull ScheduledHandleTickState state) {
                state.play();
            }
        }
    }
}
