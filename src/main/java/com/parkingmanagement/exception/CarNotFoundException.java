package com.parkingmanagement.exception;

/**
 * Thrown by {@link com.parkingmanagement.service.ParkingManagementService} when no
 * parked car matches the requested number plate or colour.
 *
 * <p>Checked so that callers (the console menu in
 * {@link com.parkingmanagement.ParkingManagement}) must decide how to report it; the
 * menu prints {@link #getMessage()} and carries on with the next command.
 */
public class CarNotFoundException extends Exception {

    /** Creates the exception without a detail message. */
    public CarNotFoundException() {
    }

    /**
     * Creates the exception with a user-facing detail message.
     *
     * @param message text shown to the user when the exception is reported
     */
    public CarNotFoundException(String message) {
        super(message);
    }
}
