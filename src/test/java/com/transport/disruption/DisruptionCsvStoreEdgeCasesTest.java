package com.transport.disruption;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DisruptionCsvStoreEdgeCasesTest {

    @TempDir
    Path temporaryDirectory;

    private Path csvPath(String name) {
        return temporaryDirectory.resolve(name);
    }

    private String validHeader() {
        return "id,routeId,routeName,description,delayMinutes,active";
    }

    private String validRow(String id) {
        return "\"" + id + "\",\"R01\",\"LRT Line\",\"Signal fault\",15,true";
    }

    @Test
    void load_emptyFile_returnsEmptyList() throws IOException {
        Path file = csvPath("empty.csv");
        Files.createFile(file);

        assertTrue(DisruptionCsvStore.load(file).isEmpty());
    }

    @Test
    void load_blankLinesBetweenRecords_ignoresBlankLines()
            throws IOException {

        Path file = csvPath("blank-lines.csv");
        Files.writeString(
            file,
            validHeader() + "\r\n\r\n" + validRow("D-001")
                + "\r\n\r\n"
        );

        List<Disruption> loaded = DisruptionCsvStore.load(file);

        assertEquals(1, loaded.size());
        assertEquals("D-001", loaded.get(0).id());
    }

    @Test
    void load_utf8BomHeader_acceptsFile() throws IOException {
        Path file = csvPath("bom.csv");
        Files.writeString(
            file,
            "\uFEFF" + validHeader() + "\n" + validRow("D-001") + "\n"
        );

        assertEquals(1, DisruptionCsvStore.load(file).size());
    }

    @Test
    void load_duplicateIds_throwsIOException() throws IOException {
        Path file = csvPath("duplicate.csv");
        Files.writeString(
            file,
            validHeader() + "\n"
                + validRow("D-001") + "\n"
                + validRow("D-001") + "\n"
        );

        assertThrows(IOException.class, () -> DisruptionCsvStore.load(file));
    }

    @Test
    void load_invalidNumericDelay_throwsIOException() throws IOException {
        Path file = csvPath("invalid-delay.csv");
        Files.writeString(
            file,
            validHeader() + "\n"
                + "\"D-001\",\"R01\",\"LRT Line\",\"Signal fault\",many,true\n"
        );

        assertThrows(IOException.class, () -> DisruptionCsvStore.load(file));
    }

    @Test
    void load_invalidActiveStatus_throwsIOException() throws IOException {
        Path file = csvPath("invalid-status.csv");
        Files.writeString(
            file,
            validHeader() + "\n"
                + "\"D-001\",\"R01\",\"LRT Line\",\"Signal fault\",15,unknown\n"
        );

        assertThrows(IOException.class, () -> DisruptionCsvStore.load(file));
    }

    @Test
    void load_wrongColumnCount_throwsIOException() throws IOException {
        Path file = csvPath("wrong-columns.csv");
        Files.writeString(
            file,
            validHeader() + "\n"
                + "\"D-001\",\"R01\",\"LRT Line\",\"Signal fault\",15\n"
        );

        assertThrows(IOException.class, () -> DisruptionCsvStore.load(file));
    }

    @Test
    void load_unclosedQuotedField_throwsIOException() throws IOException {
        Path file = csvPath("unclosed-quote.csv");
        Files.writeString(
            file,
            validHeader() + "\n"
                + "\"D-001\",\"R01\",\"LRT Line\",\"unfinished,15,true"
        );

        assertThrows(IOException.class, () -> DisruptionCsvStore.load(file));
    }

    @Test
    void load_quoteInsideUnquotedField_throwsIOException()
            throws IOException {

        Path file = csvPath("quote-inside-unquoted.csv");
        Files.writeString(
            file,
            validHeader() + "\n"
                + "D-00\"1,\"R01\",\"LRT Line\",\"Signal fault\",15,true\n"
        );

        assertThrows(IOException.class, () -> DisruptionCsvStore.load(file));
    }

    @Test
    void load_characterAfterClosingQuote_throwsIOException()
            throws IOException {

        Path file = csvPath("after-quote.csv");
        Files.writeString(
            file,
            validHeader() + "\n"
                + "\"D-001\"x,\"R01\",\"LRT Line\",\"Signal fault\",15,true\n"
        );

        assertThrows(IOException.class, () -> DisruptionCsvStore.load(file));
    }

    @Test
    void load_invalidDisruptionValues_throwsIOException()
            throws IOException {

        Path file = csvPath("invalid-disruption.csv");
        Files.writeString(
            file,
            validHeader() + "\n"
                + "\"D-001\",\"R01\",\"LRT Line\",\"Signal fault\",241,true\n"
        );

        assertThrows(IOException.class, () -> DisruptionCsvStore.load(file));
    }

    @Test
    void save_duplicateIds_throwsIOException() {
        Path file = csvPath("duplicate-save.csv");
        Disruption record = new Disruption(
            "D-001", "R01", "LRT Line", "Signal fault", 15, true
        );

        assertThrows(
            IOException.class,
            () -> DisruptionCsvStore.save(file, List.of(record, record))
        );
    }

    @Test
    void save_nullRecord_throwsNullPointerException() {
        Path file = csvPath("null-record.csv");
        Disruption record = new Disruption(
            "D-001", "R01", "LRT Line", "Signal fault", 15, true
        );

        assertThrows(
            NullPointerException.class,
            () -> DisruptionCsvStore.save(file, Arrays.asList(record, null))
        );
    }

    @Test
    void load_nullPath_throwsNullPointerException() {
        assertThrows(
            NullPointerException.class,
            () -> DisruptionCsvStore.load(null)
        );
    }

    @Test
    void save_nullArguments_throwsNullPointerException() {
        assertAll(
            () -> assertThrows(
                NullPointerException.class,
                () -> DisruptionCsvStore.save(null, List.of())
            ),
            () -> assertThrows(
                NullPointerException.class,
                () -> DisruptionCsvStore.save(csvPath("null-list.csv"), null)
            )
        );
    }
}
