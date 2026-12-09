/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.doctor;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

import medflow.components.DashboardFrame;
import medflow.components.UITheme;
import medflow.components.DateTimeChooserPanel;
import medflow.components.DateChooserPanel;
import medflow.database.DBConnection;
import medflow.services.NotificationService;
import medflow.services.RescheduleService;
import medflow.session.AppSession;
import medflow.services.VideoConsultationService;

public class DoctorDashboard extends DashboardFrame {

    private JButton btnHome;

    public DoctorDashboard() {
        super("MediFlow - Doctor Dashboard", "Doctor Dashboard",
                UITheme.DOCTOR_PRIMARY, UITheme.DOCTOR_DARK);

        buildSidebar();

        setActiveSidebarButton(btnHome);
        setContentBackground(new Color(255, 247, 237));
        showHomeContent();
    }

    private void buildSidebar() {
        btnHome = addSidebarButton("  Home");
        JButton btnPending = addSidebarButton("  Pending Appointments");
        JButton btnApproved = addSidebarButton("  Approved Appointments");
        JButton btnReschedule = addSidebarButton("  Reschedule Requests");
        JButton btnAvailability = addSidebarButton("  Availability");
        JButton btnHistory = addSidebarButton("  History");

        btnHome.addActionListener(e -> {
            setActiveSidebarButton(btnHome);
            setContentBackground(new Color(255, 247, 237));
            showHomeContent();
        });

        btnPending.addActionListener(e -> {
            setActiveSidebarButton(btnPending);
            setContentBackground(new Color(255, 251, 235));
            showPendingAppointments();
        });

        btnApproved.addActionListener(e -> {
            setActiveSidebarButton(btnApproved);
            setContentBackground(new Color(240, 253, 244));
            showApprovedAppointments();
        });

        btnReschedule.addActionListener(e -> {
            setActiveSidebarButton(btnReschedule);
            setContentBackground(new Color(239, 246, 255));
            showRescheduleRequests();
        });

        btnAvailability.addActionListener(e -> {
            setActiveSidebarButton(btnAvailability);
            setContentBackground(new Color(245, 243, 255));
            showAvailabilityManagement();
        });

        btnHistory.addActionListener(e -> {
            setActiveSidebarButton(btnHistory);
            setContentBackground(new Color(248, 250, 252));
            showDoctorHistory();
        });
    }

    private void showHomeContent() {
        clearContent();

        JLabel title = new JLabel("Doctor Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 35, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Review appointments, manage schedules, handle reschedule requests, and complete consultations.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 80, 820, 30);
        contentPanel.add(subtitle);

        JPanel card1 = createCard(40, 150, 260, 190);
        JLabel c1Title = new JLabel("Pending Appointments");
        c1Title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c1Title.setBounds(20, 20, 220, 30);
        card1.add(c1Title);

        JLabel c1Desc = new JLabel("<html>Approve, reject, or review appointment requests sent by staff.</html>");
        c1Desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c1Desc.setBounds(20, 60, 210, 75);
        card1.add(c1Desc);

        JButton c1Btn = createPrimaryButton("Review", 20, 145, 110, 32);
        c1Btn.addActionListener(e -> showPendingAppointments());
        card1.add(c1Btn);
        contentPanel.add(card1);

        JPanel card2 = createCard(330, 150, 260, 190);
        JLabel c2Title = new JLabel("Approved Appointments");
        c2Title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c2Title.setBounds(20, 20, 230, 30);
        card2.add(c2Title);

        JLabel c2Desc = new JLabel("<html>Manage active appointments, reschedule, cancel, or mark as done.</html>");
        c2Desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c2Desc.setBounds(20, 60, 210, 75);
        card2.add(c2Desc);

        JButton c2Btn = createPrimaryButton("Open", 20, 145, 110, 32);
        c2Btn.addActionListener(e -> showApprovedAppointments());
        card2.add(c2Btn);
        contentPanel.add(card2);

        JPanel card3 = createCard(620, 150, 260, 190);
        JLabel c3Title = new JLabel("Schedule");
        c3Title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c3Title.setBounds(20, 20, 220, 30);
        card3.add(c3Title);

        JLabel c3Desc = new JLabel("<html>Set available and unavailable schedules for staff reference.</html>");
        c3Desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c3Desc.setBounds(20, 60, 210, 75);
        card3.add(c3Desc);

        JButton c3Btn = createPrimaryButton("Manage", 20, 145, 110, 32);
        c3Btn.addActionListener(e -> showAvailabilityManagement());
        card3.add(c3Btn);
        contentPanel.add(card3);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showPendingAppointments() {
        clearContent();

        JLabel title = new JLabel("Pending Appointments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Appointment requests waiting for your approval.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 800, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT id, patient_username, assigned_doctor_name, facility_type, facility_name, "
                + "appointment_type, appointment_date, appointment_time, reason_for_visit, medical_history, "
                + "appointment_status, payment_status, payment_method, appointment_fee, receipt_number "
                + "FROM appointments "
                + "WHERE assigned_doctor_username = ? "
                + "AND appointment_status = 'PENDING_DOCTOR' "
                + "ORDER BY created_at ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                cardsPanel.add(createAppointmentCard(
                        rs.getInt("id"),
                        rs.getString("patient_username"),
                        rs.getString("assigned_doctor_name"),
                        rs.getString("facility_type"),
                        rs.getString("facility_name"),
                        rs.getString("appointment_type"),
                        rs.getString("appointment_date"),
                        rs.getString("appointment_time"),
                        rs.getString("reason_for_visit"),
                        rs.getString("medical_history"),
                        rs.getString("appointment_status"),
                        rs.getString("payment_status"),
                        rs.getString("payment_method"),
                        rs.getDouble("appointment_fee"),
                        rs.getString("receipt_number"),
                        true
                ));
            }

            if (!hasData) {
                addNoDataLabel("No pending appointment requests found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading pending appointments: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showApprovedAppointments() {
        clearContent();

        JLabel title = new JLabel("Approved Appointments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Manage active appointments assigned to you.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 800, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT id, patient_username, assigned_doctor_name, facility_type, facility_name, "
                + "appointment_type, appointment_date, appointment_time, reason_for_visit, medical_history, "
                + "appointment_status, payment_status, payment_method, appointment_fee, receipt_number "
                + "FROM appointments "
                + "WHERE assigned_doctor_username = ? "
                + "AND appointment_status = 'APPROVED' "
                + "ORDER BY appointment_date ASC, appointment_time ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                cardsPanel.add(createAppointmentCard(
                        rs.getInt("id"),
                        rs.getString("patient_username"),
                        rs.getString("assigned_doctor_name"),
                        rs.getString("facility_type"),
                        rs.getString("facility_name"),
                        rs.getString("appointment_type"),
                        rs.getString("appointment_date"),
                        rs.getString("appointment_time"),
                        rs.getString("reason_for_visit"),
                        rs.getString("medical_history"),
                        rs.getString("appointment_status"),
                        rs.getString("payment_status"),
                        rs.getString("payment_method"),
                        rs.getDouble("appointment_fee"),
                        rs.getString("receipt_number"),
                        false
                ));
            }

            if (!hasData) {
                addNoDataLabel("No approved appointments found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading approved appointments: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createAppointmentCard(
            int appointmentId,
            String patientUsername,
            String doctorName,
            String facilityType,
            String facilityName,
            String appointmentType,
            String appointmentDate,
            String appointmentTime,
            String reason,
            String medicalHistory,
            String status,
            String paymentStatus,
            String paymentMethod,
            double fee,
            String receiptNumber,
            boolean pendingMode
    ) {
        JPanel card = new JPanel(null);

        if (pendingMode) {
            card.setPreferredSize(new Dimension(430, 430));
        } else {
            card.setPreferredSize(new Dimension(430, 530));
        }
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblId = new JLabel("Appointment ID: " + appointmentId);
        lblId.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblId.setForeground(darkColor);
        lblId.setBounds(20, 12, 360, 28);
        card.add(lblId);

        JLabel lblPatient = new JLabel("Patient: " + safe(patientUsername));
        lblPatient.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPatient.setBounds(20, 45, 390, 22);
        card.add(lblPatient);

        JLabel lblFacility = new JLabel("Facility: " + safe(facilityName));
        lblFacility.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblFacility.setBounds(20, 70, 390, 22);
        card.add(lblFacility);

        JLabel lblType = new JLabel("Type: " + safe(appointmentType));
        lblType.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblType.setBounds(20, 95, 390, 22);
        card.add(lblType);

        JLabel lblSchedule = new JLabel("Schedule: " + safe(appointmentDate) + " at " + safe(appointmentTime));
        lblSchedule.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSchedule.setBounds(20, 120, 390, 22);
        card.add(lblSchedule);

        JLabel lblStatus = new JLabel("Status: " + safe(status));
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatus.setForeground(getStatusColor(status));
        lblStatus.setBounds(20, 145, 390, 22);
        card.add(lblStatus);

        JLabel lblPayment = new JLabel("Payment: " + safe(paymentStatus) + " | " + safe(paymentMethod));
        lblPayment.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPayment.setForeground(getStatusColor(paymentStatus));
        lblPayment.setBounds(20, 170, 390, 22);
        card.add(lblPayment);

        JLabel lblFee = new JLabel("Fee: PHP " + String.format("%.2f", fee));
        lblFee.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblFee.setBounds(20, 195, 390, 22);
        card.add(lblFee);

        JTextArea txtReason = new JTextArea("Reason: " + safe(reason));
        txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        txtReason.setEditable(false);
        txtReason.setBackground(Color.WHITE);
        txtReason.setBounds(20, 225, 390, 55);
        card.add(txtReason);

        JButton btnDetails = createPrimaryButton("Details", 20, 295, 185, 32);
        btnDetails.addActionListener(e -> showAppointmentDetails(
                appointmentId, patientUsername, facilityName, appointmentType,
                appointmentDate, appointmentTime, reason, medicalHistory,
                status, paymentStatus, paymentMethod, fee, receiptNumber
        ));
        card.add(btnDetails);

        if (pendingMode) {
            JButton btnApprove = createPrimaryButton("Approve", 215, 295, 195, 32);
            btnApprove.addActionListener(e -> approveAppointment(appointmentId, patientUsername));
            card.add(btnApprove);

            JButton btnReject = createWarningButton("Reject", 20, 335, 390, 36);
            btnReject.addActionListener(e -> rejectAppointment(appointmentId, patientUsername));
            card.add(btnReject);
        } else {
            JButton btnResched = createPrimaryButton("Reschedule", 215, 295, 195, 32);
            btnResched.addActionListener(e -> openDoctorRescheduleDialog(appointmentId));
            card.add(btnResched);

            JButton btnVideo = createPrimaryButton("Open Video Call", 20, 335, 390, 36);
            btnVideo.addActionListener(e -> openVideoConsultation(appointmentId));
            card.add(btnVideo);

            JButton btnPrescription = createPrimaryButton("Send Prescription", 20, 380, 390, 36);
            btnPrescription.addActionListener(e -> openPrescriptionDialog(
                    appointmentId,
                    patientUsername,
                    doctorName,
                    facilityName
            ));
            card.add(btnPrescription);

            JButton btnDone = createPrimaryButton("Mark as Done", 20, 425, 185, 36);
            btnDone.addActionListener(e -> markAppointmentDone(appointmentId));
            card.add(btnDone);

            JButton btnCancel = createDangerButton("Cancel", 215, 425, 195, 36);
            btnCancel.addActionListener(e -> cancelAppointment(appointmentId));
            card.add(btnCancel);
        }
        return card;
    }

    
    private void sendPrescription(
        int appointmentId,
        String patientUsername,
        String doctorName,
        String facilityName,
        String diagnosis,
        String prescriptionDetails,
        String dosageInstructions,
        String additionalNotes
) {
    if (prescriptionDetails.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please enter the medicine or prescription details.");
        return;
    }

    if (diagnosis.isEmpty()) {
        diagnosis = "N/A";
    }

    if (dosageInstructions.isEmpty()) {
        dosageInstructions = "Follow doctor's advice.";
    }

    if (additionalNotes.isEmpty()) {
        additionalNotes = "N/A";
    }

    String query = "INSERT INTO medical_prescriptions "
            + "(appointment_id, patient_username, doctor_username, doctor_name, facility_name, "
            + "diagnosis, prescription_details, dosage_instructions, additional_notes) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    try (Connection conn = DBConnection.getConnection()) {
        conn.setAutoCommit(false);

        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, appointmentId);
            pst.setString(2, patientUsername);
            pst.setString(3, AppSession.loggedInUsername);
            pst.setString(4, doctorName);
            pst.setString(5, facilityName);
            pst.setString(6, diagnosis);
            pst.setString(7, prescriptionDetails);
            pst.setString(8, dosageInstructions);
            pst.setString(9, additionalNotes);
            pst.executeUpdate();

            NotificationService.send(
                    conn,
                    patientUsername,
                    AppSession.loggedInUsername,
                    "Doctor",
                    "MEDICAL_PRESCRIPTION",
                    appointmentId,
                    "New Medical Prescription",
                    "Your doctor has sent a prescription.\n\n"
                            + "Doctor: " + doctorName + "\n"
                            + "Facility: " + facilityName + "\n\n"
                            + "Please check your Prescriptions page."
            );

            conn.commit();

            JOptionPane.showMessageDialog(this, "Prescription sent successfully.");

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error sending prescription: " + e.getMessage());
    }
}
    
    
    
    private void openPrescriptionDialog(
            int appointmentId,
            String patientUsername,
            String doctorName,
            String facilityName
    ) {
        JDialog dialog = new JDialog(this, "Send Prescription", true);
        dialog.setSize(650, 620);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);

        JLabel title = new JLabel("Medical Prescription");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setBounds(30, 25, 400, 35);
        dialog.add(title);

        JLabel patientLabel = new JLabel("Patient: " + safe(patientUsername));
        patientLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        patientLabel.setBounds(32, 65, 500, 25);
        dialog.add(patientLabel);

        JLabel lblDiagnosis = createSmallLabel("Diagnosis", 30, 110);
        dialog.add(lblDiagnosis);

        JTextArea txtDiagnosis = new JTextArea();
        txtDiagnosis.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtDiagnosis.setLineWrap(true);
        txtDiagnosis.setWrapStyleWord(true);

        JScrollPane diagnosisScroll = new JScrollPane(txtDiagnosis);
        diagnosisScroll.setBounds(30, 140, 560, 75);
        dialog.add(diagnosisScroll);

        JLabel lblPrescription = createSmallLabel("Medicine / Prescription Details", 30, 230);
        dialog.add(lblPrescription);

        JTextArea txtPrescription = new JTextArea();
        txtPrescription.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPrescription.setLineWrap(true);
        txtPrescription.setWrapStyleWord(true);

        JScrollPane prescriptionScroll = new JScrollPane(txtPrescription);
        prescriptionScroll.setBounds(30, 260, 560, 95);
        dialog.add(prescriptionScroll);

        JLabel lblDosage = createSmallLabel("Dosage Instructions", 30, 370);
        dialog.add(lblDosage);

        JTextArea txtDosage = new JTextArea();
        txtDosage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtDosage.setLineWrap(true);
        txtDosage.setWrapStyleWord(true);

        JScrollPane dosageScroll = new JScrollPane(txtDosage);
        dosageScroll.setBounds(30, 400, 560, 65);
        dialog.add(dosageScroll);

        JLabel lblNotes = createSmallLabel("Additional Notes", 30, 480);
        dialog.add(lblNotes);

        JTextField txtNotes = createSmallTextField(30, 505, 560);
        dialog.add(txtNotes);

        JButton btnSend = createPrimaryButton("Send Prescription", 30, 545, 210, 38);
        btnSend.addActionListener(e -> {
            sendPrescription(
                    appointmentId,
                    patientUsername,
                    doctorName,
                    facilityName,
                    txtDiagnosis.getText().trim(),
                    txtPrescription.getText().trim(),
                    txtDosage.getText().trim(),
                    txtNotes.getText().trim()
            );

            dialog.dispose();
        });
        dialog.add(btnSend);

        JButton btnCancel = createSecondaryButton("Cancel", 260, 545, 130, 38);
        btnCancel.addActionListener(e -> dialog.dispose());
        dialog.add(btnCancel);

        dialog.setVisible(true);
    }
    
    private void approveAppointment(int appointmentId, String patientUsername) {
    AppointmentPaymentData paymentData = getAppointmentPaymentData(appointmentId);

    if (paymentData == null) {
        JOptionPane.showMessageDialog(this, "Appointment payment data not found.");
        return;
    }

    if ("Online Payment".equalsIgnoreCase(paymentData.paymentMethod)
            && !"PAID".equalsIgnoreCase(paymentData.paymentStatus)) {

        int paymentConfirm = JOptionPane.showConfirmDialog(
                this,
                "Please confirm that you received the patient's GCash payment.\n\n"
                        + "GCash Number: " + safe(paymentData.payeeGcashNumber) + "\n"
                        + "GCash Reference No.: " + safe(paymentData.onlinePaymentReference) + "\n"
                        + "Amount: PHP " + String.format("%.2f", paymentData.appointmentFee) + "\n\n"
                        + "Approve and mark payment as PAID?",
                "Confirm Online Payment",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (paymentConfirm != JOptionPane.YES_OPTION) {
            return;
        }
    }

    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Approve this appointment?",
            "Confirm Approval",
            JOptionPane.YES_NO_OPTION
    );

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    String update = "UPDATE appointments SET "
            + "appointment_status = 'APPROVED', "
            + "payment_status = CASE "
            + "WHEN payment_method = 'Online Payment' THEN 'PAID' "
            + "ELSE payment_status END, "
            + "payment_confirmed_by = CASE "
            + "WHEN payment_method = 'Online Payment' THEN ? "
            + "ELSE payment_confirmed_by END, "
            + "payment_confirmed_at = CASE "
            + "WHEN payment_method = 'Online Payment' THEN CURRENT_TIMESTAMP "
            + "ELSE payment_confirmed_at END "
            + "WHERE id = ? AND assigned_doctor_username = ?";

    try (Connection conn = DBConnection.getConnection()) {
        conn.setAutoCommit(false);

        try (PreparedStatement pst = conn.prepareStatement(update)) {
            pst.setString(1, AppSession.loggedInUsername);
            pst.setInt(2, appointmentId);
            pst.setString(3, AppSession.loggedInUsername);
            pst.executeUpdate();

            if ("Online Payment".equalsIgnoreCase(paymentData.paymentMethod)) {
                createOnlinePaymentReceiptIfMissing(conn, appointmentId, paymentData);
            }

            NotificationService.send(
                    conn,
                    patientUsername,
                    AppSession.loggedInUsername,
                    "Doctor",
                    "APPOINTMENT_APPROVED",
                    appointmentId,
                    "Appointment Approved",
                    "Your appointment has been approved by your doctor."
                            + ("\n\nOnline Payment".equalsIgnoreCase(paymentData.paymentMethod)
                            ? "\n\nYour online payment has also been confirmed."
                            : "")
            );

            conn.commit();

            JOptionPane.showMessageDialog(this, "Appointment approved successfully.");
            showPendingAppointments();

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error approving appointment: " + e.getMessage());
    }
}

    private AppointmentPaymentData getAppointmentPaymentData(int appointmentId) {
    String query = "SELECT id, patient_username, assigned_doctor_username, facility_type, facility_username, "
            + "facility_name, payment_method, payment_status, receipt_number, online_payment_reference, "
            + "payee_gcash_number, appointment_fee "
            + "FROM appointments "
            + "WHERE id = ? AND assigned_doctor_username = ?";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setInt(1, appointmentId);
        pst.setString(2, AppSession.loggedInUsername);

        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            return new AppointmentPaymentData(
                    rs.getInt("id"),
                    rs.getString("patient_username"),
                    rs.getString("assigned_doctor_username"),
                    rs.getString("facility_type"),
                    rs.getString("facility_username"),
                    rs.getString("facility_name"),
                    rs.getString("payment_method"),
                    rs.getString("payment_status"),
                    rs.getString("receipt_number"),
                    rs.getString("online_payment_reference"),
                    rs.getString("payee_gcash_number"),
                    rs.getDouble("appointment_fee")
            );
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return null;
}

private void createOnlinePaymentReceiptIfMissing(
        Connection conn,
        int appointmentId,
        AppointmentPaymentData data
) throws SQLException {

    String check = "SELECT id FROM medical_receipts WHERE appointment_id = ? LIMIT 1";

    try (PreparedStatement pstCheck = conn.prepareStatement(check)) {
        pstCheck.setInt(1, appointmentId);
        ResultSet rs = pstCheck.executeQuery();

        if (rs.next()) {
            return;
        }
    }

    String receiptNumber = data.receiptNumber;

    if (receiptNumber == null || receiptNumber.trim().isEmpty()) {
        receiptNumber = data.onlinePaymentReference;
    }

    if (receiptNumber == null || receiptNumber.trim().isEmpty()) {
        receiptNumber = "MF-APT-" + System.currentTimeMillis();
    }

    String insertReceipt = "INSERT INTO medical_receipts "
            + "(receipt_number, patient_username, doctor_username, facility_type, facility_username, facility_name, "
            + "appointment_id, payment_type, amount, payment_status, payment_method) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, 'Appointment Consultation Fee', ?, 'PAID', 'GCash Online Payment')";

    try (PreparedStatement pst = conn.prepareStatement(insertReceipt)) {
        pst.setString(1, receiptNumber);
        pst.setString(2, data.patientUsername);
        pst.setString(3, data.doctorUsername);
        pst.setString(4, data.facilityType);
        pst.setString(5, data.facilityUsername);
        pst.setString(6, data.facilityName);
        pst.setInt(7, appointmentId);
        pst.setDouble(8, data.appointmentFee);
        pst.executeUpdate();
    }
}

private static class AppointmentPaymentData {
    int appointmentId;
    String patientUsername;
    String doctorUsername;
    String facilityType;
    String facilityUsername;
    String facilityName;
    String paymentMethod;
    String paymentStatus;
    String receiptNumber;
    String onlinePaymentReference;
    String payeeGcashNumber;
    double appointmentFee;

    AppointmentPaymentData(
            int appointmentId,
            String patientUsername,
            String doctorUsername,
            String facilityType,
            String facilityUsername,
            String facilityName,
            String paymentMethod,
            String paymentStatus,
            String receiptNumber,
            String onlinePaymentReference,
            String payeeGcashNumber,
            double appointmentFee
    ) {
        this.appointmentId = appointmentId;
        this.patientUsername = patientUsername;
        this.doctorUsername = doctorUsername;
        this.facilityType = facilityType;
        this.facilityUsername = facilityUsername;
        this.facilityName = facilityName;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.receiptNumber = receiptNumber;
        this.onlinePaymentReference = onlinePaymentReference;
        this.payeeGcashNumber = payeeGcashNumber;
        this.appointmentFee = appointmentFee;
    }
}
    
    private void rejectAppointment(int appointmentId, String patientUsername) {
        JTextArea txtMessage = new JTextArea();
        txtMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtMessage.setLineWrap(true);
        txtMessage.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(txtMessage);
        scroll.setPreferredSize(new Dimension(400, 120));

        int result = JOptionPane.showConfirmDialog(
                this,
                scroll,
                "Enter rejection message",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String message = txtMessage.getText().trim();

        if (message.isEmpty()) {
            message = "Your appointment request was rejected by the doctor.";
        }

        AppointmentData data = getAppointmentData(appointmentId);

        if (data == null) {
            JOptionPane.showMessageDialog(this, "Appointment not found.");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                insertAppointmentHistory(conn, data, "REJECTED_BY_DOCTOR", message, "N/A");
                deleteAppointment(conn, appointmentId);

                NotificationService.send(
                        conn,
                        patientUsername,
                        AppSession.loggedInUsername,
                        "Doctor",
                        "APPOINTMENT_REJECTED",
                        appointmentId,
                        "Appointment Rejected",
                        message
                );

                conn.commit();

                JOptionPane.showMessageDialog(this, "Appointment rejected successfully.");
                showPendingAppointments();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error rejecting appointment: " + e.getMessage());
        }
    }

    private void openDoctorRescheduleDialog(int appointmentId) {
        JDialog dialog = new JDialog(this, "Doctor Reschedule Appointment", true);
        dialog.setSize(560, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);

        JLabel title = new JLabel("Reschedule Appointment");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setBounds(30, 25, 400, 35);
        dialog.add(title);

        DateTimeChooserPanel chooser = new DateTimeChooserPanel();
        chooser.setBounds(30, 80, 430, 90);
        dialog.add(chooser);

        JLabel lblMessage = new JLabel("Message to Patient");
        lblMessage.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMessage.setBounds(30, 185, 250, 25);
        dialog.add(lblMessage);

        JTextArea txtMessage = new JTextArea();
        txtMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtMessage.setLineWrap(true);
        txtMessage.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(txtMessage);
        scroll.setBounds(30, 215, 480, 80);
        dialog.add(scroll);

        JButton btnSubmit = createPrimaryButton("Reschedule", 30, 320, 180, 38);
        btnSubmit.addActionListener(e -> {
            if (!chooser.hasSelectedDate()) {
                JOptionPane.showMessageDialog(dialog, "Please choose a new date.");
                return;
            }

            try {
                RescheduleService.doctorRescheduleAppointment(
                        appointmentId,
                        chooser.getSelectedDate(),
                        chooser.getSelectedTime(),
                        txtMessage.getText().trim()
                );

                JOptionPane.showMessageDialog(dialog, "Appointment rescheduled successfully.");
                dialog.dispose();
                showApprovedAppointments();

            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Error rescheduling appointment: " + ex.getMessage());
            }
        });
        dialog.add(btnSubmit);

        JButton btnCancel = createSecondaryButton("Cancel", 230, 320, 140, 38);
        btnCancel.addActionListener(e -> dialog.dispose());
        dialog.add(btnCancel);

        dialog.setVisible(true);
    }

    private void markAppointmentDone(int appointmentId) {
        AppointmentData data = getAppointmentData(appointmentId);

        if (data == null) {
            JOptionPane.showMessageDialog(this, "Appointment not found.");
            return;
        }

        JTextArea txtMessage = new JTextArea();
        txtMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtMessage.setLineWrap(true);
        txtMessage.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(txtMessage);
        scroll.setPreferredSize(new Dimension(420, 120));

        int result = JOptionPane.showConfirmDialog(
                this,
                scroll,
                "Optional completion message",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.INFORMATION_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String message = txtMessage.getText().trim();

        if (message.isEmpty()) {
            message = "Thank you for using MediFlow. Your appointment has been completed.";
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                String receiptNumber = data.receiptNumber;

                if (receiptNumber == null || receiptNumber.trim().isEmpty()) {
                    receiptNumber = "MF-APT-" + System.currentTimeMillis();

                    String insertReceipt = "INSERT INTO medical_receipts "
                            + "(receipt_number, patient_username, doctor_username, facility_type, facility_username, facility_name, "
                            + "appointment_id, payment_type, amount, payment_status, payment_method) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, 'Appointment Consultation Fee', ?, 'PAID', 'Face-to-Face Payment')";

                    try (PreparedStatement pstReceipt = conn.prepareStatement(insertReceipt)) {
                        pstReceipt.setString(1, receiptNumber);
                        pstReceipt.setString(2, data.patientUsername);
                        pstReceipt.setString(3, data.doctorUsername);
                        pstReceipt.setString(4, data.facilityType);
                        pstReceipt.setString(5, data.facilityUsername);
                        pstReceipt.setString(6, data.facilityName);
                        pstReceipt.setInt(7, data.appointmentId);
                        pstReceipt.setDouble(8, data.appointmentFee);
                        pstReceipt.executeUpdate();
                    }
                }

                data.receiptNumber = receiptNumber;

                VideoConsultationService.endVideoRoom(conn, appointmentId);
                insertAppointmentHistory(conn, data, "DONE", message, "N/A");
                deleteAppointment(conn, appointmentId);

                NotificationService.send(
                        conn,
                        data.patientUsername,
                        AppSession.loggedInUsername,
                        "Doctor",
                        "APPOINTMENT_DONE",
                        appointmentId,
                        "Appointment Completed",
                        message + "\n\nReceipt No.: " + receiptNumber
                );

                conn.commit();

                JOptionPane.showMessageDialog(this, "Appointment marked as done successfully.");
                showApprovedAppointments();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error completing appointment: " + e.getMessage());
        }
    }

    private void cancelAppointment(int appointmentId) {
        AppointmentData data = getAppointmentData(appointmentId);

        if (data == null) {
            JOptionPane.showMessageDialog(this, "Appointment not found.");
            return;
        }

        JTextArea txtMessage = new JTextArea();
        txtMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtMessage.setLineWrap(true);
        txtMessage.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(txtMessage);
        scroll.setPreferredSize(new Dimension(420, 120));

        int result = JOptionPane.showConfirmDialog(
                this,
                scroll,
                "Optional cancellation message",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String message = txtMessage.getText().trim();

        if (message.isEmpty()) {
            message = "Your appointment has been cancelled by the doctor.";
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                VideoConsultationService.endVideoRoom(conn, appointmentId);
                insertAppointmentHistory(conn, data, "CANCELLED_BY_DOCTOR", message, "N/A");
                deleteAppointment(conn, appointmentId);

                NotificationService.send(
                        conn,
                        data.patientUsername,
                        AppSession.loggedInUsername,
                        "Doctor",
                        "APPOINTMENT_CANCELLED_BY_DOCTOR",
                        appointmentId,
                        "Appointment Cancelled",
                        message
                );

                conn.commit();

                JOptionPane.showMessageDialog(this, "Appointment cancelled successfully.");
                showApprovedAppointments();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error cancelling appointment: " + e.getMessage());
        }
    }

    private void showRescheduleRequests() {
        clearContent();

        JLabel title = new JLabel("Patient Reschedule Requests");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 700, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Approve or reject reschedule requests submitted by patients.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 820, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT rr.id, rr.appointment_id, rr.patient_username, rr.requested_date, "
                + "rr.requested_time, rr.patient_message, rr.request_status, "
                + "a.appointment_date, a.appointment_time "
                + "FROM appointment_reschedule_requests rr "
                + "JOIN appointments a ON rr.appointment_id = a.id "
                + "WHERE rr.doctor_username = ? "
                + "AND rr.request_status = 'PENDING' "
                + "ORDER BY rr.requested_at ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;

                JPanel card = createRescheduleRequestCard(
                        rs.getInt("id"),
                        rs.getInt("appointment_id"),
                        rs.getString("patient_username"),
                        rs.getString("appointment_date"),
                        rs.getString("appointment_time"),
                        rs.getString("requested_date"),
                        rs.getString("requested_time"),
                        rs.getString("patient_message")
                );

                cardsPanel.add(card);
            }

            if (!hasData) {
                addNoDataLabel("No pending reschedule requests found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading reschedule requests: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createRescheduleRequestCard(
            int requestId,
            int appointmentId,
            String patientUsername,
            String oldDate,
            String oldTime,
            String requestedDate,
            String requestedTime,
            String patientMessage
    ) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(430, 300));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblTitle = new JLabel("Request ID: " + requestId);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(darkColor);
        lblTitle.setBounds(20, 15, 360, 25);
        card.add(lblTitle);

        JLabel lblPatient = new JLabel("Patient: " + safe(patientUsername));
        lblPatient.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPatient.setBounds(20, 45, 360, 22);
        card.add(lblPatient);

        JLabel lblOld = new JLabel("Current: " + safe(oldDate) + " at " + safe(oldTime));
        lblOld.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblOld.setBounds(20, 70, 390, 22);
        card.add(lblOld);

        JLabel lblNew = new JLabel("Requested: " + safe(requestedDate) + " at " + safe(requestedTime));
        lblNew.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblNew.setForeground(new Color(37, 99, 235));
        lblNew.setBounds(20, 95, 390, 22);
        card.add(lblNew);

        JTextArea txtMsg = new JTextArea("Message: " + safe(patientMessage));
        txtMsg.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtMsg.setLineWrap(true);
        txtMsg.setWrapStyleWord(true);
        txtMsg.setEditable(false);
        txtMsg.setBackground(Color.WHITE);
        txtMsg.setBounds(20, 130, 390, 60);
        card.add(txtMsg);

        JButton btnApprove = createPrimaryButton("Approve Request", 20, 210, 185, 38);
        btnApprove.addActionListener(e -> respondToRescheduleRequest(requestId, true));
        card.add(btnApprove);

        JButton btnReject = createWarningButton("Reject Request", 215, 210, 195, 38);
        btnReject.addActionListener(e -> respondToRescheduleRequest(requestId, false));
        card.add(btnReject);

        return card;
    }

    private void respondToRescheduleRequest(int requestId, boolean approve) {
        JTextArea txtMessage = new JTextArea();
        txtMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtMessage.setLineWrap(true);
        txtMessage.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(txtMessage);
        scroll.setPreferredSize(new Dimension(420, 120));

        int result = JOptionPane.showConfirmDialog(
                this,
                scroll,
                approve ? "Optional approval message" : "Message for rejection",
                JOptionPane.OK_CANCEL_OPTION,
                approve ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            RescheduleService.doctorRespondToRescheduleRequest(
                    requestId,
                    approve,
                    txtMessage.getText().trim()
            );

            JOptionPane.showMessageDialog(this,
                    approve ? "Reschedule request approved." : "Reschedule request rejected.");

            showRescheduleRequests();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error responding to request: " + e.getMessage());
        }
    }

    private void showAvailabilityManagement() {
        clearContent();

        JLabel title = new JLabel("Availability Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Set your available and unavailable schedules for staff reference.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 820, 30);
        contentPanel.add(subtitle);

        JPanel formCard = createCard(40, 120, 860, 220);
        contentPanel.add(formCard);

        JLabel lblAvailable = createSmallLabel("Available Date", 20, 15);
        formCard.add(lblAvailable);

        DateChooserPanel availableDate = new DateChooserPanel();
        availableDate.setBounds(20, 40, 320, 45);
        formCard.add(availableDate);

        JLabel lblStart = createSmallLabel("Start Time", 370, 15);
        formCard.add(lblStart);

        Choice startTime = createTimeChoice();
        startTime.setBounds(370, 45, 160, 32);
        formCard.add(startTime);

        JLabel lblEnd = createSmallLabel("End Time", 560, 15);
        formCard.add(lblEnd);

        Choice endTime = createTimeChoice();
        endTime.setBounds(560, 45, 160, 32);
        formCard.add(endTime);

        JLabel lblNotes = createSmallLabel("Notes", 20, 95);
        formCard.add(lblNotes);

        JTextField txtNotes = createSmallTextField(20, 120, 500);
        formCard.add(txtNotes);

        JButton btnAddAvailable = createPrimaryButton("Add Available", 550, 118, 150, 34);
        btnAddAvailable.addActionListener(e -> addAvailability(
                availableDate.getSelectedDate(),
                startTime.getSelectedItem(),
                endTime.getSelectedItem(),
                txtNotes.getText().trim()
        ));
        formCard.add(btnAddAvailable);

        JButton btnAddUnavailable = createWarningButton("Add Unavailable", 710, 118, 140, 34);
        btnAddUnavailable.addActionListener(e -> addUnavailability(
                availableDate.getSelectedDate(),
                startTime.getSelectedItem(),
                endTime.getSelectedItem(),
                txtNotes.getText().trim()
        ));
        formCard.add(btnAddUnavailable);

        showAvailabilityCards();

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void addAvailability(String date, String start, String end, String notes) {
        if (date == null || date.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please choose a date.");
            return;
        }

        String query = "INSERT INTO doctor_availability "
                + "(doctor_username, available_date, start_time, end_time, schedule_status, notes) "
                + "VALUES (?, ?, ?, ?, 'AVAILABLE', ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            pst.setString(2, date);
            pst.setString(3, start);
            pst.setString(4, end);
            pst.setString(5, notes.isEmpty() ? "N/A" : notes);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Available schedule added.");
            showAvailabilityManagement();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding availability: " + e.getMessage());
        }
    }

    private void addUnavailability(String date, String start, String end, String reason) {
        if (date == null || date.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please choose a date.");
            return;
        }

        if (reason.isEmpty()) {
            reason = "Doctor marked this schedule as unavailable.";
        }

        String query = "INSERT INTO doctor_unavailability "
                + "(doctor_username, unavailable_date, start_time, end_time, reason) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            pst.setString(2, date);
            pst.setString(3, start);
            pst.setString(4, end);
            pst.setString(5, reason);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Unavailable schedule added.");
            showAvailabilityManagement();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding unavailability: " + e.getMessage());
        }
    }

    private void showAvailabilityCards() {
        JPanel cardsPanel = new JPanel();
        cardsPanel.setLayout(new GridLayout(0, 2, 20, 20));
        cardsPanel.setBackground(contentPanel.getBackground());
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(cardsPanel);
        scrollPane.setBounds(40, 360, 860, 260);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);
        contentPanel.add(scrollPane);

        String availabilityQuery = "SELECT id, available_date AS date_value, start_time, end_time, notes AS message, 'AVAILABLE' AS type_value "
                + "FROM doctor_availability WHERE doctor_username = ?";

        String unavailableQuery = "SELECT id, unavailable_date AS date_value, start_time, end_time, reason AS message, 'UNAVAILABLE' AS type_value "
                + "FROM doctor_unavailability WHERE doctor_username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            loadAvailabilityRows(conn, cardsPanel, availabilityQuery);
            loadAvailabilityRows(conn, cardsPanel, unavailableQuery);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading schedules: " + e.getMessage());
        }
    }

    private void loadAvailabilityRows(Connection conn, JPanel cardsPanel, String query) throws SQLException {
        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                cardsPanel.add(createAvailabilityCard(
                        rs.getInt("id"),
                        rs.getString("date_value"),
                        rs.getString("start_time"),
                        rs.getString("end_time"),
                        rs.getString("message"),
                        rs.getString("type_value")
                ));
            }
        }
    }

    private JPanel createAvailabilityCard(
            int id,
            String date,
            String startTime,
            String endTime,
            String message,
            String type
    ) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(400, 170));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblType = new JLabel(type);
        lblType.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblType.setForeground(type.equalsIgnoreCase("AVAILABLE")
                ? new Color(22, 163, 74)
                : new Color(153, 27, 27));
        lblType.setBounds(20, 15, 250, 25);
        card.add(lblType);

        JLabel lblDate = new JLabel("Date: " + safe(date));
        lblDate.setBounds(20, 45, 360, 22);
        card.add(lblDate);

        JLabel lblTime = new JLabel("Time: " + safe(startTime) + " - " + safe(endTime));
        lblTime.setBounds(20, 70, 360, 22);
        card.add(lblTime);

        JLabel lblMsg = new JLabel("Notes: " + safe(message));
        lblMsg.setBounds(20, 95, 360, 22);
        card.add(lblMsg);

        JButton btnDelete = createDangerButton("Delete", 260, 125, 110, 32);
        btnDelete.addActionListener(e -> deleteSchedule(id, type));
        card.add(btnDelete);

        return card;
    }

    private void deleteSchedule(int id, String type) {
        String query = type.equalsIgnoreCase("AVAILABLE")
                ? "DELETE FROM doctor_availability WHERE id = ? AND doctor_username = ?"
                : "DELETE FROM doctor_unavailability WHERE id = ? AND doctor_username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, id);
            pst.setString(2, AppSession.loggedInUsername);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Schedule deleted.");
            showAvailabilityManagement();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting schedule: " + e.getMessage());
        }
    }

    private void showDoctorHistory() {
        clearContent();

        JLabel title = new JLabel("Appointment History");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT original_appointment_id, patient_username, facility_name, appointment_date, appointment_time, "
                + "final_status, final_message, receipt_number, amount_paid "
                + "FROM appointment_history "
                + "WHERE doctor_username = ? "
                + "ORDER BY history_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;

                JPanel card = new JPanel(null);
                card.setPreferredSize(new Dimension(400, 210));
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));

                JLabel lblId = new JLabel("Appointment ID: " + rs.getInt("original_appointment_id"));
                lblId.setFont(new Font("Segoe UI", Font.BOLD, 15));
                lblId.setForeground(darkColor);
                lblId.setBounds(20, 15, 350, 25);
                card.add(lblId);

                JLabel lblPatient = new JLabel("Patient: " + safe(rs.getString("patient_username")));
                lblPatient.setBounds(20, 45, 350, 22);
                card.add(lblPatient);

                JLabel lblSchedule = new JLabel("Schedule: " + safe(rs.getString("appointment_date")) + " at " + safe(rs.getString("appointment_time")));
                lblSchedule.setBounds(20, 70, 350, 22);
                card.add(lblSchedule);

                JLabel lblStatus = new JLabel("Final Status: " + safe(rs.getString("final_status")));
                lblStatus.setForeground(getStatusColor(rs.getString("final_status")));
                lblStatus.setBounds(20, 95, 350, 22);
                card.add(lblStatus);

                JLabel lblReceipt = new JLabel("Receipt: " + safe(rs.getString("receipt_number")));
                lblReceipt.setBounds(20, 120, 350, 22);
                card.add(lblReceipt);

                JTextArea msg = new JTextArea("Message: " + safe(rs.getString("final_message")));
                msg.setLineWrap(true);
                msg.setWrapStyleWord(true);
                msg.setEditable(false);
                msg.setBackground(Color.WHITE);
                msg.setBounds(20, 145, 350, 50);
                card.add(msg);

                cardsPanel.add(card);
            }

            if (!hasData) {
                addNoDataLabel("No appointment history found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading history: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private AppointmentData getAppointmentData(int appointmentId) {
        String query = "SELECT * FROM appointments WHERE id = ? AND assigned_doctor_username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, appointmentId);
            pst.setString(2, AppSession.loggedInUsername);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new AppointmentData(
                        rs.getInt("id"),
                        rs.getString("patient_username"),
                        rs.getString("assigned_doctor_username"),
                        rs.getString("assigned_doctor_name"),
                        rs.getString("facility_type"),
                        rs.getString("facility_username"),
                        rs.getString("facility_name"),
                        rs.getString("appointment_date"),
                        rs.getString("appointment_time"),
                        rs.getString("reason_for_visit"),
                        rs.getString("medical_history"),
                        rs.getString("receipt_number"),
                        rs.getDouble("appointment_fee")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private void insertAppointmentHistory(Connection conn, AppointmentData data,
                                          String finalStatus, String message,
                                          String noRefundNotice) throws SQLException {

        String query = "INSERT INTO appointment_history "
                + "(original_appointment_id, patient_username, doctor_username, doctor_name, "
                + "facility_type, facility_username, facility_name, appointment_date, appointment_time, "
                + "reason_for_visit, medical_history, final_status, final_message, receipt_number, amount_paid, no_refund_notice) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, data.appointmentId);
            pst.setString(2, data.patientUsername);
            pst.setString(3, data.doctorUsername);
            pst.setString(4, data.doctorName);
            pst.setString(5, data.facilityType);
            pst.setString(6, data.facilityUsername);
            pst.setString(7, data.facilityName);
            pst.setString(8, data.appointmentDate);
            pst.setString(9, data.appointmentTime);
            pst.setString(10, data.reasonForVisit);
            pst.setString(11, data.medicalHistory);
            pst.setString(12, finalStatus);
            pst.setString(13, message);
            pst.setString(14, data.receiptNumber);
            pst.setDouble(15, data.appointmentFee);
            pst.setString(16, noRefundNotice);
            pst.executeUpdate();
        }
    }

    private void deleteAppointment(Connection conn, int appointmentId) throws SQLException {
        String query = "DELETE FROM appointments WHERE id = ? AND assigned_doctor_username = ?";

        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, appointmentId);
            pst.setString(2, AppSession.loggedInUsername);
            pst.executeUpdate();
        }
    }

    private void showAppointmentDetails(
            int appointmentId,
            String patientUsername,
            String facilityName,
            String appointmentType,
            String appointmentDate,
            String appointmentTime,
            String reason,
            String medicalHistory,
            String status,
            String paymentStatus,
            String paymentMethod,
            double fee,
            String receiptNumber
    ) {
        String details = "<html><body style='width:480px;'>"
                + "<center><h2>Appointment #" + appointmentId + "</h2></center>"
                + "<b>Patient:</b> " + safe(patientUsername) + "<br>"
                + "<b>Facility:</b> " + safe(facilityName) + "<br>"
                + "<b>Type:</b> " + safe(appointmentType) + "<br>"
                + "<b>Schedule:</b> " + safe(appointmentDate) + " at " + safe(appointmentTime) + "<br><br>"
                + "<b>Status:</b> " + safe(status) + "<br>"
                + "<b>Payment:</b> " + safe(paymentStatus) + " | " + safe(paymentMethod) + "<br>"
                + "<b>Receipt:</b> " + safe(receiptNumber) + "<br>"
                + "<b>Fee:</b> PHP " + String.format("%.2f", fee) + "<br><br>"
                + "<b>Reason:</b><br>" + safe(reason) + "<br><br>"
                + "<b>Medical History:</b><br>" + safe(medicalHistory)
                + "</body></html>";

        JOptionPane.showMessageDialog(this, details, "Appointment Details", JOptionPane.INFORMATION_MESSAGE);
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

    private void addNoDataLabel(String text) {
        JLabel noData = new JLabel(text);
        noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
        noData.setForeground(new Color(100, 100, 100));
        noData.setBounds(45, 130, 700, 40);
        contentPanel.add(noData);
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
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(153, 27, 27));
        button.setFocusPainted(false);
        button.setBounds(x, y, w, h);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createWarningButton(String text, int x, int y, int w, int h) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(217, 119, 6));
        button.setFocusPainted(false);
        button.setBounds(x, y, w, h);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private Choice createTimeChoice() {
        Choice choice = new Choice();
        choice.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        String[] times = {
            "06:00 AM", "06:30 AM", "07:00 AM", "07:30 AM",
            "08:00 AM", "08:30 AM", "09:00 AM", "09:30 AM",
            "10:00 AM", "10:30 AM", "11:00 AM", "11:30 AM",
            "12:00 PM", "12:30 PM", "01:00 PM", "01:30 PM",
            "02:00 PM", "02:30 PM", "03:00 PM", "03:30 PM",
            "04:00 PM", "04:30 PM", "05:00 PM", "05:30 PM",
            "06:00 PM", "06:30 PM", "07:00 PM", "07:30 PM",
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
            case "paid":
            case "approved":
            case "active":
            case "done":
                return new Color(22, 163, 74);

            case "pay_on_site":
            case "pending_doctor":
            case "pending":
                return new Color(217, 119, 6);

            case "rejected":
            case "cancelled":
            case "deleted":
            case "rejected_by_doctor":
            case "cancelled_by_doctor":
                return new Color(153, 27, 27);

            default:
                return new Color(100, 100, 100);
        }
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "N/A" : value;
    }

    private static class AppointmentData {
        int appointmentId;
        String patientUsername;
        String doctorUsername;
        String doctorName;
        String facilityType;
        String facilityUsername;
        String facilityName;
        String appointmentDate;
        String appointmentTime;
        String reasonForVisit;
        String medicalHistory;
        String receiptNumber;
        double appointmentFee;

        AppointmentData(
                int appointmentId,
                String patientUsername,
                String doctorUsername,
                String doctorName,
                String facilityType,
                String facilityUsername,
                String facilityName,
                String appointmentDate,
                String appointmentTime,
                String reasonForVisit,
                String medicalHistory,
                String receiptNumber,
                double appointmentFee
        ) {
            this.appointmentId = appointmentId;
            this.patientUsername = patientUsername;
            this.doctorUsername = doctorUsername;
            this.doctorName = doctorName;
            this.facilityType = facilityType;
            this.facilityUsername = facilityUsername;
            this.facilityName = facilityName;
            this.appointmentDate = appointmentDate;
            this.appointmentTime = appointmentTime;
            this.reasonForVisit = reasonForVisit;
            this.medicalHistory = medicalHistory;
            this.receiptNumber = receiptNumber;
            this.appointmentFee = appointmentFee;
        }
    }
    
    
    
    private void openVideoConsultation(int appointmentId) {
        try {
            VideoConsultationService.openVideoRoom(appointmentId);

            JOptionPane.showMessageDialog(this,
                    "Video consultation room opened.\n\n"
                            + "If your browser asks permission, allow camera and microphone access.");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error opening video consultation: " + e.getMessage());
        }
    }  
    
    @Override
    protected void showInfo() {
        String message = "<html><body style='width:430px;'>"
                + "<center><h3>Doctor Dashboard Guide</h3></center>"
                + "<b>This dashboard is used by doctors to manage appointments.</b><br><br>"
                + "<b>Features:</b>"
                + "<ul>"
                + "<li><b>Pending Appointments:</b> Approve or reject staff-forwarded requests.</li>"
                + "<li><b>Approved Appointments:</b> Reschedule, cancel, or mark as done.</li>"
                + "<li><b>Reschedule Requests:</b> Approve or reject patient reschedule requests.</li>"
                + "<li><b>Availability:</b> Set available and unavailable schedules.</li>"
                + "<li><b>History:</b> View completed, rejected, and cancelled records.</li>"
                + "</ul>"
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Doctor Features", JOptionPane.INFORMATION_MESSAGE);
    }
}
