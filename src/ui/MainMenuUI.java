package ui;
import javax.swing.*;
import java.awt.*;

public class MainMenuUI {
    public void show() {
        JFrame frame = new JFrame(" Ticket Booking System");
        frame.setSize(500, 400);
        frame.setLocationRelativeTo(null); // center screen
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Create main panel with vertical layout
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50)); // padding

        JLabel heading = new JLabel("Welcome to Railway Ticket System");
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton adminLoginBtn = new JButton("Admin Login");
        JButton signupBtn = new JButton("User Signup");
        JButton loginBtn = new JButton("User Login");
        JButton checkBtn = new JButton("Check Ticket Availability");
        JButton exitBtn = new JButton("Exit");

        
        for (JButton btn : new JButton[]{adminLoginBtn, signupBtn, loginBtn, checkBtn, exitBtn}) {
            btn.setMaximumSize(new Dimension(250, 35));
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
            panel.add(Box.createRigidArea(new Dimension(0, 10))); // spacing
            panel.add(btn);
        }

        // Add heading and buttons to panel
        panel.add(Box.createVerticalGlue());
        panel.add(heading);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Buttons already added in loop above
        panel.add(Box.createVerticalGlue());

        frame.add(panel);
        frame.setVisible(true);

        // === Button actions ===
        adminLoginBtn.addActionListener(e -> {
            frame.dispose();
            new AdminLoginUI().show();
        });

        signupBtn.addActionListener(e -> {
            frame.dispose();
            new SignupUI().show();
        });

        loginBtn.addActionListener(e -> {
            frame.dispose();
            new LoginUI().show();
        });

        checkBtn.addActionListener(e -> {
            frame.dispose();
            new CheckAvailabilityUI().show();
        });

        exitBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(frame, "Thank you for using our system!");
            System.exit(0);
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenuUI().show());
    }
}
