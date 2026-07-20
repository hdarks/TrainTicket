package org.example.entities;

import org.example.enums.SeatType;

import java.util.List;

public class Seat {
    private int coachNumber;
    private int row;
    private int column;
    private int seatNumber;
    private SeatType seatType;
    private boolean booked;

    public Seat () {}

    public int getCoachNumber() { return coachNumber; }
    public int getRow() { return row; }
    public int getColumn() { return column; }
    public int getSeatNumber() { return seatNumber; }
    public SeatType getSeatType() { return seatType; }
    public boolean isBooked() { return booked; }

    public void setCoachNumber(int coachNumber) { this.coachNumber = coachNumber; }
    public void setRow(int row) { this.row = row; }
    public void setColumn(int column) { this.column = column; }
    public void setSeatNumber(int seatNumber) { this.seatNumber = seatNumber; }
    public void setSeatType(SeatType seatType) { this.seatType = seatType; }
    public void setBooked(boolean booked) { this.booked = booked; }
}