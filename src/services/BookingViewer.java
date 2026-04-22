package services;

import dao.BookingDAO;
import dao.PassengerDAO;
import models.Booking;
import models.Passenger;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class BookingViewer {

    private final BookingDAO bookingDAO = new BookingDAO();
    private final PassengerDAO passengerDAO = new PassengerDAO();
    private final DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private final DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");

    // ------------------------ VIEW ALL ------------------------
    public void viewAll(String userEmail) {
        try {
            List<Booking> bookings = bookingDAO.findByUser(userEmail);
            if (bookings.isEmpty()) {
                System.out.println("❌ No bookings found.");
                return;
            }

            attachPassengers(bookings);
            System.out.println("\n================= 🎟️ Your Bookings =================");
            printBookings(bookings);
            System.out.println("=====================================================\n");

        } catch (Exception e) {
            System.out.println("❌ Error viewing bookings: " + e.getMessage());
        }
    }

    // ------------------------ VIEW UPCOMING ------------------------
    public void viewUpcoming(String userEmail) {
        try {
            List<Booking> bookings = bookingDAO.findUpcomingByUser(userEmail, LocalDate.now());
            if (bookings.isEmpty()) {
                System.out.println("⚠️ No upcoming journeys found.");
                return;
            }

            attachPassengers(bookings);
            System.out.println("\n============ 🚆 Upcoming Journeys ============");
            printBookings(bookings);
            System.out.println("==============================================\n");

        } catch (Exception e) {
            System.out.println("❌ Error viewing upcoming journeys: " + e.getMessage());
        }
    }

    // ------------------------ VIEW EXPIRED ------------------------
    public void viewExpired(String userEmail) {
        try {
            List<Booking> bookings = bookingDAO.findExpiredByUser(userEmail, LocalDate.now());
            if (bookings.isEmpty()) {
                System.out.println("✅ No expired tickets found.");
                return;
            }

            attachPassengers(bookings);
            System.out.println("\n============ ⏳ Expired Tickets ============");
            printBookings(bookings);
            System.out.println("============================================\n");

        } catch (Exception e) {
            System.out.println("❌ Error viewing expired tickets: " + e.getMessage());
        }
    }

    // ------------------------ Attach passengers to each booking ------------------------
    private void attachPassengers(List<Booking> bookings) {
        for (Booking booking : bookings) {
            try {
                List<Passenger> passengers = passengerDAO.findByBookingId(booking.getId());
                booking.setPassengers(passengers);
            } catch (Exception e) {
                System.out.println("⚠️ Failed to load passengers for booking ID " + booking.getId() + ": " + e.getMessage());
            }
        }
    }

    // ------------------------ Beautiful Ticket Display ------------------------
    private void printBookings(List<Booking> bookings) {
        for (Booking booking : bookings) {
            System.out.println("\n==================  🎫 TRAIN TICKET  ==================");
            System.out.printf("Ticket ID      : %d%n", booking.getId());
            System.out.println("--------------------------------------------------------");
            System.out.printf("Train          : %s (ID: %d)%n", booking.getTrainName(), booking.getTrainId());
            System.out.printf("Route          : %s ➝ %s%n", booking.getSource(), booking.getDestination());
            System.out.printf("Departure      : %s\tArrival: %s%n",
                    booking.getJourneyTime().format(timeFmt), booking.getJourneyTime().plusHours(2).format(timeFmt)); // Adjust if arrival is stored
            System.out.printf("Journey Date   : %s%n", booking.getJourneyDate().format(dateFmt));
            System.out.printf("Booking Date   : %s at %s%n",
                    booking.getBookingDate().format(dateFmt),
                    booking.getBookingTime().format(timeFmt));
            System.out.println("--------------------------------------------------------");
            System.out.println("🧍 Passenger Details:");
            System.out.printf("%-5s %-15s %-5s %-8s %-10s %-10s%n", "No.", "Name", "Age", "Gender", "Coach", "Seat No");
            System.out.println("--------------------------------------------------------");

            List<Passenger> passengers = booking.getPassengers();
            int i = 1;
            for (Passenger p : passengers) {
                System.out.printf("%-5d %-15s %-5d %-8s %-10s %-10d%n",
                        i++, p.getName(), p.getAge(), p.getGender(), p.getCoachType(), p.getSeatNumber());
            }

            System.out.println("========================================================\n");
        }
    }
 // 🔁 For GUI: Static Methods
    public static List<Booking> getUpcomingBookings(String userEmail) {
        try {
            BookingDAO bookingDAO = new BookingDAO();
            PassengerDAO passengerDAO = new PassengerDAO();
            List<Booking> bookings = bookingDAO.findUpcomingByUser(userEmail, LocalDate.now());

            for (Booking booking : bookings) {
                List<Passenger> passengers = passengerDAO.findByBookingId(booking.getId());
                booking.setPassengers(passengers);
            }

            return bookings;

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public static List<Booking> getExpiredBookings(String userEmail) {
        try {
            BookingDAO bookingDAO = new BookingDAO();
            PassengerDAO passengerDAO = new PassengerDAO();
            List<Booking> bookings = bookingDAO.findExpiredByUser(userEmail, LocalDate.now());

            for (Booking booking : bookings) {
                List<Passenger> passengers = passengerDAO.findByBookingId(booking.getId());
                booking.setPassengers(passengers);
            }

            return bookings;

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

}
