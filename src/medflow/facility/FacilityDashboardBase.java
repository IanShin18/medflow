/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.facility;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

import medflow.components.DashboardFrame;
import medflow.components.DateChooserPanel;
import medflow.components.CreateDoctorAccountDialog;
import medflow.components.CreateStaffAccountDialog;
import medflow.database.DBConnection;
import medflow.session.AppSession;
import medflow.components.UniversalNotificationDialog;
import medflow.components.UniversalEditProfileDialog;
import medflow.components.MapPickerDialog;
import medflow.components.UniversalHelpDialog;
import medflow.components.AppUIConfig;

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
        JButton btnCreateDoctor = addSidebarButton("  Create Doctor");
        JButton btnCreateStaff = addSidebarButton("  Create Staff");
        JButton btnDoctors = addSidebarButton("  Doctors");
        JButton btnStaff = addSidebarButton("  Staff");
        JButton btnServices = addSidebarButton("  Services");
        JButton btnEquipment = addSidebarButton("  Equipment");
        JButton btnEvents = addSidebarButton("  Events");
        JButton btnLocation = addSidebarButton("  Clinic Location");
        JButton btnEditProfile = addSidebarButton("  Edit Profile");
        JButton btnNotifications = addSidebarButton("  Notifications");
        JButton btnHelp = addSidebarButton("  Help");

        btnHome.addActionListener(e -> {
            setActiveSidebarButton(btnHome);
            setContentBackground(new Color(239, 246, 255));
            showHomeContent();
        });

        btnCreateDoctor.addActionListener(e -> {
            setActiveSidebarButton(btnCreateDoctor);
            setContentBackground(new Color(245, 245, 245));
            CreateDoctorAccountDialog.show(this);
        });

        btnCreateStaff.addActionListener(e -> {
            setActiveSidebarButton(btnCreateStaff);
            setContentBackground(new Color(245, 245, 245));
            CreateStaffAccountDialog.show(this);
        });

        btnDoctors.addActionListener(e -> {
            setActiveSidebarButton(btnDoctors);
            setContentBackground(new Color(240, 253, 244));
            showDoctorCards();
        });

        btnStaff.addActionListener(e -> {
            setActiveSidebarButton(btnStaff);
            setContentBackground(new Color(241, 245, 249));
            showStaffCards();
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
        
        btnNotifications.addActionListener(e -> {
            setActiveSidebarButton(btnNotifications);
            setContentBackground(new Color(254, 242, 242));
            UniversalNotificationDialog.show(this);
        });
        
        btnEditProfile.addActionListener(e -> {
            setActiveSidebarButton(btnEditProfile);
            setContentBackground(new Color(245, 245, 245));
            UniversalEditProfileDialog.show(this);
        });
        
        btnHelp.addActionListener(e -> {
            setActiveSidebarButton(btnHelp);
            setContentBackground(new Color(245, 245, 245));
            UniversalHelpDialog.show(this);
        });
    }

    private void showHomeContent() {
        clearContent();

        JLabel homeBg = AppUIConfig.createBackgroundOrPlaceholder(
                AppUIConfig.CLINIC_HOME_BG,
                950,
                660,
                "CLINIC DASHBOARD HOME BACKGROUND PLACEHOLDER",
                new Color(239, 246, 255),
                new Color(165, 185, 215)
        );
        homeBg.setBounds(0, 0, 950, 660);
        contentPanel.add(homeBg);

        JLabel banner = AppUIConfig.createImageOrPlaceholder(
                AppUIConfig.CLINIC_HOME_BANNER,
                860,
                150,
                "CLINIC HOME BANNER PLACEHOLDER"
        );
        banner.setBounds(40, 30, 860, 150);
        contentPanel.add(banner);

        JLabel title = new JLabel(facilityType + " Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(65, 55, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Manage clinic doctors, staff, services, equipment, location, and health events.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(90, 90, 100));
        subtitle.setBounds(67, 100, 800, 30);
        contentPanel.add(subtitle);

        JPanel card1 = createHomeActionCard(
                40,
                215,
                "Create Doctor",
                "Create doctor accounts directly for this clinic.",
                "Create",
                AppUIConfig.ICON_CREATE_DOCTOR
        );
        JButton c1Btn = (JButton) card1.getClientProperty("actionButton");
        c1Btn.addActionListener(e -> CreateDoctorAccountDialog.show(this));
        contentPanel.add(card1);

        JPanel card2 = createHomeActionCard(
                330,
                215,
                "Doctors",
                "View active doctors connected to this clinic.",
                "View",
                AppUIConfig.ICON_CLINIC_DOCTORS
        );
        JButton c2Btn = (JButton) card2.getClientProperty("actionButton");
        c2Btn.addActionListener(e -> showDoctorCards());
        contentPanel.add(card2);

        JPanel card3 = createHomeActionCard(
                620,
                215,
                "Staff",
                "Create and manage general staff accounts.",
                "Open",
                AppUIConfig.ICON_CLINIC_STAFF
        );
        JButton c3Btn = (JButton) card3.getClientProperty("actionButton");
        c3Btn.addActionListener(e -> showStaffCards());
        contentPanel.add(card3);

        JPanel card4 = createHomeActionCard(
                40,
                430,
                "Clinic Records",
                "Manage services, equipment, and public events.",
                "Manage",
                AppUIConfig.ICON_CLINIC_RECORDS
        );
        JButton c4Btn = (JButton) card4.getClientProperty("actionButton");
        c4Btn.addActionListener(e -> showFacilityRecordsMenu());
        contentPanel.add(card4);

        JPanel card5 = createHomeActionCard(
                330,
                430,
                "Clinic Location",
                "Set exact coordinates for nearest-clinic recommendations.",
                "Set Location",
                AppUIConfig.ICON_CLINIC_LOCATION
        );
        JButton c5Btn = (JButton) card5.getClientProperty("actionButton");
        c5Btn.addActionListener(e -> showClinicLocationManagement());
        contentPanel.add(card5);

        JPanel card6 = createHomeActionCard(
                620,
                430,
                "Events",
                "Add health events and announcements visible to patients.",
                "Open",
                AppUIConfig.ICON_CLINIC_EVENTS
        );
        JButton c6Btn = (JButton) card6.getClientProperty("actionButton");
        c6Btn.addActionListener(e -> showEventsManagement());
        contentPanel.add(card6);

        contentPanel.setComponentZOrder(homeBg, contentPanel.getComponentCount() - 1);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createHomeActionCard(int x, int y, String titleText, String descText, String buttonText, String iconPath) {
        JPanel card = createCard(x, y, 260, 190);

        JLabel icon = AppUIConfig.createIconOrDot(iconPath, 42, 42, darkColor);
        icon.setBounds(20, 18, 42, 42);
        card.add(icon);

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setBounds(75, 20, 165, 30);
        card.add(title);

        JLabel desc = new JLabel("<html>" + descText + "</html>");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        desc.setBounds(20, 70, 210, 55);
        card.add(desc);

        JButton btn = createPrimaryButton(buttonText, 20, 145, 125, 32);
        card.add(btn);
        card.putClientProperty("actionButton", btn);

        return card;
    }



    private void addClinicInnerPageBackground(String imagePath, String placeholderText) {
        JLabel bg = AppUIConfig.createBackgroundOrPlaceholder(
                imagePath,
                950,
                660,
                placeholderText,
                new Color(239, 246, 255),
                new Color(165, 185, 215)
        );

        bg.setBounds(0, 0, 950, 660);
        contentPanel.add(bg);
    }

    private void showDoctorCards() {
        clearContent();

        
        addClinicInnerPageBackground(AppUIConfig.CLINIC_DOCTORS_BG, "CLINIC DOCTORS PAGE BACKGROUND PLACEHOLDER");
JLabel title = new JLabel("Doctors");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Doctors created by and connected to this clinic.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 800, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel(120, 500);

        String query = "SELECT dr.id AS residency_id, dr.doctor_username, dr.residency_type, "
                + "dr.status AS residency_status, dp.full_name, dp.specialty, dp.email, "
                + "dp.contact_number, dp.max_appointments_per_day, "
                + "dp.allows_online_appointment, dp.allows_f2f_appointment, "
                + "u.status AS user_status, df.consultation_fee, df.gcash_number, "
                + "df.accepts_online_payment, df.accepts_f2f_payment "
                + "FROM doctor_residencies dr "
                + "JOIN doctor_profiles dp ON dr.doctor_username = dp.username "
                + "JOIN users u ON dr.doctor_username = u.username "
                + "LEFT JOIN doctor_fees df ON dr.doctor_username = df.doctor_username "
                + "WHERE dr.clinic_username = ? "
                + "AND dr.status = 'active' "
                + "AND u.status <> 'deleted' "
                + "ORDER BY dp.full_name ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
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
                        rs.getString("specialty"),
                        rs.getString("email"),
                        rs.getString("contact_number"),
                        rs.getInt("max_appointments_per_day"),
                        rs.getInt("allows_online_appointment") == 1,
                        rs.getInt("allows_f2f_appointment") == 1,
                        rs.getString("user_status"),
                        rs.getDouble("consultation_fee"),
                        rs.getString("gcash_number"),
                        rs.getInt("accepts_online_payment") == 1,
                        rs.getInt("accepts_f2f_payment") == 1
                );

                cardsPanel.add(card);
            }

            if (!hasData) {
                JLabel noData = new JLabel("No doctors found. Use Create Doctor to add one.");
                noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
                noData.setForeground(new Color(100, 100, 100));
                noData.setBounds(45, 130, 650, 40);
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
            String specialty,
            String email,
            String contact,
            int maxAppointments,
            boolean allowsOnline,
            boolean allowsF2F,
            String userStatus,
            double consultationFee,
            String gcashNumber,
            boolean acceptsOnlinePayment,
            boolean acceptsF2FPayment
    ) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(430, 360));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblName = new JLabel("<html><b>" + safe(fullName) + "</b></html>");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblName.setForeground(darkColor);
        lblName.setBounds(20, 12, 380, 45);
        card.add(lblName);

        JLabel lblUser = new JLabel("Username: " + safe(doctorUsername));
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUser.setBounds(20, 60, 390, 22);
        card.add(lblUser);

        JLabel lblSpecialty = new JLabel("Specialty: " + safe(specialty));
        lblSpecialty.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSpecialty.setBounds(20, 85, 390, 22);
        card.add(lblSpecialty);

        JLabel lblStatus = new JLabel("Status: " + safe(residencyStatus) + " | Account: " + safe(userStatus));
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatus.setForeground(getStatusColor(residencyStatus));
        lblStatus.setBounds(20, 110, 390, 22);
        card.add(lblStatus);

        JLabel lblFee = new JLabel("Consultation Fee: PHP " + String.format("%.2f", consultationFee));
        lblFee.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblFee.setBounds(20, 135, 390, 22);
        card.add(lblFee);

        JLabel lblLimit = new JLabel("Max Appointments/Day: " + maxAppointments);
        lblLimit.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblLimit.setBounds(20, 160, 390, 22);
        card.add(lblLimit);

        String modes = (allowsOnline ? "Online " : "") + (allowsF2F ? "Face-to-Face" : "");
        JLabel lblMode = new JLabel("Consultation Mode: " + safe(modes));
        lblMode.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMode.setBounds(20, 185, 390, 22);
        card.add(lblMode);

        String payment = (acceptsOnlinePayment ? "Online " : "") + (acceptsF2FPayment ? "F2F" : "");
        JLabel lblPayment = new JLabel("Payment: " + safe(payment));
        lblPayment.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPayment.setBounds(20, 210, 390, 22);
        card.add(lblPayment);

        JButton btnDetails = createPrimaryButton("Details", 20, 265, 185, 32);
        btnDetails.addActionListener(e -> showDoctorDetails(
                doctorUsername, fullName, residencyType, residencyStatus,
                specialty, email, contact, maxAppointments, allowsOnline, allowsF2F,
                userStatus, consultationFee, gcashNumber, acceptsOnlinePayment, acceptsF2FPayment
        ));
        card.add(btnDetails);

        JButton btnDelete = createDangerButton("Remove Doctor", 215, 265, 195, 32);
        btnDelete.addActionListener(e -> deleteDoctor(residencyId, doctorUsername, fullName));
        card.add(btnDelete);

        return card;
    }

    private void showDoctorDetails(
            String doctorUsername,
            String fullName,
            String residencyType,
            String residencyStatus,
            String specialty,
            String email,
            String contact,
            int maxAppointments,
            boolean allowsOnline,
            boolean allowsF2F,
            String userStatus,
            double consultationFee,
            String gcashNumber,
            boolean acceptsOnlinePayment,
            boolean acceptsF2FPayment
    ) {
        String modes = (allowsOnline ? "Online " : "") + (allowsF2F ? "Face-to-Face" : "");
        String payments = (acceptsOnlinePayment ? "Online Payment " : "") + (acceptsF2FPayment ? "F2F Payment" : "");

        String details = "<html><body style='width:480px;'>"
                + "<center><h2>" + safe(fullName) + "</h2></center>"
                + "<b>Username:</b> " + safe(doctorUsername) + "<br>"
                + "<b>Specialty:</b> " + safe(specialty) + "<br>"
                + "<b>Email:</b> " + safe(email) + "<br>"
                + "<b>Contact:</b> " + safe(contact) + "<br><br>"
                + "<b>Residency Type:</b> " + safe(residencyType) + "<br>"
                + "<b>Residency Status:</b> " + safe(residencyStatus) + "<br>"
                + "<b>User Account Status:</b> " + safe(userStatus) + "<br><br>"
                + "<b>Consultation Fee:</b> PHP " + String.format("%.2f", consultationFee) + "<br>"
                + "<b>GCash Number:</b> " + safe(gcashNumber) + "<br>"
                + "<b>Max Appointments Per Day:</b> " + maxAppointments + "<br>"
                + "<b>Consultation Mode:</b> " + safe(modes) + "<br>"
                + "<b>Payment Mode:</b> " + safe(payments)
                + "</body></html>";

        JOptionPane.showMessageDialog(this, details, "Doctor Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteDoctor(int residencyId, String doctorUsername, String fullName) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Remove this doctor from this clinic?\n\n" + fullName,
                "Confirm Remove Doctor",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String updateResidency = "UPDATE doctor_residencies SET status = 'deleted' WHERE id = ? AND clinic_username = ?";
        String updateDoctor = "UPDATE doctor_profiles SET status = 'deleted' WHERE username = ?";
        String updateUser = "UPDATE users SET status = 'deleted' WHERE username = ?";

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

                conn.commit();

                JOptionPane.showMessageDialog(this, "Doctor removed successfully.");
                showDoctorCards();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error removing doctor: " + e.getMessage());
        }
    }

    private void showStaffCards() {
        clearContent();

        
        addClinicInnerPageBackground(AppUIConfig.CLINIC_STAFF_BG, "CLINIC STAFF PAGE BACKGROUND PLACEHOLDER");
JLabel title = new JLabel("Staff");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("General staff created by this clinic.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 800, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel(120, 500);

        String query = "SELECT sp.username, sp.full_name, sp.gender, sp.department, sp.position, "
                + "sp.staff_type, sp.clinic_username, sp.clinic_name, sp.verification_status, "
                + "sp.status, u.status AS user_status "
                + "FROM staff_profiles sp "
                + "JOIN users u ON sp.username = u.username "
                + "WHERE sp.clinic_username = ? "
                + "AND sp.staff_type = 'GENERAL_STAFF' "
                + "AND sp.status = 'active' "
                + "AND u.status <> 'deleted' "
                + "ORDER BY sp.full_name ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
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
                        rs.getString("staff_type"),
                        rs.getString("clinic_name"),
                        rs.getString("verification_status"),
                        rs.getString("status"),
                        rs.getString("user_status")
                );

                cardsPanel.add(card);
            }

            if (!hasData) {
                JLabel noData = new JLabel("No staff found. Use Create Staff to add one.");
                noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
                noData.setForeground(new Color(100, 100, 100));
                noData.setBounds(45, 130, 650, 40);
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
            String staffType,
            String clinicName,
            String verificationStatus,
            String profileStatus,
            String userStatus
    ) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(430, 330));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblName = new JLabel("<html><b>" + safe(fullName) + "</b></html>");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblName.setForeground(darkColor);
        lblName.setBounds(20, 12, 380, 45);
        card.add(lblName);

        JLabel lblUser = new JLabel("Username: " + safe(staffUsername));
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUser.setBounds(20, 60, 390, 22);
        card.add(lblUser);

        JLabel lblGender = new JLabel("Gender: " + safe(gender));
        lblGender.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblGender.setBounds(20, 85, 390, 22);
        card.add(lblGender);

        JLabel lblDepartment = new JLabel("Department: " + safe(department));
        lblDepartment.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDepartment.setBounds(20, 110, 390, 22);
        card.add(lblDepartment);

        JLabel lblPosition = new JLabel("Position: " + safe(position));
        lblPosition.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPosition.setBounds(20, 135, 390, 22);
        card.add(lblPosition);

        JLabel lblStatus = new JLabel("Status: " + safe(verificationStatus) + " | Account: " + safe(userStatus));
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatus.setForeground(getStatusColor(profileStatus));
        lblStatus.setBounds(20, 160, 390, 22);
        card.add(lblStatus);

        JButton btnDetails = createPrimaryButton("Details", 20, 235, 185, 32);
        btnDetails.addActionListener(e -> showStaffDetails(
                staffUsername, fullName, gender, department, position,
                staffType, clinicName, verificationStatus, profileStatus, userStatus
        ));
        card.add(btnDetails);

        JButton btnDelete = createDangerButton("Delete Staff", 215, 235, 195, 32);
        btnDelete.addActionListener(e -> deleteStaff(staffUsername, fullName));
        card.add(btnDelete);

        return card;
    }

    private void showStaffDetails(
            String staffUsername,
            String fullName,
            String gender,
            String department,
            String position,
            String staffType,
            String clinicName,
            String verificationStatus,
            String profileStatus,
            String userStatus
    ) {
        String details = "<html><body style='width:480px;'>"
                + "<center><h2>" + safe(fullName) + "</h2></center>"
                + "<b>Username:</b> " + safe(staffUsername) + "<br>"
                + "<b>Gender:</b> " + safe(gender) + "<br>"
                + "<b>Department:</b> " + safe(department) + "<br>"
                + "<b>Position:</b> " + safe(position) + "<br>"
                + "<b>Staff Type:</b> " + safe(staffType) + "<br><br>"
                + "<b>Clinic:</b> " + safe(clinicName) + "<br>"
                + "<b>Verification Status:</b> " + safe(verificationStatus) + "<br>"
                + "<b>Profile Status:</b> " + safe(profileStatus) + "<br>"
                + "<b>User Account Status:</b> " + safe(userStatus)
                + "</body></html>";

        JOptionPane.showMessageDialog(this, details, "Staff Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteStaff(String staffUsername, String fullName) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete this staff account?\n\n" + fullName,
                "Confirm Delete Staff",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String updateStaff = "UPDATE staff_profiles SET status = 'deleted', verification_status = 'deleted' WHERE username = ? AND clinic_username = ?";
        String updateUser = "UPDATE users SET status = 'deleted' WHERE username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstStaff = conn.prepareStatement(updateStaff);
                 PreparedStatement pstUser = conn.prepareStatement(updateUser)) {

                pstStaff.setString(1, staffUsername);
                pstStaff.setString(2, AppSession.loggedInUsername);
                pstStaff.executeUpdate();

                pstUser.setString(1, staffUsername);
                pstUser.executeUpdate();

                conn.commit();

                JOptionPane.showMessageDialog(this, "Staff deleted successfully.");
                showStaffCards();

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

    private void showServicesManagement() {
        clearContent();

        
        addClinicInnerPageBackground(AppUIConfig.CLINIC_SERVICES_BG, "CLINIC SERVICES PAGE BACKGROUND PLACEHOLDER");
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

    private void showEquipmentManagement() {
        clearContent();

        
        addClinicInnerPageBackground(AppUIConfig.CLINIC_EQUIPMENT_BG, "CLINIC EQUIPMENT PAGE BACKGROUND PLACEHOLDER");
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

    private void showEventsManagement() {
        clearContent();

        
        addClinicInnerPageBackground(AppUIConfig.CLINIC_EVENTS_BG, "CLINIC EVENTS PAGE BACKGROUND PLACEHOLDER");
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

        DateChooserPanel eventDateChooser = new DateChooserPanel();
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

    private JPanel createScrollCardsPanel(int y, int h) {
        JPanel cardsPanel = new JPanel();
        cardsPanel.setLayout(new GridLayout(0, 2, 20, 20));
        cardsPanel.setBackground(contentPanel.getBackground());
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(cardsPanel);
        scrollPane.setBounds(40, y, 860, h);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);
        contentPanel.add(scrollPane);

        return cardsPanel;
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

    private String getCurrentFacilityName() {
        String query = "SELECT clinic_name AS facility_name FROM clinics WHERE username = ?";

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

    private Color getStatusColor(String status) {
        if (status == null) {
            return new Color(100, 100, 100);
        }

        switch (status.toLowerCase()) {
            case "active":
            case "approved":
            case "available":
                return new Color(22, 163, 74);

            case "pending":
            case "limited":
            case "under maintenance":
                return new Color(217, 119, 6);

            case "rejected":
            case "deleted":
            case "unavailable":
                return new Color(153, 27, 27);

            default:
                return new Color(100, 100, 100);
        }
    }


    private void showClinicLocationManagement() {
        clearContent();

        
        addClinicInnerPageBackground(AppUIConfig.CLINIC_LOCATION_BG, "CLINIC LOCATION PAGE BACKGROUND PLACEHOLDER");
JLabel title = new JLabel("Clinic Location");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Set the exact map pin used by patients for nearest-clinic recommendation.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 850, 30);
        contentPanel.add(subtitle);

        JPanel formCard = createCard(40, 120, 860, 330);
        contentPanel.add(formCard);

        ClinicLocationInfo info = getClinicLocationInfo();

        JLabel lblClinic = new JLabel("Clinic: " + safe(info.clinicName));
        lblClinic.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblClinic.setForeground(darkColor);
        lblClinic.setBounds(25, 20, 780, 30);
        formCard.add(lblClinic);

        JLabel lblAddress = new JLabel("<html>Address: " + safe(info.address) + "</html>");
        lblAddress.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblAddress.setBounds(25, 55, 780, 45);
        formCard.add(lblAddress);

        JLabel lblLat = createSmallLabel("Latitude", 25, 115);
        formCard.add(lblLat);

        JTextField txtLatitude = createSmallTextField(25, 140, 260);
        txtLatitude.setText(String.valueOf(info.latitude));
        formCard.add(txtLatitude);

        JLabel lblLng = createSmallLabel("Longitude", 315, 115);
        formCard.add(lblLng);

        JTextField txtLongitude = createSmallTextField(315, 140, 260);
        txtLongitude.setText(String.valueOf(info.longitude));
        formCard.add(txtLongitude);

        JLabel note = new JLabel("<html><b>Tip:</b> Use Add Specific Location to pin the clinic. Patients will use this for nearest clinic sorting.</html>");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        note.setForeground(new Color(120, 120, 120));
        note.setBounds(25, 195, 780, 35);
        formCard.add(note);

        JButton btnMap = createPrimaryButton("Add Specific Location", 25, 250, 210, 38);
        btnMap.addActionListener(e -> {
            double lat = parseDoubleOrDefault(txtLatitude.getText(), info.latitude);
            double lng = parseDoubleOrDefault(txtLongitude.getText(), info.longitude);

            if (!isValidLatLng(lat, lng)) {
                lat = 10.3157;
                lng = 123.8854;
            }

            final double finalLat = lat;
            final double finalLng = lng;

            MapPickerDialog.show(this, finalLat, finalLng, (selectedLat, selectedLng) -> {
                txtLatitude.setText(String.format(java.util.Locale.US, "%.8f", selectedLat));
                txtLongitude.setText(String.format(java.util.Locale.US, "%.8f", selectedLng));
            });
        });
        formCard.add(btnMap);

        JButton btnSave = createPrimaryButton("Save Location", 255, 250, 160, 38);
        btnSave.addActionListener(e -> {
            double lat = parseDoubleOrDefault(txtLatitude.getText(), 0);
            double lng = parseDoubleOrDefault(txtLongitude.getText(), 0);

            if (!isValidLatLng(lat, lng)) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a valid latitude and longitude, or use Add Specific Location.");
                return;
            }

            saveClinicLocation(lat, lng);
        });
        formCard.add(btnSave);

        JButton btnReset = createSecondaryButton("Reset to Cebu", 435, 250, 150, 38);
        btnReset.addActionListener(e -> {
            txtLatitude.setText("10.31570000");
            txtLongitude.setText("123.88540000");
        });
        formCard.add(btnReset);

        JPanel previewCard = createCard(40, 475, 860, 120);
        contentPanel.add(previewCard);

        JLabel previewTitle = new JLabel("Current Saved Coordinates");
        previewTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        previewTitle.setForeground(darkColor);
        previewTitle.setBounds(25, 18, 400, 25);
        previewCard.add(previewTitle);

        JLabel previewCoords = new JLabel("Latitude: " + info.latitude + " | Longitude: " + info.longitude);
        previewCoords.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        previewCoords.setBounds(25, 50, 700, 25);
        previewCard.add(previewCoords);

        JLabel previewStatus = new JLabel(isValidLatLng(info.latitude, info.longitude)
                ? "Status: Location ready for nearest-clinic recommendation."
                : "Status: Location not yet set.");
        previewStatus.setFont(new Font("Segoe UI", Font.BOLD, 14));
        previewStatus.setForeground(isValidLatLng(info.latitude, info.longitude)
                ? new Color(22, 163, 74)
                : new Color(217, 119, 6));
        previewStatus.setBounds(25, 78, 750, 25);
        previewCard.add(previewStatus);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private ClinicLocationInfo getClinicLocationInfo() {
        String query = "SELECT clinic_name, address, latitude, longitude "
                + "FROM clinics WHERE username = ? LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new ClinicLocationInfo(
                        rs.getString("clinic_name"),
                        rs.getString("address"),
                        rs.getDouble("latitude"),
                        rs.getDouble("longitude")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading clinic location: " + e.getMessage());
        }

        return new ClinicLocationInfo("N/A", "N/A", 0, 0);
    }

    private void saveClinicLocation(double latitude, double longitude) {
        String update = "UPDATE clinics SET latitude = ?, longitude = ? WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(update)) {

            pst.setDouble(1, latitude);
            pst.setDouble(2, longitude);
            pst.setString(3, AppSession.loggedInUsername);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Clinic location saved successfully.\n\n"
                            + "Latitude: " + latitude + "\n"
                            + "Longitude: " + longitude);

            showClinicLocationManagement();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving clinic location: " + e.getMessage());
        }
    }

    private double parseDoubleOrDefault(String value, double fallback) {
        try {
            if (value == null || value.trim().isEmpty()) {
                return fallback;
            }
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private boolean isValidLatLng(double lat, double lng) {
        return lat >= -90 && lat <= 90
                && lng >= -180 && lng <= 180
                && !(lat == 0 && lng == 0);
    }

    private static class ClinicLocationInfo {
        String clinicName;
        String address;
        double latitude;
        double longitude;

        ClinicLocationInfo(String clinicName, String address, double latitude, double longitude) {
            this.clinicName = clinicName;
            this.address = address;
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }


    private void showFacilityRecordsMenu() {
        clearContent();

        
        addClinicInnerPageBackground(AppUIConfig.CLINIC_RECORDS_BG, "CLINIC RECORDS PAGE BACKGROUND PLACEHOLDER");
JLabel title = new JLabel("Clinic Records");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 35, 600, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Manage services, equipment, and events for this clinic.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 80, 800, 30);
        contentPanel.add(subtitle);

        JPanel servicesCard = createCard(40, 150, 260, 190);
        JLabel sTitle = new JLabel("Services");
        sTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sTitle.setBounds(20, 20, 220, 30);
        servicesCard.add(sTitle);

        JLabel sDesc = new JLabel("<html>Add, view, and delete medical services offered by your clinic.</html>");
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
                + "<b>This page is used to manage clinic doctors, staff, services, equipment, and events.</b><br><br>"
                + "<b>Clinic Account Flow:</b>"
                + "<ul>"
                + "<li><b>Create Doctor:</b> Creates a doctor account with generated password.</li>"
                + "<li><b>Create Staff:</b> Creates a general staff account with generated password.</li>"
                + "<li><b>Doctors / Staff:</b> View active accounts under this clinic.</li>"
                + "<li><b>Services, Equipment, Events:</b> Manage public clinic records shown to patients.</li>"
                + "</ul>"
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, facilityType + " Features", JOptionPane.INFORMATION_MESSAGE);
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "N/A" : value;
    }
}
