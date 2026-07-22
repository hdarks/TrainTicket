package org.example.services;

import org.example.entities.Train;
import org.example.enums.CoachType;

public class FareService {
    private final DistanceService distanceService = new DistanceService();

    private double ratePerKM(CoachType coachType) {
        return switch (coachType) {
            case GENERAL -> 0.60;
            case SLEEPER -> 0.90;
            case THIRD_AC -> 1.60;
            case SECOND_AC -> 2.40;
            case FIRST_AC -> 3.80;
        };
    }

    public double calculateFare(Train train, String source, String destination, CoachType coachType) {
        int distance = distanceService.calculateDistance(train, source, destination);
        double fare = distance * ratePerKM(coachType);
        return Math.max(50, Math.round(fare));
    }
}
