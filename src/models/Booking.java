package models;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class Booking {
    private int id;
    private String userEmail;
    private String userName;
    private int trainId;
    private String trainName;
    private String source;
    private String destination;
    private String coachType;
    private LocalDate bookingDate;
    private LocalTime bookingTime;
    private LocalDate journeyDate;
    private LocalTime journeyTime;
    private List<Passenger> passengers;

    public Booking(int id, String userEmail, String userName, int trainId, String trainName,
                   String source, String destination, String coachType,
                   LocalDate bookingDate, LocalTime bookingTime,
                   LocalDate journeyDate, LocalTime journeyTime,
                   List<Passenger> passengers) {
        this.id = id;
        this.userEmail = userEmail;
        this.userName = userName;
        this.trainId = trainId;
        this.trainName = trainName;
        this.source = source;
        this.destination = destination;
        this.coachType = coachType;
        this.bookingDate = bookingDate;
        this.bookingTime = bookingTime;
        this.journeyDate = journeyDate;
        this.journeyTime = journeyTime;
        this.passengers = passengers;
    }

    public int getId() { return id; }
    public String getUserEmail() { return userEmail; }
    public String getUserName() { return userName; }
    public int getTrainId() { return trainId; }
    public String getTrainName() { return trainName; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public String getCoachType() { return coachType; }
    public LocalDate getBookingDate() { return bookingDate; }
    public LocalTime getBookingTime() { return bookingTime; }
    public LocalDate getJourneyDate() { return journeyDate; }
    public LocalTime getJourneyTime() { return journeyTime; }
    public List<Passenger> getPassengers() { return passengers; }

    public void setId(int id) { this.id = id; }
    public void setTrainId(int trainId) { this.trainId = trainId; }
    public void setTrainName(String trainName) { this.trainName = trainName; }
    public void setSource(String source) { this.source = source; }
    public void setDestination(String destination) { this.destination = destination; }
    public void setCoachType(String coachType) { this.coachType = coachType; }
    public void setBookingDate(LocalDate bookingDate) { this.bookingDate = bookingDate; }
    public void setBookingTime(LocalTime bookingTime) { this.bookingTime = bookingTime; }
    public void setJourneyDate(LocalDate journeyDate) { this.journeyDate = journeyDate; }
    public void setJourneyTime(LocalTime journeyTime) { this.journeyTime = journeyTime; }
    public void setPassengers(List<Passenger> passengers) { this.passengers = passengers; }
    
}


