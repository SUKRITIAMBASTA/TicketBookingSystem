package ui;

import java.sql.SQLException;

import javax.swing.*;
import dao.UserDAO;
import models.User;

public class SignupUI {
    public void show() {
        JFrame frame = new JFrame("User Signup");
        frame.setSize(350, 250);
        frame.setLayout(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(30, 30, 80, 25);
        frame.add(nameLabel);

        JTextField nameField = new JTextField();
        nameField.setBounds(120, 30, 180, 25);
        frame.add(nameField);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(30, 70, 80, 25);
        frame.add(emailLabel);

        JTextField emailField = new JTextField();
        emailField.setBounds(120, 70, 180, 25);
        frame.add(emailField);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(30, 110, 80, 25);
        frame.add(passwordLabel);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setBounds(120, 110, 180, 25);
        frame.add(passwordField);

        JButton signupBtn = new JButton("Signup");
        signupBtn.setBounds(120, 150, 100, 30);
        frame.add(signupBtn);

        signupBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String pass = new String(passwordField.getPassword());

            if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "All fields are required.");
                return;
            }

            User user = new User(null, name, email, pass);

            try {
                UserDAO userDAO = new UserDAO();
                user.setId(java.util.UUID.randomUUID().toString()); // Auto ID
                userDAO.save(user);
                JOptionPane.showMessageDialog(frame, "Signup successful!");
                frame.dispose();
                new LoginUI().show();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame, "Signup failed. Try again.");
            }
        });

        frame.setVisible(true);
    }
}
