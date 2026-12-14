package cz.cvut.fel.omo.smarthome.inhabitant.models;

import cz.cvut.fel.omo.smarthome.event.enums.EventPriority;
import cz.cvut.fel.omo.smarthome.event.enums.EventType;
import cz.cvut.fel.omo.smarthome.event.models.Event;
import cz.cvut.fel.omo.smarthome.event.models.EventManager;
import cz.cvut.fel.omo.smarthome.simulation.ActivityLog;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BabyTest {

    private final List<Event> published = new ArrayList<>();
    private final EventManager eventManager = new EventManager() {
        @Override
        public void publish(Event e) {
            published.add(e);
        }
    };
    private final Baby baby = new Baby("Max", null, eventManager, new ActivityLog());

    @Test
    void cryPublishesBabyCryEventFromTheBaby() {
        baby.cry();
        assertEquals(1, published.size());
        Event e = published.get(0);
        assertEquals(EventType.BABY_CRY, e.getType());
        assertEquals(EventPriority.HIGH, e.getPriority());
        assertSame(baby, e.getSource());
        assertNull(e.getTarget());
    }

    @Test
    void babyDoesNotNeedDiaperChangeAtFirst() {
        assertFalse(baby.isNeedsDiaperChange());
    }

    @Test
    void tickDoesNotCryWhenDiaperIsFine() {
        baby.tick();
        assertTrue(published.isEmpty());
    }

    @Test
    void tickCriesWhenDiaperNeedsChange() {
        baby.setNeedsDiaperChange(true);
        baby.tick();
        assertEquals(1, published.size());
        assertEquals(EventType.BABY_CRY, published.get(0).getType());
    }

    @Test
    void babyCannotUseAnything() {
        assertNull(baby.getCurrentUsable());
        assertFalse(baby.canUse(null));
    }
}
