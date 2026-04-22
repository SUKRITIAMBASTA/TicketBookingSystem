package dao;

import models.Passenger;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PassengerDAO {

    // -------------------------------
    // SAVE all passengers for booking
    // -------------------------------
    public void savePassengers(Connection conn, int bookingId, List<Passenger> passengers) throws SQLException {
        String sql = "INSERT INTO passengers (booking_id, name, age, gender, coach_type, seat_number) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (Passenger p : passengers) {
                stmt.setInt(1, bookingId);
                stmt.setString(2, p.getName());
                stmt.setInt(3, p.getAge());
                stmt.setString(4, p.getGender());
                stmt.setString(5, p.getCoachType());
                stmt.setInt(6, p.getSeatNumber());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }
    
 // Overloaded method to save passengers without external connection
    public void savePassengers(int bookingId, List<Passenger> passengers) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            savePassengers(conn, bookingId, passengers);
        }
    }


    // -------------------------------
    // FIND passengers by booking ID
    // -------------------------------
    public List<Passenger> findByBookingId(Connection conn, int bookingId) throws SQLException {
        List<Passenger> list = new ArrayList<>();
        String sql = "SELECT name, age, gender, coach_type, seat_number FROM passengers WHERE booking_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bookingId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Passenger p = new Passenger(
                            rs.getString("name"),
                            rs.getInt("age"),
                            rs.getString("gender"),
                            rs.getString("coach_type"),
                            rs.getInt("seat_number")
                    );
                    list.add(p);
                }
            }
        }
        return list;
    }

    // Overloaded version if external connection is not passed
    public List<Passenger> findByBookingId(int bookingId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return findByBookingId(conn, bookingId);
        }
    }

    // -------------------------------
    // DELETE passengers by booking ID
    // -------------------------------
    public void deleteByBookingId(Connection conn, int bookingId) throws SQLException {
        String sql = "DELETE FROM passengers WHERE booking_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bookingId);
            stmt.executeUpdate();
        }
    }

    public void deleteByBookingId(int bookingId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            deleteByBookingId(conn, bookingId);
        }
    }
}

