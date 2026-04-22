package ui;

import javax.swing.*;
import java.sql.SQLException;
import dao.UserDAO;
import models.User;
import ui.*;

public class LoginUI {
    public void show() {
        JFrame frame = new JFrame("User Login");
        frame.setSize(350, 220);
        frame.setLayout(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(30, 30, 80, 25);
        frame.add(emailLabel);

        JTextField emailField = new JTextField();
        emailField.setBounds(120, 30, 180, 25);
        frame.add(emailField);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(30, 70, 80, 25);
        frame.add(passwordLabel);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setBounds(120, 70, 180, 25);
        frame.add(passwordField);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(120, 120, 100, 30);
        frame.add(loginBtn);

        loginBtn.addActionListener(e -> {
            String email = emailField.getText().trim();
            String pass = new String(passwordField.getPassword());

            if (email.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please fill all fields.");
                return;
            }

            try {
                UserDAO userDAO = new UserDAO();
                User user = userDAO.findByEmailAndPassword(email, pass);

                if (user != null) {
                    JOptionPane.showMessageDialog(frame, "Login successful!");
                    frame.dispose();
                    new DashBoardUI(user).show(); 
                } else {
                    JOptionPane.showMessageDialog(frame, "Invalid email or password.");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(frame, "Error during login. Try again.");
            }
        });

        frame.setVisible(true);
    }
}
