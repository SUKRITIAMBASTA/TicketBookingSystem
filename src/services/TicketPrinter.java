package services;

import dao.BookingDAO;
import dao.PassengerDAO;
import models.Booking;
import models.Passenger;
import util.TicketTextExporter;

import java.util.List;

public class TicketPrinter {
    private final BookingDAO bookingDAO = new BookingDAO();
    private final PassengerDAO passengerDAO = new PassengerDAO();

    public void printLastTicket(String userEmail) {
        try {
            Booking booking = bookingDAO.findLatestByUser(userEmail);
            if (booking == null) {
                System.out.println("❌ No ticket found to print.");
                return;
            }

            List<Passenger> passengers = passengerDAO.findByBookingId(booking.getId());
            booking.setPassengers(passengers);

            String fileName = "Ticket_" + booking.getId() + ".txt";
            TicketTextExporter.exportToText(booking, fileName);
            System.out.println("✅ Ticket exported to: " + fileName);
        } catch (Exception e) {
            System.out.println("❌ Failed to print ticket: " + e.getMessage());
        }
    }
}
