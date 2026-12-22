package com.parkingmanagement.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.NoSuchElementException;
import java.util.Scanner;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.parkingmanagement.exception.CarNotFoundException;
import com.parkingmanagement.exception.DuplicateCarException;
import com.parkingmanagement.exception.ParkingLotEmptyException;
import com.parkingmanagement.exception.ParkingSlotFullException;

/**
 * Exercises {@link ParkingManagementService#registration()} end to end through its
 * Scanner input.
 */
class RegistrationTest {

    private static ParkingManagementService serviceWithInput(int slots, String input) {
        return new ParkingManagementService(slots, new Scanner(input));
    }

    @Test
    @DisplayName("Cars are parked in slots 1, 2, ... with plate and colour lower-cased")
    void parksCarsInSequentialSlotsStartingAtOne() throws Exception {
        ParkingManagementService service = serviceWithInput(3, "KA-01 White\nKA-02 Black\n");

        service.registration();
        service.registration();

        assertEquals(2, service.parkingList.size());
        assertEquals(1, service.parkingList.get(0).getSlotNumber());
        assertEquals("ka-01", service.parkingList.get(0).getNumberPlate());
        assertEquals("white", service.parkingList.get(0).getCarColour());
        assertEquals(2, service.parkingList.get(1).getSlotNumber());
        assertTrue(service.parkingStatus[0]);
        assertTrue(service.parkingStatus[1]);
        assertFalse(service.parkingStatus[2]);
    }

    @Test
    @DisplayName("A full lot rejects the next car and leaves the list unchanged")
    void refusesToParkWhenLotIsFull() throws Exception {
        ParkingManagementService service = serviceWithInput(1, "KA-01 white KA-02 black");
        service.registration();

        ParkingSlotFullException ex = assertThrows(ParkingSlotFullException.class, service::registration);
        assertEquals("Sorry, parking lot is full", ex.getMessage());
        assertEquals(1, service.parkingList.size());
    }

    @Test
    @DisplayName("A freed slot is reused before higher slots (lowest free slot first)")
    void reusesLowestFreedSlot() throws Exception {
        ParkingManagementService service = serviceWithInput(3, "a red b blue c green d white");
        service.registration();
        service.registration();
        service.registration();

        service.pickUp("a");
        service.registration();

        assertEquals(1, service.parkingList.get(2).getSlotNumber());
        assertEquals("d", service.parkingList.get(2).getNumberPlate());
    }

    @Test
    @DisplayName("End of input mid-registration propagates and records nothing")
    void endOfInputIsNotMisreportedAsFull() {
        // Previously every exception inside registration() became "parking lot is full".
        ParkingManagementService service = serviceWithInput(2, "KA-01");

        assertThrows(NoSuchElementException.class, service::registration);
        assertEquals(0, service.parkingList.size());
    }

    @Test
    @DisplayName("After the last car leaves, its slot is free and the lot reports empty")
    void pickUpFromEmptyLotAfterLastCarLeaves() throws Exception {
        ParkingManagementService service = serviceWithInput(1, "KA-01 white");
        service.registration();
        service.pickUp("ka-01");

        assertFalse(service.parkingStatus[0]);
        assertThrows(ParkingLotEmptyException.class, () -> service.pickUp("ka-01"));
        assertThrows(CarNotFoundException.class, () -> service.getCarsByColour("white"));
    }

    @Test
    @DisplayName("A registration that is already parked is rejected, whatever its case")
    void refusesDuplicateRegistration() throws Exception {
        ParkingManagementService service = serviceWithInput(3, "KA-01 white ka-01 KA-02 black");
        service.registration();

        DuplicateCarException ex = assertThrows(DuplicateCarException.class, service::registration);
        assertEquals("Car with this number is already parked", ex.getMessage());
        assertEquals(1, service.parkingList.size());

        // The colour is never asked for, so the next car's details are still in step.
        service.registration();
        assertEquals("ka-02", service.parkingList.get(1).getNumberPlate());
        assertEquals(2, service.parkingList.get(1).getSlotNumber());
    }

    @Test
    @DisplayName("A car that has left can park again")
    void acceptsReturningCar() throws Exception {
        ParkingManagementService service = serviceWithInput(1, "KA-01 white KA-01 white");
        service.registration();
        service.pickUp("ka-01");
        service.registration();

        assertEquals(1, service.parkingList.size());
    }
}
