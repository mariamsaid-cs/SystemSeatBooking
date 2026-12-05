package RefactoredVersion.model;

import java.util.List;
import java.util.ArrayList;

public abstract class SeatFactory {
    private static final char FIRST_COLUMN = 'A';
    private static final char LAST_COLUMN = 'F';

    private final SeatType seatType;

    protected SeatFactory(SeatType seatType){
        this.seatType = seatType;
    }

    //Factory method
    protected abstract Seat createSeat(String seatNumber);

    public List<Seat> creatCabinSeats(){
        List<Seat> seats = new ArrayList<>();
        for(int row = seatType.getMinRow(); row <= seatType.getMaxRow(); row++){
            for(char col = FIRST_COLUMN; col <= LAST_COLUMN; col++){
                String seatNumber = row + String.valueOf(col);
                seats.add(createSeat(seatNumber));
            }
        }
        return seats;
    }

    public SeatType getSeatType(){return seatType;}
}
