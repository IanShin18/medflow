/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.staff;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

import medflow.components.DashboardFrame;
import medflow.components.UITheme;
import medflow.database.DBConnection;
import medflow.services.NotificationService;
import medflow.session.AppSession;
import medflow.components.UniversalNotificationDialog;
import medflow.components.UniversalEditProfileDialog;
import medflow.components.UniversalHelpDialog;
import medflow.components.AppUIConfig;

public class StaffDashboard extends DashboardFrame {

    private JButton btnHome;
    private StaffFacilityInfo staffFacility;

    public StaffDashboard() {
        super("MediFlow - Staff Dashboard", "Staff Dashboard",
                UITheme.STAFF_PRIMARY, UITheme.STAFF_DARK);

        staffFacility = getStaffFacilityInfo();

        buildSidebar();

        setActiveSidebarButton(btnHome);
        setContentBackground(new Color(248, 250, 252));
        showHomeContent();
    }

    private void buildSidebar() {
        btnHome = addSidebarButton("  Home");
        JButton btnPendingAppointments = addSidebarButton("  Pending Appointments");
        JButton btnSentAppointments = addSidebarButton("  Sent Appointments");
        JButton btnAllAppointments = addSidebarButton("  All Appointments");
        JButton btnDoctors = addSidebarButton("  Clinic Doctors");
        JButton btnEditProfile = addSidebarButton("  Edit Profile");
        JButton btnNotifications = addSidebarButton("  Notifications");
        JButton btnHelp = addSidebarButton("  Help");

        btnHome.addActionListener(e -> {
            setActiveSidebarButton(btnHome);
            setContentBackground(new Color(248, 250, 252));
            showHomeContent();
        });

        btnPendingAppointments.addActionListener(e -> {
            setActiveSidebarButton(btnPendingAppointments);
            setContentBackground(new Color(255, 251, 235));
            showPendingAppointmentCards();
        });

        btnSentAppointments.addActionListener(e -> {
            setActiveSidebarButton(btnSentAppointments);
            setContentBackground(new Color(240, 253, 250));
            showSentAppointmentCards();
        });

        btnAllAppointments.addActionListener(e -> {
            setActiveSidebarButton(btnAllAppointments);
            setContentBackground(new Color(245, 245, 245));
            showAllAppointmentsPage();
        });

        btnDoctors.addActionListener(e -> {
            setActiveSidebarButton(btnDoctors);
            setContentBackground(new Color(239, 246, 255));
            showClinicDoctorCards();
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
                AppUIConfig.STAFF_HOME_BG,
                950,
                660,
                "GENERAL STAFF HOME BACKGROUND PLACEHOLDER",
                new Color(248, 250, 252),
                new Color(160, 170, 190)
        );
        homeBg.setBounds(0, 0, 950, 660);
        contentPanel.add(homeBg);

        JLabel banner = AppUIConfig.createImageOrPlaceholder(
                AppUIConfig.STAFF_HOME_BANNER,
                860,
                150,
                "GENERAL STAFF HOME BANNER PLACEHOLDER"
        );
        banner.setBounds(40, 30, 860, 150);
        contentPanel.add(banner);

        JLabel title = new JLabel("General Staff Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(65, 55, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Review clinic appointment requests and forward them to the correct doctor staff.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(90, 90, 100));
        subtitle.setBounds(67, 100, 820, 30);
        contentPanel.add(subtitle);

        String facilityText = staffFacility == null
                ? "No active clinic assignment found. Please contact your clinic administrator."
                : "Assigned Clinic: " + staffFacility.clinicName;

        JLabel facilityLabel = new JLabel(facilityText);
        facilityLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        facilityLabel.setForeground(darkColor);
        facilityLabel.setBounds(67, 132, 800, 30);
        contentPanel.add(facilityLabel);

        JPanel card1 = createHomeActionCard(
                40,
                215,
                "Pending Appointments",
                "Review patient appointment requests waiting for clinic staff action.",
                "Review",
                AppUIConfig.ICON_STAFF_PENDING
        );
        JButton c1Btn = (JButton) card1.getClientProperty("actionButton");
        c1Btn.addActionListener(e -> showPendingAppointmentCards());
        contentPanel.add(card1);

        JPanel card2 = createHomeActionCard(
                330,
                215,
                "Sent Appointments",
                "View appointments already forwarded to doctor staff.",
                "View",
                AppUIConfig.ICON_STAFF_SENT
        );
        JButton c2Btn = (JButton) card2.getClientProperty("actionButton");
        c2Btn.addActionListener(e -> showSentAppointmentCards());
        contentPanel.add(card2);

        JPanel card3 = createHomeActionCard(
                620,
                215,
                "All Appointments",
                "Search appointment records by ID, patient name, or username.",
                "Search",
                AppUIConfig.ICON_STAFF_ALL_APPOINTMENTS
        );
        JButton c3Btn = (JButton) card3.getClientProperty("actionButton");
        c3Btn.addActionListener(e -> showAllAppointmentsPage());
        contentPanel.add(card3);

        JPanel card4 = createHomeActionCard(
                40,
                430,
                "Clinic Doctors",
                "Check active doctors connected to your assigned clinic.",
                "Open",
                AppUIConfig.ICON_STAFF_DOCTORS
        );
        JButton c4Btn = (JButton) card4.getClientProperty("actionButton");
        c4Btn.addActionListener(e -> showClinicDoctorCards());
        contentPanel.add(card4);

        JPanel card5 = createHomeActionCard(
                330,
                430,
                "Patient History",
                "Use appointment cards to check patient history with selected doctors.",
                "Guide",
                AppUIConfig.ICON_STAFF_PATIENT_HISTORY
        );
        JButton c5Btn = (JButton) card5.getClientProperty("actionButton");
        c5Btn.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Open Pending Appointments, choose a request, then click Patient History or Send to Doctor Staff.\n\n"
                        + "The system will show the patient's previous records with the selected doctor.",
                "Patient History Guide",
                JOptionPane.INFORMATION_MESSAGE));
        contentPanel.add(card5);

        JPanel card6 = createHomeActionCard(
                620,
                430,
                "Notifications",
                "View appointment updates and messages from the clinic workflow.",
                "View",
                AppUIConfig.ICON_STAFF_NOTIFICATIONS
        );
        JButton c6Btn = (JButton) card6.getClientProperty("actionButton");
        c6Btn.addActionListener(e -> UniversalNotificationDialog.show(this));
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



    private void addStaffInnerPageBackground(String imagePath, String placeholderText) {
        JLabel bg = AppUIConfig.createBackgroundOrPlaceholder(
                imagePath,
                950,
                660,
                placeholderText,
                new Color(248, 250, 252),
                new Color(160, 170, 190)
        );

        bg.setBounds(0, 0, 950, 660);
        contentPanel.add(bg);
    }

    private void showPendingAppointmentCards() {
        clearContent();

        
        addStaffInnerPageBackground(AppUIConfig.STAFF_PENDING_BG, "GENERAL STAFF PENDING APPOINTMENTS BACKGROUND PLACEHOLDER");
if (!hasClinicAssignment()) {
            showHomeContent();
            return;
        }

        JLabel title = new JLabel("Pending Appointment Requests");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Only appointment requests for " + staffFacility.clinicName + " are shown.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 820, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT id, patient_username, full_name, sex, date_of_birth, contact_number, email, address, "
                + "booking_for, beneficiary_name, beneficiary_sex, beneficiary_date_of_birth, "
                + "beneficiary_contact_number, beneficiary_email, beneficiary_address, "
                + "clinic_username, clinic_name, appointment_type, consultation_mode, "
                + "preferred_doctor_username, preferred_doctor_name, preferred_date, preferred_time, "
                + "selected_symptoms, reason_for_visit, medical_history, payment_status, receipt_number, "
                + "payment_method, appointment_fee, online_payment_reference, payee_gcash_number, no_refund_agreed "
                + "FROM appointment_pending "
                + "WHERE clinic_username = ? "
                + "AND (general_staff_status IS NULL "
                + "     OR general_staff_status = '' "
                + "     OR general_staff_status = 'PENDING_GENERAL_STAFF' "
                + "     OR general_staff_status = 'WAITING_FOR_GENERAL_STAFF') "
                + "ORDER BY submission_date ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, staffFacility.clinicUsername);

            ResultSet rs = pst.executeQuery();

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;

                PendingAppointmentData data = mapPendingAppointment(rs);
                cardsPanel.add(createPendingAppointmentCard(data));
            }

            if (!hasData) {
                JLabel noData = new JLabel("No pending appointment requests found.");
                noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
                noData.setForeground(new Color(100, 100, 100));
                noData.setBounds(45, 130, 600, 40);
                contentPanel.add(noData);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading pending appointments: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createPendingAppointmentCard(PendingAppointmentData data) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(430, 455));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblName = new JLabel("<html><b>" + safe(getDisplayPatientName(data)) + "</b></html>");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblName.setForeground(darkColor);
        lblName.setBounds(20, 12, 380, 45);
        card.add(lblName);

        JLabel lblPatient = new JLabel("Patient Account: " + safe(data.patientUsername));
        lblPatient.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPatient.setBounds(20, 60, 390, 22);
        card.add(lblPatient);

        JLabel lblBookingFor = new JLabel("Booking For: " + safe(data.bookingFor));
        lblBookingFor.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblBookingFor.setBounds(20, 85, 390, 22);
        card.add(lblBookingFor);

        JLabel lblType = new JLabel("Type / Mode: " + safe(data.appointmentType) + " | " + safe(data.consultationMode));
        lblType.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblType.setBounds(20, 110, 390, 22);
        card.add(lblType);

        JLabel lblSchedule = new JLabel("Preferred Schedule: " + safe(data.preferredDate) + " at " + safe(data.preferredTime));
        lblSchedule.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSchedule.setBounds(20, 135, 390, 22);
        card.add(lblSchedule);

        JLabel lblDoctor = new JLabel("Preferred Doctor: " + safe(data.preferredDoctorName));
        lblDoctor.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDoctor.setBounds(20, 160, 390, 22);
        card.add(lblDoctor);

        JLabel lblPayment = new JLabel("Payment: " + safe(data.paymentStatus) + " | " + safe(data.paymentMethod));
        lblPayment.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPayment.setForeground(getStatusColor(data.paymentStatus));
        lblPayment.setBounds(20, 185, 390, 22);
        card.add(lblPayment);

        JLabel lblFee = new JLabel("Fee: PHP " + String.format("%.2f", data.appointmentFee));
        lblFee.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblFee.setBounds(20, 210, 390, 22);
        card.add(lblFee);

        JTextArea txtReason = new JTextArea("Symptoms: " + safe(data.selectedSymptoms) + "\nReason: " + safe(data.reasonForVisit));
        txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        txtReason.setEditable(false);
        txtReason.setBackground(Color.WHITE);
        txtReason.setBounds(20, 240, 390, 70);
        card.add(txtReason);

        JButton btnDetails = createPrimaryButton("Details", 20, 325, 185, 32);
        btnDetails.addActionListener(e -> showAppointmentDetails(data));
        card.add(btnDetails);

        JButton btnSend = createPrimaryButton("Send to Doctor Staff", 215, 325, 195, 32);
        btnSend.addActionListener(e -> openSendToDoctorDialog(data));
        card.add(btnSend);

        JButton btnHistory = createSecondaryButton("Patient History", 20, 365, 185, 36);
        btnHistory.addActionListener(e -> showPatientDoctorHistoryDialog(data));
        card.add(btnHistory);

        JButton btnReturn = createDangerButton("Return / Reject", 215, 365, 195, 36);
        btnReturn.addActionListener(e -> returnAppointmentToPatient(data.id, data.patientUsername));
        card.add(btnReturn);

        return card;
    }

    private void openSendToDoctorDialog(PendingAppointmentData data) {
        JDialog dialog = new JDialog(this, "Send Appointment to Doctor Staff", true);
        dialog.setSize(680, 560);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);

        JLabel title = new JLabel("Choose Doctor and Doctor Staff");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setBounds(30, 25, 520, 35);
        dialog.add(title);

        JLabel subtitle = new JLabel("General staff checks patient history with the selected doctor, then forwards the request to doctor staff.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(32, 60, 600, 25);
        dialog.add(subtitle);

        JLabel lblDoctor = new JLabel("Selected Doctor");
        lblDoctor.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblDoctor.setBounds(30, 100, 200, 25);
        dialog.add(lblDoctor);

        JComboBox<DoctorItem> cmbDoctors = new JComboBox<>();
        cmbDoctors.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbDoctors.setBounds(30, 128, 580, 38);
        dialog.add(cmbDoctors);

        JLabel lblDoctorStaff = new JLabel("Assigned Doctor Staff");
        lblDoctorStaff.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblDoctorStaff.setBounds(30, 180, 250, 25);
        dialog.add(lblDoctorStaff);

        JComboBox<DoctorStaffItem> cmbDoctorStaff = new JComboBox<>();
        cmbDoctorStaff.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbDoctorStaff.setBounds(30, 208, 580, 38);
        dialog.add(cmbDoctorStaff);

        JTextArea txtHistory = new JTextArea();
        txtHistory.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtHistory.setEditable(false);
        txtHistory.setLineWrap(true);
        txtHistory.setWrapStyleWord(true);

        JScrollPane historyScroll = new JScrollPane(txtHistory);
        historyScroll.setBounds(30, 265, 580, 150);
        dialog.add(historyScroll);

        JButton btnRefreshHistory = createPrimaryButton("View Patient History", 30, 435, 170, 35);
        dialog.add(btnRefreshHistory);

        JButton btnSend = createPrimaryButton("Send to Doctor Staff", 220, 435, 190, 35);
        dialog.add(btnSend);

        JButton btnCancel = createSecondaryButton("Cancel", 430, 435, 160, 35);
        dialog.add(btnCancel);

        loadActiveDoctorsForClinic(cmbDoctors);

        if (data.preferredDoctorUsername != null && !data.preferredDoctorUsername.trim().isEmpty()
                && !data.preferredDoctorUsername.equalsIgnoreCase("RECOMMEND")) {
            selectPreferredDoctor(cmbDoctors, data.preferredDoctorUsername);
        }

        cmbDoctors.addActionListener(e -> {
            DoctorItem selectedDoctor = (DoctorItem) cmbDoctors.getSelectedItem();

            if (selectedDoctor == null || selectedDoctor.username.equals("N/A")) {
                cmbDoctorStaff.removeAllItems();
                cmbDoctorStaff.addItem(new DoctorStaffItem("N/A", "No doctor selected", "N/A"));
                txtHistory.setText("No valid doctor selected.");
                return;
            }

            loadDoctorStaffForDoctor(cmbDoctorStaff, selectedDoctor.username);
            txtHistory.setText(getPatientHistoryWithDoctorText(data.patientUsername, selectedDoctor.username));
        });

        btnRefreshHistory.addActionListener(e -> {
            DoctorItem selectedDoctor = (DoctorItem) cmbDoctors.getSelectedItem();

            if (selectedDoctor == null || selectedDoctor.username.equals("N/A")) {
                txtHistory.setText("No valid doctor selected.");
                return;
            }

            txtHistory.setText(getPatientHistoryWithDoctorText(data.patientUsername, selectedDoctor.username));
        });

        btnSend.addActionListener(e -> {
            DoctorItem selectedDoctor = (DoctorItem) cmbDoctors.getSelectedItem();
            DoctorStaffItem selectedDoctorStaff = (DoctorStaffItem) cmbDoctorStaff.getSelectedItem();

            if (selectedDoctor == null || selectedDoctor.username.equals("N/A")) {
                JOptionPane.showMessageDialog(dialog, "Please select a valid doctor.");
                return;
            }

            if (selectedDoctorStaff == null || selectedDoctorStaff.username.equals("N/A")) {
                JOptionPane.showMessageDialog(dialog,
                        "This doctor has no active doctor staff assigned.\n\n"
                                + "Please ask the doctor to create a doctor staff account first.");
                return;
            }

            sendAppointmentToDoctorStaff(data, selectedDoctor, selectedDoctorStaff);
            dialog.dispose();
        });

        btnCancel.addActionListener(e -> dialog.dispose());

        if (cmbDoctors.getItemCount() > 0) {
            DoctorItem selectedDoctor = (DoctorItem) cmbDoctors.getSelectedItem();
            if (selectedDoctor != null && !selectedDoctor.username.equals("N/A")) {
                loadDoctorStaffForDoctor(cmbDoctorStaff, selectedDoctor.username);
                txtHistory.setText(getPatientHistoryWithDoctorText(data.patientUsername, selectedDoctor.username));
            }
        }

        dialog.setVisible(true);
    }

    private void loadDoctorStaffForDoctor(JComboBox<DoctorStaffItem> cmbDoctorStaff, String doctorUsername) {
        cmbDoctorStaff.removeAllItems();

        String query = "SELECT sp.username, sp.full_name, sp.position "
                + "FROM staff_profiles sp "
                + "JOIN doctor_staff_assignments dsa ON sp.username = dsa.staff_username "
                + "JOIN users u ON sp.username = u.username "
                + "WHERE dsa.doctor_username = ? "
                + "AND dsa.status = 'active' "
                + "AND sp.staff_type = 'DOCTOR_STAFF' "
                + "AND sp.status = 'active' "
                + "AND u.status IN ('active', 'approved', 'registered') "
                + "ORDER BY sp.full_name ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, doctorUsername);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                cmbDoctorStaff.addItem(new DoctorStaffItem(
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("position")
                ));
            }

            if (cmbDoctorStaff.getItemCount() == 0) {
                cmbDoctorStaff.addItem(new DoctorStaffItem("N/A", "No active doctor staff available", "N/A"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading doctor staff: " + e.getMessage());
        }
    }

    private void loadActiveDoctorsForClinic(JComboBox<DoctorItem> cmbDoctors) {
        cmbDoctors.removeAllItems();

        String query = "SELECT dp.username, dp.full_name, dp.specialty "
                + "FROM doctor_residencies dr "
                + "JOIN doctor_profiles dp ON dr.doctor_username = dp.username "
                + "JOIN users u ON dp.username = u.username "
                + "WHERE dr.clinic_username = ? "
                + "AND dr.status = 'active' "
                + "AND u.status IN ('active', 'approved', 'registered') "
                + "ORDER BY dp.full_name ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, staffFacility.clinicUsername);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                cmbDoctors.addItem(new DoctorItem(
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("specialty")
                ));
            }

            if (cmbDoctors.getItemCount() == 0) {
                cmbDoctors.addItem(new DoctorItem("N/A", "No active doctor available", "N/A"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading doctors: " + e.getMessage());
        }
    }

    private void selectPreferredDoctor(JComboBox<DoctorItem> cmbDoctors, String preferredDoctorUsername) {
        for (int i = 0; i < cmbDoctors.getItemCount(); i++) {
            DoctorItem item = cmbDoctors.getItemAt(i);

            if (item.username.equals(preferredDoctorUsername)) {
                cmbDoctors.setSelectedIndex(i);
                return;
            }
        }
    }

    private String getDoctorScheduleText(String doctorUsername) {
        StringBuilder sb = new StringBuilder();

        sb.append("ACTIVE / PENDING APPOINTMENTS:\n");

        String appointmentsQuery = "SELECT appointment_date, appointment_time, appointment_status, full_name "
                + "FROM appointments "
                + "WHERE assigned_doctor_username = ? "
                + "AND appointment_status IN ('PENDING_DOCTOR_STAFF', 'FOR_DOCTOR_REVIEW', 'APPROVED') "
                + "ORDER BY appointment_date ASC, appointment_time ASC";

        String limitQuery = "SELECT max_appointments_per_day FROM doctor_profiles WHERE username = ?";

        try (Connection conn = DBConnection.getConnection()) {

            try (PreparedStatement pstLimit = conn.prepareStatement(limitQuery)) {
                pstLimit.setString(1, doctorUsername);
                ResultSet rsLimit = pstLimit.executeQuery();

                if (rsLimit.next()) {
                    sb.append("Daily Limit: ")
                            .append(rsLimit.getInt("max_appointments_per_day"))
                            .append(" appointment(s)\n\n");
                }
            }

            try (PreparedStatement pst = conn.prepareStatement(appointmentsQuery)) {
                pst.setString(1, doctorUsername);
                ResultSet rs = pst.executeQuery();

                boolean hasData = false;

                while (rs.next()) {
                    hasData = true;
                    sb.append("- ")
                            .append(rs.getString("appointment_date"))
                            .append(" at ")
                            .append(rs.getString("appointment_time"))
                            .append(" | ")
                            .append(rs.getString("appointment_status"))
                            .append(" | Patient: ")
                            .append(safe(rs.getString("full_name")))
                            .append("\n");
                }

                if (!hasData) {
                    sb.append("- No active appointments.\n");
                }
            }

        } catch (SQLException e) {
            return "Error loading doctor schedule: " + e.getMessage();
        }

        return sb.toString();
    }

    private void openDoctorScheduleDialog(String doctorUsername) {
        if (doctorUsername == null || doctorUsername.trim().isEmpty() || doctorUsername.equalsIgnoreCase("N/A")) {
            JOptionPane.showMessageDialog(this, "No preferred doctor selected for this appointment.");
            return;
        }

        JTextArea txtHistory = new JTextArea(getDoctorScheduleText(doctorUsername));
        txtHistory.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtHistory.setEditable(false);
        txtHistory.setLineWrap(true);
        txtHistory.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(txtHistory);
        scroll.setPreferredSize(new Dimension(600, 400));

        JOptionPane.showMessageDialog(this, scroll, "Doctor Schedule", JOptionPane.INFORMATION_MESSAGE);
    }

    private void sendAppointmentToDoctorStaff(PendingAppointmentData data, DoctorItem doctor, DoctorStaffItem doctorStaff) {
        boolean withinLimit = doctorCanAcceptMoreAppointments(doctor.username, data.preferredDate);

        if (!withinLimit) {
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Warning: This doctor may have reached the quoted daily appointment limit for this date.\n\n"
                            + "Doctor staff will still screen the request, and the doctor may decide whether to accept extra patients.\n\n"
                            + "Continue forwarding to doctor staff?",
                    "Doctor Limit Warning",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }
        }

        String doctorStaffNote = withinLimit
                ? "Forwarded by general staff for doctor staff screening."
                : "Forwarded by general staff. Doctor may have reached the quoted daily limit; doctor staff must verify.";

        String insertAppointment = "INSERT INTO appointments "
                + "(patient_username, full_name, sex, date_of_birth, contact_number, email, address, "
                + "booking_for, beneficiary_name, beneficiary_sex, beneficiary_date_of_birth, "
                + "beneficiary_contact_number, beneficiary_email, beneficiary_address, "
                + "clinic_username, clinic_name, assigned_doctor_username, assigned_doctor_name, "
                + "assigned_doctor_staff_username, assigned_doctor_staff_name, "
                + "appointment_type, consultation_mode, appointment_date, appointment_time, selected_symptoms, "
                + "reason_for_visit, medical_history, appointment_status, doctor_staff_status, doctor_staff_note, "
                + "payment_status, receipt_number, payment_method, appointment_fee, online_payment_reference, "
                + "payee_gcash_number, no_refund_agreed) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, "
                + "'PENDING_DOCTOR_STAFF', 'PENDING_DOCTOR_STAFF', ?, ?, ?, ?, ?, ?, ?, ?)";

        String deletePending = "DELETE FROM appointment_pending WHERE id = ?";

        String updateReceipt = "UPDATE medical_receipts "
                + "SET appointment_id = ? "
                + "WHERE receipt_number = ? "
                + "AND patient_username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstInsert = conn.prepareStatement(insertAppointment, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement pstDelete = conn.prepareStatement(deletePending);
                 PreparedStatement pstReceipt = conn.prepareStatement(updateReceipt)) {

                pstInsert.setString(1, data.patientUsername);
                pstInsert.setString(2, data.fullName);
                pstInsert.setString(3, data.sex);
                pstInsert.setString(4, data.dateOfBirth);
                pstInsert.setString(5, data.contactNumber);
                pstInsert.setString(6, data.email);
                pstInsert.setString(7, data.address);
                pstInsert.setString(8, data.bookingFor);
                pstInsert.setString(9, data.beneficiaryName);
                pstInsert.setString(10, data.beneficiarySex);
                pstInsert.setString(11, data.beneficiaryDateOfBirth);
                pstInsert.setString(12, data.beneficiaryContactNumber);
                pstInsert.setString(13, data.beneficiaryEmail);
                pstInsert.setString(14, data.beneficiaryAddress);
                pstInsert.setString(15, data.clinicUsername);
                pstInsert.setString(16, data.clinicName);
                pstInsert.setString(17, doctor.username);
                pstInsert.setString(18, doctor.fullName);
                pstInsert.setString(19, doctorStaff.username);
                pstInsert.setString(20, doctorStaff.fullName);
                pstInsert.setString(21, data.appointmentType);
                pstInsert.setString(22, data.consultationMode);
                pstInsert.setString(23, data.preferredDate);
                pstInsert.setString(24, data.preferredTime);
                pstInsert.setString(25, data.selectedSymptoms);
                pstInsert.setString(26, data.reasonForVisit);
                pstInsert.setString(27, data.medicalHistory);
                pstInsert.setString(28, doctorStaffNote);
                pstInsert.setString(29, data.paymentStatus);
                pstInsert.setString(30, data.receiptNumber);
                pstInsert.setString(31, data.paymentMethod);
                pstInsert.setDouble(32, data.appointmentFee);
                pstInsert.setString(33, data.onlinePaymentReference);
                pstInsert.setString(34, data.payeeGcashNumber);
                pstInsert.setInt(35, data.noRefundAgreed ? 1 : 0);

                pstInsert.executeUpdate();

                int newAppointmentId = 0;

                ResultSet keys = pstInsert.getGeneratedKeys();
                if (keys.next()) {
                    newAppointmentId = keys.getInt(1);
                }

                if (data.receiptNumber != null && !data.receiptNumber.trim().isEmpty() && newAppointmentId > 0) {
                    pstReceipt.setInt(1, newAppointmentId);
                    pstReceipt.setString(2, data.receiptNumber);
                    pstReceipt.setString(3, data.patientUsername);
                    pstReceipt.executeUpdate();
                }

                pstDelete.setInt(1, data.id);
                pstDelete.executeUpdate();

                NotificationService.send(
                        conn,
                        doctorStaff.username,
                        AppSession.loggedInUsername,
                        "Staff",
                        "APPOINTMENT_SENT_TO_DOCTOR_STAFF",
                        newAppointmentId,
                        "Appointment for Screening",
                        "A new appointment request has been sent for doctor staff screening.\n\n"
                                + "Patient: " + getDisplayPatientName(data) + "\n"
                                + "Doctor: " + doctor.fullName + "\n"
                                + "Schedule: " + data.preferredDate + " at " + data.preferredTime + "\n"
                                + "Payment: " + data.paymentStatus + " | " + data.paymentMethod
                );

                NotificationService.send(
                        conn,
                        data.patientUsername,
                        AppSession.loggedInUsername,
                        "Staff",
                        "APPOINTMENT_UNDER_DOCTOR_STAFF_SCREENING",
                        newAppointmentId,
                        "Appointment Under Doctor Staff Screening",
                        "Your appointment request has been forwarded to the doctor's staff for screening.\n\n"
                                + "Doctor: " + doctor.fullName + "\n"
                                + "Clinic: " + data.clinicName
                );

                conn.commit();

                JOptionPane.showMessageDialog(this, "Appointment sent to doctor staff successfully.");
                showPendingAppointmentCards();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error sending appointment to doctor staff: " + e.getMessage());
        }
    }

    private boolean doctorCanAcceptMoreAppointments(String doctorUsername, String appointmentDate) {
        String limitQuery = "SELECT max_appointments_per_day FROM doctor_profiles WHERE username = ?";
        String countQuery = "SELECT COUNT(*) FROM appointments "
                + "WHERE assigned_doctor_username = ? "
                + "AND appointment_date = ? "
                + "AND appointment_status IN ('PENDING_DOCTOR_STAFF', 'FOR_DOCTOR_REVIEW', 'APPROVED')";

        try (Connection conn = DBConnection.getConnection()) {
            int maxLimit = 10;

            try (PreparedStatement pstLimit = conn.prepareStatement(limitQuery)) {
                pstLimit.setString(1, doctorUsername);
                ResultSet rsLimit = pstLimit.executeQuery();

                if (rsLimit.next()) {
                    maxLimit = rsLimit.getInt("max_appointments_per_day");
                }
            }

            try (PreparedStatement pstCount = conn.prepareStatement(countQuery)) {
                pstCount.setString(1, doctorUsername);
                pstCount.setString(2, appointmentDate);
                ResultSet rsCount = pstCount.executeQuery();

                if (rsCount.next()) {
                    return rsCount.getInt(1) < maxLimit;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error checking doctor limit: " + e.getMessage());
        }

        return false;
    }

    private void returnAppointmentToPatient(int pendingId, String patientUsername) {
        String reason = JOptionPane.showInputDialog(
                this,
                "Enter reason/message for returning this appointment request:",
                "Return Appointment Request",
                JOptionPane.WARNING_MESSAGE
        );

        if (reason == null) {
            return;
        }

        reason = reason.trim();

        if (reason.isEmpty()) {
            JOptionPane.showMessageDialog(this, "A message is required when returning an appointment request.");
            return;
        }

        String update = "UPDATE appointment_pending "
                + "SET general_staff_status = 'RETURNED_BY_STAFF', general_staff_note = ? "
                + "WHERE id = ? AND clinic_username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pst = conn.prepareStatement(update)) {
                pst.setString(1, reason);
                pst.setInt(2, pendingId);
                pst.setString(3, staffFacility.clinicUsername);
                pst.executeUpdate();

                NotificationService.send(
                        conn,
                        patientUsername,
                        AppSession.loggedInUsername,
                        "Staff",
                        "APPOINTMENT_RETURNED",
                        pendingId,
                        "Appointment Request Returned",
                        "Your appointment request was returned by clinic staff.\n\nReason: " + reason
                );

                conn.commit();

                JOptionPane.showMessageDialog(this, "Appointment request returned to patient.");
                showPendingAppointmentCards();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error returning appointment request: " + e.getMessage());
        }
    }

    private void showSentAppointmentCards() {
        clearContent();

        
        addStaffInnerPageBackground(AppUIConfig.STAFF_SENT_BG, "GENERAL STAFF SENT APPOINTMENTS BACKGROUND PLACEHOLDER");
if (!hasClinicAssignment()) {
            showHomeContent();
            return;
        }

        JLabel title = new JLabel("Sent Appointments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Appointments forwarded by general staff to doctor staff.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 820, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT id, patient_username, full_name, assigned_doctor_name, assigned_doctor_staff_name, "
                + "appointment_type, consultation_mode, appointment_date, appointment_time, reason_for_visit, "
                + "appointment_status, doctor_staff_status, payment_status "
                + "FROM appointments "
                + "WHERE clinic_username = ? "
                + "ORDER BY created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, staffFacility.clinicUsername);

            ResultSet rs = pst.executeQuery();

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;

                JPanel card = createSentAppointmentCard(
                        rs.getInt("id"),
                        rs.getString("patient_username"),
                        rs.getString("full_name"),
                        rs.getString("assigned_doctor_name"),
                        rs.getString("assigned_doctor_staff_name"),
                        rs.getString("appointment_type"),
                        rs.getString("consultation_mode"),
                        rs.getString("appointment_date"),
                        rs.getString("appointment_time"),
                        rs.getString("reason_for_visit"),
                        rs.getString("appointment_status"),
                        rs.getString("doctor_staff_status"),
                        rs.getString("payment_status")
                );

                cardsPanel.add(card);
            }

            if (!hasData) {
                JLabel noData = new JLabel("No sent appointments found.");
                noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
                noData.setForeground(new Color(100, 100, 100));
                noData.setBounds(45, 130, 600, 40);
                contentPanel.add(noData);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading sent appointments: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createSentAppointmentCard(
            int appointmentId,
            String patientUsername,
            String fullName,
            String doctorName,
            String doctorStaffName,
            String appointmentType,
            String consultationMode,
            String appointmentDate,
            String appointmentTime,
            String reason,
            String status,
            String doctorStaffStatus,
            String paymentStatus
    ) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(400, 285));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblId = new JLabel("Appointment ID: " + appointmentId);
        lblId.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblId.setForeground(darkColor);
        lblId.setBounds(20, 15, 360, 25);
        card.add(lblId);

        JLabel lblPatient = new JLabel("Patient: " + safe(fullName) + " (" + safe(patientUsername) + ")");
        lblPatient.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPatient.setBounds(20, 45, 360, 22);
        card.add(lblPatient);

        JLabel lblDoctor = new JLabel("Doctor: " + safe(doctorName));
        lblDoctor.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDoctor.setBounds(20, 70, 360, 22);
        card.add(lblDoctor);

        JLabel lblDoctorStaff = new JLabel("Doctor Staff: " + safe(doctorStaffName));
        lblDoctorStaff.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDoctorStaff.setBounds(20, 95, 360, 22);
        card.add(lblDoctorStaff);

        JLabel lblType = new JLabel("Type / Mode: " + safe(appointmentType) + " | " + safe(consultationMode));
        lblType.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblType.setBounds(20, 120, 360, 22);
        card.add(lblType);

        JLabel lblSchedule = new JLabel("Schedule: " + safe(appointmentDate) + " at " + safe(appointmentTime));
        lblSchedule.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSchedule.setBounds(20, 145, 360, 22);
        card.add(lblSchedule);

        JLabel lblStatus = new JLabel("Status: " + safe(status) + " | Doctor Staff: " + safe(doctorStaffStatus));
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatus.setForeground(getStatusColor(status));
        lblStatus.setBounds(20, 170, 360, 22);
        card.add(lblStatus);

        JLabel lblPayment = new JLabel("Payment: " + safe(paymentStatus));
        lblPayment.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPayment.setForeground(getStatusColor(paymentStatus));
        lblPayment.setBounds(20, 195, 360, 22);
        card.add(lblPayment);

        JTextArea txtReason = new JTextArea("Reason: " + safe(reason));
        txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        txtReason.setEditable(false);
        txtReason.setBackground(Color.WHITE);
        txtReason.setBounds(20, 225, 360, 45);
        card.add(txtReason);

        return card;
    }

    private void showClinicDoctorCards() {
        clearContent();

        
        addStaffInnerPageBackground(AppUIConfig.STAFF_CLINIC_DOCTORS_BG, "GENERAL STAFF CLINIC DOCTORS BACKGROUND PLACEHOLDER");
if (!hasClinicAssignment()) {
            showHomeContent();
            return;
        }

        JLabel title = new JLabel("Clinic Doctors");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Doctors currently active under " + staffFacility.clinicName + ".");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 820, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT dp.username, dp.full_name, dp.specialty, dp.email, dp.contact_number, "
                + "dp.max_appointments_per_day, dp.allows_online_appointment, dp.allows_f2f_appointment, "
                + "df.consultation_fee, df.gcash_number "
                + "FROM doctor_residencies dr "
                + "JOIN doctor_profiles dp ON dr.doctor_username = dp.username "
                + "LEFT JOIN doctor_fees df ON dp.username = df.doctor_username "
                + "WHERE dr.clinic_username = ? "
                + "AND dr.status = 'active' "
                + "ORDER BY dp.full_name ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, staffFacility.clinicUsername);
            ResultSet rs = pst.executeQuery();

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                cardsPanel.add(createDoctorInfoCard(
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("specialty"),
                        rs.getString("email"),
                        rs.getString("contact_number"),
                        rs.getInt("max_appointments_per_day"),
                        rs.getInt("allows_online_appointment") == 1,
                        rs.getInt("allows_f2f_appointment") == 1,
                        rs.getDouble("consultation_fee"),
                        rs.getString("gcash_number")
                ));
            }

            if (!hasData) {
                JLabel noData = new JLabel("No clinic doctors found.");
                noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
                noData.setForeground(new Color(100, 100, 100));
                noData.setBounds(45, 130, 600, 40);
                contentPanel.add(noData);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading clinic doctors: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createDoctorInfoCard(
            String username,
            String fullName,
            String specialty,
            String email,
            String contact,
            int maxLimit,
            boolean allowsOnline,
            boolean allowsF2F,
            double fee,
            String gcash
    ) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(400, 260));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblName = new JLabel("<html><b>" + safe(fullName) + "</b></html>");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblName.setForeground(darkColor);
        lblName.setBounds(20, 12, 360, 35);
        card.add(lblName);

        JLabel lblUser = new JLabel("Username: " + safe(username));
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUser.setBounds(20, 52, 360, 22);
        card.add(lblUser);

        JLabel lblSpec = new JLabel("Specialty: " + safe(specialty));
        lblSpec.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSpec.setBounds(20, 77, 360, 22);
        card.add(lblSpec);

        JLabel lblContact = new JLabel("Contact: " + safe(contact));
        lblContact.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblContact.setBounds(20, 102, 360, 22);
        card.add(lblContact);

        JLabel lblEmail = new JLabel("Email: " + safe(email));
        lblEmail.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblEmail.setBounds(20, 127, 360, 22);
        card.add(lblEmail);

        JLabel lblLimit = new JLabel("Daily Limit: " + maxLimit + " appointment(s)");
        lblLimit.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblLimit.setBounds(20, 152, 360, 22);
        card.add(lblLimit);

        JLabel lblMode = new JLabel("Mode: " + (allowsOnline ? "Online " : "") + (allowsF2F ? "Face-to-Face" : ""));
        lblMode.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMode.setBounds(20, 177, 360, 22);
        card.add(lblMode);

        JLabel lblFee = new JLabel("Fee: PHP " + String.format("%.2f", fee) + " | GCash: " + safe(gcash));
        lblFee.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblFee.setBounds(20, 202, 360, 22);
        card.add(lblFee);

        JLabel lblNote = new JLabel("Doctor staff handles schedule screening.");
        lblNote.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblNote.setForeground(new Color(100, 100, 100));
        lblNote.setBounds(20, 225, 320, 22);
        card.add(lblNote);

        return card;
    }


    private void showPatientDoctorHistoryDialog(PendingAppointmentData data) {
        if (data.preferredDoctorUsername == null
                || data.preferredDoctorUsername.trim().isEmpty()
                || data.preferredDoctorUsername.equalsIgnoreCase("RECOMMEND")) {
            JOptionPane.showMessageDialog(this,
                    "No specific doctor was selected yet.\n\n"
                            + "Choose a doctor first in Send to Doctor Staff, then use View Patient History there.");
            return;
        }

        JTextArea txtHistory = new JTextArea(getPatientHistoryWithDoctorText(data.patientUsername, data.preferredDoctorUsername));
        txtHistory.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtHistory.setEditable(false);
        txtHistory.setLineWrap(true);
        txtHistory.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(txtHistory);
        scroll.setPreferredSize(new Dimension(650, 420));

        JOptionPane.showMessageDialog(this, scroll,
                "Patient History with " + safe(data.preferredDoctorName),
                JOptionPane.INFORMATION_MESSAGE);
    }

    private String getPatientHistoryWithDoctorText(String patientUsername, String doctorUsername) {
        StringBuilder sb = new StringBuilder();
        sb.append("PATIENT HISTORY WITH SELECTED DOCTOR\n");
        sb.append("Patient Username: ").append(safe(patientUsername)).append("\n");
        sb.append("Doctor Username: ").append(safe(doctorUsername)).append("\n\n");

        String activeQuery = "SELECT id, appointment_date, appointment_time, appointment_status, reason_for_visit, payment_status "
                + "FROM appointments "
                + "WHERE patient_username = ? AND assigned_doctor_username = ? "
                + "ORDER BY appointment_date DESC, appointment_time DESC";

        String historyQuery = "SELECT original_appointment_id, appointment_date, appointment_time, final_status, final_message "
                + "FROM appointment_history "
                + "WHERE patient_username = ? AND doctor_username = ? "
                + "ORDER BY history_date DESC";

        try (Connection conn = DBConnection.getConnection()) {
            sb.append("ACTIVE / ONGOING RECORDS:\n");
            boolean hasActive = false;

            try (PreparedStatement pst = conn.prepareStatement(activeQuery)) {
                pst.setString(1, patientUsername);
                pst.setString(2, doctorUsername);
                ResultSet rs = pst.executeQuery();

                while (rs.next()) {
                    hasActive = true;
                    sb.append("- ID #").append(rs.getInt("id"))
                            .append(" | ").append(formatDateWithDay(rs.getString("appointment_date")))
                            .append(" at ").append(formatDisplayTime(rs.getString("appointment_time")))
                            .append(" | ").append(safe(rs.getString("appointment_status")))
                            .append(" | Payment: ").append(safe(rs.getString("payment_status")))
                            .append("\n  Reason: ").append(safe(rs.getString("reason_for_visit")))
                            .append("\n");
                }
            }

            if (!hasActive) {
                sb.append("- No active appointment records with this doctor.\n");
            }

            sb.append("\nPAST / FINALIZED RECORDS:\n");
            boolean hasHistory = false;

            try (PreparedStatement pst = conn.prepareStatement(historyQuery)) {
                pst.setString(1, patientUsername);
                pst.setString(2, doctorUsername);
                ResultSet rs = pst.executeQuery();

                while (rs.next()) {
                    hasHistory = true;
                    sb.append("- Original ID #").append(rs.getInt("original_appointment_id"))
                            .append(" | ").append(formatDateWithDay(rs.getString("appointment_date")))
                            .append(" at ").append(formatDisplayTime(rs.getString("appointment_time")))
                            .append(" | ").append(safe(rs.getString("final_status")))
                            .append("\n  Message: ").append(safe(rs.getString("final_message")))
                            .append("\n");
                }
            }

            if (!hasHistory) {
                sb.append("- No finalized history records with this doctor.\n");
            }

        } catch (SQLException e) {
            return "Error loading patient history: " + e.getMessage();
        }

        return sb.toString();
    }

    private void showAllAppointmentsPage() {
        clearContent();

        
        addStaffInnerPageBackground(AppUIConfig.STAFF_ALL_APPOINTMENTS_BG, "GENERAL STAFF ALL APPOINTMENTS BACKGROUND PLACEHOLDER");
if (!hasClinicAssignment()) {
            showHomeContent();
            return;
        }

        JLabel title = new JLabel("All Appointments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Search ongoing, pending, approved, done, rejected, and cancelled appointments by ID or patient name.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 850, 30);
        contentPanel.add(subtitle);

        JTextField txtSearch = new JTextField();
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtSearch.setBounds(40, 105, 360, 36);
        contentPanel.add(txtSearch);

        JButton btnSearch = createPrimaryButton("Search", 420, 105, 120, 36);
        contentPanel.add(btnSearch);

        JButton btnLoadAll = createSecondaryButton("Load All", 560, 105, 120, 36);
        contentPanel.add(btnLoadAll);

        JPanel cardsPanel = new JPanel();
        cardsPanel.setLayout(new GridLayout(0, 2, 20, 20));
        cardsPanel.setBackground(contentPanel.getBackground());
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(cardsPanel);
        scrollPane.setBounds(40, 155, 860, 465);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);
        contentPanel.add(scrollPane);

        btnSearch.addActionListener(e -> loadAllAppointments(cardsPanel, txtSearch.getText().trim()));
        btnLoadAll.addActionListener(e -> {
            txtSearch.setText("");
            loadAllAppointments(cardsPanel, "");
        });

        loadAllAppointments(cardsPanel, "");

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void loadAllAppointments(JPanel cardsPanel, String searchText) {
        cardsPanel.removeAll();
        boolean hasData = false;
        String like = "%" + (searchText == null ? "" : searchText.trim()) + "%";
        boolean hasSearch = searchText != null && !searchText.trim().isEmpty();

        String pendingQuery = "SELECT id, patient_username, full_name, clinic_name, preferred_doctor_name AS doctor_name, "
                + "preferred_date AS appt_date, preferred_time AS appt_time, general_staff_status AS status_value, "
                + "payment_status, reason_for_visit "
                + "FROM appointment_pending "
                + "WHERE clinic_username = ? "
                + (hasSearch ? "AND (CAST(id AS CHAR) LIKE ? OR full_name LIKE ? OR patient_username LIKE ?) " : "")
                + "ORDER BY submission_date DESC";

        String activeQuery = "SELECT id, patient_username, full_name, clinic_name, assigned_doctor_name AS doctor_name, "
                + "appointment_date AS appt_date, appointment_time AS appt_time, appointment_status AS status_value, "
                + "payment_status, reason_for_visit "
                + "FROM appointments "
                + "WHERE clinic_username = ? "
                + (hasSearch ? "AND (CAST(id AS CHAR) LIKE ? OR full_name LIKE ? OR patient_username LIKE ?) " : "")
                + "ORDER BY created_at DESC";

        String historyQuery = "SELECT original_appointment_id AS id, patient_username, doctor_name, clinic_name, "
                + "appointment_date AS appt_date, appointment_time AS appt_time, final_status AS status_value, "
                + "final_message AS reason_for_visit "
                + "FROM appointment_history "
                + "WHERE clinic_username = ? "
                + (hasSearch ? "AND (CAST(original_appointment_id AS CHAR) LIKE ? OR patient_username LIKE ? OR doctor_name LIKE ?) " : "")
                + "ORDER BY history_date DESC";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement pst = conn.prepareStatement(pendingQuery)) {
                pst.setString(1, staffFacility.clinicUsername);
                if (hasSearch) {
                    pst.setString(2, like);
                    pst.setString(3, like);
                    pst.setString(4, like);
                }
                ResultSet rs = pst.executeQuery();
                while (rs.next()) {
                    hasData = true;
                    cardsPanel.add(createAllAppointmentCard(
                            "Pending Request",
                            rs.getInt("id"),
                            rs.getString("patient_username"),
                            rs.getString("full_name"),
                            rs.getString("doctor_name"),
                            rs.getString("clinic_name"),
                            rs.getString("appt_date"),
                            rs.getString("appt_time"),
                            rs.getString("status_value"),
                            rs.getString("payment_status"),
                            rs.getString("reason_for_visit")
                    ));
                }
            }

            try (PreparedStatement pst = conn.prepareStatement(activeQuery)) {
                pst.setString(1, staffFacility.clinicUsername);
                if (hasSearch) {
                    pst.setString(2, like);
                    pst.setString(3, like);
                    pst.setString(4, like);
                }
                ResultSet rs = pst.executeQuery();
                while (rs.next()) {
                    hasData = true;
                    cardsPanel.add(createAllAppointmentCard(
                            "Active/Ongoing",
                            rs.getInt("id"),
                            rs.getString("patient_username"),
                            rs.getString("full_name"),
                            rs.getString("doctor_name"),
                            rs.getString("clinic_name"),
                            rs.getString("appt_date"),
                            rs.getString("appt_time"),
                            rs.getString("status_value"),
                            rs.getString("payment_status"),
                            rs.getString("reason_for_visit")
                    ));
                }
            }

            try (PreparedStatement pst = conn.prepareStatement(historyQuery)) {
                pst.setString(1, staffFacility.clinicUsername);
                if (hasSearch) {
                    pst.setString(2, like);
                    pst.setString(3, like);
                    pst.setString(4, like);
                }
                ResultSet rs = pst.executeQuery();
                while (rs.next()) {
                    hasData = true;
                    cardsPanel.add(createAllAppointmentCard(
                            "History",
                            rs.getInt("id"),
                            rs.getString("patient_username"),
                            "N/A",
                            rs.getString("doctor_name"),
                            rs.getString("clinic_name"),
                            rs.getString("appt_date"),
                            rs.getString("appt_time"),
                            rs.getString("status_value"),
                            "N/A",
                            rs.getString("reason_for_visit")
                    ));
                }
            }

            if (!hasData) {
                JLabel noData = new JLabel("No appointment records found.");
                noData.setFont(new Font("Segoe UI", Font.BOLD, 16));
                noData.setForeground(new Color(100, 100, 100));
                cardsPanel.add(noData);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading all appointments: " + e.getMessage());
        }

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private JPanel createAllAppointmentCard(
            String recordType,
            int appointmentId,
            String patientUsername,
            String patientName,
            String doctorName,
            String clinicName,
            String appointmentDate,
            String appointmentTime,
            String status,
            String paymentStatus,
            String reason
    ) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(400, 285));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblType = new JLabel(recordType + " #" + appointmentId);
        lblType.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblType.setForeground(darkColor);
        lblType.setBounds(20, 15, 360, 25);
        card.add(lblType);

        JLabel lblPatient = new JLabel("Patient: " + safe(patientName) + " (" + safe(patientUsername) + ")");
        lblPatient.setBounds(20, 45, 360, 22);
        card.add(lblPatient);

        JLabel lblDoctor = new JLabel("Doctor: " + safe(doctorName));
        lblDoctor.setBounds(20, 70, 360, 22);
        card.add(lblDoctor);

        JLabel lblClinic = new JLabel("Clinic: " + safe(clinicName));
        lblClinic.setBounds(20, 95, 360, 22);
        card.add(lblClinic);

        JLabel lblSchedule = new JLabel("Schedule: " + formatDateWithDay(appointmentDate) + " at " + formatDisplayTime(appointmentTime));
        lblSchedule.setBounds(20, 120, 360, 22);
        card.add(lblSchedule);

        JLabel lblStatus = new JLabel("Status: " + safe(status));
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatus.setForeground(getStatusColor(status));
        lblStatus.setBounds(20, 145, 360, 22);
        card.add(lblStatus);

        JLabel lblPayment = new JLabel("Payment: " + safe(paymentStatus));
        lblPayment.setBounds(20, 170, 360, 22);
        card.add(lblPayment);

        JTextArea txtReason = new JTextArea("Reason/Message: " + safe(reason));
        txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        txtReason.setEditable(false);
        txtReason.setBackground(Color.WHITE);
        txtReason.setBounds(20, 200, 360, 60);
        card.add(txtReason);

        return card;
    }

    private String formatDisplayTime(String timeValue) {
        if (timeValue == null || timeValue.trim().isEmpty()) {
            return "N/A";
        }

        try {
            String cleaned = timeValue.trim();
            if (cleaned.length() >= 5) {
                cleaned = cleaned.substring(0, 5);
            }
            java.time.LocalTime time = java.time.LocalTime.parse(cleaned);
            return time.format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a"));
        } catch (Exception e) {
            return timeValue;
        }
    }

    private String formatDateWithDay(String dateValue) {
        if (dateValue == null || dateValue.trim().isEmpty()) {
            return "N/A";
        }

        try {
            java.time.LocalDate date = java.time.LocalDate.parse(dateValue.trim());
            return date.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, yyyy-MM-dd"));
        } catch (Exception e) {
            return dateValue;
        }
    }

    private PendingAppointmentData getPendingAppointmentData(int pendingId) {
        String query = "SELECT id, patient_username, full_name, sex, date_of_birth, contact_number, email, address, "
                + "booking_for, beneficiary_name, beneficiary_sex, beneficiary_date_of_birth, "
                + "beneficiary_contact_number, beneficiary_email, beneficiary_address, "
                + "clinic_username, clinic_name, appointment_type, consultation_mode, "
                + "preferred_doctor_username, preferred_doctor_name, preferred_date, preferred_time, "
                + "selected_symptoms, reason_for_visit, medical_history, payment_status, receipt_number, "
                + "payment_method, appointment_fee, online_payment_reference, payee_gcash_number, no_refund_agreed "
                + "FROM appointment_pending "
                + "WHERE id = ? "
                + "AND clinic_username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, pendingId);
            pst.setString(2, staffFacility.clinicUsername);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return mapPendingAppointment(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error loading pending appointment data: " + e.getMessage());
        }

        return null;
    }

    private PendingAppointmentData mapPendingAppointment(ResultSet rs) throws SQLException {
        return new PendingAppointmentData(
                rs.getInt("id"),
                rs.getString("patient_username"),
                rs.getString("full_name"),
                rs.getString("sex"),
                rs.getString("date_of_birth"),
                rs.getString("contact_number"),
                rs.getString("email"),
                rs.getString("address"),
                rs.getString("booking_for"),
                rs.getString("beneficiary_name"),
                rs.getString("beneficiary_sex"),
                rs.getString("beneficiary_date_of_birth"),
                rs.getString("beneficiary_contact_number"),
                rs.getString("beneficiary_email"),
                rs.getString("beneficiary_address"),
                rs.getString("clinic_username"),
                rs.getString("clinic_name"),
                rs.getString("appointment_type"),
                rs.getString("consultation_mode"),
                rs.getString("preferred_doctor_username"),
                rs.getString("preferred_doctor_name"),
                rs.getString("preferred_date"),
                rs.getString("preferred_time"),
                rs.getString("selected_symptoms"),
                rs.getString("reason_for_visit"),
                rs.getString("medical_history"),
                rs.getString("payment_status"),
                rs.getString("receipt_number"),
                rs.getString("payment_method"),
                rs.getDouble("appointment_fee"),
                rs.getString("online_payment_reference"),
                rs.getString("payee_gcash_number"),
                rs.getInt("no_refund_agreed") == 1
        );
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

    private StaffFacilityInfo getStaffFacilityInfo() {
        String query = "SELECT clinic_username, clinic_name, staff_type "
                + "FROM staff_profiles "
                + "WHERE username = ? "
                + "AND status = 'active' "
                + "AND verification_status IN ('approved', 'active')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new StaffFacilityInfo(
                        rs.getString("clinic_username"),
                        rs.getString("clinic_name"),
                        rs.getString("staff_type")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private boolean hasClinicAssignment() {
        if (staffFacility == null
                || staffFacility.clinicUsername == null
                || staffFacility.clinicUsername.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Your staff account has no active clinic assignment.\n"
                            + "Please contact your clinic administrator.");
            return false;
        }

        return true;
    }

    private void showAppointmentDetails(PendingAppointmentData data) {
        String details = "<html><body style='width:500px;'>"
                + "<center><h2>Appointment Request #" + data.id + "</h2></center>"
                + "<b>Patient Account:</b> " + safe(data.patientUsername) + "<br>"
                + "<b>Patient Name:</b> " + safe(data.fullName) + "<br>"
                + "<b>Booking For:</b> " + safe(data.bookingFor) + "<br>"
                + "<b>Beneficiary:</b> " + safe(data.beneficiaryName) + "<br>"
                + "<b>Sex:</b> " + safe(data.sex) + "<br>"
                + "<b>Contact:</b> " + safe(data.contactNumber) + "<br>"
                + "<b>Email:</b> " + safe(data.email) + "<br><br>"
                + "<b>Appointment Type:</b> " + safe(data.appointmentType) + "<br>"
                + "<b>Consultation Mode:</b> " + safe(data.consultationMode) + "<br>"
                + "<b>Preferred Doctor:</b> " + safe(data.preferredDoctorName) + "<br>"
                + "<b>Preferred Schedule:</b> " + safe(data.preferredDate) + " at " + safe(data.preferredTime) + "<br><br>"
                + "<b>Payment Method:</b> " + safe(data.paymentMethod) + "<br>"
                + "<b>Payment Status:</b> " + safe(data.paymentStatus) + "<br>"
                + "<b>Receipt No.:</b> " + safe(data.receiptNumber) + "<br>"
                + "<b>Fee:</b> PHP " + String.format("%.2f", data.appointmentFee) + "<br>"
                + "<b>No Refund Agreed:</b> " + (data.noRefundAgreed ? "Yes" : "No") + "<br><br>"
                + "<b>Selected Symptoms:</b><br>" + safe(data.selectedSymptoms) + "<br><br>"
                + "<b>Reason / Symptoms:</b><br>" + safe(data.reasonForVisit) + "<br><br>"
                + "<b>Medical History:</b><br>" + safe(data.medicalHistory)
                + "</body></html>";

        JOptionPane.showMessageDialog(this, details, "Appointment Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private String getDisplayPatientName(PendingAppointmentData data) {
        if (data.bookingFor != null
                && !data.bookingFor.equalsIgnoreCase("SELF")
                && data.beneficiaryName != null
                && !data.beneficiaryName.trim().isEmpty()) {
            return data.beneficiaryName;
        }

        return data.fullName;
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

    private Color getStatusColor(String status) {
        if (status == null) {
            return new Color(100, 100, 100);
        }

        switch (status.toLowerCase()) {
            case "paid":
            case "approved":
            case "active":
            case "pending_confirmation":
                return new Color(22, 163, 74);

            case "pay_on_site":
            case "pending_doctor":
            case "pending_doctor_staff":
            case "for_doctor_review":
            case "pending":
                return new Color(217, 119, 6);

            case "returned_by_staff":
            case "rejected":
            case "cancelled":
            case "deleted":
                return new Color(153, 27, 27);

            default:
                return new Color(100, 100, 100);
        }
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "N/A" : value;
    }

    private static class StaffFacilityInfo {
        String clinicUsername;
        String clinicName;
        String staffType;

        StaffFacilityInfo(String clinicUsername, String clinicName, String staffType) {
            this.clinicUsername = clinicUsername;
            this.clinicName = clinicName;
            this.staffType = staffType;
        }
    }

    private static class DoctorStaffItem {
        String username;
        String fullName;
        String position;

        DoctorStaffItem(String username, String fullName, String position) {
            this.username = username;
            this.fullName = fullName;
            this.position = position;
        }

        @Override
        public String toString() {
            if ("N/A".equals(username)) {
                return fullName;
            }
            return fullName + " - " + position;
        }
    }

    private static class DoctorItem {
        String username;
        String fullName;
        String specialty;

        DoctorItem(String username, String fullName, String specialty) {
            this.username = username;
            this.fullName = fullName;
            this.specialty = specialty;
        }

        @Override
        public String toString() {
            if ("N/A".equals(username)) {
                return fullName;
            }
            return fullName + " - " + specialty;
        }
    }

    private static class PendingAppointmentData {
        int id;
        String patientUsername;
        String fullName;
        String sex;
        String dateOfBirth;
        String contactNumber;
        String email;
        String address;
        String bookingFor;
        String beneficiaryName;
        String beneficiarySex;
        String beneficiaryDateOfBirth;
        String beneficiaryContactNumber;
        String beneficiaryEmail;
        String beneficiaryAddress;
        String clinicUsername;
        String clinicName;
        String appointmentType;
        String consultationMode;
        String preferredDoctorUsername;
        String preferredDoctorName;
        String preferredDate;
        String preferredTime;
        String selectedSymptoms;
        String reasonForVisit;
        String medicalHistory;
        String paymentStatus;
        String receiptNumber;
        String paymentMethod;
        double appointmentFee;
        String onlinePaymentReference;
        String payeeGcashNumber;
        boolean noRefundAgreed;

        PendingAppointmentData(
                int id,
                String patientUsername,
                String fullName,
                String sex,
                String dateOfBirth,
                String contactNumber,
                String email,
                String address,
                String bookingFor,
                String beneficiaryName,
                String beneficiarySex,
                String beneficiaryDateOfBirth,
                String beneficiaryContactNumber,
                String beneficiaryEmail,
                String beneficiaryAddress,
                String clinicUsername,
                String clinicName,
                String appointmentType,
                String consultationMode,
                String preferredDoctorUsername,
                String preferredDoctorName,
                String preferredDate,
                String preferredTime,
                String selectedSymptoms,
                String reasonForVisit,
                String medicalHistory,
                String paymentStatus,
                String receiptNumber,
                String paymentMethod,
                double appointmentFee,
                String onlinePaymentReference,
                String payeeGcashNumber,
                boolean noRefundAgreed
        ) {
            this.id = id;
            this.patientUsername = patientUsername;
            this.fullName = fullName;
            this.sex = sex;
            this.dateOfBirth = dateOfBirth;
            this.contactNumber = contactNumber;
            this.email = email;
            this.address = address;
            this.bookingFor = bookingFor;
            this.beneficiaryName = beneficiaryName;
            this.beneficiarySex = beneficiarySex;
            this.beneficiaryDateOfBirth = beneficiaryDateOfBirth;
            this.beneficiaryContactNumber = beneficiaryContactNumber;
            this.beneficiaryEmail = beneficiaryEmail;
            this.beneficiaryAddress = beneficiaryAddress;
            this.clinicUsername = clinicUsername;
            this.clinicName = clinicName;
            this.appointmentType = appointmentType;
            this.consultationMode = consultationMode;
            this.preferredDoctorUsername = preferredDoctorUsername;
            this.preferredDoctorName = preferredDoctorName;
            this.preferredDate = preferredDate;
            this.preferredTime = preferredTime;
            this.selectedSymptoms = selectedSymptoms;
            this.reasonForVisit = reasonForVisit;
            this.medicalHistory = medicalHistory;
            this.paymentStatus = paymentStatus;
            this.receiptNumber = receiptNumber;
            this.paymentMethod = paymentMethod;
            this.appointmentFee = appointmentFee;
            this.onlinePaymentReference = onlinePaymentReference;
            this.payeeGcashNumber = payeeGcashNumber;
            this.noRefundAgreed = noRefundAgreed;
        }
    }

    @Override
    protected void showInfo() {
        String message = "<html><body style='width:430px;'>"
                + "<center><h3>Staff Dashboard Guide</h3></center>"
                + "<b>This dashboard is used by general clinic staff.</b><br><br>"
                + "<b>Features:</b>"
                + "<ul>"
                + "<li><b>Pending Appointments:</b> View appointment requests for your clinic.</li>"
                + "<li><b>Send to Doctor Staff:</b> Forward appointment to the selected doctor staff.</li>"
                + "<li><b>Patient History:</b> Check whether the patient has previous records with the selected doctor.</li>"
                + "<li><b>All Appointments:</b> Search appointment records by ID or patient name.</li>"
                + "<li><b>Return / Reject:</b> Return an appointment request to the patient with a message.</li>"
                + "<li><b>Sent Appointments:</b> View forwarded appointments and current status.</li>"
                + "</ul>"
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Staff Features", JOptionPane.INFORMATION_MESSAGE);
    }
}
