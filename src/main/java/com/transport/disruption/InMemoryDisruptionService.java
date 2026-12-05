package com.transport.disruption;

import com.transport.model.Route;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class InMemoryDisruptionService
        implements DisruptionService {

    private static final Logger LOGGER =
        Logger.getLogger(InMemoryDisruptionService.class.getName());

    private static final int MAX_DELAY_MINUTES = 240;
    private static final int MAX_DESCRIPTION_LENGTH = 100;

    private final Object lock = new Object();

    private final List<Disruption> disruptions =
        new ArrayList<>();

    private final CopyOnWriteArrayList<DisruptionObserver> observers =
        new CopyOnWriteArrayList<>();

    // null means the service is intentionally running in memory-only mode.
    private final Path csvFile;

    // Accessed only while holding lock.
    private long nextId = 1;

    /**
     * Keeps the original in-memory-only behaviour for existing tests
     * and callers that use the no-argument constructor.
     */
    public InMemoryDisruptionService() {
        this.csvFile = null;
    }

    /**
     * Creates a persistent service and restores records from the CSV file.
     * A missing or empty CSV file starts with an empty disruption list.
     *
     * @throws UncheckedIOException if the existing CSV cannot be read.
     */
    public InMemoryDisruptionService(Path csvFile) {
        this.csvFile = Objects.requireNonNull(csvFile, "csvFile");

        try {
            List<Disruption> loaded = DisruptionCsvStore.load(csvFile);
            disruptions.addAll(loaded);
            nextId = determineNextId(loaded);
        } catch (IOException exception) {
            throw new UncheckedIOException(
                "Unable to load disruption records from "
                    + csvFile.toAbsolutePath()
                    + ". Check that the CSV file is readable and valid.",
                exception
            );
        }
    }

    @Override
    public Disruption reportDisruption(
            Route route,
            String description,
            int delayMinutes) {

        Objects.requireNonNull(route, "route");

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                "Description must not be empty."
            );
        }

        String cleanDescription = description.trim();

        if (cleanDescription.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException(
                "Description cannot exceed 100 characters."
            );
        }

        if (delayMinutes < 0 || delayMinutes > MAX_DELAY_MINUTES) {
            throw new IllegalArgumentException(
                "Delay must be between 0 and 240 minutes."
            );
        }

        Disruption disruption;

        synchronized (lock) {
            if (nextId <= 0 || nextId == Long.MAX_VALUE) {
                throw new IllegalStateException(
                    "No further disruption IDs can be generated safely."
                );
            }

            String id = String.format(
                Locale.ROOT,
                "D-%03d",
                nextId
            );

            disruption = new Disruption(
                id,
                route.getRouteId(),
                route.getName(),
                cleanDescription,
                delayMinutes,
                true
            );

            // Persist the proposed state before changing memory or notifying
            // observers. If saving fails, the ID and in-memory list stay intact.
            List<Disruption> updated = new ArrayList<>(disruptions);
            updated.add(disruption);
            saveIfConfigured(updated);

            disruptions.add(disruption);
            nextId++;
        }

        notifyObservers(disruption);
        return disruption;
    }

    @Override
    public List<Disruption> getDisruptions() {
        synchronized (lock) {
            return List.copyOf(disruptions);
        }
    }

    @Override
    public boolean resolveDisruption(String id) {
        if (id == null || id.isBlank()) {
            return false;
        }

        Disruption resolved = null;

        synchronized (lock) {
            for (int i = 0; i < disruptions.size(); i++) {
                Disruption current = disruptions.get(i);

                if (current.id().equals(id.trim())) {
                    if (!current.active()) {
                        return false;
                    }

                    resolved = current.resolved();

                    // Persist the proposed state before changing memory.
                    List<Disruption> updated = new ArrayList<>(disruptions);
                    updated.set(i, resolved);
                    saveIfConfigured(updated);

                    disruptions.set(i, resolved);
                    break;
                }
            }
        }

        if (resolved == null) {
            return false;
        }

        notifyObservers(resolved);
        return true;
    }

    @Override
    public void subscribe(DisruptionObserver observer) {
        Objects.requireNonNull(observer, "observer");
        observers.addIfAbsent(observer);
    }

    @Override
    public void unsubscribe(DisruptionObserver observer) {
        if (observer != null) {
            observers.remove(observer);
        }
    }

    private void saveIfConfigured(List<Disruption> snapshot) {
        if (csvFile == null) {
            return;
        }

        try {
            DisruptionCsvStore.save(csvFile, snapshot);
        } catch (IOException exception) {
            throw new UncheckedIOException(
                "Unable to save disruption records to "
                    + csvFile.toAbsolutePath()
                    + ". Check the folder permissions and available disk space.",
                exception
            );
        }
    }

    /**
     * Continues the D-### sequence from the highest existing numeric ID.
     * IDs that do not follow the D-<digits> format are ignored.
     */
    private static long determineNextId(List<Disruption> existing) {
        long highest = 0;

        for (Disruption disruption : existing) {
            String id = disruption.id();

            if (!id.startsWith("D-")) {
                continue;
            }

            String suffix = id.substring(2);

            if (!suffix.matches("[0-9]+")) {
                continue;
            }

            try {
                highest = Math.max(highest, Long.parseLong(suffix));
            } catch (NumberFormatException exception) {
                throw new IllegalStateException(
                    "Disruption ID is too large to continue safely: " + id,
                    exception
                );
            }
        }

        if (highest == Long.MAX_VALUE) {
            throw new IllegalStateException(
                "The disruption ID sequence has reached its maximum value."
            );
        }

        return highest + 1;
    }

    private void notifyObservers(Disruption disruption) {
        for (DisruptionObserver observer : observers) {
            try {
                observer.onDisruptionChanged(disruption);
            } catch (RuntimeException exception) {
                LOGGER.log(
                    Level.WARNING,
                    "A disruption observer failed. "
                        + "Other observers will still be notified.",
                    exception
                );
            }
        }
    }
}