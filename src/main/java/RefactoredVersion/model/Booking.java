package RefactoredVersion.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Immutable model representing a single seat reservation for a passenger on a specific date.
 *
 * Why this design:
 * - Fields are {@code private final} with no setters so a booking cannot be mutated after creation.
 * - Non-null checks in the constructor fail fast if required reference fields are missing.
 * - {@code equals} and {@code hashCode} are based on all three fields so two bookings with
 *   the same passenger, seat, and date behave as equal (useful in sets, maps, and tests).
 */

public class Booking {
    private final int passengerId;
    private final String seatNumber;
    private final LocalDate travelDate;

    /**
     * Creates a new immutable booking.
     *
     * @param passengerId identifier of the passenger making the booking
     * @param seatNumber  non-null seat code (for example, "12B")
     * @param travelDate  non-null date of travel
     * @throws NullPointerException if {@code seatNumber} or {@code travelDate} is null
     */
    public Booking(int passengerId, String seatNumber, LocalDate travelDate) {
        if (passengerId <= 0) {
            throw new IllegalArgumentException("passengerId must be positive");
        }
        if (seatNumber == null || seatNumber.isBlank()) {
            throw new IllegalArgumentException("seatNumber must not be null or blank");
        }
        if (travelDate == null) {
            throw new IllegalArgumentException("travelDate must not be null");
        }
        this.passengerId = passengerId;
        this.seatNumber = seatNumber;
        this.travelDate = travelDate;
    }

    public int getPassengerId(){return passengerId;}

    public String getSeatNumber(){return seatNumber;}

    public LocalDate getTravelDate(){return travelDate;}

    /**
     * Compares this booking to another object by field values rather than memory address.
     * Uses pattern matching ({@code instanceof Booking other}) to avoid a separate cast.
     */
    @Override
    public boolean equals(Object o){
        if(this == o) return true;
        if(!(o instanceof Booking other)) return false;
        return passengerId == other.passengerId
                && seatNumber.equals(other.seatNumber)
                && travelDate.equals(other.travelDate);

    }

    /** Generates a hash consistent with {@link #equals(Object)} across all three fields. */
    @Override
    public int hashCode(){
        return Objects.hash(passengerId, seatNumber, travelDate);
    }
}
