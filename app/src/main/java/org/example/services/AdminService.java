package org.example.services;

import org.example.entities.*;
import org.example.enums.BookingStatus;
import org.example.enums.CoachType;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class AdminService {
    private final TicketService ticketService;
    private final RefundService refundService;
    private final UserService userService;
    private final TrainService trainService;

    public AdminService(TicketService ticketService, RefundService refundService,
                        UserService userService, TrainService trainService) {
        this.ticketService = ticketService;
        this.refundService = refundService;
        this.userService = userService;
        this.trainService = trainService;
    }

    public int getTotalUsers() {
        return userService.getTotalUsers();
    }
    public int getTotalTrains() {
        return trainService.getTotalTrains();
    }
    public int getTotalBookings() {
        return ticketService.getTotalBookings();
    }
    public int getConfirmedBookings() {
        return ticketService.getTicketByStatus(BookingStatus.CONFIRMED).size();
    }
    public int getRacBookings() {
        return ticketService.getTicketByStatus(BookingStatus.RAC).size();
    }
    public int getWaitingBookings() {
        return ticketService.getTicketByStatus(BookingStatus.WAITING).size();
    }
    public int getCancelledBookings() {
        return ticketService.getTicketByStatus(BookingStatus.CANCELLED).size();
    }
    public double getTotalRefundAmount() {
        return refundService.getTotalRefundAmount();
    }
    public double getGrossRevenue() {
        return ticketService.loadAllTickets().stream()
                .mapToDouble(Ticket::getTicketFare)
                .sum();
    }
    public double getNetRevenue() {
        return getGrossRevenue() - getTotalRefundAmount();
    }
    public RevenueReport getRevenueReport() {
        double gross = getGrossRevenue();
        double refunds = getTotalRefundAmount();
        return new RevenueReport(gross, refunds, gross-refunds);
    }

    public double getOccupancyPercentage(Train train) {
        return trainService.getOccupancyPercentage(train);
    }
    public int getTotalSeats(Train train) {
        return trainService.getTotalSeats(train);
    }
    public int getBookedSeats(Train train) {
        return trainService.getBookedSeats(train);
    }
    public int getAvailableSeats(Train train) {
        return trainService.getAvailableSeats(train);
    }

    public List<Train> getAllTrains() {
        return trainService.getAllTrains();
    }
    public Optional<Train> getTrainById(String trainId) { return trainService.getTrainById(trainId); }
    public void createTrain(String trainId, String trainNo, List<String> stations, Map<String, String> stationTimes,
                            Map<String, Integer> stationDistances, List<Coach> coaches, int racLimit, int waitingLimit) {
        trainService.createTrain(trainId, trainNo, stations, stationTimes, stationDistances, coaches, racLimit, waitingLimit);
    }
    public void updateTrain(Train train) {
        trainService.updateTrain(train);
    }
    public boolean deleteTrain(String trainId) {
        return trainService.deleteTrain(trainId);
    }
    public void regenerateSeats(Train train) {
        trainService.regenerateSeats(train);
    }

    public void addCoach(Train train, Coach coach) {
        trainService.addCoach(train, coach);
    }
    public boolean removeCoach(Train train, int coachNumber) {
        return trainService.removeCoach(train, coachNumber);
    }
    public boolean updateCoach(Train train, Coach coach) {
        return trainService.updateCoach(train, coach);
    }
    public Coach getCoachByNumber(Train train, int coachNumber) {
        return trainService.getCoachByNumber(train, coachNumber);
    }
    public List<Coach> getCoachesByType(Train train, CoachType coachType) {
        return trainService.getCoachesByType(train, coachType);
    }

    public int getTotalCoaches(Train train) {
        return train.getCoaches().size();
    }
    public int getCoachCountByType(Train train, CoachType coachType) {
        return trainService.getCoachesByType(train, coachType).size();
    }
    public int getSeatCount(Coach coach) {
        return coach.getSeats().size();
    }
    public int getAvailableSeats(Coach coach) {
        int count = 0;
        for(Seat seat: coach.getSeats()) {
            if (!seat.isBooked()) {
                count++;
            }
        }
        return count;
    }
    public int getBookedSeats(Coach coach) {
        return coach.getSeats().size() - getAvailableSeats(coach);
    }
    public double getCoachOccupancy(Coach coach) {
        if (coach.getSeats().isEmpty()) { return 0; }
        return (getBookedSeats(coach) * 100.0) / coach.getSeats().size();
    }
}
