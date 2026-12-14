package io.canvasmc.canvas.util.ticket;

import java.util.function.Consumer;

public record SaveAllTicket(Runnable callback, Consumer<Throwable> exceptionPropagator, boolean flush) {
    /**
     * Combines this ticket with another into one that runs both
     *
     * @param other
     *     the other ticket
     *
     * @return the combined ticket
     */
    public SaveAllTicket and(final SaveAllTicket other) {
        return new SaveAllTicket(() -> {
            try {
                this.callback.run();
            } finally {
                other.callback.run();
            }
        }, (thrown) -> {
            try {
                this.exceptionPropagator.accept(thrown);
            } finally {
                other.exceptionPropagator.accept(thrown);
            }
        }, this.flush || other.flush);
    }
}
