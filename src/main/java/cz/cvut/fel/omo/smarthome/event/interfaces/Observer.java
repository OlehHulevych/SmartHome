package cz.cvut.fel.omo.smarthome.event.interfaces;

import cz.cvut.fel.omo.smarthome.event.models.Event;

public interface Observer {
    public void update(Event e);
}
