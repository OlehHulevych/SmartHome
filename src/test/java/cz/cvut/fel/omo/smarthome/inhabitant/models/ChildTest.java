package cz.cvut.fel.omo.smarthome.inhabitant.models;

import cz.cvut.fel.omo.smarthome.device.DeviceCategory;
import cz.cvut.fel.omo.smarthome.event.models.EventManager;
import cz.cvut.fel.omo.smarthome.simulation.ActivityLog;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ChildTest {

    private static Child child(int age) {
        return new Child("Ema", null, new EventManager(), Set.<DeviceCategory>of(), new ActivityLog(), age, null);
    }

    @Test
    void keepsAge() {
        assertEquals(7, child(7).getAge());
    }

    @Test
    void acceptsAgeZero() {
        assertEquals(0, child(0).getAge());
    }

    @Test
    void rejectsNegativeAge() {
        assertThrows(IllegalArgumentException.class, () -> child(-1));
    }

    @Test
    void usesNameAsSourceName() {
        assertEquals("Ema", child(7).getSourceName());
    }
}
