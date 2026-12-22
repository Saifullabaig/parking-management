package com.parkingmanagement.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

import com.parkingmanagement.exception.CarNotFoundException;
import com.parkingmanagement.exception.DuplicateCarException;
import com.parkingmanagement.exception.ParkingLotEmptyException;
import com.parkingmanagement.exception.ParkingSlotFullException;
import com.parkingmanagement.model.ParkedCars;

/**
 * Core parking-lot operations: parking, picking up, and querying cars by number plate
 * or colour.
 *
 * <p>Driven by the console menu in {@link com.parkingmanagement.ParkingManagement},
 * which reads user choices and translates the checked exceptions thrown here into
 * console messages. Cars are represented as {@link ParkedCars}. Every operation reports
 * its result by printing to {@code System.out} rather than returning a value.
 *
 * <p>Each instance is an independent lot with its own size and cars. Not thread-safe.
 *
 * <p>Slots are numbered from 1 for users; {@link #parkingStatus} is indexed from 0, so
 * slot {@code n} is stored at index {@code n - 1}.
 */
public class ParkingManagementService {

	/** Cars currently parked, in arrival order. */
	final List<ParkedCars> parkingList = new ArrayList<>();
	/** Occupancy flag per slot ({@code true} = occupied), index {@code slot - 1}. */
	final boolean[] parkingStatus;

	// Shared with the console loop: two buffered readers on System.in each
	// grab input meant for the other, which breaks piped/redirected input.
	private final Scanner in;

	/**
	 * Creates an empty lot.
	 *
	 * @param slots number of slots in the lot
	 * @param in    source of car numbers and colours for {@link #registration()}
	 */
	public ParkingManagementService(int slots, Scanner in) {
		this.parkingStatus = new boolean[slots];
		this.in = in;
	}

	/**
	 * Parks a new car in the lowest-numbered free slot.
	 *
	 * <p>Prompts on the console for the car number and colour, reads one token for each
	 * from the scanner (both lower-cased), records the car, marks its slot occupied, and
	 * prints the resulting {@link ParkedCars} summary.
	 *
	 * @throws ParkingSlotFullException if every slot is taken;
	 *         checked before any input is read
	 * @throws DuplicateCarException if a car with this number is already parked; checked
	 *         before the colour is asked for
	 * @throws java.util.NoSuchElementException if input ends before both the number and
	 *         colour are read; nothing is recorded in that case
	 */
	public void registration() throws ParkingSlotFullException, DuplicateCarException {
		// End of input deliberately propagates as NoSuchElementException; an earlier
		// catch-all here misreported every error (including end of input) as "full".
		// Fullness is judged by the number of cars, not by scanning parkingStatus; the
		// two agree as long as cars are only added and removed through this service.
		if (parkingList.size() >= parkingStatus.length) {
			throw new ParkingSlotFullException("Sorry, parking lot is full");
		}
		System.out.println("Enter car number:");
		String number = in.next().toLowerCase();
		if (findCar(number) != null) {
			throw new DuplicateCarException("Car with this number is already parked");
		}
		System.out.println("Enter car colour:");
		String colour = in.next().toLowerCase();

		// getSlot() is called twice; both calls return the same slot because nothing
		// changes parkingStatus between them.
		ParkedCars parkedcar = new ParkedCars(number, colour, getSlot());
		parkingList.add(parkedcar);
		updateStatus(getSlot(), true);
		System.out.println(parkedcar);
	}

	/**
	 * Finds the slot a newly arriving car should take.
	 *
	 * <p>Allocation policy is "lowest free slot first": slots freed by pick-ups are
	 * reused before higher-numbered slots, keeping cars near the entrance.
	 *
	 * @return the lowest free 1-based slot number, or {@code 0} if every slot is
	 *         occupied (0 is never a valid slot)
	 */
	public int getSlot() {
		// Linear scan from slot 1 upwards; the first unoccupied index wins.
		for (int i = 0; i < parkingStatus.length; i++) {
			if (!parkingStatus[i]) {
				return i + 1;
			}
		}
		return 0;
	}

	/**
	 * Marks a slot as occupied or free.
	 *
	 * @param slot   1-based slot number
	 * @param status {@code true} to mark occupied, {@code false} to mark free
	 * @throws ArrayIndexOutOfBoundsException if {@code slot} is outside
	 *         {@code 1..parkingStatus.length} (including the "no slot" value 0)
	 */
	public void updateStatus(int slot, boolean status) {
		parkingStatus[slot - 1] = status;
	}

	/**
	 * Removes a car from the lot and frees its slot.
	 *
	 * <p>Prints {@code "Leave <slot>"} on success. The number plate must match exactly;
	 * the console menu lower-cases it first to match how cars are stored.
	 *
	 * @param carNum the number plate of the car to remove
	 * @throws ParkingLotEmptyException if no cars are parked at all
	 * @throws CarNotFoundException     if cars are parked but none has this number plate
	 */
	public void pickUp(String carNum) throws CarNotFoundException, ParkingLotEmptyException {
		if (parkingList.isEmpty()) {
			throw new ParkingLotEmptyException("Oops there is no car parking in the lobby");
		}
		ParkedCars parkedCar = findCar(carNum);
		if (parkedCar == null) {
			throw new CarNotFoundException("Sorry!! No car found in lobby");
		}
		updateStatus(parkedCar.getSlotNumber(), false);
		parkingList.remove(parkedCar);
		System.out.println("Leave " + parkedCar.getSlotNumber());
	}

	/**
	 * Prints a table of every parked car (slot, number plate, colour) by slot number,
	 * followed by a line for each empty slot.
	 */
	public void parkingStatus() {
		System.out.println("Parking lot status..............................");
		System.out.println("Slot No." + " " + "Car Number" + "    " + "Colour");
		List<ParkedCars> bySlot = new ArrayList<>(parkingList);
		bySlot.sort(Comparator.comparingInt(ParkedCars::getSlotNumber));
		for (ParkedCars parkedCars : bySlot) {
			System.out.println(parkedCars.getSlotNumber() + "        " + parkedCars.getNumberPlate() + "    "
					+ parkedCars.getCarColour());
		}
		for (int i = 0; i < parkingStatus.length; i++) {
			if (!parkingStatus[i]) {
				System.out.println("Slot number " + (i + 1) + " is empty");
			}
		}
	}

	/**
	 * Prints the slot occupied by the car with the given number plate.
	 *
	 * @param carNumber the number plate to look up (exact match)
	 * @throws CarNotFoundException if no parked car has this number plate
	 */
	public void getSlotByCarNumber(String carNumber) throws CarNotFoundException {
		ParkedCars parkedCar = findCar(carNumber);
		if (parkedCar == null) {
			throw new CarNotFoundException("No Car with this number was found in parking lot");
		}
		System.out.println("Car is parked in slot number " + parkedCar.getSlotNumber());
	}

	/** Returns the parked car with this number plate (exact match), or {@code null}. */
	private ParkedCars findCar(String carNumber) {
		for (ParkedCars parkedCar : parkingList) {
			if (parkedCar.getNumberPlate().equals(carNumber)) {
				return parkedCar;
			}
		}
		return null;
	}

	/**
	 * Prints the number plates of all parked cars with the given colour.
	 *
	 * @param carColour the colour to match (exact match; stored colours are lower-case)
	 * @throws CarNotFoundException if no parked car has this colour
	 */
	public void getCarsByColour(String carColour) throws CarNotFoundException {
		List<ParkedCars> parkedCars = findCarsByColour(carColour);
		System.out.println("Cars with colour " + carColour + " are ");
		for (ParkedCars parkedCar : parkedCars) {
			System.out.println(parkedCar.getNumberPlate());
		}
	}

	/**
	 * Prints the slot numbers of all parked cars with the given colour.
	 *
	 * @param carColour the colour to match (exact match; stored colours are lower-case)
	 * @throws CarNotFoundException if no parked car has this colour
	 */
	public void getSlotsByCarColour(String carColour) throws CarNotFoundException {
		List<ParkedCars> parkedCars = findCarsByColour(carColour);
		System.out.println("Slots with Cars colour " + carColour + " are ");
		for (ParkedCars parkedCar : parkedCars) {
			System.out.println(parkedCar.getSlotNumber());
		}
	}

	/** Returns every parked car of this colour in arrival order; throws if there are none. */
	private List<ParkedCars> findCarsByColour(String carColour) throws CarNotFoundException {
		List<ParkedCars> parkedCars = parkingList.stream().filter(pCar -> pCar.getCarColour().equals(carColour))
				.collect(Collectors.toList());
		if (parkedCars.isEmpty()) {
			throw new CarNotFoundException("No Car with this colour was found in parking lot");
		}
		return parkedCars;
	}
}
