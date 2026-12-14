package cz.cvut.fel.omo.smarthome.event.handlers;

import cz.cvut.fel.omo.smarthome.event.models.Event;
import cz.cvut.fel.omo.smarthome.house.House;
import cz.cvut.fel.omo.smarthome.inhabitant.models.Adult;

/**
 * Shared rule of the handlers that give an event to a single adult.
 */
final class TaskAssignment {

    private TaskAssignment() {
    }

    static void toOneAdult(House house, Event e) {
        Adult adult = house.findFreeAdult();
        if (adult == null) {
            adult = house.getAllInhabitants().stream()
                    .filter(Adult.class::isInstance)
                    .map(Adult.class::cast)
                    .findFirst()
                    .orElse(null);
        }
        if (adult != null) {
            adult.addTask(e);
        }
    }
}
