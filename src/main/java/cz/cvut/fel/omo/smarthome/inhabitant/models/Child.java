package cz.cvut.fel.omo.smarthome.inhabitant.models;

import cz.cvut.fel.omo.smarthome.device.DeviceCategory;
import cz.cvut.fel.omo.smarthome.event.models.EventManager;
import cz.cvut.fel.omo.smarthome.house.House;
import cz.cvut.fel.omo.smarthome.house.Room;
import cz.cvut.fel.omo.smarthome.simulation.ActivityLog;

import java.util.Set;

/**
 * A child who spends time with the usables it is allowed to use and can call an adult
 * for help.
 */
public class Child extends Person {

    private final int age;
    private final House house;

    /**
     * Creates a child.
     *
     * @param name              name of the child
     * @param location          room where the child starts
     * @param eventManager      manager that receives the events raised by this child
     * @param allowedCategories categories of usables this child is allowed to use
     * @param activityLog       log in which every use is recorded
     * @param age               age of the child in years, not negative
     * @param house             house in which the child looks for activities and for an adult
     */
    public Child(String name, Room location, EventManager eventManager,
                 Set<DeviceCategory> allowedCategories, ActivityLog activityLog,
                 int age, House house) {
        super(name, location, eventManager, allowedCategories, activityLog);
        if (age < 0) {
            throw new IllegalArgumentException("age must not be negative: " + age);
        }
        this.age = age;
        this.house = house;
    }

    /**
     * Calls a free adult, who stops what they are doing and comes to the room of the
     * child. Nothing happens if no adult is free.
     */
    public void callAdult() {
        Adult adult = house.findFreeAdult();
        if (adult == null) {
            return;
        }
        adult.stopUsing();
        adult.moveTo(location);
    }

    /**
     * Returns the age of the child.
     *
     * @return the age in years
     */
    public int getAge() {
        return age;
    }

    @Override
    public void tick() {
        doActivity(house);
    }
}
