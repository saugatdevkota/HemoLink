package model;
import java.time.LocalDate;

public class Donor {
    private String id;
    private String name;
    private LocalDate dateOfBirth;
    private String bloodGroup;
    private double weight;
    private String phone;
    private String city;
    private LocalDate lastDonation; //null if the person has never donated before
    private String notes;

    public Donor(String id, String name, LocalDate dateOfBirth, String bloodGroup, double weight, String phone, String city, LocalDate lastDonation, String notes) {
        this.id = id;
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.bloodGroup = bloodGroup;
        this.weight = weight;
        this.phone = phone;
        this.city = city;
        this.lastDonation = lastDonation;
        this.notes = notes;
    }

    // Getters and setters for all attributes
    public String getId() { return id; }
    public String getName() { return name; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getBloodGroup() { return bloodGroup; }
    public double getWeight() { return weight; }
    public String getPhone() { return phone; }
    public String getCity() { return city; }
    public LocalDate getLastDonation() { return lastDonation; }
    public String getNotes() { return notes; }

    //Validation for a donor to be eligible to donate blood at least 3 months must have passed since their last donation
    public boolean isEligibleToDonate() {
        if (lastDonation == null) {
            return true; // Never donated before, eligible
        }
        LocalDate threeMonthsAgo = LocalDate.now().minusMonths(3);
        return lastDonation.isBefore(threeMonthsAgo);
    }
}
