package com.parkingmanagement.service;


import com.parkingmanagement.exception.CarNotFoundException;
import com.parkingmanagement.exception.ParkingLotEmptyException;
import com.parkingmanagement.exception.ParkingSlotFullException;
import com.parkingmanagement.model.ParkedCars;
import com.parkingmanagement.service.ParkingManagementService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for {@link ParkingManagementService} operations other than full
 * console-driven registration (see {@link RegistrationTest}).
 *
 * <p>Caveat: the service keeps its car list and lot size in static fields, and several
 * tests here add cars without clearing the list first, so they rely on the static
 * state left by earlier tests. Assertions are written so they hold regardless of order.
 */
public class ParkingManagementServiceTest {

    private ParkingManagementService parkingManagementService = new ParkingManagementService();

    @Test
    @DisplayName("Shared parking list holds the cars added to it")
    public void registrationTests(){
        ParkingManagementService.parkingList.clear();
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2913","blue",1));
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2914","green",2));
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2915","white",3));
        assertEquals(3,ParkingManagementService.parkingList.size());
    }

    @Test
    @DisplayName("registration() throws ParkingSlotFullException when cars already fill the lot")
    public void registrationTestsException() throws ParkingSlotFullException{
        ParkingManagementService.slotSize = 2;
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2913","blue",1));
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2914","green",2));
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2813","white",1));
        Assertions.assertThrows( ParkingSlotFullException.class,() ->{
            parkingManagementService.registration();
        });
    }

    @Test
    @DisplayName("getSlot() returns a slot number for a lot with free slots")
    public void testSlotsNumber(){
        ParkingManagementService.slotSize = 2;
        Assertions.assertNotNull(parkingManagementService.getSlot());
    }

    @Test
    @DisplayName("getSlot() returns 0 when every slot is occupied")
    public void testNoSlotNumber(){
        ParkingManagementService.slotSize = 1;
        ParkingManagementService parkingManage = new ParkingManagementService();
        parkingManage.parkingStatus[0]=true;
        assertEquals(0,parkingManage.getSlot());
    }

    @Test
    @DisplayName("updateStatus() marks a 1-based slot occupied at index slot - 1")
    public void testUpdationSlotsPick(){
        ParkingManagementService.slotSize = 1;
        ParkingManagementService parkingManage = new ParkingManagementService();
        parkingManage.updateStatus(1,true);
        assertEquals(true,parkingManage.parkingStatus[0]);
    }

    @Test
    @DisplayName("updateStatus() marks a 1-based slot free")
    public void testUpdationSlotsFree(){
        ParkingManagementService.slotSize = 1;
        ParkingManagementService parkingManage = new ParkingManagementService();
        parkingManage.updateStatus(1,false);
        assertEquals(false,parkingManage.parkingStatus[0]);
    }

    @Test
    @DisplayName("pickUp() removes the matching car from the shared list")
    public void testPickingCar() throws CarNotFoundException, ParkingLotEmptyException {
        ParkingManagementService.slotSize = 2;
        ParkingManagementService park = new ParkingManagementService();
        ParkingManagementService.parkingList.clear();
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2913","blue",1));
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2914","green",2));
        park.pickUp("KA-07-2913");
        assertEquals(1,ParkingManagementService.parkingList.size());
    }

    @Test
    @DisplayName("pickUp() throws CarNotFoundException for an unknown number plate")
    public void testPickingCarNotFound() throws CarNotFoundException, ParkingLotEmptyException {
        ParkingManagementService.slotSize = 2;
        ParkingManagementService park = new ParkingManagementService();
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2913","blue",1));
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2914","green",2));
        Assertions.assertThrows( CarNotFoundException.class,() ->{
            park.pickUp("KA-07-2919");
        });
    }

    @Test
    @DisplayName("pickUp() throws ParkingLotEmptyException when no cars are parked")
    public void testPickingCarFromEmptyLobby() throws CarNotFoundException, ParkingLotEmptyException {
        ParkingManagementService.slotSize = 2;
        ParkingManagementService park = new ParkingManagementService();
        ParkingManagementService.parkingList.clear();
        Assertions.assertThrows( ParkingLotEmptyException.class,() ->{
            park.pickUp("KA-07-2919");
        });
    }

    @Test
    @DisplayName("getCarsByColour() throws CarNotFoundException when no car has the colour")
    public void testgetCarsByColourException(){
        ParkingManagementService.slotSize = 2;
        ParkingManagementService park = new ParkingManagementService();
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2913","blue",1));
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2914","green",2));
        Assertions.assertThrows(CarNotFoundException.class,()->{
            park.getCarsByColour("red");
        });
    }

    @Test
    @DisplayName("getCarsByColour() succeeds when a car has the colour")
    public void testgetCarsByColour(){
        ParkingManagementService.slotSize = 2;
        ParkingManagementService park = new ParkingManagementService();
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2913","blue",1));
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2914","green",2));
        Assertions.assertDoesNotThrow(()->{
            park.getCarsByColour("blue");
        });
    }

    @Test
    @DisplayName("getSlotByCarNumber() succeeds for a parked car")
    public void testgetSlotByCarNumber() throws Exception {
        ParkingManagementService.slotSize = 2;
        ParkingManagementService park = new ParkingManagementService();
        ParkingManagementService.parkingList.clear();
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2913","blue",1));
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2914","green",2));
        Assertions.assertDoesNotThrow(()->{
            park.getSlotByCarNumber("KA-07-2914");
        });
    }

    @Test
    @DisplayName("getSlotByCarNumber() reports an unknown number plate as NullPointerException")
    // Pins current behaviour: a miss surfaces as NullPointerException, not CarNotFoundException.
    public void testgetSlotByCarNumberException() throws Exception {
        ParkingManagementService.slotSize = 2;
        ParkingManagementService park = new ParkingManagementService();
        ParkingManagementService.parkingList.clear();
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2913","blue",1));
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2914","green",2));
        Assertions.assertThrows(NullPointerException.class,()->{
            park.getSlotByCarNumber("KA-07-2918");
        });
    }

    @Test
    @DisplayName("getSlotsByCarColour() throws CarNotFoundException when no car has the colour")
    public void getSlotsByColourException(){
        ParkingManagementService.slotSize = 2;
        ParkingManagementService park = new ParkingManagementService();
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2913","blue",1));
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2914","green",2));
        Assertions.assertThrows(CarNotFoundException.class,()->{
            park.getSlotsByCarColour("red");
        });
    }

    @Test
    @DisplayName("Colour lookup succeeds when a car has the colour")
    // Note: despite its name, this test calls getCarsByColour(), not getSlotsByCarColour().
    public void getSlotsByColour(){
        ParkingManagementService.slotSize = 2;
        ParkingManagementService park = new ParkingManagementService();
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2913","blue",1));
        ParkingManagementService.parkingList.add(new ParkedCars("KA-07-2914","green",2));
        Assertions.assertDoesNotThrow(()->{
            park.getCarsByColour("blue");
        });
    }

}
