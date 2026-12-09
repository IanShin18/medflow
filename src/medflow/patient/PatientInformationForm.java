/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.patient;

import java.awt.*;
import java.sql.*;
import java.time.*;
import javax.swing.*;

import medflow.auth.Login;
import medflow.components.MapPickerDialog;
import medflow.components.AppUIConfig;
import medflow.database.DBConnection;
import medflow.session.AppSession;

public class PatientInformationForm extends JFrame {

    private JTextField txtFirstName;
    private JTextField txtLastName;
    private JComboBox<String> cmbSex;
    private JComboBox<String> cmbYear;
    private JComboBox<String> cmbMonth;
    private JComboBox<String> cmbDay;
    private JTextField txtContactNumber;
    private JTextField txtEmail;
    private JTextArea txtAddress;
    private JLabel lblLocationStatus;

    private double selectedLatitude = 0;
    private double selectedLongitude = 0;

    private final Color primaryColor = new Color(102, 81, 183);
    private final Color backgroundColor = new Color(245, 247, 250);

    public PatientInformationForm() {
        setTitle("MediFlow - Complete Patient Information");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        initUI();
        loadExistingProfileIfAny();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(null);
        mainPanel.setBackground(AppUIConfig.BACKGROUND);
        setContentPane(mainPanel);

        JLabel rightBackground = AppUIConfig.createBackgroundOrPlaceholder(
                AppUIConfig.PATIENT_INFO_RIGHT_BG,
                780,
                750,
                "PATIENT INFO RIGHT / FORM BACKGROUND PLACEHOLDER",
                AppUIConfig.BACKGROUND,
                new Color(180, 185, 200)
        );
        rightBackground.setBounds(420, 0, 780, 750);
        mainPanel.add(rightBackground);

        JPanel leftPanel = new JPanel(null);
        leftPanel.setBackground(AppUIConfig.PRIMARY);
        leftPanel.setBounds(0, 0, 420, 750);
        mainPanel.add(leftPanel);

        JLabel leftBackground = AppUIConfig.createBackgroundOrPlaceholder(
                AppUIConfig.PATIENT_INFO_LEFT_BG,
                420,
                750,
                "PATIENT INFO LEFT / PURPLE BACKGROUND PLACEHOLDER",
                AppUIConfig.PRIMARY,
                new Color(225, 220, 255)
        );
        leftBackground.setBounds(0, 0, 420, 750);
        leftPanel.add(leftBackground);

        JLabel lblLogo = new JLabel("MediFlow");
        lblLogo.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 42));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setBounds(70, 220, 300, 60);
        leftPanel.add(lblLogo);

        JLabel lblTagline = new JLabel("<html>Complete Your<br>Patient Information</html>");
        lblTagline.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 22));
        lblTagline.setForeground(Color.WHITE);
        lblTagline.setBounds(70, 290, 320, 90);
        leftPanel.add(lblTagline);

        JLabel lblNote = new JLabel("<html>This information is required<br>before using your patient dashboard.</html>");
        lblNote.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 15));
        lblNote.setForeground(Color.WHITE);
        lblNote.setBounds(70, 400, 310, 90);
        leftPanel.add(lblNote);

        JButton btnLogout = new JButton("LOG OUT");
        btnLogout.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 13));
        btnLogout.setForeground(AppUIConfig.PRIMARY);
        btnLogout.setBackground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.setBounds(1000, 35, 100, 35);
        btnLogout.addActionListener(e -> {
            AppSession.clearSession();
            dispose();
            new Login().setVisible(true);
        });
        mainPanel.add(btnLogout);

        leftPanel.setComponentZOrder(leftBackground, leftPanel.getComponentCount() - 1);

        JLabel lblTitle = new JLabel("Patient Information");
        lblTitle.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 34));
        lblTitle.setForeground(AppUIConfig.TEXT_DARK);
        lblTitle.setBounds(500, 35, 500, 45);
        mainPanel.add(lblTitle);

        JLabel lblSub = new JLabel("Fill out your details and set your location coordinates.");
        lblSub.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 15));
        lblSub.setForeground(AppUIConfig.TEXT_MUTED);
        lblSub.setBounds(503, 78, 600, 30);
        mainPanel.add(lblSub);

        JPanel formPanel = new JPanel(null);
        formPanel.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBounds(500, 120, 600, 480);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(BorderFactory.createLineBorder(AppUIConfig.BORDER));
        mainPanel.add(scrollPane);

        int y = 20;

        txtFirstName = addTextField(formPanel, "First Name", y);
        y += 75;

        txtLastName = addTextField(formPanel, "Last Name", y);
        y += 75;

        formPanel.add(createLabel("Sex", 20, y));
        cmbSex = new JComboBox<>();
        cmbSex.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 14));
        cmbSex.addItem("Male");
        cmbSex.addItem("Female");
        cmbSex.addItem("Prefer not to say");
        cmbSex.setBounds(20, y + 28, 520, 38);
        formPanel.add(cmbSex);
        y += 75;

        formPanel.add(createLabel("Date of Birth", 20, y));

        cmbYear = new JComboBox<>();
        cmbMonth = new JComboBox<>();
        cmbDay = new JComboBox<>();

        cmbYear.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 14));
        cmbMonth.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 14));
        cmbDay.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 14));

        int currentYear = LocalDate.now().getYear();
        for (int year = currentYear - 100; year <= currentYear; year++) {
            cmbYear.addItem(String.valueOf(year));
        }

        for (int month = 1; month <= 12; month++) {
            cmbMonth.addItem(String.format("%02d", month));
        }

        for (int day = 1; day <= 31; day++) {
            cmbDay.addItem(String.format("%02d", day));
        }

        cmbYear.setSelectedItem("2000");
        cmbMonth.setSelectedItem("01");
        cmbDay.setSelectedItem("15");

        cmbYear.setBounds(20, y + 28, 160, 38);
        cmbMonth.setBounds(200, y + 28, 150, 38);
        cmbDay.setBounds(370, y + 28, 170, 38);

        formPanel.add(cmbYear);
        formPanel.add(cmbMonth);
        formPanel.add(cmbDay);
        y += 75;

        txtContactNumber = addTextField(formPanel, "Contact Number", y);
        y += 75;

        txtEmail = addTextField(formPanel, "Email", y);
        y += 75;

        formPanel.add(createLabel("Address", 20, y));

        txtAddress = new JTextArea();
        txtAddress.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 14));
        txtAddress.setLineWrap(true);
        txtAddress.setWrapStyleWord(true);

        JScrollPane addressScroll = new JScrollPane(txtAddress);
        addressScroll.setBounds(20, y + 28, 520, 70);
        formPanel.add(addressScroll);
        y += 110;

        JButton btnLocation = new JButton("SET LOCATION COORDINATES");
        btnLocation.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 13));
        btnLocation.setForeground(AppUIConfig.PRIMARY);
        btnLocation.setBackground(Color.WHITE);
        btnLocation.setFocusPainted(false);
        btnLocation.setBounds(20, y, 250, 38);
        btnLocation.addActionListener(e -> openLocationPicker());
        formPanel.add(btnLocation);

        lblLocationStatus = new JLabel("No location selected yet.");
        lblLocationStatus.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 12));
        lblLocationStatus.setForeground(AppUIConfig.TEXT_MUTED);
        lblLocationStatus.setBounds(290, y, 250, 38);
        formPanel.add(lblLocationStatus);
        y += 65;

        formPanel.setPreferredSize(new Dimension(560, y));

        JButton btnSave = new JButton("SAVE AND CONTINUE");
        btnSave.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 16));
        btnSave.setForeground(Color.WHITE);
        btnSave.setBackground(AppUIConfig.PRIMARY);
        btnSave.setFocusPainted(false);
        btnSave.setBounds(500, 625, 600, 48);
        btnSave.addActionListener(e -> savePatientInformation());
        mainPanel.add(btnSave);

        mainPanel.setComponentZOrder(rightBackground, mainPanel.getComponentCount() - 1);
    }


    private JLabel createLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 13));
        label.setForeground(new Color(50, 50, 50));
        label.setBounds(x, y, 520, 25);
        return label;
    }

    private JTextField addTextField(JPanel panel, String label, int y) {
        panel.add(createLabel(label, 20, y));

        JTextField field = new JTextField();
        field.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 14));
        field.setBounds(20, y + 28, 520, 38);
        panel.add(field);

        return field;
    }

    private void openLocationPicker() {
        double startLat = selectedLatitude;
        double startLng = selectedLongitude;

        if (!isValidLatLng(startLat, startLng)) {
            startLat = 10.3157;
            startLng = 123.8854;
        }

        MapPickerDialog.show(this, startLat, startLng, (lat, lng) -> {
            selectedLatitude = lat;
            selectedLongitude = lng;
            lblLocationStatus.setText(String.format("Selected: %.6f, %.6f", lat, lng));
        });
    }

    private String getSelectedDateOfBirth() {
        return cmbYear.getSelectedItem().toString()
                + "-" + cmbMonth.getSelectedItem().toString()
                + "-" + cmbDay.getSelectedItem().toString();
    }

    private boolean isValidDate(String dateValue) {
        try {
            LocalDate.parse(dateValue);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isAtLeast18(String dateOfBirth) {
        try {
            LocalDate dob = LocalDate.parse(dateOfBirth);
            LocalDate today = LocalDate.now();
            return Period.between(dob, today).getYears() >= 18;
        } catch (Exception e) {
            return false;
        }
    }

    private void loadExistingProfileIfAny() {
        String query = "SELECT first_name, last_name, sex, date_of_birth, contact_number, email, address, latitude, longitude "
                + "FROM patient_profiles WHERE username = ? LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                txtFirstName.setText(safe(rs.getString("first_name")));
                txtLastName.setText(safe(rs.getString("last_name")));

                String sex = safe(rs.getString("sex"));
                if (!sex.isEmpty()) {
                    cmbSex.setSelectedItem(sex);
                }

                String dob = rs.getString("date_of_birth");
                if (dob != null && dob.length() >= 10) {
                    cmbYear.setSelectedItem(dob.substring(0, 4));
                    cmbMonth.setSelectedItem(dob.substring(5, 7));
                    cmbDay.setSelectedItem(dob.substring(8, 10));
                }

                txtContactNumber.setText(safe(rs.getString("contact_number")));
                txtEmail.setText(safe(rs.getString("email")));
                txtAddress.setText(safe(rs.getString("address")));

                selectedLatitude = rs.getDouble("latitude");
                selectedLongitude = rs.getDouble("longitude");

                if (isValidLatLng(selectedLatitude, selectedLongitude)) {
                    lblLocationStatus.setText(String.format("Selected: %.6f, %.6f", selectedLatitude, selectedLongitude));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void savePatientInformation() {
        String username = AppSession.loggedInUsername;

        if (username == null || username.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No logged-in account detected. Please log in again.");
            dispose();
            new Login().setVisible(true);
            return;
        }

        String firstName = txtFirstName.getText().trim();
        String lastName = txtLastName.getText().trim();
        String fullName = (firstName + " " + lastName).trim();
        String sex = cmbSex.getSelectedItem().toString();
        String dateOfBirth = getSelectedDateOfBirth();
        String contactNumber = txtContactNumber.getText().trim();
        String email = txtEmail.getText().trim();
        String address = txtAddress.getText().trim();

        if (firstName.isEmpty()
                || lastName.isEmpty()
                || sex.isEmpty()
                || contactNumber.isEmpty()
                || email.isEmpty()
                || address.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please complete all required fields.");
            return;
        }

        if (!isValidDate(dateOfBirth)) {
            JOptionPane.showMessageDialog(this, "Please select a valid date of birth.");
            return;
        }

        if (!isAtLeast18(dateOfBirth)) {
            JOptionPane.showMessageDialog(this,
                    "Only users 18 years old and above can create an account.\n\n"
                            + "For minors, a parent or guardian may book the appointment using their own account.");
            return;
        }

        if (!isValidLatLng(selectedLatitude, selectedLongitude)) {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "You have not selected a map location yet.\n\n"
                            + "Nearest clinic recommendation will not work accurately without it.\n\n"
                            + "Do you still want to continue?",
                    "Location Not Set",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }

        String upsertPatient = "INSERT INTO patient_profiles "
                + "(username, first_name, last_name, full_name, sex, date_of_birth, contact_number, email, address, latitude, longitude) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "first_name = VALUES(first_name), "
                + "last_name = VALUES(last_name), "
                + "full_name = VALUES(full_name), "
                + "sex = VALUES(sex), "
                + "date_of_birth = VALUES(date_of_birth), "
                + "contact_number = VALUES(contact_number), "
                + "email = VALUES(email), "
                + "address = VALUES(address), "
                + "latitude = VALUES(latitude), "
                + "longitude = VALUES(longitude)";

        String updateUser = "UPDATE users SET first_name = ?, last_name = ?, info_status = 'registered' WHERE username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstPatient = conn.prepareStatement(upsertPatient);
                 PreparedStatement pstUser = conn.prepareStatement(updateUser)) {

                pstPatient.setString(1, username);
                pstPatient.setString(2, firstName);
                pstPatient.setString(3, lastName);
                pstPatient.setString(4, fullName);
                pstPatient.setString(5, sex);
                pstPatient.setString(6, dateOfBirth);
                pstPatient.setString(7, contactNumber);
                pstPatient.setString(8, email);
                pstPatient.setString(9, address);
                pstPatient.setDouble(10, selectedLatitude);
                pstPatient.setDouble(11, selectedLongitude);
                pstPatient.executeUpdate();

                pstUser.setString(1, firstName);
                pstUser.setString(2, lastName);
                pstUser.setString(3, username);
                pstUser.executeUpdate();

                conn.commit();

                JOptionPane.showMessageDialog(this, "Patient information saved successfully.");
                dispose();
                new PatientDashboard().setVisible(true);

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving patient information: " + e.getMessage());
        }
    }

    private boolean isValidLatLng(double lat, double lng) {
        return lat >= -90 && lat <= 90
                && lng >= -180 && lng <= 180
                && !(lat == 0 && lng == 0);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}



