/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.staff;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

import medflow.auth.Login;
import medflow.database.DBConnection;
import medflow.session.AppSession;

public class StaffInformationForm extends JFrame {

    private JTextField txtFullName;
    private JComboBox<String> cmbGender;
    private JTextField txtDepartment;
    private JTextField txtPosition;
    private JComboBox<String> cmbFacilityType;
    private JComboBox<FacilityItem> cmbFacility;
    private JTextArea txtMessage;

    private final Color primaryColor = new Color(51, 65, 85);
    private final Color backgroundColor = new Color(245, 247, 250);

    public StaffInformationForm() {
        setTitle("MediFlow - Staff Information");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        initUI();
        loadFacilityChoices();
    }

    private void initUI() {
        JPanel root = new JPanel(null);
        root.setBackground(backgroundColor);
        setContentPane(root);

        JPanel leftPanel = new JPanel(null);
        leftPanel.setBackground(primaryColor);
        leftPanel.setBounds(0, 0, 420, 750);
        root.add(leftPanel);

        JButton btnBack = new JButton("← BACK");
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBack.setForeground(primaryColor);
        btnBack.setBackground(Color.WHITE);
        btnBack.setFocusPainted(false);
        btnBack.setBounds(30, 35, 120, 35);
        btnBack.addActionListener(e -> {
            AppSession.clearSession();
            dispose();
            new Login().setVisible(true);
        });
        leftPanel.add(btnBack);

        JLabel lblLogo = new JLabel("MediFlow");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 42));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setBounds(70, 210, 300, 60);
        leftPanel.add(lblLogo);

        JLabel lblTagline = new JLabel("<html>Staff Information<br>and Facility Assignment</html>");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        lblTagline.setForeground(Color.WHITE);
        lblTagline.setBounds(70, 280, 320, 90);
        leftPanel.add(lblTagline);

        JLabel lblTitle = new JLabel("Staff Information");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 34));
        lblTitle.setForeground(new Color(40, 40, 40));
        lblTitle.setBounds(540, 70, 450, 50);
        root.add(lblTitle);

        JLabel lblSub = new JLabel("Complete your staff details and select your assigned hospital or clinic.");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblSub.setForeground(new Color(100, 100, 100));
        lblSub.setBounds(543, 118, 600, 30);
        root.add(lblSub);

        JButton btnInfo = new JButton("INFO");
        btnInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnInfo.setForeground(primaryColor);
        btnInfo.setBackground(Color.WHITE);
        btnInfo.setFocusPainted(false);
        btnInfo.setBounds(1000, 80, 100, 35);
        btnInfo.addActionListener(e -> showInfo());
        root.add(btnInfo);

        int leftX = 540;
        int rightX = 840;

        root.add(createLabel("Full Name", leftX, 180));
        txtFullName = createTextField(leftX, 210, 260);
        root.add(txtFullName);

        root.add(createLabel("Gender", rightX, 180));
        cmbGender = new JComboBox<>();
        cmbGender.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        cmbGender.setBounds(rightX, 210, 260, 40);
        cmbGender.addItem("Male");
        cmbGender.addItem("Female");
        cmbGender.addItem("Prefer not to say");
        root.add(cmbGender);

        root.add(createLabel("Department", leftX, 280));
        txtDepartment = createTextField(leftX, 310, 260);
        txtDepartment.setToolTipText("Example: Front Desk, OPD, Reception");
        root.add(txtDepartment);

        root.add(createLabel("Position", rightX, 280));
        txtPosition = createTextField(rightX, 310, 260);
        txtPosition.setToolTipText("Example: Appointment Staff, Receptionist");
        root.add(txtPosition);

        root.add(createLabel("Facility Type", leftX, 380));
        cmbFacilityType = new JComboBox<>();
        cmbFacilityType.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        cmbFacilityType.setBounds(leftX, 410, 260, 40);
        cmbFacilityType.addItem("Hospital");
        cmbFacilityType.addItem("Clinic");
        cmbFacilityType.addActionListener(e -> loadFacilityChoices());
        root.add(cmbFacilityType);

        root.add(createLabel("Facility Name", rightX, 380));
        cmbFacility = new JComboBox<>();
        cmbFacility.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbFacility.setBounds(rightX, 410, 260, 40);
        root.add(cmbFacility);

        root.add(createLabel("Message / Notes", leftX, 480));
        txtMessage = new JTextArea();
        txtMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtMessage.setLineWrap(true);
        txtMessage.setWrapStyleWord(true);

        JScrollPane msgScroll = new JScrollPane(txtMessage);
        msgScroll.setBounds(leftX, 510, 560, 90);
        root.add(msgScroll);

        JButton btnSubmit = new JButton("SUBMIT STAFF INFORMATION");
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setBackground(primaryColor);
        btnSubmit.setFocusPainted(false);
        btnSubmit.setBounds(leftX, 630, 560, 45);
        btnSubmit.addActionListener(e -> submitStaffInformation());
        root.add(btnSubmit);
    }

    private JLabel createLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(50, 50, 50));
        label.setBounds(x, y, 270, 25);
        return label;
    }

    private JTextField createTextField(int x, int y, int w) {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBounds(x, y, w, 40);
        return field;
    }

    private void loadFacilityChoices() {
        if (cmbFacility == null || cmbFacilityType == null) {
            return;
        }

        cmbFacility.removeAllItems();

        String selectedType = cmbFacilityType.getSelectedItem().toString();

        String query;

        if (selectedType.equalsIgnoreCase("Hospital")) {
            query = "SELECT username, display_name AS facility_name "
                    + "FROM hospitals "
                    + "WHERE status = 'active' "
                    + "ORDER BY display_name ASC";
        } else {
            query = "SELECT username, clinic_name AS facility_name "
                    + "FROM clinics "
                    + "WHERE status = 'active' "
                    + "ORDER BY clinic_name ASC";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                cmbFacility.addItem(new FacilityItem(
                        selectedType,
                        rs.getString("username"),
                        rs.getString("facility_name")
                ));
            }

            if (cmbFacility.getItemCount() == 0) {
                cmbFacility.addItem(new FacilityItem(
                        selectedType,
                        "N/A",
                        "No approved " + selectedType.toLowerCase() + " available"
                ));
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading facilities: " + e.getMessage());
        }
    }

    private void submitStaffInformation() {
        String username = AppSession.loggedInUsername;

        String fullName = txtFullName.getText().trim();
        String gender = cmbGender.getSelectedItem().toString();
        String department = txtDepartment.getText().trim();
        String position = txtPosition.getText().trim();
        FacilityItem selectedFacility = (FacilityItem) cmbFacility.getSelectedItem();
        String message = txtMessage.getText().trim();

        if (fullName.isEmpty() || gender.isEmpty() || department.isEmpty()
                || position.isEmpty() || selectedFacility == null) {
            JOptionPane.showMessageDialog(this, "Please complete all required fields.");
            return;
        }

        if ("N/A".equalsIgnoreCase(selectedFacility.facilityUsername)) {
            JOptionPane.showMessageDialog(this,
                    "No approved facility is available for the selected facility type.");
            return;
        }

        String insertStaff = "INSERT INTO staff_profiles "
                + "(username, full_name, gender, department, position, "
                + "facility_type, facility_username, facility_name, message, verification_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'pending') "
                + "ON DUPLICATE KEY UPDATE "
                + "full_name = VALUES(full_name), "
                + "gender = VALUES(gender), "
                + "department = VALUES(department), "
                + "position = VALUES(position), "
                + "facility_type = VALUES(facility_type), "
                + "facility_username = VALUES(facility_username), "
                + "facility_name = VALUES(facility_name), "
                + "message = VALUES(message), "
                + "verification_status = 'pending'";

        String updateUser = "UPDATE users SET status = 'pending' WHERE username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstStaff = conn.prepareStatement(insertStaff);
                 PreparedStatement pstUser = conn.prepareStatement(updateUser)) {

                pstStaff.setString(1, username);
                pstStaff.setString(2, fullName);
                pstStaff.setString(3, gender);
                pstStaff.setString(4, department);
                pstStaff.setString(5, position);
                pstStaff.setString(6, selectedFacility.facilityType);
                pstStaff.setString(7, selectedFacility.facilityUsername);
                pstStaff.setString(8, selectedFacility.facilityName);
                pstStaff.setString(9, message.isEmpty() ? "N/A" : message);
                pstStaff.executeUpdate();

                pstUser.setString(1, username);
                pstUser.executeUpdate();

                conn.commit();

                AppSession.loggedInStatus = "pending";

                JOptionPane.showMessageDialog(this,
                        "Staff information submitted successfully.\n\nYour account is now pending for facility approval.");

                AppSession.clearSession();
                dispose();
                new Login().setVisible(true);

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error submitting staff information: " + e.getMessage());
        }
    }

    private void showInfo() {
        String message = "<html><body style='width:430px;'>"
                + "<center><h3>Staff Information Guide</h3></center>"
                + "<b>This form is used by staff accounts to submit facility assignment details.</b><br><br>"
                + "<b>Input Guide:</b>"
                + "<ul>"
                + "<li><b>Full Name:</b> Enter complete staff name.</li>"
                + "<li><b>Gender:</b> Select gender.</li>"
                + "<li><b>Department:</b> Example: Front Desk, OPD, Reception.</li>"
                + "<li><b>Position:</b> Example: Appointment Staff, Receptionist.</li>"
                + "<li><b>Facility Type:</b> Choose Hospital or Clinic.</li>"
                + "<li><b>Facility Name:</b> Select where the staff belongs.</li>"
                + "</ul>"
                + "<b>After Submission:</b><br>"
                + "Your account becomes pending and must be approved by the selected hospital or clinic."
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Staff Information", JOptionPane.INFORMATION_MESSAGE);
    }

    private static class FacilityItem {

        String facilityType;
        String facilityUsername;
        String facilityName;

        FacilityItem(String facilityType, String facilityUsername, String facilityName) {
            this.facilityType = facilityType;
            this.facilityUsername = facilityUsername;
            this.facilityName = facilityName;
        }

        @Override
        public String toString() {
            return facilityName;
        }
    }
}