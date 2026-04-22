package models;

public class Passenger {
    private String name;
    private int age;
    private String gender;
    private String coachType;
    private int seatNumber;

    public Passenger(String name, int age, String gender, String coachType, int seatNumber) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.coachType = coachType;
        this.seatNumber = seatNumber;
    }

    // Getters
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public String getCoachType() { return coachType; }
    public int getSeatNumber() { return seatNumber; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setAge(int age) { this.age = age; }
    public void setGender(String gender) { this.gender = gender; }
    public void setCoachType(String coachType) { this.coachType = coachType; }
    public void setSeatNumber(int seatNumber) { this.seatNumber = seatNumber; }

    @Override
    public String toString() {
        return String.format("%s | Age: %d | Gender: %s | Coach: %s | Seat: #%d",
                name, age, gender, coachType, seatNumber);
    }
}
