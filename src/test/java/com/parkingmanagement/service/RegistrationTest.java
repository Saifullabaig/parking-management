package com.parkingmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.NoSuchElementException;
import java.util.Scanner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.parkingmanagement.exception.CarNotFoundException;
import com.parkingmanagement.exception.ParkingLotEmptyException;
import com.parkingmanagement.exception.ParkingSlotFullException;

/** Exercises registration() end to end through its Scanner input. */
class RegistrationTest {

    @BeforeEach
    void resetSharedState() {
        ParkingManagementService.parkingList.clear();
    }

    private static ParkingManagementService serviceWithInput(int slots, String input) {
        ParkingManagementService.slotSize = slots;
        return new ParkingManagementService(new Scanner(input));
    }

    @Test
    void parksCarsInSequentialSlotsStartingAtOne() throws ParkingSlotFullException {
        ParkingManagementService service = serviceWithInput(3, "KA-01 White\nKA-02 Black\n");

        service.registration();
        service.registration();

        assertEquals(2, ParkingManagementService.parkingList.size());
        assertEquals(1, ParkingManagementService.parkingList.get(0).getSlotNumber());
        assertEquals("ka-01", ParkingManagementService.parkingList.get(0).getNumberPlate());
        assertEquals("white", ParkingManagementService.parkingList.get(0).getCarColour());
        assertEquals(2, ParkingManagementService.parkingList.get(1).getSlotNumber());
        assertTrue(service.parkingStatus[0]);
        assertTrue(service.parkingStatus[1]);
        assertFalse(service.parkingStatus[2]);
    }

    @Test
    void refusesToParkWhenLotIsFull() throws ParkingSlotFullException {
        ParkingManagementService service = serviceWithInput(1, "KA-01 white KA-02 black");
        service.registration();

        ParkingSlotFullException ex = assertThrows(ParkingSlotFullException.class, service::registration);
        assertEquals("Sorry, parking lot is full", ex.getMessage());
        assertEquals(1, ParkingManagementService.parkingList.size());
    }

    @Test
    void reusesLowestFreedSlot() throws Exception {
        ParkingManagementService service = serviceWithInput(3, "a red b blue c green d white");
        service.registration();
        service.registration();
        service.registration();

        service.pickUp("a");
        service.registration();

        assertEquals(1, ParkingManagementService.parkingList.get(2).getSlotNumber());
        assertEquals("d", ParkingManagementService.parkingList.get(2).getNumberPlate());
    }

    @Test
    void endOfInputIsNotMisreportedAsFull() {
        // Previously every exception inside registration() became "parking lot is full".
        ParkingManagementService service = serviceWithInput(2, "KA-01");

        assertThrows(NoSuchElementException.class, service::registration);
        assertEquals(0, ParkingManagementService.parkingList.size());
    }

    @Test
    void pickUpFromEmptyLotAfterLastCarLeaves() throws Exception {
        ParkingManagementService service = serviceWithInput(1, "KA-01 white");
        service.registration();
        service.pickUp("ka-01");

        assertFalse(service.parkingStatus[0]);
        assertThrows(ParkingLotEmptyException.class, () -> service.pickUp("ka-01"));
        assertThrows(CarNotFoundException.class, () -> service.getCarsByColour("white"));
    }
}
