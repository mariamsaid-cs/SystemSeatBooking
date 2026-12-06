package RefactoredVersion.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Seat {
    private final String seatNumber;
    private final SeatType seatType;
    private final List<Booking> bookings;

    public Seat(String seatNumber, SeatType type){
        this.seatNumber = Objects.requireNonNull(seatNumber, "seatNumber must not be null");
        this.seatType = Objects.requireNonNull(type, "seatType must not be null");
        this.bookings = new ArrayList<>();
    }

    public String getSeatNumber(){return seatNumber;}

    public SeatType getSeatType(){return seatType;}

    public List<Booking> getBookings(){return Collections.unmodifiableList(bookings);}

    public boolean isBookedOn(LocalDate date){
        for(Booking b : bookings){
            if(b.getTravelDate().equals(date)){
                return true;
            }
        }
        return false;
    }

    public boolean addBooking(Booking b){
        if(b == null || isBookedOn(b.getTravelDate())){
            return false;
        }
        return bookings.add(b);
    }

    public Booking cancelBooking(int passengerId, LocalDate date){
        for(int i = 0; i < bookings.size(); i++){
            Booking current = bookings.get(i);
            if(current.getPassengerId() == passengerId && current.getTravelDate().equals(date)){
                return bookings.remove(i);
            }
        }
        return null;
    }
}
