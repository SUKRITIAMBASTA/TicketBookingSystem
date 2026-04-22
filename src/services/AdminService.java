package services;

import dao.TrainDAO;
import models.Train;
import dao.BookingDAO;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class AdminService {

	private final BookingDAO bookingDAO = new BookingDAO();
    private final TrainDAO trainDAO = new TrainDAO();
    private final JourneyService journeyService = new JourneyService();
    private final Scanner sc = new Scanner(System.in);

    public void showAdminMenu() {
        int choice = -1;

        do {
            System.out.println("\n--- Admin Panel ---");
            System.out.println("1. View All Trains");
            System.out.println("2. Add New Train");
            System.out.println("3. Update Train");
            System.out.println("4. Delete Train");
            System.out.println("5. Check Seat Availability");
            System.out.println("0. Logout");
            System.out.print("Choose: ");

            try {
                choice = Integer.parseInt(sc.nextLine().trim());

                switch (choice) {
                    case 1 -> viewAllTrains();
                    case 2 -> addNewTrain();
                    case 3 -> updateTrain();
                    case 4 -> deleteTrain();
                    case 5 -> journeyService.showAvailableSeats();
                    case 0 -> System.out.println("Logging out from Admin Panel...");
                    default -> System.out.println("Invalid choice.");
                }

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }

        } while (choice != 0);
    }

    private void viewAllTrains() {
        try {
            List<Train> trains = trainDAO.findAll();

            if (trains.isEmpty()) {
                System.out.println("❌ No trains available.");
                return;
            }

            // Calculate max width for dynamic columns
            int idWidth = 4;
            int nameWidth = "Name".length();
            int sourceWidth = "Source".length();
            int destWidth = "Destination".length();

            for (Train t : trains) {
                nameWidth = Math.max(nameWidth, t.getName().length());
                sourceWidth = Math.max(sourceWidth, t.getSource().length());
                destWidth = Math.max(destWidth, t.getDestination().length());
            }

            // Add padding
            nameWidth += 2;
            sourceWidth += 2;
            destWidth += 2;

            String format = "| %-4s | %-" + nameWidth + "s | %-" + sourceWidth + "s | %-" + destWidth + "s | %-10s | %-10s | %-6s | %-7s |\n";

            String line = "+" +
                    repeat("-", 6) + "+" +
                    repeat("-", nameWidth + 2) + "+" +
                    repeat("-", sourceWidth + 2) + "+" +
                    repeat("-", destWidth + 2) + "+" +
                    repeat("-", 12) + "+" +
                    repeat("-", 12) + "+" +
                    repeat("-", 8) + "+" +
                    repeat("-", 9) + "+";

            System.out.println("\n📋 All Trains:");
            System.out.println(line);
            System.out.printf(format, "ID", "Name", "Source", "Destination", "Departure", "Arrival", "AC", "General");
            System.out.println(line);

            for (Train t : trains) {
                System.out.printf(format,
                        t.getId(),
                        t.getName(),
                        t.getSource(),
                        t.getDestination(),
                        t.getDepartureTime(),
                        t.getArrivalTime(),
                        t.getAcSeats(),
                        t.getGeneralSeats());
            }

            System.out.println(line);

        } catch (Exception e) {
            System.out.println("❌ Failed to fetch trains: " + e.getMessage());
        }
    }

    // Helper method to repeat characters
    private String repeat(String s, int times) {
        return s.repeat(Math.max(0, times));
    }



    private void addNewTrain() throws SQLException {
        System.out.print("Enter Train Name: ");
        String name = sc.nextLine().trim();
        System.out.print("Enter Source: ");
        String source = sc.nextLine().trim();
        System.out.print("Enter Destination: ");
        String destination = sc.nextLine().trim();
        System.out.print("Enter Departure Time (HH:MM): ");
        String departure = sc.nextLine().trim();
        System.out.print("Enter Arrival Time (HH:MM): ");
        String arrival = sc.nextLine().trim();
        System.out.print("Enter Total AC Seats: ");
        int acSeats = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Enter Total General Seats: ");
        int genSeats = Integer.parseInt(sc.nextLine().trim());

        Train train = new Train(0, name, source, destination, departure, arrival, acSeats, genSeats);
        trainDAO.save(train);
        System.out.println("✅ Train added successfully.");
    }

    private void updateTrain() throws SQLException {
        System.out.print("Enter Train ID to update: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        Train train = trainDAO.findById(id);
        if (train == null) {
            System.out.println("❌ Train not found.");
            return;
        }

        System.out.print("Enter New Train Name (" + train.getName() + "): ");
        String name = sc.nextLine().trim();
        System.out.print("Enter New Source (" + train.getSource() + "): ");
        String source = sc.nextLine().trim();
        System.out.print("Enter New Destination (" + train.getDestination() + "): ");
        String destination = sc.nextLine().trim();
        System.out.print("Enter New Departure Time (" + train.getDepartureTime() + "): ");
        String departure = sc.nextLine().trim();
        System.out.print("Enter New Arrival Time (" + train.getArrivalTime() + "): ");
        String arrival = sc.nextLine().trim();
        System.out.print("Enter New AC Seats (" + train.getAcSeats() + "): ");
        int acSeats = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Enter New General Seats (" + train.getGeneralSeats() + "): ");
        int genSeats = Integer.parseInt(sc.nextLine().trim());

        // Update values only if entered (else keep old)
        train.setName(name.isEmpty() ? train.getName() : name);
        train.setSource(source.isEmpty() ? train.getSource() : source);
        train.setDestination(destination.isEmpty() ? train.getDestination() : destination);
        train.setDepartureTime(departure.isEmpty() ? train.getDepartureTime() : departure);
        train.setArrivalTime(arrival.isEmpty() ? train.getArrivalTime() : arrival);
        train.setAcSeats(acSeats);
        train.setGeneralSeats(genSeats);

        trainDAO.update(train);
        System.out.println("✅ Train updated successfully.");
    }

    private void deleteTrain() throws SQLException {
        System.out.print("Enter Train Name to delete: ");
        String name = sc.nextLine().trim();

        List<Train> trains = trainDAO.findByName(name);

        if (trains.isEmpty()) {
            System.out.println("❌ No train found with name: " + name);
            return;
        }

        if (trains.size() == 1) {
            Train train = trains.get(0);

            if (bookingDAO.hasFutureBookings(train.getId())) {
                System.out.println("⚠️ Cannot delete this train. There are future bookings associated with it.");
                return;
            }

            printTrainDetails(train);

            System.out.print("⚠️ Are you sure you want to delete this train? (Y/N): ");
            String confirm = sc.nextLine().trim().toUpperCase();

            if (confirm.equals("Y")) {
                trainDAO.deleteById(train.getId());
                System.out.println("🗑️ Train deleted successfully.");
            } else {
                System.out.println("❎ Deletion cancelled.");
            }

        } else {
            System.out.println("⚠️ Multiple trains found with the name \"" + name + "\":");
            for (Train t : trains) {
                System.out.println("ID: " + t.getId() + ", From: " + t.getSource() + " → " + t.getDestination() +
                        ", Departure: " + t.getDepartureTime());
            }

            System.out.print("Enter the Train ID you want to delete: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            Train selected = trainDAO.findById(id);
            if (selected == null || !selected.getName().equalsIgnoreCase(name)) {
                System.out.println("❌ Invalid Train ID or does not match the name.");
                return;
            }

            if (bookingDAO.hasFutureBookings(selected.getId())) {
                System.out.println("⚠️ Cannot delete this train. There are future bookings associated with it.");
                return;
            }

            printTrainDetails(selected);

            System.out.print("⚠️ Are you sure you want to delete this train? (Y/N): ");
            String confirm = sc.nextLine().trim().toUpperCase();

            if (confirm.equals("Y")) {
                trainDAO.deleteById(selected.getId());
                System.out.println("🗑️ Train deleted successfully.");
            } else {
                System.out.println("❎ Deletion cancelled.");
            }
        }
    }
    
    
    //-------------- HELPER METHODS----------------------
    private void printTrainDetails(Train train) {
        System.out.println("\nTrain Details:");
        System.out.println("ID: " + train.getId());
        System.out.println("Name: " + train.getName());
        System.out.println("From: " + train.getSource() + " → " + train.getDestination());
        System.out.println("Departure: " + train.getDepartureTime());
        System.out.println("Arrival: " + train.getArrivalTime());
        System.out.println("AC Seats: " + train.getAcSeats());
        System.out.println("General Seats: " + train.getGeneralSeats());
    }


}

