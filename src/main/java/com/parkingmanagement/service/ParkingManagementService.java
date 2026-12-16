package com.parkingmanagement.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

import com.parkingmanagement.exception.CarNotFoundException;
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
 * <p><b>Shared state caveat:</b> the list of parked cars and the lot size are
 * {@code static}, so they are shared by every instance (and by every test in the same
 * JVM), while the slot-occupancy array {@link #parkingStatus} is per instance. Callers
 * must therefore set {@link #slotSize} <em>before</em> constructing a service, and
 * tests must reset {@link #parkingList} between cases. Not thread-safe.
 *
 * <p>Slots are numbered from 1 for users; {@link #parkingStatus} is indexed from 0, so
 * slot {@code n} is stored at index {@code n - 1}.
 */
public class ParkingManagementService {

	/** Cars currently parked, in arrival order. Static: shared across all instances. */
	public static List<ParkedCars> parkingList = new ArrayList<ParkedCars>();
	/** Total number of slots in the lot. Static; must be set before construction. */
	public static int slotSize;
	/**
	 * Occupancy flag per slot ({@code true} = occupied), index {@code slot - 1}.
	 * Sized from {@link #slotSize} when the instance is created, so changing
	 * {@code slotSize} afterwards does not resize it.
	 */
	public boolean[] parkingStatus = new boolean[slotSize];
	/** Unused by the current code; retained for compatibility. */
	public static int slotNum;

	// Shared with the console loop: two buffered readers on System.in each
	// grab input meant for the other, which breaks piped/redirected input.
	private final Scanner in;

	/**
	 * Creates a service that reads car details from {@code System.in}.
	 *
	 * <p>Prefer {@link #ParkingManagementService(Scanner)} when another component also
	 * reads standard input, so both share one buffer.
	 */
	public ParkingManagementService() {
		this(new Scanner(System.in));
	}

	/**
	 * Creates a service that reads car details from the given scanner.
	 *
	 * @param in source of car numbers and colours for {@link #registration()}
	 */
	public ParkingManagementService(Scanner in) {
		this.in = in;
	}

	/**
	 * Parks a new car in the lowest-numbered free slot.
	 *
	 * <p>Prompts on the console for the car number and colour, reads one token for each
	 * from the scanner (both lower-cased), records the car, marks its slot occupied, and
	 * prints the resulting {@link ParkedCars} summary.
	 *
	 * @throws ParkingSlotFullException if the lot already holds {@link #slotSize} cars;
	 *         checked before any input is read
	 * @throws java.util.NoSuchElementException if input ends before both the number and
	 *         colour are read; nothing is recorded in that case
	 */
	public void registration() throws ParkingSlotFullException {
		// End of input deliberately propagates as NoSuchElementException; an earlier
		// catch-all here misreported every error (including end of input) as "full".
		// Fullness is judged by the number of cars, not by scanning parkingStatus; the
		// two agree as long as cars are only added and removed through this service.
		if (parkingList.size() >= slotSize) {
			throw new ParkingSlotFullException("Sorry, parking lot is full");
		}
		System.out.println("Enter car number:");
		String number = in.next().toLowerCase();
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
		for (int i = 0; i < slotSize; i++) {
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
		try {
			if (parkingList.size() > 0) {
				// Start from an empty sentinel; a null number plate afterwards means no match.
				// If duplicates exist, the last matching car in the list is chosen.
				ParkedCars pCars = new ParkedCars();
				for (ParkedCars parkedCars : parkingList) {
					if (parkedCars.getNumberPlate().equals(carNum)) {
						pCars = parkedCars;
					}
				}
				if (pCars.getNumberPlate() != null) {
					updateStatus(pCars.getSlotNumber(), false);
					parkingList.remove(pCars);
					System.out.println("Leave " + pCars.getSlotNumber());
				} else {
					throw new CarNotFoundException("Sorry!! No car found in lobby");
				}
			} else {
				throw new ParkingLotEmptyException("Oops there is no car parking in the lobby");
			}
		} catch (CarNotFoundException ee) {
			throw new CarNotFoundException(ee.getMessage());
		} catch (ParkingLotEmptyException pe) {
			throw new ParkingLotEmptyException(pe.getMessage());
		}

	}

	/**
	 * Prints a table of every parked car (slot, number plate, colour) in arrival order,
	 * followed by a line for each empty slot.
	 */
	public void parkingStatus() {
		System.out.println("Parking lot status..............................");
		System.out.println("Slot No." + " " + "Car Number" + "    " + "Colour");
		for (ParkedCars parkedCars : parkingList) {
			System.out.println(parkedCars.getSlotNumber() + "        " + parkedCars.getNumberPlate() + "    "
					+ parkedCars.getCarColour());
		}
		for (int i = 0; i < slotSize; i++) {
			if (!parkingStatus[i]) {
				System.out.println("Slot number " + (i + 1) + " is empty");
			}
		}
	}

	/**
	 * Prints the slot occupied by the car with the given number plate.
	 *
	 * <p>Note: when no car matches, the search sentinel's {@code null} number plate
	 * makes the emptiness check throw, and that is reported as a
	 * {@link NullPointerException} carrying the "not found" message, not as a
	 * {@link CarNotFoundException}. Callers should handle both.
	 *
	 * @param carNumber the number plate to look up (exact match)
	 * @throws CarNotFoundException if a matching record has an empty number plate
	 * @throws NullPointerException if no parked car has this number plate
	 */
	public void getSlotByCarNumber(String carNumber) throws CarNotFoundException,NullPointerException {
		try {
			ParkedCars parkedCar = new ParkedCars();
			for (ParkedCars parkedCars : parkingList) {
				if (parkedCars.getNumberPlate().equals(carNumber)) {
					parkedCar = parkedCars;
				}
			}
			// With no match, getNumberPlate() is null here, so this line throws and the
			// generic catch below converts it into the "not found" NullPointerException.
			if (!parkedCar.getNumberPlate().isEmpty()) {
				System.out.println("Car is parked in slot number " + parkedCar.getSlotNumber());
			} else {
				throw new CarNotFoundException("No Car with this number was found in parking lot");
			}
		} catch (CarNotFoundException ee) {
			throw new CarNotFoundException(ee.getMessage());
		}
		catch (Exception ee){
			throw new NullPointerException("No Car with this number was found in parking lot");
		}
	}

	/**
	 * Prints the number plates of all parked cars with the given colour.
	 *
	 * @param carColour the colour to match (exact match; stored colours are lower-case)
	 * @throws CarNotFoundException if no parked car has this colour
	 */
	public void getCarsByColour(String carColour) throws CarNotFoundException {
		try {
			List<ParkedCars> parkedCars = parkingList.stream().filter(pCar -> pCar.getCarColour().equals(carColour))
					.collect(Collectors.toList());
			if (!parkedCars.isEmpty()) {
				System.out.println("Cars with colour " + carColour + " are ");
				for (ParkedCars parkedCar : parkedCars) {
					System.out.println(parkedCar.getNumberPlate());
				}
			} else {
				throw new CarNotFoundException("No Car with this colour was found in parking lot");
			}
		} catch (CarNotFoundException ee) {
			throw new CarNotFoundException(ee.getMessage());
		}
	}

	/**
	 * Prints the slot numbers of all parked cars with the given colour.
	 *
	 * @param carColour the colour to match (exact match; stored colours are lower-case)
	 * @throws CarNotFoundException if no parked car has this colour
	 * @throws NullPointerException with message "No car colours" if a parked car has a
	 *         {@code null} colour
	 */
	public void getSlotsByCarColour(String carColour) throws CarNotFoundException, NullPointerException{
		try {
			List<ParkedCars> parkedCars = parkingList.stream().filter(pCar -> pCar.getCarColour().equals(carColour))
					.collect(Collectors.toList());
			if (!parkedCars.isEmpty()) {
				System.out.println("Slots with Cars colour " + carColour + " are ");
				for (ParkedCars parkedCar : parkedCars) {
					System.out.println(parkedCar.getSlotNumber());
				}
			} else {
				throw new CarNotFoundException("No Car with this colour was found in parking lot");
			}
		} catch (CarNotFoundException ee) {
			throw new CarNotFoundException(ee.getMessage());
		} catch (NullPointerException nul){
			throw new NullPointerException("No car colours");
		}
	}
}
