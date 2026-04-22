package models;

public class Train {
    private int id;
    private String name;
    private String source;
    private String destination;
    private String departureTime;
    private String arrivalTime;
    private int acSeats;
    private int generalSeats;

    public Train(int id, String name, String source, String destination, String departureTime, String arrivalTime,
                 int acSeats, int generalSeats) {
        this.id = id;
        this.name = name;
        this.source = source;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.acSeats = acSeats;
        this.generalSeats = generalSeats;
    }
    //Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public String getDepartureTime() { return departureTime; }
    public String getArrivalTime() { return arrivalTime; }
    public int getAcSeats() { return acSeats; }
    public int getGeneralSeats() { return generalSeats; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setSource(String source) { this.source = source; }
    public void setDestination(String destination) { this.destination = destination; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }
    public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }
    public void setAcSeats(int acSeats) { this.acSeats = acSeats; }
    public void setGeneralSeats(int generalSeats) { this.generalSeats = generalSeats; }
}

