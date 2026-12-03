package cz.cvut.fel.omo.smarthome.event.interfaces;

import cz.cvut.fel.omo.smarthome.house.Room;

public interface EventSource {
    public String getSourceName();
    public Room getLocation();
}
