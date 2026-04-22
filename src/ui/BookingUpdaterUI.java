package ui;

import dao.BookingDAO;
import dao.TrainDAO;
import models.Booking;
import models.Passenger;
import models.Train;
import models.User;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class BookingUpdaterUI {

    private static final BookingDAO bookingDAO = new BookingDAO();
    private static final TrainDAO trainDAO = new TrainDAO();

    public static void show(User user) {
        JFrame frame = new JFrame("Update Ticket");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(650, 500);
        frame.setLayout(new BorderLayout());

        JTextArea area = new JTextArea();
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setEditable(false);

        JButton loadBtn = new JButton("Load Bookings");
        JButton updateJourneyBtn = new JButton("Change Journey Date");
        JButton updateCoachBtn = new JButton("Change Coach Type");

        JPanel topPanel = new JPanel();
        topPanel.add(loadBtn);
        topPanel.add(updateJourneyBtn);
        topPanel.add(updateCoachBtn);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(new JScrollPane(area), BorderLayout.CENTER);

        final Booking[] selectedBooking = {null};

        loadBtn.addActionListener(e -> {
            try {
                List<Booking> bookings = bookingDAO.findUpcomingByUser(user.getEmail(), LocalDate.now());
                if (bookings.isEmpty()) {
                    area.setText("No upcoming bookings.");
                    return;
                }

                String[] items = bookings.stream()
                        .map(b -> "Ticket ID: " + b.getId() + " | Train: " + b.getTrainName() + " | Journey: " + b.getJourneyDate())
                        .toArray(String[]::new);

                String selected = (String) JOptionPane.showInputDialog(
                        frame, "Select a Booking", "Choose", JOptionPane.PLAIN_MESSAGE,
                        null, items, items[0]);

                if (selected == null) return;

                int bookingId = Integer.parseInt(selected.split(":")[1].trim().split(" ")[0]);
                selectedBooking[0] = bookingDAO.findById(bookingId);
                if (selectedBooking[0] == null) {
                    area.setText("Could not load booking.");
                    return;
                }

                StringBuilder sb = new StringBuilder();
                sb.append("Booking ID: ").append(selectedBooking[0].getId()).append("\n");
                sb.append("Train: ").append(selectedBooking[0].getTrainName()).append("\n");
                sb.append("Journey Date: ").append(selectedBooking[0].getJourneyDate()).append("\n\n");
                sb.append(String.format("%-4s %-15s %-5s %-7s %-10s %-6s%n", "No.", "Name", "Age", "Gender", "Coach", "Seat"));
                int i = 1;
                for (Passenger p : selectedBooking[0].getPassengers()) {
                    sb.append(String.format("%-4d %-15s %-5d %-7s %-10s %-6d%n",
                            i++, p.getName(), p.getAge(), p.getGender(), p.getCoachType(), p.getSeatNumber()));
                }

                area.setText(sb.toString());

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error loading bookings: " + ex.getMessage());
            }
        });

        updateJourneyBtn.addActionListener(e -> {
            if (selectedBooking[0] == null) {
                JOptionPane.showMessageDialog(frame, "Please load a booking first.");
                return;
            }

            String newDateStr = JOptionPane.showInputDialog(frame, "Enter new Journey Date (yyyy-mm-dd):");
            if (newDateStr == null || newDateStr.isBlank()) return;

            try {
                LocalDate newDate = LocalDate.parse(newDateStr);
                if (!newDate.isAfter(LocalDate.now())) {
                    JOptionPane.showMessageDialog(frame, "Date must be in future.");
                    return;
                }

                // Check seats in all coach types used
                boolean allAvailable = true;
                for (Passenger p : selectedBooking[0].getPassengers()) {
                    if (!trainDAO.isSeatAvailable(selectedBooking[0].getTrainId(), p.getCoachType(), newDate)) {
                        allAvailable = false;
                        break;
                    }
                }

                if (!allAvailable) {
                    JOptionPane.showMessageDialog(frame, "Not enough seats available for all passengers.");
                    return;
                }

                boolean updated = bookingDAO.updateJourneyDate(selectedBooking[0].getId(), newDate);
                if (updated) {
                    JOptionPane.showMessageDialog(frame, "✅ Journey date updated.");
                    selectedBooking[0].setJourneyDate(newDate);
                    loadBtn.doClick(); // refresh
                } else {
                    JOptionPane.showMessageDialog(frame, "❌ Failed to update journey date.");
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Invalid date format or error.");
            }
        });

        updateCoachBtn.addActionListener(e -> {
            if (selectedBooking[0] == null) {
                JOptionPane.showMessageDialog(frame, "Please load a booking first.");
                return;
            }

            List<Passenger> passengers = selectedBooking[0].getPassengers();
            String[] options = passengers.stream()
                    .map(p -> p.getName() + " (Seat " + p.getSeatNumber() + " - " + p.getCoachType() + ")")
                    .toArray(String[]::new);

            String selected = (String) JOptionPane.showInputDialog(
                    frame, "Select passenger to change coach:", "Coach Update",
                    JOptionPane.PLAIN_MESSAGE, null, options, options[0]);

            if (selected == null) return;

            Passenger target = passengers.get(
                    java.util.Arrays.asList(options).indexOf(selected)
            );

            String newCoach = JOptionPane.showInputDialog(frame, "Enter new coach (AC/General):");
            if (newCoach == null || newCoach.isBlank()) return;
            newCoach = newCoach.trim().toUpperCase();

            try {
                if (!newCoach.equals("AC") && !newCoach.equals("GENERAL")) {
                    JOptionPane.showMessageDialog(frame, "Invalid coach type.");
                    return;
                }

                if (target.getCoachType().equalsIgnoreCase(newCoach)) {
                    JOptionPane.showMessageDialog(frame, "Passenger is already in " + newCoach + ".");
                    return;
                }

                boolean available = trainDAO.isSeatAvailable(
                        selectedBooking[0].getTrainId(), newCoach, selectedBooking[0].getJourneyDate()
                );

                if (!available) {
                    JOptionPane.showMessageDialog(frame, "❌ No seats available in " + newCoach + ".");
                    return;
                }

                boolean updated = bookingDAO.updatePassengerCoach(
                        selectedBooking[0].getId(),
                        target.getSeatNumber(),
                        newCoach
                );

                if (updated) {
                    JOptionPane.showMessageDialog(frame, "✅ Coach updated for passenger.");
                    loadBtn.doClick(); // refresh
                } else {
                    JOptionPane.showMessageDialog(frame, "❌ Failed to update coach.");
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error during update: " + ex.getMessage());
            }
        });

        frame.setVisible(true);
    }
}
