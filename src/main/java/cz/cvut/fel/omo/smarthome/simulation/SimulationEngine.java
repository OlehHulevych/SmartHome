package cz.cvut.fel.omo.smarthome.simulation;

/**
 * Drives the simulation tick by tick and gives the reports access to its data.
 */
public class SimulationEngine {

    private int currentTick;

    /**
     * Returns the current simulation tick.
     *
     * @return the current tick
     */
    public int getCurrentTick() {
        return currentTick;
    }
}
