package RefactoredVersion.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Passenger {
    private final int passengerId;
    private final String name;
    private final List<Booking> bookings;

    public Passenger(int id, String name){
        this.passengerId = id;
        this.name = name;
        this.bookings = new ArrayList<>();
    }

    public int getPassengerId(){return passengerId;}

    public String getName(){return name;}

    public List<Booking> getBookings(){return Collections.unmodifiableList(bookings);}

    public void addBooking(Booking b){
        if(b != null && !bookings.contains(b)){
            bookings.add(b);
        }
    }

    public boolean removeBooking(Booking b){
        return bookings.remove(b);
    }
}
