package com.transport.disruption;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DisruptionCsvStoreTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void load_missingFile_returnsEmptyList() throws IOException {

        Path csvFile = temporaryDirectory.resolve("missing.csv");

        assertTrue(DisruptionCsvStore.load(csvFile).isEmpty());
    }

    @Test
    void saveAndLoad_complexCsvFields_preservesCommasQuotesAndNewlines()
            throws IOException {

        Path csvFile = temporaryDirectory.resolve("data/disruptions.csv");

        Disruption original = new Disruption(
            "D-001",
            "LRT-01",
            "LRT, Red Line",
            "Signal \"fault\", reported near station\nService team notified.",
            25,
            true
        );

        DisruptionCsvStore.save(csvFile, List.of(original));

        List<Disruption> loaded = DisruptionCsvStore.load(csvFile);

        assertEquals(List.of(original), loaded);
    }

    @Test
    void saveAndLoad_resolvedRecord_preservesResolvedStatus() throws IOException {

        Path csvFile = temporaryDirectory.resolve("disruptions.csv");

        Disruption resolved = new Disruption(
            "D-009",
            "MRT-02",
            "MRT Blue Line",
            "Track inspection completed",
            10,
            false
        );

        DisruptionCsvStore.save(csvFile, List.of(resolved));

        assertEquals(
            List.of(resolved),
            DisruptionCsvStore.load(csvFile)
        );
    }

    @Test
    void save_emptyList_writesHeaderAndLoadsAsEmpty() throws IOException {

        Path csvFile = temporaryDirectory.resolve("empty.csv");

        DisruptionCsvStore.save(csvFile, List.of());

        assertTrue(Files.exists(csvFile));
        assertTrue(DisruptionCsvStore.load(csvFile).isEmpty());
    }

    @Test
    void load_invalidHeader_throwsIOException() throws IOException {

        Path csvFile = temporaryDirectory.resolve("invalid.csv");

        Files.writeString(csvFile, "wrong,header\n");

        assertThrows(
            IOException.class,
            () -> DisruptionCsvStore.load(csvFile)
        );
    }
}
