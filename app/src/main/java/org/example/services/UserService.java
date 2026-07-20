package org.example.services;

import org.example.entities.User;
import org.example.repository.UserRepository;
import org.example.util.UserServiceUtil;

import java.io.IOException;
import java.util.*;

public class UserService {
    private User user;
    private List<User> userList;
    private final UserRepository userRepository = new UserRepository();
    private final TicketService ticketService = new TicketService();

    public User getCurrentUser() {
        return user;
    }

    public void setCurrentUser(User user) {
        this.user = user;
    }

    public UserService(User user1) throws IOException{
        this.user = user1;
        this.userList = userRepository.loadUsers();
    }

    public UserService() throws IOException{
        this.userList = userRepository.loadUsers();
    }

    public User loginUser(String name, String password) {
        Optional<User> foundUser = userList.stream().filter(user1 ->
            user1.getName().equalsIgnoreCase(name) && UserServiceUtil.checkPassword(password, user1.getHashedPassword())
        ).findFirst();
        if (foundUser.isPresent()) {
            setCurrentUser(foundUser.get());
            return getCurrentUser();
        }
        return null;
    }

    public Boolean signUp(User user1) {
        boolean exists = userList.stream().anyMatch(u -> u.getName().equalsIgnoreCase(user1.getName()));
        if (exists) {
            return Boolean.FALSE;
        }
        try {
            userList.add(user1);
            userRepository.saveUsers(userList);
            return Boolean.TRUE;
        } catch (IOException ex) {
            return Boolean.FALSE;
        }
    }

    public boolean isLoggedIn() {
        return getCurrentUser() != null;
    }

    public void logout() {
        setCurrentUser(null);
    }

    public void viewProfile() {
        if (user == null) {
            System.out.println("No user logged in");
            return;
        }
        int totalBookings = ticketService.getBookingHistory(user.getUserId()).size();
        System.out.println("=============USER=PROFILE=============");
        System.out.println("User ID: "+user.getUserId());
        System.out.println("Username: "+user.getName());
        System.out.println("Bookings: "+totalBookings);
        System.out.println("======================================");
    }

    public boolean changePassword(String oldPassword, String newPassword) {
        if (user == null) { return false; }
        if (!UserServiceUtil.checkPassword(oldPassword, user.getHashedPassword())) { return false; }

        String hashedPassword = UserServiceUtil.hashPassword(newPassword);
        user.setHashedPassword(hashedPassword);
        try {
            userRepository.saveUsers(userList);
            return true;
        } catch (IOException ex){
            return false;
        }
    }

    public boolean forgotPassword(String username, String newPassword) {
        Optional<User> foundUser = userList.stream()
                .filter(u -> u.getName().equalsIgnoreCase(username))
                .findFirst();

        if (foundUser.isEmpty()) { return false; }
        User existingUser = foundUser.get();
        existingUser.setHashedPassword(UserServiceUtil.hashPassword(newPassword));
        try {
            userRepository.saveUsers(userList);
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    public int getTotalUsers() {
        try {
            return userRepository.loadUsers().size();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}