package com.parkingmanagement.exception;

/**
 * Thrown by {@link com.parkingmanagement.service.ParkingManagementService#pickUp(String)}
 * when a pick-up is attempted while no cars are parked at all, so the user can be told
 * the lot is empty rather than that their particular car is missing.
 *
 * <p>Checked so that callers (the console menu in
 * {@link com.parkingmanagement.ParkingManagement}) must decide how to report it; the
 * menu prints {@link #getMessage()} and carries on with the next command.
 */
public class ParkingLotEmptyException extends Exception {

    /** Creates the exception without a detail message. */
    public ParkingLotEmptyException() {
    }

    /**
     * Creates the exception with a user-facing detail message.
     *
     * @param message text shown to the user when the exception is reported
     */
    public ParkingLotEmptyException(String message) {
        super(message);
    }
}
