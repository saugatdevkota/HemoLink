package model;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;


//Donor list - an arraylist and records are read by position in the file.
//Recent Donors - A QUEUE (FIFO) of donors who have donated in the last 3 months. This is used to check if a donor is eligible to donate again.

public class DonorModel {
    public static final int RECENT_MAX = 5; // maximum number of recent donors to keep track of

    private ArrayList<Donor> donors = new ArrayList<>();
    private Queue<Donor> recent = new LinkedList<>();
    private String fileName;

    public DonorModel(String fileName) throws IOException {
        this.fileName = fileName;
        if (new File(fileName).exists()) {
            load();
        } else {
            addSampleDonors();
            save();
        }
        rebuildRecent();
    }

    public ArrayList<Donor> getDonors() {
        return donors;
    }

    public Queue<Donor> getRecent() {
        return recent;
    }

    //to return the position of a donor in the list by their ID. Returns -1 if not found.
    public int indexOf(String id) {
        for (int i = 0; i < donors.size(); i++) {
            if (donors.get(i).getId().equalsIgnoreCase(id)) {
                return i;
            }
        }
        return -1;
    }

    public void add(Donor donor) throws IOException {
        donors.add(donor);
        try {
            save();
        } catch (IOException e) {
            donors.remove(donors.size() - 1); // undo, so screen and file agree
            throw e;
        }
        enqueueRecent(donor);
    }

    public void update(int index, Donor donor) throws IOException {
        Donor old = donors.set(index, donor);
        try {
            save();
        } catch (IOException e) {
            donors.set(index, old);
            throw e;
        }
        rebuildRecent();
    }

    public void delete(int index) throws IOException {
        Donor old = donors.remove(index);
        try {
            save();
        } catch (IOException e) {
            donors.add(index, old);
            throw e;
        }
        rebuildRecent();
    }


    // The QUEUE
    private void enqueueRecent(Donor donor) {
        if (recent.size() == RECENT_MAX) {
            recent.poll(); // remove from the FRONT
        }
        recent.offer(donor); // add at the REAR
    }

    private void rebuildRecent() {
        recent.clear();
        for (Donor donor : donors) {
            enqueueRecent(donor);
        }
    }


    //The file
    //One donor per line, fields separated by |
    private void save() throws IOException {
        try (PrintWriter out = new PrintWriter(fileName, "UTF-8")) {
            for (Donor d : donors) {
                String last = d.getLastDonation() == null ? "" : d.getLastDonation().toString();
                out.println(d.getId() + "|" + d.getName() + "|" + d.getDateOfBirth() + "|"
                        + d.getBloodGroup() + "|" + d.getWeight() + "|" + d.getPhone() + "|"
                        + d.getCity() + "|" + last + "|" + d.getNotes());
            }
            if (out.checkError()) {
                throw new IOException("Writing the donor file failed.");
            }
        }
    }

    private void load() throws IOException {
        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(new FileInputStream(fileName), "UTF-8"))) {
            String line;
            while ((line = in.readLine()) != null) {
                String[] f = line.split("\\|", -1);
                if (f.length != 9) {
                    throw new IOException("Bad line in donor file: " + line);
                }
                LocalDate last = f[7].isEmpty() ? null : LocalDate.parse(f[7]);
                donors.add(new Donor(f[0], f[1], LocalDate.parse(f[2]), f[3],
                        Double.parseDouble(f[4]), f[5], f[6], last, f[8]));
            }
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new IOException("Bad value in donor file: " + e.getMessage());
        }
    }

    //Hard coded sample donors for testing purposes
    private void addSampleDonors() {
        LocalDate today = LocalDate.now();
        donors.add(new Donor("D001", "Asha Rai", today.minusYears(29), "O+", 58,
                "9800000001", "Lalitpur", today.minusDays(3), "Sample"));
        donors.add(new Donor("D002", "Bikash KC", today.minusYears(34), "A-", 66,
                "9800000002", "Kathmandu", today.minusDays(20), "Sample"));
        donors.add(new Donor("D003", "Nima Sherpa", today.minusYears(26), "B+", 62,
                "9800000003", "Pokhara", today.minusDays(105), "Sample"));
        donors.add(new Donor("D004", "Sita Thapa", today.minusYears(31), "AB+", 55,
                "9800000004", "Bhaktapur", today.minusDays(110), "Sample"));
        donors.add(new Donor("D005", "Ram Gurung", today.minusYears(38), "O-", 71,
                "9800000005", "Kathmandu", null, "Sample"));
    }


}
