package cz.cvut.fel.omo.smarthome.inhabitant.models;

import cz.cvut.fel.omo.smarthome.device.DeviceCategory;
import cz.cvut.fel.omo.smarthome.event.enums.EventPriority;
import cz.cvut.fel.omo.smarthome.event.enums.EventType;
import cz.cvut.fel.omo.smarthome.event.models.Event;
import cz.cvut.fel.omo.smarthome.event.models.EventManager;
import cz.cvut.fel.omo.smarthome.house.Room;
import cz.cvut.fel.omo.smarthome.simulation.ActivityLog;

import java.util.Set;

/**
 * A baby who cannot use any device and calls for an adult by crying.
 */
public class Baby extends Person {

    private boolean needsDiaperChange;

    /**
     * Creates a baby that does not need a diaper change yet.
     *
     * @param name         name of the baby
     * @param location     room where the baby starts
     * @param eventManager manager that receives the {@code BABY_CRY} events
     * @param activityLog  log in which every use is recorded
     */
    public Baby(String name, Room location, EventManager eventManager, ActivityLog activityLog) {
        super(name, location, eventManager, Set.<DeviceCategory>of(), activityLog);
    }

    /**
     * Cries: publishes a {@code BABY_CRY} event so that an adult takes care of the baby.
     */
    public void cry() {
        eventManager.publish(new Event(EventType.BABY_CRY, EventPriority.HIGH, this, location,
                null, eventManager.getCurrentTick()));
    }

    /**
     * Tells whether the baby needs a diaper change.
     *
     * @return {@code true} if the diaper has to be changed
     */
    public boolean isNeedsDiaperChange() {
        return needsDiaperChange;
    }

    /**
     * Sets whether the baby needs a diaper change.
     *
     * @param needsDiaperChange {@code true} if the diaper has to be changed
     */
    public void setNeedsDiaperChange(boolean needsDiaperChange) {
        this.needsDiaperChange = needsDiaperChange;
    }

    @Override
    public void tick() {
        if (needsDiaperChange) {
            cry();
        }
    }
}
