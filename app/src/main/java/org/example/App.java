package org.example;

import org.example.entities.*;
import org.example.enums.CoachType;
import org.example.enums.UserRole;
import org.example.services.*;
import org.example.util.UserServiceUtil;

import java.io.IOException;
import java.util.*;

public class App {
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    private static void showAdminDashboard(AdminService adminService, Scanner sc) {
        while (true) {
            System.out.println("=-=-=-=-=-=-=-=-=-=- ADMIN PANEL =-=-=-=-=-=-=-=-=-=-");
            System.out.println("1. Dashboard");
            System.out.println("2. Revenue Report");
            System.out.println("3. Occupancy Report");
            System.out.println("4. Add Train");
            System.out.println("5. Update Train");
            System.out.println("6. Delete Train");
            System.out.println("7. View Refunds");
            System.out.println("8. Logout");

            int choice = sc.nextInt();
            switch(choice) {
                case 1:
                    showDashboard(adminService);
                    break;
                case 2:
                    showRevenueReport(adminService);
                    break;
                case 3:
                    showOccupancyReport(adminService);
                    break;
                case 4:
                    addTrain(adminService, sc);
                    break;
                case 5:
                    updateTrain(adminService, sc);
                    break;
                case 6:
                    deleteTrain(adminService, sc);
                    break;
                case 7:
                    System.out.println("Coming Soon...");
                    break;
                case 8:
                    return;
                default:
                    System.out.println("Invalid Option");
            }
        }
    }

    private static void showDashboard(AdminService adminService) {
        System.out.println();
        System.out.println("=-=-=-=-=-=-=-=-=-=- DASHBOARD =-=-=-=-=-=-=-=-=-=-");
        System.out.println("Total Users        : "+adminService.getTotalUsers());
        System.out.println("Total Trains       : "+adminService.getTotalTrains());
        System.out.println("Total Bookings     : "+adminService.getTotalBookings());
        System.out.println("Confirmed Tickets  : "+adminService.getConfirmedBookings());
        System.out.println("RAC Bookings       : "+adminService.getRacBookings());
        System.out.println("Waiting Bookings   : "+adminService.getWaitingBookings());
        System.out.println("Cancelled Bookings : "+adminService.getCancelledBookings());
        System.out.println("Gross Revenue      : "+adminService.getGrossRevenue());
        System.out.println("Refund Amount      : "+adminService.getTotalRefundAmount());
        System.out.println("Net Revenue        : "+adminService.getNetRevenue());
        System.out.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-");
    }

    private static void showRevenueReport(AdminService adminService) {
        RevenueReport report = adminService.getRevenueReport();
        System.out.println();
        System.out.println("=-=-=-=-=-=-=-=-=-=- REVENUE REPORT =-=-=-=-=-=-=-=-=-=-");
        System.out.println("Total Tickets Sold : "+adminService.getTotalBookings());
        System.out.println("Confirmed Tickets  : "+adminService.getConfirmedBookings());
        System.out.println("RAC Tickets  : "+adminService.getRacBookings());
        System.out.println("Waiting Tickets  : "+adminService.getWaitingBookings());
        System.out.println("--------------------------------------------------------");
        System.out.printf("Gross Revenue  : ₹%.2f%n",report.getGrossRevenue());
        System.out.printf("Refunds Issued : ₹%.2f%n",report.getTotalRefunds());
        System.out.println("--------------------------------------------------------");
        System.out.printf("Net Revenue    : ₹%.2f%n",report.getNetRevenue());
        System.out.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-");
    }

    private static void showOccupancyReport(AdminService adminService) {
        System.out.println();
        System.out.println("=-=-=-=-=-=-=-=-=-=- OCCUPANCY REPORT =-=-=-=-=-=-=-=-=-=-");
        for (Train train: adminService.getAllTrains()) {
            System.out.println("--------------------------------------------------------");
            System.out.println("Train No.       : "+train.getTrainNo());
            System.out.println("Total Seats     : "+adminService.getTotalSeats(train));
            System.out.println("Booked Seats    : "+adminService.getBookedSeats(train));
            System.out.println("Available Seats : "+adminService.getAvailableSeats(train));
            System.out.printf("Occupancy       : %.2f%%\n",adminService.getOccupancyPercentage(train));
            System.out.println("--------------------------------------------------------");
        }
    }

    private static CoachType readCoachType(Scanner sc) {
        CoachType[] types = CoachType.values();
        System.out.println("Coach Types: ");
        for (int i=0; i<types.length; i++) {
            System.out.printf("%d. %s%n", i+1, types[i]);
        }
        while (true) {
            System.out.println("Choose Coach Type: ");
            int choice = sc.nextInt();
            if (choice >= 1 && choice <= types.length) {
                return types[choice-1];
            }
            System.out.println("Invalid choice. Try again.");
        }
    }

    private static void addTrain(AdminService adminService, Scanner sc) {
        System.out.println("=-=-=-=-=-=-=-=-=-=- ADD TRAIN =-=-=-=-=-=-=-=-=-=-");
        System.out.println("Train ID: ");
        String trainId = sc.next();
        System.out.println("Train Number: ");
        String trainNo = sc.next();
        System.out.println("Number of Stations: ");
        int stationCount = sc.nextInt();
        sc.nextLine();
        List<String> stations = new ArrayList<>();
        Map<String, String> stationTimes = new LinkedHashMap<>();
        Map<String, Integer> stationDistances = new LinkedHashMap<>();
        for (int i=0; i<stationCount; i++) {
            System.out.println("Station "+(i+1)+": ");
            String station = sc.nextLine().trim().toLowerCase();
            System.out.println("Arrival Time (hh:mm): ");
            String time = sc.nextLine();
            System.out.println("Distance from the Origin (in Km): ");
            int distance = sc.nextInt();
            sc.nextLine();
            if (!stationDistances.isEmpty()) {
                int lastDistance = stationDistances.values().stream()
                        .reduce((first, second) -> second)
                        .orElse(0);
                if (distance < lastDistance) {
                    System.out.println("Distance cannot be less than previous station.");
                    i--;
                    continue;
                }
            }
            stations.add(station);
            stationTimes.put(station, time);
            stationDistances.put(station, distance);
        }
        System.out.println("Number of Coaches: ");
        int coachCount = sc.nextInt();
        List<Coach> coaches = new ArrayList<>();
        for (int i=0; i<coachCount; i++) {
            System.out.println("\n---------- Coach "+(i+1)+" ----------");
            Coach coach = new Coach();
            System.out.println("Coach Number: ");
            coach.setCoachNumber(sc.nextInt());
            coach.setCoachType(readCoachType(sc));
            System.out.println("Maximum Seats: ");
            coach.setMaxSeats(sc.nextInt());
            coaches.add(coach);
        }
        System.out.println("RAC Limit: ");
        int racLimit = sc.nextInt();
        System.out.println("Waiting Limit: ");
        int waitingLimit = sc.nextInt();
        adminService.createTrain(trainId, trainNo, stations, stationTimes, stationDistances, coaches, racLimit, waitingLimit);
        System.out.println("Train added successfully");
    }

    private static void updateTrain(AdminService adminService, Scanner sc) {
        System.out.println("Enter Train ID: ");
        String trainId = sc.next();
        Optional<Train> opTrain = adminService.getTrainById(trainId);
        if (opTrain.isEmpty()) {
            System.out.println("Train not found");
            return;
        }
        Train train = opTrain.get();
        boolean editing = true;
        while (editing) {
            System.out.println("=-=-=-=-=-=-=-=-=-=- UPDATE TRAIN =-=-=-=-=-=-=-=-=-=-");
            System.out.println("1. Train Number");
            System.out.println("2. Stations");
            System.out.println("3. Station Times");
            System.out.println("4. Manage Coaches");
            System.out.println("5. RAC Limit");
            System.out.println("6. Waiting Limit");
            System.out.println("7. Save & Exit");
            int choice = sc.nextInt();
            sc.nextLine();
            switch (choice) {
                case 1:
                    System.out.println("Enter Train Number: ");
                    train.setTrainNo(sc.next());
                    System.out.println("Train Number updated successfully");
                    break;
                case 2:
                    List<String> stations = new ArrayList<>();
                    System.out.println("Current Stations: ");
                    train.getStations().forEach(System.out::println);
                    sc.nextLine();
                    System.out.println("Enter Stations in order");
                    System.out.println("Type 'done' when finished");

                    while(true) {
                        System.out.println("Stations: ");
                        String station = sc.nextLine().trim();
                        if (station.equalsIgnoreCase("done")) { break; }
                        stations.add(station.toLowerCase());
                    }
                    if (!stations.isEmpty()) {
                        train.setStations(stations);
                        System.out.println("Stations updated successfully");
                    } else {
                        System.out.println("No changes made");
                    }
                    break;
                case 3:
                    Map<String, String> stationTimes = new LinkedHashMap<>();
                    System.out.println("Current Timings: ");
                    train.getStationTimes().forEach((station,time) ->
                            System.out.println(station+" -> "+time));
                    sc.nextLine();
                    System.out.println("Enter timings for each station");
                    for (String station: train.getStations()) {
                        System.out.println(station+": ");
                        String time = sc.nextLine().trim();
                        stationTimes.put(station, time);
                    }
                    train.setStationTimes(stationTimes);
                    System.out.println("Stations Timings updated successfully");
                    break;
                case 4:
                    boolean coachMenu = true;
                    while (coachMenu) {
                        System.out.println("=-=-=-=-=-=-=-=-=-=- COACH MENU -=-=-=-=-=-=-=-=-=-=");
                        System.out.println("1. View Coach");
                        System.out.println("2. Add Coach");
                        System.out.println("3. Update Coach");
                        System.out.println("4. Remove Coach");
                        System.out.println("5. Regenerate Seats");
                        System.out.println("6. Back");
                        int coachChoice = sc.nextInt();

                        switch (coachChoice) {
                            case 1:
                                for (Coach c: train.getCoaches()) {
                                    System.out.println("Coach "+c.getCoachNumber()+" | "+c.getCoachType()+" | Seats: "+c.getMaxSeats());
                                }
                                break;
                            case 2:
                                Coach coach = new Coach();
                                System.out.println("Coach Number: ");
                                coach.setCoachNumber(sc.nextInt());
                                coach.setCoachType(readCoachType(sc));
                                System.out.println("Maximum Seats: ");
                                coach.setMaxSeats(sc.nextInt());
                                adminService.addCoach(train, coach);
                                System.out.println("Coach added successfully");
                                break;
                            case 3:
                                System.out.println("Coach Number: ");
                                int coachNo = sc.nextInt();
                                Coach existing = adminService.getCoachByNumber(train, coachNo);
                                if (existing == null) {
                                    System.out.println("Coach not found");
                                    break;
                                }
                                existing.setCoachType(readCoachType(sc));
                                System.out.println("Maximum Seats: ");
                                existing.setMaxSeats(sc.nextInt());
                                adminService.updateCoach(train, existing);
                                System.out.println("Coach updated");
                                break;
                            case 4:
                                System.out.println("Coach Number: ");
                                int removeCoach = sc.nextInt();
                                if (adminService.removeCoach(train, removeCoach)) {
                                    System.out.println("Coach removed");
                                } else {
                                    System.out.println("Coach not found");
                                }
                                break;
                            case 5:
                                adminService.regenerateSeats(train);
                                System.out.println("Seats regenerated");
                                break;
                            case 6:
                                coachMenu = false;
                                break;
                            default:
                                System.out.println("Invalid Choice");
                        }
                    }
                    break;
                case 5:
                    System.out.println("Current Rac Limit: "+train.getRacLimit());
                    System.out.println("Enter the new RAC Limit: ");
                    int racLimit = sc.nextInt();
                    train.setRacLimit(racLimit);
                    System.out.println("RAC Limit updated successfully");
                    break;
                case 6:
                    System.out.println("Current Waiting Limit: "+train.getWaitingLimit());
                    System.out.println("Enter the new Waiting Limit: ");
                    int waitingLimit = sc.nextInt();
                    train.setWaitingLimit(waitingLimit);
                    System.out.println("Waiting Limit updated successfully");
                    break;
                case 7:
                    adminService.updateTrain(train);
                    editing = false;
                    break;
                default:
                    System.out.println("Invalid Choice");
            }
        }
    }

    private static void deleteTrain(AdminService adminService, Scanner sc) {
        System.out.println("Enter Train ID: ");
        String trainId = sc.next();
        System.out.println("Are you sure (Y/N): ");
        String confirm = sc.next();
        if (!confirm.equalsIgnoreCase("Y")) { return; }
        if (adminService.deleteTrain(trainId)) {
            System.out.println("Train deleted");
        } else {
            System.out.println("Unable to delete Train");
        }
    }

    public static void main(String[] args) {
        System.out.println("Running Train Booking System");
        Scanner sc = new Scanner(System.in);
        int option = 0;
        UserService userService = null;
        BookingService bookingService = null;
        TrainService trainService = null;
        TicketService ticketService = null;
        RefundService refundService = null;
        AdminService adminService = null;
        FareService fareService = null;
        DistanceService distanceService = null;
        Train trainSelectedForBooking = null;
        String selectSource = null;
        String selectDestination = null;
        try {
            userService = new UserService();
            trainService = new TrainService();
            ticketService = new TicketService();
            refundService = new RefundService();
            distanceService = new DistanceService();
            fareService = new FareService();
            bookingService = new BookingService(userService, trainService, ticketService, refundService, fareService);
            adminService = new AdminService(ticketService, refundService, userService, trainService);
        } catch (IOException ex) {
            System.out.println("Error: "+ ex.getMessage());
            ex.printStackTrace();
        }
        if (userService == null) {
            System.out.println("Unable to initialize Booking Service");
            return;
        }
        while (option != 12) {
            System.out.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-");
            System.out.println("Choose Option");
            System.out.println("1. Sign Up");
            System.out.println("2. Login");
            System.out.println("3. Fetch Bookings");
            System.out.println("4. Search Trains");
            System.out.println("5. Book a Seat");
            System.out.println("6. Cancel my Booking");
            System.out.println("7. Logout");
            System.out.println("8. View Profile");
            System.out.println("9. Change Password");
            System.out.println("10. Forgot Password");
            System.out.println("11. Admin Login");
            System.out.println("12. Exit");
            option = sc.nextInt();
            switch(option) {
                case 1:
                    System.out.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-");
                    System.out.println("Enter your Username to Sign-Up");
                    String nameToSignup = sc.next();
                    if (nameToSignup.isBlank()) {
                        System.out.println("Username cannot be empty");
                        break;
                    }
                    System.out.println("Enter the Password to Sign-Up");
                    String passwordToSignup = sc.next();
                    if (passwordToSignup.length() < 6) {
                        System.out.println("Password must contain at least 6 characters");
                        break;
                    }
                    User userToSignup = new User(nameToSignup, UserServiceUtil.hashPassword(passwordToSignup),
                            new ArrayList<>(), UUID.randomUUID().toString(), UserRole.USER);
                    boolean success = userService.signUp(userToSignup);
                    if (success) {
                        System.out.println("Sign-Up Successful");
                    } else {
                        System.out.println("Username already exists");
                    }
                    break;
                case 2:
                    System.out.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-");
                    System.out.println("Enter Username to Login");
                    String nameToLogin = sc.next();
                    System.out.println("Enter Password to Login");
                    String passwordToLogin = sc.next();
                    User loggedInUser = userService.loginUser(nameToLogin,passwordToLogin);
                    if (loggedInUser != null) {
                        System.out.println("Login Successful");
                    } else {
                        System.out.println("Invalid Name or Password");
                    }
                    break;
                case 3:
                    System.out.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-");
                    if (!userService.isLoggedIn()) {
                        System.out.println("Please login first");
                        break;
                    }
                    System.out.println("Fetching your Bookings");
                    bookingService.fetchBooking();
                    break;
                case 4:
                    System.out.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-");
                    if (!userService.isLoggedIn()) {
                        System.out.println("Please login first");
                        break;
                    }
                    System.out.println("Enter your Source Station");
                    selectSource = sc.next();
                    System.out.println("Enter your Destination Station");
                    selectDestination = sc.next();
                    List<Train> trains = trainService.getTrains(selectSource, selectDestination);
                    int index = 1;
                    for (Train t:trains) {
                        System.out.println(index+" Train Id: "+t.getTrainId());
                        for (Map.Entry<String, String> entry: t.getStationTimes().entrySet()) {
                            System.out.println("Station "+entry.getKey()+" time: "+entry.getValue());
                        }
                        index++;
                    }
                    System.out.println("Selecting a train by typing 1,2,3..");
                    int choice = sc.nextInt();
                    if (choice < 1 || choice > trains.size()) {
                        System.out.println("Invalid train selection");
                        break;
                    }
                    trainSelectedForBooking = trains.get(choice-1);
                    break;
                case 5:
                    System.out.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-");
                    if (!userService.isLoggedIn()) {
                        System.out.println("Please login first");
                        break;
                    }
                    if (trainSelectedForBooking == null) {
                        System.out.println("Please search and select a Train first");
                        break;
                    }
                    System.out.println("Available Coaches:");
                    for (Coach coach: trainSelectedForBooking.getCoaches()) {
                        long availableSeats = coach.getSeats().stream()
                                .filter(seat -> !seat.isBooked())
                                .count();
                        System.out.println("Coach "+coach.getCoachNumber()+" | Type: "+coach.getCoachType()+
                                " | Available Seats: "+availableSeats+"/"+coach.getMaxSeats());
                    }
                    sc.nextLine();
                    System.out.println("\nChoose Coach Type: ");
                    for (CoachType type: CoachType.values()) {
                        System.out.println("- "+type);
                    }
                    CoachType preferredCoach = null;
                    while (preferredCoach == null) {
                        System.out.println("Coach Types: ");
                        try {
                            preferredCoach = CoachType.valueOf(sc.next().toUpperCase());
                        } catch (IllegalArgumentException ex) {
                            System.out.println("Invalid Coach Type. Try again");
                        }
                    }
                    sc.nextLine();
                    System.out.println("Enter Date of Travel (yyyy-mm-dd):");
                    String dateOfTravel = sc.nextLine();
                    System.out.println("Booking your Seat....");
                    Boolean booked = bookingService.bookTicket(trainSelectedForBooking, selectSource,
                            selectDestination, dateOfTravel, preferredCoach);
                    if (booked.equals(Boolean.TRUE)) {
                        System.out.println("Seat Booked! Enjoy your Journey!!");
                    } else {
                        System.out.println("Can't book this seat");
                    }
                    break;
                case 6:
                    System.out.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-");
                    if (!userService.isLoggedIn()) {
                        System.out.println("Please login first");
                        break;
                    }
                    System.out.println("Enter PNR you want to Cancel");
                    String pnr = sc.next();
                    boolean cancelled = bookingService.cancelBooking(pnr);
                    if (cancelled) {
                        System.out.println("Ticket with PNR "+pnr+" has been Cancelled");
                    } else {
                        System.out.println("No Ticket found with PNR "+pnr);
                    }
                    break;
                case 7:
                    System.out.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-");
                    if (!userService.isLoggedIn()) {
                        System.out.println("No user is logged in");
                    } else {
                        userService.logout();
                        trainSelectedForBooking = null;
                        System.out.println("Logged out successfully");
                    }
                    break;
                case 8:
                    System.out.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-");
                    if (!userService.isLoggedIn()) {
                        System.out.println("Please login first");
                        break;
                    }
                    userService.viewProfile();
                    break;
                case 9:
                    System.out.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-");
                    if (!userService.isLoggedIn()) {
                        System.out.println("Please login first");
                        break;
                    }
                    System.out.println("Enter current Password");
                    String oldPassword = sc.next();
                    System.out.println("Enter new Password");
                    String newPassword = sc.next();
                    if (oldPassword.equals(newPassword)) {
                        System.out.println("New Password must be different from Old Password");
                        break;
                    }
                    boolean changed = userService.changePassword(oldPassword, newPassword);
                    if (changed) {
                        System.out.println("Password changed successfully");
                    } else {
                        System.out.println("Current password is incorrect");
                    }
                    break;
                case 10:
                    System.out.println("=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-");
                    System.out.println("Enter Username");
                    String username = sc.next();
                    System.out.println("Enter New Password");
                    String newPass = sc.next();
                    boolean reset = userService.forgotPassword(username, newPass);
                    if (reset) {
                        System.out.println("Password reset successful");
                    } else {
                        System.out.println("User not Found");
                    }
                case 11:
                    System.out.println("=-=-=-=-=-=-=-=-=-=- ADMIN LOGIN =-=-=-=-=-=-=-=-=-=-");
                    System.out.println("Username: ");
                    String adminUser = sc.next();
                    System.out.println("PAssword: ");
                    String adminPass = sc.next();
                    if (!ADMIN_USERNAME.equals(adminUser) || !ADMIN_PASSWORD.equals(adminPass)) {
                        System.out.println("Invalid Admin credentials");
                        break;
                    }
                    showAdminDashboard(adminService, sc);
                    break;
                default:
                    break;
            }
        }
    }
}