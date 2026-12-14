package cz.cvut.fel.omo.smarthome.event.handlers;

import cz.cvut.fel.omo.smarthome.device.CircuitBreaker;
import cz.cvut.fel.omo.smarthome.event.models.Event;
import cz.cvut.fel.omo.smarthome.house.Blind;
import cz.cvut.fel.omo.smarthome.house.House;
import cz.cvut.fel.omo.smarthome.inhabitant.models.Adult;

import java.util.List;

/**
 * Handles emergencies: closes the blinds, trips the circuit breakers and alerts all
 * adults.
 */
public class EmergencyHandler extends EventHandler {

    private final House house;
    private final List<Blind> blinds;

    /**
     * Creates the handler.
     *
     * @param house  house whose breakers are tripped and whose adults are alerted
     * @param blinds blinds that are closed in an emergency
     */
    public EmergencyHandler(House house, List<Blind> blinds) {
        this.house = house;
        this.blinds = List.copyOf(blinds);
    }

    @Override
    protected boolean canHandle(Event e) {
        return switch (e.getType()) {
            case FIRE_ALERT, WATER_LEAK, POWER_OUTAGE, HIGH_WIND -> true;
            default -> false;
        };
    }

    @Override
    protected void process(Event e) {
        blinds.forEach(Blind::close);
        house.getAllDevices().stream()
                .filter(CircuitBreaker.class::isInstance)
                .map(CircuitBreaker.class::cast)
                .forEach(CircuitBreaker::tripBreaker);
        house.getAllInhabitants().stream()
                .filter(Adult.class::isInstance)
                .map(Adult.class::cast)
                .forEach(adult -> adult.addTask(e));
    }
}
