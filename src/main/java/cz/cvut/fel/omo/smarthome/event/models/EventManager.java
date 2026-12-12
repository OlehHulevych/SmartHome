package cz.cvut.fel.omo.smarthome.event.models;

import cz.cvut.fel.omo.smarthome.event.handlers.EventHandler;
import cz.cvut.fel.omo.smarthome.event.interfaces.Observer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.PriorityQueue;

/**
 * The single entry point for all events. Sensors, devices and inhabitants publish their
 * events here; once per tick the pending events are sent, most urgent first, through the
 * chain of handlers and kept in the event log.
 */
public class EventManager implements Observer {

    private final PriorityQueue<Event> pendingEvents = new PriorityQueue<>();
    private final List<Event> eventLog = new ArrayList<>();
    private EventHandler handlerChain;
    private int currentTick;

    /**
     * Queues an event until the next dispatch.
     *
     * @param e the event to publish
     */
    public void publish(Event e) {
        pendingEvents.add(Objects.requireNonNull(e, "e"));
    }

    /**
     * Receives an event from a subject this manager observes and publishes it.
     *
     * @param e the event to publish
     */
    @Override
    public void update(Event e) {
        publish(e);
    }

    /**
     * Sends all pending events, most urgent first, to the handler chain and adds them to
     * the event log. Events published while dispatching wait for the next dispatch.
     * An event that nobody handles is only logged.
     */
    public void dispatchPending() {
        List<Event> batch = new ArrayList<>(pendingEvents.size());
        while (!pendingEvents.isEmpty()) {
            batch.add(pendingEvents.poll());
        }
        for (Event e : batch) {
            eventLog.add(e);
            if (handlerChain != null) {
                handlerChain.handle(e);
            }
        }
    }

    /**
     * Sets the first handler of the chain that processes the events.
     *
     * @param handlerChain the first handler of the chain
     */
    public void setHandlerChain(EventHandler handlerChain) {
        this.handlerChain = handlerChain;
    }

    /**
     * Returns all events that have been dispatched so far, in the order of dispatch.
     *
     * @return an unmodifiable view of the event log
     */
    public List<Event> getEventLog() {
        return Collections.unmodifiableList(eventLog);
    }

    /**
     * Returns the number of published events that wait for the next dispatch.
     *
     * @return the number of pending events
     */
    public int getPendingCount() {
        return pendingEvents.size();
    }

    /**
     * Returns the current simulation tick, which events use as their creation time.
     *
     * @return the current tick
     */
    public int getCurrentTick() {
        return currentTick;
    }

    /**
     * Sets the current simulation tick. The simulation engine calls this every tick.
     *
     * @param currentTick the current tick
     */
    public void setCurrentTick(int currentTick) {
        this.currentTick = currentTick;
    }
}
