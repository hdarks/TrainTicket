package org.example.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import org.example.entities.Train;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TrainRepository extends JsonRepository{
    private static final String TRAINS_PATH = "app/src/main/java/org/example/localDb/trains.json";

    public List<Train> loadTrains() throws IOException {
        File file = new File(TRAINS_PATH);
        if (!file.exists()) {
            file.createNewFile();
            objectMapper.writeValue(file, new ArrayList<Train>());
        }
        if (file.length() == 0) {
            return new ArrayList<>();
        }
        return objectMapper.readValue(file, new TypeReference<List<Train>>(){});
    }

    public void saveTrains(List<Train> trains) throws IOException {
        objectMapper.writeValue(new File(TRAINS_PATH), trains);
    }
}