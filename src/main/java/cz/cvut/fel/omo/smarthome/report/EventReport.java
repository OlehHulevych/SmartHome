package cz.cvut.fel.omo.smarthome.report;

import cz.cvut.fel.omo.smarthome.event.enums.EventType;
import cz.cvut.fel.omo.smarthome.event.models.Event;
import cz.cvut.fel.omo.smarthome.simulation.SimulationEngine;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Report of all events of the simulation: how many there were of each type and from each
 * source, and who handled them.
 */
public class EventReport extends ReportGenerator {

    /**
     * Creates a report that is saved into the {@code reports} directory.
     */
    public EventReport() {
        super();
    }

    /**
     * Creates a report that is saved into the given directory.
     *
     * @param outputDirectory directory for the report file
     */
    public EventReport(Path outputDirectory) {
        super(outputDirectory);
    }

    @Override
    protected String buildBody(SimulationEngine sim) {
        List<Event> events = sim.getEventLog();
        Map<EventType, List<Event>> byType = events.stream().collect(Collectors.groupingBy(
                Event::getType, () -> new EnumMap<>(EventType.class), Collectors.toList()));
        Map<String, Long> bySource = events.stream().collect(Collectors.groupingBy(
                e -> e.getSource().getSourceName(), TreeMap::new, Collectors.counting()));

        StringBuilder body = new StringBuilder("Total events: " + events.size() + "\n");
        body.append("\nEvents by type:\n");
        byType.forEach((type, list) -> body.append("  " + type + ": " + list.size() + "\n"));
        body.append("\nEvents by source:\n");
        bySource.forEach((source, count) -> body.append("  " + source + ": " + count + "\n"));
        body.append("\nDetails:\n");
        byType.forEach((type, list) -> {
            body.append("  " + type + "\n");
            list.forEach(e -> body.append("    " + describe(e) + "\n"));
        });
        return body.toString();
    }

    private static String describe(Event e) {
        String handled = e.isHandled()
                ? "handled by " + e.getHandledBy().getSourceName()
                : "not handled";
        return "tick " + e.getCreatedAtTick() + ", " + e.getPriority() + ", from "
                + e.getSource().getSourceName() + ", " + handled;
    }
}
