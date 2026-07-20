package org.example.entities;

public class Refund {
    private String refundId;
    private String ticketId;
    private String userId;
    private String pnrNumber;
    private double ticketFare;
    private double cancellationCharge;
    private double refundedAmount;
    private String refundedAt;

    public Refund(String refundId, String ticketId, String userId, String pnrNumber, double ticketFare,
                  double cancellationCharge, double refundedAmount, String refundedAt) {
        this.refundId = refundId;
        this.ticketId = ticketId;
        this.userId = userId;
        this.pnrNumber = pnrNumber;
        this.ticketFare = ticketFare;
        this.cancellationCharge = cancellationCharge;
        this.refundedAmount = refundedAmount;
        this.refundedAt = refundedAt;
    }

    public Refund () {}

    public String getRefundId() { return refundId; }
    public String getTicketId() { return ticketId; }
    public String getUserId() { return userId; }
    public String getPnrNumber() { return pnrNumber; }
    public double getTicketFare() { return ticketFare; }
    public double getCancellationCharge() { return cancellationCharge; }
    public double getRefundedAmount() { return refundedAmount; }
    public String getRefundedAt() { return refundedAt; }

    public void setRefundId(String refundId) { this.refundId = refundId; }
    public void setTicketId(String ticketId) { this.ticketId = ticketId; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setPnrNumber(String pnrNumber) { this.pnrNumber = pnrNumber; }
    public void setTicketFare(double ticketFare) { this.ticketFare = ticketFare; }
    public void setCancellationCharge(double cancellationCharge) { this.cancellationCharge = cancellationCharge; }
    public void setRefundedAmount(double refundedAmount) { this.refundedAmount = refundedAmount; }
    public void setRefundedAt(String refundedAt) { this.refundedAt = refundedAt; }
}