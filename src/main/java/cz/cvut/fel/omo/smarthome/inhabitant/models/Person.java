package cz.cvut.fel.omo.smarthome.inhabitant.models;

import cz.cvut.fel.omo.smarthome.device.DeviceCategory;
import cz.cvut.fel.omo.smarthome.event.models.EventManager;
import cz.cvut.fel.omo.smarthome.house.House;
import cz.cvut.fel.omo.smarthome.house.Room;
import cz.cvut.fel.omo.smarthome.inhabitant.models.common.Inhabitant;
import cz.cvut.fel.omo.smarthome.simulation.ActivityLog;
import cz.cvut.fel.omo.smarthome.usable.interfaces.Usable;

import java.util.Objects;
import java.util.Set;

/**
 * An inhabitant who can use devices and sports equipment, as far as the allowed
 * categories permit.
 */
public abstract class Person extends Inhabitant {

    private final Set<DeviceCategory> allowedCategories;
    private final ActivityLog activityLog;
    private Usable currentUsable;

    /**
     * Creates a person.
     *
     * @param name              name of the person
     * @param location          room where the person starts
     * @param eventManager      manager that receives the events raised by this person
     * @param allowedCategories categories of usables this person is allowed to use
     * @param activityLog       log in which every use is recorded
     */
    protected Person(String name, Room location, EventManager eventManager,
                     Set<DeviceCategory> allowedCategories, ActivityLog activityLog) {
        super(name, location, eventManager);
        this.allowedCategories = Set.copyOf(allowedCategories);
        this.activityLog = Objects.requireNonNull(activityLog, "activityLog");
    }

    /**
     * Starts using a usable if the person is allowed to and the usable is free.
     * Whatever the person was using before is released.
     *
     * @param u the usable to use
     * @return {@code true} if the person now uses {@code u}
     */
    public boolean use(Usable u) {
        if (!canUse(u) || !u.isFree() || !u.occupy(this)) {
            return false;
        }
        stopUsing();
        currentUsable = u;
        activityLog.record(this, u);
        return true;
    }

    /**
     * Stops the current activity and releases the usable, if there is one.
     */
    public void stopUsing() {
        if (currentUsable != null) {
            currentUsable.release();
            currentUsable = null;
        }
    }

    /**
     * Tells whether the category of a usable is among the allowed ones.
     *
     * @param u the usable to check
     * @return {@code true} if the person may use {@code u}
     */
    public boolean canUse(Usable u) {
        return u != null && allowedCategories.contains(u.getCategory());
    }

    /**
     * Picks something to do: the person looks for a usable they may use, first in the
     * current room and then in the other rooms of the house, and starts using it.
     *
     * @param house the house in which the person looks for an activity
     */
    public void doActivity(House house) {
        if (tryUseFreeIn(location)) {
            return;
        }
        for (Room room : house.getAllRooms()) {
            if (room != location && tryUseFreeIn(room)) {
                moveTo(room);
                return;
            }
        }
    }

    /**
     * Returns the usable the person is using right now.
     *
     * @return the current usable, or {@code null} if the person is not using anything
     */
    public Usable getCurrentUsable() {
        return currentUsable;
    }

    private boolean tryUseFreeIn(Room room) {
        if (room == null) {
            return false;
        }
        for (Usable u : room.getFreeUsables()) {
            if (use(u)) {
                return true;
            }
        }
        return false;
    }
}
