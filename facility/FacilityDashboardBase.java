/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.facility;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

import medflow.components.DashboardFrame;
import medflow.database.DBConnection;
import medflow.services.NotificationService;
import medflow.session.AppSession;

public class FacilityDashboardBase extends DashboardFrame {

    private JButton btnHome;

    private final String facilityType;

    public FacilityDashboardBase(
            String windowTitle,
            String pageTitle,
            String facilityType,
            Color primaryColor,
            Color darkColor
    ) {
        super(windowTitle, pageTitle, primaryColor, darkColor);

        this.facilityType = facilityType;

        buildSidebar();

        setActiveSidebarButton(btnHome);
        setContentBackground(new Color(239, 246, 255));
        showHomeContent();
    }

    private void buildSidebar() {
        btnHome = addSidebarButton("  Home");
        JButton btnPendingDoctors = addSidebarButton("  Pending Doctors");
        JButton btnApprovedDoctors = addSidebarButton("  Approved Doctors");
        JButton btnPendingStaff = addSidebarButton("  Pending Staff");
        JButton btnApprovedStaff = addSidebarButton("  Approved Staff");
        JButton btnServices = addSidebarButton("  Services");
        JButton btnEquipment = addSidebarButton("  Equipment");
        JButton btnEvents = addSidebarButton("  Events");

        btnHome.addActionListener(e -> {
            setActiveSidebarButton(btnHome);
            setContentBackground(new Color(239, 246, 255));
            showHomeContent();
        });

        btnPendingDoctors.addActionListener(e -> {
            setActiveSidebarButton(btnPendingDoctors);
            setContentBackground(new Color(255, 251, 235));
            showPendingDoctorCards();
        });

        btnApprovedDoctors.addActionListener(e -> {
            setActiveSidebarButton(btnApprovedDoctors);
            setContentBackground(new Color(240, 253, 244));
            showApprovedDoctorCards();
        });

        btnPendingStaff.addActionListener(e -> {
            setActiveSidebarButton(btnPendingStaff);
            setContentBackground(new Color(248, 250, 252));
            showPendingStaffCards();
        });

        btnApprovedStaff.addActionListener(e -> {
            setActiveSidebarButton(btnApprovedStaff);
            setContentBackground(new Color(241, 245, 249));
            showApprovedStaffCards();
        });

        btnServices.addActionListener(e -> {
            setActiveSidebarButton(btnServices);
            setContentBackground(new Color(240, 249, 255));
            showServicesManagement();
        });

        btnEquipment.addActionListener(e -> {
            setActiveSidebarButton(btnEquipment);
            setContentBackground(new Color(245, 243, 255));
            showEquipmentManagement();
        });

        btnEvents.addActionListener(e -> {
            setActiveSidebarButton(btnEvents);
            setContentBackground(new Color(254, 242, 242));
            showEventsManagement();
        });
    }

    private void showHomeContent() {
        clearContent();

        JLabel title = new JLabel(facilityType + " Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 35, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Manage doctors, staff, services, equipment, events, and facility operations.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 80, 750, 30);
        contentPanel.add(subtitle);

        JPanel card1 = createCard(40, 140, 260, 190);
        JLabel c1Title = new JLabel("Pending Doctors");
        c1Title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c1Title.setBounds(20, 20, 220, 30);
        card1.add(c1Title);

        JLabel c1Desc = new JLabel("<html>Review doctors requesting residency under this facility.</html>");
        c1Desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c1Desc.setBounds(20, 60, 210, 75);
        card1.add(c1Desc);

        JButton c1Btn = createPrimaryButton("Review", 20, 145, 110, 32);
        c1Btn.addActionListener(e -> showPendingDoctorCards());
        card1.add(c1Btn);

        contentPanel.add(card1);

        JPanel card2 = createCard(330, 140, 260, 190);
        JLabel c2Title = new JLabel("Approved Doctors");
        c2Title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c2Title.setBounds(20, 20, 220, 30);
        card2.add(c2Title);

        JLabel c2Desc = new JLabel("<html>View doctors currently connected to this hospital or clinic.</html>");
        c2Desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c2Desc.setBounds(20, 60, 210, 75);
        card2.add(c2Desc);

        JButton c2Btn = createPrimaryButton("View", 20, 145, 110, 32);
        c2Btn.addActionListener(e -> showApprovedDoctorCards());
        card2.add(c2Btn);

        contentPanel.add(card2);

        JPanel card3 = createCard(620, 140, 260, 190);
        JLabel c3Title = new JLabel("Facility Records");
        c3Title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c3Title.setBounds(20, 20, 220, 30);
        card3.add(c3Title);

        JLabel c3Desc = new JLabel("<html>Manage services, equipment, events, and staff records.</html>");
        c3Desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c3Desc.setBounds(20, 60, 210, 75);
        card3.add(c3Desc);

        JButton c3Btn = createPrimaryButton("Manage", 20, 145, 110, 32);
        c3Btn.addActionListener(e -> showFacilityRecordsMenu());
        card3.add(c3Btn);

        contentPanel.add(card3);

        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showPendingStaffCards() {
    clearContent();

    JLabel title = new JLabel("Pending Staff Applications");
    title.setFont(new Font("Segoe UI", Font.BOLD, 30));
    title.setForeground(new Color(40, 40, 40));
    title.setBounds(40, 25, 650, 45);
    contentPanel.add(title);

    JLabel subtitle = new JLabel("Staff accounts requesting approval under this " + facilityType.toLowerCase() + ".");
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    subtitle.setForeground(new Color(100, 100, 100));
    subtitle.setBounds(42, 70, 800, 30);
    contentPanel.add(subtitle);

    JPanel cardsPanel = createScrollCardsPanel();

    String query = "SELECT sp.username, sp.full_name, sp.gender, sp.department, sp.position, "
            + "sp.facility_type, sp.facility_username, sp.facility_name, sp.message, "
            + "sp.verification_status, u.status AS user_status "
            + "FROM staff_profiles sp "
            + "JOIN users u ON sp.username = u.username "
            + "WHERE sp.facility_username = ? "
            + "AND sp.facility_type = ? "
            + "AND sp.verification_status = 'pending' "
            + "ORDER BY sp.full_name ASC";

    loadStaffCards(query, cardsPanel, true);
}

private void showApprovedStaffCards() {
    clearContent();

    JLabel title = new JLabel("Approved Staff");
    title.setFont(new Font("Segoe UI", Font.BOLD, 30));
    title.setForeground(new Color(40, 40, 40));
    title.setBounds(40, 25, 650, 45);
    contentPanel.add(title);

    JLabel subtitle = new JLabel("Staff currently active under this " + facilityType.toLowerCase() + ".");
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    subtitle.setForeground(new Color(100, 100, 100));
    subtitle.setBounds(42, 70, 800, 30);
    contentPanel.add(subtitle);

    JPanel cardsPanel = createScrollCardsPanel();

    String query = "SELECT sp.username, sp.full_name, sp.gender, sp.department, sp.position, "
            + "sp.facility_type, sp.facility_username, sp.facility_name, sp.message, "
            + "sp.verification_status, u.status AS user_status "
            + "FROM staff_profiles sp "
            + "JOIN users u ON sp.username = u.username "
            + "WHERE sp.facility_username = ? "
            + "AND sp.facility_type = ? "
            + "AND sp.verification_status = 'approved' "
            + "ORDER BY sp.full_name ASC";

    loadStaffCards(query, cardsPanel, false);
    }   
    
    
    private void showPendingDoctorCards() {
        clearContent();

        JLabel title = new JLabel("Pending Doctor Applications");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Doctors requesting approval under this " + facilityType.toLowerCase() + ".");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 800, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT dr.id AS residency_id, dr.doctor_username, dr.residency_type, "
                + "dr.facility_type, dr.facility_name, dr.status AS residency_status, "
                + "dp.full_name, dp.prc_license_number, dp.prc_license_expiry, dp.specialty, "
                + "dp.email, dp.contact_number, dp.message, dp.verification_status, "
                + "u.status AS user_status, df.consultation_fee "
                + "FROM doctor_residencies dr "
                + "JOIN doctor_profiles dp ON dr.doctor_username = dp.username "
                + "JOIN users u ON dr.doctor_username = u.username "
                + "LEFT JOIN doctor_fees df ON dr.doctor_username = df.doctor_username "
                + "WHERE dr.facility_username = ? "
                + "AND dr.facility_type = ? "
                + "AND dr.status = 'pending' "
                + "ORDER BY dp.full_name ASC";

        loadDoctorCards(query, cardsPanel, true);
    }

    private void showApprovedDoctorCards() {
        clearContent();

        JLabel title = new JLabel("Approved Doctors");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Doctors currently active under this " + facilityType.toLowerCase() + ".");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 800, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT dr.id AS residency_id, dr.doctor_username, dr.residency_type, "
                + "dr.facility_type, dr.facility_name, dr.status AS residency_status, "
                + "dp.full_name, dp.prc_license_number, dp.prc_license_expiry, dp.specialty, "
                + "dp.email, dp.contact_number, dp.message, dp.verification_status, "
                + "u.status AS user_status, df.consultation_fee "
                + "FROM doctor_residencies dr "
                + "JOIN doctor_profiles dp ON dr.doctor_username = dp.username "
                + "JOIN users u ON dr.doctor_username = u.username "
                + "LEFT JOIN doctor_fees df ON dr.doctor_username = df.doctor_username "
                + "WHERE dr.facility_username = ? "
                + "AND dr.facility_type = ? "
                + "AND dr.status = 'active' "
                + "ORDER BY dp.full_name ASC";

        loadDoctorCards(query, cardsPanel, false);
    }

    private JPanel createScrollCardsPanel() {
        JPanel cardsPanel = new JPanel();
        cardsPanel.setLayout(new GridLayout(0, 2, 20, 20));
        cardsPanel.setBackground(contentPanel.getBackground());
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(cardsPanel);
        scrollPane.setBounds(40, 120, 860, 500);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);
        contentPanel.add(scrollPane);

        return cardsPanel;
    }
    
    
    private void loadStaffCards(String query, JPanel cardsPanel, boolean pendingMode) {
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, AppSession.loggedInUsername);
        pst.setString(2, facilityType);

        ResultSet rs = pst.executeQuery();

        boolean hasData = false;

        while (rs.next()) {
            hasData = true;

            JPanel card = createStaffCard(
                    rs.getString("username"),
                    rs.getString("full_name"),
                    rs.getString("gender"),
                    rs.getString("department"),
                    rs.getString("position"),
                    rs.getString("facility_type"),
                    rs.getString("facility_name"),
                    rs.getString("message"),
                    rs.getString("verification_status"),
                    rs.getString("user_status"),
                    pendingMode
            );

            cardsPanel.add(card);
        }

        if (!hasData) {
            JLabel noData = new JLabel(pendingMode
                    ? "No pending staff applications found."
                    : "No approved staff found.");
            noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
            noData.setForeground(new Color(100, 100, 100));
            noData.setBounds(45, 130, 600, 40);
            contentPanel.add(noData);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading staff: " + e.getMessage());
    }

    contentPanel.revalidate();
    contentPanel.repaint();
    }
    
    private JPanel createStaffCard(
        String staffUsername,
        String fullName,
        String gender,
        String department,
        String position,
        String facilityTypeValue,
        String facilityName,
        String message,
        String verificationStatus,
        String userStatus,
        boolean pendingMode
) {
    JPanel card = new JPanel(null);
    card.setPreferredSize(new Dimension(430, 375));
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 230)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
    ));

    JLabel lblName = new JLabel("<html><b>" + safe(fullName) + "</b></html>");
    lblName.setFont(new Font("Segoe UI", Font.BOLD, 18));
    lblName.setForeground(darkColor);
    lblName.setBounds(20, 12, 380, 55);
    card.add(lblName);

    JLabel lblUser = new JLabel("Username: " + safe(staffUsername));
    lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblUser.setBounds(20, 70, 390, 22);
    card.add(lblUser);

    JLabel lblGender = new JLabel("Gender: " + safe(gender));
    lblGender.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblGender.setBounds(20, 95, 390, 22);
    card.add(lblGender);

    JLabel lblDepartment = new JLabel("Department: " + safe(department));
    lblDepartment.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblDepartment.setBounds(20, 120, 390, 22);
    card.add(lblDepartment);

    JLabel lblPosition = new JLabel("Position: " + safe(position));
    lblPosition.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblPosition.setBounds(20, 145, 390, 22);
    card.add(lblPosition);

    JLabel lblStatus = new JLabel("Status: " + safe(verificationStatus));
    lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
    lblStatus.setForeground(getStatusColor(verificationStatus));
    lblStatus.setBounds(20, 170, 390, 22);
    card.add(lblStatus);

    JTextArea txtMsg = new JTextArea("Message: " + safe(message));
    txtMsg.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    txtMsg.setLineWrap(true);
    txtMsg.setWrapStyleWord(true);
    txtMsg.setEditable(false);
    txtMsg.setBackground(Color.WHITE);
    txtMsg.setBounds(20, 200, 390, 50);
    card.add(txtMsg);

    JButton btnDetails = createPrimaryButton("Details", 20, 265, 185, 32);
    btnDetails.addActionListener(e -> showStaffDetails(
            staffUsername, fullName, gender, department, position,
            facilityTypeValue, facilityName, message, verificationStatus, userStatus
    ));
    card.add(btnDetails);

    JButton btnDelete = createDangerButton("Delete Staff", 215, 265, 195, 32);
    btnDelete.addActionListener(e -> deleteStaff(staffUsername, fullName));
    card.add(btnDelete);

    if (pendingMode) {
        JButton btnApprove = createPrimaryButton("Approve", 20, 305, 185, 38);
        btnApprove.addActionListener(e -> approveStaff(staffUsername, fullName));
        card.add(btnApprove);

        JButton btnReject = createWarningButton("Reject", 215, 305, 195, 38);
        btnReject.addActionListener(e -> rejectStaff(staffUsername, fullName));
        card.add(btnReject);
    }

    return card;
    }
    
    
    
    
    private void approveStaff(String staffUsername, String fullName) {
    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Approve this staff account?\n\n" + fullName,
            "Confirm Staff Approval",
            JOptionPane.YES_NO_OPTION
    );

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    String updateStaff = "UPDATE staff_profiles SET verification_status = 'approved' "
            + "WHERE username = ? AND facility_username = ?";
    String updateUser = "UPDATE users SET status = 'approved' WHERE username = ?";

    try (Connection conn = DBConnection.getConnection()) {
        conn.setAutoCommit(false);

        try (PreparedStatement pstStaff = conn.prepareStatement(updateStaff);
             PreparedStatement pstUser = conn.prepareStatement(updateUser)) {

            pstStaff.setString(1, staffUsername);
            pstStaff.setString(2, AppSession.loggedInUsername);
            pstStaff.executeUpdate();

            pstUser.setString(1, staffUsername);
            pstUser.executeUpdate();

            NotificationService.send(
                    conn,
                    staffUsername,
                    AppSession.loggedInUsername,
                    facilityType,
                    "STAFF_APPROVED",
                    null,
                    "Staff Account Approved",
                    "Your staff account under this " + facilityType.toLowerCase()
                            + " has been approved."
            );

            conn.commit();

            JOptionPane.showMessageDialog(this, "Staff approved successfully.");
            showPendingStaffCards();

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error approving staff: " + e.getMessage());
    }
    }
    
    
    private void rejectStaff(String staffUsername, String fullName) {
    String reason = JOptionPane.showInputDialog(
            this,
            "Enter rejection reason for:\n" + fullName,
            "Reject Staff",
            JOptionPane.WARNING_MESSAGE
    );

    if (reason == null) {
        return;
    }

    reason = reason.trim();

    if (reason.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Rejection reason is required.");
        return;
    }

    String updateStaff = "UPDATE staff_profiles SET verification_status = 'rejected' "
            + "WHERE username = ? AND facility_username = ?";
    String updateUser = "UPDATE users SET status = 'rejected' WHERE username = ?";
    String insertReason = "INSERT INTO account_rejection_reasons "
            + "(username, account_type, rejected_by_username, rejected_by_role, reason) "
            + "VALUES (?, 'Staff', ?, ?, ?)";

    try (Connection conn = DBConnection.getConnection()) {
        conn.setAutoCommit(false);

        try (PreparedStatement pstStaff = conn.prepareStatement(updateStaff);
             PreparedStatement pstUser = conn.prepareStatement(updateUser);
             PreparedStatement pstReason = conn.prepareStatement(insertReason)) {

            pstStaff.setString(1, staffUsername);
            pstStaff.setString(2, AppSession.loggedInUsername);
            pstStaff.executeUpdate();

            pstUser.setString(1, staffUsername);
            pstUser.executeUpdate();

            pstReason.setString(1, staffUsername);
            pstReason.setString(2, AppSession.loggedInUsername);
            pstReason.setString(3, facilityType);
            pstReason.setString(4, reason);
            pstReason.executeUpdate();

            NotificationService.send(
                    conn,
                    staffUsername,
                    AppSession.loggedInUsername,
                    facilityType,
                    "STAFF_REJECTED",
                    null,
                    "Staff Account Rejected",
                    "Your staff account under this " + facilityType.toLowerCase()
                            + " was rejected.\n\nReason: " + reason
            );

            conn.commit();

            JOptionPane.showMessageDialog(this, "Staff rejected successfully.");
            showPendingStaffCards();

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error rejecting staff: " + e.getMessage());
    }
    }
    
    
    private void deleteStaff(String staffUsername, String fullName) {
    String reason = JOptionPane.showInputDialog(
            this,
            "Enter deletion reason for:\n" + fullName,
            "Delete Staff Account",
            JOptionPane.WARNING_MESSAGE
    );

    if (reason == null) {
        return;
    }

    reason = reason.trim();

    if (reason.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Deletion reason is required.");
        return;
    }

    int confirm = JOptionPane.showConfirmDialog(
            this,
            "This will mark the staff account as deleted.\n\nContinue?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
    );

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    String updateStaff = "UPDATE staff_profiles SET verification_status = 'deleted' "
            + "WHERE username = ? AND facility_username = ?";
    String updateUser = "UPDATE users SET status = 'deleted' WHERE username = ?";
    String insertReason = "INSERT INTO account_deletion_reasons "
            + "(username, account_type, deleted_by_username, deleted_by_role, reason) "
            + "VALUES (?, 'Staff', ?, ?, ?)";

    try (Connection conn = DBConnection.getConnection()) {
        conn.setAutoCommit(false);

        try (PreparedStatement pstStaff = conn.prepareStatement(updateStaff);
             PreparedStatement pstUser = conn.prepareStatement(updateUser);
             PreparedStatement pstReason = conn.prepareStatement(insertReason)) {

            pstStaff.setString(1, staffUsername);
            pstStaff.setString(2, AppSession.loggedInUsername);
            pstStaff.executeUpdate();

            pstUser.setString(1, staffUsername);
            pstUser.executeUpdate();

            pstReason.setString(1, staffUsername);
            pstReason.setString(2, AppSession.loggedInUsername);
            pstReason.setString(3, facilityType);
            pstReason.setString(4, reason);
            pstReason.executeUpdate();

            NotificationService.send(
                    conn,
                    staffUsername,
                    AppSession.loggedInUsername,
                    facilityType,
                    "STAFF_DELETED",
                    null,
                    "Staff Account Deleted",
                    "Your staff account under this " + facilityType.toLowerCase()
                            + " has been deleted.\n\nReason: " + reason
            );

            conn.commit();

            JOptionPane.showMessageDialog(this, "Staff account deleted successfully.");
            showApprovedStaffCards();

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error deleting staff: " + e.getMessage());
    }
    }
    
    
    private void showStaffDetails(
        String staffUsername,
        String fullName,
        String gender,
        String department,
        String position,
        String facilityTypeValue,
        String facilityName,
        String message,
        String verificationStatus,
        String userStatus
) {
    String details = "<html><body style='width:480px;'>"
            + "<center><h2>" + safe(fullName) + "</h2></center>"
            + "<b>Username:</b> " + safe(staffUsername) + "<br>"
            + "<b>Gender:</b> " + safe(gender) + "<br>"
            + "<b>Department:</b> " + safe(department) + "<br>"
            + "<b>Position:</b> " + safe(position) + "<br><br>"
            + "<b>Facility Type:</b> " + safe(facilityTypeValue) + "<br>"
            + "<b>Facility Name:</b> " + safe(facilityName) + "<br><br>"
            + "<b>Verification Status:</b> " + safe(verificationStatus) + "<br>"
            + "<b>User Account Status:</b> " + safe(userStatus) + "<br><br>"
            + "<b>Message / Notes:</b><br>" + safe(message)
            + "</body></html>";

    JOptionPane.showMessageDialog(this, details, "Staff Details", JOptionPane.INFORMATION_MESSAGE);
    }
    
    
    
    private void showEquipmentManagement() {
    clearContent();

    JLabel title = new JLabel("Equipment Management");
    title.setFont(new Font("Segoe UI", Font.BOLD, 30));
    title.setForeground(new Color(40, 40, 40));
    title.setBounds(40, 25, 650, 45);
    contentPanel.add(title);

    JLabel subtitle = new JLabel("Add and manage equipment available in this " + facilityType.toLowerCase() + ".");
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    subtitle.setForeground(new Color(100, 100, 100));
    subtitle.setBounds(42, 70, 800, 30);
    contentPanel.add(subtitle);

    JPanel formCard = createCard(40, 120, 860, 200);
    contentPanel.add(formCard);

    JLabel lblName = createSmallLabel("Equipment Name", 20, 15);
    formCard.add(lblName);

    JTextField txtName = createSmallTextField(20, 40, 250);
    formCard.add(txtName);

    JLabel lblCategory = createSmallLabel("Category", 300, 15);
    formCard.add(lblCategory);

    JTextField txtCategory = createSmallTextField(300, 40, 230);
    formCard.add(txtCategory);

    JLabel lblDepartment = createSmallLabel("Department", 560, 15);
    formCard.add(lblDepartment);

    JTextField txtDepartment = createSmallTextField(560, 40, 250);
    formCard.add(txtDepartment);

    JLabel lblStatus = createSmallLabel("Status", 20, 90);
    formCard.add(lblStatus);

    JComboBox<String> cmbStatus = new JComboBox<>();
    cmbStatus.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    cmbStatus.setBounds(20, 115, 250, 36);
    cmbStatus.addItem("Available");
    cmbStatus.addItem("Limited");
    cmbStatus.addItem("Unavailable");
    cmbStatus.addItem("Under Maintenance");
    formCard.add(cmbStatus);

    JLabel lblQuantity = createSmallLabel("Quantity", 300, 90);
    formCard.add(lblQuantity);

    JSpinner spinnerQuantity = new JSpinner(new SpinnerNumberModel(1, 0, 9999, 1));
    spinnerQuantity.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    spinnerQuantity.setBounds(300, 115, 230, 36);
    formCard.add(spinnerQuantity);

    JLabel lblDescription = createSmallLabel("Description", 560, 90);
    formCard.add(lblDescription);

    JTextArea txtDescription = new JTextArea();
    txtDescription.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    txtDescription.setLineWrap(true);
    txtDescription.setWrapStyleWord(true);

    JScrollPane descScroll = new JScrollPane(txtDescription);
    descScroll.setBounds(560, 115, 250, 45);
    formCard.add(descScroll);

    JButton btnAdd = createPrimaryButton("Add Equipment", 20, 160, 170, 32);
    btnAdd.addActionListener(e -> addEquipment(
            txtName.getText().trim(),
            txtCategory.getText().trim(),
            txtDepartment.getText().trim(),
            txtDescription.getText().trim(),
            cmbStatus.getSelectedItem().toString(),
            (Integer) spinnerQuantity.getValue()
    ));
    formCard.add(btnAdd);

    JButton btnClear = createSecondaryButton("Clear", 200, 160, 100, 32);
    btnClear.addActionListener(e -> {
        txtName.setText("");
        txtCategory.setText("");
        txtDepartment.setText("");
        txtDescription.setText("");
        cmbStatus.setSelectedIndex(0);
        spinnerQuantity.setValue(1);
    });
    formCard.add(btnClear);

    showEquipmentCards();

    contentPanel.revalidate();
    contentPanel.repaint();
    }
    
    private void showEquipmentCards() {
    JPanel cardsPanel = new JPanel();
    cardsPanel.setLayout(new GridLayout(0, 2, 20, 20));
    cardsPanel.setBackground(contentPanel.getBackground());
    cardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    JScrollPane scrollPane = new JScrollPane(cardsPanel);
    scrollPane.setBounds(40, 340, 860, 280);
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    scrollPane.setBorder(null);
    contentPanel.add(scrollPane);

    String query = "SELECT id, name, category, department, description, status, quantity "
            + "FROM facility_equipment "
            + "WHERE facility_username = ? "
            + "AND facility_type = ? "
            + "ORDER BY created_at DESC";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, AppSession.loggedInUsername);
        pst.setString(2, facilityType);

        ResultSet rs = pst.executeQuery();

        boolean hasData = false;

        while (rs.next()) {
            hasData = true;

            JPanel card = createEquipmentCard(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getString("department"),
                    rs.getString("description"),
                    rs.getString("status"),
                    rs.getInt("quantity")
            );

            cardsPanel.add(card);
        }

        if (!hasData) {
            JLabel noData = new JLabel("No equipment added yet.");
            noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
            noData.setForeground(new Color(100, 100, 100));
            noData.setBounds(45, 350, 500, 40);
            contentPanel.add(noData);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading equipment: " + e.getMessage());
    }
    }
    
    
    private JPanel createEquipmentCard(
        int equipmentId,
        String name,
        String category,
        String department,
        String description,
        String status,
        int quantity
) {
    JPanel card = new JPanel(null);
    card.setPreferredSize(new Dimension(400, 220));
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 230)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
    ));

    JLabel lblName = new JLabel("<html><b>" + safe(name) + "</b></html>");
    lblName.setFont(new Font("Segoe UI", Font.BOLD, 17));
    lblName.setForeground(darkColor);
    lblName.setBounds(20, 12, 350, 35);
    card.add(lblName);

    JLabel lblCategory = new JLabel("Category: " + safe(category));
    lblCategory.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblCategory.setBounds(20, 52, 360, 22);
    card.add(lblCategory);

    JLabel lblDepartment = new JLabel("Department: " + safe(department));
    lblDepartment.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblDepartment.setBounds(20, 77, 360, 22);
    card.add(lblDepartment);

    JLabel lblStatus = new JLabel("Status: " + safe(status));
    lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
    lblStatus.setForeground(getStatusColor(status));
    lblStatus.setBounds(20, 102, 360, 22);
    card.add(lblStatus);

    JLabel lblQuantity = new JLabel("Quantity: " + quantity);
    lblQuantity.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblQuantity.setBounds(20, 127, 360, 22);
    card.add(lblQuantity);

    JTextArea txtDesc = new JTextArea(safe(description));
    txtDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    txtDesc.setLineWrap(true);
    txtDesc.setWrapStyleWord(true);
    txtDesc.setEditable(false);
    txtDesc.setBackground(Color.WHITE);
    txtDesc.setBounds(20, 152, 250, 45);
    card.add(txtDesc);

    JButton btnDelete = createDangerButton("Delete", 285, 160, 95, 32);
    btnDelete.addActionListener(e -> deleteEquipment(equipmentId, name));
    card.add(btnDelete);

    return card;
    }
    
    private void addEquipment(
        String name,
        String category,
        String department,
        String description,
        String status,
        int quantity
) {
    if (name.isEmpty() || category.isEmpty() || department.isEmpty()
            || description.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please complete all equipment fields.");
        return;
    }

    String facilityName = getCurrentFacilityName();

    if (facilityName.equals("N/A")) {
        JOptionPane.showMessageDialog(this, "Unable to identify facility name.");
        return;
    }

    String query = "INSERT INTO facility_equipment "
            + "(facility_type, facility_username, facility_name, name, category, department, description, status, quantity) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, facilityType);
        pst.setString(2, AppSession.loggedInUsername);
        pst.setString(3, facilityName);
        pst.setString(4, name);
        pst.setString(5, category);
        pst.setString(6, department);
        pst.setString(7, description);
        pst.setString(8, status);
        pst.setInt(9, quantity);

        pst.executeUpdate();

        JOptionPane.showMessageDialog(this, "Equipment added successfully.");
        showEquipmentManagement();

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error adding equipment: " + e.getMessage());
    }
    }
    
    private void deleteEquipment(int equipmentId, String equipmentName) {
    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete this equipment?\n\n" + equipmentName,
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
    );

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    String query = "DELETE FROM facility_equipment "
            + "WHERE id = ? "
            + "AND facility_username = ? "
            + "AND facility_type = ?";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setInt(1, equipmentId);
        pst.setString(2, AppSession.loggedInUsername);
        pst.setString(3, facilityType);

        pst.executeUpdate();

        JOptionPane.showMessageDialog(this, "Equipment deleted successfully.");
        showEquipmentManagement();

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error deleting equipment: " + e.getMessage());
    }
    }
    
    
    
    private void loadDoctorCards(String query, JPanel cardsPanel, boolean pendingMode) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            pst.setString(2, facilityType);

            ResultSet rs = pst.executeQuery();

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;

                JPanel card = createDoctorCard(
                        rs.getInt("residency_id"),
                        rs.getString("doctor_username"),
                        rs.getString("full_name"),
                        rs.getString("residency_type"),
                        rs.getString("residency_status"),
                        rs.getString("prc_license_number"),
                        rs.getString("prc_license_expiry"),
                        rs.getString("specialty"),
                        rs.getString("email"),
                        rs.getString("contact_number"),
                        rs.getString("message"),
                        rs.getString("verification_status"),
                        rs.getString("user_status"),
                        rs.getDouble("consultation_fee"),
                        pendingMode
                );

                cardsPanel.add(card);
            }

            if (!hasData) {
                JLabel noData = new JLabel(pendingMode
                        ? "No pending doctor applications found."
                        : "No approved doctors found.");
                noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
                noData.setForeground(new Color(100, 100, 100));
                noData.setBounds(45, 130, 600, 40);
                contentPanel.add(noData);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading doctors: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createDoctorCard(
            int residencyId,
            String doctorUsername,
            String fullName,
            String residencyType,
            String residencyStatus,
            String prcLicense,
            String prcExpiry,
            String specialty,
            String email,
            String contact,
            String message,
            String verificationStatus,
            String userStatus,
            double consultationFee,
            boolean pendingMode
    ) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(430, 375));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblName = new JLabel("<html><b>Dr. " + safe(fullName) + "</b></html>");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblName.setForeground(darkColor);
        lblName.setBounds(20, 12, 380, 55);
        card.add(lblName);

        JLabel lblUser = new JLabel("Username: " + safe(doctorUsername));
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUser.setBounds(20, 70, 390, 22);
        card.add(lblUser);

        JLabel lblSpecialty = new JLabel("Specialty: " + safe(specialty));
        lblSpecialty.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSpecialty.setBounds(20, 95, 390, 22);
        card.add(lblSpecialty);

        JLabel lblResidency = new JLabel("Residency: " + safe(residencyType));
        lblResidency.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblResidency.setBounds(20, 120, 390, 22);
        card.add(lblResidency);

        JLabel lblStatus = new JLabel("Status: " + safe(residencyStatus));
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatus.setForeground(getStatusColor(residencyStatus));
        lblStatus.setBounds(20, 145, 390, 22);
        card.add(lblStatus);

        JLabel lblFee = new JLabel("Consultation Fee: PHP " + String.format("%.2f", consultationFee));
        lblFee.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblFee.setBounds(20, 170, 390, 22);
        card.add(lblFee);

        JTextArea txtMsg = new JTextArea("Message: " + safe(message));
        txtMsg.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtMsg.setLineWrap(true);
        txtMsg.setWrapStyleWord(true);
        txtMsg.setEditable(false);
        txtMsg.setBackground(Color.WHITE);
        txtMsg.setBounds(20, 200, 390, 50);
        card.add(txtMsg);

        JButton btnDetails = createPrimaryButton("Details", 20, 265, 185, 32);
        btnDetails.addActionListener(e -> showDoctorDetails(
                doctorUsername, fullName, residencyType, residencyStatus,
                prcLicense, prcExpiry, specialty, email, contact, message,
                verificationStatus, userStatus, consultationFee
        ));
        card.add(btnDetails);

        JButton btnDelete = createDangerButton("Delete From " + facilityType, 215, 265, 195, 32);
        btnDelete.addActionListener(e -> deleteDoctorResidency(residencyId, doctorUsername, fullName));
        card.add(btnDelete);

        if (pendingMode) {
            JButton btnApprove = createPrimaryButton("Approve", 20, 305, 185, 38);
            btnApprove.addActionListener(e -> approveDoctorResidency(residencyId, doctorUsername, fullName));
            card.add(btnApprove);

            JButton btnReject = createWarningButton("Reject", 215, 305, 195, 38);
            btnReject.addActionListener(e -> rejectDoctorResidency(residencyId, doctorUsername, fullName));
            card.add(btnReject);
        }

        return card;
    }

    private void approveDoctorResidency(int residencyId, String doctorUsername, String fullName) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Approve doctor under this " + facilityType.toLowerCase() + "?\n\nDr. " + fullName,
                "Confirm Doctor Approval",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String updateResidency = "UPDATE doctor_residencies SET status = 'active' "
                + "WHERE id = ? AND facility_username = ?";
        String updateDoctor = "UPDATE doctor_profiles SET verification_status = 'approved' WHERE username = ?";
        String updateUser = "UPDATE users SET status = 'approved' WHERE username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstRes = conn.prepareStatement(updateResidency);
                 PreparedStatement pstDoctor = conn.prepareStatement(updateDoctor);
                 PreparedStatement pstUser = conn.prepareStatement(updateUser)) {

                pstRes.setInt(1, residencyId);
                pstRes.setString(2, AppSession.loggedInUsername);
                pstRes.executeUpdate();

                pstDoctor.setString(1, doctorUsername);
                pstDoctor.executeUpdate();

                pstUser.setString(1, doctorUsername);
                pstUser.executeUpdate();

                NotificationService.send(
                        conn,
                        doctorUsername,
                        AppSession.loggedInUsername,
                        facilityType,
                        "DOCTOR_APPROVED",
                        residencyId,
                        "Doctor Residency Approved",
                        "Your doctor residency application under this " + facilityType.toLowerCase()
                                + " has been approved."
                );

                conn.commit();

                JOptionPane.showMessageDialog(this, "Doctor approved successfully.");
                showPendingDoctorCards();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error approving doctor: " + e.getMessage());
        }
    }

    private void rejectDoctorResidency(int residencyId, String doctorUsername, String fullName) {
        String reason = JOptionPane.showInputDialog(
                this,
                "Enter rejection reason for:\nDr. " + fullName,
                "Reject Doctor",
                JOptionPane.WARNING_MESSAGE
        );

        if (reason == null) {
            return;
        }

        reason = reason.trim();

        if (reason.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Rejection reason is required.");
            return;
        }

        String updateResidency = "UPDATE doctor_residencies SET status = 'rejected' "
                + "WHERE id = ? AND facility_username = ?";
        String insertReason = "INSERT INTO account_rejection_reasons "
                + "(username, account_type, rejected_by_username, rejected_by_role, reason) "
                + "VALUES (?, 'Doctor', ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstRes = conn.prepareStatement(updateResidency);
                 PreparedStatement pstReason = conn.prepareStatement(insertReason)) {

                pstRes.setInt(1, residencyId);
                pstRes.setString(2, AppSession.loggedInUsername);
                pstRes.executeUpdate();

                pstReason.setString(1, doctorUsername);
                pstReason.setString(2, AppSession.loggedInUsername);
                pstReason.setString(3, facilityType);
                pstReason.setString(4, reason);
                pstReason.executeUpdate();

                updateDoctorOverallStatus(conn, doctorUsername, "rejected");

                NotificationService.send(
                        conn,
                        doctorUsername,
                        AppSession.loggedInUsername,
                        facilityType,
                        "DOCTOR_REJECTED",
                        residencyId,
                        "Doctor Residency Rejected",
                        "Your doctor residency application under this " + facilityType.toLowerCase()
                                + " was rejected.\n\nReason: " + reason
                );

                conn.commit();

                JOptionPane.showMessageDialog(this, "Doctor rejected successfully.");
                showPendingDoctorCards();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error rejecting doctor: " + e.getMessage());
        }
    }

    private void deleteDoctorResidency(int residencyId, String doctorUsername, String fullName) {
        String reason = JOptionPane.showInputDialog(
                this,
                "Enter deletion/removal reason for:\nDr. " + fullName,
                "Delete Doctor From " + facilityType,
                JOptionPane.WARNING_MESSAGE
        );

        if (reason == null) {
            return;
        }

        reason = reason.trim();

        if (reason.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Deletion reason is required.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "This will remove the doctor from this " + facilityType.toLowerCase()
                        + " only.\n\nContinue?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String updateResidency = "UPDATE doctor_residencies SET status = 'deleted' "
                + "WHERE id = ? AND facility_username = ?";
        String insertReason = "INSERT INTO account_deletion_reasons "
                + "(username, account_type, deleted_by_username, deleted_by_role, reason) "
                + "VALUES (?, 'Doctor', ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstRes = conn.prepareStatement(updateResidency);
                 PreparedStatement pstReason = conn.prepareStatement(insertReason)) {

                pstRes.setInt(1, residencyId);
                pstRes.setString(2, AppSession.loggedInUsername);
                pstRes.executeUpdate();

                pstReason.setString(1, doctorUsername);
                pstReason.setString(2, AppSession.loggedInUsername);
                pstReason.setString(3, facilityType);
                pstReason.setString(4, reason);
                pstReason.executeUpdate();

                updateDoctorOverallStatus(conn, doctorUsername, "deleted");

                NotificationService.send(
                        conn,
                        doctorUsername,
                        AppSession.loggedInUsername,
                        facilityType,
                        "DOCTOR_DELETED_FROM_FACILITY",
                        residencyId,
                        "Doctor Removed From " + facilityType,
                        "You have been removed from this " + facilityType.toLowerCase()
                                + ".\n\nReason: " + reason
                );

                conn.commit();

                JOptionPane.showMessageDialog(this, "Doctor removed from this " + facilityType.toLowerCase() + ".");
                showApprovedDoctorCards();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting doctor: " + e.getMessage());
        }
    }
    
    
    private void showServicesManagement() {
    clearContent();

    JLabel title = new JLabel("Services Management");
    title.setFont(new Font("Segoe UI", Font.BOLD, 30));
    title.setForeground(new Color(40, 40, 40));
    title.setBounds(40, 25, 650, 45);
    contentPanel.add(title);

    JLabel subtitle = new JLabel("Add and manage services offered by this " + facilityType.toLowerCase() + ".");
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    subtitle.setForeground(new Color(100, 100, 100));
    subtitle.setBounds(42, 70, 800, 30);
    contentPanel.add(subtitle);

    JPanel formCard = createCard(40, 120, 860, 200);
    contentPanel.add(formCard);

    JLabel lblName = createSmallLabel("Service Name", 20, 15);
    formCard.add(lblName);

    JTextField txtName = createSmallTextField(20, 40, 250);
    formCard.add(txtName);

    JLabel lblCategory = createSmallLabel("Category", 300, 15);
    formCard.add(lblCategory);

    JTextField txtCategory = createSmallTextField(300, 40, 230);
    formCard.add(txtCategory);

    JLabel lblDepartment = createSmallLabel("Department", 560, 15);
    formCard.add(lblDepartment);

    JTextField txtDepartment = createSmallTextField(560, 40, 250);
    formCard.add(txtDepartment);

    JLabel lblStatus = createSmallLabel("Status", 20, 90);
    formCard.add(lblStatus);

    JComboBox<String> cmbStatus = new JComboBox<>();
    cmbStatus.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    cmbStatus.setBounds(20, 115, 250, 36);
    cmbStatus.addItem("Available");
    cmbStatus.addItem("Limited");
    cmbStatus.addItem("Unavailable");
    formCard.add(cmbStatus);

    JLabel lblDays = createSmallLabel("Available Days", 300, 90);
    formCard.add(lblDays);

    JTextField txtAvailableDays = createSmallTextField(300, 115, 230);
    txtAvailableDays.setToolTipText("Example: Monday to Saturday or 24/7");
    formCard.add(txtAvailableDays);

    JLabel lblDescription = createSmallLabel("Description", 560, 90);
    formCard.add(lblDescription);

    JTextArea txtDescription = new JTextArea();
    txtDescription.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    txtDescription.setLineWrap(true);
    txtDescription.setWrapStyleWord(true);

    JScrollPane descScroll = new JScrollPane(txtDescription);
    descScroll.setBounds(560, 115, 250, 45);
    formCard.add(descScroll);

    JButton btnAdd = createPrimaryButton("Add Service", 20, 160, 160, 32);
    btnAdd.addActionListener(e -> addService(
            txtName.getText().trim(),
            txtCategory.getText().trim(),
            txtDepartment.getText().trim(),
            txtDescription.getText().trim(),
            cmbStatus.getSelectedItem().toString(),
            txtAvailableDays.getText().trim()
    ));
    formCard.add(btnAdd);

    JButton btnClear = createSecondaryButton("Clear", 190, 160, 100, 32);
    btnClear.addActionListener(e -> {
        txtName.setText("");
        txtCategory.setText("");
        txtDepartment.setText("");
        txtAvailableDays.setText("");
        txtDescription.setText("");
        cmbStatus.setSelectedIndex(0);
    });
    formCard.add(btnClear);

    showServiceCards();

    contentPanel.revalidate();
    contentPanel.repaint();
    }
    
    
    private void showServiceCards() {
    JPanel cardsPanel = new JPanel();
    cardsPanel.setLayout(new GridLayout(0, 2, 20, 20));
    cardsPanel.setBackground(contentPanel.getBackground());
    cardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    JScrollPane scrollPane = new JScrollPane(cardsPanel);
    scrollPane.setBounds(40, 340, 860, 280);
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    scrollPane.setBorder(null);
    contentPanel.add(scrollPane);

    String query = "SELECT id, name, category, department, description, status, available_days "
            + "FROM facility_services "
            + "WHERE facility_username = ? "
            + "AND facility_type = ? "
            + "ORDER BY created_at DESC";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, AppSession.loggedInUsername);
        pst.setString(2, facilityType);

        ResultSet rs = pst.executeQuery();

        boolean hasData = false;

        while (rs.next()) {
            hasData = true;

            JPanel card = createServiceCard(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("category"),
                    rs.getString("department"),
                    rs.getString("description"),
                    rs.getString("status"),
                    rs.getString("available_days")
            );

            cardsPanel.add(card);
        }

        if (!hasData) {
            JLabel noData = new JLabel("No services added yet.");
            noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
            noData.setForeground(new Color(100, 100, 100));
            noData.setBounds(45, 350, 500, 40);
            contentPanel.add(noData);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading services: " + e.getMessage());
    }
    }
    
    
    private JPanel createServiceCard(
        int serviceId,
        String name,
        String category,
        String department,
        String description,
        String status,
        String availableDays
    ) {
    JPanel card = new JPanel(null);
    card.setPreferredSize(new Dimension(400, 220));
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 230)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
    ));

    JLabel lblName = new JLabel("<html><b>" + safe(name) + "</b></html>");
    lblName.setFont(new Font("Segoe UI", Font.BOLD, 17));
    lblName.setForeground(darkColor);
    lblName.setBounds(20, 12, 350, 35);
    card.add(lblName);

    JLabel lblCategory = new JLabel("Category: " + safe(category));
    lblCategory.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblCategory.setBounds(20, 52, 360, 22);
    card.add(lblCategory);

    JLabel lblDepartment = new JLabel("Department: " + safe(department));
    lblDepartment.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblDepartment.setBounds(20, 77, 360, 22);
    card.add(lblDepartment);

    JLabel lblStatus = new JLabel("Status: " + safe(status));
    lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
    lblStatus.setForeground(getStatusColor(status));
    lblStatus.setBounds(20, 102, 360, 22);
    card.add(lblStatus);

    JLabel lblDays = new JLabel("Available Days: " + safe(availableDays));
    lblDays.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblDays.setBounds(20, 127, 360, 22);
    card.add(lblDays);

    JTextArea txtDesc = new JTextArea(safe(description));
    txtDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    txtDesc.setLineWrap(true);
    txtDesc.setWrapStyleWord(true);
    txtDesc.setEditable(false);
    txtDesc.setBackground(Color.WHITE);
    txtDesc.setBounds(20, 152, 250, 45);
    card.add(txtDesc);

    JButton btnDelete = createDangerButton("Delete", 285, 160, 95, 32);
    btnDelete.addActionListener(e -> deleteService(serviceId, name));
    card.add(btnDelete);

    return card;
    }
    
    private void updateDoctorOverallStatus(Connection conn, String doctorUsername, String fallbackStatus) throws SQLException {
        String countQuery = "SELECT "
                + "SUM(CASE WHEN status = 'active' THEN 1 ELSE 0 END) AS active_count, "
                + "SUM(CASE WHEN status = 'pending' THEN 1 ELSE 0 END) AS pending_count "
                + "FROM doctor_residencies "
                + "WHERE doctor_username = ?";

        int activeCount = 0;
        int pendingCount = 0;

        try (PreparedStatement pst = conn.prepareStatement(countQuery)) {
            pst.setString(1, doctorUsername);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                activeCount = rs.getInt("active_count");
                pendingCount = rs.getInt("pending_count");
            }
        }

        String finalUserStatus;
        String finalDoctorStatus;

        if (activeCount > 0) {
            finalUserStatus = "approved";
            finalDoctorStatus = "approved";
        } else if (pendingCount > 0) {
            finalUserStatus = "pending";
            finalDoctorStatus = "pending";
        } else {
            finalUserStatus = fallbackStatus;
            finalDoctorStatus = fallbackStatus;
        }

        String updateDoctor = "UPDATE doctor_profiles SET verification_status = ? WHERE username = ?";
        String updateUser = "UPDATE users SET status = ? WHERE username = ?";

        try (PreparedStatement pstDoctor = conn.prepareStatement(updateDoctor);
             PreparedStatement pstUser = conn.prepareStatement(updateUser)) {

            pstDoctor.setString(1, finalDoctorStatus);
            pstDoctor.setString(2, doctorUsername);
            pstDoctor.executeUpdate();

            pstUser.setString(1, finalUserStatus);
            pstUser.setString(2, doctorUsername);
            pstUser.executeUpdate();
        }
    }
    
    private void addService(
        String name,
        String category,
        String department,
        String description,
        String status,
        String availableDays
) {
    if (name.isEmpty() || category.isEmpty() || department.isEmpty()
            || description.isEmpty() || availableDays.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please complete all service fields.");
        return;
    }

    String facilityName = getCurrentFacilityName();

    if (facilityName.equals("N/A")) {
        JOptionPane.showMessageDialog(this, "Unable to identify facility name.");
        return;
    }

    String query = "INSERT INTO facility_services "
            + "(facility_type, facility_username, facility_name, name, category, department, description, status, available_days) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, facilityType);
        pst.setString(2, AppSession.loggedInUsername);
        pst.setString(3, facilityName);
        pst.setString(4, name);
        pst.setString(5, category);
        pst.setString(6, department);
        pst.setString(7, description);
        pst.setString(8, status);
        pst.setString(9, availableDays);

        pst.executeUpdate();

        JOptionPane.showMessageDialog(this, "Service added successfully.");
        showServicesManagement();

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error adding service: " + e.getMessage());
    }
    }
    
    
    private void deleteService(int serviceId, String serviceName) {
    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete this service?\n\n" + serviceName,
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
    );

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    String query = "DELETE FROM facility_services "
            + "WHERE id = ? "
            + "AND facility_username = ? "
            + "AND facility_type = ?";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setInt(1, serviceId);
        pst.setString(2, AppSession.loggedInUsername);
        pst.setString(3, facilityType);

        pst.executeUpdate();

        JOptionPane.showMessageDialog(this, "Service deleted successfully.");
        showServicesManagement();

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error deleting service: " + e.getMessage());
    }
    }
    
    private JLabel createSmallLabel(String text, int x, int y) {
    JLabel label = new JLabel(text);
    label.setFont(new Font("Segoe UI", Font.BOLD, 12));
    label.setForeground(new Color(50, 50, 50));
    label.setBounds(x, y, 250, 22);
    return label;
}

private JTextField createSmallTextField(int x, int y, int w) {
    JTextField field = new JTextField();
    field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    field.setBounds(x, y, w, 36);
    return field;
}

private JButton createSecondaryButton(String text, int x, int y, int w, int h) {
    JButton button = new JButton(text);
    button.setFont(new Font("Segoe UI", Font.BOLD, 13));
    button.setForeground(darkColor);
    button.setBackground(Color.WHITE);
    button.setFocusPainted(false);
    button.setBounds(x, y, w, h);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    return button;
}

private String getCurrentFacilityName() {
    String query;

    if (facilityType.equalsIgnoreCase("Hospital")) {
        query = "SELECT display_name AS facility_name FROM hospitals WHERE username = ?";
    } else {
        query = "SELECT clinic_name AS facility_name FROM clinics WHERE username = ?";
    }

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, AppSession.loggedInUsername);

        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            return safe(rs.getString("facility_name"));
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return "N/A";
    }
    
    private void showEventsManagement() {
    clearContent();

    JLabel title = new JLabel("Events Management");
    title.setFont(new Font("Segoe UI", Font.BOLD, 30));
    title.setForeground(new Color(40, 40, 40));
    title.setBounds(40, 25, 650, 45);
    contentPanel.add(title);

    JLabel subtitle = new JLabel("Add and manage public events or announcements for this " + facilityType.toLowerCase() + ".");
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    subtitle.setForeground(new Color(100, 100, 100));
    subtitle.setBounds(42, 70, 820, 30);
    contentPanel.add(subtitle);

    JPanel formCard = createCard(40, 120, 860, 230);
    contentPanel.add(formCard);

    JLabel lblName = createSmallLabel("Event Name", 20, 15);
    formCard.add(lblName);

    JTextField txtEventName = createSmallTextField(20, 40, 250);
    formCard.add(txtEventName);

    JLabel lblAddress = createSmallLabel("Event Address", 300, 15);
    formCard.add(lblAddress);

    JTextField txtAddress = createSmallTextField(300, 40, 230);
    formCard.add(txtAddress);

    JLabel lblDate = createSmallLabel("Event Date", 560, 15);
    formCard.add(lblDate);

    medflow.components.DateChooserPanel eventDateChooser = new medflow.components.DateChooserPanel();
    eventDateChooser.setBounds(560, 40, 320, 45);
    formCard.add(eventDateChooser);

    JLabel lblOpening = createSmallLabel("Opening Time", 20, 95);
    formCard.add(lblOpening);

    Choice choiceOpening = createTimeChoice();
    choiceOpening.setBounds(20, 125, 250, 32);
    formCard.add(choiceOpening);

    JLabel lblClosing = createSmallLabel("Closing Time", 300, 95);
    formCard.add(lblClosing);

    Choice choiceClosing = createTimeChoice();
    choiceClosing.setBounds(300, 125, 230, 32);
    formCard.add(choiceClosing);

    JLabel lblRequirements = createSmallLabel("Requirements", 560, 95);
    formCard.add(lblRequirements);

    JTextField txtRequirements = createSmallTextField(560, 125, 250);
    txtRequirements.setToolTipText("Example: Valid ID, Pre-registration, None");
    formCard.add(txtRequirements);

    JLabel lblDescription = createSmallLabel("Description", 20, 160);
    formCard.add(lblDescription);

    JTextArea txtDescription = new JTextArea();
    txtDescription.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    txtDescription.setLineWrap(true);
    txtDescription.setWrapStyleWord(true);

    JScrollPane descScroll = new JScrollPane(txtDescription);
    descScroll.setBounds(20, 185, 510, 35);
    formCard.add(descScroll);

    JButton btnAdd = createPrimaryButton("Add Event", 560, 185, 130, 32);
    btnAdd.addActionListener(e -> addEvent(
            txtEventName.getText().trim(),
            txtAddress.getText().trim(),
            choiceOpening.getSelectedItem(),
            choiceClosing.getSelectedItem(),
            eventDateChooser.getSelectedDate(),
            txtRequirements.getText().trim(),
            txtDescription.getText().trim()
    ));
    formCard.add(btnAdd);

    JButton btnClear = createSecondaryButton("Clear", 700, 185, 100, 32);
    btnClear.addActionListener(e -> {
        txtEventName.setText("");
        txtAddress.setText("");
        txtRequirements.setText("");
        txtDescription.setText("");
        choiceOpening.select(0);
        choiceClosing.select(0);
    });
    formCard.add(btnClear);

    showEventCards();

    contentPanel.revalidate();
    contentPanel.repaint();
    }
    
    private void showEventCards() {
    JPanel cardsPanel = new JPanel();
    cardsPanel.setLayout(new GridLayout(0, 2, 20, 20));
    cardsPanel.setBackground(contentPanel.getBackground());
    cardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    JScrollPane scrollPane = new JScrollPane(cardsPanel);
    scrollPane.setBounds(40, 370, 860, 250);
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    scrollPane.setBorder(null);
    contentPanel.add(scrollPane);

    String query = "SELECT id, event_name, address, opening_time, closing_time, event_date, "
            + "requirements, description "
            + "FROM facility_events "
            + "WHERE facility_username = ? "
            + "AND facility_type = ? "
            + "ORDER BY created_at DESC";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, AppSession.loggedInUsername);
        pst.setString(2, facilityType);

        ResultSet rs = pst.executeQuery();

        boolean hasData = false;

        while (rs.next()) {
            hasData = true;

            JPanel card = createEventCard(
                    rs.getInt("id"),
                    rs.getString("event_name"),
                    rs.getString("address"),
                    rs.getString("opening_time"),
                    rs.getString("closing_time"),
                    rs.getString("event_date"),
                    rs.getString("requirements"),
                    rs.getString("description")
            );

            cardsPanel.add(card);
        }

        if (!hasData) {
            JLabel noData = new JLabel("No events added yet.");
            noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
            noData.setForeground(new Color(100, 100, 100));
            noData.setBounds(45, 380, 500, 40);
            contentPanel.add(noData);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading events: " + e.getMessage());
    }
    }
    
    private JPanel createEventCard(
        int eventId,
        String eventName,
        String address,
        String openingTime,
        String closingTime,
        String eventDate,
        String requirements,
        String description
) {
    JPanel card = new JPanel(null);
    card.setPreferredSize(new Dimension(400, 230));
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 230)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
    ));

    JLabel lblName = new JLabel("<html><b>" + safe(eventName) + "</b></html>");
    lblName.setFont(new Font("Segoe UI", Font.BOLD, 17));
    lblName.setForeground(darkColor);
    lblName.setBounds(20, 12, 350, 35);
    card.add(lblName);

    JLabel lblDate = new JLabel("Date: " + safe(eventDate));
    lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblDate.setBounds(20, 52, 360, 22);
    card.add(lblDate);

    JLabel lblTime = new JLabel("Time: " + safe(openingTime) + " - " + safe(closingTime));
    lblTime.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblTime.setBounds(20, 77, 360, 22);
    card.add(lblTime);

    JLabel lblAddress = new JLabel("<html>Address: " + safe(address) + "</html>");
    lblAddress.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblAddress.setBounds(20, 102, 360, 35);
    card.add(lblAddress);

    JLabel lblReq = new JLabel("Requirements: " + safe(requirements));
    lblReq.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblReq.setBounds(20, 140, 360, 22);
    card.add(lblReq);

    JTextArea txtDesc = new JTextArea(safe(description));
    txtDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    txtDesc.setLineWrap(true);
    txtDesc.setWrapStyleWord(true);
    txtDesc.setEditable(false);
    txtDesc.setBackground(Color.WHITE);
    txtDesc.setBounds(20, 165, 250, 45);
    card.add(txtDesc);

    JButton btnDelete = createDangerButton("Delete", 285, 172, 95, 32);
    btnDelete.addActionListener(e -> deleteEvent(eventId, eventName));
    card.add(btnDelete);

    return card;

    }
    
    private void addEvent(
        String eventName,
        String address,
        String openingTime,
        String closingTime,
        String eventDate,
        String requirements,
        String description
) {
    if (eventName.isEmpty() || address.isEmpty() || eventDate.isEmpty()
            || requirements.isEmpty() || description.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please complete all event fields.");
        return;
    }

    String facilityName = getCurrentFacilityName();

    if (facilityName.equals("N/A")) {
        JOptionPane.showMessageDialog(this, "Unable to identify facility name.");
        return;
    }

    String query = "INSERT INTO facility_events "
            + "(facility_type, facility_username, facility_name, event_name, address, "
            + "opening_time, closing_time, event_date, requirements, description) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, facilityType);
        pst.setString(2, AppSession.loggedInUsername);
        pst.setString(3, facilityName);
        pst.setString(4, eventName);
        pst.setString(5, address);
        pst.setString(6, openingTime);
        pst.setString(7, closingTime);
        pst.setString(8, eventDate);
        pst.setString(9, requirements);
        pst.setString(10, description);

        pst.executeUpdate();

        JOptionPane.showMessageDialog(this, "Event added successfully.");
        showEventsManagement();

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error adding event: " + e.getMessage());
    }

    }
    
    private void deleteEvent(int eventId, String eventName) {
    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete this event?\n\n" + eventName,
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
    );

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    String query = "DELETE FROM facility_events "
            + "WHERE id = ? "
            + "AND facility_username = ? "
            + "AND facility_type = ?";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setInt(1, eventId);
        pst.setString(2, AppSession.loggedInUsername);
        pst.setString(3, facilityType);

        pst.executeUpdate();

        JOptionPane.showMessageDialog(this, "Event deleted successfully.");
        showEventsManagement();

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error deleting event: " + e.getMessage());
    }

    }
    
    
    private Choice createTimeChoice() {
    Choice choice = new Choice();
    choice.setFont(new Font("Segoe UI", Font.PLAIN, 14));

    String[] times = {
        "06:00 AM", "06:30 AM",
        "07:00 AM", "07:30 AM",
        "08:00 AM", "08:30 AM",
        "09:00 AM", "09:30 AM",
        "10:00 AM", "10:30 AM",
        "11:00 AM", "11:30 AM",
        "12:00 PM", "12:30 PM",
        "01:00 PM", "01:30 PM",
        "02:00 PM", "02:30 PM",
        "03:00 PM", "03:30 PM",
        "04:00 PM", "04:30 PM",
        "05:00 PM", "05:30 PM",
        "06:00 PM", "06:30 PM",
        "07:00 PM", "07:30 PM",
        "08:00 PM"
    };

    for (String time : times) {
        choice.add(time);
    }

    return choice;
    }
    
    

    private void showDoctorDetails(
            String doctorUsername,
            String fullName,
            String residencyType,
            String residencyStatus,
            String prcLicense,
            String prcExpiry,
            String specialty,
            String email,
            String contact,
            String message,
            String verificationStatus,
            String userStatus,
            double consultationFee
    ) {
        String details = "<html><body style='width:480px;'>"
                + "<center><h2>Dr. " + safe(fullName) + "</h2></center>"
                + "<b>Username:</b> " + safe(doctorUsername) + "<br>"
                + "<b>Specialty:</b> " + safe(specialty) + "<br>"
                + "<b>Consultation Fee:</b> PHP " + String.format("%.2f", consultationFee) + "<br><br>"
                + "<b>PRC License Number:</b> " + safe(prcLicense) + "<br>"
                + "<b>PRC License Expiry:</b> " + safe(prcExpiry) + "<br><br>"
                + "<b>Residency Type:</b> " + safe(residencyType) + "<br>"
                + "<b>Residency Status:</b> " + safe(residencyStatus) + "<br>"
                + "<b>Doctor Verification Status:</b> " + safe(verificationStatus) + "<br>"
                + "<b>User Account Status:</b> " + safe(userStatus) + "<br><br>"
                + "<b>Email:</b> " + safe(email) + "<br>"
                + "<b>Contact:</b> " + safe(contact) + "<br><br>"
                + "<b>Message / Notes:</b><br>" + safe(message)
                + "</body></html>";

        JOptionPane.showMessageDialog(this, details, "Doctor Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private JButton createDangerButton(String text, int x, int y, int w, int h) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(153, 27, 27));
        button.setFocusPainted(false);
        button.setBounds(x, y, w, h);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createWarningButton(String text, int x, int y, int w, int h) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(217, 119, 6));
        button.setFocusPainted(false);
        button.setBounds(x, y, w, h);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private Color getStatusColor(String status) {
        if (status == null) {
            return new Color(100, 100, 100);
        }

        switch (status.toLowerCase()) {
            case "active":
            case "approved":
                return new Color(22, 163, 74);

            case "pending":
                return new Color(217, 119, 6);

            case "rejected":
            case "deleted":
                return new Color(153, 27, 27);

            default:
                return new Color(100, 100, 100);
        }
    }
    
    
    private void showFacilityRecordsMenu() {
        clearContent();

        JLabel title = new JLabel("Facility Records");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 35, 600, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Manage services, equipment, and events for this " + facilityType.toLowerCase() + ".");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 80, 800, 30);
        contentPanel.add(subtitle);

        JPanel servicesCard = createCard(40, 150, 260, 190);
        JLabel sTitle = new JLabel("Services");
        sTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sTitle.setBounds(20, 20, 220, 30);
        servicesCard.add(sTitle);

        JLabel sDesc = new JLabel("<html>Add, view, and delete medical services offered by your facility.</html>");
        sDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sDesc.setBounds(20, 60, 210, 75);
        servicesCard.add(sDesc);

        JButton sBtn = createPrimaryButton("Open", 20, 145, 110, 32);
        sBtn.addActionListener(e -> showServicesManagement());
        servicesCard.add(sBtn);
        contentPanel.add(servicesCard);

        JPanel equipmentCard = createCard(330, 150, 260, 190);
        JLabel eTitle = new JLabel("Equipment");
        eTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        eTitle.setBounds(20, 20, 220, 30);
        equipmentCard.add(eTitle);

        JLabel eDesc = new JLabel("<html>Add, view, and delete available medical equipment.</html>");
        eDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        eDesc.setBounds(20, 60, 210, 75);
        equipmentCard.add(eDesc);

        JButton eBtn = createPrimaryButton("Open", 20, 145, 110, 32);
        eBtn.addActionListener(e -> showEquipmentManagement());
        equipmentCard.add(eBtn);
        contentPanel.add(equipmentCard);

        JPanel eventsCard = createCard(620, 150, 260, 190);
        JLabel evTitle = new JLabel("Events");
        evTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        evTitle.setBounds(20, 20, 220, 30);
        eventsCard.add(evTitle);

        JLabel evDesc = new JLabel("<html>Add, view, and delete public health events or announcements.</html>");
        evDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        evDesc.setBounds(20, 60, 210, 75);
        eventsCard.add(evDesc);

        JButton evBtn = createPrimaryButton("Open", 20, 145, 110, 32);
        evBtn.addActionListener(e -> showEventsManagement());
        eventsCard.add(evBtn);
        contentPanel.add(eventsCard);

        contentPanel.revalidate();
        contentPanel.repaint();
    }
    @Override
    protected void showInfo() {
        String message = "<html><body style='width:430px;'>"
                + "<center><h3>" + facilityType + " Dashboard Guide</h3></center>"
                + "<b>This page is used to manage doctors, staff, services, equipment, and events.</b><br><br>"
                + "<b>Doctor Approval:</b>"
                + "<ul>"
                + "<li><b>Pending Doctors:</b> View doctors requesting residency under this facility.</li>"
                + "<li><b>Approve:</b> Allows doctor to become active under this facility.</li>"
                + "<li><b>Reject:</b> Rejects the residency request and sends a reason.</li>"
                + "<li><b>Delete:</b> Removes doctor from this facility and sends a reason.</li>"
                + "</ul>"
                + "If a doctor has another active residency, the doctor account remains active."
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, facilityType + " Features", JOptionPane.INFORMATION_MESSAGE);
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "N/A" : value;
    }
}