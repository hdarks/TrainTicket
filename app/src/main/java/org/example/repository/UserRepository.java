package org.example.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import org.example.entities.User;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class UserRepository extends JsonRepository {
    private static final String USERS_PATH = "app/src/main/java/org/example/localDb/users.json";

    public List<User> loadUsers() throws IOException{
        File file = new File(USERS_PATH);
        return objectMapper.readValue(file, new TypeReference<List<User>>() {});
    }

    public void saveUsers(List<User> users) throws IOException{
        objectMapper.writeValue(new File(USERS_PATH), users);
    }
}