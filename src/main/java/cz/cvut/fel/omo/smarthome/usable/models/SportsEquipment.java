package cz.cvut.fel.omo.smarthome.usable.models;

import cz.cvut.fel.omo.smarthome.device.DeviceCategory;
import cz.cvut.fel.omo.smarthome.inhabitant.models.Person;
import cz.cvut.fel.omo.smarthome.usable.enums.SportType;
import cz.cvut.fel.omo.smarthome.usable.interfaces.Usable;

import java.util.Objects;

/**
 * A piece of sports equipment that one person at a time can use.
 */
public class SportsEquipment implements Usable {

    private final SportType type;
    private final DeviceCategory category;
    private Person currentUser;

    /**
     * Creates a free piece of equipment.
     *
     * @param type     kind of the equipment
     * @param category category a person must be allowed to use
     */
    public SportsEquipment(SportType type, DeviceCategory category) {
        this.type = Objects.requireNonNull(type, "type");
        this.category = Objects.requireNonNull(category, "category");
    }

    @Override
    public boolean occupy(Person p) {
        Objects.requireNonNull(p, "p");
        if (currentUser != null) {
            return false;
        }
        currentUser = p;
        return true;
    }

    @Override
    public void release() {
        currentUser = null;
    }

    @Override
    public boolean isFree() {
        return currentUser == null;
    }

    @Override
    public DeviceCategory getCategory() {
        return category;
    }

    /**
     * Returns the kind of the equipment.
     *
     * @return the sport type
     */
    public SportType getType() {
        return type;
    }

    /**
     * Returns the person who is using the equipment.
     *
     * @return the current user, or {@code null} if the equipment is free
     */
    public Person getCurrentUser() {
        return currentUser;
    }
}
