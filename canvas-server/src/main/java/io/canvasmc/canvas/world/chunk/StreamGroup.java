package io.canvasmc.canvas.world.chunk;

import ca.spottedleaf.concurrentutil.executor.thread.BalancedPrioritisedThreadPool;

/**
 * A group of {@link ChunkSystemExecutor} queues that share a single priority-ordered task stream, allowing tasks from
 * multiple queues to be executed in priority order by a thread pool.
 *
 * @author dueris
 */
public interface StreamGroup {

    /**
     * Creates and registers a new {@link ChunkSystemExecutor} queue in this group.
     * <p>
     * The queue is always a {@link BalancedPrioritisedThreadPool.OrderedStreamGroup.Queue} so that the
     * {@link ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler} executor fields keep their
     * upstream type, which plugins may access directly.
     *
     * @return the new executor.
     */
    BalancedPrioritisedThreadPool.OrderedStreamGroup.Queue createExecutor();
}
