/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.doctor;

import java.awt.*;
import java.net.URI;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import medflow.components.DashboardFrame;
import medflow.components.UITheme;
import medflow.components.DateChooserPanel;
import medflow.components.CreateDoctorStaffAccountDialog;
import medflow.database.DBConnection;
import medflow.services.NotificationService;
import medflow.session.AppSession;
import medflow.components.UniversalNotificationDialog;
import medflow.components.UniversalEditProfileDialog;
import medflow.components.UniversalHelpDialog;
import medflow.components.AppUIConfig;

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
        JButton btnDailyLoad = addSidebarButton("  Daily Load");
        JButton btnSchedule = addSidebarButton("  Schedule Management");
        JButton btnHistory = addSidebarButton("  History");
        JButton btnPrescriptions = addSidebarButton("  Prescriptions");
        JButton btnCreateDoctorStaff = addSidebarButton("  Create Doctor Staff");
        JButton btnEditProfile = addSidebarButton("  Edit Profile");
        JButton btnNotifications = addSidebarButton("  Notifications");
        JButton btnHelp = addSidebarButton("  Help");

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

        btnDailyLoad.addActionListener(e -> {
            setActiveSidebarButton(btnDailyLoad);
            setContentBackground(new Color(239, 246, 255));
            showDailyLoad();
        });

        btnSchedule.addActionListener(e -> {
            setActiveSidebarButton(btnSchedule);
            setContentBackground(new Color(245, 243, 255));
            showScheduleManagement();
        });

        btnHistory.addActionListener(e -> {
            setActiveSidebarButton(btnHistory);
            setContentBackground(new Color(248, 250, 252));
            showDoctorHistory();
        });

        btnPrescriptions.addActionListener(e -> {
            setActiveSidebarButton(btnPrescriptions);
            setContentBackground(new Color(245, 243, 255));
            showPrescriptionHistory();
        });

        btnCreateDoctorStaff.addActionListener(e -> {
            setActiveSidebarButton(btnCreateDoctorStaff);
            setContentBackground(new Color(245, 245, 245));
            CreateDoctorStaffAccountDialog.show(this);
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

        DoctorProfileInfo profile = getDoctorProfileInfo();

        JLabel homeBg = AppUIConfig.createBackgroundOrPlaceholder(
                AppUIConfig.DOCTOR_HOME_BG,
                950,
                660,
                "DOCTOR HOME BACKGROUND PLACEHOLDER",
                new Color(255, 247, 237),
                new Color(210, 175, 140)
        );
        homeBg.setBounds(0, 0, 950, 660);
        contentPanel.add(homeBg);

        JLabel banner = AppUIConfig.createImageOrPlaceholder(
                AppUIConfig.DOCTOR_HOME_BANNER,
                860,
                150,
                "DOCTOR HOME BANNER PLACEHOLDER"
        );
        banner.setBounds(40, 30, 860, 150);
        contentPanel.add(banner);

        JLabel title = new JLabel("Doctor Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(65, 55, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Review staff-forwarded requests, approve appointments, issue prescriptions, and close consultations.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(90, 90, 100));
        subtitle.setBounds(67, 100, 850, 30);
        contentPanel.add(subtitle);

        String doctorText = profile == null
                ? "Doctor profile not found. Please contact your clinic administrator."
                : profile.fullName + " | " + profile.specialty + " | Daily Limit: " + profile.maxAppointmentsPerDay;

        JLabel profileLabel = new JLabel(doctorText);
        profileLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        profileLabel.setForeground(darkColor);
        profileLabel.setBounds(67, 132, 850, 30);
        contentPanel.add(profileLabel);

        JPanel card1 = createHomeActionCard(
                40,
                215,
                "Pending Requests",
                "Approve or reject appointment requests screened by doctor staff.",
                "Review",
                AppUIConfig.ICON_DOCTOR_PENDING
        );
        JButton c1Btn = (JButton) card1.getClientProperty("actionButton");
        c1Btn.addActionListener(e -> showPendingAppointments());
        contentPanel.add(card1);

        JPanel card2 = createHomeActionCard(
                330,
                215,
                "Approved",
                "Manage active appointments, video calls, prescriptions, and follow-ups.",
                "Open",
                AppUIConfig.ICON_DOCTOR_APPROVED
        );
        JButton c2Btn = (JButton) card2.getClientProperty("actionButton");
        c2Btn.addActionListener(e -> showApprovedAppointments());
        contentPanel.add(card2);

        JPanel card3 = createHomeActionCard(
                620,
                215,
                "Daily Load",
                "Check appointment count against your daily appointment limit.",
                "View",
                AppUIConfig.ICON_DOCTOR_DAILY_LOAD
        );
        JButton c3Btn = (JButton) card3.getClientProperty("actionButton");
        c3Btn.addActionListener(e -> showDailyLoad());
        contentPanel.add(card3);

        JPanel card4 = createHomeActionCard(
                40,
                430,
                "Schedule",
                "Set available weekdays and unavailable dates for screening.",
                "Manage",
                AppUIConfig.ICON_DOCTOR_SCHEDULE
        );
        JButton c4Btn = (JButton) card4.getClientProperty("actionButton");
        c4Btn.addActionListener(e -> showScheduleManagement());
        contentPanel.add(card4);

        JPanel card5 = createHomeActionCard(
                330,
                430,
                "Prescriptions",
                "View RX records you issued to patients.",
                "View RX",
                AppUIConfig.ICON_DOCTOR_PRESCRIPTION
        );
        JButton c5Btn = (JButton) card5.getClientProperty("actionButton");
        c5Btn.addActionListener(e -> showPrescriptionHistory());
        contentPanel.add(card5);

        JPanel card6 = createHomeActionCard(
                620,
                430,
                "History",
                "View completed, rejected, and cancelled appointment records.",
                "Open",
                AppUIConfig.ICON_DOCTOR_HISTORY
        );
        JButton c6Btn = (JButton) card6.getClientProperty("actionButton");
        c6Btn.addActionListener(e -> showDoctorHistory());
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



    private void addDoctorInnerPageBackground(String imagePath, String placeholderText) {
        JLabel bg = AppUIConfig.createBackgroundOrPlaceholder(
                imagePath,
                950,
                660,
                placeholderText,
                new Color(255, 247, 237),
                new Color(210, 175, 140)
        );

        bg.setBounds(0, 0, 950, 660);
        contentPanel.add(bg);
    }

    private void showPendingAppointments() {
        clearContent();

        
        addDoctorInnerPageBackground(AppUIConfig.DOCTOR_PENDING_BG, "DOCTOR PENDING APPOINTMENTS BACKGROUND PLACEHOLDER");
JLabel title = new JLabel("Pending Appointments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Appointment requests screened by doctor staff and waiting for your final decision.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 820, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT * FROM appointments "
                + "WHERE assigned_doctor_username = ? "
                + "AND appointment_status = 'FOR_DOCTOR_REVIEW' "
                + "ORDER BY created_at ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                cardsPanel.add(createAppointmentCard(mapAppointment(rs), true));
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

        
        addDoctorInnerPageBackground(AppUIConfig.DOCTOR_APPROVED_BG, "DOCTOR APPROVED APPOINTMENTS BACKGROUND PLACEHOLDER");
JLabel title = new JLabel("Approved Appointments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Manage active appointments assigned to you.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 820, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT * FROM appointments "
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
                cardsPanel.add(createAppointmentCard(mapAppointment(rs), false));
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

    private JPanel createAppointmentCard(AppointmentData data, boolean pendingMode) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(430, pendingMode ? 455 : 625));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblId = new JLabel("Appointment ID: " + data.appointmentId);
        lblId.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblId.setForeground(darkColor);
        lblId.setBounds(20, 12, 360, 28);
        card.add(lblId);

        JLabel lblPatient = new JLabel("Patient: " + safe(data.displayPatientName()));
        lblPatient.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPatient.setBounds(20, 45, 390, 22);
        card.add(lblPatient);

        JLabel lblClinic = new JLabel("Clinic: " + safe(data.clinicName));
        lblClinic.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblClinic.setBounds(20, 70, 390, 22);
        card.add(lblClinic);

        JLabel lblType = new JLabel("Type / Mode: " + safe(data.appointmentType) + " | " + safe(data.consultationMode));
        lblType.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblType.setBounds(20, 95, 390, 22);
        card.add(lblType);

        JLabel lblSchedule = new JLabel("Schedule: " + safe(data.appointmentDate) + " at " + safe(data.appointmentTime));
        lblSchedule.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSchedule.setBounds(20, 120, 390, 22);
        card.add(lblSchedule);

        JLabel lblStatus = new JLabel("Status: " + safe(data.appointmentStatus));
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatus.setForeground(getStatusColor(data.appointmentStatus));
        lblStatus.setBounds(20, 145, 390, 22);
        card.add(lblStatus);

        JLabel lblPayment = new JLabel("Payment: " + safe(data.paymentStatus) + " | " + safe(data.paymentMethod));
        lblPayment.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPayment.setForeground(getStatusColor(data.paymentStatus));
        lblPayment.setBounds(20, 170, 390, 22);
        card.add(lblPayment);

        JLabel lblFee = new JLabel("Fee: PHP " + String.format("%.2f", data.appointmentFee));
        lblFee.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblFee.setBounds(20, 195, 390, 22);
        card.add(lblFee);

        JTextArea txtReason = new JTextArea("Reason: " + safe(data.reasonForVisit));
        txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        txtReason.setEditable(false);
        txtReason.setBackground(Color.WHITE);
        txtReason.setBounds(20, 225, 390, 55);
        card.add(txtReason);

        JButton btnDetails = createPrimaryButton("Details", 20, 295, 185, 32);
        btnDetails.addActionListener(e -> showAppointmentDetails(data));
        card.add(btnDetails);

        if (pendingMode) {
            JButton btnApprove = createPrimaryButton("Approve", 215, 295, 195, 32);
            btnApprove.addActionListener(e -> approveAppointment(data));
            card.add(btnApprove);

            JButton btnReject = createWarningButton("Reject", 20, 335, 390, 36);
            btnReject.addActionListener(e -> rejectAppointment(data));
            card.add(btnReject);
        } else {
            JButton btnResched = createPrimaryButton("Reschedule", 215, 295, 195, 32);
            btnResched.addActionListener(e -> openDoctorRescheduleDialog(data));
            card.add(btnResched);

            JButton btnVideo = createPrimaryButton("Open Video Call", 20, 335, 390, 36);
            btnVideo.addActionListener(e -> openVideoConsultation(data.appointmentId));
            card.add(btnVideo);

            JButton btnPrescription = createPrimaryButton("Send Prescription", 20, 380, 390, 36);
            btnPrescription.addActionListener(e -> openPrescriptionDialog(data));
            card.add(btnPrescription);

            JButton btnFollowUp = createPrimaryButton("Create Follow-up", 20, 425, 390, 36);
            btnFollowUp.addActionListener(e -> openFollowUpDialog(data));
            card.add(btnFollowUp);

            JButton btnDone = createPrimaryButton("Mark as Done", 20, 470, 185, 36);
            btnDone.addActionListener(e -> markAppointmentDone(data));
            card.add(btnDone);

            JButton btnCancel = createDangerButton("Cancel", 215, 470, 195, 36);
            btnCancel.addActionListener(e -> cancelAppointment(data));
            card.add(btnCancel);
        }

        return card;
    }

    private void approveAppointment(AppointmentData data) {
        if (data.isOnlinePayment() && !"PAID".equalsIgnoreCase(data.paymentStatus)) {
            int paymentConfirm = JOptionPane.showConfirmDialog(
                    this,
                    "Please confirm that you received the patient's GCash payment.\n\n"
                            + "GCash Number: " + safe(data.payeeGcashNumber) + "\n"
                            + "GCash Reference No.: " + safe(data.onlinePaymentReference) + "\n"
                            + "Amount: PHP " + String.format("%.2f", data.appointmentFee) + "\n\n"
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

        int maxLimit = getDoctorMaxLimit();
        int approvedCount = getApprovedAppointmentCountForDate(data.appointmentDate, data.appointmentId);

        if (approvedCount >= maxLimit) {
            int extraConfirm = JOptionPane.showConfirmDialog(
                    this,
                    "This date has already reached your configured daily limit.\n\n"
                            + "Date: " + safe(data.appointmentDate) + "\n"
                            + "Approved appointments: " + approvedCount + " / " + maxLimit + "\n\n"
                            + "Do you still want to accept this patient as an extra appointment?",
                    "Accept Extra Patient?",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (extraConfirm != JOptionPane.YES_OPTION) {
                return;
            }
        }

        String update = "UPDATE appointments SET "
                + "appointment_status = 'APPROVED', "
                + "doctor_staff_status = 'APPROVED_BY_DOCTOR', "
                + "payment_status = CASE WHEN payment_method = 'Online Payment' THEN 'PAID' ELSE payment_status END "
                + "WHERE id = ? AND assigned_doctor_username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pst = conn.prepareStatement(update)) {
                pst.setInt(1, data.appointmentId);
                pst.setString(2, AppSession.loggedInUsername);
                pst.executeUpdate();

                if (data.isOnlinePayment()) {
                    data.paymentStatus = "PAID";
                    createAppointmentReceiptIfMissing(conn, data, "GCash Online Payment");
                }

                int approvedAfterThis = getApprovedAppointmentCountForDate(conn, data.appointmentDate, 0);
                boolean limitReached = approvedAfterThis > getDoctorMaxLimit(conn);
                upsertDoctorDailyLimitLog(conn, data.appointmentDate, getDoctorMaxLimit(conn), approvedAfterThis, limitReached);

                NotificationService.send(
                        conn,
                        data.patientUsername,
                        AppSession.loggedInUsername,
                        "Doctor",
                        "APPOINTMENT_APPROVED",
                        data.appointmentId,
                        "Appointment Approved",
                        "Your appointment has been approved by your doctor."
                                + (data.isOnlinePayment() ? "\n\nYour online payment has also been confirmed." : "")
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

    private void rejectAppointment(AppointmentData data) {
        JTextArea txtMessage = new JTextArea();
        txtMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtMessage.setLineWrap(true);
        txtMessage.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(txtMessage);
        scroll.setPreferredSize(new Dimension(420, 120));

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

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try {
                insertAppointmentHistory(conn, data, "REJECTED_BY_DOCTOR", message, "No refund after confirmed processing, subject to clinic policy.");
                deleteAppointment(conn, data.appointmentId);

                NotificationService.send(
                        conn,
                        data.patientUsername,
                        AppSession.loggedInUsername,
                        "Doctor",
                        "APPOINTMENT_REJECTED",
                        data.appointmentId,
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

    private void openDoctorRescheduleDialog(AppointmentData data) {
        JDialog dialog = new JDialog(this, "Doctor Reschedule Appointment", true);
        dialog.setSize(580, 440);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);

        JLabel title = new JLabel("Reschedule Appointment");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setBounds(30, 25, 400, 35);
        dialog.add(title);

        JLabel lblDate = createSmallLabel("New Date", 30, 80);
        dialog.add(lblDate);

        DateChooserPanel dateChooser = new DateChooserPanel();
        dateChooser.setBounds(30, 105, 320, 45);
        dialog.add(dateChooser);

        JLabel lblTime = createSmallLabel("New Time", 370, 80);
        dialog.add(lblTime);

        Choice timeChoice = createTimeChoice();
        timeChoice.setBounds(370, 113, 150, 32);
        dialog.add(timeChoice);

        JLabel lblMessage = new JLabel("Message to Patient");
        lblMessage.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMessage.setBounds(30, 165, 250, 25);
        dialog.add(lblMessage);

        JTextArea txtMessage = new JTextArea();
        txtMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtMessage.setLineWrap(true);
        txtMessage.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(txtMessage);
        scroll.setBounds(30, 195, 500, 90);
        dialog.add(scroll);

        JButton btnSubmit = createPrimaryButton("Reschedule", 30, 315, 180, 38);
        btnSubmit.addActionListener(e -> {
            String selectedDate = dateChooser.getSelectedDate();
            String selectedTime = timeChoice.getSelectedItem();
            String message = txtMessage.getText().trim();

            if (selectedDate == null || selectedDate.trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please choose a new date.");
                return;
            }

            if (message.isEmpty()) {
                message = "Your appointment has been rescheduled by your doctor.";
            }

            rescheduleAppointment(data, selectedDate, selectedTime, message);
            dialog.dispose();
        });
        dialog.add(btnSubmit);

        JButton btnCancel = createSecondaryButton("Cancel", 230, 315, 140, 38);
        btnCancel.addActionListener(e -> dialog.dispose());
        dialog.add(btnCancel);

        dialog.setVisible(true);
    }

    private void rescheduleAppointment(AppointmentData data, String newDate, String newTime, String message) {
        String update = "UPDATE appointments SET appointment_date = ?, appointment_time = ? "
                + "WHERE id = ? AND assigned_doctor_username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pst = conn.prepareStatement(update)) {
                pst.setString(1, newDate);
                pst.setString(2, newTime);
                pst.setInt(3, data.appointmentId);
                pst.setString(4, AppSession.loggedInUsername);
                pst.executeUpdate();

                NotificationService.send(
                        conn,
                        data.patientUsername,
                        AppSession.loggedInUsername,
                        "Doctor",
                        "APPOINTMENT_RESCHEDULED_BY_DOCTOR",
                        data.appointmentId,
                        "Appointment Rescheduled",
                        message + "\n\nNew Schedule: " + newDate + " at " + newTime
                );

                conn.commit();

                JOptionPane.showMessageDialog(this, "Appointment rescheduled successfully.");
                showApprovedAppointments();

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

    private void openPrescriptionDialog(AppointmentData data) {
        JDialog dialog = new JDialog(this, "Send Prescription", true);
        dialog.setSize(680, 660);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);

        JLabel title = new JLabel("Medical Prescription / RX");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setBounds(30, 25, 500, 35);
        dialog.add(title);

        JLabel patientLabel = new JLabel("Patient: " + safe(data.displayPatientName()));
        patientLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        patientLabel.setBounds(32, 65, 560, 25);
        dialog.add(patientLabel);

        JLabel lblDiagnosis = createSmallLabel("Diagnosis", 30, 105);
        dialog.add(lblDiagnosis);

        JTextArea txtDiagnosis = new JTextArea();
        txtDiagnosis.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtDiagnosis.setLineWrap(true);
        txtDiagnosis.setWrapStyleWord(true);

        JScrollPane diagnosisScroll = new JScrollPane(txtDiagnosis);
        diagnosisScroll.setBounds(30, 130, 590, 75);
        dialog.add(diagnosisScroll);

        JLabel lblPrescription = createSmallLabel("Rx / Medicine Details", 30, 220);
        dialog.add(lblPrescription);

        JTextArea txtPrescription = new JTextArea();
        txtPrescription.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPrescription.setLineWrap(true);
        txtPrescription.setWrapStyleWord(true);

        JScrollPane prescriptionScroll = new JScrollPane(txtPrescription);
        prescriptionScroll.setBounds(30, 245, 590, 110);
        dialog.add(prescriptionScroll);

        JLabel lblDosage = createSmallLabel("Dosage Instructions", 30, 370);
        dialog.add(lblDosage);

        JTextArea txtDosage = new JTextArea();
        txtDosage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtDosage.setLineWrap(true);
        txtDosage.setWrapStyleWord(true);

        JScrollPane dosageScroll = new JScrollPane(txtDosage);
        dosageScroll.setBounds(30, 395, 590, 70);
        dialog.add(dosageScroll);

        JLabel lblNotes = createSmallLabel("Additional Notes", 30, 480);
        dialog.add(lblNotes);

        JTextField txtNotes = createSmallTextField(30, 505, 590);
        dialog.add(txtNotes);

        JButton btnSend = createPrimaryButton("Send Prescription", 30, 555, 210, 38);
        btnSend.addActionListener(e -> {
            sendPrescription(
                    data,
                    txtDiagnosis.getText().trim(),
                    txtPrescription.getText().trim(),
                    txtDosage.getText().trim(),
                    txtNotes.getText().trim()
            );
            dialog.dispose();
        });
        dialog.add(btnSend);

        JButton btnCancel = createSecondaryButton("Cancel", 260, 555, 130, 38);
        btnCancel.addActionListener(e -> dialog.dispose());
        dialog.add(btnCancel);

        dialog.setVisible(true);
    }

    private void sendPrescription(AppointmentData data, String diagnosis, String prescriptionDetails,
                                  String dosageInstructions, String additionalNotes) {
        if (prescriptionDetails == null || prescriptionDetails.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the medicine or prescription details.");
            return;
        }

        if (diagnosis == null || diagnosis.trim().isEmpty()) {
            diagnosis = "N/A";
        }

        if (dosageInstructions == null || dosageInstructions.trim().isEmpty()) {
            dosageInstructions = "Follow doctor's advice.";
        }

        if (additionalNotes == null || additionalNotes.trim().isEmpty()) {
            additionalNotes = "N/A";
        }

        String rxNumber = "RX-" + data.appointmentId + "-" + System.currentTimeMillis();

        String query = "INSERT INTO medical_prescriptions "
                + "(rx_number, appointment_id, patient_username, patient_full_name, doctor_username, doctor_name, "
                + "clinic_username, clinic_name, diagnosis, prescription_details, dosage_instructions, additional_notes, prescription_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'ISSUED')";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pst = conn.prepareStatement(query)) {
                pst.setString(1, rxNumber);
                pst.setInt(2, data.appointmentId);
                pst.setString(3, data.patientUsername);
                pst.setString(4, data.displayPatientName());
                pst.setString(5, AppSession.loggedInUsername);
                pst.setString(6, data.doctorName);
                pst.setString(7, data.clinicUsername);
                pst.setString(8, data.clinicName);
                pst.setString(9, diagnosis);
                pst.setString(10, prescriptionDetails);
                pst.setString(11, dosageInstructions);
                pst.setString(12, additionalNotes);
                pst.executeUpdate();

                NotificationService.send(
                        conn,
                        data.patientUsername,
                        AppSession.loggedInUsername,
                        "Doctor",
                        "MEDICAL_PRESCRIPTION",
                        data.appointmentId,
                        "New Medical Prescription",
                        "Your doctor has sent a prescription.\n\n"
                                + "RX Number: " + rxNumber + "\n"
                                + "Doctor: " + data.doctorName + "\n"
                                + "Clinic: " + data.clinicName
                );

                conn.commit();

                JOptionPane.showMessageDialog(this, "Prescription sent successfully.\nRX Number: " + rxNumber);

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

    private void openFollowUpDialog(AppointmentData data) {
        JDialog dialog = new JDialog(this, "Create Follow-up Appointment", true);
        dialog.setSize(600, 440);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);

        JLabel title = new JLabel("Create Follow-up Appointment");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setBounds(30, 25, 500, 35);
        dialog.add(title);

        JLabel lblDate = createSmallLabel("Follow-up Date", 30, 80);
        dialog.add(lblDate);

        DateChooserPanel dateChooser = new DateChooserPanel();
        dateChooser.setBounds(30, 105, 320, 45);
        dialog.add(dateChooser);

        JLabel lblTime = createSmallLabel("Follow-up Time", 370, 80);
        dialog.add(lblTime);

        Choice timeChoice = createTimeChoice();
        timeChoice.setBounds(370, 113, 160, 32);
        dialog.add(timeChoice);

        JLabel lblInstructions = new JLabel("Instructions");
        lblInstructions.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblInstructions.setBounds(30, 165, 250, 25);
        dialog.add(lblInstructions);

        JTextArea txtInstructions = new JTextArea();
        txtInstructions.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtInstructions.setLineWrap(true);
        txtInstructions.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(txtInstructions);
        scroll.setBounds(30, 195, 500, 90);
        dialog.add(scroll);

        JButton btnSubmit = createPrimaryButton("Create Follow-up", 30, 315, 190, 38);
        btnSubmit.addActionListener(e -> {
            String selectedDate = dateChooser.getSelectedDate();
            String selectedTime = timeChoice.getSelectedItem();
            String instructions = txtInstructions.getText().trim();

            if (selectedDate == null || selectedDate.trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please choose a follow-up date.");
                return;
            }

            if (instructions.isEmpty()) {
                instructions = "Please attend the scheduled follow-up consultation.";
            }

            createFollowUpAppointment(data, selectedDate, selectedTime, instructions);
            dialog.dispose();
        });
        dialog.add(btnSubmit);

        JButton btnCancel = createSecondaryButton("Cancel", 240, 315, 140, 38);
        btnCancel.addActionListener(e -> dialog.dispose());
        dialog.add(btnCancel);

        dialog.setVisible(true);
    }

    private void createFollowUpAppointment(AppointmentData data, String followUpDate, String followUpTime, String instructions) {
        String insert = "INSERT INTO follow_up_appointments "
                + "(original_appointment_id, patient_username, patient_name, doctor_username, doctor_name, "
                + "clinic_username, clinic_name, follow_up_date, follow_up_time, instructions, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'SCHEDULED')";

        String update = "UPDATE appointments SET has_follow_up = 1 WHERE id = ? AND assigned_doctor_username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstInsert = conn.prepareStatement(insert);
                 PreparedStatement pstUpdate = conn.prepareStatement(update)) {

                pstInsert.setInt(1, data.appointmentId);
                pstInsert.setString(2, data.patientUsername);
                pstInsert.setString(3, data.displayPatientName());
                pstInsert.setString(4, AppSession.loggedInUsername);
                pstInsert.setString(5, data.doctorName);
                pstInsert.setString(6, data.clinicUsername);
                pstInsert.setString(7, data.clinicName);
                pstInsert.setString(8, followUpDate);
                pstInsert.setString(9, followUpTime);
                pstInsert.setString(10, instructions);
                pstInsert.executeUpdate();

                pstUpdate.setInt(1, data.appointmentId);
                pstUpdate.setString(2, AppSession.loggedInUsername);
                pstUpdate.executeUpdate();

                NotificationService.send(
                        conn,
                        data.patientUsername,
                        AppSession.loggedInUsername,
                        "Doctor",
                        "FOLLOW_UP_CREATED",
                        data.appointmentId,
                        "Follow-up Appointment Scheduled",
                        "Your doctor scheduled a follow-up consultation.\n\n"
                                + "Date: " + followUpDate + "\n"
                                + "Time: " + followUpTime + "\n\n"
                                + "Instructions: " + instructions
                );

                conn.commit();

                JOptionPane.showMessageDialog(this, "Follow-up appointment created successfully.");
                showApprovedAppointments();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error creating follow-up: " + e.getMessage());
        }
    }

    private void markAppointmentDone(AppointmentData data) {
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
                createAppointmentReceiptIfMissing(conn, data,
                        data.isOnlinePayment() ? "GCash Online Payment" : "Face-to-Face Payment");
                insertAppointmentHistory(conn, data, "DONE", message, "No refund after completed consultation.");
                deleteAppointment(conn, data.appointmentId);

                NotificationService.send(
                        conn,
                        data.patientUsername,
                        AppSession.loggedInUsername,
                        "Doctor",
                        "APPOINTMENT_DONE",
                        data.appointmentId,
                        "Appointment Completed",
                        message + "\n\nReceipt No.: " + data.receiptNumber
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

    private void cancelAppointment(AppointmentData data) {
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
                insertAppointmentHistory(conn, data, "CANCELLED_BY_DOCTOR", message, "No refund after confirmed processing, subject to clinic policy.");
                deleteAppointment(conn, data.appointmentId);

                NotificationService.send(
                        conn,
                        data.patientUsername,
                        AppSession.loggedInUsername,
                        "Doctor",
                        "APPOINTMENT_CANCELLED_BY_DOCTOR",
                        data.appointmentId,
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

    private void createAppointmentReceiptIfMissing(Connection conn, AppointmentData data, String paymentMethod) throws SQLException {
        String checkByAppointment = "SELECT id, receipt_number FROM medical_receipts WHERE appointment_id = ? LIMIT 1";

        try (PreparedStatement pstCheck = conn.prepareStatement(checkByAppointment)) {
            pstCheck.setInt(1, data.appointmentId);
            ResultSet rs = pstCheck.executeQuery();

            if (rs.next()) {
                data.receiptNumber = rs.getString("receipt_number");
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

        String checkByReceipt = "SELECT id FROM medical_receipts WHERE receipt_number = ? LIMIT 1";

        try (PreparedStatement pstCheck = conn.prepareStatement(checkByReceipt)) {
            pstCheck.setString(1, receiptNumber);
            ResultSet rs = pstCheck.executeQuery();

            if (rs.next()) {
                String update = "UPDATE medical_receipts SET appointment_id = ?, payment_status = 'PAID', amount = ?, payment_method = ? "
                        + "WHERE receipt_number = ?";

                try (PreparedStatement pstUpdate = conn.prepareStatement(update)) {
                    pstUpdate.setInt(1, data.appointmentId);
                    pstUpdate.setDouble(2, data.appointmentFee);
                    pstUpdate.setString(3, paymentMethod);
                    pstUpdate.setString(4, receiptNumber);
                    pstUpdate.executeUpdate();
                }

                data.receiptNumber = receiptNumber;
                return;
            }
        }

        String insertReceipt = "INSERT INTO medical_receipts "
                + "(receipt_number, patient_username, doctor_username, clinic_username, clinic_name, "
                + "appointment_id, payment_type, amount, payment_status, payment_method) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'Appointment Consultation Fee', ?, 'PAID', ?)";

        try (PreparedStatement pst = conn.prepareStatement(insertReceipt)) {
            pst.setString(1, receiptNumber);
            pst.setString(2, data.patientUsername);
            pst.setString(3, data.doctorUsername);
            pst.setString(4, data.clinicUsername);
            pst.setString(5, data.clinicName);
            pst.setInt(6, data.appointmentId);
            pst.setDouble(7, data.appointmentFee);
            pst.setString(8, paymentMethod);
            pst.executeUpdate();
        }

        data.receiptNumber = receiptNumber;
    }

    private void insertAppointmentHistory(Connection conn, AppointmentData data, String finalStatus,
                                          String message, String noRefundNotice) throws SQLException {

        String query = "INSERT INTO appointment_history "
                + "(original_appointment_id, patient_username, doctor_username, doctor_name, "
                + "clinic_username, clinic_name, appointment_date, appointment_time, consultation_mode, "
                + "reason_for_visit, medical_history, final_status, final_message, receipt_number, amount_paid, no_refund_notice) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setInt(1, data.appointmentId);
            pst.setString(2, data.patientUsername);
            pst.setString(3, data.doctorUsername);
            pst.setString(4, data.doctorName);
            pst.setString(5, data.clinicUsername);
            pst.setString(6, data.clinicName);
            pst.setString(7, data.appointmentDate);
            pst.setString(8, data.appointmentTime);
            pst.setString(9, data.consultationMode);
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

    private void showDailyLoad() {
        clearContent();

        
        addDoctorInnerPageBackground(AppUIConfig.DOCTOR_DAILY_LOAD_BG, "DOCTOR DAILY LOAD BACKGROUND PLACEHOLDER");
JLabel title = new JLabel("Doctor Daily Load");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Shows how many active appointments are booked per date against your configured limit.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 850, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        int maxLimit = getDoctorMaxLimit();

        String query = "SELECT appointment_date, COUNT(*) AS appointment_count "
                + "FROM appointments "
                + "WHERE assigned_doctor_username = ? "
                + "AND appointment_status IN ('PENDING_DOCTOR_STAFF', 'FOR_DOCTOR_REVIEW', 'APPROVED') "
                + "GROUP BY appointment_date "
                + "ORDER BY appointment_date ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                String date = rs.getString("appointment_date");
                int count = rs.getInt("appointment_count");

                JPanel card = new JPanel(null);
                card.setPreferredSize(new Dimension(400, 150));
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));

                JLabel lblDate = new JLabel("Date: " + safe(date));
                lblDate.setFont(new Font("Segoe UI", Font.BOLD, 16));
                lblDate.setForeground(darkColor);
                lblDate.setBounds(20, 20, 350, 25);
                card.add(lblDate);

                JLabel lblCount = new JLabel("Appointments: " + count + " / " + maxLimit);
                lblCount.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                lblCount.setBounds(20, 55, 350, 25);
                card.add(lblCount);

                JLabel lblStatus = new JLabel(count >= maxLimit ? "Limit reached" : "Available slots remaining");
                lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 14));
                lblStatus.setForeground(count >= maxLimit ? new Color(153, 27, 27) : new Color(22, 163, 74));
                lblStatus.setBounds(20, 90, 350, 25);
                card.add(lblStatus);

                cardsPanel.add(card);
            }

            if (!hasData) {
                addNoDataLabel("No active appointment load found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading daily load: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showDoctorHistory() {
        clearContent();

        
        addDoctorInnerPageBackground(AppUIConfig.DOCTOR_HISTORY_BG, "DOCTOR HISTORY BACKGROUND PLACEHOLDER");
JLabel title = new JLabel("Appointment History");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT original_appointment_id, patient_username, clinic_name, appointment_date, appointment_time, "
                + "consultation_mode, final_status, final_message, receipt_number, amount_paid "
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
                card.setPreferredSize(new Dimension(400, 230));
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

                JLabel lblAmount = new JLabel("Amount: PHP " + String.format("%.2f", rs.getDouble("amount_paid")));
                lblAmount.setBounds(20, 145, 350, 22);
                card.add(lblAmount);

                JTextArea msg = new JTextArea("Message: " + safe(rs.getString("final_message")));
                msg.setLineWrap(true);
                msg.setWrapStyleWord(true);
                msg.setEditable(false);
                msg.setBackground(Color.WHITE);
                msg.setBounds(20, 170, 350, 45);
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

    private void showPrescriptionHistory() {
        clearContent();

        
        addDoctorInnerPageBackground(AppUIConfig.DOCTOR_PRESCRIPTIONS_BG, "DOCTOR PRESCRIPTIONS BACKGROUND PLACEHOLDER");
JLabel title = new JLabel("Prescription History");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT rx_number, appointment_id, patient_username, patient_full_name, clinic_name, "
                + "diagnosis, prescription_details, dosage_instructions, additional_notes, prescription_status, created_at "
                + "FROM medical_prescriptions "
                + "WHERE doctor_username = ? "
                + "ORDER BY created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;

                JPanel card = new JPanel(null);
                card.setPreferredSize(new Dimension(430, 310));
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));

                JLabel lblRx = new JLabel("RX: " + safe(rs.getString("rx_number")));
                lblRx.setFont(new Font("Segoe UI", Font.BOLD, 15));
                lblRx.setForeground(darkColor);
                lblRx.setBounds(20, 15, 380, 25);
                card.add(lblRx);

                JLabel lblPatient = new JLabel("Patient: " + safe(rs.getString("patient_full_name")));
                lblPatient.setBounds(20, 45, 380, 22);
                card.add(lblPatient);

                JLabel lblClinic = new JLabel("Clinic: " + safe(rs.getString("clinic_name")));
                lblClinic.setBounds(20, 70, 380, 22);
                card.add(lblClinic);

                JLabel lblDate = new JLabel("Issued: " + safe(rs.getString("created_at")));
                lblDate.setBounds(20, 95, 380, 22);
                card.add(lblDate);

                JTextArea details = new JTextArea(
                        "Diagnosis: " + safe(rs.getString("diagnosis")) + "\n\n"
                                + "Prescription: " + safe(rs.getString("prescription_details")) + "\n\n"
                                + "Dosage: " + safe(rs.getString("dosage_instructions")) + "\n\n"
                                + "Notes: " + safe(rs.getString("additional_notes"))
                );
                details.setLineWrap(true);
                details.setWrapStyleWord(true);
                details.setEditable(false);
                details.setBackground(Color.WHITE);
                details.setBounds(20, 125, 380, 165);
                card.add(details);

                cardsPanel.add(card);
            }

            if (!hasData) {
                addNoDataLabel("No prescriptions issued yet.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading prescriptions: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showAppointmentDetails(AppointmentData data) {
        String details = "<html><body style='width:500px;'>"
                + "<center><h2>Appointment #" + data.appointmentId + "</h2></center>"
                + "<b>Patient Account:</b> " + safe(data.patientUsername) + "<br>"
                + "<b>Patient / Beneficiary:</b> " + safe(data.displayPatientName()) + "<br>"
                + "<b>Clinic:</b> " + safe(data.clinicName) + "<br>"
                + "<b>Type:</b> " + safe(data.appointmentType) + "<br>"
                + "<b>Mode:</b> " + safe(data.consultationMode) + "<br>"
                + "<b>Schedule:</b> " + safe(data.appointmentDate) + " at " + safe(data.appointmentTime) + "<br><br>"
                + "<b>Status:</b> " + safe(data.appointmentStatus) + "<br>"
                + "<b>Payment:</b> " + safe(data.paymentStatus) + " | " + safe(data.paymentMethod) + "<br>"
                + "<b>GCash Ref:</b> " + safe(data.onlinePaymentReference) + "<br>"
                + "<b>Receipt:</b> " + safe(data.receiptNumber) + "<br>"
                + "<b>Fee:</b> PHP " + String.format("%.2f", data.appointmentFee) + "<br><br>"
                + "<b>Symptoms:</b><br>" + safe(data.selectedSymptoms) + "<br><br>"
                + "<b>Reason:</b><br>" + safe(data.reasonForVisit) + "<br><br>"
                + "<b>Medical History:</b><br>" + safe(data.medicalHistory)
                + "</body></html>";

        JOptionPane.showMessageDialog(this, details, "Appointment Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private AppointmentData getAppointmentData(int appointmentId) {
        String query = "SELECT * FROM appointments WHERE id = ? AND assigned_doctor_username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, appointmentId);
            pst.setString(2, AppSession.loggedInUsername);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return mapAppointment(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private AppointmentData mapAppointment(ResultSet rs) throws SQLException {
        AppointmentData data = new AppointmentData();

        data.appointmentId = rs.getInt("id");
        data.patientUsername = rs.getString("patient_username");
        data.fullName = rs.getString("full_name");
        data.sex = rs.getString("sex");
        data.contactNumber = rs.getString("contact_number");
        data.email = rs.getString("email");
        data.address = rs.getString("address");
        data.bookingFor = rs.getString("booking_for");
        data.beneficiaryName = rs.getString("beneficiary_name");
        data.beneficiarySex = rs.getString("beneficiary_sex");
        data.beneficiaryContactNumber = rs.getString("beneficiary_contact_number");
        data.beneficiaryEmail = rs.getString("beneficiary_email");
        data.clinicUsername = rs.getString("clinic_username");
        data.clinicName = rs.getString("clinic_name");
        data.doctorUsername = rs.getString("assigned_doctor_username");
        data.doctorName = rs.getString("assigned_doctor_name");
        data.appointmentType = rs.getString("appointment_type");
        data.consultationMode = rs.getString("consultation_mode");
        data.appointmentDate = rs.getString("appointment_date");
        data.appointmentTime = rs.getString("appointment_time");
        data.selectedSymptoms = rs.getString("selected_symptoms");
        data.reasonForVisit = rs.getString("reason_for_visit");
        data.medicalHistory = rs.getString("medical_history");
        data.appointmentStatus = rs.getString("appointment_status");
        data.doctorStaffStatus = rs.getString("doctor_staff_status");
        data.paymentStatus = rs.getString("payment_status");
        data.receiptNumber = rs.getString("receipt_number");
        data.paymentMethod = rs.getString("payment_method");
        data.appointmentFee = rs.getDouble("appointment_fee");
        data.onlinePaymentReference = rs.getString("online_payment_reference");
        data.payeeGcashNumber = rs.getString("payee_gcash_number");
        data.noRefundAgreed = rs.getInt("no_refund_agreed") == 1;
        data.hasFollowUp = rs.getInt("has_follow_up") == 1;

        return data;
    }

    private int getApprovedAppointmentCountForDate(String appointmentDate, int excludeAppointmentId) {
        String query = "SELECT COUNT(*) AS total FROM appointments "
                + "WHERE assigned_doctor_username = ? "
                + "AND appointment_date = ? "
                + "AND appointment_status = 'APPROVED' "
                + "AND id <> ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            pst.setString(2, appointmentDate);
            pst.setInt(3, excludeAppointmentId);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return rs.getInt("total");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    private int getApprovedAppointmentCountForDate(Connection conn, String appointmentDate, int excludeAppointmentId) throws SQLException {
        String query = "SELECT COUNT(*) AS total FROM appointments "
                + "WHERE assigned_doctor_username = ? "
                + "AND appointment_date = ? "
                + "AND appointment_status = 'APPROVED' "
                + "AND id <> ?";

        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, AppSession.loggedInUsername);
            pst.setString(2, appointmentDate);
            pst.setInt(3, excludeAppointmentId);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return rs.getInt("total");
            }
        }

        return 0;
    }

    private int getDoctorMaxLimit(Connection conn) throws SQLException {
        String query = "SELECT max_appointments_per_day FROM doctor_profiles WHERE username = ?";

        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                int limit = rs.getInt("max_appointments_per_day");
                return limit <= 0 ? 10 : limit;
            }
        }

        return 10;
    }

    private void upsertDoctorDailyLimitLog(
            Connection conn,
            String appointmentDate,
            int maxLimit,
            int currentCount,
            boolean limitReached
    ) throws SQLException {
        String check = "SELECT id FROM doctor_daily_limit_logs "
                + "WHERE doctor_username = ? AND appointment_date = ? LIMIT 1";

        Integer existingId = null;

        try (PreparedStatement pstCheck = conn.prepareStatement(check)) {
            pstCheck.setString(1, AppSession.loggedInUsername);
            pstCheck.setString(2, appointmentDate);

            ResultSet rs = pstCheck.executeQuery();

            if (rs.next()) {
                existingId = rs.getInt("id");
            }
        }

        if (existingId == null) {
            String insert = "INSERT INTO doctor_daily_limit_logs "
                    + "(doctor_username, appointment_date, max_limit, current_count, limit_reached, doctor_allows_extra) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";

            try (PreparedStatement pst = conn.prepareStatement(insert)) {
                pst.setString(1, AppSession.loggedInUsername);
                pst.setString(2, appointmentDate);
                pst.setInt(3, maxLimit);
                pst.setInt(4, currentCount);
                pst.setInt(5, limitReached ? 1 : 0);
                pst.setInt(6, limitReached ? 1 : 0);
                pst.executeUpdate();
            }
        } else {
            String update = "UPDATE doctor_daily_limit_logs SET "
                    + "max_limit = ?, current_count = ?, limit_reached = ?, doctor_allows_extra = ? "
                    + "WHERE id = ?";

            try (PreparedStatement pst = conn.prepareStatement(update)) {
                pst.setInt(1, maxLimit);
                pst.setInt(2, currentCount);
                pst.setInt(3, limitReached ? 1 : 0);
                pst.setInt(4, limitReached ? 1 : 0);
                pst.setInt(5, existingId);
                pst.executeUpdate();
            }
        }
    }

    private DoctorProfileInfo getDoctorProfileInfo() {
        String query = "SELECT full_name, specialty, max_appointments_per_day "
                + "FROM doctor_profiles WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new DoctorProfileInfo(
                        rs.getString("full_name"),
                        rs.getString("specialty"),
                        rs.getInt("max_appointments_per_day")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    private int getDoctorMaxLimit() {
        DoctorProfileInfo info = getDoctorProfileInfo();
        return info == null || info.maxAppointmentsPerDay <= 0 ? 10 : info.maxAppointmentsPerDay;
    }

    private void openVideoConsultation(int appointmentId) {
        try {
            String url = "https://meet.jit.si/MediFlowAppointment" + appointmentId;

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
                JOptionPane.showMessageDialog(this,
                        "Video consultation room opened.\n\n"
                                + "Room: " + url + "\n\n"
                                + "If your browser asks permission, allow camera and microphone access.");
            } else {
                JOptionPane.showMessageDialog(this,
                        "Please open this video room manually:\n" + url);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error opening video consultation: " + e.getMessage());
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


    private void showScheduleManagement() {
        clearContent();

        
        addDoctorInnerPageBackground(AppUIConfig.DOCTOR_SCHEDULE_BG, "DOCTOR SCHEDULE MANAGEMENT BACKGROUND PLACEHOLDER");
JLabel title = new JLabel("Schedule Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Set your available clinic days and unavailable dates. Doctor staff will use this during screening and rescheduling.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 850, 30);
        contentPanel.add(subtitle);

        JPanel weeklyCard = createCard(40, 110, 860, 230);
        contentPanel.add(weeklyCard);

        JLabel weeklyTitle = new JLabel("Weekly Availability");
        weeklyTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        weeklyTitle.setForeground(darkColor);
        weeklyTitle.setBounds(20, 12, 300, 25);
        weeklyCard.add(weeklyTitle);

        JLabel lblDay = createSmallLabel("Day", 20, 42);
        weeklyCard.add(lblDay);

        Choice choiceDay = new Choice();
        choiceDay.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};
        for (String day : days) {
            choiceDay.add(day);
        }
        choiceDay.setBounds(20, 70, 130, 35);
        weeklyCard.add(choiceDay);

        JLabel lblStart = createSmallLabel("Start Time", 170, 42);
        weeklyCard.add(lblStart);

        Choice choiceStart = createTimeChoice();
        choiceStart.setBounds(170, 70, 105, 35);
        weeklyCard.add(choiceStart);

        JLabel lblEnd = createSmallLabel("End Time", 295, 42);
        weeklyCard.add(lblEnd);

        Choice choiceEnd = createTimeChoice();
        choiceEnd.select("05:00 PM");
        choiceEnd.setBounds(295, 70, 105, 35);
        weeklyCard.add(choiceEnd);

        JLabel lblNotes = createSmallLabel("Notes", 420, 42);
        weeklyCard.add(lblNotes);

        JTextField txtNotes = createSmallTextField(420, 70, 210);
        txtNotes.setText("Clinic consultation hours");
        weeklyCard.add(txtNotes);

        JButton btnSaveWeekly = createPrimaryButton("Save / Update", 650, 70, 170, 35);
        weeklyCard.add(btnSaveWeekly);

        JButton btnDeleteWeekly = createDangerButton("Delete Selected", 650, 112, 170, 35);
        weeklyCard.add(btnDeleteWeekly);

        DefaultTableModel weeklyModel = new DefaultTableModel(
                new Object[]{"ID", "Day", "Start", "End", "Notes"}, 0
        );

        JTable weeklyTable = new JTable(weeklyModel);
        weeklyTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        weeklyTable.setRowHeight(24);

        JScrollPane weeklyScroll = new JScrollPane(weeklyTable);
        weeklyScroll.setBounds(20, 120, 610, 90);
        weeklyCard.add(weeklyScroll);

        JPanel unavailableCard = createCard(40, 360, 860, 260);
        contentPanel.add(unavailableCard);

        JLabel unavailableTitle = new JLabel("Unavailable Dates");
        unavailableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        unavailableTitle.setForeground(darkColor);
        unavailableTitle.setBounds(20, 12, 300, 25);
        unavailableCard.add(unavailableTitle);

        JLabel lblDate = createSmallLabel("Date (YYYY-MM-DD)", 20, 42);
        unavailableCard.add(lblDate);

        JTextField txtUnavailableDate = createSmallTextField(20, 70, 135);
        txtUnavailableDate.setToolTipText("Example: 2026-05-18");
        unavailableCard.add(txtUnavailableDate);

        JLabel lblUnavailableStart = createSmallLabel("Start", 175, 42);
        unavailableCard.add(lblUnavailableStart);

        Choice choiceUnavailableStart = createTimeChoice();
        choiceUnavailableStart.setBounds(175, 70, 100, 35);
        unavailableCard.add(choiceUnavailableStart);

        JLabel lblUnavailableEnd = createSmallLabel("End", 295, 42);
        unavailableCard.add(lblUnavailableEnd);

        Choice choiceUnavailableEnd = createTimeChoice();
        choiceUnavailableEnd.select("05:00 PM");
        choiceUnavailableEnd.setBounds(295, 70, 100, 35);
        unavailableCard.add(choiceUnavailableEnd);

        JLabel lblReason = createSmallLabel("Reason", 415, 42);
        unavailableCard.add(lblReason);

        JTextField txtReason = createSmallTextField(415, 70, 215);
        txtReason.setText("Unavailable");
        unavailableCard.add(txtReason);

        JButton btnSaveUnavailable = createPrimaryButton("Add Unavailable", 650, 70, 170, 35);
        unavailableCard.add(btnSaveUnavailable);

        JButton btnDeleteUnavailable = createDangerButton("Delete Selected", 650, 112, 170, 35);
        unavailableCard.add(btnDeleteUnavailable);

        DefaultTableModel unavailableModel = new DefaultTableModel(
                new Object[]{"ID", "Date", "Day", "Start", "End", "Reason", "Status"}, 0
        );

        JTable unavailableTable = new JTable(unavailableModel);
        unavailableTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        unavailableTable.setRowHeight(24);

        JScrollPane unavailableScroll = new JScrollPane(unavailableTable);
        unavailableScroll.setBounds(20, 125, 610, 110);
        unavailableCard.add(unavailableScroll);

        loadDoctorAvailability(weeklyModel);
        loadDoctorUnavailability(unavailableModel);

        btnSaveWeekly.addActionListener(e -> saveDoctorAvailability(
                choiceDay.getSelectedItem(),
                choiceStart.getSelectedItem(),
                choiceEnd.getSelectedItem(),
                txtNotes.getText().trim(),
                weeklyModel
        ));

        btnDeleteWeekly.addActionListener(e -> {
            int selectedRow = weeklyTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Please select an availability row to delete.");
                return;
            }

            int id = Integer.parseInt(weeklyModel.getValueAt(selectedRow, 0).toString());
            deleteDoctorAvailability(id, weeklyModel);
        });

        btnSaveUnavailable.addActionListener(e -> saveDoctorUnavailability(
                txtUnavailableDate.getText().trim(),
                choiceUnavailableStart.getSelectedItem(),
                choiceUnavailableEnd.getSelectedItem(),
                txtReason.getText().trim(),
                unavailableModel
        ));

        btnDeleteUnavailable.addActionListener(e -> {
            int selectedRow = unavailableTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(this, "Please select an unavailable date row to delete.");
                return;
            }

            int id = Integer.parseInt(unavailableModel.getValueAt(selectedRow, 0).toString());
            deleteDoctorUnavailability(id, unavailableModel);
        });

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void loadDoctorAvailability(DefaultTableModel model) {
        model.setRowCount(0);

        String query = "SELECT id, day_of_week, start_time, end_time, notes "
                + "FROM doctor_availability "
                + "WHERE doctor_username = ? "
                + "ORDER BY FIELD(day_of_week, 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("day_of_week"),
                        safe(rs.getString("start_time")),
                        safe(rs.getString("end_time")),
                        safe(rs.getString("notes"))
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error loading doctor availability: " + e.getMessage()
                            + "\n\nIf this is your first time using Schedule Management, run the Phase 19 SQL patch first.");
        }
    }

    private void saveDoctorAvailability(String dayOfWeek, String startTime, String endTime, String notes, DefaultTableModel model) {
        if (dayOfWeek == null || dayOfWeek.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a day.");
            return;
        }

        if (startTime == null || endTime == null || startTime.equals(endTime)) {
            JOptionPane.showMessageDialog(this, "Please choose a valid start and end time.");
            return;
        }

        String query = "INSERT INTO doctor_availability "
                + "(doctor_username, day_of_week, start_time, end_time, is_available, notes) "
                + "VALUES (?, ?, ?, ?, 1, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "start_time = VALUES(start_time), "
                + "end_time = VALUES(end_time), "
                + "is_available = 1, "
                + "notes = VALUES(notes), "
                + "updated_at = CURRENT_TIMESTAMP";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            pst.setString(2, dayOfWeek);
            pst.setString(3, startTime);
            pst.setString(4, endTime);
            pst.setString(5, notes == null || notes.trim().isEmpty() ? "Available" : notes.trim());

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Doctor availability saved.");
            loadDoctorAvailability(model);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving availability: " + e.getMessage());
        }
    }

    private void deleteDoctorAvailability(int id, DefaultTableModel model) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete this weekly availability entry?",
                "Delete Availability",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String query = "DELETE FROM doctor_availability WHERE id = ? AND doctor_username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, id);
            pst.setString(2, AppSession.loggedInUsername);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Availability entry deleted.");
            loadDoctorAvailability(model);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting availability: " + e.getMessage());
        }
    }

    private void loadDoctorUnavailability(DefaultTableModel model) {
        model.setRowCount(0);

        String query = "SELECT id, unavailable_date, unavailable_time_start, unavailable_time_end, reason, status "
                + "FROM doctor_unavailability "
                + "WHERE doctor_username = ? "
                + "ORDER BY unavailable_date ASC, unavailable_time_start ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String dbDate = rs.getString("unavailable_date");
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        dbDate,
                        getDayName(dbDate),
                        safe(rs.getString("unavailable_time_start")),
                        safe(rs.getString("unavailable_time_end")),
                        safe(rs.getString("reason")),
                        safe(rs.getString("status"))
                });
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error loading doctor unavailable dates: " + e.getMessage()
                            + "\n\nIf this is your first time using Schedule Management, run the Phase 19 SQL patch first.");
        }
    }

    private void saveDoctorUnavailability(String dateValue, String startTime, String endTime, String reason, DefaultTableModel model) {
        if (dateValue == null || dateValue.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter unavailable date in YYYY-MM-DD format.");
            return;
        }

        try {
            LocalDate selected = LocalDate.parse(dateValue.trim());

            if (selected.isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog(this, "Past dates are not allowed.");
                return;
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid date. Please use YYYY-MM-DD format. Example: 2026-05-18");
            return;
        }

        if (startTime == null || endTime == null || startTime.equals(endTime)) {
            JOptionPane.showMessageDialog(this, "Please choose a valid start and end time.");
            return;
        }

        String query = "INSERT INTO doctor_unavailability "
                + "(doctor_username, unavailable_date, unavailable_time_start, unavailable_time_end, reason, status) "
                + "VALUES (?, ?, ?, ?, ?, 'active')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            pst.setString(2, dateValue.trim());
            pst.setString(3, startTime);
            pst.setString(4, endTime);
            pst.setString(5, reason == null || reason.trim().isEmpty() ? "Unavailable" : reason.trim());

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Unavailable date added.");
            loadDoctorUnavailability(model);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving unavailable date: " + e.getMessage());
        }
    }

    private void deleteDoctorUnavailability(int id, DefaultTableModel model) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete this unavailable date entry?",
                "Delete Unavailable Date",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String query = "DELETE FROM doctor_unavailability WHERE id = ? AND doctor_username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, id);
            pst.setString(2, AppSession.loggedInUsername);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Unavailable date entry deleted.");
            loadDoctorUnavailability(model);

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting unavailable date: " + e.getMessage());
        }
    }

    private String getDayName(String dbDate) {
        try {
            LocalDate date = LocalDate.parse(dbDate);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH);
            return date.format(formatter);
        } catch (Exception e) {
            return "N/A";
        }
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
            case "issued":
                return new Color(22, 163, 74);

            case "pay_on_site":
            case "pending_doctor":
            case "for_doctor_review":
            case "pending_doctor_staff":
            case "pending_confirmation":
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

    private static class DoctorProfileInfo {
        String fullName;
        String specialty;
        int maxAppointmentsPerDay;

        DoctorProfileInfo(String fullName, String specialty, int maxAppointmentsPerDay) {
            this.fullName = fullName;
            this.specialty = specialty;
            this.maxAppointmentsPerDay = maxAppointmentsPerDay;
        }
    }

    private static class AppointmentData {
        int appointmentId;
        String patientUsername;
        String fullName;
        String sex;
        String contactNumber;
        String email;
        String address;
        String bookingFor;
        String beneficiaryName;
        String beneficiarySex;
        String beneficiaryContactNumber;
        String beneficiaryEmail;
        String clinicUsername;
        String clinicName;
        String doctorUsername;
        String doctorName;
        String appointmentType;
        String consultationMode;
        String appointmentDate;
        String appointmentTime;
        String selectedSymptoms;
        String reasonForVisit;
        String medicalHistory;
        String appointmentStatus;
        String doctorStaffStatus;
        String paymentStatus;
        String receiptNumber;
        String paymentMethod;
        double appointmentFee;
        String onlinePaymentReference;
        String payeeGcashNumber;
        boolean noRefundAgreed;
        boolean hasFollowUp;

        String displayPatientName() {
            if (beneficiaryName != null && !beneficiaryName.trim().isEmpty()) {
                return beneficiaryName;
            }
            return fullName;
        }

        boolean isOnlinePayment() {
            return paymentMethod != null && paymentMethod.equalsIgnoreCase("Online Payment");
        }
    }

    @Override
    protected void showInfo() {
        String message = "<html><body style='width:430px;'>"
                + "<center><h3>Doctor Dashboard Guide</h3></center>"
                + "<b>This dashboard is used by doctors to manage clinic-only appointments.</b><br><br>"
                + "<b>Features:</b>"
                + "<ul>"
                + "<li><b>Pending Appointments:</b> Approve or reject requests screened by doctor staff.</li>"
                + "<li><b>Approved Appointments:</b> Reschedule, open video call, send RX, create follow-up, cancel, or mark as done.</li>"
                + "<li><b>Daily Load:</b> Check booked appointment counts against your daily limit.</li>"
                + "<li><b>Schedule Management:</b> Set available weekdays and unavailable dates using 12-hour time.</li>"
                + "<li><b>History:</b> View completed, rejected, and cancelled records.</li>"
                + "<li><b>Prescriptions:</b> View RX records you issued.</li>"
                + "</ul>"
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Doctor Features", JOptionPane.INFORMATION_MESSAGE);
    }
}
