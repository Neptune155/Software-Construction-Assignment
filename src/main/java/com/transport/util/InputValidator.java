package com.transport.util;

import com.transport.model.Stop;
import java.time.LocalTime;

/** Validates reusable input constraints for transport domain objects. */
public final class InputValidator {
    private InputValidator() { }

    /** Rejects null or blank strings. */
    public static void requireNonBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }

    /** Rejects identical stops by stop identifier. */
    public static void requireDifferentStops(Stop first, Stop second) {
        if (first == null || second == null || first.equals(second)) {
            throw new IllegalArgumentException("Origin and destination must differ");
        }
    }

    /** Checks a human-readable 24-hour time string. */
    public static void requireValidTime(String text) {
        requireNonBlank(text, "time");
        try { LocalTime.parse(text); }
        catch (java.time.format.DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid time: " + text, ex);
        }
    }
}
