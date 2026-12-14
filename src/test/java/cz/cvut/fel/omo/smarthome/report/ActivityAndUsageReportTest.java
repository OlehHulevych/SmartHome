package cz.cvut.fel.omo.smarthome.report;

import cz.cvut.fel.omo.smarthome.device.DeviceCategory;
import cz.cvut.fel.omo.smarthome.event.models.EventManager;
import cz.cvut.fel.omo.smarthome.inhabitant.models.Adult;
import cz.cvut.fel.omo.smarthome.simulation.ActivityLog;
import cz.cvut.fel.omo.smarthome.simulation.SimulationEngine;
import cz.cvut.fel.omo.smarthome.usable.enums.SportType;
import cz.cvut.fel.omo.smarthome.usable.models.SportsEquipment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ActivityAndUsageReportTest {

    @TempDir
    Path directory;

    private final EventManager eventManager = new EventManager();
    private final ActivityLog log = new ActivityLog();
    private final SimulationEngine sim = new SimulationEngine(null, eventManager, log, null, List.of());

    private Adult adult(String name) {
        return new Adult(name, null, eventManager, Set.of(), log);
    }

    private static SportsEquipment equipment(SportType type) {
        return new SportsEquipment(type, DeviceCategory.values()[0]);
    }

    private String report() {
        return new ActivityAndUsageReport(directory).generateReport(sim);
    }

    @Test
    void reportWithoutAnyUse() {
        assertTrue(report().contains("Usage by person:\n\nUsage by device and equipment:\n"));
    }

    @Test
    void countsUsesByPersonAndByItem() {
        Adult anna = adult("Anna");
        Adult bob = adult("Bob");
        SportsEquipment bike = equipment(SportType.BIKE);
        SportsEquipment ball = equipment(SportType.BALL);
        log.record(bob, bike);
        log.record(anna, bike);
        log.record(anna, bike);
        log.record(anna, ball);

        String report = report();

        assertTrue(report.contains("Usage by person:\n  Anna\n    BALL: 1\n    BIKE: 2\n  Bob\n    BIKE: 1\n"));
        assertTrue(report.contains("Usage by device and equipment:\n  BALL: 1\n  BIKE: 3\n"));
    }

    @Test
    void itemsWithTheSameNameAreAddedUp() {
        Adult anna = adult("Anna");
        log.record(anna, equipment(SportType.BALL));
        log.record(anna, equipment(SportType.BALL));

        assertTrue(report().contains("    BALL: 2\n"));
    }

    @Test
    void savesTheReportToFile() {
        report();

        assertTrue(Files.exists(directory.resolve("ActivityAndUsageReport.txt")));
    }
}
