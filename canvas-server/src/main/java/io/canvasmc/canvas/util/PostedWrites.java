/*
 * Copyright (c) 2026 Canvas contributors
 *
 * This file is part of Canvas.
 *
 * Canvas is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Canvas is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with Canvas.  If not, see <https://www.gnu.org/licenses/>.
 *
 * Adapted from MagnoliaLLC/Canvas commit 86647915
 * ("Keep a connection's packets in order when its queue drains on the event loop"),
 * licensed under GPL-3.0.
 */

package io.canvasmc.canvas.util;

import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The tasks a connection posted to its event loop that haven't finished. A queue drained on the event loop writes
 * straight to the channel, while one drained from a tick thread posts its writes to the event loop, so a write made on
 * the event loop while a posted one still waits would reach the wire ahead of it. A drain on the event loop writes
 * inline only while this is empty, and otherwise posts behind the waiting tasks, as does a close.
 *
 * @implNote A task counts from before it is handed over until it has run, the running one included. A post orders only
 *     against the posts that returned before it, so the caller makes each post and its check of {@link #isEmpty()}
 *     under the same lock.
 */
public final class PostedWrites {
    private final AtomicInteger pending = new AtomicInteger();

    /**
     * Gets if every posted task has finished
     *
     * @return {@code true} if no posted task is waiting or running, {@code false} otherwise
     */
    public boolean isEmpty() {
        return this.pending.get() == 0;
    }

    /**
     * Posts the task through the executor, counted until it has run
     *
     * @param executor
     *     the event loop, or a way to post to it
     * @param task
     *     the task
     *
     * @throws RejectedExecutionException
     *     if the executor rejects the task, which then doesn't count
     */
    public void post(final Executor executor, final Runnable task) {
        this.pending.getAndIncrement();
        try {
            executor.execute(() -> {
                try {
                    task.run();
                } finally {
                    this.pending.getAndDecrement();
                }
            });
        } catch (final RejectedExecutionException exception) {
            this.pending.getAndDecrement();
            throw exception;
        }
    }
}
