package RefactoredVersion;

import RefactoredVersion.model.Booking;
import RefactoredVersion.model.BookingSystem;
import RefactoredVersion.model.OperationResult;
import RefactoredVersion.model.Passenger;
import RefactoredVersion.model.Seat;
import RefactoredVersion.model.SeatType;
import RefactoredVersion.model.BusinessClassSeatFactory;
import RefactoredVersion.model.EconomyClassSeatFactory;
import RefactoredVersion.model.FirstClassSeatFactory;
import RefactoredVersion.model.SeatFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Flight Booking System — Functionality & Domain Rule Tests")
class FlightBookingSystemTest {

    private BookingSystem system;
    private LocalDate dayOne;
    private LocalDate dayTwo;

    @BeforeEach
    void setUp() {
        system = new BookingSystem();
        dayOne = LocalDate.of(2026, 12, 15);
        dayTwo = LocalDate.of(2026, 12, 16);
    }

    // =========================================================================
    // Functionality 1: Cabin Layout & Factory Method Seat Generation
    // =========================================================================

    @Nested
    @DisplayName("Cabin Layout & Seat Creation")
    class CabinAndFactoryTests {

        @ParameterizedTest(name = "Cabin {0}: {1} seats from {2} to {3}")
        @CsvSource({
                "FIRST_CLASS, 30, 1A, 5F",
                "BUSINESS_CLASS, 60, 6A, 15F",
                "ECONOMY_CLASS, 90, 16A, 30F"
        })
        @DisplayName("Generates exact seat inventory and boundary seats per cabin")
        void generatesExpectedSeatsAndBoundaries(SeatType cabin,
                                                 int expectedCount,
                                                 String firstSeat,
                                                 String lastSeat) {
            List<Seat> seats = system.getSeatsByType(cabin);

            assertEquals(expectedCount, seats.size());
            assertEquals(firstSeat, seats.get(0).getSeatNumber());
            assertEquals(lastSeat, seats.get(seats.size() - 1).getSeatNumber());
            assertTrue(seats.stream().allMatch(s -> s.getSeatType() == cabin));
        }

        @ParameterizedTest(name = "Seat {1} in {0} -> valid={2}")
        @CsvSource({
                "FIRST_CLASS, 1A, true",
                "FIRST_CLASS, 5F, true",
                "FIRST_CLASS, 3C, true",
                "FIRST_CLASS, 6A, false",
                "BUSINESS_CLASS, 6A, true",
                "BUSINESS_CLASS, 15F, true",
                "BUSINESS_CLASS, 10D, true",
                "BUSINESS_CLASS, 5F, false",
                "BUSINESS_CLASS, 16A, false",
                "ECONOMY_CLASS, 16A, true",
                "ECONOMY_CLASS, 30F, true",
                "ECONOMY_CLASS, 22B, true",
                "ECONOMY_CLASS, 15F, false",
                "ECONOMY_CLASS, 31A, false"
        })
        @DisplayName("Validates seat numbers against cabin row boundaries and seat letters")
        void validatesSeatNumberPerCabin(SeatType cabin, String seatNumber, boolean expectedValid) {
            assertEquals(expectedValid, cabin.isValidSeatNumber(seatNumber));
        }

        @Test
        @DisplayName("Supports injecting a custom subset of SeatFactory implementations")
        void supportsCustomFactorySubset() {
            List<SeatFactory> factories = List.of(
                    new FirstClassSeatFactory(),
                    new BusinessClassSeatFactory(),
                    new EconomyClassSeatFactory()
            );
            BookingSystem customSystem = new BookingSystem(List.of(factories.get(0), factories.get(2)));

            assertEquals(30, customSystem.getSeatsByType(SeatType.FIRST_CLASS).size());
            assertEquals(90, customSystem.getSeatsByType(SeatType.ECONOMY_CLASS).size());
            assertTrue(customSystem.getSeatsByType(SeatType.BUSINESS_CLASS).isEmpty());
        }
    }

    // =========================================================================
    // Functionality 2: Seat Booking & Date-Specific Availability
    // =========================================================================

    @Nested
    @DisplayName("Seat Booking Behavior")
    class BookingBehaviorTests {

        @Test
        @DisplayName("Books an available seat on a date and records booking on passenger and seat")
        void booksAvailableSeatSuccessfully() {
            OperationResult result = system.bookSeat(101, "Mariam Said", "1A", SeatType.FIRST_CLASS, dayOne);

            assertTrue(result.success());
            Passenger passenger = system.findPassenger(101);
            assertNotNull(passenger);
            assertEquals("Mariam Said", passenger.getName());
            assertEquals(List.of(new Booking(101, "1A", dayOne)), passenger.getBookings());

            Seat seat = system.getSeatsByType(SeatType.FIRST_CLASS).get(0);
            assertTrue(seat.isBookedOn(dayOne));
            assertFalse(seat.isBookedOn(dayTwo));
        }

        @Test
        @DisplayName("Allows multiple bookings for the same passenger across different dates/seats")
        void allowsMultipleBookingsForSamePassenger() {
            assertTrue(system.bookSeat(101, "Mariam Said", "2A", SeatType.FIRST_CLASS, dayOne).success());
            assertTrue(system.bookSeat(101, "Mariam Said", "18C", SeatType.ECONOMY_CLASS, dayTwo).success());

            Passenger passenger = system.findPassenger(101);
            assertNotNull(passenger);
            assertEquals(2, passenger.getBookings().size());
        }

        @Test
        @DisplayName("Rejects booking the same seat on the same date, but allows booking on another date")
        void enforcesPerDateSeatExclusivity() {
            assertTrue(system.bookSeat(101, "Mariam Said", "7B", SeatType.BUSINESS_CLASS, dayOne).success());

            OperationResult sameDayConflict = system.bookSeat(102, "Yassine", "7B", SeatType.BUSINESS_CLASS, dayOne);
            OperationResult nextDaySuccess = system.bookSeat(102, "Yassine", "7B", SeatType.BUSINESS_CLASS, dayTwo);

            assertFalse(sameDayConflict.success());
            assertTrue(nextDaySuccess.success());
        }

        @Test
        @DisplayName("Rejects booking when seat number does not belong to selected cabin")
        void rejectsCabinAndSeatMismatch() {
            OperationResult result = system.bookSeat(101, "Mariam Said", "1A", SeatType.ECONOMY_CLASS, dayOne);

            assertFalse(result.success());
            assertNull(system.findPassenger(101));
        }

        @Test
        @DisplayName("Rejects booking for non-existent seat numbers")
        void rejectsUnknownSeatNumber() {
            OperationResult result = system.bookSeat(101, "Mariam Said", "0A", SeatType.FIRST_CLASS, dayOne);

            assertFalse(result.success());
        }

        @ParameterizedTest(name = "Invalid passengerId={0}")
        @ValueSource(ints = {0, -1, -100})
        @DisplayName("Rejects non-positive passenger IDs")
        void rejectsNonPositivePassengerId(int invalidId) {
            OperationResult result = system.bookSeat(invalidId, "Mariam Said", "1A", SeatType.FIRST_CLASS, dayOne);

            assertFalse(result.success());
        }

        @ParameterizedTest(name = "Blank/null passenger name: [{0}]")
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t"})
        @DisplayName("Rejects null, empty, or whitespace-only passenger names")
        void rejectsBlankPassengerName(String invalidName) {
            OperationResult result = system.bookSeat(101, invalidName, "1A", SeatType.FIRST_CLASS, dayOne);

            assertFalse(result.success());
        }

        @Test
        @DisplayName("Rejects booking when travel date is null")
        void rejectsNullTravelDate() {
            OperationResult result = system.bookSeat(101, "Mariam Said", "1A", SeatType.FIRST_CLASS, null);

            assertFalse(result.success());
        }
    }

    // =========================================================================
    // Functionality 3: Booking Cancellation & Rebooking
    // =========================================================================

    @Nested
    @DisplayName("Booking Cancellation Behavior")
    class CancellationBehaviorTests {

        @Test
        @DisplayName("Cancelling a booking frees the seat for that date and removes it from passenger")
        void cancelsBookingAndFreesSeat() {
            assertTrue(system.bookSeat(101, "Mariam Said", "20E", SeatType.ECONOMY_CLASS, dayOne).success());

            OperationResult cancelResult = system.cancelBooking(101, "20E", dayOne);
            OperationResult rebookResult = system.bookSeat(102, "Yassine", "20E", SeatType.ECONOMY_CLASS, dayOne);

            assertTrue(cancelResult.success());
            assertTrue(rebookResult.success());

            Passenger firstPassenger = system.findPassenger(101);
            assertNotNull(firstPassenger);
            assertTrue(firstPassenger.getBookings().isEmpty());

            Passenger secondPassenger = system.findPassenger(102);
            assertNotNull(secondPassenger);
            assertEquals(1, secondPassenger.getBookings().size());
        }

        @Test
        @DisplayName("Cancelling on one date leaves bookings on other dates intact")
        void cancelsOnlyTargetDateBooking() {
            assertTrue(system.bookSeat(101, "Mariam Said", "12A", SeatType.BUSINESS_CLASS, dayOne).success());
            assertTrue(system.bookSeat(101, "Mariam Said", "12A", SeatType.BUSINESS_CLASS, dayTwo).success());

            assertTrue(system.cancelBooking(101, "12A", dayOne).success());

            Passenger passenger = system.findPassenger(101);
            assertNotNull(passenger);
            List<Booking> remaining = passenger.getBookings();
            assertEquals(1, remaining.size());
            assertEquals(dayTwo, remaining.get(0).getTravelDate());
        }

        @Test
        @DisplayName("Rejects cancellation when passenger ID, seat, or date does not match")
        void rejectsMismatchedOrNonExistentCancellation() {
            assertTrue(system.bookSeat(101, "Mariam Said", "4F", SeatType.FIRST_CLASS, dayOne).success());

            assertFalse(system.cancelBooking(999, "4F", dayOne).success());
            assertFalse(system.cancelBooking(101, "4F", dayTwo).success());
            assertFalse(system.cancelBooking(101, "25A", dayOne).success());

            Passenger passenger = system.findPassenger(101);
            assertNotNull(passenger);
            assertEquals(1, passenger.getBookings().size());
        }
    }

    // =========================================================================
    // Domain Rule Guards: Entity Invariants
    // =========================================================================

    @Nested
    @DisplayName("Domain Entity Invariants")
    class EntityInvariantTests {

        @Test
        @DisplayName("Passenger constructor enforces positive ID and non-blank name")
        void passengerEnforcesInvariants() {
            assertThrows(IllegalArgumentException.class, () -> new Passenger(0, "Mariam Said"));
            assertThrows(IllegalArgumentException.class, () -> new Passenger(-3, "Mariam Said"));
            assertThrows(IllegalArgumentException.class, () -> new Passenger(1, "   "));
        }

        @Test
        @DisplayName("Booking constructor enforces positive passenger ID, seat number, and date")
        void bookingEnforcesInvariants() {
            assertThrows(IllegalArgumentException.class, () -> new Booking(0, "1A", dayOne));
            assertThrows(IllegalArgumentException.class, () -> new Booking(1, "  ", dayOne));
            assertThrows(IllegalArgumentException.class, () -> new Booking(1, "1A", null));
        }

        @Test
        @DisplayName("Seat prevents duplicate active bookings on same date while keeping history")
        void seatPreventsDuplicateDateBookingAndPreservesHistory() {
            Seat seat = new Seat("1A", SeatType.FIRST_CLASS);
            Booking first = new Booking(101, "1A", dayOne);
            Booking second = new Booking(102, "1A", dayOne);

            assertTrue(seat.addBooking(first));
            assertFalse(seat.addBooking(second));
            assertNotNull(seat.cancelBooking(101, dayOne));
            assertTrue(seat.addBooking(second));

            assertEquals(1, seat.getBookings().size());
            assertEquals(second, seat.getBookings().get(0));
        }
    }
}