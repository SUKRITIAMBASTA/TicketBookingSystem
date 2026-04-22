package services;

import dao.BookingDAO;
import dao.TrainDAO;
import models.Booking;
import models.Passenger;
import models.Train;
import models.User;
import util.ConsoleInputHelper;
import util.TicketTextExporter;
import java.time.format.DateTimeFormatter;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;




public class BookingCreator {

    private final TrainDAO trainDAO = new TrainDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
   // private final Scanner sc = new Scanner(System.in);
    
    

        public static boolean bookFromGUI(User user, Train train, String journeyDate, List<Passenger> passengers) {
            try {
                BookingDAO bookingDAO = new BookingDAO();
                TrainDAO trainDAO = new TrainDAO();

                Map<String, Integer> seatCounters = new HashMap<>();
                for (Passenger p : passengers) {
                    if (!trainDAO.isSeatAvailable(train.getId(), p.getCoachType(), LocalDate.parse(journeyDate))) {
                        return false;
                    }
                    int seatNumber = seatCounters.getOrDefault(p.getCoachType(),
                            trainDAO.getNextSeatNumber(train.getId(), p.getCoachType(), LocalDate.parse(journeyDate)));
                    p.setSeatNumber(seatNumber);
                    seatCounters.put(p.getCoachType(), seatNumber + 1);
                }

                Booking booking = new Booking(
                    0,
                    user.getEmail(),
                    user.getName(),
                    train.getId(),
                    train.getName(),
                    train.getSource(),
                    train.getDestination(),
                    "MIXED",
                    LocalDate.now(),
                    LocalTime.now(),
                    LocalDate.parse(journeyDate),
                    LocalTime.parse(train.getDepartureTime()),
                    passengers
                );

                int bookingId = bookingDAO.save(booking);
                if (bookingId <= 0) return false;

                for (Map.Entry<String, Integer> entry : seatCounters.entrySet()) {
                    trainDAO.decrementSeats(train.getId(), entry.getKey(), entry.getValue(), LocalDate.parse(journeyDate));
                }

                return true;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }

    public boolean bookTicket(String userEmail, String userName) {
        try {
            String source = ConsoleInputHelper.readString("From (city): ");
            String destination = ConsoleInputHelper.readString("To (city): ");
            LocalDate journeyDate = ConsoleInputHelper.readDate("Enter journey date");

            if (journeyDate.isBefore(LocalDate.now())) {
                System.out.println("❌ Cannot book tickets for past dates.");
                return false;
            }

            List<Train> trains = trainDAO.findByRoute(source, destination);
            if (trains.isEmpty()) {
                System.out.println("⚠️ No trains available for this route.");
                return false;
            }

            System.out.println("\n--- Available Trains ---");
            for (Train t : trains) {
                System.out.printf("ID: %d | %s | AC: %d, General: %d | Departure: %s | Arrival: %s%n",
                        t.getId(), t.getName(),
                        trainDAO.getAvailableSeats(t.getId(), "AC", journeyDate),
                        trainDAO.getAvailableSeats(t.getId(), "GENERAL", journeyDate),
                        t.getDepartureTime(), t.getArrivalTime());
            }

            int trainId = ConsoleInputHelper.readInt("Enter Train ID to book: ");
            Train selectedTrain = trainDAO.findById(trainId);
            if (selectedTrain == null) {
                System.out.println("❌ Invalid Train ID.");
                return false;
            }

            int count = ConsoleInputHelper.readInt("Enter number of passengers (max 6): ");
            if (count <= 0 || count > 6) {
                System.out.println("❌ Invalid count. Must be between 1 and 6.");
                return false;
            }

            List<Passenger> passengers = new ArrayList<>();
            Map<String, Integer> seatCounters = new HashMap<>(); // AC and GENERAL

            for (int i = 1; i <= count; i++) {
                System.out.println("\nPassenger " + i + ":");
                String name = ConsoleInputHelper.readString("Name: ");
                int age = ConsoleInputHelper.readInt("Age: ");
                String gender = ConsoleInputHelper.readChoice("Gender (M/F/O): ", "M", "F", "O");
                String coachType = ConsoleInputHelper.readChoice("Coach (AC/General): ", "AC", "General").toUpperCase();

                if (!trainDAO.isSeatAvailable(trainId, coachType, journeyDate)) {
                    System.out.println("❌ No seats available in " + coachType + " coach.");
                    continue;
                }

                int seatNumber;
                if (seatCounters.containsKey(coachType)) {
                    seatNumber = seatCounters.get(coachType);
                    seatCounters.put(coachType, seatNumber + 1);
                } else {
                    seatNumber = trainDAO.getNextSeatNumber(trainId, coachType, journeyDate);
                    seatCounters.put(coachType, seatNumber + 1);
                }

                passengers.add(new Passenger(name, age, gender, coachType, seatNumber));
            }

            if (passengers.isEmpty()) {
                System.out.println("❌ No passengers added. Booking cancelled.");
                return false;
            }

            LocalDate bookingDate = LocalDate.now();
            LocalTime bookingTime = LocalTime.now();

            Booking booking = new Booking(
                    0,
                    userEmail,
                    userName,
                    trainId,
                    selectedTrain.getName(),
                    selectedTrain.getSource(),
                    selectedTrain.getDestination(),
                    "MIXED", // since coachType varies
                    bookingDate,
                    bookingTime,
                    journeyDate,
                    LocalTime.parse(selectedTrain.getDepartureTime()),
                    passengers
            );

            int bookingId = bookingDAO.save(booking);

            if (bookingId > 0) {
                // Set ticket ID and passengers before exporting
               

                // ✅ Try opening file in Notepad (for Windows)
//                try {
//                    String os = System.getProperty("os.name").toLowerCase();
//                    if (os.contains("win")) {
//                        Runtime.getRuntime().exec("notepad Ticket_" + bookingId + ".txt");
//                    } else if (os.contains("mac")) {
//                        Runtime.getRuntime().exec("open Ticket_" + bookingId + ".txt");
//                    } else {
//                        Runtime.getRuntime().exec("xdg-open Ticket_" + bookingId + ".txt");
//                    }
//                } catch (Exception ex) {
//                    System.out.println("⚠️ Couldn't open file automatically.");
//                }

                // Decrement seat counts for each coach type used
                for (Map.Entry<String, Integer> entry : seatCounters.entrySet()) {
                    trainDAO.decrementSeats(trainId, entry.getKey(), entry.getValue(), journeyDate);
                }

                // ✅ Show ticket on console as usual
                System.out.println("\n✅ Booking Successful!");
                System.out.println("\n==================  🎫 TRAIN TICKET  ==================");
                System.out.printf("Ticket ID      : %d%n", bookingId);
                System.out.println("--------------------------------------------------------");
                System.out.printf("Train          : %s (ID: %d)%n", selectedTrain.getName(), trainId);
                System.out.printf("Route          : %s ➝ %s%n", selectedTrain.getSource(), selectedTrain.getDestination());
                System.out.printf("Departure      : %s\tArrival: %s%n", selectedTrain.getDepartureTime(), selectedTrain.getArrivalTime());
                System.out.printf("Journey Date   : %s%n", journeyDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                System.out.printf("Booking Date   : %s at %s%n",
                        bookingDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")),
                        bookingTime.format(DateTimeFormatter.ofPattern("HH:mm")));
                System.out.println("--------------------------------------------------------");
                System.out.println("🧍 Passenger Details:");
                System.out.printf("%-5s %-15s %-5s %-8s %-10s %-10s%n", "No.", "Name", "Age", "Gender", "Coach", "Seat No");
                System.out.println("--------------------------------------------------------");

                int i = 1;
                for (Passenger p : passengers) {
                    System.out.printf("%-5d %-15s %-5d %-8s %-10s %-10d%n",
                            i++, p.getName(), p.getAge(), p.getGender(), p.getCoachType(), p.getSeatNumber());
                }

                System.out.println("========================================================\n");

                return true;
            } else {
                System.out.println("❌ Booking failed. Please try again.");
                return false;
            }
            

        } catch (Exception e) {
            System.out.println("❌ Error booking ticket: " + e.getMessage());
            return false;
        }
    }

}

