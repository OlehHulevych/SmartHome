package cz.cvut.fel.omo.smarthome.usable.interfaces;

import cz.cvut.fel.omo.smarthome.device.DeviceCategory;
import cz.cvut.fel.omo.smarthome.inhabitant.models.Person;

public interface Usable {
    public boolean occupy(Person p);
    public void release();
    public boolean isFree();
    public DeviceCategory getCategory();
}
