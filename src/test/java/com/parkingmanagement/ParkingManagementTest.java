package com.parkingmanagement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Console-level behaviour of {@link ParkingManagement}: lot sizing and running a whole
 * session from piped input. {@code System.in}/{@code System.out} are swapped per test
 * and restored afterwards.
 */
class ParkingManagementTest {

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private final ByteArrayOutputStream captured = new ByteArrayOutputStream();

    @BeforeEach
    void captureConsole() {
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreConsole() {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    private String output() {
        return captured.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("Lot size prompt rejects non-numeric, negative and zero input, then accepts 4")
    void slotRegistrationRetriesAfterInvalidAndNonPositiveInput() {
        assertEquals(4, ParkingManagement.slotRegistration(new Scanner("abc -2 0 4")));
        assertEquals(3, output().split("Please enter a valid number", -1).length - 1);
    }

    @Test
    @DisplayName("Lot size prompt returns 0 when input ends")
    void slotRegistrationReportsEndOfInput() {
        assertEquals(0, ParkingManagement.slotRegistration(new Scanner("")));
    }

    @Test
    @DisplayName("A piped session runs every command in order and ends at end of input")
    void pipedSessionIsProcessedAndEndOfInputTerminates() {
        // Regression: separate readers on System.in swallowed piped input, and
        // end of input made the menu loop spin forever.
        String session = "2\n1\nKA-01 white\n1\nKA-02 black\n3\n4\nka-02\n2\nKA-01\n";
        String out = runSession(session);

        assertTrue(out.contains("Successfully created 2 parking lots"), out);
        assertTrue(out.contains("Slot Number=1"), out);
        assertTrue(out.contains("Slot Number=2"), out);
        assertTrue(out.contains("Car is parked in slot number 2"), out);
        assertTrue(out.contains("Leave 1"), out);
    }

    @Test
    @DisplayName("Parking the same car twice prints an error and the session carries on")
    void duplicateCarIsReportedAndSessionContinues() {
        String out = runSession("2\n1\nKA-01 white\n1\nka-01\n4\nka-01\n");

        assertTrue(out.contains("Car with this number is already parked"), out);
        assertTrue(out.contains("Car is parked in slot number 1"), out);
    }

    /** Runs {@code main} on the given input and returns everything it printed. */
    private String runSession(String session) {
        System.setIn(new ByteArrayInputStream(session.getBytes(StandardCharsets.UTF_8)));
        assertTimeoutPreemptively(Duration.ofSeconds(5), () -> ParkingManagement.main(new String[0]));
        return output();
    }

    @Test
    @DisplayName("A non-numeric menu choice shows the menu again instead of ending the session")
    void nonNumericMenuChoiceRepromptsAndContinues() {
        String out = runSession("1\nabc\n1\nKA-01 white\n");

        assertTrue(out.contains("Please Enter a valid number"), out);
        assertTrue(out.contains("Slot Number=1"), out);
    }
}
