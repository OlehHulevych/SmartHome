package cz.cvut.fel.omo.smarthome.inhabitant.models;

import cz.cvut.fel.omo.smarthome.device.DeviceCategory;
import cz.cvut.fel.omo.smarthome.event.models.EventManager;
import cz.cvut.fel.omo.smarthome.simulation.ActivityLog;
import cz.cvut.fel.omo.smarthome.usable.interfaces.Usable;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PersonTest {

    private static final DeviceCategory ALLOWED = DeviceCategory.values()[0];
    private static final DeviceCategory FORBIDDEN = DeviceCategory.values()[1];

    private static class TestUsable implements Usable {
        private final DeviceCategory category;
        private Person user;

        TestUsable(DeviceCategory category) {
            this.category = category;
        }

        @Override
        public boolean occupy(Person p) {
            if (user != null) {
                return false;
            }
            user = p;
            return true;
        }

        @Override
        public void release() {
            user = null;
        }

        @Override
        public boolean isFree() {
            return user == null;
        }

        @Override
        public DeviceCategory getCategory() {
            return category;
        }
    }

    private final ActivityLog log = new ActivityLog();
    private final Person person = newPerson("Anna");

    private Person newPerson(String name) {
        return new Person(name, null, new EventManager(), Set.of(ALLOWED), log) {
            @Override
            public void tick() {
            }
        };
    }

    @Test
    void usesFreeUsableOfAllowedCategory() {
        TestUsable u = new TestUsable(ALLOWED);
        assertTrue(person.use(u));
        assertSame(u, person.getCurrentUsable());
        assertFalse(u.isFree());
    }

    @Test
    void refusesUsableOfForbiddenCategory() {
        TestUsable u = new TestUsable(FORBIDDEN);
        assertFalse(person.canUse(u));
        assertFalse(person.use(u));
        assertNull(person.getCurrentUsable());
        assertTrue(u.isFree());
    }

    @Test
    void refusesUsableThatIsBusy() {
        TestUsable u = new TestUsable(ALLOWED);
        u.occupy(newPerson("Bob"));
        assertFalse(person.use(u));
        assertNull(person.getCurrentUsable());
    }

    @Test
    void everyUseIsRecorded() {
        TestUsable u = new TestUsable(ALLOWED);
        person.use(u);
        person.stopUsing();
        person.use(u);
        assertEquals(2, log.getUsageCount(person, u));
    }

    @Test
    void failedUseIsNotRecorded() {
        TestUsable u = new TestUsable(FORBIDDEN);
        person.use(u);
        assertEquals(0, log.getUsageCount(person, u));
    }

    @Test
    void stopUsingReleasesUsable() {
        TestUsable u = new TestUsable(ALLOWED);
        person.use(u);
        person.stopUsing();
        assertTrue(u.isFree());
        assertNull(person.getCurrentUsable());
    }

    @Test
    void stopUsingWithoutActivityDoesNothing() {
        assertDoesNotThrow(person::stopUsing);
    }

    @Test
    void switchingActivityReleasesThePreviousUsable() {
        TestUsable first = new TestUsable(ALLOWED);
        TestUsable second = new TestUsable(ALLOWED);
        person.use(first);
        assertTrue(person.use(second));
        assertTrue(first.isFree());
        assertSame(second, person.getCurrentUsable());
    }

    @Test
    void canUseRejectsNull() {
        assertFalse(person.canUse(null));
    }
}
