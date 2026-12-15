package io.canvasmc.canvas.util;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The targets that at least one viewer holds away from its default visibility, so that only the removal of a
 * recorded target has to walk the online players to drop every viewer's entry for it.
 *
 * @implNote Static part of the upstream {@code ViewerVisibility} of MagnoliaLLC/Canvas (2af72072), which 26.1.2
 *     does not carry; the registry is recorded from {@code CraftPlayer} when a viewer first holds a target away
 *     from its default, and consumed when an entity leaves the world.
 */
public final class ViewerVisibility {
    private static final Set<UUID> HELD = ConcurrentHashMap.newKeySet();

    private ViewerVisibility() {
    }

    /**
     * Records that a viewer holds the target away from its default
     *
     * @param target
     *     the target's id
     */
    public static void hold(final UUID target) {
        HELD.add(target);
    }

    /**
     * Forgets the target as it leaves the world
     *
     * @param target
     *     the target's id
     *
     * @return {@code true} if a viewer may still hold the target, so every viewer's entry for it has to be dropped,
     *     {@code false} if no viewer holds it
     */
    public static boolean release(final UUID target) {
        return HELD.remove(target);
    }
}