package cz.cvut.fel.omo.smarthome.event.models;

import cz.cvut.fel.omo.smarthome.device.DeviceCategory;
import cz.cvut.fel.omo.smarthome.event.enums.EventPriority;
import cz.cvut.fel.omo.smarthome.event.enums.EventType;
import cz.cvut.fel.omo.smarthome.event.interfaces.Observer;
import cz.cvut.fel.omo.smarthome.usable.enums.WeatherType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SensorTest {

    private final EventManager eventManager = new EventManager();
    private final List<Event> received = new ArrayList<>();
    private final Observer observer = received::add;

    private Sensor sensor(EventType type, double threshold) {
        Sensor sensor = new Sensor("wind", DeviceCategory.values()[0], null, null, eventManager, type, threshold);
        sensor.subscribe(observer);
        return sensor;
    }

    @Test
    void weatherAboveThresholdCreatesEvent() {
        Sensor sensor = sensor(EventType.HIGH_WIND, 1.5);
        eventManager.setCurrentTick(4);

        sensor.measure(WeatherType.WINDY);

        assertEquals(1, received.size());
        Event e = received.get(0);
        assertEquals(EventType.HIGH_WIND, e.getType());
        assertEquals(EventPriority.HIGH, e.getPriority());
        assertSame(sensor, e.getSource());
        assertEquals(4, e.getCreatedAtTick());
    }

    @Test
    void weatherUpToThresholdIsIgnored() {
        Sensor sensor = sensor(EventType.HIGH_WIND, 2);

        sensor.measure(WeatherType.SUNNY);
        sensor.measure(WeatherType.RAINY);
        sensor.measure(WeatherType.WINDY);

        assertTrue(received.isEmpty());
    }

    @Test
    void staysQuietWhileWeatherRemainsAboveThreshold() {
        Sensor sensor = sensor(EventType.HIGH_WIND, 1);

        sensor.measure(WeatherType.WINDY);
        sensor.measure(WeatherType.STORMY);
        sensor.measure(WeatherType.WINDY);

        assertEquals(1, received.size());
    }

    @Test
    void reportsAgainAfterWeatherCalmsDown() {
        Sensor sensor = sensor(EventType.HIGH_WIND, 1);

        sensor.measure(WeatherType.STORMY);
        sensor.measure(WeatherType.SUNNY);
        sensor.measure(WeatherType.STORMY);

        assertEquals(2, received.size());
    }

    @Test
    void fireAlertIsCritical() {
        sensor(EventType.FIRE_ALERT, 0).measure(WeatherType.STORMY);

        assertEquals(EventPriority.CRITICAL, received.get(0).getPriority());
    }

    @Test
    void observerSubscribedTwiceIsNotifiedOnce() {
        Sensor sensor = sensor(EventType.HIGH_WIND, 1);
        sensor.subscribe(observer);

        sensor.measure(WeatherType.STORMY);

        assertEquals(1, received.size());
    }

    @Test
    void unsubscribedObserverIsNotNotified() {
        Sensor sensor = sensor(EventType.HIGH_WIND, 1);
        sensor.unsubscribe(observer);

        sensor.measure(WeatherType.STORMY);

        assertTrue(received.isEmpty());
    }

    @Test
    void eventManagerAsObserverQueuesTheEvent() {
        Sensor sensor = sensor(EventType.HIGH_WIND, 1);
        sensor.subscribe(eventManager);

        sensor.measure(WeatherType.STORMY);

        assertEquals(1, eventManager.getPendingCount());
    }

    @Test
    void subscribeRejectsNull() {
        Sensor sensor = sensor(EventType.HIGH_WIND, 1);

        assertThrows(NullPointerException.class, () -> sensor.subscribe(null));
    }
}
