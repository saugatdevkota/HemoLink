package controller;

import model.Donor;
import model.DonorModel;
import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Queue;

//takes the string typed on screen and converts it into a Donor object. It also validates the input and checks if the donor is eligible to donate blood.

//every wrong input will throw an IllegalArgumentException with clear message 

public class DonorController {
    private DonorModel model;

    public DonorController(DonorModel model) {
        this.model = model;
    }

    //id, name, dateOfBirth, bloodGroup, weight, phone, city, lastDonation, notes
    public void addDonor(String[] values) throws IOException {
        Donor donor = createDonor(values);
        if (model.indexOf(donor.getId()) != -1) {
            throw new IllegalArgumentException("Donor ID already exists.");
        }
        model.add(donor);
    }

    public void updateDonor(String oldId, String[] values) throws IOException {
        int index = model.indexOf(oldId);
        if (index == -1) {
            throw new IllegalArgumentException("Select a donor from the table first.");
        }
        Donor donor = createDonor(values);
        int sameId = model.indexOf(donor.getId());
        if (sameId != -1 && sameId != index) {
            throw new IllegalArgumentException("Donor ID already exists.");
        }
        model.update(index, donor);
    }

    public void deleteDonor(String id) throws IOException {
        int index = model.indexOf(id);
        if (index == -1) {
            throw new IllegalArgumentException("Select a donor from the table first.");
        }
        model.delete(index);
    }

    public ArrayList<Donor> getDonors() {
        return model.getDonors();
    }

    public Queue<Donor> getRecent() {
        return model.getRecent();
    }

    public Donor findDonor(String id) {
        int index = model.indexOf(id);
        return index == -1 ? null : model.getDonors().get(index);
    }


    //STATISTICAL METHODS
    public int countEligible() {
        int count = 0;
        for (Donor d : model.getDonors()) {
            if (d.isEligible()) {
                count++;
            }
        }
        return count;
    }

    public int countGroup(String group) {
        int count = 0;
        for (Donor d : model.getDonors()) {
            if (d.getBloodGroup().equals(group)) {
                count++;
            }
        }
        return count;
    }

    //donors whose last donation was within the past number of days.
    public int countDonatedWithin(int days) {
        LocalDate start = LocalDate.now().minusDays(days);
        int count = 0;
        for (Donor d : model.getDonors()) {
            if (d.getLastDonation() != null && d.getLastDonation().isAfter(start)) {
                count++;
            }
        }
        return count;
    }

    //Validation
    private Donor createDonor(String[] values) {
        String[] v = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            v[i] = values[i].trim();
            if (v[i].contains("|")) {
                throw new IllegalArgumentException("The | symbol is not allowed.");
            }
        }
        String id = v[0].toUpperCase();
        if (!id.matches("D\\d{3,}")) {
            throw new IllegalArgumentException("Donor ID must look like D001.");
        }
        if (v[1].isEmpty()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        LocalDate dob = readDate(v[2], "Date of birth");
        int age = Period.between(dob, LocalDate.now()).getYears();
        if (age < 18 || age > 60) {
            throw new IllegalArgumentException("Donor age must be between 18 and 60.");
        }
        double weight;
        try {
            weight = Double.parseDouble(v[4]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Weight must be a number, for example 58.");
        }
        if (!(weight >= 45 && weight <= 250)) {
            throw new IllegalArgumentException("Weight must be between 45 and 250 kg.");
        }
        if (!v[5].matches("\\d{10}")) {
            throw new IllegalArgumentException("Phone must be exactly 10 digits.");
        }
        if (v[6].isEmpty()) {
            throw new IllegalArgumentException("City is required.");
        }
        LocalDate last = null; // left empty for a first-time donor
        if (!v[7].isEmpty()) {
            last = readDate(v[7], "Last donation");
            if (last.isAfter(LocalDate.now()) || last.isBefore(dob.plusYears(18))) {
                throw new IllegalArgumentException(
                        "Last donation must be between the 18th birthday and today.");
            }
        }
        return new Donor(id, v[1], dob, v[3], weight, v[5], v[6], last, v[8]);
    }

    private LocalDate readDate(String text, String field) {
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(field + " must be a real date as YYYY-MM-DD.");
        }
    }
}
