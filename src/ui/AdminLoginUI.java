package ui;

import dao.AdminDAO;
import models.Admin;

import javax.swing.*;

public class AdminLoginUI {

    private final AdminDAO adminDAO = new AdminDAO();

    public void show() {
        JFrame frame = new JFrame("Admin Login");
        frame.setSize(350, 200);
        frame.setLayout(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel emailLabel = new JLabel("Admin Email:");
        emailLabel.setBounds(30, 30, 100, 25);
        frame.add(emailLabel);

        JTextField emailField = new JTextField();
        emailField.setBounds(130, 30, 160, 25);
        frame.add(emailField);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(30, 70, 100, 25);
        frame.add(passwordLabel);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setBounds(130, 70, 160, 25);
        frame.add(passwordField);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(130, 110, 80, 25);
        frame.add(loginBtn);

        loginBtn.addActionListener(e -> {
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();

            try {
                Admin admin = adminDAO.findByEmailAndPassword(email, password);
                if (admin != null) {
                    JOptionPane.showMessageDialog(frame, "✅ Welcome, " + admin.getName());
                    frame.dispose();
                    new AdminTrainUI().show(); // Open admin train management
                } else {
                    JOptionPane.showMessageDialog(frame, "❌ Invalid credentials.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "❌ Login error: " + ex.getMessage());
            }
        });

        frame.setVisible(true);
    }
}
