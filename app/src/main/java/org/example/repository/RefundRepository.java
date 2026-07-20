package org.example.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.entities.Refund;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class RefundRepository {
    private static final String REFUNDS_PATH = "app/src/main/java/org/example/localDb/refunds.json";
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Refund> loadRefunds() throws IOException {
        File file = new File(REFUNDS_PATH);
        if (!file.exists()) {
            file.createNewFile();
            objectMapper.writeValue(file, new ArrayList<Refund>());
        }
        if (file.length() == 0) { return new ArrayList<>(); }
        return objectMapper.readValue(file, new TypeReference<List<Refund>>() {});
    }

    public void saveRefunds(List<Refund> refunds) throws IOException {
        objectMapper.writeValue(new File(REFUNDS_PATH), refunds);
    }

    public void saveRefund(Refund refund) throws IOException {
        List<Refund> refunds = loadRefunds();
        refunds.add(refund);
        saveRefunds(refunds);
    }
}
