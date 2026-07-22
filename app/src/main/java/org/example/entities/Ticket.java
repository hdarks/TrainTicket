package org.example.entities;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.example.enums.BookingStatus;
import org.example.enums.CoachType;
import org.example.enums.SeatType;

public class Ticket {
    private String ticketId;
    private String pnrNumber;
    private String userId;
    private String source;
    private String destination;
    private String dateOfTravel;
    private double ticketFare;
    private String trainId;
    private String trainNo;
    private int coachNumber;
    private CoachType coachType;
    private int seatNumber;
    private SeatType seatType;
    private BookingStatus bookingStatus;
    private String cancelledAT;
    private Integer racNumber;
    private Integer waitingNumber;

    public Ticket() {}

    public Ticket(String ticketId,String pnrNumber, String userId, String source, String destination, String dateOfTravel,
                  double ticketFare, String trainId, String trainNo, int coachNumber, CoachType coachType, int seatNumber,
                  SeatType seatType, BookingStatus bookingStatus, String cancelledAT, Integer racNumber, Integer waitingNumber) {
        this.ticketId = ticketId;
        this.pnrNumber = pnrNumber;
        this.userId = userId;
        this.source = source;
        this.destination = destination;
        this.dateOfTravel = dateOfTravel;
        this.ticketFare = ticketFare;
        this.trainId = trainId;
        this.trainNo = trainNo;
        this.coachNumber = coachNumber;
        this.coachType = coachType;
        this.seatNumber = seatNumber;
        this.seatType = seatType;
        this.bookingStatus = bookingStatus;
        this.cancelledAT = cancelledAT;
        this.racNumber = racNumber;
        this.waitingNumber = waitingNumber;
    }

    @JsonIgnore
    public String getTicketInfo() {
        return String.format("PNR: %s | %s -> %s | Status: %s", pnrNumber, source, destination, bookingStatus);
    }

    public String getTicketId() {
        return ticketId;
    }
    public String getPnrNumber() { return pnrNumber; }
    public String getUserId() {
        return userId;
    }
    public String getSource() {
        return source;
    }
    public String getDestination() {
        return destination;
    }
    public String getDateOfTravel() {
        return dateOfTravel;
    }
    public double getTicketFare() { return ticketFare; }
    public String getTrainId() {
        return trainId;
    }
    public String getTrainNo() { return trainNo; }
    public int getCoachNumber() { return coachNumber; }
    public CoachType getCoachType() { return coachType; }
    public int getSeatNumber() { return seatNumber; }
    public SeatType getSeatType() { return seatType; }
    public BookingStatus getBookingStatus() { return bookingStatus; }
    public String getCancelledAT() { return cancelledAT; }
    public Integer getRacNumber() { return racNumber; }
    public Integer getWaitingNumber() { return waitingNumber; }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }
    public void setPnrNumber(String pnrNumber) { this.pnrNumber = pnrNumber; }
    public void setUserId(String userId) {
        this.userId = userId;
    }
    public void setSource(String source) {
        this.source = source;
    }
    public void setDestination(String destination) {
        this.destination = destination;
    }
    public void setDateOfTravel(String dateOfTravel) {
        this.dateOfTravel = dateOfTravel;
    }
    public void setTicketFare(double ticketFare) { this.ticketFare = ticketFare; }
    public void setTrainId(String trainId) { this.trainId = trainId; }
    public void setTrainNo(String trainNo) { this.trainNo = trainNo; }
    public void setCoachNumber(int coachNumber) { this.coachNumber = coachNumber; }
    public void setCoachType(CoachType coachType) { this.coachType = coachType; }
    public void setSeatNumber(int seatNumber) { this.seatNumber = seatNumber; }
    public void setSeatType(SeatType seatType) { this.seatType = seatType; }
    public void setBookingStatus(BookingStatus bookingStatus) { this.bookingStatus = bookingStatus; }
    public void setCancelledAT(String cancelledAT) { this.cancelledAT = cancelledAT; }
    public void setRacNumber(Integer racNumber) { this.racNumber = racNumber; }
    public void setWaitingNumber(Integer waitingNumber) { this.waitingNumber = waitingNumber; }

    public void printTicket() {
        System.out.println("==============================");
        System.out.println("PNR Number    : "+pnrNumber);
        System.out.println("Train Number  : "+trainNo);
        System.out.println("Departure     : "+source);
        System.out.println("Arrival       : "+destination);
        System.out.println("Date          : "+dateOfTravel);
        System.out.println("Coach         : "+coachNumber+" ("+coachType+")");
        System.out.println("Seat Number   : "+seatNumber+" ("+seatType+")");
        System.out.println("Status        : "+bookingStatus);
        if (bookingStatus == BookingStatus.RAC) {
            System.out.println("RAC Number    : "+racNumber);
        }
        if (bookingStatus == BookingStatus.WAITING) {
            System.out.println("Waiting Number: WL-"+waitingNumber);
        }
        System.out.println("Total Fare    : "+ticketFare);
        System.out.println("==============================");
    }
}