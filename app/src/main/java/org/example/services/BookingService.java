package org.example.services;

import org.example.entities.*;
import org.example.enums.BookingStatus;
import org.example.enums.CoachType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class BookingService {

    private final UserService userService;
    private final TrainService trainService;
    private final TicketService ticketService;
    private final RefundService refundService;
    private final FareService fareService;

    private void assignSeatToTicket(Ticket ticket, Coach coach, Seat seat) {
        ticket.setCoachNumber(coach.getCoachNumber());
        ticket.setCoachType(coach.getCoachType());
        ticket.setSeatNumber(seat.getSeatNumber());
        ticket.setSeatType(seat.getSeatType());
    }

    public BookingService(UserService userService, TrainService trainService, TicketService ticketService,
                          RefundService refundService, FareService fareService) {
        this.userService = userService;
        this.trainService = trainService;
        this.ticketService = ticketService;
        this.refundService = refundService;
        this.fareService = fareService;
    }

    public void fetchBooking() {
        User user = userService.getCurrentUser();
        List<Ticket> tickets = ticketService.getBookingHistory(user.getUserId());
        if (tickets.isEmpty()) {
            System.out.println("No Booking Found");
            return;
        }
        tickets.forEach(Ticket::printTicket);
    }

    public Boolean cancelBooking (String pnr) {
        if (pnr == null || pnr.isBlank()) {
            System.out.println("PNR cannot be null or empty.");
            return Boolean.FALSE;
        }
        Optional<Ticket> optionalTicket = ticketService.getTicketByPnr(pnr);
        if (optionalTicket.isEmpty()) { return false; }
        Ticket ticket = optionalTicket.get();
        Train train = trainService.requireTrain(ticket.getTrainId());
        if (!ticket.getUserId().equals(userService.getCurrentUser().getUserId())) {
            return false;
        }
        if (ticket.getBookingStatus() == BookingStatus.CANCELLED) {
            System.out.println("Ticket already Cancelled");
            return false;
        }
        Refund refund = refundService.generateRefund(ticket);
        refundService.saveRefund(refund);
        if (ticket.getBookingStatus() == BookingStatus.CONFIRMED) {
            trainService.releaseSeat(train, ticket.getCoachNumber(), ticket.getSeatNumber());
            promotePassenger(train, ticket);
        }
        ticket.setBookingStatus(BookingStatus.CANCELLED);
        ticket.setCancelledAT(LocalDateTime.now().toString());
        ticketService.updateTicket(ticket);
        System.out.println("Refund Amount: ₹"+refund.getRefundedAmount());
        return true;
    }

    public Boolean bookTicket(Train train, String source, String destination,
                              String dateOfTravel, CoachType preferredCoach) {
        User user = userService.getCurrentUser();
        Ticket ticket = new Ticket();
        BookingStatus bookingStatus = null;
        SeatAllocation allocation = trainService.getNextAvailableSeat(train, preferredCoach);
        Coach coach = null;
        Seat seat = null;
        if (allocation != null) {
            coach = allocation.getCoach();
            seat = allocation.getSeat();
            trainService.reserveSeat(train, coach, seat);
            bookingStatus = BookingStatus.CONFIRMED;
        } else {
            int racNumber = ticketService.allocateRac(train.getTrainId(),train.getRacLimit());
            if (racNumber != -1) {
                bookingStatus = BookingStatus.RAC;
                ticket.setRacNumber(racNumber);
            } else {
                int waitingNumber = ticketService.allocateWaiting(train.getTrainId(), train.getWaitingLimit());
                if (waitingNumber != -1) {
                    bookingStatus = BookingStatus.WAITING;
                    ticket.setWaitingNumber(waitingNumber);
                } else {
                    System.out.println("Train is completely full");
                    return false;
                }
            }
        }
        ticket.setTicketId(UUID.randomUUID().toString());
        ticket.setPnrNumber(ticketService.generateNewPnr());
        ticket.setUserId(user.getUserId());
        ticket.setSource(source);
        ticket.setDestination(destination);
        ticket.setDateOfTravel(dateOfTravel);
        double fare = fareService.calculateFare(train, source, destination, coach.getCoachType());
        ticket.setTicketFare(fare);
        ticket.setTrainId(train.getTrainId());
        ticket.setTrainNo(train.getTrainNo());
        ticket.setBookingStatus(bookingStatus);
        if (seat != null) {
            assignSeatToTicket(ticket, coach, seat);
        }
        ticketService.saveTicket(ticket);
        return true;
    }

    private void promotePassenger(Train train, Ticket cancelledTicket) {
        Optional<Ticket> racTicket = ticketService.getFirstRacTicket(train.getTrainId());
        if (racTicket.isEmpty()) { return; }
        Ticket promotedTicket = racTicket.get();
        ticketService.promoteToConfirmed(promotedTicket, cancelledTicket);
        Coach coach = trainService.getCoachByNumber(train, cancelledTicket.getCoachNumber());
        Seat seat = trainService.getSeat(coach, cancelledTicket.getSeatNumber());
        trainService.reserveSeat(train, coach, seat);
        Optional<Ticket> waitingTicket = ticketService.getFirstWaitingTicket(train.getTrainId());
        if (waitingTicket.isPresent()) {
            int racNumber = ticketService.allocateRac(train.getTrainId(), train.getRacLimit());
            ticketService.promoteToRac(waitingTicket.get(), racNumber);
        }
        ticketService.renumberRac(train.getTrainId());
        ticketService.renumberWaiting(train.getTrainId());
    }
}