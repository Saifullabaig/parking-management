package com.parkingmanagement.model;

/**
 * A single car currently occupying a slot in the lot.
 *
 * <p>Despite the plural name, each instance represents one car. Instances are created by
 * {@link com.parkingmanagement.service.ParkingManagementService#registration()} and held
 * in its shared {@code parkingList}; removing the instance from that list is what frees
 * the car's slot record. The service lower-cases number plates and colours before
 * constructing an instance, so lookups compare lower-case values.
 */
public class ParkedCars {

	private String numberPlate;
	private String carColour;
	private int slotNumber;

	/**
	 * Creates an empty record with a {@code null} number plate and colour and slot 0.
	 *
	 * <p>The service uses this as a "not found" sentinel while searching: a null number
	 * plate after the search means no match was found.
	 */
	public ParkedCars() {
		super();
	}

	/**
	 * Creates a record for a car parked in a given slot.
	 *
	 * @param numberPlate the car's registration number (stored as given)
	 * @param carColour   the car's colour (stored as given)
	 * @param slotNumber  the 1-based slot the car occupies
	 */
	public ParkedCars(String numberPlate, String carColour, int slotNumber) {
		super();
		this.numberPlate = numberPlate;
		this.carColour = carColour;
		this.slotNumber = slotNumber;
	}

	/** @return the car's registration number, or {@code null} for an empty record */
	public String getNumberPlate() {
		return numberPlate;
	}

	/** @param numberPlate the car's registration number */
	public void setNumberPlate(String numberPlate) {
		this.numberPlate = numberPlate;
	}

	/** @return the car's colour, or {@code null} for an empty record */
	public String getCarColour() {
		return carColour;
	}

	/** @param carColour the car's colour */
	public void setCarColour(String carColour) {
		this.carColour = carColour;
	}

	/** @return the 1-based slot the car occupies, or 0 for an empty record */
	public int getSlotNumber() {
		return slotNumber;
	}

	/** @param slotNumber the 1-based slot the car occupies */
	public void setSlotNumber(int slotNumber) {
		this.slotNumber = slotNumber;
	}

	/**
	 * Returns the multi-line summary printed to the console after a car is parked.
	 *
	 * @return the car number, colour and slot number, one per line
	 */
	@Override
	public String toString() {
		return "ParkedCar:"+"\n"+
				"Car Number=" + numberPlate +"\n"+ 
				"Car Colour=" + carColour +"\n"+ 
				"Slot Number=" + slotNumber;
	}
	
	
}
