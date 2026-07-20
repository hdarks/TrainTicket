package org.example.entities;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class Train {
    private String trainId;
    private String trainNo;
    private List<Seat> seats;
    private Map<String, String> stationTimes;
    private List<String> stations;
    private int totalSeat;
    private int racLimit;
    private int waitingLimit;

    public Train() {}

    public Train(String trainId, String trainNo, List<Seat> seats, Map<String,String> stationTimes,
                 List<String> stations, int totalSeat, int racLimit, int waitingLimit) {
        this.trainId = trainId;
        this.trainNo = trainNo;
        this.seats = seats;
        this.stationTimes = stationTimes;
        this.stations = stations;
        this.totalSeat = totalSeat;
        this.racLimit = racLimit;
        this.waitingLimit = waitingLimit;
    }

    public List<String> getStations() {
        return stations;
    }
    public List<Seat> getSeats() {
        return seats;
    }
    public String getTrainId() {
        return trainId;
    }
    public String getTrainNo() {
        return trainNo;
    }
    public Map<String, String> getStationTimes() {
        return stationTimes;
    }
    public int getTotalSeat() { return totalSeat; }
    public int getRacLimit() { return racLimit; }
    public int getWaitingLimit() { return waitingLimit; }

    public void setSeats(List<Seat> seats) {
        this.seats = seats;
    }
    public void setTrainNo(String trainNo) {
        this.trainNo = trainNo;
    }
    public void setTrainId(String trainId) {
        this.trainId = trainId;
    }
    public void setStationTimes(Map<String, String> stationTimes) {
        this.stationTimes = stationTimes;
    }
    public void setStations(List<String> stations) {
        this.stations = stations;
    }
    public void setTotalSeat(int totalSeat) { this.totalSeat = totalSeat; }
    public void setRacLimit(int racLimit) { this.racLimit = racLimit; }
    public void setWaitingLimit(int waitingLimit) { this.waitingLimit = waitingLimit; }

    @JsonIgnore
    public String getTrainInfo() {
        return String.format("Train ID: %s\nTrain No: %s", trainId, trainNo);
    }
}