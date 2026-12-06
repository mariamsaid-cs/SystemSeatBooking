package RefactoredVersion.model;


public class FirstClassSeatFactory extends SeatFactory {
    public FirstClassSeatFactory() {
        super(SeatType.FIRST_CLASS);
    }

    @Override
    protected Seat createSeat(String seatNumber) {
        return new Seat(seatNumber, SeatType.FIRST_CLASS);
    }
}