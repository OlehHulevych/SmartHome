package cz.cvut.fel.omo.smarthome.simulation;

import cz.cvut.fel.omo.smarthome.device.ConsumptionLog;
import cz.cvut.fel.omo.smarthome.device.Device;
import cz.cvut.fel.omo.smarthome.event.handlers.CareHandler;
import cz.cvut.fel.omo.smarthome.event.handlers.EmergencyHandler;
import cz.cvut.fel.omo.smarthome.event.handlers.EventHandler;
import cz.cvut.fel.omo.smarthome.event.handlers.HouseholdHandler;
import cz.cvut.fel.omo.smarthome.event.handlers.RepairHandler;
import cz.cvut.fel.omo.smarthome.event.models.Event;
import cz.cvut.fel.omo.smarthome.event.models.EventManager;
import cz.cvut.fel.omo.smarthome.event.models.Sensor;
import cz.cvut.fel.omo.smarthome.house.Blind;
import cz.cvut.fel.omo.smarthome.house.House;
import cz.cvut.fel.omo.smarthome.inhabitant.models.Adult;
import cz.cvut.fel.omo.smarthome.inhabitant.models.common.Inhabitant;
import cz.cvut.fel.omo.smarthome.usable.enums.WeatherType;

import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Drives the simulation tick by tick and gives the reports access to its data.
 */
public class SimulationEngine {

    private final House house;
    private final EventManager eventManager;
    private final ActivityLog activityLog;
    private final ConsumptionLog consumptionLog;
    private final Random random;
    private WeatherType currentWeather = WeatherType.SUNNY;
    private int currentTick;

    /**
     * Creates a simulation with random weather.
     *
     * @param house          the simulated house
     * @param eventManager   the event manager shared with the inhabitants and devices
     * @param activityLog    the activity log shared with the people
     * @param consumptionLog log of the consumption of the devices
     * @param blinds         blinds that are closed in an emergency
     */
    public SimulationEngine(House house, EventManager eventManager, ActivityLog activityLog,
                            ConsumptionLog consumptionLog, List<Blind> blinds) {
        this(house, eventManager, activityLog, consumptionLog, blinds, new Random());
    }

    /**
     * Creates a simulation with a given source of randomness, so the weather can be
     * reproduced.
     *
     * @param house          the simulated house
     * @param eventManager   the event manager shared with the inhabitants and devices
     * @param activityLog    the activity log shared with the people
     * @param consumptionLog log of the consumption of the devices
     * @param blinds         blinds that are closed in an emergency
     * @param random         source of randomness for the weather
     */
    public SimulationEngine(House house, EventManager eventManager, ActivityLog activityLog,
                            ConsumptionLog consumptionLog, List<Blind> blinds, Random random) {
        this.house = house;
        this.eventManager = Objects.requireNonNull(eventManager, "eventManager");
        this.activityLog = Objects.requireNonNull(activityLog, "activityLog");
        this.consumptionLog = consumptionLog;
        this.random = Objects.requireNonNull(random, "random");
        eventManager.setHandlerChain(createHandlerChain(house, blinds));
    }

    /**
     * Performs one simulation step: new weather, sensors measure, inhabitants act,
     * devices run and their consumption is recorded, and the pending events are
     * dispatched.
     */
    public void tick() {
        eventManager.setCurrentTick(currentTick);
        WeatherType weather = generateWeather();
        for (Device device : house.getAllDevices()) {
            if (device instanceof Sensor sensor) {
                sensor.subscribe(eventManager);
                sensor.measure(weather);
            }
        }
        for (Inhabitant inhabitant : house.getAllInhabitants()) {
            inhabitant.tick();
            if (inhabitant instanceof Adult adult && !adult.isBusy()) {
                adult.doActivity(house);
            }
        }
        for (Device device : house.getAllDevices()) {
            device.tick();
            consumptionLog.record(device);
        }
        eventManager.dispatchPending();
        currentTick++;
    }

    /**
     * Performs several simulation steps.
     *
     * @param ticks number of steps, not negative
     */
    public void run(int ticks) {
        if (ticks < 0) {
            throw new IllegalArgumentException("ticks must not be negative: " + ticks);
        }
        for (int i = 0; i < ticks; i++) {
            tick();
        }
    }

    /**
     * Picks new weather at random and makes it the current one.
     *
     * @return the new weather
     */
    public WeatherType generateWeather() {
        WeatherType[] types = WeatherType.values();
        currentWeather = types[random.nextInt(types.length)];
        return currentWeather;
    }

    /** @return the current weather, sunny before the first tick */
    public WeatherType getCurrentWeather() {
        return currentWeather;
    }

    /** @return the current tick, which is the number of performed steps */
    public int getCurrentTick() {
        return currentTick;
    }

    /** @return the simulated house */
    public House getHouse() {
        return house;
    }

    /** @return all events dispatched so far */
    public List<Event> getEventLog() {
        return eventManager.getEventLog();
    }

    /** @return the log of the usages of devices and equipment */
    public ActivityLog getActivityLog() {
        return activityLog;
    }

    /** @return the log of the consumption of the devices */
    public ConsumptionLog getConsumptionLog() {
        return consumptionLog;
    }

    private static EventHandler createHandlerChain(House house, List<Blind> blinds) {
        EventHandler first = new EmergencyHandler(house, blinds);
        first.setNext(new RepairHandler(house))
                .setNext(new CareHandler(house))
                .setNext(new HouseholdHandler(house));
        return first;
    }
}
