package org.example.entities;

public class RevenueReport {
    private double grossRevenue;
    private double totalRefunds;
    private double netRevenue;

    public RevenueReport() {};
    public RevenueReport(double grossRevenue, double totalRefunds, double netRevenue) {
        this.grossRevenue = grossRevenue;
        this.totalRefunds = totalRefunds;
        this.netRevenue = netRevenue;
    }

    public double getGrossRevenue() { return grossRevenue; }
    public double getTotalRefunds() { return totalRefunds; }
    public double getNetRevenue() { return netRevenue; }

    public void setGrossRevenue(double grossRevenue) { this.grossRevenue = grossRevenue; }
    public void setTotalRefunds(double totalRefunds) { this.totalRefunds = totalRefunds; }
    public void setNetRevenue(double netRevenue) { this.netRevenue = netRevenue; }
}
