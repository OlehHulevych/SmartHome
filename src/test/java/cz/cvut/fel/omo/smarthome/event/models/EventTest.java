package cz.cvut.fel.omo.smarthome.event.models;

import cz.cvut.fel.omo.smarthome.event.enums.EventPriority;
import cz.cvut.fel.omo.smarthome.event.enums.EventType;
import cz.cvut.fel.omo.smarthome.house.Room;
import cz.cvut.fel.omo.smarthome.inhabitant.Person;
import cz.cvut.fel.omo.smarthome.event.interfaces.EventSource;
import org.junit.jupiter.api.Test;

import java.util.PriorityQueue;

import static org.junit.jupiter.api.Assertions.*;

class EventTest {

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

    private static Event event(EventPriority priority, int tick) {
        return new Event(EventType.BABY_CRY, priority, SOURCE, null, null, tick);
    }

    @Test
    void newEventIsNotHandled() {
        Event e = event(EventPriority.NORMAL, 0);
        assertFalse(e.isHandled());
        assertNull(e.getHandledBy());
    }

    @Test
    void markHandledRecordsPerson() {
        Event e = event(EventPriority.NORMAL, 0);
        // TODO: use Adult once it exists
        Person person = new Person() { };
        e.markHandled(person);
        assertTrue(e.isHandled());
        assertSame(person, e.getHandledBy());
    }

    @Test
    void markHandledRejectsNull() {
        Event e = event(EventPriority.NORMAL, 0);
        assertThrows(NullPointerException.class, () -> e.markHandled(null));
    }

    @Test
    void queueReturnsHighestPriorityThenOldest() {
        Event low = event(EventPriority.LOW, 0);
        Event criticalNew = event(EventPriority.CRITICAL, 5);
        Event criticalOld = event(EventPriority.CRITICAL, 2);
        PriorityQueue<Event> queue = new PriorityQueue<>();
        queue.add(low);
        queue.add(criticalNew);
        queue.add(criticalOld);

        assertSame(criticalOld, queue.poll());
        assertSame(criticalNew, queue.poll());
        assertSame(low, queue.poll());
    }
}
