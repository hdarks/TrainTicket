package org.example.entities;

import org.example.enums.SeatType;

public class Seat {
    private int seatNumber;
    private SeatType seatType;
    private boolean booked;

    public Seat () {}

    public int getSeatNumber() { return seatNumber; }
    public SeatType getSeatType() { return seatType; }
    public boolean isBooked() { return booked; }

    public void setSeatNumber(int seatNumber) { this.seatNumber = seatNumber; }
    public void setSeatType(SeatType seatType) { this.seatType = seatType; }
    public void setBooked(boolean booked) { this.booked = booked; }
}