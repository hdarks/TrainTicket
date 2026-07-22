package org.example.entities;

public class Distance {
    private String stationName;
    private int distanceFromSource;

    public Distance() {}

    public Distance(String stationName, int distanceFromSource) {
        this.stationName = stationName;
        this.distanceFromSource = distanceFromSource;
    }

    public String getStationName() { return stationName; }
    public int getDistanceFromSource() { return distanceFromSource; }

    public void setStationName(String stationName) { this.stationName = stationName; }
    public void setDistanceFromSource(int distanceFromSource) { this.distanceFromSource = distanceFromSource; }
}