package io.canvasmc.canvas.util.ticket;

import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Holder of a ticket, which provides utilities for submitting actions to the holder object.
 *
 * @param <T>
 *     the ticket type, must be a record
 */
public class TicketHolder<T extends Record> {
    private volatile T ticket;
    private boolean closed;

    /**
     * Fetches the current ticket
     *
     * @return the active ticket
     */
    @Nullable
    public T get() {
        return this.ticket;
    }

    /**
     * Fetches and clears the current ticket
     *
     * @return the active ticket
     */
    @Nullable
    public T pop() {
        synchronized (this) {
            final T ticket = this.ticket;
            this.ticket = null;
            return ticket;
        }
    }

    /**
     * Fetches and clears the current ticket if present, throws otherwise
     *
     * @return the active ticket
     *
     * @throws IllegalStateException
     *     if not present
     */
    @NonNull
    public T popOrThrow() {
        T popped = pop();
        if (popped == null) throw new IllegalStateException("Not propagated");
        return popped;
    }

    /**
     * Consumes the active ticket if contained, removing the current ticket and processing it with the
     * {@link Consumer<T>} provided
     *
     * @param ifContained
     *     the consumer
     */
    public void consumeIfPresent(final @NonNull Consumer<T> ifContained) {
        // fetch and remove, if not null consume ticket
        final T popped = pop();
        if (popped != null) {
            ifContained.accept(popped);
        }
    }

    /**
     * Returns if there is an active ticket currently
     *
     * @return if a ticket is present
     */
    public boolean isPresent() {
        return this.ticket != null;
    }

    /**
     * Pushes a ticket object to the holder
     *
     * @param ticket
     *     the new ticket
     *
     * @throws IllegalStateException
     *     when a ticket is already present
     */
    public void propagate(T ticket) {
        synchronized (this) {
            if (this.ticket != null) {
                throw new IllegalStateException("Ticket already propagated");
            }
            this.ticket = ticket;
        }
    }

    /**
     * Pushes a ticket object to the holder, combining it with the ticket already present
     *
     * @param ticket
     *     the new ticket
     * @param combine
     *     merges the present ticket with the new one
     *
     * @return false when the holder is closed and did not take the ticket
     */
    public boolean propagate(final T ticket, final BinaryOperator<T> combine) {
        synchronized (this) {
            if (this.closed) return false;
            this.ticket = this.ticket == null ? ticket : combine.apply(this.ticket, ticket);
            return true;
        }
    }

    /**
     * Fetches and clears the current ticket, and refuses every ticket pushed after
     *
     * @return the active ticket
     */
    @Nullable
    public T close() {
        synchronized (this) {
            this.closed = true;
            final T ticket = this.ticket;
            this.ticket = null;
            return ticket;
        }
    }

    /**
     * Fetches the current ticket if present, throws otherwise
     *
     * @return the active ticket
     *
     * @throws IllegalStateException
     *     if not present
     */
    @NonNull
    public T getOrThrow() {
        T popped = get();
        if (popped == null) throw new IllegalStateException("Not propagated");
        return popped;
    }
}
