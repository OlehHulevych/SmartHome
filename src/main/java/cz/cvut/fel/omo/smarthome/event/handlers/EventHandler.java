package cz.cvut.fel.omo.smarthome.event.handlers;

import cz.cvut.fel.omo.smarthome.event.models.Event;

/**
 * One link of the chain of responsibility that processes events. A handler either
 * processes the event or passes it on to the next handler.
 */
public abstract class EventHandler {

    private EventHandler next;

    /**
     * Sets the handler that receives the events this handler cannot process.
     *
     * @param h the next handler in the chain
     * @return {@code h}, so that calls can be chained
     */
    public EventHandler setNext(EventHandler h) {
        next = h;
        return h;
    }

    /**
     * Processes the event if this handler can, otherwise passes it on.
     *
     * @param e the event to handle
     * @return {@code true} if some handler in the chain processed the event
     */
    public boolean handle(Event e) {
        if (canHandle(e)) {
            process(e);
            return true;
        }
        return next != null && next.handle(e);
    }

    /**
     * Tells whether this handler is responsible for the event.
     *
     * @param e the event to check
     * @return {@code true} if this handler should process {@code e}
     */
    protected abstract boolean canHandle(Event e);

    /**
     * Processes an event this handler is responsible for.
     *
     * @param e the event to process
     */
    protected abstract void process(Event e);
}
