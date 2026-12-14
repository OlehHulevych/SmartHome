package cz.cvut.fel.omo.smarthome.event.handlers;

import cz.cvut.fel.omo.smarthome.event.enums.EventType;
import cz.cvut.fel.omo.smarthome.event.models.Event;
import cz.cvut.fel.omo.smarthome.house.House;

/**
 * Handles a crying baby and a misbehaving pet.
 * The task goes to a free adult; if nobody is free, an adult gets it into their queue.
 */
public class CareHandler extends EventHandler {

    private final House house;

    /**
     * Creates the handler.
     *
     * @param house house in which an adult is looked for
     */
    public CareHandler(House house) {
        this.house = house;
    }

    @Override
    protected boolean canHandle(Event e) {
        return e.getType() == EventType.BABY_CRY || e.getType() == EventType.PET_MISCHIEF;
    }

    @Override
    protected void process(Event e) {
        TaskAssignment.toOneAdult(house, e);
    }
}
