package cz.cvut.fel.omo.smarthome.inhabitant.models.common;

import cz.cvut.fel.omo.smarthome.event.interfaces.EventSource;
import cz.cvut.fel.omo.smarthome.event.models.EventManager;
import cz.cvut.fel.omo.smarthome.house.Room;

import java.util.Objects;

/**
 * Anyone living in the house. Inhabitants move between rooms, act every simulation tick
 * and can be the source of events.
 */
public abstract class Inhabitant implements EventSource {

    protected final String name;
    protected Room location;
    protected final EventManager eventManager;

    /**
     * Creates an inhabitant and places them in a room.
     *
     * @param name         name of the inhabitant
     * @param location     room where the inhabitant starts
     * @param eventManager manager that receives the events raised by this inhabitant
     */
    protected Inhabitant(String name, Room location, EventManager eventManager) {
        this.name = Objects.requireNonNull(name, "name");
        this.location = location;
        this.eventManager = Objects.requireNonNull(eventManager, "eventManager");
    }

    /**
     * Moves the inhabitant from the current room to another one.
     *
     * @param r the room to move to
     */
    public void moveTo(Room r) {
        Objects.requireNonNull(r, "r");
        if (r == location) {
            return;
        }
        if (location != null) {
            location.leave(this);
        }
        r.enter(this);
        location = r;
    }

    /**
     * Performs one simulation step of this inhabitant.
     */
    public abstract void tick();

    @Override
    public String getSourceName() {
        return name;
    }

    @Override
    public Room getLocation() {
        return location;
    }
}
