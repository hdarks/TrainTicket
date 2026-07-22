package org.example.services;

import org.example.entities.Coach;
import org.example.entities.SeatAllocation;
import org.example.entities.Train;
import org.example.enums.CoachType;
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
    private static final SeatType[] SLEEPER_PATTERN = {
            SeatType.LOWER, SeatType.MIDDLE, SeatType.UPPER,
            SeatType.LOWER, SeatType.MIDDLE, SeatType.UPPER,
            SeatType.SIDE_LOWER, SeatType.SIDE_UPPER
    };
    private static final SeatType[] SECOND_AC_PATTERN = {
            SeatType.LOWER, SeatType.UPPER, SeatType.LOWER, SeatType.UPPER,
            SeatType.SIDE_LOWER, SeatType.SIDE_UPPER
    };
    private static final SeatType[] FIRST_AC_PATTERN = {
            SeatType.LOWER, SeatType.UPPER, SeatType.LOWER, SeatType.UPPER
    };

    public TrainService() throws IOException {
        this.trainList = trainRepository.loadTrains();
    }

    private Coach buildCoach(int coachNumber, CoachType coachType, int maxSeats) {
        Coach coach = new Coach();
        coach.setCoachNumber(coachNumber);
        coach.setCoachType(coachType);
        coach.setMaxSeats(maxSeats);
        coach.setSeats(generateSeats(coach));
        return coach;
    }

    private SeatType getSeatType(CoachType coachType, int seatNumber) {
        switch (coachType) {
            case SLEEPER:
            case THIRD_AC:
               return SLEEPER_PATTERN[(seatNumber-1) % SLEEPER_PATTERN.length];
            case SECOND_AC:
                return SECOND_AC_PATTERN[(seatNumber-1) % SECOND_AC_PATTERN.length];
            case FIRST_AC:
                return FIRST_AC_PATTERN[(seatNumber-1) % FIRST_AC_PATTERN.length];
            case GENERAL:
                return SeatType.CHAIR;
            default:
                throw new IllegalArgumentException("Unsupported Coach Type: "+ coachType);
        }
    }

    private List<Seat> generateSeats(Coach coach) {
        List<Seat> seats = new ArrayList<>();
        for (int seatNo=1; seatNo <= coach.getMaxSeats(); seatNo++) {
            Seat seat = new Seat();
            seat.setSeatNumber(seatNo);
            seat.setSeatType(getSeatType(coach.getCoachType(), seatNo));
            seat.setBooked(false);
            seats.add(seat);
        }
        return seats;
    }
    public void regenerateSeats(Train train) {
        for (Coach coach: train.getCoaches()) {
            coach.setSeats(generateSeats(coach));
        }
        updateTrain(train);
    }

    private Train buildTrain(String trainId, String trainNo, List<String> stations, Map<String, String> stationTimes,
                             Map<String, Integer> stationDistances, List<Coach> coaches, int racLimit, int waitingLimit) {
        for (Coach coach: coaches) {
            if (coach.getSeats() == null || coach.getSeats().isEmpty()) {
                coach.setSeats(generateSeats(coach));
            }
        }
        Train train = new Train();
        train.setTrainId(trainId);
        train.setTrainNo(trainNo);
        train.setStations(stations);
        train.setStationTimes(stationTimes);
        train.setStationDistances(stationDistances);
        train.setCoaches(coaches);
        train.setRacLimit(racLimit);
        train.setWaitingLimit(waitingLimit);
        return train;
    }

    public void createTrain(String trainId, String trainNo, List<String> stations, Map<String, String> stationTimes,
                            Map<String, Integer> stationDistances, List<Coach> coaches, int racLimit, int waitingLimit) {
        if (trainId == null || trainId.isBlank()) {
            throw new IllegalArgumentException("Train ID cannot be empty");
        }
        if (trainNo == null || trainNo.isBlank()) {
            throw new IllegalArgumentException("Train No. cannot be empty");
        }
        Train train = buildTrain(trainId, trainNo, stations, stationTimes, stationDistances, coaches, racLimit, waitingLimit);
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
        List<Seat> seats = new ArrayList<>();
        for (Coach coach: train.getCoaches()) {
            seats.addAll(coach.getSeats());
        }
        return seats;
    }

    public Seat getSeat(Coach coach, int seatNumber) {
        if (coach == null) { return null; }
        for (Seat seat: coach.getSeats()) {
            if (seat.getSeatNumber() == seatNumber) {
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

    public void addCoach(Train train, Coach coach) {
        if (train == null || coach == null) {
            throw new IllegalArgumentException("Train or coach cannot be null");
        }
        boolean exists = train.getCoaches().stream().
                anyMatch(c -> c.getCoachNumber() == coach.getCoachNumber());
        if (exists) {
            throw new IllegalArgumentException("Coach "+coach.getCoachNumber()+" already exists");
        }
        if (coach.getSeats() == null || coach.getSeats().isEmpty()) {
            coach.setSeats(generateSeats(coach));
        }
        train.getCoaches().add(coach);
        updateTrain(train);
    }
    public boolean removeCoach(Train train, int coachNumber) {
        Coach coach = getCoachByNumber(train, coachNumber);
        if (coach == null) { return false; }
        boolean bookedSeatsExists = coach.getSeats().stream()
                .anyMatch(Seat::isBooked);
        if (bookedSeatsExists) {
            throw new IllegalArgumentException("Cannot remove coach with booked seats.");
        }
        train.getCoaches().remove(coach);
        updateTrain(train);
        return true;
    }
    public boolean updateCoach(Train train, Coach updatedCoach) {
        Coach existingCoach = getCoachByNumber(train, updatedCoach.getCoachNumber());
        if (existingCoach == null) { return false; }
        int oldCapacity = existingCoach.getMaxSeats();
        existingCoach.setCoachType(updatedCoach.getCoachType());
        existingCoach.setMaxSeats(updatedCoach.getMaxSeats());

        if (oldCapacity != updatedCoach.getMaxSeats()) {
            boolean bookedSeatExists = existingCoach.getSeats().stream()
                    .anyMatch(Seat::isBooked);
            if (bookedSeatExists) {
                throw new IllegalStateException("Cannot change capacity of coach having booked seats.");
            }
            existingCoach.setSeats(generateSeats(existingCoach));
        }
        updateTrain(train);
        return true;
    }
    public int getCoachCount(Train train, CoachType coachType) {
        return (int) train.getCoaches().stream()
                .filter(c -> c.getCoachType() == coachType)
                .count();
    }
    public Coach getCoachByNumber(Train train, int coachNumber) {
        for (Coach coach: train.getCoaches()) {
            if (coach.getCoachNumber() == coachNumber) {
                return coach;
            }
        }
        return null;
    }
    public List<Coach> getCoachesByType(Train train, CoachType coachType) {
        return train.getCoaches().stream()
                .filter(c -> c.getCoachType() == coachType)
                .toList();
    }

    public int getAvailableSeats (Train train) {
        int count = 0;
        for (Seat seat: fetchSeats(train)) {
            if (!seat.isBooked()) { count++; }
        }
        return count;
    }
    public int getTotalSeats(Train train) {
        return fetchSeats(train).size();
    }
    public int getBookedSeats(Train train) {
        return getTotalSeats(train) - getAvailableSeats(train);
    }

    public SeatAllocation getNextAvailableSeat (Train train, CoachType preferredCoach) {
        for(Coach coach: train.getCoaches()) {
            if (coach.getCoachType() != preferredCoach) { continue; }
            for (Seat seat: coach.getSeats()) {
                if (!seat.isBooked()) {
                    return new SeatAllocation(coach, seat);
                }
            }
        }
        return null;
    }

    public boolean reserveSeat(Train train, Coach coach, Seat seat) {
        if (coach == null || seat == null) { return false; }
        if (seat.isBooked()) { return false; }
        seat.setBooked(true);
        updateTrain(train);
        return true;
    }

    public boolean releaseSeat(Train train, int coachNumber, int seatNumber) {
        Coach coach = getCoachByNumber(train, coachNumber);
        if (coach == null) { return false; }
        Seat seat = getSeat(coach, seatNumber);
        if (seat == null || !seat.isBooked()) { return false; }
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