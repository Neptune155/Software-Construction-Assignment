package com.transport.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class JourneyPlannerCLITest {

    private String runApplication(String input) {
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream capturedOutput = new ByteArrayOutputStream();

        try {
            System.setIn(new ByteArrayInputStream(
                input.getBytes(StandardCharsets.UTF_8)
            ));
            System.setOut(new PrintStream(
                capturedOutput, true, StandardCharsets.UTF_8
            ));

            new JourneyPlannerCLI().start();

            return capturedOutput.toString(StandardCharsets.UTF_8);
        } finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }
    }

    @Test
    void start_exitAtOrigin_printsWelcomeAndFarewell() {
        String output = runApplication("0\n");

        assertAll(
            () -> assertTrue(output.contains(
                "SMART PUBLIC TRANSPORT JOURNEY PLANNER"
            )),
            () -> assertTrue(output.contains("AVAILABLE STATIONS")),
            () -> assertTrue(output.contains(
                "Thank you for using Smart Public Transport Journey Planner!"
            ))
        );
    }

    @Test
    void start_unknownStationThenExit_displaysValidationMessage() {
        String output = runApplication("Unknown Station\n0\n");

        assertTrue(output.contains(
            "Invalid station. Please enter a valid station ID or station name."
        ));
        assertTrue(output.contains("Thank you for using"));
    }

    @Test
    void start_sameOriginAndDestination_displaysValidationMessage() {
        String output = runApplication("KL Sentral\nKL Sentral\n0\n");

        assertTrue(output.contains(
            "Error: Origin and destination cannot be the same."
        ));
        assertTrue(output.contains("Thank you for using"));
    }

    @Test
    void start_backFromPreference_returnsToStationSelection() {
        String output = runApplication(
            "KL Sentral\nBukit Bintang\n0\n0\n"
        );

        assertTrue(output.contains("JOURNEY PREFERENCES"));
        assertTrue(output.contains("AVAILABLE STATIONS"));
        assertTrue(output.contains("Thank you for using"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "2", "3", "4"})
    void start_validPreference_displaysJourneyResults(String preference) {
        String output = runApplication(
            "KL Sentral\nBukit Bintang\n" + preference + "\nN\n"
        );

        assertAll(
            () -> assertTrue(output.contains("JOURNEY RESULTS")),
            () -> assertTrue(output.contains("From: KL Sentral")),
            () -> assertTrue(output.contains("To: Bukit Bintang")),
            () -> assertTrue(output.contains("JOURNEY OPTION")),
            () -> assertTrue(output.contains("Thank you for using"))
        );
    }

    @Test
    void start_invalidContinueAnswer_requestsValidResponse() {
        String output = runApplication(
            "KL Sentral\nBukit Bintang\n1\nmaybe\nN\n"
        );

        assertTrue(output.contains(
            "Invalid input. Please enter Y or N."
        ));
        assertTrue(output.contains("Thank you for using"));
    }

    @Test
    void start_stationNamesWithDifferentCase_findsStations() {
        String output = runApplication(
            "kl sentral\nbukit bintang\n1\nN\n"
        );

        assertTrue(output.contains("From: KL Sentral"));
        assertTrue(output.contains("To: Bukit Bintang"));
        assertTrue(output.contains("JOURNEY RESULTS"));
    }
}
