/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.doctorstaff;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

import medflow.components.DashboardFrame;
import medflow.components.DateTimeChooserPanel;
import medflow.components.UITheme;
import medflow.database.DBConnection;
import medflow.services.NotificationService;
import medflow.session.AppSession;
import medflow.components.UniversalNotificationDialog;
import medflow.components.UniversalEditProfileDialog;
import medflow.components.UniversalHelpDialog;
import medflow.components.AppUIConfig;

public class DoctorStaffDashboard extends DashboardFrame {

    private JButton btnHome;
    private DoctorStaffInfo staffInfo;

    public DoctorStaffDashboard() {
        super("MediFlow - Doctor Staff Dashboard", "Doctor Staff Dashboard",
                UITheme.STAFF_PRIMARY, UITheme.STAFF_DARK);

        staffInfo = getDoctorStaffInfo();

        buildSidebar();

        setActiveSidebarButton(btnHome);
        setContentBackground(new Color(248, 250, 252));
        showHomeContent();
    }

    private void buildSidebar() {
        btnHome = addSidebarButton("  Home");
        JButton btnPending = addSidebarButton("  Pending Screening");
        JButton btnSchedule = addSidebarButton("  Doctor Schedule");
        JButton btnForwarded = addSidebarButton("  Forwarded to Doctor");
        JButton btnReturned = addSidebarButton("  Returned Requests");
        JButton btnEditProfile = addSidebarButton("  Edit Profile");
        JButton btnNotifications = addSidebarButton("  Notifications");
        JButton btnHelp = addSidebarButton("  Help");

        btnHome.addActionListener(e -> {
            setActiveSidebarButton(btnHome);
            setContentBackground(new Color(248, 250, 252));
            showHomeContent();
        });

        btnPending.addActionListener(e -> {
            setActiveSidebarButton(btnPending);
            setContentBackground(new Color(255, 251, 235));
            showPendingScreening();
        });

        btnSchedule.addActionListener(e -> {
            setActiveSidebarButton(btnSchedule);
            setContentBackground(new Color(239, 246, 255));
            showDoctorSchedulePage();
        });

        btnForwarded.addActionListener(e -> {
            setActiveSidebarButton(btnForwarded);
            setContentBackground(new Color(240, 253, 244));
            showForwardedToDoctor();
        });

        btnReturned.addActionListener(e -> {
            setActiveSidebarButton(btnReturned);
            setContentBackground(new Color(254, 242, 242));
            showReturnedRequests();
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
                AppUIConfig.DOCTORSTAFF_HOME_BG,
                950,
                660,
                "DOCTOR STAFF HOME BACKGROUND PLACEHOLDER",
                new Color(248, 250, 252),
                new Color(160, 170, 190)
        );
        homeBg.setBounds(0, 0, 950, 660);
        contentPanel.add(homeBg);

        JLabel banner = AppUIConfig.createImageOrPlaceholder(
                AppUIConfig.DOCTORSTAFF_HOME_BANNER,
                860,
                150,
                "DOCTOR STAFF HOME BANNER PLACEHOLDER"
        );
        banner.setBounds(40, 30, 860, 150);
        contentPanel.add(banner);

        JLabel title = new JLabel("Doctor Staff Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(65, 55, 700, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Screen appointment requests before forwarding them to the doctor.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(90, 90, 100));
        subtitle.setBounds(67, 100, 820, 30);
        contentPanel.add(subtitle);

        String assignedText;

        if (staffInfo == null) {
            assignedText = "No doctor assignment found.";
        } else {
            assignedText = "Assigned Doctor: " + staffInfo.assignedDoctorName
                    + " | Clinic: " + staffInfo.clinicName;
        }

        JLabel assignedLabel = new JLabel(assignedText);
        assignedLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        assignedLabel.setForeground(darkColor);
        assignedLabel.setBounds(67, 132, 820, 30);
        contentPanel.add(assignedLabel);

        JPanel card1 = createHomeActionCard(
                40,
                215,
                "Pending Screening",
                "Check payment, doctor load, consultation mode, and schedule.",
                "Review",
                AppUIConfig.ICON_DOCTORSTAFF_PENDING
        );
        JButton c1Btn = (JButton) card1.getClientProperty("actionButton");
        c1Btn.addActionListener(e -> showPendingScreening());
        contentPanel.add(card1);

        JPanel card2 = createHomeActionCard(
                330,
                215,
                "Doctor Schedule",
                "View doctor availability, unavailable dates, and active appointments.",
                "Open",
                AppUIConfig.ICON_DOCTORSTAFF_SCHEDULE
        );
        JButton c2Btn = (JButton) card2.getClientProperty("actionButton");
        c2Btn.addActionListener(e -> showDoctorSchedulePage());
        contentPanel.add(card2);

        JPanel card3 = createHomeActionCard(
                620,
                215,
                "Forwarded",
                "View appointments already forwarded to the doctor for final decision.",
                "View",
                AppUIConfig.ICON_DOCTORSTAFF_FORWARD
        );
        JButton c3Btn = (JButton) card3.getClientProperty("actionButton");
        c3Btn.addActionListener(e -> showForwardedToDoctor());
        contentPanel.add(card3);

        JPanel card4 = createHomeActionCard(
                40,
                430,
                "Doctor Load",
                "Check how many appointments the doctor has for selected dates.",
                "Check",
                AppUIConfig.ICON_DOCTORSTAFF_SCHEDULE
        );
        JButton c4Btn = (JButton) card4.getClientProperty("actionButton");
        c4Btn.addActionListener(e -> showDoctorLoadDialog());
        contentPanel.add(card4);

        JPanel card5 = createHomeActionCard(
                330,
                430,
                "Reschedule",
                "Use screening or schedule cards to update appointment date and time.",
                "Guide",
                AppUIConfig.ICON_DOCTORSTAFF_RESCHEDULE
        );
        JButton c5Btn = (JButton) card5.getClientProperty("actionButton");
        c5Btn.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Open Pending Screening or Doctor Schedule, select an appointment, then click Reschedule.\n\n"
                        + "The system will notify the patient and general staff after the schedule is updated.",
                "Reschedule Guide",
                JOptionPane.INFORMATION_MESSAGE));
        contentPanel.add(card5);

        JPanel card6 = createHomeActionCard(
                620,
                430,
                "Returned Requests",
                "View appointment requests returned to the general staff for correction.",
                "Open",
                AppUIConfig.ICON_DOCTORSTAFF_RETURNED
        );
        JButton c6Btn = (JButton) card6.getClientProperty("actionButton");
        c6Btn.addActionListener(e -> showReturnedRequests());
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



    private void addDoctorStaffInnerPageBackground(String imagePath, String placeholderText) {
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

    private void showPendingScreening() {
        clearContent();

        
        addDoctorStaffInnerPageBackground(AppUIConfig.DOCTORSTAFF_PENDING_BG, "DOCTOR STAFF PENDING SCREENING BACKGROUND PLACEHOLDER");
if (staffInfo == null) {
            JOptionPane.showMessageDialog(this, "No doctor assignment found.");
            showHomeContent();
            return;
        }

        JLabel title = new JLabel("Pending Doctor Staff Screening");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 760, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Review requests before forwarding them to " + staffInfo.assignedDoctorName + ".");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 850, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT id, patient_username, full_name, clinic_username, clinic_name, "
                + "assigned_doctor_username, assigned_doctor_name, appointment_type, consultation_mode, "
                + "appointment_date, appointment_time, selected_symptoms, reason_for_visit, medical_history, "
                + "appointment_status, doctor_staff_status, payment_status, payment_method, receipt_number, "
                + "appointment_fee, online_payment_reference, payee_gcash_number "
                + "FROM appointments "
                + "WHERE assigned_doctor_staff_username = ? "
                + "AND assigned_doctor_username = ? "
                + "AND appointment_status = 'PENDING_DOCTOR_STAFF' "
                + "ORDER BY created_at ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            pst.setString(2, staffInfo.assignedDoctorUsername);

            ResultSet rs = pst.executeQuery();

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                cardsPanel.add(createScreeningCard(
                        rs.getInt("id"),
                        rs.getString("patient_username"),
                        rs.getString("full_name"),
                        rs.getString("clinic_name"),
                        rs.getString("assigned_doctor_name"),
                        rs.getString("appointment_type"),
                        rs.getString("consultation_mode"),
                        rs.getString("appointment_date"),
                        rs.getString("appointment_time"),
                        rs.getString("selected_symptoms"),
                        rs.getString("reason_for_visit"),
                        rs.getString("medical_history"),
                        rs.getString("payment_status"),
                        rs.getString("payment_method"),
                        rs.getString("receipt_number"),
                        rs.getDouble("appointment_fee"),
                        rs.getString("online_payment_reference"),
                        rs.getString("payee_gcash_number"),
                        true
                ));
            }

            if (!hasData) {
                addNoDataLabel("No appointments waiting for doctor staff screening.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading appointments: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showForwardedToDoctor() {
        clearContent();

        
        addDoctorStaffInnerPageBackground(AppUIConfig.DOCTORSTAFF_FORWARDED_BG, "DOCTOR STAFF FORWARDED BACKGROUND PLACEHOLDER");
if (staffInfo == null) {
            JOptionPane.showMessageDialog(this, "No doctor assignment found.");
            showHomeContent();
            return;
        }

        JLabel title = new JLabel("Forwarded to Doctor");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 760, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Appointments already forwarded for final doctor decision.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 850, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT id, patient_username, full_name, clinic_username, clinic_name, "
                + "assigned_doctor_username, assigned_doctor_name, appointment_type, consultation_mode, "
                + "appointment_date, appointment_time, selected_symptoms, reason_for_visit, medical_history, "
                + "appointment_status, doctor_staff_status, payment_status, payment_method, receipt_number, "
                + "appointment_fee, online_payment_reference, payee_gcash_number "
                + "FROM appointments "
                + "WHERE assigned_doctor_staff_username = ? "
                + "AND assigned_doctor_username = ? "
                + "AND appointment_status = 'FOR_DOCTOR_REVIEW' "
                + "ORDER BY updated_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            pst.setString(2, staffInfo.assignedDoctorUsername);

            ResultSet rs = pst.executeQuery();

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                cardsPanel.add(createScreeningCard(
                        rs.getInt("id"),
                        rs.getString("patient_username"),
                        rs.getString("full_name"),
                        rs.getString("clinic_name"),
                        rs.getString("assigned_doctor_name"),
                        rs.getString("appointment_type"),
                        rs.getString("consultation_mode"),
                        rs.getString("appointment_date"),
                        rs.getString("appointment_time"),
                        rs.getString("selected_symptoms"),
                        rs.getString("reason_for_visit"),
                        rs.getString("medical_history"),
                        rs.getString("payment_status"),
                        rs.getString("payment_method"),
                        rs.getString("receipt_number"),
                        rs.getDouble("appointment_fee"),
                        rs.getString("online_payment_reference"),
                        rs.getString("payee_gcash_number"),
                        false
                ));
            }

            if (!hasData) {
                addNoDataLabel("No forwarded appointments found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading forwarded appointments: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showReturnedRequests() {
        clearContent();

        
        addDoctorStaffInnerPageBackground(AppUIConfig.DOCTORSTAFF_RETURNED_BG, "DOCTOR STAFF RETURNED REQUESTS BACKGROUND PLACEHOLDER");
JLabel title = new JLabel("Returned Requests");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 760, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Requests returned to the general clinic staff.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 850, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT id, patient_username, full_name, clinic_name, assigned_doctor_name, "
                + "appointment_type, consultation_mode, appointment_date, appointment_time, "
                + "reason_for_visit, doctor_staff_note, payment_status, payment_method "
                + "FROM appointments "
                + "WHERE assigned_doctor_staff_username = ? "
                + "AND appointment_status = 'RETURNED_TO_GENERAL_STAFF' "
                + "ORDER BY updated_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);

            ResultSet rs = pst.executeQuery();

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;

                JPanel card = new JPanel(null);
                card.setPreferredSize(new Dimension(430, 260));
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));

                JLabel lblId = new JLabel("Appointment ID: " + rs.getInt("id"));
                lblId.setFont(new Font("Segoe UI", Font.BOLD, 16));
                lblId.setForeground(darkColor);
                lblId.setBounds(20, 15, 380, 25);
                card.add(lblId);

                JLabel lblPatient = new JLabel("Patient: " + safe(rs.getString("full_name")));
                lblPatient.setBounds(20, 45, 380, 22);
                card.add(lblPatient);

                JLabel lblSchedule = new JLabel("Schedule: " + safe(rs.getString("appointment_date"))
                        + " at " + safe(rs.getString("appointment_time")));
                lblSchedule.setBounds(20, 70, 390, 22);
                card.add(lblSchedule);

                JLabel lblPayment = new JLabel("Payment: " + safe(rs.getString("payment_status"))
                        + " | " + safe(rs.getString("payment_method")));
                lblPayment.setBounds(20, 95, 390, 22);
                card.add(lblPayment);

                JTextArea txtNote = new JTextArea("Return Note: " + safe(rs.getString("doctor_staff_note")));
                txtNote.setLineWrap(true);
                txtNote.setWrapStyleWord(true);
                txtNote.setEditable(false);
                txtNote.setBackground(Color.WHITE);
                txtNote.setBounds(20, 130, 380, 90);
                card.add(txtNote);

                cardsPanel.add(card);
            }

            if (!hasData) {
                addNoDataLabel("No returned requests found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading returned requests: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createScreeningCard(
            int appointmentId,
            String patientUsername,
            String patientName,
            String clinicName,
            String doctorName,
            String appointmentType,
            String consultationMode,
            String appointmentDate,
            String appointmentTime,
            String selectedSymptoms,
            String reason,
            String medicalHistory,
            String paymentStatus,
            String paymentMethod,
            String receiptNumber,
            double fee,
            String onlinePaymentReference,
            String payeeGcashNumber,
            boolean pendingMode
    ) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(430, pendingMode ? 565 : 430));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblId = new JLabel("Appointment ID: " + appointmentId);
        lblId.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblId.setForeground(darkColor);
        lblId.setBounds(20, 12, 390, 28);
        card.add(lblId);

        JLabel lblPatient = new JLabel("Patient: " + safe(patientName));
        lblPatient.setBounds(20, 45, 390, 22);
        card.add(lblPatient);

        JLabel lblClinic = new JLabel("Clinic: " + safe(clinicName));
        lblClinic.setBounds(20, 70, 390, 22);
        card.add(lblClinic);

        JLabel lblDoctor = new JLabel("Doctor: " + safe(doctorName));
        lblDoctor.setBounds(20, 95, 390, 22);
        card.add(lblDoctor);

        JLabel lblType = new JLabel("Type: " + safe(appointmentType) + " | Mode: " + safe(consultationMode));
        lblType.setBounds(20, 120, 390, 22);
        card.add(lblType);

        JLabel lblSchedule = new JLabel("Schedule: " + safe(appointmentDate) + " at " + safe(appointmentTime));
        lblSchedule.setBounds(20, 145, 390, 22);
        card.add(lblSchedule);

        JLabel lblPayment = new JLabel("Payment: " + safe(paymentStatus) + " | " + safe(paymentMethod));
        lblPayment.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPayment.setForeground(getStatusColor(paymentStatus));
        lblPayment.setBounds(20, 170, 390, 22);
        card.add(lblPayment);

        JLabel lblFee = new JLabel("Fee: PHP " + String.format("%.2f", fee));
        lblFee.setBounds(20, 195, 390, 22);
        card.add(lblFee);

        JTextArea txtReason = new JTextArea("Symptoms: " + safe(selectedSymptoms)
                + "\nReason: " + safe(reason)
                + "\nHistory: " + safe(medicalHistory));
        txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        txtReason.setEditable(false);
        txtReason.setBackground(Color.WHITE);
        txtReason.setBounds(20, 225, 390, 95);
        card.add(txtReason);

        JButton btnDetails = createPrimaryButton("Details", 20, 335, 185, 34);
        btnDetails.addActionListener(e -> showScreeningDetails(
                appointmentId,
                patientName,
                patientUsername,
                clinicName,
                doctorName,
                appointmentType,
                consultationMode,
                appointmentDate,
                appointmentTime,
                selectedSymptoms,
                reason,
                medicalHistory,
                paymentStatus,
                paymentMethod,
                receiptNumber,
                fee,
                onlinePaymentReference,
                payeeGcashNumber
        ));
        card.add(btnDetails);

        JButton btnLoad = createSecondaryButton("Doctor Load", 215, 335, 195, 34);
        btnLoad.addActionListener(e -> showDoctorLoadDialog(appointmentDate));
        card.add(btnLoad);

        if (pendingMode) {
            JButton btnReschedule = createSecondaryButton("Reschedule", 20, 385, 390, 36);
            btnReschedule.addActionListener(e -> rescheduleAppointment(appointmentId, patientUsername));
            card.add(btnReschedule);

            JButton btnForward = createPrimaryButton("Forward to Doctor", 20, 430, 390, 36);
            btnForward.addActionListener(e -> forwardToDoctor(appointmentId, patientUsername));
            card.add(btnForward);

            JButton btnReturn = createDangerButton("Return to General Staff", 20, 475, 390, 36);
            btnReturn.addActionListener(e -> returnToGeneralStaff(appointmentId));
            card.add(btnReturn);
        }

        return card;
    }


    private void rescheduleAppointment(int appointmentId, String patientUsername) {
        if (staffInfo == null) {
            JOptionPane.showMessageDialog(this, "No doctor assignment found.");
            return;
        }

        DateTimeChooserPanel chooser = new DateTimeChooserPanel();
        JTextArea txtReason = new JTextArea();
        txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);

        JPanel panel = new JPanel(null);
        panel.setPreferredSize(new Dimension(540, 245));

        JLabel lblSchedule = new JLabel("New Appointment Date and Time");
        lblSchedule.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSchedule.setBounds(20, 10, 300, 25);
        panel.add(lblSchedule);

        chooser.setBounds(20, 40, 450, 90);
        panel.add(chooser);

        JLabel lblReason = new JLabel("Reason / Note to Patient and General Staff");
        lblReason.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblReason.setBounds(20, 135, 400, 25);
        panel.add(lblReason);

        JScrollPane scroll = new JScrollPane(txtReason);
        scroll.setBounds(20, 165, 490, 70);
        panel.add(scroll);

        int result = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Reschedule Appointment",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        if (!chooser.hasSelectedDate()) {
            JOptionPane.showMessageDialog(this, "Please select a new appointment date.");
            return;
        }

        String note = txtReason.getText().trim();
        if (note.isEmpty()) {
            note = "Appointment schedule adjusted by doctor staff.";
        }

        String newDate = chooser.getSelectedDate();
        String newTime = chooser.getSelectedTime();

        String scheduleWarning = getScheduleWarningForDateTime(newDate, newTime);
        if (!scheduleWarning.trim().isEmpty()) {
            int continueAnyway = JOptionPane.showConfirmDialog(
                    this,
                    "Schedule warning:" 
                    + scheduleWarning
                    + "Do you still want to continue with this reschedule?",
                    "Schedule Warning",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (continueAnyway != JOptionPane.YES_OPTION) {
                return;
            }
        }

        String update = "UPDATE appointments SET appointment_date = ?, appointment_time = ?, "
                + "doctor_staff_note = ?, doctor_staff_status = 'PENDING_DOCTOR_STAFF' "
                + "WHERE id = ? AND assigned_doctor_staff_username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pst = conn.prepareStatement(update)) {
                pst.setString(1, newDate);
                pst.setString(2, newTime);
                pst.setString(3, note);
                pst.setInt(4, appointmentId);
                pst.setString(5, AppSession.loggedInUsername);
                pst.executeUpdate();

                NotificationService.send(
                        conn,
                        patientUsername,
                        AppSession.loggedInUsername,
                        "DoctorStaff",
                        "APPOINTMENT_RESCHEDULED_BY_DOCTOR_STAFF",
                        appointmentId,
                        "Appointment Schedule Updated",
                        "Doctor staff updated your appointment schedule.\n\n"
                                + "New Schedule: " + formatDateWithDay(newDate) + " at " + formatDisplayTime(newTime)
                                + "\nReason/Note: " + note
                );

                notifyGeneralStaff(
                        conn,
                        appointmentId,
                        "Doctor staff updated an appointment schedule.\n\n"
                                + "New Schedule: " + formatDateWithDay(newDate) + " at " + formatDisplayTime(newTime)
                                + "\nReason/Note: " + note
                );

                conn.commit();
                JOptionPane.showMessageDialog(this, "Appointment rescheduled successfully.");
                showPendingScreening();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error rescheduling appointment: " + e.getMessage());
        }
    }

    private void notifyGeneralStaff(Connection conn, int appointmentId, String message) throws SQLException {
        if (staffInfo == null || staffInfo.clinicUsername == null) {
            return;
        }

        String query = "SELECT username FROM staff_profiles "
                + "WHERE clinic_username = ? "
                + "AND staff_type = 'GENERAL_STAFF' "
                + "AND status = 'active'";

        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, staffInfo.clinicUsername);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                NotificationService.send(
                        conn,
                        rs.getString("username"),
                        AppSession.loggedInUsername,
                        "DoctorStaff",
                        "APPOINTMENT_UPDATED_BY_DOCTOR_STAFF",
                        appointmentId,
                        "Appointment Updated by Doctor Staff",
                        message
                );
            }
        }
    }

    private void forwardToDoctor(int appointmentId, String patientUsername) {
        if (staffInfo == null) {
            JOptionPane.showMessageDialog(this, "No doctor assignment found.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Forward this appointment to the doctor for final approval?",
                "Forward to Doctor",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String update = "UPDATE appointments SET "
                + "appointment_status = 'FOR_DOCTOR_REVIEW', "
                + "doctor_staff_status = 'FOR_DOCTOR_REVIEW', "
                + "doctor_staff_note = ? "
                + "WHERE id = ? "
                + "AND assigned_doctor_staff_username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pst = conn.prepareStatement(update)) {
                pst.setString(1, "Screened and forwarded by doctor staff: " + AppSession.loggedInUsername);
                pst.setInt(2, appointmentId);
                pst.setString(3, AppSession.loggedInUsername);
                pst.executeUpdate();

                NotificationService.send(
                        conn,
                        staffInfo.assignedDoctorUsername,
                        AppSession.loggedInUsername,
                        "DoctorStaff",
                        "APPOINTMENT_FOR_DOCTOR_REVIEW",
                        appointmentId,
                        "Appointment Ready for Review",
                        "Doctor staff has screened an appointment and forwarded it for your final decision."
                );

                NotificationService.send(
                        conn,
                        patientUsername,
                        AppSession.loggedInUsername,
                        "DoctorStaff",
                        "APPOINTMENT_SCREENED",
                        appointmentId,
                        "Appointment Screened",
                        "Your appointment has been screened and forwarded to the doctor for final review."
                );

                conn.commit();

                JOptionPane.showMessageDialog(this, "Appointment forwarded to doctor.");
                showPendingScreening();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error forwarding appointment: " + e.getMessage());
        }
    }

    private void returnToGeneralStaff(int appointmentId) {
        JTextArea txtReason = new JTextArea();
        txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(txtReason);
        scroll.setPreferredSize(new Dimension(420, 130));

        int result = JOptionPane.showConfirmDialog(
                this,
                scroll,
                "Reason for returning to general staff",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String reason = txtReason.getText().trim();

        if (reason.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Return reason is required.");
            return;
        }

        String update = "UPDATE appointments SET "
                + "appointment_status = 'RETURNED_TO_GENERAL_STAFF', "
                + "doctor_staff_status = 'RETURNED_TO_GENERAL_STAFF', "
                + "doctor_staff_note = ? "
                + "WHERE id = ? "
                + "AND assigned_doctor_staff_username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pst = conn.prepareStatement(update)) {
                pst.setString(1, reason);
                pst.setInt(2, appointmentId);
                pst.setString(3, AppSession.loggedInUsername);
                pst.executeUpdate();

                NotificationService.send(
                        conn,
                        staffInfo.clinicUsername,
                        AppSession.loggedInUsername,
                        "DoctorStaff",
                        "APPOINTMENT_RETURNED_TO_GENERAL_STAFF",
                        appointmentId,
                        "Appointment Returned to General Staff",
                        "Doctor staff returned an appointment request.\n\nReason: " + reason
                );

                conn.commit();

                JOptionPane.showMessageDialog(this, "Appointment returned to general staff.");
                showPendingScreening();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error returning appointment: " + e.getMessage());
        }
    }

    private DoctorStaffInfo getDoctorStaffInfo() {
        String query = "SELECT sp.username, sp.full_name, sp.clinic_username, sp.clinic_name, "
                + "sp.assigned_doctor_username, sp.assigned_doctor_name "
                + "FROM staff_profiles sp "
                + "WHERE sp.username = ? "
                + "AND sp.staff_type = 'DOCTOR_STAFF' "
                + "AND sp.status = 'active' "
                + "LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new DoctorStaffInfo(
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("clinic_username"),
                        rs.getString("clinic_name"),
                        rs.getString("assigned_doctor_username"),
                        rs.getString("assigned_doctor_name")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private void showScreeningDetails(
            int appointmentId,
            String patientName,
            String patientUsername,
            String clinicName,
            String doctorName,
            String appointmentType,
            String consultationMode,
            String appointmentDate,
            String appointmentTime,
            String selectedSymptoms,
            String reason,
            String medicalHistory,
            String paymentStatus,
            String paymentMethod,
            String receiptNumber,
            double fee,
            String onlinePaymentReference,
            String payeeGcashNumber
    ) {
        String details = "<html><body style='width:520px;'>"
                + "<center><h2>Doctor Staff Screening</h2></center>"
                + "<b>Appointment ID:</b> " + appointmentId + "<br>"
                + "<b>Patient:</b> " + safe(patientName) + " (" + safe(patientUsername) + ")<br>"
                + "<b>Clinic:</b> " + safe(clinicName) + "<br>"
                + "<b>Assigned Doctor:</b> " + safe(doctorName) + "<br><br>"
                + "<b>Appointment Type:</b> " + safe(appointmentType) + "<br>"
                + "<b>Consultation Mode:</b> " + safe(consultationMode) + "<br>"
                + "<b>Schedule:</b> " + safe(appointmentDate) + " at " + safe(appointmentTime) + "<br><br>"
                + "<b>Payment Status:</b> " + safe(paymentStatus) + "<br>"
                + "<b>Payment Method:</b> " + safe(paymentMethod) + "<br>"
                + "<b>Receipt No.:</b> " + safe(receiptNumber) + "<br>"
                + "<b>GCash Reference:</b> " + safe(onlinePaymentReference) + "<br>"
                + "<b>Doctor GCash:</b> " + safe(payeeGcashNumber) + "<br>"
                + "<b>Fee:</b> PHP " + String.format("%.2f", fee) + "<br><br>"
                + "<b>Selected Symptoms:</b><br>" + safe(selectedSymptoms) + "<br><br>"
                + "<b>Reason:</b><br>" + safe(reason) + "<br><br>"
                + "<b>Medical History:</b><br>" + safe(medicalHistory)
                + "</body></html>";

        JOptionPane.showMessageDialog(this, details, "Screening Details", JOptionPane.INFORMATION_MESSAGE);
    }


    private void showDoctorSchedulePage() {
        clearContent();

        
        addDoctorStaffInnerPageBackground(AppUIConfig.DOCTORSTAFF_SCHEDULE_BG, "DOCTOR STAFF SCHEDULE BACKGROUND PLACEHOLDER");
if (staffInfo == null) {
            JOptionPane.showMessageDialog(this, "No doctor assignment found.");
            showHomeContent();
            return;
        }

        JLabel title = new JLabel("Doctor Schedule");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 760, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("View availability, unavailable dates, appointment load, and active schedules for " + staffInfo.assignedDoctorName + ".");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 850, 30);
        contentPanel.add(subtitle);

        JTextField txtDate = new JTextField(java.time.LocalDate.now().toString());
        txtDate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtDate.setBounds(40, 105, 180, 36);
        contentPanel.add(txtDate);

        JButton btnSearch = createPrimaryButton("Check Date", 240, 105, 130, 36);
        contentPanel.add(btnSearch);

        JButton btnAll = createSecondaryButton("Show All", 390, 105, 120, 36);
        contentPanel.add(btnAll);

        JButton btnAvailability = createPrimaryButton("Weekly Availability", 530, 105, 170, 36);
        btnAvailability.addActionListener(e -> showWeeklyAvailabilityDialog());
        contentPanel.add(btnAvailability);

        JButton btnUnavailable = createSecondaryButton("Unavailable Dates", 715, 105, 170, 36);
        btnUnavailable.addActionListener(e -> showUnavailableDatesDialog());
        contentPanel.add(btnUnavailable);

        JPanel cardsPanel = new JPanel();
        cardsPanel.setLayout(new GridLayout(0, 2, 20, 20));
        cardsPanel.setBackground(contentPanel.getBackground());
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(cardsPanel);
        scrollPane.setBounds(40, 165, 860, 455);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);
        contentPanel.add(scrollPane);

        btnSearch.addActionListener(e -> loadDoctorScheduleCards(cardsPanel, txtDate.getText().trim()));
        btnAll.addActionListener(e -> {
            txtDate.setText("");
            loadDoctorScheduleCards(cardsPanel, "");
        });

        loadDoctorScheduleCards(cardsPanel, txtDate.getText().trim());

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void loadDoctorScheduleCards(JPanel cardsPanel, String dateFilter) {
        cardsPanel.removeAll();

        String query = "SELECT id, patient_username, full_name, appointment_date, appointment_time, "
                + "appointment_status, doctor_staff_status, consultation_mode, payment_status, reason_for_visit "
                + "FROM appointments "
                + "WHERE assigned_doctor_username = ? "
                + (dateFilter == null || dateFilter.trim().isEmpty() ? "" : "AND appointment_date = ? ")
                + "ORDER BY appointment_date ASC, appointment_time ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, staffInfo.assignedDoctorUsername);
            if (dateFilter != null && !dateFilter.trim().isEmpty()) {
                pst.setString(2, dateFilter.trim());
            }

            ResultSet rs = pst.executeQuery();
            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                cardsPanel.add(createScheduleCard(
                        rs.getInt("id"),
                        rs.getString("patient_username"),
                        rs.getString("full_name"),
                        rs.getString("appointment_date"),
                        rs.getString("appointment_time"),
                        rs.getString("appointment_status"),
                        rs.getString("doctor_staff_status"),
                        rs.getString("consultation_mode"),
                        rs.getString("payment_status"),
                        rs.getString("reason_for_visit")
                ));
            }

            if (!hasData) {
                JLabel noData = new JLabel("No schedule records found.");
                noData.setFont(new Font("Segoe UI", Font.BOLD, 16));
                noData.setForeground(new Color(100, 100, 100));
                cardsPanel.add(noData);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading doctor schedule: " + e.getMessage());
        }

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private JPanel createScheduleCard(
            int appointmentId,
            String patientUsername,
            String patientName,
            String appointmentDate,
            String appointmentTime,
            String appointmentStatus,
            String doctorStaffStatus,
            String consultationMode,
            String paymentStatus,
            String reason
    ) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(400, 300));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblId = new JLabel("Appointment ID: " + appointmentId);
        lblId.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblId.setForeground(darkColor);
        lblId.setBounds(20, 15, 360, 25);
        card.add(lblId);

        JLabel lblPatient = new JLabel("Patient: " + safe(patientName) + " (" + safe(patientUsername) + ")");
        lblPatient.setBounds(20, 45, 360, 22);
        card.add(lblPatient);

        JLabel lblSchedule = new JLabel("Schedule: " + formatDateWithDay(appointmentDate) + " at " + formatDisplayTime(appointmentTime));
        lblSchedule.setBounds(20, 70, 360, 22);
        card.add(lblSchedule);

        JLabel lblStatus = new JLabel("Status: " + safe(appointmentStatus) + " | Staff: " + safe(doctorStaffStatus));
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatus.setForeground(getStatusColor(appointmentStatus));
        lblStatus.setBounds(20, 95, 360, 22);
        card.add(lblStatus);

        JLabel lblMode = new JLabel("Mode: " + safe(consultationMode) + " | Payment: " + safe(paymentStatus));
        lblMode.setBounds(20, 120, 360, 22);
        card.add(lblMode);

        JTextArea txtReason = new JTextArea("Reason: " + safe(reason));
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        txtReason.setEditable(false);
        txtReason.setBackground(Color.WHITE);
        txtReason.setBounds(20, 150, 360, 60);
        card.add(txtReason);

        JButton btnLoad = createSecondaryButton("Load", 20, 225, 170, 34);
        btnLoad.addActionListener(e -> showDoctorLoadDialog(appointmentDate));
        card.add(btnLoad);

        JButton btnReschedule = createPrimaryButton("Reschedule", 210, 225, 170, 34);
        btnReschedule.addActionListener(e -> rescheduleAppointment(appointmentId, patientUsername));
        card.add(btnReschedule);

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

    private void showDoctorLoadDialog() {
        String date = JOptionPane.showInputDialog(
                this,
                "Enter date to check doctor load (YYYY-MM-DD):",
                java.time.LocalDate.now().toString()
        );

        if (date == null || date.trim().isEmpty()) {
            return;
        }

        showDoctorLoadDialog(date.trim());
    }

    private void showDoctorLoadDialog(String date) {
        if (staffInfo == null) {
            JOptionPane.showMessageDialog(this, "No doctor assignment found.");
            return;
        }

        int count = 0;
        int maxLimit = 0;

        String limitQuery = "SELECT max_appointments_per_day FROM doctor_profiles WHERE username = ?";
        String countQuery = "SELECT COUNT(*) AS total FROM appointments "
                + "WHERE assigned_doctor_username = ? "
                + "AND appointment_date = ? "
                + "AND appointment_status IN ('PENDING_DOCTOR_STAFF', 'FOR_DOCTOR_REVIEW', 'APPROVED')";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement pstLimit = conn.prepareStatement(limitQuery)) {
                pstLimit.setString(1, staffInfo.assignedDoctorUsername);
                ResultSet rs = pstLimit.executeQuery();

                if (rs.next()) {
                    maxLimit = rs.getInt("max_appointments_per_day");
                }
            }

            try (PreparedStatement pstCount = conn.prepareStatement(countQuery)) {
                pstCount.setString(1, staffInfo.assignedDoctorUsername);
                pstCount.setString(2, date);

                ResultSet rs = pstCount.executeQuery();

                if (rs.next()) {
                    count = rs.getInt("total");
                }
            }

            String status = count >= maxLimit
                    ? "LIMIT REACHED"
                    : "WITHIN LIMIT";

            JOptionPane.showMessageDialog(
                    this,
                    "Doctor: " + staffInfo.assignedDoctorName + "\n"
                            + "Date: " + formatDateWithDay(date) + "\n"
                            + "Current appointments: " + count + "\n"
                            + "Max appointments per day: " + maxLimit + "\n\n"
                            + "Status: " + status,
                    "Doctor Daily Load",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error checking doctor load: " + e.getMessage());
        }
    }


    private void showWeeklyAvailabilityDialog() {
        if (staffInfo == null) {
            JOptionPane.showMessageDialog(this, "No doctor assignment found.");
            return;
        }

        DefaultListModel<String> model = new DefaultListModel<>();

        String query = "SELECT day_of_week, start_time, end_time, is_available, notes "
                + "FROM doctor_availability "
                + "WHERE doctor_username = ? "
                + "ORDER BY FIELD(day_of_week, 'Monday','Tuesday','Wednesday','Thursday','Friday','Saturday','Sunday')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, staffInfo.assignedDoctorUsername);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String item = "<html><b>" + safe(rs.getString("day_of_week")) + "</b>"
                        + "<br>Time: " + formatDisplayTime(rs.getString("start_time"))
                        + " - " + formatDisplayTime(rs.getString("end_time"))
                        + "<br>Status: " + (rs.getInt("is_available") == 1 ? "Available" : "Not Available")
                        + "<br>Notes: " + safe(rs.getString("notes"))
                        + "<br><br></html>";
                model.addElement(item);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading weekly availability: " + e.getMessage());
            return;
        }

        if (model.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No weekly availability has been set by the doctor yet.",
                    "Weekly Availability",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JList<String> list = new JList<>(model);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(620, 420));

        JOptionPane.showMessageDialog(this, scroll, "Doctor Weekly Availability", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showUnavailableDatesDialog() {
        if (staffInfo == null) {
            JOptionPane.showMessageDialog(this, "No doctor assignment found.");
            return;
        }

        DefaultListModel<String> model = new DefaultListModel<>();

        String query = "SELECT unavailable_date, unavailable_time_start, unavailable_time_end, reason "
                + "FROM doctor_unavailability "
                + "WHERE doctor_username = ? "
                + "AND status = 'active' "
                + "ORDER BY unavailable_date ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, staffInfo.assignedDoctorUsername);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String date = rs.getString("unavailable_date");
                String item = "<html><b>" + formatDateWithDay(date) + "</b>"
                        + "<br>Time: " + formatDisplayTime(rs.getString("unavailable_time_start"))
                        + " - " + formatDisplayTime(rs.getString("unavailable_time_end"))
                        + "<br>Reason: " + safe(rs.getString("reason"))
                        + "<br><br></html>";
                model.addElement(item);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading unavailable dates: " + e.getMessage());
            return;
        }

        if (model.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No active unavailable dates have been set by the doctor.",
                    "Unavailable Dates",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JList<String> list = new JList<>(model);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(620, 420));

        JOptionPane.showMessageDialog(this, scroll, "Doctor Unavailable Dates", JOptionPane.INFORMATION_MESSAGE);
    }

    private String getAvailabilitySummaryForDate(String dateValue) {
        if (staffInfo == null || dateValue == null || dateValue.trim().isEmpty()) {
            return "Availability: N/A";
        }

        StringBuilder sb = new StringBuilder();
        String dayName = getDayNameFromDate(dateValue);

        sb.append("Weekly Availability for ").append(dayName).append(":\n");

        String availabilityQuery = "SELECT start_time, end_time, is_available, notes "
                + "FROM doctor_availability "
                + "WHERE doctor_username = ? AND day_of_week = ? "
                + "LIMIT 1";

        String unavailableQuery = "SELECT unavailable_time_start, unavailable_time_end, reason "
                + "FROM doctor_unavailability "
                + "WHERE doctor_username = ? AND unavailable_date = ? AND status = 'active' "
                + "ORDER BY unavailable_time_start ASC";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement pst = conn.prepareStatement(availabilityQuery)) {
                pst.setString(1, staffInfo.assignedDoctorUsername);
                pst.setString(2, dayName);
                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    sb.append("- ")
                            .append(rs.getInt("is_available") == 1 ? "Available" : "Not Available")
                            .append(" from ")
                            .append(formatDisplayTime(rs.getString("start_time")))
                            .append(" to ")
                            .append(formatDisplayTime(rs.getString("end_time")))
                            .append("\n");
                    String notes = rs.getString("notes");
                    if (notes != null && !notes.trim().isEmpty()) {
                        sb.append("  Notes: ").append(notes).append("\n");
                    }
                } else {
                    sb.append("- No weekly availability set for this day.\n");
                }
            }

            sb.append("\nUnavailable Records for ").append(formatDateWithDay(dateValue)).append(":\n");

            try (PreparedStatement pst = conn.prepareStatement(unavailableQuery)) {
                pst.setString(1, staffInfo.assignedDoctorUsername);
                pst.setString(2, dateValue);
                ResultSet rs = pst.executeQuery();

                boolean hasUnavailable = false;
                while (rs.next()) {
                    hasUnavailable = true;
                    sb.append("- ")
                            .append(formatDisplayTime(rs.getString("unavailable_time_start")))
                            .append(" to ")
                            .append(formatDisplayTime(rs.getString("unavailable_time_end")))
                            .append(" | Reason: ")
                            .append(safe(rs.getString("reason")))
                            .append("\n");
                }

                if (!hasUnavailable) {
                    sb.append("- No unavailable record for this date.\n");
                }
            }

        } catch (SQLException e) {
            return "Availability error: " + e.getMessage();
        }

        return sb.toString();
    }

    private String getScheduleWarningForDateTime(String dateValue, String timeValue) {
        if (staffInfo == null || dateValue == null || dateValue.trim().isEmpty()) {
            return "";
        }

        StringBuilder warning = new StringBuilder();
        String dayName = getDayNameFromDate(dateValue);
        java.time.LocalTime selectedTime = parseTimeValue(timeValue);

        String availabilityQuery = "SELECT start_time, end_time, is_available "
                + "FROM doctor_availability "
                + "WHERE doctor_username = ? AND day_of_week = ? "
                + "LIMIT 1";

        String unavailableQuery = "SELECT unavailable_time_start, unavailable_time_end, reason "
                + "FROM doctor_unavailability "
                + "WHERE doctor_username = ? AND unavailable_date = ? AND status = 'active'";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement pst = conn.prepareStatement(availabilityQuery)) {
                pst.setString(1, staffInfo.assignedDoctorUsername);
                pst.setString(2, dayName);
                ResultSet rs = pst.executeQuery();

                if (!rs.next()) {
                    warning.append("No weekly availability has been set for ").append(dayName).append(".\n");
                } else {
                    int isAvailable = rs.getInt("is_available");
                    java.time.LocalTime start = parseTimeValue(rs.getString("start_time"));
                    java.time.LocalTime end = parseTimeValue(rs.getString("end_time"));

                    if (isAvailable != 1) {
                        warning.append("Doctor is marked not available on ").append(dayName).append(".\n");
                    }

                    if (selectedTime != null && start != null && end != null
                            && (selectedTime.isBefore(start) || selectedTime.isAfter(end))) {
                        warning.append("Selected time ").append(formatDisplayTime(timeValue))
                                .append(" is outside the doctor's weekly availability: ")
                                .append(formatDisplayTime(rs.getString("start_time")))
                                .append(" - ")
                                .append(formatDisplayTime(rs.getString("end_time")))
                                .append(".\n");
                    }
                }
            }

            try (PreparedStatement pst = conn.prepareStatement(unavailableQuery)) {
                pst.setString(1, staffInfo.assignedDoctorUsername);
                pst.setString(2, dateValue);
                ResultSet rs = pst.executeQuery();

                while (rs.next()) {
                    java.time.LocalTime unavailableStart = parseTimeValue(rs.getString("unavailable_time_start"));
                    java.time.LocalTime unavailableEnd = parseTimeValue(rs.getString("unavailable_time_end"));

                    if (selectedTime == null || unavailableStart == null || unavailableEnd == null
                            || (!selectedTime.isBefore(unavailableStart) && !selectedTime.isAfter(unavailableEnd))) {
                        warning.append("Doctor has an unavailable record on ")
                                .append(formatDateWithDay(dateValue))
                                .append(" from ")
                                .append(formatDisplayTime(rs.getString("unavailable_time_start")))
                                .append(" to ")
                                .append(formatDisplayTime(rs.getString("unavailable_time_end")))
                                .append(". Reason: ")
                                .append(safe(rs.getString("reason")))
                                .append("\n");
                    }
                }
            }

        } catch (SQLException e) {
            warning.append("Unable to validate doctor schedule: ").append(e.getMessage());
        }

        return warning.toString();
    }

    private String getDayNameFromDate(String dateValue) {
        try {
            java.time.LocalDate date = java.time.LocalDate.parse(dateValue.trim());
            return date.format(java.time.format.DateTimeFormatter.ofPattern("EEEE"));
        } catch (Exception e) {
            return "";
        }
    }

    private java.time.LocalTime parseTimeValue(String timeValue) {
        if (timeValue == null || timeValue.trim().isEmpty()) {
            return null;
        }

        String cleaned = timeValue.trim().toUpperCase();

        try {
            if (cleaned.contains("AM") || cleaned.contains("PM")) {
                return java.time.LocalTime.parse(cleaned, java.time.format.DateTimeFormatter.ofPattern("hh:mm a"));
            }

            if (cleaned.length() >= 5) {
                cleaned = cleaned.substring(0, 5);
            }
            return java.time.LocalTime.parse(cleaned);

        } catch (Exception e) {
            return null;
        }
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
        noData.setBounds(45, 130, 760, 40);
        contentPanel.add(noData);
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

    private Color getStatusColor(String status) {
        if (status == null) {
            return new Color(100, 100, 100);
        }

        switch (status.toLowerCase()) {
            case "paid":
            case "approved":
            case "active":
            case "for_doctor_review":
                return new Color(22, 163, 74);

            case "pending_confirmation":
            case "pending_doctor_staff":
            case "pay_on_site":
            case "pending":
                return new Color(217, 119, 6);

            case "returned_to_general_staff":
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

    private static class DoctorStaffInfo {
        String username;
        String fullName;
        String clinicUsername;
        String clinicName;
        String assignedDoctorUsername;
        String assignedDoctorName;

        DoctorStaffInfo(
                String username,
                String fullName,
                String clinicUsername,
                String clinicName,
                String assignedDoctorUsername,
                String assignedDoctorName
        ) {
            this.username = username;
            this.fullName = fullName;
            this.clinicUsername = clinicUsername;
            this.clinicName = clinicName;
            this.assignedDoctorUsername = assignedDoctorUsername;
            this.assignedDoctorName = assignedDoctorName;
        }
    }

    @Override
    protected void showInfo() {
        String message = "<html><body style='width:430px;'>"
                + "<center><h3>Doctor Staff Dashboard Guide</h3></center>"
                + "<b>This dashboard is used by doctor staff to screen appointments before doctor review.</b><br><br>"
                + "<b>Doctor Staff Responsibilities:</b>"
                + "<ul>"
                + "<li>Confirm online payment reference.</li>"
                + "<li>Check doctor load and appointment limit.</li>"
                + "<li>View doctor schedule and reschedule when needed.</li>"
                + "<li>Forward appointment to doctor.</li>"
                + "<li>Return request to general staff if there is an issue.</li>"
                + "</ul>"
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Doctor Staff Features", JOptionPane.INFORMATION_MESSAGE);
    }
}
