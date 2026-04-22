package services;

import dao.BookingDAO;
import models.User;
import util.ConsoleInputHelper;

public class MenuService {

    private final BookingCreator bookingCreator = new BookingCreator();
    private final BookingViewer bookingViewer = new BookingViewer();
    private final BookingCanceller bookingCanceller = new BookingCanceller();
    private final BookingUpdater bookingUpdater = new BookingUpdater();
    private final JourneyService journeyService = new JourneyService();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final TicketPrinter ticketPrinter = new TicketPrinter();

    // ---------------------- STARTUP MENU ----------------------
    public void showStartupMenu(AuthService authService) {
        int choice;

        do {
            System.out.println("\n=== Welcome to Railway Ticket Booking System ===");
            System.out.println("1. Admin Login");
            System.out.println("2. User Signup");
            System.out.println("3. User Login");
            System.out.println("4. Check Ticket Availability");
            System.out.println("5. Exit");

            choice = ConsoleInputHelper.readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> handleAdminLogin();
                case 2 -> {
                    User user = authService.signup();
                    if (user != null) showUserMenu(user);
                }
                case 3 -> {
                    User user = authService.login();
                    if (user != null) showUserMenu(user);
                }
                case 4 -> journeyService.showAvailableSeats();
                case 5 -> System.out.println("👋 Exiting... Goodbye!");
                default -> System.out.println("❌ Invalid choice.");
            }

        } while (choice != 5);
    }

    // ---------------------- ADMIN LOGIN ----------------------
    private void handleAdminLogin() {
        String email = ConsoleInputHelper.readString("Enter Admin Email: ").toLowerCase().trim();
        String password = ConsoleInputHelper.readString("Enter Password: ");

        try {
            models.Admin admin = new dao.AdminDAO().findByEmailAndPassword(email, password);
            if (admin != null) {
                System.out.println("✅ Welcome Admin, " + admin.getName());
                new AdminService().showAdminMenu();
            } else {
                System.out.println("❌ Invalid admin credentials.");
            }
        } catch (Exception e) {
            System.out.println("❌ Admin login failed: " + e.getMessage());
        }
    }

    // ---------------------- USER MENU ----------------------
    public void showUserMenu(User user) {
        while (true) {
            boolean hasBooking = hasAnyBooking(user);

            if (!hasBooking) {
                // ---- First-time or no bookings ----
                System.out.println("\n--- Welcome, " + user.getName() + " ---");
                System.out.println("1. Book Ticket");
                System.out.println("2. Logout");
                int choice = ConsoleInputHelper.readInt("Choose: ");

                switch (choice) {
                    case 1 -> {
                        boolean booked = bookingCreator.bookTicket(user.getEmail(), user.getName());
                        if (booked) System.out.println("✅ Ticket booked successfully!");
                    }
                    case 2 -> {
                        System.out.println("🔒 Logging out...");
                        return;
                    }
                    default -> System.out.println("❌ Invalid choice.");
                }
            } else {
            	// ---- Full Menu (after booking) ----
            	System.out.println("\n--- Ticket Menu ---");
            	System.out.println("1. Book Another Ticket");
            	System.out.println("2. View All Tickets");
            	System.out.println("3. Print  Ticket"); 
            	System.out.println("4. Update Ticket");
            	System.out.println("5. Cancel Ticket");
            	System.out.println("6. Check Seat Availability");
            	System.out.println("7. Logout");

            	int choice = ConsoleInputHelper.readInt("Choose: ");

            	switch (choice) {
            	    case 1 -> bookingCreator.bookTicket(user.getEmail(), user.getName());
            	    case 2 -> showViewTicketSubMenu(user);
            	    case 3 -> ticketPrinter.printLastTicket(user.getEmail()); 
            	    case 4 -> bookingUpdater.updateBooking(user.getEmail());
            	    case 5 -> showCancelSubMenu(user);
            	    case 6 -> journeyService.showAvailableSeats();
            	    case 7 -> {
            	        System.out.println("🔒 Logging out...");
            	        return;
            	    }
            	    default -> System.out.println("❌ Invalid choice.");
            	}

                // Refresh booking check
                if (!hasAnyBooking(user)) {
                    System.out.println("⚠️ No active bookings left. Returning to basic menu.");
                }
            }
        }
    }

    // ---------------------- VIEW TICKET SUBMENU ----------------------
    private void showViewTicketSubMenu(User user) {
        int choice;

        do {
            System.out.println("\n--- View Tickets ---");
            System.out.println("1. View Upcoming Journeys");
            System.out.println("2. View Expired Tickets");
            System.out.println("3. Delete Expired Tickets");
            System.out.println("4. Back");

            choice = ConsoleInputHelper.readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> bookingViewer.viewUpcoming(user.getEmail().toLowerCase().trim());
                case 2 -> bookingViewer.viewExpired(user.getEmail().toLowerCase().trim());
                case 3 -> deleteExpiredTickets(user);
                case 4 -> System.out.println("⬅️ Returning...");
                default -> System.out.println("❌ Invalid choice.");
            }

        } while (choice != 4);
    }

    // ---------------------- CANCEL TICKET SUBMENU ----------------------
    private void showCancelSubMenu(User user) {
        int choice;

        do {
            System.out.println("\n--- Cancel Booking ---");
            System.out.println("1. Cancel Passenger-wise");
            System.out.println("2. Cancel Entire Ticket");
            System.out.println("3. Back");

            choice = ConsoleInputHelper.readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> bookingCanceller.cancelPassenger(user.getEmail());
                case 2 -> bookingCanceller.cancelBooking(user.getEmail());
                case 3 -> System.out.println("⬅️ Returning...");
                default -> System.out.println("❌ Invalid choice.");
            }

        } while (choice != 3);
    }

    // ---------------------- HELPERS ----------------------
    private boolean hasAnyBooking(User user) {
        try {
            return !bookingDAO.findByUser(user.getEmail().toLowerCase().trim()).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    private void deleteExpiredTickets(User user) {
        try {
            int deleted = bookingDAO.deleteExpiredBookings(user.getEmail().toLowerCase().trim());
            if (deleted > 0) {
                System.out.println("✅ Deleted " + deleted + " expired ticket(s).");
            } else {
                System.out.println("⚠️ No expired tickets found.");
            }
        } catch (Exception e) {
            System.out.println("❌ Failed to delete expired tickets: " + e.getMessage());
        }
    }
}
