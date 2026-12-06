package RefactoredVersion.model;

import java.time.LocalDate;
import java.util.*;

public class BookingSystem {
    private final Map<String, Seat> seatMap;
    private final Map<Integer, Passenger> passengerMap;

    public BookingSystem(){
        this(List.of(
                new FirstClassSeatFactory(),
                new BusinessClassSeatFactory(),
                new EconomyClassSeatFactory()
        ));
    }
    public BookingSystem(List<SeatFactory> factories){
        this.seatMap = new HashMap<>();
        this.passengerMap = new HashMap<>();
        for(SeatFactory factory : factories){
            for(Seat seat : factory.creatCabinSeats()){
                this.seatMap.put(seat.getSeatNumber(), seat);
            }
        }
    }

//    private void initializeSeats(){
//        for(SeatType type : SeatType.values()){
//            for(int row = 1; row <= 30; row++){
//                if(!type.isValidRow(row)){
//                    continue;
//                }
//                for(char col = 'A'; col <= 'F'; col++){
//                    String seatNumber = row + String.valueOf(col);
//                    seatMap.put(seatNumber, new Seat(seatNumber, type));
//                }
//            }
//        }
//    }

    public OperationResult bookSeat(int passengerId,
                                    String passengerName,
                                    String seatNumber,
                                    SeatType seatClass,
                                    LocalDate travelDate){
        if (passengerId <= 0) {
            return new OperationResult(false, "Passenger ID must be positive.");
        }
        if (passengerName == null || passengerName.isBlank()) {
            return new OperationResult(false, "Passenger name must not be blank.");
        }
        if (travelDate == null) {
            return new OperationResult(false, "Travel date must not be null.");
        }

        Seat seat = seatMap.get(seatNumber);
        if(seat == null || seat.getSeatType() != seatClass){
            return new OperationResult(false, "Seat " + seatNumber + " is not valid for " + seatClass + ".");
        }
        if(seat.isBookedOn(travelDate)){
            return new OperationResult(false, "Seat " + seatNumber + " is already booked on " + travelDate + ".");
        }

        Passenger passenger = passengerMap.computeIfAbsent(passengerId, id -> new Passenger(id, passengerName));
        Booking booking = new Booking(passengerId, seatNumber, travelDate);

        seat.addBooking(booking);
        passenger.addBooking(booking);

        return new OperationResult(true, "Seat " + seatNumber + " booked for " + passengerName + " on " + travelDate + ".");
    }

    public OperationResult cancelBooking(int passengerId, String seatNumber, LocalDate travelDate) {
        Seat seat = seatMap.get(seatNumber);
        if (seat == null) {
            return new OperationResult(false, "Seat " + seatNumber + " does not exist.");
        }

        Booking removed = seat.cancelBooking(passengerId, travelDate);
        if (removed == null) {
            return new OperationResult(false,
                    "No booking found for passenger " + passengerId + " on seat " + seatNumber + " for " + travelDate + ".");
        }

        Passenger passenger = passengerMap.get(passengerId);
        if (passenger != null) {
            passenger.removeBooking(removed);
        }

        return new OperationResult(true,
                "Booking cancelled for passenger " + passengerId + " on seat " + seatNumber + " for " + travelDate + ".");
    }

    public List<Seat> getSeatsByType(SeatType seatType) {
        List<Seat> matching = new ArrayList<>();
        for (Seat seat : seatMap.values()) {
            if (seat.getSeatType() == seatType) {
                matching.add(seat);
            }
        }
        matching.sort(Comparator
                .comparing((Seat s) -> Integer.parseInt(s.getSeatNumber().replaceAll("\\D+", "")))
                .thenComparing(s -> s.getSeatNumber().replaceAll("\\d+", "")));
        return matching;
    }

    public Passenger findPassenger(int passengerId){
        return passengerMap.get(passengerId);
    }
}
