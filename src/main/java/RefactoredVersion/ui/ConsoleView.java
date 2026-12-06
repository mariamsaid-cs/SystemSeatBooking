package RefactoredVersion.ui;

import RefactoredVersion.model.Booking;
import RefactoredVersion.model.BookingSystem;
import RefactoredVersion.model.Seat;
import RefactoredVersion.model.OperationResult;
import RefactoredVersion.model.SeatType;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class ConsoleView {
    private final Scanner scanner;
    private final BookingSystem bookingSystem;

    public ConsoleView(BookingSystem b) {
        this.bookingSystem = b;
        this.scanner = new Scanner(System.in);
    }

    public int promptMainMenu() {
        System.out.println("\nWhat do you want to do?");
        System.out.println("1. Book a seat");
        System.out.println("2. Cancel a booking");
        System.out.println("3. Display current reservations");
        System.out.println("4. Exit");
        return readInt("Enter choice:");
    }

    public SeatType promptSeatType() {
        int classChoice = readInt("Enter class (1 for First, 2 for Business, 3 for Economy):");
        return switch (classChoice) {
            case 1 -> SeatType.FIRST_CLASS;
            case 2 -> SeatType.BUSINESS_CLASS;
            case 3 -> SeatType.ECONOMY_CLASS;
            default -> {
                showMessage("Invalid class choice!");
                yield null;
            }
        };
    }

    public String promptValidSeatNumber(SeatType seatClass) {
        System.out.println("Enter seat number (e.g. 1A, 10C, 22F):");
        String seatNumber = scanner.nextLine().trim().toUpperCase(Locale.ROOT);
        if (!seatClass.isValidSeatNumber(seatNumber)) {
            showMessage("Invalid seat number for " + seatClass + ".");
            return null;
        }
        return seatNumber;
    }

    public int promptPassengerId() {
        return readInt("Enter passenger ID (integer):");
    }

    public String promptPassengerName() {
        System.out.println("Enter passenger name:");
        return scanner.nextLine().trim();
    }

    public LocalDate promptTravelDate(String prompt) {
        System.out.println(prompt);
        String input = scanner.nextLine().trim();
        try {
            return LocalDate.parse(input);
        } catch (DateTimeParseException e) {
            showMessage("Invalid date format (expected yyyy-MM-dd).");
            return null;
        }
    }

    public void displayReservations() {
        System.out.println("\nCURRENT RESERVATIONS");
        for (SeatType type : SeatType.values()) {
            System.out.println("\n" + type + ":");
            List<Seat> seats = this.bookingSystem.getSeatsByType(type);
            for (Seat seat : seats) {
                List<Booking> bookings = seat.getBookings();
                if (bookings.isEmpty()) {
                    System.out.println("  " + seat.getSeatNumber() + ": Available");
                } else {
                    System.out.print("  " + seat.getSeatNumber() + ": Booked -> ");
                    for (Booking b : bookings) {
                        System.out.print("[Passenger " + b.getPassengerId() + " on " + b.getTravelDate() + "] ");
                    }
                    System.out.println();
                }
            }
        }
    }

    public void showResult(OperationResult result) {
        System.out.println(result.message());
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void close() {
        scanner.close();
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.println(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid integer.");
            }
        }
    }
}
