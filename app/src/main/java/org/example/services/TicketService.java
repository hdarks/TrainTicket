package org.example.services;

import org.example.entities.Seat;
import org.example.entities.Ticket;
import org.example.enums.BookingStatus;
import org.example.repository.TicketRepository;
import org.example.util.PnrGeneration;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class TicketService {
    private final TicketRepository ticketRepository = new TicketRepository();
    private List<Ticket> getTicketsByTrainAndStatus(String trainId, BookingStatus status) {
        try {
            return ticketRepository.loadTickets().stream()
                    .filter(t -> t.getTrainId().equals(trainId))
                    .filter(t -> t.getBookingStatus() == status)
                    .toList();
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    public String generateNewPnr() {
        Set<String> existingPnrs = getAllPnrs();
        return PnrGeneration.generateUniquePNR(existingPnrs);
    }

    public List<Ticket> loadAllTickets() {
        try {
            return ticketRepository.loadTickets();
        } catch (IOException ex) {
            ex.printStackTrace();
            return Collections.emptyList();
        }
    }
    public void saveTicket(Ticket ticket) {
        try {
            ticketRepository.saveTicket(ticket);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }
    public boolean deleteTicket(String ticketId) {
        try {
            List<Ticket> tickets = ticketRepository.loadTickets();
            boolean removed = tickets.removeIf(t -> t.getTicketId().equals(ticketId));
            if (removed) {
                ticketRepository.saveTickets(tickets);
            }
            return removed;
        } catch (IOException ex) {
            ex.printStackTrace();
            return false;
        }
    }
    public void updateTicket(Ticket updatedTicket) {
        try {
            List<Ticket> tickets = ticketRepository.loadTickets();
            for (int i=0; i<tickets.size(); i++) {
                if (tickets.get(i).getTicketId().equals(updatedTicket.getTicketId())) {
                    tickets.set(i ,updatedTicket);
                    break;
                }
            }
            ticketRepository.saveTickets(tickets);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    public Optional<Ticket> getTicketByPnr(String pnr) {
        return loadAllTickets().stream()
                .filter(t -> t.getPnrNumber().equals(pnr))
                .findFirst();
    }
    public Optional<Ticket> getTicketById(String ticketId) {
        return loadAllTickets().stream()
                .filter(t -> t.getTicketId().equals(ticketId))
                .findFirst();
    }
    public List<Ticket> getTicketByStatus(BookingStatus status) {
        return loadAllTickets().stream()
                .filter(t -> t.getBookingStatus() == status)
                .toList();
    }

    public List<Ticket> getBookingHistory(String userId) {
        return loadAllTickets().stream()
                .filter(t -> t.getUserId().equals(userId))
                .toList();
    }

    public List<Ticket> getRacTickets(String trainId) {
        return getTicketsByTrainAndStatus(trainId, BookingStatus.RAC);
    }
    public List<Ticket> getConfirmedTickets(String trainId) {
        return getTicketsByTrainAndStatus(trainId, BookingStatus.CONFIRMED);
    }
    public List<Ticket> getWaitingTickets(String trainId) {
        return getTicketsByTrainAndStatus(trainId, BookingStatus.WAITING);
    }

    public int getTotalBookings() {
        return loadAllTickets().size();
    }
    public int getConfirmedCount(String trainId) {
        return getConfirmedTickets(trainId).size();
    }
    public int getRacCount(String trainId) {
        return getRacTickets(trainId).size();
    }
    public int getWaitingCount(String trainId) {
        return getWaitingTickets(trainId).size();
    }

    public Optional<Ticket> getFirstRacTicket(String trainId) {
        return getRacTickets(trainId).stream().sorted(Comparator.comparing(Ticket::getRacNumber)).findFirst();
    }
    public Optional<Ticket> getFirstWaitingTicket(String trainId) {
        return getWaitingTickets(trainId).stream().sorted(Comparator.comparing(Ticket::getWaitingNumber)).findFirst();
    }

    public boolean pnrExists(String pnr) {
        return getTicketByPnr(pnr).isPresent();
    }
    public Set<String> getAllPnrs() {
        return loadAllTickets().stream()
                .map(Ticket::getPnrNumber)
                .collect(Collectors.toSet());

    }

    public int allocateRac(String trainId, int racLimit) {
        int currentRac = getRacCount(trainId);
        if (currentRac >= racLimit) { return -1; }
        return currentRac+1;
    }
    public int allocateWaiting(String trainId, int waitingLimit) {
        int currentWaiting = getWaitingCount(trainId);
        if (currentWaiting >= waitingLimit) { return -1; }
        return currentWaiting+1;
    }

    public void promoteToConfirmed(Ticket ticket, Ticket cancelledTicket) {
        ticket.setBookingStatus(BookingStatus.CONFIRMED);
        ticket.setCoachNumber(cancelledTicket.getCoachNumber());
        ticket.setSeatRow(cancelledTicket.getSeatRow());
        ticket.setSeatCol(cancelledTicket.getSeatCol());
        ticket.setSeatType(cancelledTicket.getSeatType());
        ticket.setRacNumber(null);
        updateTicket(ticket);
    }

    public void promoteToRac(Ticket ticket, int racNumber) {
        ticket.setBookingStatus(BookingStatus.RAC);
        ticket.setWaitingNumber(null);
        ticket.setRacNumber(racNumber);
        updateTicket(ticket);
    }

    public void renumberRac(String trainId) {
        List<Ticket> racTickets = getRacTickets(trainId);
        racTickets.sort((a, b) -> Integer.compare(a.getRacNumber(), b.getRacNumber()));
        int number = 1;
        for (Ticket ticket : racTickets) {
            ticket.setRacNumber(number++);
            updateTicket(ticket);
        }
    }

    public void renumberWaiting(String  trainId) {
        List<Ticket> waitingTickets = getWaitingTickets(trainId);
        waitingTickets.sort((a,b) -> Integer.compare(a.getWaitingNumber(), b.getWaitingNumber()));
        int number = 1;
        for (Ticket ticket: waitingTickets) {
            ticket.setWaitingNumber(number++);
            updateTicket(ticket);
        }
    }
}