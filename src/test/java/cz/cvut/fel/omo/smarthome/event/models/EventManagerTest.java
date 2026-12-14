package cz.cvut.fel.omo.smarthome.event.models;

import cz.cvut.fel.omo.smarthome.event.enums.EventPriority;
import cz.cvut.fel.omo.smarthome.event.enums.EventType;
import cz.cvut.fel.omo.smarthome.event.handlers.EventHandler;
import cz.cvut.fel.omo.smarthome.event.interfaces.EventSource;
import cz.cvut.fel.omo.smarthome.house.Room;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EventManagerTest {

    private static final EventSource SOURCE = new EventSource() {
        @Override
        public String getSourceName() {
            return "test";
        }

        @Override
        public Room getLocation() {
            return null;
        }
    };

    private final EventManager manager = new EventManager();
    private final List<Event> handled = new ArrayList<>();

    private static Event event(EventPriority priority, int tick) {
        return new Event(EventType.BABY_CRY, priority, SOURCE, null, null, tick);
    }

    private EventHandler recordingHandler() {
        return new EventHandler() {
            @Override
            protected boolean canHandle(Event e) {
                return true;
            }

            @Override
            protected void process(Event e) {
                handled.add(e);
            }
        };
    }

    @Test
    void publishedEventWaitsUntilDispatch() {
        manager.setHandlerChain(recordingHandler());
        manager.publish(event(EventPriority.NORMAL, 0));
        assertEquals(1, manager.getPendingCount());
        assertTrue(handled.isEmpty());
        assertTrue(manager.getEventLog().isEmpty());
    }

    @Test
    void updatePublishesTheEvent() {
        manager.update(event(EventPriority.NORMAL, 0));
        assertEquals(1, manager.getPendingCount());
    }

    @Test
    void dispatchSendsMostUrgentEventFirstThenOldest() {
        Event low = event(EventPriority.LOW, 0);
        Event criticalNew = event(EventPriority.CRITICAL, 5);
        Event criticalOld = event(EventPriority.CRITICAL, 2);
        manager.setHandlerChain(recordingHandler());
        manager.publish(low);
        manager.publish(criticalNew);
        manager.publish(criticalOld);

        manager.dispatchPending();

        assertEquals(List.of(criticalOld, criticalNew, low), handled);
        assertEquals(List.of(criticalOld, criticalNew, low), manager.getEventLog());
        assertEquals(0, manager.getPendingCount());
    }

    @Test
    void unhandledEventIsOnlyLogged() {
        Event e = event(EventPriority.NORMAL, 0);
        manager.setHandlerChain(new EventHandler() {
            @Override
            protected boolean canHandle(Event e) {
                return false;
            }

            @Override
            protected void process(Event e) {
                fail("must not be processed");
            }
        });
        manager.publish(e);
        manager.dispatchPending();
        assertEquals(List.of(e), manager.getEventLog());
    }

    @Test
    void eventsAreLoggedEvenWithoutHandlerChain() {
        Event e = event(EventPriority.NORMAL, 0);
        manager.publish(e);
        manager.dispatchPending();
        assertEquals(List.of(e), manager.getEventLog());
    }

    @Test
    void eventPublishedDuringDispatchWaitsForTheNextDispatch() {
        Event followUp = event(EventPriority.CRITICAL, 1);
        manager.setHandlerChain(new EventHandler() {
            @Override
            protected boolean canHandle(Event e) {
                return true;
            }

            @Override
            protected void process(Event e) {
                if (e != followUp) {
                    manager.publish(followUp);
                }
            }
        });
        manager.publish(event(EventPriority.LOW, 0));

        manager.dispatchPending();
        assertEquals(1, manager.getEventLog().size());
        assertEquals(1, manager.getPendingCount());

        manager.dispatchPending();
        assertEquals(2, manager.getEventLog().size());
    }

    @Test
    void dispatchWithNothingPendingDoesNothing() {
        assertDoesNotThrow(manager::dispatchPending);
        assertTrue(manager.getEventLog().isEmpty());
    }

    @Test
    void eventLogCannotBeModifiedFromOutside() {
        assertThrows(UnsupportedOperationException.class, () -> manager.getEventLog().add(event(EventPriority.LOW, 0)));
    }

    @Test
    void publishRejectsNull() {
        assertThrows(NullPointerException.class, () -> manager.publish(null));
    }

    @Test
    void keepsCurrentTick() {
        assertEquals(0, manager.getCurrentTick());
        manager.setCurrentTick(7);
        assertEquals(7, manager.getCurrentTick());
    }
}
