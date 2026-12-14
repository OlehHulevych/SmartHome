package cz.cvut.fel.omo.smarthome.report;

import cz.cvut.fel.omo.smarthome.event.models.EventManager;
import cz.cvut.fel.omo.smarthome.simulation.ActivityLog;
import cz.cvut.fel.omo.smarthome.simulation.SimulationEngine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReportGeneratorTest {

    @TempDir
    Path directory;

    private static SimulationEngine engine() {
        return new SimulationEngine(null, new EventManager(), new ActivityLog(), null, List.of());
    }

    private static class SampleReport extends ReportGenerator {
        private final String body;

        SampleReport(Path outputDirectory, String body) {
            super(outputDirectory);
            this.body = body;
        }

        @Override
        protected String buildBody(SimulationEngine sim) {
            return body;
        }
    }

    @Test
    void reportConsistsOfHeaderBodyAndFooterInThisOrder() {
        String report = new SampleReport(directory, "the body").generateReport(engine());

        assertEquals("=== SampleReport ===\nSimulation tick: 0\n\nthe body\n=== End of report ===\n", report);
    }

    @Test
    void reportIsSavedToFileNamedAfterTheClass() throws IOException {
        String report = new SampleReport(directory, "Žaluzie").generateReport(engine());

        assertEquals(report, Files.readString(directory.resolve("SampleReport.txt")));
    }

    @Test
    void newReportReplacesTheOldFile() throws IOException {
        new SampleReport(directory, "a much longer first body").generateReport(engine());
        String second = new SampleReport(directory, "second").generateReport(engine());

        assertEquals(second, Files.readString(directory.resolve("SampleReport.txt")));
    }

    @Test
    void missingOutputDirectoryIsCreated() {
        Path nested = directory.resolve("a").resolve("b");

        new SampleReport(nested, "x").generateReport(engine());

        assertTrue(Files.exists(nested.resolve("SampleReport.txt")));
    }

    @Test
    void failureToSaveIsReported() throws IOException {
        Path notADirectory = Files.writeString(directory.resolve("file"), "x");

        SampleReport report = new SampleReport(notADirectory, "x");

        assertThrows(UncheckedIOException.class, () -> report.generateReport(engine()));
    }

    @Test
    void rejectsMissingSimulation() {
        SampleReport report = new SampleReport(directory, "x");

        assertThrows(NullPointerException.class, () -> report.generateReport(null));
    }
}
