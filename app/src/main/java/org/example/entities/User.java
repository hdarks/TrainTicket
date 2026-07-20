package org.example.entities;
import org.example.enums.UserRole;

import java.util.List;

public class User {
    private String name;
    private String hashedPassword;
    private String userId;
    private UserRole role;

    public User(String name, String hashedPassword, List<Ticket> ticketsBooked, String userId, UserRole role) {
        this.name = name;
        this.hashedPassword = hashedPassword;
        this.userId = userId;
        this.role = role;
    }

    public User() {}

    public String getName() {
        return name;
    }
    public String getHashedPassword() {
        return hashedPassword;
    }
    public String getUserId() {
        return userId;
    }
    public UserRole getRole() { return role; }

    public void setName(String name) {
        this.name = name;
    }
    public void setHashedPassword(String hashedPassword) {
        this.hashedPassword = hashedPassword;
    }
    public void setUserId(String userId) { this.userId = userId; }
    public void setRole(UserRole role) { this.role = role; }
}