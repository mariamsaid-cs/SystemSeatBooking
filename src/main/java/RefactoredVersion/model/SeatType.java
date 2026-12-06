package RefactoredVersion.model;

/**
 * Represents a cabin class with a fixed row range (inclusive) and seat format A-F.
 * How this enum works:
 * - Each constant (FIRST_CLASS, BUSINESS_CLASS, ECONOMY_CLASS) is a single immutable
 *   SeatType instance created by the private constructor with its own minRow/maxRow.
 * - Calling a method on a constant uses that constant's row bounds (e.g., BUSINESS_CLASS
 *   checks rows 6..15).
 */


public enum SeatType {
    FIRST_CLASS(1, 5),
    BUSINESS_CLASS(6, 15),
    ECONOMY_CLASS(16, 30);

    private final int minRow;
    private final int maxRow;

    SeatType(int minRow, int maxRow){
        if(minRow <= 0 || maxRow < 0){
            throw new IllegalArgumentException("Invalid row range: " + minRow + ".." + maxRow);
        }
        this.maxRow = maxRow;
        this.minRow = minRow;
    }

    public int getMinRow(){return minRow;}
    public int getMaxRow(){return maxRow;}


    /** Returns true if {@code row} falls inside this cabin's [minRow, maxRow] range. */
    public boolean isValidRow(int row){
        return row >= minRow && row <= maxRow;
    }


    /**
     * Validates a seat string (like "3A" or "14c") against BOTH format and this cabin's rows:
     * 1. Guards against null and enforces 1-2 digits followed by a letter A-F (case-insensitive).
     * 2. Splits the leading digits into an int row and the trailing letter into uppercase col.
     * 3. Checks that the row belongs to this SeatType and the column is between 'A' and 'F'.
     */
    public boolean isValidSeatNumber(String seatNumber){
        if(seatNumber == null || !seatNumber.matches("\\d{1,2}[A-Fa-f]")){
            return false;
        }
        int row = Integer.parseInt(seatNumber.substring(0, seatNumber.length() - 1));
        int col = Character.toUpperCase(seatNumber.charAt(seatNumber.length() - 1));
        return isValidRow(row) && col >= 'A' && col <= 'F';
    }
}
