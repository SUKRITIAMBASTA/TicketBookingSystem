package services;
import util.ConsoleInputHelper;
import dao.BookingDAO;
import dao.TrainDAO;
import models.Booking;
import models.Passenger;
import models.Train;

import java.time.LocalDate;
import java.util.List;


public class JourneyService {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final TrainDAO trainDAO = new TrainDAO();
    

    /* -------------------------------------------------
     * Upcoming / Expired
     * ------------------------------------------------- */
    public void viewUpcoming(String userEmail) {
        try {
            LocalDate today = LocalDate.now();
            List<Booking> upcoming = bookingDAO.findUpcomingByUser(userEmail, today);

            if (upcoming.isEmpty()) {
                System.out.println("No upcoming journeys found.");
                return;
            }

            System.out.println("\n--- Upcoming Journeys ---");
            for (Booking b : upcoming) {
                printBooking(b);
            }

        } catch (Exception e) {
            System.out.println("Error fetching upcoming journeys: " + e.getMessage());
        }
    }

    public void viewExpired(String userEmail) {
        try {
            LocalDate today = LocalDate.now();
            List<Booking> expired = bookingDAO.findExpiredByUser(userEmail, today);

            if (expired.isEmpty()) {
                System.out.println("No expired tickets found.");
                return;
            }

            System.out.println("\n--- Expired Tickets ---");
            for (Booking b : expired) {
                printBooking(b);
            }

        } catch (Exception e) {
            System.out.println("Error fetching expired tickets: " + e.getMessage());
        }
    }

    public int deleteExpired(String email) {
        try {
            return bookingDAO.deleteExpiredBookings(email);
        } catch (Exception e) {
            System.out.println("❌ Failed to delete expired tickets: " + e.getMessage());
            return 0;
        }
    }

    /* -------------------------------------------------
     * Seat Availability (no coach prompt; show both)
     * ------------------------------------------------- */


    public void showAvailableSeats() {
        try {
            LocalDate journeyDate = ConsoleInputHelper.readDate("Enter journey date");

            if (journeyDate.isBefore(LocalDate.now())) {
                System.out.println("❌ Date must be today or in the future.");
                return;
            }

            String source = ConsoleInputHelper.readString("From (city): ");
            String destination = ConsoleInputHelper.readString("To (city): ");

            List<Train> trains = trainDAO.findByRoute(source, destination);
            if (trains.isEmpty()) {
                System.out.println("⚠️ No trains found for this route.");
                return;
            }

            boolean anyAvailable = false;

            System.out.println("\n--- Trains with Available Seats on " + journeyDate + " ---");
            System.out.printf("%-5s %-22s %-8s %-8s %-10s %-10s%n",
                    "ID", "Train Name", "AC Left", "GEN Left", "Dep Time", "Arr Time");
            System.out.println("------------------------------------------------------------------");

            for (Train train : trains) {
                int acBooked = trainDAO.getBookedSeatsForDate(train.getId(), "AC", journeyDate);
                int genBooked = trainDAO.getBookedSeatsForDate(train.getId(), "General", journeyDate);

                int acAvailable = train.getAcSeats() - acBooked;
                int genAvailable = train.getGeneralSeats() - genBooked;

                if (acAvailable > 0 || genAvailable > 0) {
                    anyAvailable = true;
                    System.out.printf("%-5d %-22s %-8d %-8d %-10s %-10s%n",
                            train.getId(),
                            train.getName(),
                            acAvailable,
                            genAvailable,
                            train.getDepartureTime(),
                            train.getArrivalTime());
                }
            }

            if (!anyAvailable) {
                System.out.println("⚠️ No trains with available seats found for the given criteria.");
            }

        } catch (Exception e) {
            System.out.println("❌ Failed to check availability: " + e.getMessage());
        }
    }

    /* -------------------------------------------------
     * Helper
     * ------------------------------------------------- */
    private void printBooking(Booking b) {
        System.out.println("\nTicket ID: " + b.getId());
        System.out.println("Train: " + b.getTrainName() + " (ID: " + b.getTrainId() + ")");
        System.out.println("Route: " + b.getSource() + " -> " + b.getDestination());
        System.out.println("Journey: " + b.getJourneyDate() + " " + b.getJourneyTime());
        System.out.println("Booked on: " + b.getBookingDate() + " " + b.getBookingTime());
        if (b.getPassengers() != null && !b.getPassengers().isEmpty()) {
            System.out.println("Passengers:");
            for (Passenger p : b.getPassengers()) {
                System.out.println(" - " + p.getName() + " (Age: " + p.getAge() + ", Coach: " + p.getCoachType() + ")");
            }
        }
    }
}

