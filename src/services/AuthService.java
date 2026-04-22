package services;

import dao.UserDAO;
import models.User;

import java.util.UUID;
import java.sql.SQLException;
import java.util.Scanner;
import java.util.regex.Pattern;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();
    private final Scanner sc = new Scanner(System.in);
    private static final Pattern emailPattern = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");

    private boolean isValidEmail(String email) {
        return emailPattern.matcher(email).matches();
    }

    public User signup() {
        try {
            System.out.println("\n--- Signup ---");

            System.out.print("Enter name: ");
            String name = sc.nextLine().trim();

            System.out.print("Enter email: ");
            String email = sc.nextLine().trim().toLowerCase(); // case-insensitive login

            System.out.print("Enter password: ");
            String password = sc.nextLine().trim();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                System.out.println("❌ All fields are required.");
                return null;
            }

            if (!isValidEmail(email)) {
                System.out.println("❌ Invalid email format. Try again (e.g., user@example.com).");
                return null;
            }

            if (userDAO.isEmailTaken(email)) {
                System.out.println("⚠️ Email already registered. Please login.");
                return null;
            }

            String userId = UUID.randomUUID().toString();
            User user = new User(userId, name, email, password);
            userDAO.save(user);

            System.out.println("✅ Signup successful. Welcome, " + name + "!");
            return user;

        } catch (SQLException e) {
            System.out.println("❌ Signup failed due to DB error: " + e.getMessage());
            return null;
        }
    }

    public User login() {
        try {
            System.out.println("\n--- Login ---");

            System.out.print("Enter email: ");
            String email = sc.nextLine().trim().toLowerCase();

            System.out.print("Enter password: ");
            String password = sc.nextLine().trim();

            if (email.isEmpty() || password.isEmpty()) {
                System.out.println("❌ Both email and password are required.");
                return null;
            }

            if (!isValidEmail(email)) {
                System.out.println("❌ Invalid email format. Try again (e.g., user@example.com).");
                return null;
            }

            User user = userDAO.findByEmailAndPassword(email, password);

            if (user == null) {
                System.out.println("❌ Invalid email or password.");
            } else {
                System.out.println("✅ Welcome back, " + user.getName() + "!");
            }

            return user;

        } catch (SQLException e) {
            System.out.println("❌ Login failed due to DB error: " + e.getMessage());
            return null;
        }
    }
}
