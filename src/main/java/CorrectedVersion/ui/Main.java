package CorrectedVersion.ui;

import CorrectedVersion.model.BookingSystem;
import CorrectedVersion.model.SeatType;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;

public class Main {

    // ---- Helper: validate that a seat belongs to the selected class ----
    private static boolean isValidSeatForClass(String seat, SeatType seatClass) {
        if (seat == null) return false;

        // Must match "1-2 digits followed by A-F" (case-insensitive)
        if (!seat.matches("\\d{1,2}[A-Fa-f]")) return false;

        int row;
        char col;
        try {
            row = Integer.parseInt(seat.substring(0, seat.length() - 1));
            col = Character.toUpperCase(seat.charAt(seat.length() - 1));
        } catch (NumberFormatException e) {
            return false;
        }

        if (col < 'A' || col > 'F') return false;

        switch (seatClass) {
            case FIRST_CLASS:    return row >= 1  && row <= 5;
            case BUSINESS_CLASS: return row >= 6  && row <= 15;
            case ECONOMY_CLASS:  return row >= 16 && row <= 30;
            default:             return false;
        }
    }

    // Normalize "5c" -> "5C" so it matches the keys inserted by initializeSeats
    private static String normalizeSeat(String seat) {
        int len = seat.length();
        return seat.substring(0, len - 1) + Character.toUpperCase(seat.charAt(len - 1));
    }

    // ---- Helper: parse "yyyy-MM-dd" into epoch millis ----
    // Returns -1 if the user typed something unparseable.
    private static long parseTravelDate(String input) {
        try {
            LocalDate date = LocalDate.parse(input); // ISO yyyy-MM-dd
            return date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        } catch (DateTimeParseException e) {
            return -1L;
        }
    }

    // ---- Helper: safely read an integer to prevent crashes ----
    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.println(prompt);
            String input = scanner.next();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }

    public static void main(String[] args) {
        Map<String, Boolean> firstClass = new HashMap<>();
        Map<String, Boolean> businessClass = new HashMap<>();
        Map<String, PriorityQueue<Date>> economyClass = new HashMap<>();
        BookingSystem.initializeSeats(firstClass, businessClass, economyClass);

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\nWhat do you want to do?");
            System.out.println("1. Book a seat");
            System.out.println("2. Cancel a booking");
            System.out.println("3. Display current reservations");
            System.out.println("4. Exit");

            int choice = readInt(scanner, "Enter choice:");

            switch (choice) {
                case 1: {
                    int classChoice = readInt(scanner, "Enter class (1 for First, 2 for Business, 3 for Economy):");
                    SeatType seatClass;
                    if (classChoice == 1)      seatClass = SeatType.FIRST_CLASS;
                    else if (classChoice == 2) seatClass = SeatType.BUSINESS_CLASS;
                    else if (classChoice == 3) seatClass = SeatType.ECONOMY_CLASS;
                    else {
                        System.out.println("Invalid class choice!");
                        break;
                    }

                    System.out.println("Enter seat number (e.g. 1A, 10C, 22F):");
                    String seatNumber = scanner.next();

                    if (!isValidSeatForClass(seatNumber, seatClass)) {
                        System.out.println("Invalid seat number for the selected class. Cancelling booking.");
                        break;
                    }
                    seatNumber = normalizeSeat(seatNumber);

                    System.out.println("Enter passenger name:");
                    String passengerName = scanner.next();

                    System.out.println("Enter date of travel (yyyy-MM-dd, e.g. 2025-01-01):");
                    String dateInput = scanner.next();
                    long travelDate = parseTravelDate(dateInput);

                    if (travelDate < 0) {
                        System.out.println("Invalid date format. Cancelling booking.");
                        break;
                    }

                    if (seatClass == SeatType.FIRST_CLASS) {
                        BookingSystem.bookSeat(firstClass, null, null, travelDate, seatNumber, seatClass);
                    } else if (seatClass == SeatType.BUSINESS_CLASS) {
                        BookingSystem.bookSeat(null, businessClass, null, travelDate, seatNumber, seatClass);
                    } else {
                        BookingSystem.bookSeat(null, null, economyClass, travelDate, seatNumber, seatClass);
                    }

                    // Check if the seat actually became booked to print accurate message
                    boolean ok =
                            (seatClass == SeatType.FIRST_CLASS    && Boolean.TRUE.equals(firstClass.get(seatNumber)))    ||
                                    (seatClass == SeatType.BUSINESS_CLASS && Boolean.TRUE.equals(businessClass.get(seatNumber))) ||
                                    (seatClass == SeatType.ECONOMY_CLASS  && !economyClass.get(seatNumber).isEmpty());

                    if (ok) {
                        System.out.println("Seat booked for " + passengerName + "!");
                        System.out.println("Booking confirmed for travel date: " + dateInput);
                    } else {
                        System.out.println("Booking failed (seat was already booked).");
                    }
                    break;
                }

                case 2: {
                    int cancelClassChoice = readInt(scanner, "Enter class (1 for First, 2 for Business, 3 for Economy):");
                    SeatType cancelSeatClass;
                    if (cancelClassChoice == 1)      cancelSeatClass = SeatType.FIRST_CLASS;
                    else if (cancelClassChoice == 2) cancelSeatClass = SeatType.BUSINESS_CLASS;
                    else if (cancelClassChoice == 3) cancelSeatClass = SeatType.ECONOMY_CLASS;
                    else {
                        System.out.println("Invalid class choice!");
                        break;
                    }

                    System.out.println("Enter seat number (e.g. 1A, 10C, 22F):");
                    String cancelSeatNumber = scanner.next();

                    if (!isValidSeatForClass(cancelSeatNumber, cancelSeatClass)) {
                        System.out.println("Invalid seat number for the selected class. Cancelling cancellation.");
                        break;
                    }
                    cancelSeatNumber = normalizeSeat(cancelSeatNumber);

                    // Ask for the date instead of a millisecond ID
                    System.out.println("Enter the travel date of the booking you want to cancel (yyyy-MM-dd):");
                    String cancelDateInput = scanner.next();
                    long passengerIdMillis = parseTravelDate(cancelDateInput);

                    if (passengerIdMillis < 0) {
                        System.out.println("Invalid date format. Cancelling cancellation.");
                        break;
                    }

                    // Convert back to a String because BookingSystem.cancelBooking expects a String
                    String passengerId = String.valueOf(passengerIdMillis);

                    boolean cancellationResult = BookingSystem.cancelBooking(
                            firstClass, businessClass, economyClass, passengerId, cancelSeatNumber);

                    if (cancellationResult) {
                        System.out.println("Booking cancelled!");
                    } else {
                        System.out.println("Cancellation failed!");
                    }
                    break;
                }

                case 3:
                    BookingSystem.displayCurrentReservations(firstClass, businessClass, economyClass);
                    break;

                case 4:
                    System.out.println("Exiting system. Goodbye!");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}