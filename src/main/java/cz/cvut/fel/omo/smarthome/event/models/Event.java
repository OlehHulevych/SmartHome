package cz.cvut.fel.omo.smarthome.event.models;

import cz.cvut.fel.omo.smarthome.device.Device;
import cz.cvut.fel.omo.smarthome.event.enums.EventPriority;
import cz.cvut.fel.omo.smarthome.event.enums.EventType;
import cz.cvut.fel.omo.smarthome.house.Room;
import cz.cvut.fel.omo.smarthome.inhabitant.models.Person;
import cz.cvut.fel.omo.smarthome.event.interfaces.EventSource;

import java.util.Objects;

public class Event implements Comparable<Event> {

    private final EventType type;
    private final EventPriority priority;
    private final EventSource source;
    private final Room location;
    private final Device target;
    private final int createdAtTick;
    private Person handledBy;

    public Event(EventType type, EventPriority priority, EventSource source,
                 Room location, Device target, int createdAtTick) {
        this.type = Objects.requireNonNull(type, "type");
        this.priority = Objects.requireNonNull(priority, "priority");
        this.source = Objects.requireNonNull(source, "source");
        this.location = location;
        this.target = target;
        this.createdAtTick = createdAtTick;
    }

    public void markHandled(Person p) {
        handledBy = Objects.requireNonNull(p, "p");
    }

    public boolean isHandled() {
        return handledBy != null;
    }

    @Override
    public int compareTo(Event o) {
        int byPriority = o.priority.compareTo(priority);
        return byPriority != 0 ? byPriority : Integer.compare(createdAtTick, o.createdAtTick);
    }

    public EventType getType() {
        return type;
    }

    public EventPriority getPriority() {
        return priority;
    }

    public EventSource getSource() {
        return source;
    }

    public Room getLocation() {
        return location;
    }

    public Device getTarget() {
        return target;
    }

    public int getCreatedAtTick() {
        return createdAtTick;
    }

    public Person getHandledBy() {
        return handledBy;
    }
}
