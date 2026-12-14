package cz.cvut.fel.omo.smarthome.event.handlers;

import cz.cvut.fel.omo.smarthome.event.enums.EventPriority;
import cz.cvut.fel.omo.smarthome.event.enums.EventType;
import cz.cvut.fel.omo.smarthome.event.interfaces.EventSource;
import cz.cvut.fel.omo.smarthome.event.models.Event;
import cz.cvut.fel.omo.smarthome.house.Room;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class HandlerResponsibilityTest {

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

    private static Set<EventType> handledBy(EventHandler handler) {
        Set<EventType> types = EnumSet.noneOf(EventType.class);
        for (EventType type : EventType.values()) {
            if (handler.canHandle(new Event(type, EventPriority.NORMAL, SOURCE, null, null, 0))) {
                types.add(type);
            }
        }
        return types;
    }

    @Test
    void emergencyHandlerTakesEmergencies() {
        assertEquals(Set.of(EventType.FIRE_ALERT, EventType.WATER_LEAK, EventType.POWER_OUTAGE, EventType.HIGH_WIND),
                handledBy(new EmergencyHandler(null, List.of())));
    }

    @Test
    void repairHandlerTakesBrokenDevices() {
        assertEquals(Set.of(EventType.DEVICE_BROKEN), handledBy(new RepairHandler(null)));
    }

    @Test
    void careHandlerTakesBabyAndPet() {
        assertEquals(Set.of(EventType.BABY_CRY, EventType.PET_MISCHIEF), handledBy(new CareHandler(null)));
    }

    @Test
    void householdHandlerTakesEmptyFridge() {
        assertEquals(Set.of(EventType.FOOD_OUT), handledBy(new HouseholdHandler(null)));
    }
}
