package view;
import controller.DonorController;
import model.BloodGroup;
import model.Donor;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;

//The VIEW  one main window . One tab per screen and one build method per tab.


public class Homepage extends JFrame {
    private DonorController controller;

    //  Home tab 
    private JLabel lblSummary;
    private JTable tblRecent;

    //  Dashboard tab 
    private JTextField tfId, tfName, tfDob, tfWeight, tfPhone, tfCity, tfLast, tfNotes;
    private JComboBox<String> cbGroup;
    private JTable tblDonors;
    private JLabel lblStats;
    private String selectedId = ""; // ID of the row picked in the table

    public Homepage(DonorController controller) {
        super("HemoLink  Blood Bank & Donor Registry");
        this.controller = controller;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Home", buildHomePanel());
        tabs.addTab("Dashboard", buildDashboardPanel());
        tabs.addTab("Blood Inventory", buildPreviewPanel(
                new String[] { "Bag ID", "Group", "Collected", "Expires", "Status" },
                new String[] { "Add Bag", "Mark Used", "Mark Expired", "Undo" }));
        tabs.addTab("Requests", buildPreviewPanel(
                new String[] { "Request ID", "Hospital", "Group", "Units", "Requested" },
                new String[] { "Add Request", "Fulfil Next" }));
        tabs.addTab("Reports", buildPreviewPanel(
                new String[] { "Group", "Donated", "Used", "Expired", "In Stock" },
                new String[] { "Generate", "Export" }));
        add(tabs);
        refreshScreen();
    }

    private JPanel buildHomePanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel heading = new JPanel(new GridLayout(2, 1));
        JLabel lblWelcome = new JLabel("Welcome to HemoLink, Admin");
        lblWelcome.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblSummary = new JLabel();
        heading.add(lblWelcome);
        heading.add(lblSummary);
        p.add(heading, BorderLayout.NORTH);

        tblRecent = createTable(new String[] { "ID", "Name", "Group", "City" });
        JScrollPane sp = new JScrollPane(tblRecent);
        sp.setBorder(BorderFactory.createTitledBorder("Recently Added Donors  QUEUE (oldest first)"));
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildDashboardPanel() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        //  statistics 
        lblStats = new JLabel();
        p.add(lblStats, BorderLayout.NORTH);

        //  the donor form 
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 8));
        tfId = addField(form, "Donor ID");
        tfName = addField(form, "Full Name");
        tfDob = addField(form, "Birth Date (YYYYMMDD)");
        form.add(new JLabel("Blood Group"));
        cbGroup = new JComboBox<>(BloodGroup.GROUPS);
        form.add(cbGroup);
        tfWeight = addField(form, "Weight (kg)");
        tfPhone = addField(form, "Phone");
        tfCity = addField(form, "City");
        tfLast = addField(form, "Last Donation (optional)");
        tfNotes = addField(form, "Notes (optional)");

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnView = new JButton("View");
        JButton btnClear = new JButton("Clear");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnView);
        buttons.add(btnClear);

        JPanel left = new JPanel(new BorderLayout());
        left.add(form, BorderLayout.NORTH);
        left.setPreferredSize(new Dimension(420, 0));
        p.add(left, BorderLayout.WEST);
        p.add(buttons, BorderLayout.SOUTH);

        //  the donor table 
        tblDonors = createTable(new String[] { "ID", "Name", "Group", "City", "Last Donation", "Eligible" });
        p.add(new JScrollPane(tblDonors), BorderLayout.CENTER);

        //  wiring 
        btnAdd.addActionListener(e -> addDonor());
        btnUpdate.addActionListener(e -> updateDonor());
        btnDelete.addActionListener(e -> deleteDonor());
        btnView.addActionListener(e -> viewDonor());
        btnClear.addActionListener(e -> clearForm());
        tblDonors.getSelectionModel().addListSelectionListener(e -> fillForm());
        return p;
    }

    // Layout only. These features are built in Milestone 2.
    private JPanel buildPreviewPanel(String[] columns, String[] buttonNames) {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.add(new JLabel("This screen will work in Milestone 2."), BorderLayout.NORTH);
        p.add(new JScrollPane(createTable(columns)), BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (String name : buttonNames) {
            JButton button = new JButton(name);
            button.setEnabled(false);
            buttons.add(button);
        }
        p.add(buttons, BorderLayout.SOUTH);
        return p;
    }

    //Helpers
    private JTextField addField(JPanel form, String label) {
        JTextField field = new JTextField(15);
        form.add(new JLabel(label));
        form.add(field);
        return field;
    }

    private JTable createTable(String[] columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // edit through the form, so validation always runs
            }
        };
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return table;
    }

    private String[] readForm() {
        return new String[] { tfId.getText(), tfName.getText(), tfDob.getText(),
                (String) cbGroup.getSelectedItem(), tfWeight.getText(), tfPhone.getText(),
                tfCity.getText(), tfLast.getText(), tfNotes.getText() };
    }


    //CRUD operations
    private void addDonor() {
        try {
            controller.addDonor(readForm());
            refreshScreen();
            clearForm();
            JOptionPane.showMessageDialog(this, "Donor added.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save: " + e.getMessage());
        }
    }

    private void updateDonor() {
        try {
            controller.updateDonor(selectedId, readForm());
            refreshScreen();
            clearForm();
            JOptionPane.showMessageDialog(this, "Donor updated.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save: " + e.getMessage());
        }
    }

    private void deleteDonor() {
        if (selectedId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a donor from the table first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this, "Delete donor " + selectedId + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.deleteDonor(selectedId);
            refreshScreen();
            clearForm();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save: " + e.getMessage());
        }
    }

    private void viewDonor() {
        Donor d = controller.findDonor(selectedId);
        if (d == null) {
            JOptionPane.showMessageDialog(this, "Select a donor from the table first.");
            return;
        }
        JOptionPane.showMessageDialog(this, "ID: " + d.getId()
                + "\nName: " + d.getName()
                + "\nBirth date: " + d.getDateOfBirth()
                + "\nBlood group: " + d.getBloodGroup()
                + "\nWeight: " + d.getWeight() + " kg"
                + "\nPhone: " + d.getPhone()
                + "\nCity: " + d.getCity()
                + "\nLast donation: " + (d.getLastDonation() == null ? "Never" : d.getLastDonation())
                + "\nNotes: " + d.getNotes());
    }

    private void fillForm() {
        int row = tblDonors.getSelectedRow();
        if (row == 1) {
            return;
        }
        Donor d = controller.findDonor((String) tblDonors.getValueAt(row, 0));
        selectedId = d.getId();
        tfId.setText(d.getId());
        tfName.setText(d.getName());
        tfDob.setText(d.getDateOfBirth().toString());
        cbGroup.setSelectedItem(d.getBloodGroup());
        tfWeight.setText(String.valueOf(d.getWeight()));
        tfPhone.setText(d.getPhone());
        tfCity.setText(d.getCity());
        tfLast.setText(d.getLastDonation() == null ? "" : d.getLastDonation().toString());
        tfNotes.setText(d.getNotes());
    }

    private void clearForm() {
        tblDonors.clearSelection();
        selectedId = "";
        for (JTextField field : new JTextField[] { tfId, tfName, tfDob, tfWeight, tfPhone, tfCity, tfLast, tfNotes }) {
            field.setText("");
        }
        cbGroup.setSelectedIndex(0);
    }

    //lOADERS: refresh the screen after every change so the screen is up to date with the model

    private void refreshScreen() {
        DefaultTableModel donorRows = (DefaultTableModel) tblDonors.getModel();
        donorRows.setRowCount(0);
        for (Donor d : controller.getDonors()) {
            donorRows.addRow(new Object[] { d.getId(), d.getName(), d.getBloodGroup(), d.getCity(),
                    d.getLastDonation() == null ? "Never" : d.getLastDonation().toString(),
                    d.isEligible() ? "Yes" : "No" });
        }

        DefaultTableModel recentRows = (DefaultTableModel) tblRecent.getModel();
        recentRows.setRowCount(0);
        for (Donor d : controller.getRecent()) {
            recentRows.addRow(new Object[] { d.getId(), d.getName(), d.getBloodGroup(), d.getCity() });
        }

        String totals = "Total donors: " + controller.getDonors().size()
                + "    |    Eligible now: " + controller.countEligible();
        lblSummary.setText(totals);

        String groups = "";
        for (String group : BloodGroup.GROUPS) {
            groups += group + ": " + controller.countGroup(group) + "   ";
        }
        lblStats.setText("<html>" + totals
                + "    |    Last donated within 7 days: " + controller.countDonatedWithin(7)
                + "    |    Within 30 days: " + controller.countDonatedWithin(30)
                + "<br>Donors by blood group:   " + groups + "</html>");
    }

}
