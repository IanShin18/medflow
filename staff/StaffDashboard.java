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
    }

    private void showHomeContent() {
        clearContent();

        JLabel title = new JLabel("Staff Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 35, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Manage pending appointment requests and send them to doctors.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 80, 750, 30);
        contentPanel.add(subtitle);

        String facilityText = staffFacility == null
                ? "No approved facility assignment found."
                : "Assigned Facility: " + staffFacility.facilityName + " (" + staffFacility.facilityType + ")";

        JLabel facilityLabel = new JLabel(facilityText);
        facilityLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        facilityLabel.setForeground(darkColor);
        facilityLabel.setBounds(42, 115, 800, 30);
        contentPanel.add(facilityLabel);

        JPanel card1 = createCard(40, 170, 260, 190);
        JLabel c1Title = new JLabel("Pending Appointments");
        c1Title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c1Title.setBounds(20, 20, 220, 30);
        card1.add(c1Title);

        JLabel c1Desc = new JLabel("<html>View patient appointment requests waiting to be sent to a doctor.</html>");
        c1Desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c1Desc.setBounds(20, 60, 210, 75);
        card1.add(c1Desc);

        JButton c1Btn = createPrimaryButton("Review", 20, 145, 110, 32);
        c1Btn.addActionListener(e -> showPendingAppointmentCards());
        card1.add(c1Btn);
        contentPanel.add(card1);

        JPanel card2 = createCard(330, 170, 260, 190);
        JLabel c2Title = new JLabel("Sent Appointments");
        c2Title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c2Title.setBounds(20, 20, 220, 30);
        card2.add(c2Title);

        JLabel c2Desc = new JLabel("<html>View appointments already forwarded to doctors.</html>");
        c2Desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c2Desc.setBounds(20, 60, 210, 75);
        card2.add(c2Desc);

        JButton c2Btn = createPrimaryButton("View", 20, 145, 110, 32);
        c2Btn.addActionListener(e -> showSentAppointmentCards());
        card2.add(c2Btn);
        contentPanel.add(card2);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showPendingAppointmentCards() {
        clearContent();

        if (staffFacility == null) {
            JOptionPane.showMessageDialog(this,
                    "Your staff account has no approved facility assignment.");
            showHomeContent();
            return;
        }

        JLabel title = new JLabel("Pending Appointment Requests");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Only appointment requests for " + staffFacility.facilityName + " are shown.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 820, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT id, patient_username, full_name, sex, date_of_birth, contact_number, email, address, "
                + "facility_type, facility_username, facility_name, appointment_type, "
                + "preferred_doctor_username, preferred_doctor_name, preferred_date, preferred_time, "
                + "reason_for_visit, medical_history, payment_status, receipt_number, payment_method, appointment_fee "
                + "FROM appointment_pending "
                + "WHERE facility_username = ? "
                + "AND facility_type = ? "
                + "ORDER BY submission_date ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, staffFacility.facilityUsername);
            pst.setString(2, staffFacility.facilityType);

            ResultSet rs = pst.executeQuery();

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;

                JPanel card = createPendingAppointmentCard(
                        rs.getInt("id"),
                        rs.getString("patient_username"),
                        rs.getString("full_name"),
                        rs.getString("sex"),
                        rs.getString("contact_number"),
                        rs.getString("email"),
                        rs.getString("appointment_type"),
                        rs.getString("preferred_doctor_username"),
                        rs.getString("preferred_doctor_name"),
                        rs.getString("preferred_date"),
                        rs.getString("preferred_time"),
                        rs.getString("reason_for_visit"),
                        rs.getString("medical_history"),
                        rs.getString("payment_status"),
                        rs.getString("receipt_number"),
                        rs.getString("payment_method"),
                        rs.getDouble("appointment_fee")
                );

                cardsPanel.add(card);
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

    private JPanel createPendingAppointmentCard(
            int appointmentPendingId,
            String patientUsername,
            String fullName,
            String sex,
            String contact,
            String email,
            String appointmentType,
            String preferredDoctorUsername,
            String preferredDoctorName,
            String preferredDate,
            String preferredTime,
            String reason,
            String medicalHistory,
            String paymentStatus,
            String receiptNumber,
            String paymentMethod,
            double appointmentFee
    ) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(430, 410));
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

        JLabel lblPatient = new JLabel("Patient Username: " + safe(patientUsername));
        lblPatient.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPatient.setBounds(20, 60, 390, 22);
        card.add(lblPatient);

        JLabel lblType = new JLabel("Appointment Type: " + safe(appointmentType));
        lblType.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblType.setBounds(20, 85, 390, 22);
        card.add(lblType);

        JLabel lblSchedule = new JLabel("Preferred Schedule: " + safe(preferredDate) + " at " + safe(preferredTime));
        lblSchedule.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSchedule.setBounds(20, 110, 390, 22);
        card.add(lblSchedule);

        JLabel lblDoctor = new JLabel("Preferred Doctor: " + safe(preferredDoctorName));
        lblDoctor.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDoctor.setBounds(20, 135, 390, 22);
        card.add(lblDoctor);

        JLabel lblPayment = new JLabel("Payment: " + safe(paymentStatus) + " | " + safe(paymentMethod));
        lblPayment.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPayment.setForeground(getStatusColor(paymentStatus));
        lblPayment.setBounds(20, 160, 390, 22);
        card.add(lblPayment);

        JLabel lblFee = new JLabel("Fee: PHP " + String.format("%.2f", appointmentFee));
        lblFee.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblFee.setBounds(20, 185, 390, 22);
        card.add(lblFee);

        JTextArea txtReason = new JTextArea("Reason: " + safe(reason));
        txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        txtReason.setEditable(false);
        txtReason.setBackground(Color.WHITE);
        txtReason.setBounds(20, 215, 390, 55);
        card.add(txtReason);

        JButton btnDetails = createPrimaryButton("Details", 20, 285, 185, 32);
        btnDetails.addActionListener(e -> showAppointmentDetails(
                appointmentPendingId, patientUsername, fullName, sex, contact, email,
                appointmentType, preferredDoctorName, preferredDate, preferredTime,
                reason, medicalHistory, paymentStatus, receiptNumber, paymentMethod, appointmentFee
        ));
        card.add(btnDetails);

        JButton btnSend = createPrimaryButton("Send to Doctor", 215, 285, 195, 32);
        btnSend.addActionListener(e -> openSendToDoctorDialog(appointmentPendingId, preferredDoctorUsername));
        card.add(btnSend);

        JButton btnSchedule = createSecondaryButton("View Doctor Schedule", 20, 325, 390, 36);
        btnSchedule.addActionListener(e -> openDoctorScheduleDialog(preferredDoctorUsername));
        card.add(btnSchedule);

        return card;
    }

    private void openSendToDoctorDialog(int appointmentPendingId, String preferredDoctorUsername) {
        JDialog dialog = new JDialog(this, "Send Appointment to Doctor", true);
        dialog.setSize(600, 430);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);

        JLabel title = new JLabel("Choose Doctor");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setBounds(30, 25, 400, 35);
        dialog.add(title);

        JLabel subtitle = new JLabel("Review doctor schedule before sending the appointment.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(32, 60, 500, 25);
        dialog.add(subtitle);

        JComboBox<DoctorItem> cmbDoctors = new JComboBox<>();
        cmbDoctors.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbDoctors.setBounds(30, 105, 520, 40);
        dialog.add(cmbDoctors);

        JTextArea txtSchedule = new JTextArea();
        txtSchedule.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSchedule.setEditable(false);
        txtSchedule.setLineWrap(true);
        txtSchedule.setWrapStyleWord(true);

        JScrollPane scheduleScroll = new JScrollPane(txtSchedule);
        scheduleScroll.setBounds(30, 165, 520, 140);
        dialog.add(scheduleScroll);

        JButton btnRefreshSchedule = createPrimaryButton("View Schedule", 30, 325, 160, 35);
        dialog.add(btnRefreshSchedule);

        JButton btnSend = createPrimaryButton("Send", 210, 325, 160, 35);
        dialog.add(btnSend);

        JButton btnCancel = createSecondaryButton("Cancel", 390, 325, 160, 35);
        dialog.add(btnCancel);

        loadActiveDoctorsForFacility(cmbDoctors);

        if (preferredDoctorUsername != null && !preferredDoctorUsername.trim().isEmpty()) {
            selectPreferredDoctor(cmbDoctors, preferredDoctorUsername);
        }

        btnRefreshSchedule.addActionListener(e -> {
            DoctorItem selected = (DoctorItem) cmbDoctors.getSelectedItem();

            if (selected == null || selected.username.equals("N/A")) {
                txtSchedule.setText("No valid doctor selected.");
                return;
            }

            txtSchedule.setText(getDoctorScheduleText(selected.username));
        });

        btnSend.addActionListener(e -> {
            DoctorItem selected = (DoctorItem) cmbDoctors.getSelectedItem();

            if (selected == null || selected.username.equals("N/A")) {
                JOptionPane.showMessageDialog(dialog, "Please select a valid doctor.");
                return;
            }

            sendAppointmentToDoctor(appointmentPendingId, selected);
            dialog.dispose();
        });

        btnCancel.addActionListener(e -> dialog.dispose());

        if (cmbDoctors.getItemCount() > 0) {
            DoctorItem selected = (DoctorItem) cmbDoctors.getSelectedItem();
            if (selected != null && !selected.username.equals("N/A")) {
                txtSchedule.setText(getDoctorScheduleText(selected.username));
            }
        }

        dialog.setVisible(true);
    }

    private void loadActiveDoctorsForFacility(JComboBox<DoctorItem> cmbDoctors) {
        cmbDoctors.removeAllItems();

        String query = "SELECT dp.username, dp.full_name, dp.specialty "
                + "FROM doctor_residencies dr "
                + "JOIN doctor_profiles dp ON dr.doctor_username = dp.username "
                + "JOIN users u ON dp.username = u.username "
                + "WHERE dr.facility_username = ? "
                + "AND dr.facility_type = ? "
                + "AND dr.status = 'active' "
                + "AND u.status = 'approved' "
                + "ORDER BY dp.full_name ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, staffFacility.facilityUsername);
            pst.setString(2, staffFacility.facilityType);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                cmbDoctors.addItem(new DoctorItem(
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("specialty")
                ));
            }

            if (cmbDoctors.getItemCount() == 0) {
                cmbDoctors.addItem(new DoctorItem("N/A", "No approved doctor available", "N/A"));
            }

        } catch (SQLException e) {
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

        sb.append("APPROVED APPOINTMENTS:\n");

        String appointmentsQuery = "SELECT appointment_date, appointment_time, appointment_status "
                + "FROM appointments "
                + "WHERE assigned_doctor_username = ? "
                + "AND appointment_status IN ('PENDING_DOCTOR', 'APPROVED') "
                + "ORDER BY appointment_date ASC, appointment_time ASC";

        String availabilityQuery = "SELECT available_date, start_time, end_time, schedule_status, notes "
                + "FROM doctor_availability "
                + "WHERE doctor_username = ? "
                + "ORDER BY available_date ASC";

        String unavailabilityQuery = "SELECT unavailable_date, start_time, end_time, reason "
                + "FROM doctor_unavailability "
                + "WHERE doctor_username = ? "
                + "ORDER BY unavailable_date ASC";

        try (Connection conn = DBConnection.getConnection()) {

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
                            .append("\n");
                }

                if (!hasData) {
                    sb.append("- No active appointments.\n");
                }
            }

            sb.append("\nAVAILABLE SCHEDULES:\n");

            try (PreparedStatement pst = conn.prepareStatement(availabilityQuery)) {
                pst.setString(1, doctorUsername);
                ResultSet rs = pst.executeQuery();

                boolean hasData = false;

                while (rs.next()) {
                    hasData = true;
                    sb.append("- ")
                            .append(rs.getString("available_date"))
                            .append(" | ")
                            .append(rs.getString("start_time"))
                            .append(" - ")
                            .append(rs.getString("end_time"))
                            .append(" | ")
                            .append(rs.getString("schedule_status"))
                            .append(" | ")
                            .append(safe(rs.getString("notes")))
                            .append("\n");
                }

                if (!hasData) {
                    sb.append("- No availability records set.\n");
                }
            }

            sb.append("\nUNAVAILABLE SCHEDULES:\n");

            try (PreparedStatement pst = conn.prepareStatement(unavailabilityQuery)) {
                pst.setString(1, doctorUsername);
                ResultSet rs = pst.executeQuery();

                boolean hasData = false;

                while (rs.next()) {
                    hasData = true;
                    sb.append("- ")
                            .append(rs.getString("unavailable_date"))
                            .append(" | ")
                            .append(safe(rs.getString("start_time")))
                            .append(" - ")
                            .append(safe(rs.getString("end_time")))
                            .append(" | ")
                            .append(safe(rs.getString("reason")))
                            .append("\n");
                }

                if (!hasData) {
                    sb.append("- No unavailable schedule records.\n");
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

        JTextArea txtSchedule = new JTextArea(getDoctorScheduleText(doctorUsername));
        txtSchedule.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSchedule.setEditable(false);
        txtSchedule.setLineWrap(true);
        txtSchedule.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(txtSchedule);
        scroll.setPreferredSize(new Dimension(600, 400));

        JOptionPane.showMessageDialog(this, scroll, "Doctor Schedule", JOptionPane.INFORMATION_MESSAGE);
    }

    private void sendAppointmentToDoctor(int pendingId, DoctorItem doctor) {
        PendingAppointmentData data = getPendingAppointmentData(pendingId);

        if (data == null) {
            JOptionPane.showMessageDialog(this, "Pending appointment not found.");
            return;
        }

        String insertAppointment = "INSERT INTO appointments "
                + "(patient_username, assigned_doctor_username, assigned_doctor_name, staff_username, "
                + "facility_type, facility_username, facility_name, appointment_type, appointment_date, appointment_time, "
                + "reason_for_visit, medical_history, appointment_status, payment_status, receipt_number, "
                + "payment_method, appointment_fee, online_payment_reference, payee_gcash_number) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDING_DOCTOR', ?, ?, ?, ?, ?, ?)";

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
                pstInsert.setString(2, doctor.username);
                pstInsert.setString(3, "Dr. " + doctor.fullName + " - " + doctor.specialty);
                pstInsert.setString(4, AppSession.loggedInUsername);
                pstInsert.setString(5, data.facilityType);
                pstInsert.setString(6, data.facilityUsername);
                pstInsert.setString(7, data.facilityName);
                pstInsert.setString(8, data.appointmentType);
                pstInsert.setString(9, data.preferredDate);
                pstInsert.setString(10, data.preferredTime);
                pstInsert.setString(11, data.reasonForVisit);
                pstInsert.setString(12, data.medicalHistory);
                pstInsert.setString(13, data.paymentStatus);
                pstInsert.setString(14, data.receiptNumber);
                pstInsert.setString(15, data.paymentMethod);
                pstInsert.setDouble(16, data.appointmentFee);
                pstInsert.setString(17, data.onlinePaymentReference);
                pstInsert.setString(18, data.payeeGcashNumber);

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

                pstDelete.setInt(1, pendingId);
                pstDelete.executeUpdate();

                NotificationService.send(
                        conn,
                        doctor.username,
                        AppSession.loggedInUsername,
                        "Staff",
                        "APPOINTMENT_SENT_TO_DOCTOR",
                        newAppointmentId,
                        "New Appointment Request",
                        "A new appointment request has been sent to you.\n\n"
                                + "Patient: " + data.fullName + "\n"
                                + "Schedule: " + data.preferredDate + " at " + data.preferredTime + "\n"
                                + "Reason: " + data.reasonForVisit
                );

                NotificationService.send(
                        conn,
                        data.patientUsername,
                        AppSession.loggedInUsername,
                        "Staff",
                        "APPOINTMENT_FORWARDED",
                        newAppointmentId,
                        "Appointment Forwarded to Doctor",
                        "Your appointment request has been forwarded to "
                                + "Dr. " + doctor.fullName + " for review."
                );

                conn.commit();

                JOptionPane.showMessageDialog(this, "Appointment sent to doctor successfully.");
                showPendingAppointmentCards();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error sending appointment to doctor: " + e.getMessage());
        }
    }

    private PendingAppointmentData getPendingAppointmentData(int pendingId) {
        String query = "SELECT patient_username, full_name, facility_type, facility_username, facility_name, "
                + "appointment_type, preferred_date, preferred_time, reason_for_visit, medical_history, "
                + "payment_status, receipt_number, payment_method, appointment_fee, "
                + "online_payment_reference, payee_gcash_number "
                + "FROM appointment_pending "
                + "WHERE id = ? "
                + "AND facility_username = ? "
                + "AND facility_type = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, pendingId);
            pst.setString(2, staffFacility.facilityUsername);
            pst.setString(3, staffFacility.facilityType);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new PendingAppointmentData(
                        rs.getString("patient_username"),
                        rs.getString("full_name"),
                        rs.getString("facility_type"),
                        rs.getString("facility_username"),
                        rs.getString("facility_name"),
                        rs.getString("appointment_type"),
                        rs.getString("preferred_date"),
                        rs.getString("preferred_time"),
                        rs.getString("reason_for_visit"),
                        rs.getString("medical_history"),
                        rs.getString("payment_status"),
                        rs.getString("receipt_number"),
                        rs.getString("payment_method"),
                        rs.getDouble("appointment_fee"),
                        rs.getString("online_payment_reference"),
                        rs.getString("payee_gcash_number")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error loading pending appointment data: " + e.getMessage());
        }

        return null;
    }

    private void showSentAppointmentCards() {
        clearContent();

        if (staffFacility == null) {
            JOptionPane.showMessageDialog(this,
                    "Your staff account has no approved facility assignment.");
            showHomeContent();
            return;
        }

        JLabel title = new JLabel("Sent Appointments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Appointments already forwarded by staff to doctors.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 820, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT id, patient_username, assigned_doctor_name, appointment_type, "
                + "appointment_date, appointment_time, reason_for_visit, appointment_status, payment_status "
                + "FROM appointments "
                + "WHERE facility_username = ? "
                + "AND facility_type = ? "
                + "ORDER BY created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, staffFacility.facilityUsername);
            pst.setString(2, staffFacility.facilityType);

            ResultSet rs = pst.executeQuery();

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;

                JPanel card = createSentAppointmentCard(
                        rs.getInt("id"),
                        rs.getString("patient_username"),
                        rs.getString("assigned_doctor_name"),
                        rs.getString("appointment_type"),
                        rs.getString("appointment_date"),
                        rs.getString("appointment_time"),
                        rs.getString("reason_for_visit"),
                        rs.getString("appointment_status"),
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
            String doctorName,
            String appointmentType,
            String appointmentDate,
            String appointmentTime,
            String reason,
            String status,
            String paymentStatus
    ) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(400, 230));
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

        JLabel lblPatient = new JLabel("Patient: " + safe(patientUsername));
        lblPatient.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPatient.setBounds(20, 45, 360, 22);
        card.add(lblPatient);

        JLabel lblDoctor = new JLabel("Doctor: " + safe(doctorName));
        lblDoctor.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDoctor.setBounds(20, 70, 360, 22);
        card.add(lblDoctor);

        JLabel lblSchedule = new JLabel("Schedule: " + safe(appointmentDate) + " at " + safe(appointmentTime));
        lblSchedule.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSchedule.setBounds(20, 95, 360, 22);
        card.add(lblSchedule);

        JLabel lblStatus = new JLabel("Status: " + safe(status));
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatus.setForeground(getStatusColor(status));
        lblStatus.setBounds(20, 120, 360, 22);
        card.add(lblStatus);

        JLabel lblPayment = new JLabel("Payment: " + safe(paymentStatus));
        lblPayment.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPayment.setForeground(getStatusColor(paymentStatus));
        lblPayment.setBounds(20, 145, 360, 22);
        card.add(lblPayment);

        JTextArea txtReason = new JTextArea("Reason: " + safe(reason));
        txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        txtReason.setEditable(false);
        txtReason.setBackground(Color.WHITE);
        txtReason.setBounds(20, 170, 360, 45);
        card.add(txtReason);

        return card;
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
        String query = "SELECT facility_type, facility_username, facility_name "
                + "FROM staff_profiles "
                + "WHERE username = ? "
                + "AND verification_status = 'approved'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new StaffFacilityInfo(
                        rs.getString("facility_type"),
                        rs.getString("facility_username"),
                        rs.getString("facility_name")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private void showAppointmentDetails(
            int pendingId,
            String patientUsername,
            String fullName,
            String sex,
            String contact,
            String email,
            String appointmentType,
            String preferredDoctorName,
            String preferredDate,
            String preferredTime,
            String reason,
            String medicalHistory,
            String paymentStatus,
            String receiptNumber,
            String paymentMethod,
            double appointmentFee
    ) {
        String details = "<html><body style='width:480px;'>"
                + "<center><h2>Appointment Request #" + pendingId + "</h2></center>"
                + "<b>Patient:</b> " + safe(fullName) + "<br>"
                + "<b>Username:</b> " + safe(patientUsername) + "<br>"
                + "<b>Sex:</b> " + safe(sex) + "<br>"
                + "<b>Contact:</b> " + safe(contact) + "<br>"
                + "<b>Email:</b> " + safe(email) + "<br><br>"
                + "<b>Appointment Type:</b> " + safe(appointmentType) + "<br>"
                + "<b>Preferred Doctor:</b> " + safe(preferredDoctorName) + "<br>"
                + "<b>Preferred Schedule:</b> " + safe(preferredDate) + " at " + safe(preferredTime) + "<br><br>"
                + "<b>Payment Method:</b> " + safe(paymentMethod) + "<br>"
                + "<b>Payment Status:</b> " + safe(paymentStatus) + "<br>"
                + "<b>Receipt No.:</b> " + safe(receiptNumber) + "<br>"
                + "<b>Fee:</b> PHP " + String.format("%.2f", appointmentFee) + "<br><br>"
                + "<b>Reason / Symptoms:</b><br>" + safe(reason) + "<br><br>"
                + "<b>Medical History:</b><br>" + safe(medicalHistory)
                + "</body></html>";

        JOptionPane.showMessageDialog(this, details, "Appointment Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private JLabel createSmallLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(50, 50, 50));
        label.setBounds(x, y, 250, 22);
        return label;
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

    private Color getStatusColor(String status) {
        if (status == null) {
            return new Color(100, 100, 100);
        }

        switch (status.toLowerCase()) {
            case "paid":
            case "approved":
            case "active":
                return new Color(22, 163, 74);

            case "pay_on_site":
            case "pending_doctor":
            case "pending":
                return new Color(217, 119, 6);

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
        String facilityType;
        String facilityUsername;
        String facilityName;

        StaffFacilityInfo(String facilityType, String facilityUsername, String facilityName) {
            this.facilityType = facilityType;
            this.facilityUsername = facilityUsername;
            this.facilityName = facilityName;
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
            return "Dr. " + fullName + " - " + specialty;
        }
    }

    private static class PendingAppointmentData {
        String patientUsername;
        String fullName;
        String facilityType;
        String facilityUsername;
        String facilityName;
        String appointmentType;
        String preferredDate;
        String preferredTime;
        String reasonForVisit;
        String medicalHistory;
        String paymentStatus;
        String receiptNumber;
        String paymentMethod;
        double appointmentFee;
        String onlinePaymentReference;
        String payeeGcashNumber;

        PendingAppointmentData(
                String patientUsername,
                String fullName,
                String facilityType,
                String facilityUsername,
                String facilityName,
                String appointmentType,
                String preferredDate,
                String preferredTime,
                String reasonForVisit,
                String medicalHistory,
                String paymentStatus,
                String receiptNumber,
                String paymentMethod,
                double appointmentFee,
                String onlinePaymentReference,
                String payeeGcashNumber
        ) {
            this.patientUsername = patientUsername;
            this.fullName = fullName;
            this.facilityType = facilityType;
            this.facilityUsername = facilityUsername;
            this.facilityName = facilityName;
            this.appointmentType = appointmentType;
            this.preferredDate = preferredDate;
            this.preferredTime = preferredTime;
            this.reasonForVisit = reasonForVisit;
            this.medicalHistory = medicalHistory;
            this.paymentStatus = paymentStatus;
            this.receiptNumber = receiptNumber;
            this.paymentMethod = paymentMethod;
            this.appointmentFee = appointmentFee;
            this.onlinePaymentReference = onlinePaymentReference;
            this.payeeGcashNumber = payeeGcashNumber;
        }
    }

    @Override
    protected void showInfo() {
        String message = "<html><body style='width:430px;'>"
                + "<center><h3>Staff Dashboard Guide</h3></center>"
                + "<b>This dashboard is used by approved facility staff.</b><br><br>"
                + "<b>Features:</b>"
                + "<ul>"
                + "<li><b>Pending Appointments:</b> View appointment requests for your facility.</li>"
                + "<li><b>Send to Doctor:</b> Forward appointment to an approved doctor.</li>"
                + "<li><b>View Doctor Schedule:</b> Check doctor appointments and availability records.</li>"
                + "<li><b>Sent Appointments:</b> View forwarded appointments and their current status.</li>"
                + "</ul>"
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Staff Features", JOptionPane.INFORMATION_MESSAGE);
    }
}