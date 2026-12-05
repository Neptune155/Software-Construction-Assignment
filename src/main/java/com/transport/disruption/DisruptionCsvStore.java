package com.transport.disruption;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Reads and writes disruption records using UTF-8 CSV.
 *
 * The CSV format is:
 * id,routeId,routeName,description,delayMinutes,active
 *
 * Text fields are quoted and embedded quotes are escaped by doubling them.
 * The reader supports commas, quotes, and line breaks inside quoted fields.
 */
public final class DisruptionCsvStore {

    private static final List<String> HEADER = List.of(
        "id",
        "routeId",
        "routeName",
        "description",
        "delayMinutes",
        "active"
    );

    private DisruptionCsvStore() {
        // Utility class.
    }

    /**
     * Loads all disruptions from the supplied CSV file.
     * A missing or empty file is treated as an empty store.
     */
    public static List<Disruption> load(Path csvFile) throws IOException {

        Objects.requireNonNull(csvFile, "csvFile");

        if (Files.notExists(csvFile)) {
            return List.of();
        }

        String content = Files.readString(
            csvFile,
            StandardCharsets.UTF_8
        );

        if (content.isEmpty()) {
            return List.of();
        }

        List<List<String>> rows = parseCsv(content);

        if (rows.isEmpty()) {
            return List.of();
        }

        List<String> header = new ArrayList<>(rows.get(0));

        // Handle a UTF-8 BOM if the file was edited by another program.
        if (!header.isEmpty() && header.get(0).startsWith("\uFEFF")) {
            header.set(0, header.get(0).substring(1));
        }

        if (!HEADER.equals(header)) {
            throw new IOException(
                "Invalid disruption CSV header. Expected: "
                    + String.join(",", HEADER)
            );
        }

        List<Disruption> disruptions = new ArrayList<>();
        Set<String> seenIds = new HashSet<>();

        for (int rowIndex = 1; rowIndex < rows.size(); rowIndex++) {

            List<String> row = rows.get(rowIndex);

            // Ignore completely blank lines between records.
            if (row.size() == 1 && row.get(0).isEmpty()) {
                continue;
            }

            if (row.size() != HEADER.size()) {
                throw new IOException(
                    "Invalid disruption CSV row " + (rowIndex + 1)
                        + ": expected " + HEADER.size()
                        + " columns but found " + row.size() + "."
                );
            }

            String id = row.get(0);
            String routeId = row.get(1);
            String routeName = row.get(2);
            String description = row.get(3);

            int delayMinutes;
            try {
                delayMinutes = Integer.parseInt(row.get(4));
            } catch (NumberFormatException exception) {
                throw new IOException(
                    "Invalid numeric delay on CSV row "
                        + (rowIndex + 1) + ".",
                    exception
                );
            }

            boolean active = parseBoolean(row.get(5));

            Disruption disruption;
            try {
                disruption = new Disruption(
                    id,
                    routeId,
                    routeName,
                    description,
                    delayMinutes,
                    active
                );
            } catch (IllegalArgumentException exception) {
                throw new IOException(
                    "Invalid disruption CSV row " + (rowIndex + 1)
                        + ": " + exception.getMessage(),
                    exception
                );
            }

            if (!seenIds.add(disruption.id())) {
                throw new IOException(
                    "Duplicate disruption ID on CSV row "
                        + (rowIndex + 1) + ": " + disruption.id()
                );
            }

            disruptions.add(disruption);
        }

        return List.copyOf(disruptions);
    }

    /**
     * Saves all supplied disruptions. The file is replaced atomically where
     * the file system supports it, reducing the risk of a partially written
     * CSV file if the application closes during a save.
     */
    public static void save(
            Path csvFile,
            List<Disruption> disruptions) throws IOException {

        Objects.requireNonNull(csvFile, "csvFile");
        Objects.requireNonNull(disruptions, "disruptions");

        Path absoluteFile = csvFile.toAbsolutePath();
        Path parent = absoluteFile.getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        Path temporaryFile = Files.createTempFile(
            parent,
            absoluteFile.getFileName().toString(),
            ".tmp"
        );

        boolean moved = false;

        try {
            try (BufferedWriter writer = Files.newBufferedWriter(
                    temporaryFile,
                    StandardCharsets.UTF_8)) {

                writer.write(String.join(",", HEADER));
                writer.newLine();

                Set<String> seenIds = new HashSet<>();

                for (Disruption disruption : disruptions) {

                    Objects.requireNonNull(
                        disruption,
                        "disruptions must not contain null records"
                    );

                    if (!seenIds.add(disruption.id())) {
                        throw new IOException(
                            "Duplicate disruption ID: " + disruption.id()
                        );
                    }

                    writeField(writer, disruption.id());
                    writer.write(',');
                    writeField(writer, disruption.routeId());
                    writer.write(',');
                    writeField(writer, disruption.routeName());
                    writer.write(',');
                    writeField(writer, disruption.description());
                    writer.write(',');
                    writer.write(Integer.toString(disruption.delayMinutes()));
                    writer.write(',');
                    writer.write(Boolean.toString(disruption.active()));
                    writer.newLine();
                }
            }

            try {
                Files.move(
                    temporaryFile,
                    absoluteFile,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(
                    temporaryFile,
                    absoluteFile,
                    StandardCopyOption.REPLACE_EXISTING
                );
            }

            moved = true;

        } finally {
            if (!moved) {
                Files.deleteIfExists(temporaryFile);
            }
        }
    }

    private static void writeField(
            BufferedWriter writer,
            String value) throws IOException {

        writer.write('"');
        writer.write(value.replace("\"", "\"\""));
        writer.write('"');
    }

    private static boolean parseBoolean(String value) throws IOException {

        if ("true".equalsIgnoreCase(value)) {
            return true;
        }

        if ("false".equalsIgnoreCase(value)) {
            return false;
        }

        throw new IOException(
            "Active status must be either true or false."
        );
    }

    /** RFC-4180-style parser supporting quoted commas, quotes and newlines. */
    private static List<List<String>> parseCsv(String content)
            throws IOException {

        List<List<String>> rows = new ArrayList<>();
        List<String> currentRow = new ArrayList<>();
        StringBuilder currentField = new StringBuilder();

        boolean insideQuotes = false;
        boolean quoteClosed = false;

        for (int i = 0; i < content.length(); i++) {

            char character = content.charAt(i);

            if (insideQuotes) {

                if (character == '"') {

                    if (i + 1 < content.length()
                            && content.charAt(i + 1) == '"') {
                        currentField.append('"');
                        i++;
                    } else {
                        insideQuotes = false;
                        quoteClosed = true;
                    }

                } else {
                    currentField.append(character);
                }

                continue;
            }

            if (quoteClosed) {

                if (character == ',') {
                    currentRow.add(currentField.toString());
                    currentField.setLength(0);
                    quoteClosed = false;

                } else if (character == '\n' || character == '\r') {
                    currentRow.add(currentField.toString());
                    addRowIfNotBlank(rows, currentRow);
                    currentRow = new ArrayList<>();
                    currentField.setLength(0);
                    quoteClosed = false;

                    if (character == '\r'
                            && i + 1 < content.length()
                            && content.charAt(i + 1) == '\n') {
                        i++;
                    }

                } else {
                    throw new IOException(
                        "Unexpected character after a quoted CSV field."
                    );
                }

                continue;
            }

            if (character == '"') {

                if (currentField.length() != 0) {
                    throw new IOException(
                        "Unexpected quote inside an unquoted CSV field."
                    );
                }

                insideQuotes = true;

            } else if (character == ',') {

                currentRow.add(currentField.toString());
                currentField.setLength(0);

            } else if (character == '\n' || character == '\r') {

                currentRow.add(currentField.toString());
                addRowIfNotBlank(rows, currentRow);
                currentRow = new ArrayList<>();
                currentField.setLength(0);

                if (character == '\r'
                        && i + 1 < content.length()
                        && content.charAt(i + 1) == '\n') {
                    i++;
                }

            } else {
                currentField.append(character);
            }
        }

        if (insideQuotes) {
            throw new IOException("Unclosed quoted field in CSV file.");
        }

        if (quoteClosed || currentField.length() > 0 || !currentRow.isEmpty()) {
            currentRow.add(currentField.toString());
            addRowIfNotBlank(rows, currentRow);
        }

        return rows;
    }

    private static void addRowIfNotBlank(
            List<List<String>> rows,
            List<String> row) {

        boolean blank = row.size() == 1 && row.get(0).isEmpty();

        if (!blank) {
            rows.add(List.copyOf(row));
        }
    }
}
