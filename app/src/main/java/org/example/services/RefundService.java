package org.example.services;

import org.example.entities.Refund;
import org.example.entities.Ticket;
import org.example.repository.RefundRepository;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class RefundService {
    private final RefundRepository refundRepository = new RefundRepository();

    public List<Refund> loadAllRefunds() {
        try {
            return refundRepository.loadRefunds();
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    public void saveRefund(Refund refund) {
        try {
            refundRepository.saveRefund(refund);
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    public Optional<Refund> getRefundByTicketId(String ticketId) {
        return loadAllRefunds().stream()
                .filter(r -> r.getTicketId().equals(ticketId))
                .findFirst();
    }

    public Optional<Refund> getRefundByPnr(String pnr) {
        return loadAllRefunds().stream()
                .filter(r -> r.getPnrNumber().equals(pnr))
                .findFirst();
    }

    public List<Refund> getRefundHistory(String userId) {
        return loadAllRefunds().stream()
                .filter(r -> r.getUserId().equals(userId))
                .toList();
    }

    public double getTotalRefundAmount() {
        return loadAllRefunds().stream()
                .mapToDouble(Refund::getRefundedAmount)
                .sum();
    }

    public Refund generateRefund(Ticket ticket) {
        double fare = ticket.getTicketFare();
        double cancellationCharge;
        switch (ticket.getBookingStatus()) {
            case CONFIRMED:
                cancellationCharge = 60;
                break;
            case RAC:
                cancellationCharge = 30;
                break;
            case WAITING:
                cancellationCharge = 20;
                break;
            default:
                cancellationCharge = 0;
        }

        Refund refund = new Refund();
        refund.setRefundId(UUID.randomUUID().toString());
        refund.setTicketId(ticket.getTicketId());
        refund.setUserId(ticket.getUserId());
        refund.setPnrNumber(ticket.getPnrNumber());
        refund.setTicketFare(fare);
        refund.setCancellationCharge(cancellationCharge);
        refund.setRefundedAmount(fare - cancellationCharge);
        refund.setRefundedAt(LocalDateTime.now().toString());
        return refund;
    }
}