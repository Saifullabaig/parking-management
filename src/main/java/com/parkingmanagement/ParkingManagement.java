package com.parkingmanagement;

import java.util.InputMismatchException;
import java.util.NoSuchElementException;
import java.util.Scanner;

import com.parkingmanagement.exception.CarNotFoundException;
import com.parkingmanagement.exception.ParkingLotEmptyException;
import com.parkingmanagement.exception.ParkingSlotFullException;
import com.parkingmanagement.service.ParkingManagementService;

/**
 * Console entry point for the parking-lot application.
 *
 * <p>Asks for the lot size, then runs a numbered menu loop that reads commands from
 * standard input and delegates each to {@link ParkingManagementService}. Checked
 * exceptions from the service ({@link ParkingSlotFullException},
 * {@link CarNotFoundException}, {@link ParkingLotEmptyException}) are caught here and
 * printed, so a failed command never ends the session.
 *
 * <p>A single {@link Scanner} over {@code System.in} is created in {@link #main} and
 * shared with the service, so piped or redirected input is consumed in order.
 */
public class ParkingManagement {
    /**
     * Runs an interactive parking session on the console.
     *
     * <p>Reads the lot size, then processes menu commands until the user chooses
     * "Exit" (which calls {@link System#exit(int)}), enters a non-numeric menu choice,
     * or standard input ends. All prompts and results are written to
     * {@code System.out}.
     *
     * @param args ignored
     * @throws Exception declared for historical reasons; expected failures are handled
     *         internally
     */
    public static void main(String[] args) throws Exception {
        // One Scanner for all console input: separate readers on System.in each
        // buffer ahead and swallow input meant for the other when it is piped.
        Scanner scan = new Scanner(System.in);
        int slots = slotRegistration(scan);
        if (slots == 0) {
            return;
        }

        ParkingManagementService managementService = new ParkingManagementService(slots, scan);
        try {
            run(scan, managementService);
        } catch (NoSuchElementException endOfInput) {
            // Input closed (end of file / Ctrl-D): stop instead of looping forever.
        }
    }

    /**
     * Menu loop: prints the options, reads a choice, and dispatches it.
     *
     * <p>Returns when a non-numeric choice is entered. End of input surfaces as a
     * {@link NoSuchElementException} from the scanner, which {@link #main} catches.
     * Car numbers and colours are lower-cased before being passed to the service so
     * that lookups are case-insensitive.
     */
    private static void run(Scanner scan, ParkingManagementService managementService) {
        int token = 0;
        while (true) {
            System.out.println(".................................");
            System.out.println("Enter 1 to park your car");
            System.out.println("Enter 2 to pick your car");
            System.out.println("Enter 3 to see the status of parking lot");
            System.out.println("Enter 4 to see the slot of your car");
            System.out.println("Enter 5 to see the number of cars with respective colour");
            System.out.println("Enter 6 to see the number of slots with respective colour");
            System.out.println("Enter 7 to Exit");
            try {
                token = scan.nextInt();
            } catch (InputMismatchException imp) {
                System.out.println("Please Enter a valid number");
                // Leaves the while loop (not just the try), ending the session.
                break;
            }
            switch (token) {
                case 1:
                    try {
                        managementService.registration();
                    } catch (ParkingSlotFullException p) {
                        System.out.println(p.getMessage());
                    }
                    break;
                case 2:
                    System.out.println("Enter the car Number:");
                    String carNum = scan.next().toLowerCase();
                    try {
                        managementService.pickUp(carNum);
                    } catch (CarNotFoundException e) {
                        System.out.println(e.getMessage());
                    } catch (ParkingLotEmptyException pe) {
                        System.out.println(pe.getMessage());
                    }
                    break;
                case 3:
                    managementService.parkingStatus();
                    break;
                case 4:
                    System.out.println("Enter car number");
                    String carNumber = scan.next().toLowerCase();
                    try {
                        managementService.getSlotByCarNumber(carNumber);
                    } catch (CarNotFoundException e) {
                        System.out.println(e.getMessage());
                    } catch (Exception e) {
                        // An unknown car number is reported by the service as a
                        // NullPointerException with a "not found" message.
                        System.out.println(e.getMessage());
                    }
                    break;
                case 5:
                    System.out.println("Enter car colour");
                    String carColour = scan.next().toLowerCase();
                    try {
                        managementService.getCarsByColour(carColour);
                    } catch (CarNotFoundException e) {
                        System.out.println(e.getMessage());
                    }
                    break;
                case 6:
                    System.out.println("Enter car colour");
                    carColour = scan.next().toLowerCase();
                    try {
                        managementService.getSlotsByCarColour(carColour);
                    } catch (CarNotFoundException e) {
                        System.out.println(e.getMessage());
                    } catch (Exception  ex){
                        System.out.println(ex.getMessage());
                    }
                    break;
                case 7:
                    System.exit(0);
                    break;
                default:
                    System.out.println("Please enter a valid number");
            }

        }
    }

    /**
     * Reads the lot size from the console.
     *
     * <p>Prompts until a positive integer is entered, printing
     * {@code "Please enter a valid number"} after each non-numeric or non-positive
     * value, and confirms the created size on success.
     *
     * @param scan source of console input
     * @return the number of slots, or {@code 0} if input ended before a valid size was
     *         entered
     */
    public static int slotRegistration(Scanner scan) {
        while (true) {
            System.out.println("Enter the number of parking lots");
            try {
                int slotList = scan.nextInt();
                if (slotList < 1) {
                    // A negative size would crash when the slot array is allocated.
                    System.out.println("Please enter a valid number");
                    continue;
                }
                System.out.println("Successfully created " + slotList + " parking lots");
                return slotList;
            } catch (InputMismatchException ee) {
                System.out.println("Please enter a valid number");
                scan.next(); // discard the bad token so the retry reads fresh input
            } catch (NoSuchElementException endOfInput) {
                return 0;
            }
        }
    }
}
