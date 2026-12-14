package cz.cvut.fel.omo.smarthome.event.handlers;

import cz.cvut.fel.omo.smarthome.event.enums.EventType;
import cz.cvut.fel.omo.smarthome.event.models.Event;
import cz.cvut.fel.omo.smarthome.house.House;

/**
 * Handles broken devices by asking an adult to repair them.
 * The task goes to a free adult; if nobody is free, an adult gets it into their queue.
 */
public class RepairHandler extends EventHandler {

    private final House house;

    /**
     * Creates the handler.
     *
     * @param house house in which an adult is looked for
     */
    public RepairHandler(House house) {
        this.house = house;
    }

    @Override
    protected boolean canHandle(Event e) {
        return e.getType() == EventType.DEVICE_BROKEN;
    }

    @Override
    protected void process(Event e) {
        TaskAssignment.toOneAdult(house, e);
    }
}
