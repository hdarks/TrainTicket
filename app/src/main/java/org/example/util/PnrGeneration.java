package org.example.util;

import java.util.Random;
import java.util.Set;

public class PnrGeneration {
    private static final Random random = new Random();
    private static final int PNR_LENGTH = 10;
    private PnrGeneration() {}
    public static String generateUniquePNR(Set<String> existingPnrs) {
        String pnr;
        do {
            pnr = generatePNR();
        } while (existingPnrs.contains(pnr));
        return pnr;
    }
    private static String generatePNR() {
        StringBuilder pnr = new StringBuilder(PNR_LENGTH);
        for (int i=0; i<PNR_LENGTH; i++) {
            pnr.append(random.nextInt(10));
        }
        return pnr.toString();
    }
}