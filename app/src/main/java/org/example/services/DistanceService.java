package org.example.services;

import org.example.entities.Train;

public class DistanceService {
    public int calculateDistance(Train train, String source, String destination) {
        source = source.trim().toLowerCase();
        destination = destination.trim().toLowerCase();
        if (train.getStationDistances() == null) {
            throw new IllegalStateException("Station distance are not configured for train "+train.getTrainNo());
        }
        Integer sourceDistance = train.getStationDistances().get(source);
        Integer destinationDistance = train.getStationDistances().get(destination);
        if (sourceDistance == null || destinationDistance == null) {
            throw new IllegalArgumentException("Invalid Stations");
        }
        return destinationDistance - sourceDistance;
    }
}
