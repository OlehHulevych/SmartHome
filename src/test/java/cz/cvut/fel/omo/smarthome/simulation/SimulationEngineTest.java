package cz.cvut.fel.omo.smarthome.simulation;

import cz.cvut.fel.omo.smarthome.event.models.EventManager;
import cz.cvut.fel.omo.smarthome.usable.enums.WeatherType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SimulationEngineTest {

    private final EventManager eventManager = new EventManager();
    private final ActivityLog activityLog = new ActivityLog();

    private SimulationEngine engine(long seed) {
        return new SimulationEngine(null, eventManager, activityLog, null, List.of(), new Random(seed));
    }

    @Test
    void startsAtTickZeroWithSunnyWeather() {
        SimulationEngine engine = engine(1);

        assertEquals(0, engine.getCurrentTick());
        assertEquals(WeatherType.SUNNY, engine.getCurrentWeather());
        assertTrue(engine.getEventLog().isEmpty());
        assertSame(activityLog, engine.getActivityLog());
    }

    @Test
    void generatedWeatherBecomesCurrent() {
        SimulationEngine engine = engine(1);

        WeatherType weather = engine.generateWeather();

        assertSame(weather, engine.getCurrentWeather());
    }

    @Test
    void sameSeedGivesSameWeather() {
        SimulationEngine first = engine(42);
        SimulationEngine second = engine(42);

        for (int i = 0; i < 20; i++) {
            assertSame(first.generateWeather(), second.generateWeather());
        }
    }

    @Test
    void runningZeroTicksDoesNothing() {
        SimulationEngine engine = engine(1);

        engine.run(0);

        assertEquals(0, engine.getCurrentTick());
    }

    @Test
    void rejectsNegativeNumberOfTicks() {
        assertThrows(IllegalArgumentException.class, () -> engine(1).run(-1));
    }
}
