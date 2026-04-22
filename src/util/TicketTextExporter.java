package util;

import models.Booking;
import models.Passenger;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TicketTextExporter {

    public static void exportToText(Booking booking, String filePath) {
        try (PrintWriter out = new PrintWriter(new FileWriter(filePath))) {

            DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");

            out.println("============== TRAIN TICKET ==============");
            out.println("🎫 Ticket ID     : " + booking.getId());
            out.println("------------------------------------------");
            out.println("🚆 Train         : " + booking.getTrainName() + " (ID: " + booking.getTrainId() + ")");
            out.println("📍 Route         : " + booking.getSource() + " ➝ " + booking.getDestination());
            out.println("🗓️ Journey Date  : " + booking.getJourneyDate().format(dateFmt));
            out.println("🕑 Departure     : " + booking.getJourneyTime().format(timeFmt));
            out.println("📅 Booked On     : " + booking.getBookingDate().format(dateFmt)
                    + " at " + booking.getBookingTime().format(timeFmt));
            out.println("------------------------------------------");
            out.println("👥 Passengers:");
            out.printf("%-5s %-15s %-5s %-8s %-10s %-10s%n", "No.", "Name", "Age", "Gender", "Coach", "Seat No");
            out.println("------------------------------------------");

            List<Passenger> passengers = booking.getPassengers();
            int i = 1;
            for (Passenger p : passengers) {
                out.printf("%-5d %-15s %-5d %-8s %-10s %-10d%n",
                        i++, p.getName(), p.getAge(), p.getGender(), p.getCoachType(), p.getSeatNumber());
            }

            out.println("==========================================");
          

        } catch (Exception e) {
            System.out.println("❌ Failed to export ticket: " + e.getMessage());
        }
    }
}
