package org.example.repository;

import com.fasterxml.jackson.databind.ObjectMapper;

public abstract class JsonRepository {
    protected final ObjectMapper objectMapper;
    public JsonRepository() {
        this.objectMapper = new ObjectMapper();
    }
}
