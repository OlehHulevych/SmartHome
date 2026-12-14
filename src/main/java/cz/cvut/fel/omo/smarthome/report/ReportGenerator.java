package cz.cvut.fel.omo.smarthome.report;

import cz.cvut.fel.omo.smarthome.simulation.SimulationEngine;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Base class of all text reports, built on the Template Method pattern: every report is
 * a header, a body and a footer, and is saved to a text file. Subclasses provide the
 * body and may adjust the header and the footer.
 */
public abstract class ReportGenerator {

    private final Path outputDirectory;

    /**
     * Creates a generator that saves its reports into the {@code reports} directory.
     */
    protected ReportGenerator() {
        this(Path.of("reports"));
    }

    /**
     * Creates a generator that saves its reports into the given directory.
     *
     * @param outputDirectory directory for the report file, created if it does not exist
     */
    protected ReportGenerator(Path outputDirectory) {
        this.outputDirectory = Objects.requireNonNull(outputDirectory, "outputDirectory");
    }

    /**
     * Builds the report and saves it to a file named after the report class, replacing
     * an older one.
     *
     * @param sim the simulation to report on
     * @return the text of the report
     * @throws UncheckedIOException if the report cannot be saved
     */
    public final String generateReport(SimulationEngine sim) {
        Objects.requireNonNull(sim, "sim");
        String content = buildHeader(sim) + buildBody(sim) + buildFooter(sim);
        saveToFile(content);
        return content;
    }

    /**
     * Builds the beginning of the report.
     *
     * @param sim the simulation to report on
     * @return the header text
     */
    protected String buildHeader(SimulationEngine sim) {
        return "=== " + getClass().getSimpleName() + " ===\n"
                + "Simulation tick: " + sim.getCurrentTick() + "\n\n";
    }

    /**
     * Builds the content of the report.
     *
     * @param sim the simulation to report on
     * @return the body text
     */
    protected abstract String buildBody(SimulationEngine sim);

    /**
     * Builds the end of the report.
     *
     * @param sim the simulation to report on
     * @return the footer text
     */
    protected String buildFooter(SimulationEngine sim) {
        return "\n=== End of report ===\n";
    }

    private void saveToFile(String content) {
        Path file = outputDirectory.resolve(getClass().getSimpleName() + ".txt");
        try {
            Files.createDirectories(outputDirectory);
            Files.writeString(file, content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot save report to " + file, e);
        }
    }
}
