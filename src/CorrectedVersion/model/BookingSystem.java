package CorrectedVersion.model;

import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.PriorityQueue;

// BookingSystem class to manage the bookings using hash tables
public class BookingSystem {
    private HashMap<String, Seat> seatMap;
    private HashMap<Integer, Passenger> passengerMap;

    public BookingSystem() {
        this.seatMap = new HashMap<String, Seat>();
        this.passengerMap = new HashMap<Integer, Passenger>();
    }

    /** Books a seat if it exists and is AVAILABLE; sets it to BOOKED (true) on success. */
    public static void bookSeat(Map<String, Boolean> firstClass,
                                Map<String, Boolean> businessClass,
                                Map<String, PriorityQueue<Date>> economyClass,
                                long travelDate,
                                String seatNumber,
                                SeatType seatClass) {
        boolean alreadyBooked = false;

        if (seatClass == SeatType.FIRST_CLASS && firstClass != null && firstClass.containsKey(seatNumber)) {
            alreadyBooked = Boolean.TRUE.equals(firstClass.get(seatNumber)); // true = booked
        } else if (seatClass == SeatType.BUSINESS_CLASS && businessClass != null && businessClass.containsKey(seatNumber)) {
            alreadyBooked = Boolean.TRUE.equals(businessClass.get(seatNumber)); // true = booked
        } else if (seatClass == SeatType.ECONOMY_CLASS && economyClass != null && economyClass.containsKey(seatNumber)) {
            alreadyBooked = !economyClass.get(seatNumber).isEmpty(); // non-empty queue = booked
        }

        if (alreadyBooked) {
            System.out.println("Seat " + seatNumber + " is already booked for the travel date " + new Date(travelDate));
            return;
        }

        // Seat is available -> book it (set to true)
        if (seatClass == SeatType.FIRST_CLASS && firstClass != null) {
            firstClass.put(seatNumber, true); // true = now booked
            System.out.println("Seat " + seatNumber + " in First Class is booked for the travel date " + new Date(travelDate));
        } else if (seatClass == SeatType.BUSINESS_CLASS && businessClass != null) {
            businessClass.put(seatNumber, true); // true = now booked
            System.out.println("Seat " + seatNumber + " in Business Class is booked for the travel date " + new Date(travelDate));
        } else if (seatClass == SeatType.ECONOMY_CLASS && economyClass != null) {
            PriorityQueue<Date> dates = economyClass.getOrDefault(seatNumber, new PriorityQueue<Date>());
            dates.add(new Date(travelDate));
            economyClass.put(seatNumber, dates);
            System.out.println("Seat " + seatNumber + " in Economy Class is booked for the travel date " + new Date(travelDate));
        }
    }

    /** Prints "Available"/"Booked" for every seat in First, Business, and Economy. */
    public static void displayCurrentReservations(Map<String, Boolean> firstClass,
                                                  Map<String, Boolean> businessClass,
                                                  Map<String, PriorityQueue<Date>> economyClass) {
        System.out.println("CURRENT RESERVATIONS\n");

        System.out.println("First Class:");
        for (Map.Entry<String, Boolean> entry : firstClass.entrySet()) {
            System.out.print(entry.getKey() + ": ");
            // true = booked, false = available
            System.out.println(Boolean.TRUE.equals(entry.getValue()) ? "Booked" : "Available");
        }

        System.out.println("\nBusiness Class:");
        for (Map.Entry<String, Boolean> entry : businessClass.entrySet()) {
            System.out.print(entry.getKey() + ": ");
            System.out.println(Boolean.TRUE.equals(entry.getValue()) ? "Booked" : "Available");
        }

        System.out.println("\nEconomy Class:");
        for (Map.Entry<String, PriorityQueue<Date>> entry : economyClass.entrySet()) {
            String seat = entry.getKey();
            PriorityQueue<Date> bookings = entry.getValue();
            System.out.print(seat + ": ");
            if (bookings.isEmpty()) {
                System.out.println("Available");
            } else {
                System.out.print("Booked by passengers ");
                Iterator<Date> iterator = bookings.iterator();
                while (iterator.hasNext()) {
                    System.out.print(iterator.next().getTime() + " ");
                }
                System.out.println();
            }
        }
    }

    /** Initializes every seat in all three classes as AVAILABLE (false / empty queue). */
    public static void initializeSeats(Map<String, Boolean> firstClass,
                                       Map<String, Boolean> businessClass,
                                       Map<String, PriorityQueue<Date>> economyClass) {
        // First class (rows 1-5)
        for (int i = 1; i <= 5; i++) {
            for (char j = 'A'; j <= 'F'; j++) {
                firstClass.put(i + "" + j, false); // false = available
            }
        }

        // Business class (rows 6-15)
        for (int i = 6; i <= 15; i++) {
            for (char j = 'A'; j <= 'F'; j++) {
                businessClass.put(i + "" + j, false); // false = available
            }
        }

        // Economy class (rows 16-30)
        for (int i = 16; i <= 30; i++) {
            for (char j = 'A'; j <= 'F'; j++) {
                economyClass.put(i + "" + j, new PriorityQueue<Date>()); // empty queue = available
            }
        }
    }

    /** Cancels a booking: sets the seat back to AVAILABLE (false) or removes the matching Date from Economy's queue. */
    public static boolean cancelBooking(Map<String, Boolean> firstClass,
                                        Map<String, Boolean> businessClass,
                                        Map<String, PriorityQueue<Date>> economyClass,
                                        String passengerId,
                                        String seat) {
        boolean cancelled = false;

        if (firstClass != null && firstClass.containsKey(seat)) {
            if (!Boolean.TRUE.equals(firstClass.get(seat))) { // false = not booked
                System.out.println("Cancellation failed: Seat " + seat + " is not booked");
            } else {
                firstClass.put(seat, false); // set back to available
                cancelled = true;
            }
        } else if (businessClass != null && businessClass.containsKey(seat)) {
            if (!Boolean.TRUE.equals(businessClass.get(seat))) {
                System.out.println("Cancellation failed: Seat " + seat + " is not booked");
            } else {
                businessClass.put(seat, false);
                cancelled = true;
            }
        } else if (economyClass != null && economyClass.containsKey(seat)) {
            PriorityQueue<Date> dates = economyClass.get(seat);
            if (dates.isEmpty()) {
                System.out.println("Cancellation failed: Seat " + seat + " is not booked");
            } else {
                try {
                    long targetTime = Long.parseLong(passengerId);
                    Iterator<Date> iterator = dates.iterator();
                    while (iterator.hasNext()) {
                        Date next = iterator.next();
                        if (next.getTime() == targetTime) {
                            iterator.remove();
                            cancelled = true;
                            break;
                        }
                    }
                    if (!cancelled) {
                        System.out.println("Cancellation failed: Passenger " + passengerId + " did not book seat " + seat);
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Cancellation failed: Invalid passenger ID format for Economy class.");
                }
            }
        } else {
            System.out.println("Cancellation failed: Seat " + seat + " does not exist");
        }

        if (cancelled) {
            System.out.println("Booking cancelled for passenger " + passengerId + " on seat " + seat);
        }

        return cancelled;
    }

    // Helper method to remove a booking from a passenger's list of bookings
    private void removeBookingFromPassenger(Booking booking) {
        Passenger passenger = passengerMap.get(booking.getPassengerId());
        if (passenger != null) {
            passenger.getBookings().remove(booking);
        }
    }
}