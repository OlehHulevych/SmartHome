package cz.cvut.fel.omo.smarthome.event.models;

import cz.cvut.fel.omo.smarthome.device.Device;
import cz.cvut.fel.omo.smarthome.device.DeviceCategory;
import cz.cvut.fel.omo.smarthome.device.Documentation;
import cz.cvut.fel.omo.smarthome.event.enums.EventPriority;
import cz.cvut.fel.omo.smarthome.event.enums.EventType;
import cz.cvut.fel.omo.smarthome.event.interfaces.Observer;
import cz.cvut.fel.omo.smarthome.house.Room;
import cz.cvut.fel.omo.smarthome.usable.enums.WeatherType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A device that watches the weather and tells its observers when it gets too rough. It
 * is the subject of the Observer pattern.
 */
public class Sensor extends Device {

    private final List<Observer> observers = new ArrayList<>();
    private final EventType triggeredEventType;
    private final double threshold;
    private boolean thresholdExceeded;

    /**
     * Creates a sensor without observers.
     *
     * @param name               name of the sensor
     * @param category           category of the sensor
     * @param room               room where the sensor is placed
     * @param documentation      documentation of the sensor, or {@code null}
     * @param eventManager       manager that provides the current tick
     * @param triggeredEventType type of the events the sensor creates
     * @param threshold          weather intensity that has to be exceeded, from 0 (sunny)
     *                           to 3 (stormy)
     */
    public Sensor(String name, DeviceCategory category, Room room, Documentation documentation,
                  EventManager eventManager, EventType triggeredEventType, double threshold) {
        super(name, category, room, documentation, eventManager);
        this.triggeredEventType = Objects.requireNonNull(triggeredEventType, "triggeredEventType");
        this.threshold = threshold;
    }

    /**
     * Adds an observer. An observer that is already subscribed is not added again.
     *
     * @param o the observer to add
     */
    public void subscribe(Observer o) {
        Objects.requireNonNull(o, "o");
        if (!observers.contains(o)) {
            observers.add(o);
        }
    }

    /**
     * Removes an observer. Nothing happens if it is not subscribed.
     *
     * @param o the observer to remove
     */
    public void unsubscribe(Observer o) {
        observers.remove(o);
    }

    /**
     * Sends an event to all subscribed observers.
     *
     * @param e the event to send
     */
    public void notifyObservers(Event e) {
        for (Observer o : List.copyOf(observers)) {
            o.update(e);
        }
    }

    /**
     * Measures the weather. When its intensity rises above the threshold, the sensor creates an
     * event of its type and notifies the observers. It stays quiet while the weather remains
     * above the threshold and reports again only after the weather has calmed down.
     *
     * @param w the current weather
     */
    public void measure(WeatherType w) {
        boolean wasExceeded = thresholdExceeded;
        thresholdExceeded = intensity(w) > threshold;
        if (thresholdExceeded && !wasExceeded) {
            EventPriority priority = triggeredEventType == EventType.FIRE_ALERT
                    ? EventPriority.CRITICAL
                    : EventPriority.HIGH;
            notifyObservers(new Event(triggeredEventType, priority, this, getLocation(), null,
                    eventManager.getCurrentTick()));
        }
    }

    private static int intensity(WeatherType w) {
        return switch (w) {
            case SUNNY -> 0;
            case RAINY -> 1;
            case WINDY -> 2;
            case STORMY -> 3;
        };
    }
}
