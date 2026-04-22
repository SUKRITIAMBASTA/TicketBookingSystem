package app;
import services.AuthService;
import services.MenuService;

public class Main {
    public static void main(String[] args) {
        AuthService authService = new AuthService();
        MenuService menuService = new MenuService();

        menuService.showStartupMenu(authService);

        System.out.println("Thank you for using the Railway Ticket Booking System.");
    }
}
