package ui;

import javax.swing.*;
import java.awt.*;
import models.User;
import dao.BookingDAO;

public class DashBoardUI {
    private final User user;

    public DashBoardUI(User user) {
        this.user = user;
    }

    public void show() {
        JFrame frame = new JFrame("User Dashboard");
        frame.setSize(450, 450);
        frame.setLocationRelativeTo(null); // center on screen
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50)); // padding

        JLabel welcome = new JLabel("Welcome, " + user.getName());
        welcome.setFont(new Font("SansSerif", Font.BOLD, 16));
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton bookBtn = new JButton("🎟 Book Ticket");
        JButton viewBtn = new JButton("👁 View Tickets");
        JButton updateBtn = new JButton("✏️ Update Ticket");
        JButton cancelBtn = new JButton("❌ Cancel Ticket");
        JButton logoutBtn = new JButton("🚪 Logout");

        JButton[] allButtons = {bookBtn, viewBtn, updateBtn, cancelBtn, logoutBtn};

        // uniform style and spacing
        for (JButton btn : allButtons) {
            btn.setMaximumSize(new Dimension(250, 35));
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        panel.add(welcome);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(bookBtn);

        boolean hasBookings = BookingDAO.hasAnyBooking(user.getId());
        if (hasBookings) {
            panel.add(Box.createRigidArea(new Dimension(0, 10)));
            panel.add(viewBtn);
            panel.add(Box.createRigidArea(new Dimension(0, 10)));
            panel.add(updateBtn);
            panel.add(Box.createRigidArea(new Dimension(0, 10)));
            panel.add(cancelBtn);
        }

        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        panel.add(logoutBtn);

        // Action listeners
        bookBtn.addActionListener(e -> {
            frame.dispose();
            BookingUI.show(user);
        });

        viewBtn.addActionListener(e -> {
            frame.dispose();
            ViewTicketsUI.show(user);
        });

        updateBtn.addActionListener(e -> {
            frame.dispose();
            UpdateTicketUI.show(user);
        });

        cancelBtn.addActionListener(e -> {
            frame.dispose();
            CancelTicketUI.show(user);
        });

        logoutBtn.addActionListener(e -> {
            frame.dispose();
            new MainMenuUI().show();
        });

        frame.add(panel);
        frame.setVisible(true);
    }
}
