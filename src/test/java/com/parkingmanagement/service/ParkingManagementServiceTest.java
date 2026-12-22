package com.parkingmanagement.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import com.parkingmanagement.exception.CarNotFoundException;
import com.parkingmanagement.exception.ParkingLotEmptyException;
import com.parkingmanagement.exception.ParkingSlotFullException;

/**
 * Unit tests for {@link ParkingManagementService} operations other than parking itself
 * (see {@link RegistrationTest}). Every test builds its own lot, so order never matters.
 */
class ParkingManagementServiceTest {

    /** Returns a lot of the given size with one car parked per "number colour" pair. */
    private static ParkingManagementService lotWith(int slots, String... cars) throws Exception {
        ParkingManagementService lot =
                new ParkingManagementService(slots, new Scanner(String.join(" ", cars)));
        for (int i = 0; i < cars.length; i++) {
            lot.registration();
        }
        return lot;
    }

    /** A 3-slot lot with a blue car in slot 1 and a green one in slot 2. */
    private static ParkingManagementService blueAndGreen() throws Exception {
        return lotWith(3, "ka-07-2913 blue", "ka-07-2914 green");
    }

    @Test
    @DisplayName("Two lots do not share cars or size")
    void lotsAreIndependent() throws Exception {
        ParkingManagementService first = lotWith(1, "ka-07-2913 blue");
        ParkingManagementService second = lotWith(2);

        assertEquals(1, first.parkingList.size());
        assertEquals(0, second.parkingList.size());
        assertEquals(0, first.getSlot());
        assertEquals(1, second.getSlot());
    }

    @Test
    @DisplayName("registration() throws ParkingSlotFullException when cars already fill the lot")
    void registrationRejectsCarWhenFull() throws Exception {
        ParkingManagementService lot = lotWith(2, "ka-07-2913 blue", "ka-07-2914 green");
        assertThrows(ParkingSlotFullException.class, lot::registration);
    }

    @Test
    @DisplayName("getSlot() returns the lowest free slot")
    void getSlotReturnsLowestFreeSlot() throws Exception {
        assertEquals(3, blueAndGreen().getSlot());
    }

    @Test
    @DisplayName("getSlot() returns 0 when every slot is occupied")
    void getSlotReturnsZeroWhenFull() throws Exception {
        assertEquals(0, lotWith(1, "ka-07-2913 blue").getSlot());
    }

    @Test
    @DisplayName("updateStatus() marks a 1-based slot occupied at index slot - 1")
    void updateStatusMarksSlotOccupied() throws Exception {
        ParkingManagementService lot = lotWith(1);
        lot.updateStatus(1, true);
        assertTrue(lot.parkingStatus[0]);
    }

    @Test
    @DisplayName("updateStatus() marks a 1-based slot free")
    void updateStatusMarksSlotFree() throws Exception {
        ParkingManagementService lot = lotWith(1, "ka-07-2913 blue");
        lot.updateStatus(1, false);
        assertFalse(lot.parkingStatus[0]);
    }

    @Test
    @DisplayName("pickUp() removes the matching car")
    void pickUpRemovesCar() throws Exception {
        ParkingManagementService lot = blueAndGreen();
        lot.pickUp("ka-07-2913");
        assertEquals(1, lot.parkingList.size());
        assertEquals("ka-07-2914", lot.parkingList.get(0).getNumberPlate());
    }

    @Test
    @DisplayName("pickUp() throws CarNotFoundException for an unknown number plate")
    void pickUpRejectsUnknownCar() throws Exception {
        ParkingManagementService lot = blueAndGreen();
        assertThrows(CarNotFoundException.class, () -> lot.pickUp("ka-07-2919"));
    }

    @Test
    @DisplayName("pickUp() throws ParkingLotEmptyException when no cars are parked")
    void pickUpRejectsEmptyLot() throws Exception {
        ParkingManagementService lot = lotWith(2);
        assertThrows(ParkingLotEmptyException.class, () -> lot.pickUp("ka-07-2919"));
    }

    @Test
    @DisplayName("getCarsByColour() throws CarNotFoundException when no car has the colour")
    void getCarsByColourRejectsUnknownColour() throws Exception {
        ParkingManagementService lot = blueAndGreen();
        assertThrows(CarNotFoundException.class, () -> lot.getCarsByColour("red"));
    }

    @Test
    @DisplayName("getCarsByColour() succeeds when a car has the colour")
    void getCarsByColourFindsCar() throws Exception {
        ParkingManagementService lot = blueAndGreen();
        assertDoesNotThrow(() -> lot.getCarsByColour("blue"));
    }

    @Test
    @DisplayName("getSlotByCarNumber() succeeds for a parked car")
    void getSlotByCarNumberFindsCar() throws Exception {
        ParkingManagementService lot = blueAndGreen();
        assertDoesNotThrow(() -> lot.getSlotByCarNumber("ka-07-2914"));
    }

    @Test
    @DisplayName("getSlotByCarNumber() throws CarNotFoundException for an unknown number plate")
    void getSlotByCarNumberRejectsUnknownCar() throws Exception {
        ParkingManagementService lot = blueAndGreen();
        assertThrows(CarNotFoundException.class, () -> lot.getSlotByCarNumber("ka-07-2918"));
    }

    @Test
    @DisplayName("getSlotsByCarColour() throws CarNotFoundException when no car has the colour")
    void getSlotsByCarColourRejectsUnknownColour() throws Exception {
        ParkingManagementService lot = blueAndGreen();
        assertThrows(CarNotFoundException.class, () -> lot.getSlotsByCarColour("red"));
    }

    @Test
    @DisplayName("parkingStatus() lists cars by slot number after a slot is reused, then empty slots")
    void statusListsCarsBySlot() throws Exception {
        ParkingManagementService lot = lotWith(4, "a red", "b blue", "c green d white");
        lot.pickUp("a");
        lot.registration();

        assertEquals(List.of(
                "Parking lot status..............................",
                "Slot No. Car Number    Colour",
                "1        d    white",
                "2        b    blue",
                "3        c    green",
                "Slot number 4 is empty"), printedBy(lot::parkingStatus));
    }

    /** Runs an operation and returns the lines it printed. */
    private static List<String> printedBy(Executable operation) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
        try {
            assertDoesNotThrow(operation);
        } finally {
            System.setOut(originalOut);
        }
        return captured.toString(StandardCharsets.UTF_8).lines().toList();
    }

    @Test
    @DisplayName("getSlotsByCarColour() prints the slot of every car with the colour")
    void getSlotsByCarColourPrintsSlots() throws Exception {
        ParkingManagementService lot = lotWith(3, "a white", "b black", "c white");
        assertEquals(List.of("Slots with Cars colour white are ", "1", "3"),
                printedBy(() -> lot.getSlotsByCarColour("white")));
    }
}
