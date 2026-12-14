package cz.cvut.fel.omo.smarthome.report;

import cz.cvut.fel.omo.smarthome.event.enums.EventPriority;
import cz.cvut.fel.omo.smarthome.event.enums.EventType;
import cz.cvut.fel.omo.smarthome.event.interfaces.EventSource;
import cz.cvut.fel.omo.smarthome.event.models.Event;
import cz.cvut.fel.omo.smarthome.event.models.EventManager;
import cz.cvut.fel.omo.smarthome.house.Room;
import cz.cvut.fel.omo.smarthome.inhabitant.models.Adult;
import cz.cvut.fel.omo.smarthome.simulation.ActivityLog;
import cz.cvut.fel.omo.smarthome.simulation.SimulationEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class EventReportTest {

    @TempDir
    Path directory;

    private final EventManager eventManager = new EventManager();
    private final ActivityLog activityLog = new ActivityLog();
    private SimulationEngine sim;

    @BeforeEach
    void createSimulation() {
        sim = new SimulationEngine(null, eventManager, activityLog, null, List.of());
        eventManager.setHandlerChain(null);
    }

    private static EventSource source(String name) {
        return new EventSource() {
            @Override
            public String getSourceName() {
                return name;
            }

            @Override
            public Room getLocation() {
                return null;
            }
        };
    }

    private Event dispatch(EventType type, String sourceName, int tick) {
        Event e = new Event(type, EventPriority.HIGH, source(sourceName), null, null, tick);
        eventManager.publish(e);
        eventManager.dispatchPending();
        return e;
    }

    private String report() {
        return new EventReport(directory).generateReport(sim);
    }

    @Test
    void reportWithoutEvents() {
        assertTrue(report().contains("Total events: 0\n"));
    }

    @Test
    void countsEventsByTypeAndSource() {
        dispatch(EventType.BABY_CRY, "Max", 1);
        dispatch(EventType.BABY_CRY, "Max", 2);
        dispatch(EventType.HIGH_WIND, "wind sensor", 3);

        String report = report();

        assertTrue(report.contains("Total events: 3\n"));
        assertTrue(report.contains("Events by type:\n  HIGH_WIND: 1\n  BABY_CRY: 2\n"));
        assertTrue(report.contains("Events by source:\n  Max: 2\n  wind sensor: 1\n"));
    }

    @Test
    void showsWhoHandledAnEvent() {
        Adult anna = new Adult("Anna", null, eventManager, Set.of(), activityLog);
        dispatch(EventType.BABY_CRY, "Max", 4).markHandled(anna);
        dispatch(EventType.PET_MISCHIEF, "Rex", 5);

        String report = report();

        assertTrue(report.contains("    tick 4, HIGH, from Max, handled by Anna\n"));
        assertTrue(report.contains("    tick 5, HIGH, from Rex, not handled\n"));
    }

    @Test
    void savesTheReportToFile() {
        report();

        assertTrue(Files.exists(directory.resolve("EventReport.txt")));
    }
}
