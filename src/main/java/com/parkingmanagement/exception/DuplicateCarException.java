package com.parkingmanagement.exception;

/**
 * Thrown by {@link com.parkingmanagement.service.ParkingManagementService#registration()}
 * when a car with the same number plate is already parked.
 *
 * <p>Checked so that callers (the console menu in
 * {@link com.parkingmanagement.ParkingManagement}) must decide how to report it; the
 * menu prints {@link #getMessage()} and carries on with the next command.
 */
public class DuplicateCarException extends Exception {

    /**
     * Creates the exception with a user-facing detail message.
     *
     * @param message text shown to the user when the exception is reported
     */
    public DuplicateCarException(String message) {
        super(message);
    }
}
