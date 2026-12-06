package RefactoredVersion.model;

public class EconomyClassSeatFactory extends SeatFactory {
    public EconomyClassSeatFactory() {
        super(SeatType.ECONOMY_CLASS);
    }

    @Override
    protected Seat createSeat(String seatNumber) {
        return new Seat(seatNumber, SeatType.ECONOMY_CLASS);
    }
}