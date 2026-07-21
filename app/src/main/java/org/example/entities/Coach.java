package org.example.entities;

import org.example.enums.CoachType;

import java.util.List;

public class Coach {
    private int coachNumber;
    private CoachType coachType;
    private int maxSeats;
    private List<Seat> seats;

    public Coach() {}

    public Coach(int coachNumber, CoachType coachType, int maxSeats, List<Seat> seats) {
        this.coachNumber = coachNumber;
        this.coachType = coachType;
        this.maxSeats = maxSeats;
        this.seats = seats;
    }

    public int getCoachNumber() { return coachNumber; }
    public CoachType getCoachType() { return coachType; }
    public int getMaxSeats() { return maxSeats; }
    public List<Seat> getSeats() { return seats; }

    public void setCoachNumber(int coachNumber) { this.coachNumber = coachNumber; }
    public void setCoachType(CoachType coachType) { this.coachType = coachType; }
    public void setMaxSeats(int maxSeats) { this.maxSeats = maxSeats; }
    public void setSeats(List<Seat> seats) { this.seats = seats; }
}