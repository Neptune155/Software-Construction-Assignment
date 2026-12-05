package com.transport.disruption;

public record Disruption(
        String id,
        String routeId,
        String routeName,
        String description,
        int delayMinutes,
        boolean active) {

    public Disruption {

        id = requireText(id, "id");
        routeId = requireText(routeId, "routeId");
        routeName = requireText(routeName, "routeName");
        description = requireText(description, "description");

        if (description.length() > 100) {
            throw new IllegalArgumentException(
                "Description cannot exceed 100 characters."
            );
        }

        if (delayMinutes < 0 || delayMinutes > 240) {
            throw new IllegalArgumentException(
                "Delay must be between 0 and 240 minutes."
            );
        }
    }

    public Disruption resolved() {

        return new Disruption(
            id,
            routeId,
            routeName,
            description,
            delayMinutes,
            false
        );
    }

    private static String requireText(
            String value,
            String field) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                field + " must not be empty."
            );
        }

        return value.trim();
    }

    @Override
    public String toString() {

        return "[" + (active ? "ACTIVE" : "RESOLVED")
            + "] " + id
            + " | " + routeName
            + " | +" + delayMinutes
            + " min | " + description;
    }
}