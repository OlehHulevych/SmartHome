package cz.cvut.fel.omo.smarthome.report;

import cz.cvut.fel.omo.smarthome.event.interfaces.EventSource;
import cz.cvut.fel.omo.smarthome.simulation.SimulationEngine;
import cz.cvut.fel.omo.smarthome.usable.interfaces.Usable;
import cz.cvut.fel.omo.smarthome.usable.models.SportsEquipment;

import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;

/**
 * Report of how often each person used each device and piece of sports equipment.
 */
public class ActivityAndUsageReport extends ReportGenerator {

    /**
     * Creates a report that is saved into the {@code reports} directory.
     */
    public ActivityAndUsageReport() {
        super();
    }

    /**
     * Creates a report that is saved into the given directory.
     *
     * @param outputDirectory directory for the report file
     */
    public ActivityAndUsageReport(Path outputDirectory) {
        super(outputDirectory);
    }

    @Override
    protected String buildBody(SimulationEngine sim) {
        Map<String, Map<String, Integer>> byPerson = new TreeMap<>();
        Map<String, Integer> byUsable = new TreeMap<>();
        sim.getActivityLog().getUsages().forEach((person, counts) -> counts.forEach((usable, count) -> {
            String item = nameOf(usable);
            byPerson.computeIfAbsent(person.getSourceName(), name -> new TreeMap<>())
                    .merge(item, count, Integer::sum);
            byUsable.merge(item, count, Integer::sum);
        }));

        StringBuilder body = new StringBuilder("Usage by person:\n");
        byPerson.forEach((person, items) -> {
            body.append("  " + person + "\n");
            items.forEach((item, count) -> body.append("    " + item + ": " + count + "\n"));
        });
        body.append("\nUsage by device and equipment:\n");
        byUsable.forEach((item, count) -> body.append("  " + item + ": " + count + "\n"));
        return body.toString();
    }

    private static String nameOf(Usable u) {
        if (u instanceof SportsEquipment equipment) {
            return equipment.getType().name();
        }
        if (u instanceof EventSource source) {
            return source.getSourceName();
        }
        return u.getClass().getSimpleName();
    }
}
