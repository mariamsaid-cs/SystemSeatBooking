package RefactoredVersion.model;


public class BusinessClassSeatFactory extends SeatFactory {
    public BusinessClassSeatFactory() {
        super(SeatType.BUSINESS_CLASS);
    }

    @Override
    protected Seat createSeat(String seatNumber) {
        return new Seat(seatNumber, SeatType.BUSINESS_CLASS);
    }
}