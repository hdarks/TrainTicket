package org.example.services;

import org.example.entities.RevenueReport;
import org.example.entities.Ticket;
import org.example.entities.Train;
import org.example.enums.BookingStatus;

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

    public List<Train> getAllTrains() {
        return trainService.getAllTrains();
    }
    public Optional<Train> getTrainById(String trainId) { return trainService.getTrainById(trainId); }
    public void createTrain(String trainId, String trainNo, List<String> stations, Map<String, String> stationTimes,
                            int coaches, int rowsPerCoach, int colsPerRow, int racLimit, int waitingLimit) {
        trainService.createTrain(trainId, trainNo, stations, stationTimes, coaches,
                rowsPerCoach, colsPerRow, racLimit, waitingLimit);
    }
    public void updateTrain(Train train) {
        trainService.updateTrain(train);
    }
    public boolean deleteTrain(String trainId) {
        return trainService.deleteTrain(trainId);
    }
    public void regenerateSeats(Train train, int coaches, int rows, int cols) {
        trainService.regenerateSeats(train, coaches, rows, cols);
    }
}
