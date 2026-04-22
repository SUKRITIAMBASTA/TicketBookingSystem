package dao;

import models.Train;
import util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TrainDAO {

    // -----------------------------------------------
    // ============== Public Query Methods ============
    // -----------------------------------------------

    public Train findById(int id) throws SQLException {
        String sql = "SELECT * FROM trains WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapResultSetToTrain(rs);
            }
        }
        return null;
    }

    public List<Train> findByName(String name) throws SQLException {
        List<Train> trains = new ArrayList<>();
        String sql = "SELECT * FROM trains WHERE name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                trains.add(mapResultSetToTrain(rs));
            }
        }
        return trains;
    }

    public List<Train> findAll() throws SQLException {
        List<Train> trains = new ArrayList<>();
        String sql = "SELECT * FROM trains";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                trains.add(mapResultSetToTrain(rs));
            }
        }
        return trains;
    }

    public List<Train> findByRoute(String source, String destination) throws SQLException {
        List<Train> trains = new ArrayList<>();
        String sql = "SELECT * FROM trains WHERE source = ? AND destination = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, source);
            ps.setString(2, destination);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                trains.add(mapResultSetToTrain(rs));
            }
        }
        return trains;
    }

    // -----------------------------------------------
    // ============== Seat Availability ==============
    // -----------------------------------------------

    public boolean isSeatAvailable(int trainId, String coachType, LocalDate journeyDate) throws SQLException {
        return isSeatAvailable(trainId, coachType, journeyDate, 1);
    }

    public boolean isSeatAvailable(int trainId, String coachType, LocalDate journeyDate, int requiredSeats) throws SQLException {
        int totalSeats = getTotalSeats(trainId, coachType);
        int bookedSeats = getBookedSeatsForDate(trainId, coachType, journeyDate);
        return (totalSeats - bookedSeats) >= requiredSeats;
    }

    public int getTotalSeats(int trainId, String coachType) throws SQLException {
        String column = coachType.equalsIgnoreCase("AC") ? "ac_seats" : "general_seats";
        String sql = "SELECT " + column + " FROM trains WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, trainId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public int getBookedSeatsForDate(int trainId, String coachType, LocalDate journeyDate) throws SQLException {
        String sql = """
                SELECT COUNT(*) FROM passengers p
                JOIN bookings b ON p.booking_id = b.id
                WHERE b.train_id = ? AND p.coach_type = ? AND b.journey_date = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, trainId);
            ps.setString(2, coachType);
            ps.setDate(3, Date.valueOf(journeyDate));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public int getAvailableSeats(int trainId, String coachType, LocalDate journeyDate) throws SQLException {
        int total = getTotalSeats(trainId, coachType);
        int booked = getBookedSeatsForDate(trainId, coachType, journeyDate);
        return total - booked;
    }

    public int getNextSeatNumber(int trainId, String coachType, LocalDate journeyDate) throws SQLException {
        String sql = """
                SELECT MAX(seat_number) FROM passengers p
                JOIN bookings b ON p.booking_id = b.id
                WHERE b.train_id = ? AND b.journey_date = ? AND p.coach_type = ?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, trainId);
            ps.setDate(2, Date.valueOf(journeyDate));
            ps.setString(3, coachType);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int max = rs.getInt(1);
                return rs.wasNull() ? 1 : max + 1;
            }
        }
        return 1;
    }

    // -----------------------------------------------
    // ============== Admin Operations ===============
    // -----------------------------------------------

    public void save(Train train) throws SQLException {
        String sql = """
                INSERT INTO trains (name, source, destination, departure_time, arrival_time, ac_seats, general_seats)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, train.getName());
            ps.setString(2, train.getSource());
            ps.setString(3, train.getDestination());
            ps.setString(4, train.getDepartureTime());
            ps.setString(5, train.getArrivalTime());
            ps.setInt(6, train.getAcSeats());
            ps.setInt(7, train.getGeneralSeats());
            ps.executeUpdate();
        }
    }

    public void update(Train train) throws SQLException {
        String sql = """
                UPDATE trains
                SET name=?, source=?, destination=?, departure_time=?, arrival_time=?, ac_seats=?, general_seats=?
                WHERE id=?
                """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, train.getName());
            ps.setString(2, train.getSource());
            ps.setString(3, train.getDestination());
            ps.setString(4, train.getDepartureTime());
            ps.setString(5, train.getArrivalTime());
            ps.setInt(6, train.getAcSeats());
            ps.setInt(7, train.getGeneralSeats());
            ps.setInt(8, train.getId());
            ps.executeUpdate();
        }
    }

    public void deleteById(int id) throws SQLException {
        String sql = "DELETE FROM trains WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void deleteByNameWithConfirmation(String name) throws SQLException {
        List<Train> matchingTrains = findByName(name);

        if (matchingTrains.isEmpty()) {
            System.out.println("❌ No train found with name: " + name);
            return;
        }

        if (matchingTrains.size() == 1) {
            int id = matchingTrains.get(0).getId();
            deleteById(id);
            System.out.println("✅ Train '" + name + "' deleted (ID: " + id + ").");
        } else {
            System.out.println("⚠️ Multiple trains found with name '" + name + "':");
            for (Train t : matchingTrains) {
                System.out.printf("ID: %d | %s → %s | Dep: %s | Arr: %s%n",
                        t.getId(), t.getSource(), t.getDestination(), t.getDepartureTime(), t.getArrivalTime());
            }

            Scanner sc = new Scanner(System.in);
            System.out.print("Enter Train ID to delete: ");
            int idToDelete = Integer.parseInt(sc.nextLine());

            boolean idExists = matchingTrains.stream().anyMatch(t -> t.getId() == idToDelete);
            if (!idExists) {
                System.out.println("❌ Invalid Train ID. Aborting deletion.");
                return;
            }

            deleteById(idToDelete);
            System.out.println("✅ Train deleted with ID: " + idToDelete);
        }
    }

    
 // Stubbed methods for compatibility (not modifying DB directly)
    public boolean decrementSeats(int trainId, String coachType, int count, LocalDate journeyDate) throws SQLException {
        return isSeatAvailable(trainId, coachType, journeyDate, count);
    }

    
    // -----------------------------------------------
    // ============== Internal Mapping ===============
    // -----------------------------------------------

    private Train mapResultSetToTrain(ResultSet rs) throws SQLException {
        return new Train(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("source"),
                rs.getString("destination"),
                rs.getString("departure_time"),
                rs.getString("arrival_time"),
                rs.getInt("ac_seats"),
                rs.getInt("general_seats")
        );
    }
}
