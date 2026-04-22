package ui;

import dao.TrainDAO;
import models.Passenger;
import models.Train;
import models.User;
import services.BookingCreator;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookingUI {

    public static void show(User user) {
        JFrame frame = new JFrame("🚆 Book Ticket");
        frame.setSize(600, 450);
        frame.setLocationRelativeTo(null); // center
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // ==== TOP PANEL ====
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 10, 40));

        JTextField sourceField = new JTextField();
        JTextField destinationField = new JTextField();
        JTextField dateField = new JTextField("2025-08-01");

        inputPanel.add(makeLabeledField("From:", sourceField));
        inputPanel.add(makeLabeledField("To:", destinationField));
        inputPanel.add(makeLabeledField("Journey Date (YYYY-MM-DD):", dateField));

        JButton searchButton = new JButton("🔍 Search Trains");
        searchButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        inputPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        inputPanel.add(searchButton);

        // ==== RESULT AREA ====
        JTextArea resultArea = new JTextArea();
        resultArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        resultArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(resultArea);

        frame.setLayout(new BorderLayout());
        frame.add(inputPanel, BorderLayout.NORTH);
        frame.add(scrollPane, BorderLayout.CENTER);

        // ==== SEARCH BUTTON LOGIC ====
        searchButton.addActionListener(e -> {
            String source = sourceField.getText().trim();
            String dest = destinationField.getText().trim();
            String journeyDate = dateField.getText().trim();

            if (source.isEmpty() || dest.isEmpty() || journeyDate.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please fill all fields.");
                return;
            }

            try {
                LocalDate.parse(journeyDate); // validate date
                TrainDAO trainDAO = new TrainDAO();
                List<Train> trains = trainDAO.findByRoute(source, dest);

                if (trains.isEmpty()) {
                    resultArea.setText("❌ No trains available for this route.");
                    return;
                }

                String[] trainChoices = trains.stream().map(t -> {
                    try {
                        return "ID: " + t.getId() + " | " + t.getName() +
                                " | AC: " + trainDAO.getAvailableSeats(t.getId(), "AC", LocalDate.parse(journeyDate)) +
                                ", General: " + trainDAO.getAvailableSeats(t.getId(), "GENERAL", LocalDate.parse(journeyDate));
                    } catch (Exception ex) {
                        return "ID: " + t.getId() + " | " + t.getName() + " | ⚠️ Error fetching seats";
                    }
                }).toArray(String[]::new);

                String selectedTrainStr = (String) JOptionPane.showInputDialog(
                        frame,
                        "Select a Train:",
                        "Train Selection",
                        JOptionPane.PLAIN_MESSAGE,
                        null,
                        trainChoices,
                        trainChoices[0]
                );

                if (selectedTrainStr == null) return;

                int selectedTrainId = Integer.parseInt(selectedTrainStr.split(" ")[1]);
                Train selectedTrain = trainDAO.findById(selectedTrainId);

                String countStr = JOptionPane.showInputDialog("Enter number of passengers (1-6):");
                int count = Integer.parseInt(countStr);
                if (count < 1 || count > 6) throw new IllegalArgumentException("Invalid passenger count");

                List<Passenger> passengers = new ArrayList<>();
                for (int i = 1; i <= count; i++) {
                    String name = JOptionPane.showInputDialog("Passenger " + i + " Name:");
                    String ageStr = JOptionPane.showInputDialog("Passenger " + i + " Age:");
                    String[] genders = {"M", "F", "O"};
                    String gender = (String) JOptionPane.showInputDialog(null, "Gender:", "Gender", JOptionPane.PLAIN_MESSAGE, null, genders, "M");
                    String[] coachTypes = {"AC", "General"};
                    String coach = (String) JOptionPane.showInputDialog(null, "Coach Type:", "Coach", JOptionPane.PLAIN_MESSAGE, null, coachTypes, "AC");

                    passengers.add(new Passenger(name, Integer.parseInt(ageStr), gender, coach.toUpperCase(), 0));
                }

                boolean booked = BookingCreator.bookFromGUI(user, selectedTrain, journeyDate, passengers);
                JOptionPane.showMessageDialog(frame, booked ? "✅ Ticket booked successfully!" : "❌ Booking failed.");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "❌ Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        frame.setVisible(true);
    }

    private static JPanel makeLabeledField(String labelText, JTextField field) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        JLabel label = new JLabel(labelText);
        panel.add(label, BorderLayout.WEST);
        panel.add(field, BorderLayout.CENTER);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        return panel;
    }
}
