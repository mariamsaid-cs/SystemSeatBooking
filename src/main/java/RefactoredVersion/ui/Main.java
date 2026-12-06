package RefactoredVersion.ui;

import RefactoredVersion.model.BookingSystem;
import RefactoredVersion.model.SeatType;
import RefactoredVersion.model.OperationResult;

import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        BookingSystem bookingSystem = new BookingSystem();
        ConsoleView view = new ConsoleView(bookingSystem);

        while (true) {
            int choice = view.promptMainMenu();

            switch (choice) {
                case 1 -> handleBooking(bookingSystem, view);
                case 2 -> handleCancellation(bookingSystem, view);
                case 3 -> view.displayReservations();
                case 4 -> {
                    view.showMessage("Exiting system. Goodbye!");
                    view.close();
                    return;
                }
                default -> view.showMessage("Invalid choice!");
            }
        }
    }

    private static void handleBooking(BookingSystem bookingSystem, ConsoleView view) {
        SeatType seatClass = view.promptSeatType();
        if (seatClass == null) return;

        String seatNumber = view.promptValidSeatNumber(seatClass);
        if (seatNumber == null) return;

        int passengerId = view.promptPassengerId();
        String passengerName = view.promptPassengerName();
        LocalDate travelDate = view.promptTravelDate("Enter date of travel (yyyy-MM-dd, e.g. 2026-12-15):");
        if (travelDate == null) return;

        OperationResult result =
                bookingSystem.bookSeat(passengerId, passengerName, seatNumber, seatClass, travelDate);
        view.showResult(result);
    }

    private static void handleCancellation(BookingSystem bookingSystem, ConsoleView view) {
        SeatType seatClass = view.promptSeatType();
        if (seatClass == null) return;

        String seatNumber = view.promptValidSeatNumber(seatClass);
        if (seatNumber == null) return;

        int passengerId = view.promptPassengerId();
        LocalDate travelDate = view.promptTravelDate("Enter travel date of booking to cancel (yyyy-MM-dd):");
        if (travelDate == null) return;

        OperationResult result =
                bookingSystem.cancelBooking(passengerId, seatNumber, travelDate);
        view.showResult(result);
    }
}