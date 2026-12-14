package cz.cvut.fel.omo.smarthome.inhabitant.models;

import cz.cvut.fel.omo.smarthome.event.enums.EventPriority;
import cz.cvut.fel.omo.smarthome.event.enums.EventType;
import cz.cvut.fel.omo.smarthome.event.models.Event;
import cz.cvut.fel.omo.smarthome.event.models.EventManager;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class PetTest {

    private final List<Event> published = new ArrayList<>();
    private final EventManager eventManager = new EventManager() {
        @Override
        public void publish(Event e) {
            published.add(e);
        }
    };

    private static Random fixed(double value) {
        return new Random() {
            @Override
            public double nextDouble() {
                return value;
            }
        };
    }

    @Test
    void makeMischiefPublishesPetMischiefEventFromThePet() {
        Pet pet = new Pet("Rex", null, eventManager);
        pet.makeMischief();
        assertEquals(1, published.size());
        Event e = published.get(0);
        assertEquals(EventType.PET_MISCHIEF, e.getType());
        assertEquals(EventPriority.NORMAL, e.getPriority());
        assertSame(pet, e.getSource());
        assertNull(e.getTarget());
    }

    @Test
    void tickMakesMischiefWhenTheDiceSaySo() {
        new Pet("Rex", null, eventManager, fixed(0.0)).tick();
        assertEquals(1, published.size());
    }

    @Test
    void tickIsQuietWhenTheDiceSayNo() {
        new Pet("Rex", null, eventManager, fixed(0.99)).tick();
        assertTrue(published.isEmpty());
    }

    @Test
    void usesNameAsSourceName() {
        assertEquals("Rex", new Pet("Rex", null, eventManager).getSourceName());
    }

    @Test
    void rejectsMissingRandom() {
        assertThrows(NullPointerException.class, () -> new Pet("Rex", null, eventManager, null));
    }
}
