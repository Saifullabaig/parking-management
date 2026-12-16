package com.parkingmanagement.exception;

/**
 * Thrown by {@link com.parkingmanagement.service.ParkingManagementService#registration()}
 * when every slot is occupied and a new car cannot be parked.
 *
 * <p>Checked so that callers (the console menu in
 * {@link com.parkingmanagement.ParkingManagement}) must decide how to report it; the
 * menu prints {@link #getMessage()} and carries on with the next command.
 */
public class ParkingSlotFullException extends Exception {

    /** Creates the exception without a detail message. */
    public ParkingSlotFullException() {
    }

    /**
     * Creates the exception with a user-facing detail message.
     *
     * @param message text shown to the user when the exception is reported
     */
    public ParkingSlotFullException(String message) {
        super(message);
    }
}
