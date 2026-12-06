package RefactoredVersion.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Passenger {
    private final int passengerId;
    private final String name;
    private final List<Booking> bookings;

    public Passenger(int id, String name) {
        if (id <= 0) {
            throw new IllegalArgumentException("passengerId must be positive");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be null or blank");
        }
        this.passengerId = id;
        this.name = name.trim();
        this.bookings = new ArrayList<>();
    }

    public int getPassengerId(){return passengerId;}

    public String getName(){return name;}

    public List<Booking> getBookings(){return Collections.unmodifiableList(bookings);}

    public boolean addBooking(Booking b){
        if(b != null && !bookings.contains(b)){
            return bookings.add(b);
        }
        return false;
    }

    public boolean removeBooking(Booking b){
        return bookings.remove(b);
    }
}
