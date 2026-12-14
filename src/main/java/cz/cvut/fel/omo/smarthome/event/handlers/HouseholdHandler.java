package cz.cvut.fel.omo.smarthome.event.handlers;

import cz.cvut.fel.omo.smarthome.event.enums.EventType;
import cz.cvut.fel.omo.smarthome.event.models.Event;
import cz.cvut.fel.omo.smarthome.house.House;

/**
 * Handles household chores such as refilling an empty fridge.
 * The task goes to a free adult; if nobody is free, an adult gets it into their queue.
 */
public class HouseholdHandler extends EventHandler {

    private final House house;

    /**
     * Creates the handler.
     *
     * @param house house in which an adult is looked for
     */
    public HouseholdHandler(House house) {
        this.house = house;
    }

    @Override
    protected boolean canHandle(Event e) {
        return e.getType() == EventType.FOOD_OUT;
    }

    @Override
    protected void process(Event e) {
        TaskAssignment.toOneAdult(house, e);
    }
}
