package com.transport.disruption;

import com.transport.model.Route;
import com.transport.model.Stop;
import com.transport.model.TransportMode;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryDisruptionPersistenceTest {

    @TempDir
    Path temporaryDirectory;

    private Route createRoute() {
        Stop first = new Stop(
            "PS1", "Persistence Station 1", 3.10, 101.60, true
        );
        Stop second = new Stop(
            "PS2", "Persistence Station 2", 3.20, 101.70, true
        );

        return new Route(
            "PR1",
            "Persistence LRT Line",
            TransportMode.LRT,
            List.of(first, second)
        );
    }

    @Test
    void constructor_missingCsv_startsEmptyAndCreatesFileOnReport()
            throws Exception {

        Path csvFile = temporaryDirectory.resolve("data/disruptions.csv");

        InMemoryDisruptionService service =
            new InMemoryDisruptionService(csvFile);

        assertTrue(service.getDisruptions().isEmpty());

        Disruption reported = service.reportDisruption(
            createRoute(), "Signal fault", 15
        );

        assertTrue(Files.exists(csvFile));
        assertEquals(List.of(reported), DisruptionCsvStore.load(csvFile));

        InMemoryDisruptionService restarted =
            new InMemoryDisruptionService(csvFile);

        assertEquals(List.of(reported), restarted.getDisruptions());
    }

    @Test
    void constructor_existingRecords_continuesAfterHighestNumericId()
            throws Exception {

        Path csvFile = temporaryDirectory.resolve("disruptions.csv");

        Disruption second = new Disruption(
            "D-002", "R02", "MRT Line", "Track inspection", 5, true
        );
        Disruption fifth = new Disruption(
            "D-005", "R05", "LRT Line", "Signal fault", 10, false
        );

        DisruptionCsvStore.save(csvFile, List.of(second, fifth));

        InMemoryDisruptionService service =
            new InMemoryDisruptionService(csvFile);

        Disruption next = service.reportDisruption(
            createRoute(), "New report", 20
        );

        assertEquals("D-006", next.id());
    }

    @Test
    void constructor_legacyAndMalformedIds_usesHighestValidNumericId()
            throws Exception {

        Path csvFile = temporaryDirectory.resolve("disruptions.csv");

        List<Disruption> existing = List.of(
            new Disruption(
                "LEGACY-01", "R01", "Old Line", "Legacy record", 5, true
            ),
            new Disruption(
                "D-abc", "R02", "Old Line", "Malformed numeric ID", 5, true
            ),
            new Disruption(
                "D-003", "R03", "Current Line", "Valid record", 5, true
            )
        );

        DisruptionCsvStore.save(csvFile, existing);

        InMemoryDisruptionService service =
            new InMemoryDisruptionService(csvFile);

        Disruption next = service.reportDisruption(
            createRoute(), "Next report", 10
        );

        assertEquals("D-004", next.id());
    }

    @Test
    void resolveDisruption_persistentRecord_survivesRestart()
            throws Exception {

        Path csvFile = temporaryDirectory.resolve("disruptions.csv");

        InMemoryDisruptionService service =
            new InMemoryDisruptionService(csvFile);

        Disruption reported = service.reportDisruption(
            createRoute(), "Train delay", 25
        );

        assertTrue(service.resolveDisruption(reported.id()));

        InMemoryDisruptionService restarted =
            new InMemoryDisruptionService(csvFile);

        assertEquals(1, restarted.getDisruptions().size());
        assertFalse(restarted.getDisruptions().get(0).active());
        assertFalse(restarted.resolveDisruption(reported.id()));
    }

    @Test
    void constructor_csvPathIsDirectory_throwsUncheckedIOException()
            throws Exception {

        Path directoryPath = temporaryDirectory.resolve("not-a-csv-file");
        Files.createDirectory(directoryPath);

        assertThrows(
            UncheckedIOException.class,
            () -> new InMemoryDisruptionService(directoryPath)
        );
    }

    @Test
    void reportDisruption_saveFails_keepsMemoryAndNextIdUnchanged()
            throws Exception {

        Path csvFile = temporaryDirectory.resolve("disruptions.csv");
        Files.createFile(csvFile);

        InMemoryDisruptionService service =
            new InMemoryDisruptionService(csvFile);

        Files.delete(csvFile);
        Files.createDirectory(csvFile);

        assertThrows(
            UncheckedIOException.class,
            () -> service.reportDisruption(
                createRoute(), "Cannot be saved", 10
            )
        );

        assertTrue(service.getDisruptions().isEmpty());

        Files.delete(csvFile);

        Disruption successful = service.reportDisruption(
            createRoute(), "Saved after recovery", 10
        );

        assertEquals("D-001", successful.id());
    }

    @Test
    void resolveDisruption_saveFails_keepsRecordActive()
            throws Exception {

        Path csvFile = temporaryDirectory.resolve("disruptions.csv");

        InMemoryDisruptionService service =
            new InMemoryDisruptionService(csvFile);

        Disruption reported = service.reportDisruption(
            createRoute(), "Signal fault", 10
        );

        Files.delete(csvFile);
        Files.createDirectory(csvFile);

        assertThrows(
            UncheckedIOException.class,
            () -> service.resolveDisruption(reported.id())
        );

        assertTrue(service.getDisruptions().get(0).active());

        Files.delete(csvFile);

        assertTrue(service.resolveDisruption(reported.id()));
        assertFalse(service.getDisruptions().get(0).active());
    }

    @Test
    void constructor_nullCsvPath_throwsNullPointerException() {
        assertThrows(
            NullPointerException.class,
            () -> new InMemoryDisruptionService((Path) null)
        );
    }
}
