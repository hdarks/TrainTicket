package org.example.entities;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonIgnore;

public class Train {
    private String trainId;
    private String trainNo;
    private List<Coach> coaches;
    private Map<String, String> stationTimes;
    private Map<String, Integer> stationDistances;
    private List<String> stations;
    private int racLimit;
    private int waitingLimit;

    public Train() {}

    public Train(String trainId, String trainNo, List<Coach> coaches, Map<String,String> stationTimes,
                 Map<String, Integer> stationDistances, List<String> stations, int racLimit, int waitingLimit) {
        this.trainId = trainId;
        this.trainNo = trainNo;
        this.coaches = coaches;
        this.stationTimes = stationTimes;
        this.stationDistances = stationDistances;
        this.stations = stations;
        this.racLimit = racLimit;
        this.waitingLimit = waitingLimit;
    }

    public String getTrainId() {
        return trainId;
    }
    public String getTrainNo() {
        return trainNo;
    }
    public List<Coach> getCoaches() {
        return coaches;
    }
    public List<String> getStations() {
        return stations;
    }
    public Map<String, String> getStationTimes() {
        return stationTimes;
    }
    public Map<String, Integer> getStationDistances() { return stationDistances; }
    public int getRacLimit() { return racLimit; }
    public int getWaitingLimit() { return waitingLimit; }

    public void setTrainId(String trainId) {
        this.trainId = trainId;
    }
    public void setTrainNo(String trainNo) {
        this.trainNo = trainNo;
    }
    public void setCoaches(List<Coach> coaches) {
        this.coaches = coaches;
    }
    public void setStations(List<String> stations) {
        this.stations = stations;
    }
    public void setStationTimes(Map<String, String> stationTimes) {
        this.stationTimes = stationTimes;
    }
    public void setStationDistances(Map<String, Integer> stationDistances) {
        this.stationDistances = stationDistances;
    }
    public void setRacLimit(int racLimit) { this.racLimit = racLimit; }
    public void setWaitingLimit(int waitingLimit) { this.waitingLimit = waitingLimit; }

    @JsonIgnore
    public String getTrainInfo() {
        return String.format("Train ID: %s\nTrain No: %s", trainId, trainNo);
    }
}