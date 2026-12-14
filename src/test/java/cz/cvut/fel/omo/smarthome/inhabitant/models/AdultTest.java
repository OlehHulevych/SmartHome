package cz.cvut.fel.omo.smarthome.inhabitant.models;

import cz.cvut.fel.omo.smarthome.device.DeviceCategory;
import cz.cvut.fel.omo.smarthome.event.enums.EventPriority;
import cz.cvut.fel.omo.smarthome.event.enums.EventType;
import cz.cvut.fel.omo.smarthome.event.interfaces.EventSource;
import cz.cvut.fel.omo.smarthome.event.models.Event;
import cz.cvut.fel.omo.smarthome.event.models.EventManager;
import cz.cvut.fel.omo.smarthome.house.Room;
import cz.cvut.fel.omo.smarthome.simulation.ActivityLog;
import cz.cvut.fel.omo.smarthome.usable.interfaces.Usable;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AdultTest {

    private static final DeviceCategory CATEGORY = DeviceCategory.values()[0];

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

    private static class TestUsable implements Usable {
        private Person user;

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
            return CATEGORY;
        }
    }

    private final Adult adult = new Adult("Tom", null, new EventManager(), Set.of(CATEGORY), new ActivityLog());

    private static Event event(EventType type, EventPriority priority, int tick) {
        return new Event(type, priority, SOURCE, null, null, tick);
    }

    @Test
    void newAdultIsNotBusy() {
        assertFalse(adult.isBusy());
    }

    @Test
    void adultWithQueuedTaskIsBusy() {
        adult.addTask(event(EventType.BABY_CRY, EventPriority.NORMAL, 0));
        assertTrue(adult.isBusy());
    }

    @Test
    void processingMarksTaskHandledByAdult() {
        Event e = event(EventType.BABY_CRY, EventPriority.NORMAL, 0);
        adult.addTask(e);
        adult.processNextTask();
        assertTrue(e.isHandled());
        assertSame(adult, e.getHandledBy());
    }

    @Test
    void mostUrgentTaskIsProcessedFirst() {
        Event low = event(EventType.PET_MISCHIEF, EventPriority.LOW, 0);
        Event critical = event(EventType.FIRE_ALERT, EventPriority.CRITICAL, 1);
        adult.addTask(low);
        adult.addTask(critical);
        adult.processNextTask();
        assertTrue(critical.isHandled());
        assertFalse(low.isHandled());
    }

    @Test
    void equalPriorityTasksAreProcessedOldestFirst() {
        Event newer = event(EventType.BABY_CRY, EventPriority.HIGH, 5);
        Event older = event(EventType.BABY_CRY, EventPriority.HIGH, 2);
        adult.addTask(newer);
        adult.addTask(older);
        adult.processNextTask();
        assertTrue(older.isHandled());
        assertFalse(newer.isHandled());
    }

    @Test
    void adultIsFreeAgainAfterAllTasksAreDone() {
        adult.addTask(event(EventType.BABY_CRY, EventPriority.NORMAL, 0));
        adult.processNextTask();
        adult.processNextTask();
        assertFalse(adult.isBusy());
    }

    @Test
    void processingWithoutTasksDoesNothing() {
        assertDoesNotThrow(adult::processNextTask);
        assertFalse(adult.isBusy());
    }

    @Test
    void tickProcessesNextTask() {
        Event e = event(EventType.BABY_CRY, EventPriority.NORMAL, 0);
        adult.addTask(e);
        adult.tick();
        assertTrue(e.isHandled());
    }

    @Test
    void newTaskInterruptsCurrentActivity() {
        TestUsable usable = new TestUsable();
        adult.use(usable);
        adult.addTask(event(EventType.BABY_CRY, EventPriority.LOW, 0));
        assertNull(adult.getCurrentUsable());
        assertTrue(usable.isFree());
    }

    @Test
    void startingATaskStopsCurrentActivity() {
        TestUsable usable = new TestUsable();
        adult.addTask(event(EventType.BABY_CRY, EventPriority.LOW, 0));
        adult.use(usable);
        adult.processNextTask();
        assertNull(adult.getCurrentUsable());
        assertTrue(usable.isFree());
    }

    @Test
    void addTaskRejectsNull() {
        assertThrows(NullPointerException.class, () -> adult.addTask(null));
    }
}
