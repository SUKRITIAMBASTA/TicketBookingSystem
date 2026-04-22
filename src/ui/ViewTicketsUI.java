package ui;

import models.Booking;
import models.Passenger;
import models.User;
import services.BookingViewer;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ViewTicketsUI {

    public static void show(User user) {
        JFrame frame = new JFrame("Your Bookings");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(700, 500);
        frame.setLayout(new BorderLayout());

        String[] options = {"Upcoming Tickets", "Expired Tickets"};
        JComboBox<String> viewTypeBox = new JComboBox<>(options);

        JTextArea area = new JTextArea();
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setEditable(false);

        JButton loadButton = new JButton("Load");

        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("View:"));
        topPanel.add(viewTypeBox);
        topPanel.add(loadButton);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(new JScrollPane(area), BorderLayout.CENTER);

        loadButton.addActionListener(e -> {
            String selected = (String) viewTypeBox.getSelectedItem();
            boolean expired = selected.equals("Expired Tickets");
            List<Booking> bookings = expired ?
                    BookingViewer.getExpiredBookings(user.getEmail()) :
                    BookingViewer.getUpcomingBookings(user.getEmail());

            if (bookings.isEmpty()) {
                area.setText("No " + selected.toLowerCase() + ".");
                return;
            }

            StringBuilder sb = new StringBuilder();
            for (Booking b : bookings) {
                sb.append("\n------------------ Ticket ID: ").append(b.getId()).append(" ------------------\n");
                sb.append("Train : ").append(b.getTrainName()).append(" (ID: ").append(b.getTrainId()).append(")\n");
                sb.append("Route : ").append(b.getSource()).append(" ➝ ").append(b.getDestination()).append("\n");
                sb.append("Date  : ").append(b.getJourneyDate()).append(" | Departure: ").append(b.getJourneyTime()).append("\n");
                sb.append("Booked on: ").append(b.getBookingDate()).append(" ").append(b.getBookingTime()).append("\n");
                sb.append("Passengers:\n");
                sb.append(String.format("%-4s %-15s %-4s %-6s %-8s %-6s%n", "No.", "Name", "Age", "Gen", "Coach", "Seat"));

                int i = 1;
                for (Passenger p : b.getPassengers()) {
                    sb.append(String.format("%-4d %-15s %-4d %-6s %-8s %-6d%n",
                            i++, p.getName(), p.getAge(), p.getGender(), p.getCoachType(), p.getSeatNumber()));
                }
                sb.append("------------------------------------------------------\n");
            }

            area.setText(sb.toString());
        });

        frame.setVisible(true);
    }
}
