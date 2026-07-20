package org.example.services;

import org.example.entities.Train;
import org.example.enums.SeatType;
import org.example.repository.TrainRepository;
import org.example.entities.Seat;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class TrainService {
    private List<Train> trainList;
    private Train train;
    private final TrainRepository trainRepository = new TrainRepository();

    public TrainService() throws IOException {
        this.trainList = trainRepository.loadTrains();
    }

    private List<Seat> generateSeats(int coaches, int rows, int cols) {
        List<Seat> seats = new ArrayList<>();
        int seatNumber = 1;
        for (int coach=1; coach<=coaches; coach++) {
            for (int r=0; r<rows; r++) {
                for (int c=0; c<cols; c++) {
                    Seat seat = new Seat();
                    seat.setCoachNumber(coach);
                    seat.setRow(r);
                    seat.setColumn(c);
                    seat.setSeatNumber(seatNumber++);
                    seat.setBooked(false);

                    switch(c%6) {
                        case 0:
                        case 3:
                            seat.setSeatType(SeatType.LOWER);
                            break;
                        case 1:
                        case 4:
                            seat.setSeatType(SeatType.MIDDLE);
                            break;
                        case 2:
                        case 5:
                            seat.setSeatType(SeatType.UPPER);
                            break;
                    }
                    seats.add(seat);
                }
            }
        }
        return seats;
    }
    public void regenerateSeats(Train train, int coaches, int rows, int cols) {
        List<Seat> seats = generateSeats(coaches, rows, cols);
        train.setSeats(seats);
        train.setTotalSeat(seats.size());
    }

    private Train buildTrain(String trainId, String trainNo, List<String> stations, Map<String, String> stationTimes,
                             int coaches, int rowsPerCoach, int colsPerRow, int racLimit, int waitingLimit) {
        List<Seat> seats = generateSeats(coaches, rowsPerCoach, colsPerRow);
        Train train = new Train();
        train.setTrainId(trainId);
        train.setTrainNo(trainNo);
        train.setStations(stations);
        train.setStationTimes(stationTimes);
        train.setSeats(seats);
        train.setTotalSeat(seats.size());
        train.setRacLimit(racLimit);
        train.setWaitingLimit(waitingLimit);
        return train;
    }

    public void createTrain(String trainId, String trainNo, List<String> stations, Map<String, String> stationTimes,
                            int coaches, int rowsPerCoach, int colsPerRow, int racLimit, int waitingLimit) {
        if (trainId == null || trainId.isBlank()) {
            throw new IllegalArgumentException("Train ID cannot be empty");
        }
        if (trainNo == null || trainNo.isBlank()) {
            throw new IllegalArgumentException("Train No. cannot be empty");
        }
        if (coaches<=0 || rowsPerCoach<=0 || colsPerRow<=0) {
            throw new IllegalArgumentException("Invalid Seat Configuration");
        }
        Train train = buildTrain(trainId, trainNo, stations, stationTimes,
                coaches, rowsPerCoach, colsPerRow, racLimit, waitingLimit);

        addTrain(train);
    }

    public List<Train> searchTrains(String source, String destination) {
        return trainList.stream().filter(train -> validTrain(train, source, destination)).collect(Collectors.toList());
    }

    public void addTrain(Train newTrain) {
        try {
            Optional<Train> existingTrain = trainList.stream()
                    .filter(train -> train.getTrainId().equalsIgnoreCase(newTrain.getTrainId()))
                    .findFirst();

            if (existingTrain.isPresent()) {
                updateTrain(newTrain);
            } else {
                trainList.add(newTrain);
                trainRepository.saveTrains(trainList);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public void updateTrain(Train updatedTrain) {
        try {
            OptionalInt index = IntStream.range(0, trainList.size())
                    .filter(i -> trainList.get(i).getTrainId().equalsIgnoreCase(updatedTrain.getTrainId()))
                    .findFirst();

            if (index.isPresent()) {
                trainList.set(index.getAsInt(), updatedTrain);
                trainRepository.saveTrains(trainList);
            } else {
                addTrain(updatedTrain);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public boolean deleteTrain(String trainId) {
        Optional<Train> train = trainList.stream()
                .filter(t -> t.getTrainId().equalsIgnoreCase(trainId))
                .findFirst();
        if (train.isEmpty()) { return false; }
        trainList.remove(train.get());
        try {
            trainRepository.saveTrains(trainList);
            return true;
        } catch (IOException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public Train requireTrain(String trainId) {
        return getTrainById(trainId).orElseThrow(() -> new IllegalArgumentException("Train not found"+trainId));
    }

    private boolean validTrain(Train train, String source, String destination) {
        List<String> stationOrder = train.getStations();
        int sourceIndex = stationOrder.indexOf(source.toLowerCase());
        int destinationIndex = stationOrder.indexOf(destination.toLowerCase());
        return sourceIndex != -1 && destinationIndex != -1 && sourceIndex < destinationIndex;
    }

    public List<Seat> fetchSeats(Train train) {
        return train.getSeats();
    }

    public boolean reserveSeat(Train train, Seat seat) {
        if (seat == null) { return false; }
        seat.setBooked(true);
        updateTrain(train);
        return true;
    }

    public Seat getSeat(Train train, int row, int col) {
        for (Seat seat: train.getSeats()) {
            if (seat.getRow() == row && seat.getColumn() == col) {
                return seat;
            }
        }
        return null;
    }

    public List<Train> getTrains(String source, String destination) {
        try {
            TrainService trainService = new TrainService();
            return trainService.searchTrains(source, destination);
        } catch (IOException ex) {
            return new ArrayList<>();
        }
    }
    public List<Train> getAllTrains() {
        try {
            return trainRepository.loadTrains();
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }
    public Optional<Train> getTrainById(String trainId) {
        return trainList.stream()
                .filter(t -> t.getTrainId().equalsIgnoreCase(trainId))
                .findFirst();
    }

    public int getAvailableSeats (Train train) {
        int count = 0;
        for (Seat seat: train.getSeats()) {
            if (!seat.isBooked()) {
                count++;
            }
        }
        return count;
    }
    public int getTotalSeats(Train train) {
        return train.getSeats().size();
    }
    public int getBookedSeats(Train train) {
        return getTotalSeats(train) - getAvailableSeats(train);
    }

    public Seat getNextAvailableSeat (Train train) {
        for(Seat seat: train.getSeats()) {
            if (!seat.isBooked()) { return seat; }
        }
        return null;
    }

    public boolean releaseSeat(Train train, int row,int col) {
        Seat seat = getSeat(train, row, col);
        if (seat == null) { return false; }
        if (!seat.isBooked()) { return false; }
        seat.setBooked(false);
        updateTrain(train);
        return true;
    }

    public int getTotalTrains() {
        try {
            return trainRepository.loadTrains().size();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public double getOccupancyPercentage(Train train) {
        int total = getTotalSeats(train);
        if (total == 0) { return 0; }
        return (getBookedSeats(train) * 100.0) / total;
    }
}