package cz.cvut.fel.omo.smarthome.event.handlers;

import cz.cvut.fel.omo.smarthome.event.enums.EventPriority;
import cz.cvut.fel.omo.smarthome.event.enums.EventType;
import cz.cvut.fel.omo.smarthome.event.interfaces.EventSource;
import cz.cvut.fel.omo.smarthome.event.models.Event;
import cz.cvut.fel.omo.smarthome.house.Room;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EventHandlerTest {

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

    private final List<String> processed = new ArrayList<>();

    private EventHandler handler(String name, EventType... types) {
        return new EventHandler() {
            @Override
            protected boolean canHandle(Event e) {
                return List.of(types).contains(e.getType());
            }

            @Override
            protected void process(Event e) {
                processed.add(name);
            }
        };
    }

    private static Event event(EventType type) {
        return new Event(type, EventPriority.NORMAL, SOURCE, null, null, 0);
    }

    @Test
    void setNextReturnsTheNextHandler() {
        EventHandler first = handler("first");
        EventHandler second = handler("second");
        assertSame(second, first.setNext(second));
    }

    @Test
    void handlerProcessesEventItIsResponsibleFor() {
        EventHandler first = handler("first", EventType.FIRE_ALERT);
        first.setNext(handler("second", EventType.FIRE_ALERT));
        assertTrue(first.handle(event(EventType.FIRE_ALERT)));
        assertEquals(List.of("first"), processed);
    }

    @Test
    void eventTravelsDownTheChainToTheFirstCapableHandler() {
        EventHandler first = handler("first", EventType.FIRE_ALERT);
        first.setNext(handler("second", EventType.BABY_CRY)).setNext(handler("third", EventType.FOOD_OUT));
        assertTrue(first.handle(event(EventType.FOOD_OUT)));
        assertEquals(List.of("third"), processed);
    }

    @Test
    void unhandledEventReachesTheEndOfTheChain() {
        EventHandler first = handler("first", EventType.FIRE_ALERT);
        first.setNext(handler("second", EventType.BABY_CRY));
        assertFalse(first.handle(event(EventType.HIGH_WIND)));
        assertTrue(processed.isEmpty());
    }

    @Test
    void lastHandlerWithoutNextReturnsFalse() {
        assertFalse(handler("only").handle(event(EventType.BABY_CRY)));
    }
}
