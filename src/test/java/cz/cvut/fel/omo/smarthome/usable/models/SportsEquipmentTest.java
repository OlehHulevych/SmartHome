package cz.cvut.fel.omo.smarthome.usable.models;

import cz.cvut.fel.omo.smarthome.device.DeviceCategory;
import cz.cvut.fel.omo.smarthome.event.models.EventManager;
import cz.cvut.fel.omo.smarthome.inhabitant.models.Adult;
import cz.cvut.fel.omo.smarthome.simulation.ActivityLog;
import cz.cvut.fel.omo.smarthome.usable.enums.SportType;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SportsEquipmentTest {

    private static final DeviceCategory CATEGORY = DeviceCategory.values()[0];

    private final ActivityLog log = new ActivityLog();
    private final SportsEquipment bike = new SportsEquipment(SportType.BIKE, CATEGORY);
    private final Adult anna = adult("Anna");
    private final Adult bob = adult("Bob");

    private Adult adult(String name) {
        return new Adult(name, null, new EventManager(), Set.of(CATEGORY), log);
    }

    @Test
    void newEquipmentIsFree() {
        assertTrue(bike.isFree());
        assertNull(bike.getCurrentUser());
        assertEquals(SportType.BIKE, bike.getType());
        assertEquals(CATEGORY, bike.getCategory());
    }

    @Test
    void onlyOnePersonCanUseItAtATime() {
        assertTrue(bike.occupy(anna));
        assertFalse(bike.occupy(bob));
        assertSame(anna, bike.getCurrentUser());
    }

    @Test
    void releasedEquipmentCanBeUsedAgain() {
        bike.occupy(anna);
        bike.release();

        assertTrue(bike.isFree());
        assertTrue(bike.occupy(bob));
    }

    @Test
    void personUsesItAndTheUseIsRecorded() {
        assertTrue(anna.use(bike));
        assertFalse(bob.use(bike));

        anna.stopUsing();

        assertTrue(bike.isFree());
        assertEquals(1, log.getUsageCount(anna, bike));
        assertEquals(0, log.getUsageCount(bob, bike));
    }

    @Test
    void occupyRejectsNull() {
        assertThrows(NullPointerException.class, () -> bike.occupy(null));
    }
}
