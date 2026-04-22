package ui;

import models.Booking;
import models.Passenger;
import models.User;
import services.BookingCanceller;
import services.BookingViewer;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class BookingCancellerUI {

    public static void show(User user) {
        JFrame frame = new JFrame("Cancel Ticket");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(650, 500);
        frame.setLayout(new BorderLayout());

        JTextArea area = new JTextArea();
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setEditable(false);

        JButton loadButton = new JButton("Load Bookings");
        JButton cancelAllButton = new JButton("Cancel Entire Ticket");
        JButton cancelPassengerButton = new JButton("Cancel Passenger(s)");

        JPanel topPanel = new JPanel();
        topPanel.add(loadButton);
        topPanel.add(cancelAllButton);
        topPanel.add(cancelPassengerButton);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(new JScrollPane(area), BorderLayout.CENTER);

        final Booking[] selectedBooking = {null}; // reference for inner blocks
        BookingCanceller canceller = new BookingCanceller();

        loadButton.addActionListener(e -> {
            List<Booking> bookings = BookingViewer.getUpcomingBookings(user.getEmail());
            if (bookings.isEmpty()) {
                area.setText("❌ No upcoming bookings found.");
                selectedBooking[0] = null;
                return;
            }

            String[] items = bookings.stream()
                    .map(b -> "Ticket ID: " + b.getId() + " | Train: " + b.getTrainName() + " | Date: " + b.getJourneyDate())
                    .toArray(String[]::new);

            String selected = (String) JOptionPane.showInputDialog(
                    frame,
                    "Select Booking to Cancel:",
                    "Choose Ticket",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    items,
                    items[0]
            );

            if (selected == null) return;

            int selectedId = Integer.parseInt(selected.split(":")[1].trim().split(" ")[0]);
            selectedBooking[0] = bookings.stream()
                    .filter(b -> b.getId() == selectedId)
                    .findFirst()
                    .orElse(null);

            if (selectedBooking[0] != null) {
                StringBuilder sb = new StringBuilder();
                sb.append("Train: ").append(selectedBooking[0].getTrainName()).append("\n");
                sb.append("Route: ").append(selectedBooking[0].getSource()).append(" ➝ ").append(selectedBooking[0].getDestination()).append("\n");
                sb.append("Journey Date: ").append(selectedBooking[0].getJourneyDate()).append("\n\n");

                sb.append(String.format("%-4s %-15s %-4s %-6s %-8s %-6s%n", "No.", "Name", "Age", "Gen", "Coach", "Seat"));
                int i = 1;
                for (Passenger p : selectedBooking[0].getPassengers()) {
                    sb.append(String.format("%-4d %-15s %-4d %-6s %-8s %-6d%n",
                            i++, p.getName(), p.getAge(), p.getGender(), p.getCoachType(), p.getSeatNumber()));
                }

                area.setText(sb.toString());
            }
        });

        cancelAllButton.addActionListener(e -> {
            if (selectedBooking[0] == null) {
                JOptionPane.showMessageDialog(frame, "Please select a booking first.");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(frame,
                    "Are you sure you want to cancel the entire ticket?",
                    "Confirm Cancellation",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                boolean result = canceller.cancelEntireBooking(selectedBooking[0].getId());
                if (result) {
                    JOptionPane.showMessageDialog(frame, "✅ Booking cancelled successfully.");
                    area.setText("");
                    selectedBooking[0] = null;
                } else {
                    JOptionPane.showMessageDialog(frame, "❌ Cancellation failed.");
                }
            }
        });

        cancelPassengerButton.addActionListener(e -> {
            if (selectedBooking[0] == null) {
                JOptionPane.showMessageDialog(frame, "Please select a booking first.");
                return;
            }

            List<Passenger> passengers = selectedBooking[0].getPassengers();
            String[] names = passengers.stream()
                    .map(p -> p.getName() + " (Seat " + p.getSeatNumber() + ", " + p.getCoachType() + ")")
                    .toArray(String[]::new);

            JList<String> list = new JList<>(names);
            list.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
            JScrollPane scrollPane = new JScrollPane(list);
            scrollPane.setPreferredSize(new Dimension(400, 150));

            int result = JOptionPane.showConfirmDialog(frame, scrollPane, "Select Passenger(s) to Cancel", JOptionPane.OK_CANCEL_OPTION);

            if (result == JOptionPane.OK_OPTION) {
                List<String> selected = list.getSelectedValuesList();
                if (selected.isEmpty()) return;

                List<Integer> seatsToCancel = passengers.stream()
                        .filter(p -> selected.contains(p.getName() + " (Seat " + p.getSeatNumber() + ", " + p.getCoachType() + ")"))
                        .map(Passenger::getSeatNumber)
                        .collect(Collectors.toList());

                boolean cancelled = canceller.cancelPassengers(selectedBooking[0].getId(), seatsToCancel);
                if (cancelled) {
                    JOptionPane.showMessageDialog(frame, "✅ Selected passenger(s) cancelled.");
                    area.setText("");
                    selectedBooking[0] = null;
                } else {
                    JOptionPane.showMessageDialog(frame, "❌ Passenger cancellation failed.");
                }
            }
        });

        frame.setVisible(true);
    }
}
