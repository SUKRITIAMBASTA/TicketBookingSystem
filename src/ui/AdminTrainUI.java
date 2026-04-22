package ui;

import dao.BookingDAO;
import dao.TrainDAO;
import models.Train;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AdminTrainUI {

    private final TrainDAO trainDAO = new TrainDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    public void show() {
        JFrame frame = new JFrame("Admin Train Management");
        frame.setSize(700, 500);
        frame.setLayout(new BorderLayout());
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTextArea displayArea = new JTextArea();
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        displayArea.setEditable(false);

        JButton btnView = new JButton("📋 View All Trains");
        JButton btnAdd = new JButton("➕ Add Train");
        JButton btnUpdate = new JButton("✏️ Update Train");
        JButton btnDelete = new JButton("❌ Delete Train");

        JPanel topPanel = new JPanel();
        topPanel.add(btnView);
        topPanel.add(btnAdd);
        topPanel.add(btnUpdate);
        topPanel.add(btnDelete);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(new JScrollPane(displayArea), BorderLayout.CENTER);

        // === Button Actions ===
        btnView.addActionListener(e -> viewAllTrains(displayArea));

        btnAdd.addActionListener(e -> {
            try {
                Train t = readTrainInput(null);
                if (t != null) {
                    trainDAO.save(t);
                    JOptionPane.showMessageDialog(frame, "✅ Train added.");
                    viewAllTrains(displayArea);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "❌ Failed to add train: " + ex.getMessage());
            }
        });

        btnUpdate.addActionListener(e -> {
            try {
                String idStr = JOptionPane.showInputDialog(frame, "Enter Train ID to update:");
                if (idStr == null || idStr.isBlank()) return;
                int id = Integer.parseInt(idStr.trim());

                Train existing = trainDAO.findById(id);
                if (existing == null) {
                    JOptionPane.showMessageDialog(frame, "❌ Train not found.");
                    return;
                }

                Train updated = readTrainInput(existing);
                if (updated != null) {
                    updated.setId(id);
                    trainDAO.update(updated);
                    JOptionPane.showMessageDialog(frame, "✅ Train updated.");
                    viewAllTrains(displayArea);
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "❌ Failed to update train: " + ex.getMessage());
            }
        });

        btnDelete.addActionListener(e -> {
            try {
                String idStr = JOptionPane.showInputDialog(frame, "Enter Train ID to delete:");
                if (idStr == null || idStr.isBlank()) return;
                int id = Integer.parseInt(idStr.trim());

                Train train = trainDAO.findById(id);
                if (train == null) {
                    JOptionPane.showMessageDialog(frame, "❌ Train not found.");
                    return;
                }

                // Booking check
                if (bookingDAO.hasFutureBookings(id)) {
                    JOptionPane.showMessageDialog(frame, "⚠️ Cannot delete. Future bookings exist.");
                    return;
                }

                // Confirm delete
                StringBuilder details = new StringBuilder();
                details.append("ID: ").append(train.getId())
                        .append("\nName: ").append(train.getName())
                        .append("\nFrom: ").append(train.getSource()).append(" ➝ ").append(train.getDestination())
                        .append("\nDeparture: ").append(train.getDepartureTime())
                        .append("\nArrival: ").append(train.getArrivalTime())
                        .append("\nAC Seats: ").append(train.getAcSeats())
                        .append("\nGeneral Seats: ").append(train.getGeneralSeats());

                int confirm = JOptionPane.showConfirmDialog(frame,
                        "Are you sure you want to delete this train?\n\n" + details,
                        "Confirm Deletion", JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    trainDAO.deleteById(id);
                    JOptionPane.showMessageDialog(frame, "✅ Train deleted.");
                    viewAllTrains(displayArea);
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "❌ Failed to delete train: " + ex.getMessage());
            }
        });

        frame.setVisible(true);
    }

    private void viewAllTrains(JTextArea displayArea) {
        try {
            List<Train> trains = trainDAO.findAll();
            if (trains.isEmpty()) {
                displayArea.setText("❌ No trains found.");
                return;
            }

            StringBuilder sb = new StringBuilder("ID | Name       | From ➝ To      | Dep - Arr     | AC | General\n");
            sb.append("---------------------------------------------------------------\n");
            for (Train t : trains) {
                sb.append(String.format("%2d | %-10s | %-6s ➝ %-6s | %5s - %-5s | %2d | %3d\n",
                        t.getId(), t.getName(), t.getSource(), t.getDestination(),
                        t.getDepartureTime(), t.getArrivalTime(), t.getAcSeats(), t.getGeneralSeats()));
            }
            displayArea.setText(sb.toString());

        } catch (Exception e) {
            displayArea.setText("❌ Error loading trains: " + e.getMessage());
        }
    }

    private Train readTrainInput(Train existing) {
        String name = JOptionPane.showInputDialog("Train Name:", existing == null ? "" : existing.getName());
        if (name == null || name.isBlank()) return null;

        String from = JOptionPane.showInputDialog("From (City):", existing == null ? "" : existing.getSource());
        if (from == null || from.isBlank()) return null;

        String to = JOptionPane.showInputDialog("To (City):", existing == null ? "" : existing.getDestination());
        if (to == null || to.isBlank()) return null;

        String dep = JOptionPane.showInputDialog("Departure Time (HH:mm):", existing == null ? "" : existing.getDepartureTime());
        if (dep == null || dep.isBlank()) return null;

        String arr = JOptionPane.showInputDialog("Arrival Time (HH:mm):", existing == null ? "" : existing.getArrivalTime());
        if (arr == null || arr.isBlank()) return null;

        String acStr = JOptionPane.showInputDialog("AC Seats:", existing == null ? "30" : String.valueOf(existing.getAcSeats()));
        String genStr = JOptionPane.showInputDialog("General Seats:", existing == null ? "70" : String.valueOf(existing.getGeneralSeats()));

        try {
            int ac = Integer.parseInt(acStr.trim());
            int gen = Integer.parseInt(genStr.trim());

            return new Train(0, name.trim(), from.trim(), to.trim(), dep.trim(), arr.trim(), ac, gen);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid seat numbers.");
            return null;
        }
    }
}
