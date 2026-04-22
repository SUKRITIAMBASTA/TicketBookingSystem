package services;
import dao.BookingDAO;
import models.Booking;
import models.Passenger;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class BookingCanceller {
    private final BookingDAO bookingDAO = new BookingDAO();
    private final Scanner sc = new Scanner(System.in);

    // ✅ Cancel Entire Ticket
    public void cancelBooking(String userEmail) {
        try {
            List<Booking> bookings = bookingDAO.findByUser(userEmail);
            if (bookings.isEmpty()) {
                System.out.println("No bookings to cancel.");
                return;
            }

            System.out.println("\n--- Your Bookings ---");
            for (Booking b : bookings) {
                System.out.println("ID: " + b.getId() + " | Train: " + b.getTrainName()
                        + " | Journey: " + b.getJourneyDate());
            }

            System.out.print("Enter booking ID to cancel: ");
            int bookingId = Integer.parseInt(sc.nextLine().trim());

            Booking booking = bookings.stream()
                    .filter(b -> b.getId() == bookingId)
                    .findFirst()
                    .orElse(null);

            if (booking == null) {
                System.out.println("❌ Invalid booking ID.");
                return;
            }

            if (booking.getJourneyDate().isBefore(LocalDate.now())) {
                System.out.println("⚠️ Cannot cancel expired tickets.");
                return;
            }

            boolean deleted = bookingDAO.deleteById(bookingId);
            if (deleted) {
                System.out.println("✅ Ticket cancelled successfully.");
            } else {
                System.out.println("❌ Failed to cancel ticket.");
            }

        } catch (Exception e) {
            System.out.println("❌ Error during cancellation: " + e.getMessage());
        }
    }

    // ✅ Cancel Passenger-wise
    public void cancelPassenger(String userEmail) {
        try {
            List<Booking> bookings = bookingDAO.findByUser(userEmail);
            if (bookings.isEmpty()) {
                System.out.println("No bookings to cancel.");
                return;
            }

            System.out.println("\n--- Your Bookings ---");
            for (int i = 0; i < bookings.size(); i++) {
                Booking b = bookings.get(i);
                System.out.printf("%d. ID: %d | Train: %s | Journey: %s\n", i + 1, b.getId(), b.getTrainName(), b.getJourneyDate());
            }

            System.out.print("Select a booking (number): ");
            int bookingChoice = Integer.parseInt(sc.nextLine().trim());
            if (bookingChoice < 1 || bookingChoice > bookings.size()) {
                System.out.println("❌ Invalid choice.");
                return;
            }

            Booking booking = bookings.get(bookingChoice - 1);
            if (booking.getJourneyDate().isBefore(LocalDate.now())) {
                System.out.println("⚠️ Cannot cancel passengers for expired tickets.");
                return;
            }

            List<Passenger> passengers = booking.getPassengers();
            if (passengers == null || passengers.isEmpty()) {
                System.out.println("⚠️ No passengers found.");
                return;
            }

            for (int i = 0; i < passengers.size(); i++) {
                Passenger p = passengers.get(i);
                System.out.printf("%d. %s | Age: %d | Gender: %s | Coach: %s | Seat: %d\n",
                        i + 1, p.getName(), p.getAge(), p.getGender(), p.getCoachType(), p.getSeatNumber());
            }

            System.out.print("Select a passenger to cancel (number): ");
            int pChoice = Integer.parseInt(sc.nextLine().trim());
            if (pChoice < 1 || pChoice > passengers.size()) {
                System.out.println("❌ Invalid passenger.");
                return;
            }

            Passenger target = passengers.get(pChoice - 1);
            boolean success = bookingDAO.removePassenger(booking.getId(), target.getName(), target.getSeatNumber());

            if (success) {
                System.out.println("✅ Passenger cancelled successfully.");
            } else {
                System.out.println("❌ Failed to cancel passenger.");
            }

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

        // ✅ For GUI: Cancel Entire Booking
        public static boolean cancelEntireBooking(int bookingId) {
            try {
                BookingDAO dao = new BookingDAO();
                Booking booking = dao.findById(bookingId);
                if (booking == null) return false;

                if (booking.getJourneyDate().isBefore(LocalDate.now())) {
                    return false; // expired
                }

                return dao.deleteById(bookingId);

            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }

        // ✅ For GUI: Cancel specific passengers by seat number
        public static boolean cancelPassengers(int bookingId, List<Integer> seatNumbers) {
            try {
                BookingDAO dao = new BookingDAO();
                Booking booking = dao.findById(bookingId);
                if (booking == null || booking.getJourneyDate().isBefore(LocalDate.now())) {
                    return false;
                }

                List<Passenger> passengers = dao.findPassengers(bookingId);
                List<Passenger> toCancel = passengers.stream()
                        .filter(p -> seatNumbers.contains(p.getSeatNumber()))
                        .collect(Collectors.toList());

                boolean allSuccess = true;
                for (Passenger p : toCancel) {
                    boolean success = dao.removePassenger(bookingId, p.getName(), p.getSeatNumber());
                    if (!success) allSuccess = false;
                }

                return allSuccess;

            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }
        
    }




