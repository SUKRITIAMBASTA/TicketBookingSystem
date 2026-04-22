package dao;

import models.*;
import util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    private final PassengerDAO passengerDAO = new PassengerDAO();

    // --------------------------------------------------
    // CREATE
    // --------------------------------------------------
    public int save(Booking booking) throws SQLException {
        final String sql =
                "INSERT INTO bookings (" +
                        "user_email, user_name, train_id, train_name, source, destination, " +
                        "booking_date, booking_time, journey_date, journey_time" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            conn.setAutoCommit(false);

            ps.setString(1, booking.getUserEmail().trim().toLowerCase());
            ps.setString(2, booking.getUserName());
            ps.setInt(3, booking.getTrainId());
            ps.setString(4, booking.getTrainName());
            ps.setString(5, booking.getSource());
            ps.setString(6, booking.getDestination());
            ps.setDate(7, Date.valueOf(booking.getBookingDate()));
            ps.setTime(8, Time.valueOf(booking.getBookingTime()));
            ps.setDate(9, Date.valueOf(booking.getJourneyDate()));
            ps.setTime(10, Time.valueOf(booking.getJourneyTime()));

            int affected = ps.executeUpdate();
            if (affected == 0) {
                conn.rollback();
                return -1;
            }

            int bookingId;
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) {
                    conn.rollback();
                    return -1;
                }
                bookingId = rs.getInt(1);
            }

            // Save passengers
            passengerDAO.savePassengers(conn, bookingId, booking.getPassengers());

            conn.commit();
            return bookingId;
        }
    }

    // --------------------------------------------------
    // READ
    // --------------------------------------------------
    public Booking findById(int id) throws SQLException {
        final String sql = "SELECT * FROM bookings WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                Booking b = mapBookingRow(rs);
                b.setPassengers(passengerDAO.findByBookingId(conn, b.getId()));
                return b;
            }
        }
    }

    public List<Booking> findByUser(String email) throws SQLException {
        final String sql = "SELECT * FROM bookings WHERE LOWER(user_email) = ? ORDER BY journey_date, journey_time";
        List<Booking> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim().toLowerCase());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Booking b = mapBookingRow(rs);
                    b.setPassengers(passengerDAO.findByBookingId(conn, b.getId()));
                    list.add(b);
                }
            }
        }
        return list;
    }

    /** Upcoming = future dates OR today with time >= now */
    public List<Booking> findUpcomingByUser(String email, LocalDate today) throws SQLException {
        final String sql =
                "SELECT * FROM bookings " +
                "WHERE LOWER(user_email) = ? AND " +
                "      (journey_date > ? OR (journey_date = ? AND journey_time >= CURTIME())) " +
                "ORDER BY journey_date, journey_time";

        List<Booking> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String normEmail = email.trim().toLowerCase();
            ps.setString(1, normEmail);
            ps.setDate(2, Date.valueOf(today));
            ps.setDate(3, Date.valueOf(today));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Booking b = mapBookingRow(rs);
                    b.setPassengers(passengerDAO.findByBookingId(conn, b.getId()));
                    list.add(b);
                }
            }
        }
        return list;
    }

    /** Expired = past dates OR today with time < now */
    public List<Booking> findExpiredByUser(String email, LocalDate today) throws SQLException {
        final String sql =
                "SELECT * FROM bookings " +
                "WHERE LOWER(user_email) = ? AND " +
                "      (journey_date < ? OR (journey_date = ? AND journey_time < CURTIME())) " +
                "ORDER BY journey_date DESC, journey_time DESC";

        List<Booking> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String normEmail = email.trim().toLowerCase();
            ps.setString(1, normEmail);
            ps.setDate(2, Date.valueOf(today));
            ps.setDate(3, Date.valueOf(today));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Booking b = mapBookingRow(rs);
                    b.setPassengers(passengerDAO.findByBookingId(conn, b.getId()));
                    list.add(b);
                }
            }
        }
        return list;
    }

    // --------------------------------------------------
    // UPDATE
    // --------------------------------------------------
    public boolean updateJourneyDate(int bookingId, LocalDate newDate) throws SQLException {
        final String sql = "UPDATE bookings SET journey_date = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(newDate));
            ps.setInt(2, bookingId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateJourneyDateTime(int bookingId, LocalDate newDate, LocalTime newTime) throws SQLException {
        final String sql = "UPDATE bookings SET journey_date = ?, journey_time = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(newDate));
            ps.setTime(2, Time.valueOf(newTime));
            ps.setInt(3, bookingId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateTrain(int bookingId, int newTrainId, String newTrainName,
                               String newSource, String newDestination,
                               LocalTime newJourneyTime) throws SQLException {
        final String sql = "UPDATE bookings SET train_id=?, train_name=?, source=?, destination=?, journey_time=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, newTrainId);
            ps.setString(2, newTrainName);
            ps.setString(3, newSource);
            ps.setString(4, newDestination);
            ps.setTime(5, Time.valueOf(newJourneyTime));
            ps.setInt(6, bookingId);
            return ps.executeUpdate() > 0;
        }
    }

    // --------------------------------------------------
    // DELETE
    // --------------------------------------------------
    public boolean delete(int bookingId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            passengerDAO.deleteByBookingId(conn, bookingId);

            final String sql = "DELETE FROM bookings WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, bookingId);
                int rows = ps.executeUpdate();
                conn.commit();
                return rows > 0;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /** Delete only truly expired (date < today OR today past time) */
    public int deleteExpiredBookings(String email) throws SQLException {
        final String sql =
                "DELETE FROM bookings " +
                "WHERE LOWER(user_email) = ? " +
                "AND (journey_date < CURDATE() OR (journey_date = CURDATE() AND journey_time < CURTIME()))";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email.trim().toLowerCase());
            return stmt.executeUpdate();
        }
    }

    public boolean hasFutureBookings(int trainId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM bookings WHERE train_id = ? AND journey_date >= CURDATE()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, trainId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    public boolean deleteById(int bookingId) {
        String deletePassengersSQL = "DELETE FROM passengers WHERE booking_id = ?";
        String deleteBookingSQL = "DELETE FROM bookings WHERE id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps1 = conn.prepareStatement(deletePassengersSQL)) {
                ps1.setInt(1, bookingId);
                ps1.executeUpdate();
            }

            try (PreparedStatement ps2 = conn.prepareStatement(deleteBookingSQL)) {
                ps2.setInt(1, bookingId);
                int rows = ps2.executeUpdate();
                conn.commit();
                return rows > 0;
            }

        } catch (Exception e) {
            System.out.println("❌ Error deleting booking: " + e.getMessage());
            return false;
        }
    }

    public boolean removePassenger(int bookingId, String name, int seatNumber) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "DELETE FROM passengers WHERE booking_id = ? AND name = ? AND seat_number = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, bookingId);
                stmt.setString(2, name);
                stmt.setInt(3, seatNumber);
                return stmt.executeUpdate() > 0;
            }
        }
    }

    // --------------------------------------------------
    // Helpers
    // --------------------------------------------------
    
    
    public Booking findLatestByUser(String email) throws SQLException {
        String sql = "SELECT * FROM bookings WHERE user_email = ? ORDER BY id DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapBookingRow(rs); 
            }
        }
        return null;
    }

    private Booking mapBookingRow(ResultSet rs) throws SQLException {
        return new Booking(
                rs.getInt("id"),
                rs.getString("user_email"),
                rs.getString("user_name"),
                rs.getInt("train_id"),
                rs.getString("train_name"),
                rs.getString("source"),
                rs.getString("destination"),
                null, // coachType is now per passenger
                rs.getDate("booking_date").toLocalDate(),
                rs.getTime("booking_time").toLocalTime(),
                rs.getDate("journey_date").toLocalDate(),
                rs.getTime("journey_time").toLocalTime(),
                new ArrayList<>()
        );
    }

    public int getPassengerCount(int bookingId) throws SQLException {
        final String sql = "SELECT COUNT(*) FROM passengers WHERE booking_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookingId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
        
        
    }
 // Inside BookingDAO.java
    public List<Passenger> findPassengers(int bookingId) throws SQLException {
        List<Passenger> passengers = new ArrayList<>();
        String sql = "SELECT * FROM passengers WHERE booking_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Passenger p = new Passenger(
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("gender"),
                        rs.getString("coach_type"),
                        rs.getInt("seat_number")
                );
                passengers.add(p);
            }
        }
        return passengers;
    }
    
    
    
    public static boolean hasAnyBooking(String id) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            System.out.println("❌ Error checking booking: " + e.getMessage());
        }
        return false;
    }




    public boolean updatePassengerCoach(int bookingId, int seatNumber, String newCoach) throws SQLException {
        String sql = "UPDATE passengers SET coach_type = ? WHERE booking_id = ? AND seat_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newCoach);
            ps.setInt(2, bookingId);
            ps.setInt(3, seatNumber);
            return ps.executeUpdate() > 0;
        }
    }


    
}
