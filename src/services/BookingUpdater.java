package services;

import dao.BookingDAO;
import dao.PassengerDAO;
import models.Booking;
import models.Passenger;
import util.ConsoleInputHelper;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class BookingUpdater {
    private final BookingDAO bookingDAO = new BookingDAO();
    private final PassengerDAO passengerDAO = new PassengerDAO();
    private final Scanner scanner = new Scanner(System.in);

    public void updateBooking(String userEmail) {
        try {
            // Show all bookings before asking
            List<Booking> userBookings = bookingDAO.findByUser(userEmail);
            if (userBookings.isEmpty()) {
                System.out.println("❌ You have no bookings to update.");
                return;
            }

            System.out.println("\n=========== Your Bookings ===========");
            for (Booking b : userBookings) {
                System.out.println("🎫 ID: " + b.getId() + " | " +
                        b.getTrainName() + " | " + b.getJourneyDate().format(ConsoleInputHelper.formatter) +
                        " | From " + b.getSource() + " ➝ " + b.getDestination());
            }
            System.out.println("======================================\n");

            System.out.print("Enter booking ID to update: ");
            int bookingId = Integer.parseInt(scanner.nextLine().trim());

            Booking booking = bookingDAO.findById(bookingId);
            if (booking == null || !booking.getUserEmail().equalsIgnoreCase(userEmail)) {
                System.out.println("❌ Invalid booking ID or you're not the owner.");
                return;
            }

            printTicketDetails(booking);
            List<Passenger> passengers = booking.getPassengers();

            System.out.println("\n--- ✏️ Update Passenger Details ---");
            for (Passenger p : passengers) {
                System.out.println("\nPassenger: " + p.getName());

                String newName = ConsoleInputHelper.readOptionalString("➤ New Name", p.getName());
                p.setName(newName);

                System.out.print("➤ New Age (Enter to keep: " + p.getAge() + "): ");
                String ageStr = scanner.nextLine().trim();
                if (!ageStr.isEmpty()) {
                    try {
                        p.setAge(Integer.parseInt(ageStr));
                    } catch (NumberFormatException e) {
                        System.out.println("⚠️ Invalid age, keeping old.");
                    }
                }

                String newCoach = ConsoleInputHelper.readOptionalString("➤ New Coach", p.getCoachType());
                p.setCoachType(newCoach.toUpperCase());
            }

            // ✅ Journey Date Update (Optional)
            LocalDate newDate = ConsoleInputHelper.readOptionalDate("Enter new journey date", booking.getJourneyDate());
            if (!newDate.equals(booking.getJourneyDate())) {
                boolean updated = bookingDAO.updateJourneyDate(bookingId, newDate);
                if (updated) booking.setJourneyDate(newDate);
                else System.out.println("❌ Failed to update journey date.");
            }

            // ✅ Save updated passengers
            passengerDAO.deleteByBookingId(bookingId);
            passengerDAO.savePassengers(bookingId, passengers);

            System.out.println("\n✅ Booking updated successfully!");

        } catch (Exception e) {
            System.out.println("❌ Error updating booking: " + e.getMessage());
        }
    }

    private void printTicketDetails(Booking booking) {
        System.out.println("\n=========== 🧾 Current Ticket Info ===========");
        System.out.println("🎫 Ticket ID     : " + booking.getId());
        System.out.println("🚆 Train         : " + booking.getTrainName() + " (ID: " + booking.getTrainId() + ")");
        System.out.println("📍 Route         : " + booking.getSource() + " ➝ " + booking.getDestination());
        System.out.println("🗓️ Journey Date  : " + booking.getJourneyDate() + " at " + booking.getJourneyTime());
        System.out.println("📝 Booked On     : " + booking.getBookingDate() + " at " + booking.getBookingTime());

        List<Passenger> passengers = booking.getPassengers();
        if (passengers.isEmpty()) {
            System.out.println("⚠️ No passengers found.");
        } else {
            System.out.println("👥 Passengers:");
            int count = 1;
            for (Passenger p : passengers) {
                System.out.println("   " + count++ + ". Name: " + p.getName()
                        + " | Age: " + p.getAge()
                        + " | Gender: " + p.getGender()
                        + " | Coach: " + p.getCoachType()
                        + " | Seat No: " + p.getSeatNumber());
            }
        }
        System.out.println("=============================================\n");
    }
}
