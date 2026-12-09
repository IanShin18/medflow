/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.patient;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.*;

import medflow.components.UITheme;

import medflow.components.DashboardFrame;
import medflow.components.DateTimeChooserPanel;
import medflow.database.DBConnection;
import medflow.session.AppSession;
import medflow.services.NotificationService;
import medflow.services.RescheduleService;
import medflow.services.VideoConsultationService;


public class PatientDashboard extends DashboardFrame {
    
    private JButton btnHome;
    private JButton btnNotifications;
    private boolean bookingMode = false;
    private String recommendedFacilityType = "";
    
    public PatientDashboard() {
        super("MediFlow - Patient Dashboard", "Patient Dashboard",
        UITheme.PATIENT_PRIMARY, UITheme.PATIENT_DARK);

        buildSidebar();
        
        setActiveSidebarButton(btnHome);
        setContentBackground(new Color(248, 245, 255)); // default Home background
        showHomeContent();
        updateNotificationButtonText();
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
    button.setForeground(new Color(102, 81, 183));
    button.setBackground(Color.WHITE);
    button.setFocusPainted(false);
    button.setBounds(x, y, w, h);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    return button;
}



private static class PatientProfileData {
    String fullName;
    String sex;
    String dateOfBirth;
    String contactNumber;
    String email;
    String address;

    PatientProfileData(String fullName, String sex, String dateOfBirth,
                       String contactNumber, String email, String address) {
        this.fullName = fullName;
        this.sex = sex;
        this.dateOfBirth = dateOfBirth;
        this.contactNumber = contactNumber;
        this.email = email;
        this.address = address;
    }
    }


    private void buildSidebar() {
        btnHome = addSidebarButton("  Home");
        JButton btnHospitals = addSidebarButton("  View Hospitals");
        JButton btnClinics = addSidebarButton("  View Clinics");
        JButton btnAppointment = addSidebarButton("  Set Appointment");
        JButton btnViewAppointments = addSidebarButton("  My Appointments");
        JButton btnHistory = addSidebarButton("  Appointment History");
        JButton btnPrescriptions = addSidebarButton("  Prescriptions");
        btnNotifications = addSidebarButton("  Notifications");

        btnHome.addActionListener(e -> {
        setActiveSidebarButton(btnHome);
        setContentBackground(new Color(248, 245, 255)); // light purple
        showHomeContent();
        });

        btnHospitals.addActionListener(e -> {
            bookingMode = false;
            recommendedFacilityType = "";
            setActiveSidebarButton(btnHospitals);
            setContentBackground(new Color(239, 246, 255));
            showHospitalCards();
        });

        btnClinics.addActionListener(e -> {
            bookingMode = false;
            recommendedFacilityType = "";
            setActiveSidebarButton(btnClinics);
            setContentBackground(new Color(253, 242, 248));
            showClinicCards();
        });

        btnAppointment.addActionListener(e -> {
            setActiveSidebarButton(btnAppointment);
            setContentBackground(new Color(240, 249, 255));
            showSymptomAssessmentPage();
        });

        btnViewAppointments.addActionListener(e -> {
            setActiveSidebarButton(btnViewAppointments);
            setContentBackground(new Color(240, 253, 250));
            showMyAppointments();
        });

        btnHistory.addActionListener(e -> {
            setActiveSidebarButton(btnHistory);
            setContentBackground(new Color(255, 251, 235));
            showPatientAppointmentHistory();
        });


        btnPrescriptions.addActionListener(e -> {
            setActiveSidebarButton(btnPrescriptions);
            setContentBackground(new Color(240, 249, 255));
            showPatientPrescriptions();
        });

        btnNotifications.addActionListener(e -> {
            setActiveSidebarButton(btnNotifications);
            setContentBackground(new Color(254, 242, 242));
            showNotificationsDialog();
        });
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
        case "done":
            return new Color(22, 163, 74);

        case "pay_on_site":
        case "pending_doctor":
        case "pending":
        case "waiting for staff":
            return new Color(217, 119, 6);

        case "rejected":
        case "cancelled":
        case "deleted":
        case "cancelled_by_patient":
        case "cancelled_by_doctor":
        case "rejected_by_doctor":
            return new Color(153, 27, 27);

        default:
            return new Color(100, 100, 100);
    }
}

private String safe(String value) {
    return value == null || value.trim().isEmpty() ? "N/A" : value;
}

private static class PatientAppointmentData {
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

    PatientAppointmentData(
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
    

    private void showPatientPrescriptions() {
    clearContent();

    JLabel title = new JLabel("My Prescriptions");
    title.setFont(new Font("Segoe UI", Font.BOLD, 30));
    title.setForeground(new Color(40, 40, 40));
    title.setBounds(40, 25, 600, 45);
    contentPanel.add(title);

    JLabel subtitle = new JLabel("View prescriptions sent by your doctor.");
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    subtitle.setForeground(new Color(100, 100, 100));
    subtitle.setBounds(42, 70, 800, 30);
    contentPanel.add(subtitle);

    JPanel cardsPanel = new JPanel();
    cardsPanel.setLayout(new GridLayout(0, 2, 20, 20));
    cardsPanel.setBackground(contentPanel.getBackground());
    cardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    JScrollPane scrollPane = new JScrollPane(cardsPanel);
    scrollPane.setBounds(40, 120, 860, 500);
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    scrollPane.setBorder(null);
    contentPanel.add(scrollPane);

    String query = "SELECT id, appointment_id, doctor_name, facility_name, diagnosis, "
            + "prescription_details, dosage_instructions, additional_notes, created_at "
            + "FROM medical_prescriptions "
            + "WHERE patient_username = ? "
            + "ORDER BY created_at DESC";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, AppSession.loggedInUsername);

        ResultSet rs = pst.executeQuery();

        boolean hasData = false;

        while (rs.next()) {
            hasData = true;

            JPanel card = createPrescriptionCard(
                    rs.getInt("id"),
                    rs.getInt("appointment_id"),
                    rs.getString("doctor_name"),
                    rs.getString("facility_name"),
                    rs.getString("diagnosis"),
                    rs.getString("prescription_details"),
                    rs.getString("dosage_instructions"),
                    rs.getString("additional_notes"),
                    rs.getString("created_at")
            );

            cardsPanel.add(card);
        }

        if (!hasData) {
            JLabel noData = new JLabel("No prescriptions found.");
            noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
            noData.setForeground(new Color(100, 100, 100));
            noData.setBounds(45, 130, 600, 40);
            contentPanel.add(noData);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading prescriptions: " + e.getMessage());
    }

    contentPanel.revalidate();
    contentPanel.repaint();
}    
    
    
    private JPanel createPrescriptionCard(
        int prescriptionId,
        int appointmentId,
        String doctorName,
        String facilityName,
        String diagnosis,
        String prescriptionDetails,
        String dosageInstructions,
        String additionalNotes,
        String createdAt
) {
    JPanel card = new JPanel(null);
    card.setPreferredSize(new Dimension(430, 380));
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 230)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
    ));

    JLabel lblTitle = new JLabel("Prescription #" + prescriptionId);
    lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
    lblTitle.setForeground(darkColor);
    lblTitle.setBounds(20, 12, 380, 30);
    card.add(lblTitle);

    JLabel lblAppointment = new JLabel("Appointment ID: " + appointmentId);
    lblAppointment.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblAppointment.setBounds(20, 50, 390, 22);
    card.add(lblAppointment);

    JLabel lblDoctor = new JLabel("Doctor: " + safe(doctorName));
    lblDoctor.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblDoctor.setBounds(20, 75, 390, 22);
    card.add(lblDoctor);

    JLabel lblFacility = new JLabel("Facility: " + safe(facilityName));
    lblFacility.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblFacility.setBounds(20, 100, 390, 22);
    card.add(lblFacility);

    JLabel lblDate = new JLabel("Date Issued: " + safe(createdAt));
    lblDate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblDate.setBounds(20, 125, 390, 22);
    card.add(lblDate);

    JTextArea txtDiagnosis = new JTextArea("Diagnosis: " + safe(diagnosis));
    txtDiagnosis.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    txtDiagnosis.setLineWrap(true);
    txtDiagnosis.setWrapStyleWord(true);
    txtDiagnosis.setEditable(false);
    txtDiagnosis.setBackground(Color.WHITE);
    txtDiagnosis.setBounds(20, 155, 390, 45);
    card.add(txtDiagnosis);

    JTextArea txtPrescription = new JTextArea("Prescription: " + safe(prescriptionDetails));
    txtPrescription.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    txtPrescription.setLineWrap(true);
    txtPrescription.setWrapStyleWord(true);
    txtPrescription.setEditable(false);
    txtPrescription.setBackground(Color.WHITE);
    txtPrescription.setBounds(20, 205, 390, 65);
    card.add(txtPrescription);

    JTextArea txtDosage = new JTextArea("Dosage: " + safe(dosageInstructions));
    txtDosage.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    txtDosage.setLineWrap(true);
    txtDosage.setWrapStyleWord(true);
    txtDosage.setEditable(false);
    txtDosage.setBackground(Color.WHITE);
    txtDosage.setBounds(20, 275, 390, 45);
    card.add(txtDosage);

    JButton btnDetails = createPrimaryButton("View Full Details", 20, 335, 180, 32);
    btnDetails.addActionListener(e -> showPrescriptionDetails(
            prescriptionId,
            appointmentId,
            doctorName,
            facilityName,
            diagnosis,
            prescriptionDetails,
            dosageInstructions,
            additionalNotes,
            createdAt
    ));
    card.add(btnDetails);

    return card;
}
    
    
    private void showPrescriptionDetails(
        int prescriptionId,
        int appointmentId,
        String doctorName,
        String facilityName,
        String diagnosis,
        String prescriptionDetails,
        String dosageInstructions,
        String additionalNotes,
        String createdAt
) {
    String details = "<html><body style='width:500px;'>"
            + "<center><h2>Medical Prescription #" + prescriptionId + "</h2></center>"
            + "<b>Appointment ID:</b> " + appointmentId + "<br>"
            + "<b>Doctor:</b> " + safe(doctorName) + "<br>"
            + "<b>Facility:</b> " + safe(facilityName) + "<br>"
            + "<b>Date Issued:</b> " + safe(createdAt) + "<br><br>"
            + "<b>Diagnosis:</b><br>" + safe(diagnosis) + "<br><br>"
            + "<b>Prescription Details:</b><br>" + safe(prescriptionDetails) + "<br><br>"
            + "<b>Dosage Instructions:</b><br>" + safe(dosageInstructions) + "<br><br>"
            + "<b>Additional Notes:</b><br>" + safe(additionalNotes)
            + "</body></html>";

    JOptionPane.showMessageDialog(this, details, "Prescription Details", JOptionPane.INFORMATION_MESSAGE);
}
    
    private void showMyAppointments() {
    clearContent();

    JLabel title = new JLabel("My Appointments");
    title.setFont(new Font("Segoe UI", Font.BOLD, 30));
    title.setForeground(new Color(40, 40, 40));
    title.setBounds(40, 25, 600, 45);
    contentPanel.add(title);

    JLabel subtitle = new JLabel("View pending, active, and approved appointments.");
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    subtitle.setForeground(new Color(100, 100, 100));
    subtitle.setBounds(42, 70, 800, 30);
    contentPanel.add(subtitle);

    JPanel cardsPanel = new JPanel();
    cardsPanel.setLayout(new GridLayout(0, 2, 20, 20));
    cardsPanel.setBackground(contentPanel.getBackground());
    cardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    JScrollPane scrollPane = new JScrollPane(cardsPanel);
    scrollPane.setBounds(40, 120, 860, 500);
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    scrollPane.setBorder(null);
    contentPanel.add(scrollPane);

    boolean hasPending = loadPatientPendingAppointmentCards(cardsPanel);
    boolean hasActive = loadPatientActiveAppointmentCards(cardsPanel);

    if (!hasPending && !hasActive) {
        JLabel noData = new JLabel("No appointment records found.");
        noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
        noData.setForeground(new Color(100, 100, 100));
        noData.setBounds(45, 130, 600, 40);
        contentPanel.add(noData);
    }

    contentPanel.revalidate();
    contentPanel.repaint();
    }
    
    
    private void showHomeContent() {
        clearContent();

        JLabel title = new JLabel("Welcome to MediFlow");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 35, 500, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Manage your appointments, view facilities, and receive updates from doctors.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 80, 700, 30);
        contentPanel.add(subtitle);

        JPanel card1 = createCard(40, 140, 260, 190);
        JLabel c1Title = new JLabel("Book Appointment");
        c1Title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c1Title.setBounds(20, 20, 220, 30);
        card1.add(c1Title);

        JLabel c1Desc = new JLabel("<html>Request hospital or clinic appointments and wait for doctor approval.</html>");
        c1Desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c1Desc.setBounds(20, 60, 210, 75);
        card1.add(c1Desc);

        JButton c1Btn = createPrimaryButton("Start", 20, 145, 100, 32);
        c1Btn.addActionListener(e -> showSymptomAssessmentPage());
        card1.add(c1Btn);

        contentPanel.add(card1);

        JPanel card2 = createCard(330, 140, 260, 190);
        JLabel c2Title = new JLabel("View Facilities");
        c2Title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c2Title.setBounds(20, 20, 220, 30);
        card2.add(c2Title);

        JLabel c2Desc = new JLabel("<html>Browse hospital and clinic profiles, services, equipment, and events.</html>");
        c2Desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c2Desc.setBounds(20, 60, 210, 75);
        card2.add(c2Desc);

        JButton c2Btn = createPrimaryButton("Browse", 20, 145, 100, 32);
        c2Btn.addActionListener(e -> showHospitalCards());
        card2.add(c2Btn);

        contentPanel.add(card2);

        JPanel card3 = createCard(620, 140, 260, 190);
        JLabel c3Title = new JLabel("Notifications");
        c3Title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c3Title.setBounds(20, 20, 220, 30);
        card3.add(c3Title);

        JLabel c3Desc = new JLabel("<html>Receive appointment approval, rejection, cancellation, and prescription updates.</html>");
        c3Desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c3Desc.setBounds(20, 60, 210, 75);
        card3.add(c3Desc);

        JButton c3Btn = createPrimaryButton("View", 20, 145, 100, 32);
        c3Btn.addActionListener(e -> showNotificationsDialog());
        card3.add(c3Btn);

        contentPanel.add(card3);

        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private JLabel createImageLabel(String path, int x, int y, int w, int h) {
    java.net.URL imgURL = getClass().getResource(path);

    JLabel label = new JLabel();

    if (imgURL != null) {
        ImageIcon icon = new ImageIcon(imgURL);
        Image img = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
        label.setIcon(new ImageIcon(img));
    } else {
        label.setText("🏥");
        label.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 34));
        label.setHorizontalAlignment(SwingConstants.CENTER);
    }

    label.setBounds(x, y, w, h);
    return label;
    }
    
    private void showHospitalCards() {
        clearContent();

        JLabel title = new JLabel("Available Hospitals");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 500, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Browse hospitals, view details, and check available services, equipment, and events.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 750, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = new JPanel();
        cardsPanel.setLayout(new GridLayout(0, 2, 20, 20));
        cardsPanel.setBackground(contentPanel.getBackground());
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(cardsPanel);
        scrollPane.setBounds(40, 120, 860, 500);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);
        contentPanel.add(scrollPane);

        String query = "SELECT id, username, display_name, hospital_address, contact_number, email, "
                + "operating_hours, departments, emergency_contact_number, description "
                + "FROM hospitals "
                + "WHERE status = 'active' "
                + "ORDER BY display_name ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                JPanel card = createHospitalCard(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("display_name"),
                        rs.getString("hospital_address"),
                        rs.getString("contact_number"),
                        rs.getString("email"),
                        rs.getString("operating_hours"),
                        rs.getString("departments"),
                        rs.getString("emergency_contact_number"),
                        rs.getString("description")
                );

                cardsPanel.add(card);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading hospitals: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createHospitalCard(
            int hospitalId,
            String username,
            String name,
            String address,
            String contact,
            String email,
            String hours,
            String departments,
            String emergency,
            String description
    ) {

        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(430, 375));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel icon = createImageLabel("/medflow/assets/hospital.png", 360, 15, 45, 45);
        card.add(icon);
        
        JLabel lblName = new JLabel("<html><b>" + safe(name) + "</b></html>");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblName.setForeground(new Color(0, 100, 100));
        lblName.setBounds(20, 12, 320, 60);
        card.add(lblName);

        JLabel lblAddress = new JLabel("<html>Location: " + safe(address) + "</html>");
        lblAddress.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblAddress.setBounds(20, 75, 390, 40);
        card.add(lblAddress);

        JLabel lblContact = new JLabel("Contact: " + safe(contact));
        lblContact.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblContact.setBounds(20, 120, 350, 25);
        card.add(lblContact);

        JLabel lblHours = new JLabel("Hours: " + safe(hours));
        lblHours.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblHours.setBounds(20, 145, 350, 25);
        card.add(lblHours);

        JTextArea txtDesc = new JTextArea(safe(description));
        txtDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setEditable(false);
        txtDesc.setBackground(Color.WHITE);
        txtDesc.setBounds(20, 175, 390, 55);
        card.add(txtDesc);

        JButton btnDetails = createPrimaryButton("Details", 20, 240, 185, 32);
        btnDetails.addActionListener(e -> showHospitalDetails(
                name, address, contact, email, hours, departments, emergency, description
        ));
        card.add(btnDetails);

        JButton btnServices = createPrimaryButton("Services", 215, 240, 195, 32);
        btnServices.addActionListener(e -> showServicesPopup(username, name));
        card.add(btnServices);

        JButton btnEquip = createPrimaryButton("Equipment", 20, 278, 185, 32);
        btnEquip.addActionListener(e -> showEquipmentPopup(username, name));
        card.add(btnEquip);

        JButton btnEvents = createPrimaryButton("Events", 215, 278, 195, 32);
        btnEvents.addActionListener(e -> showEventsPopup(username, name));
        card.add(btnEvents);

        if (bookingMode && "Hospital".equalsIgnoreCase(recommendedFacilityType)) {
            JButton btnBook = createPrimaryButton("Book Appointment", 20, 318, 390, 38);
            btnBook.addActionListener(e -> showAppointmentBookingForm(
                    "Hospital",
                    username,
                    name
            ));
            card.add(btnBook);
        } else {
            JLabel lblGuide = new JLabel("<html><i>Use Set Appointment for symptom-based booking.</i></html>");
            lblGuide.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblGuide.setForeground(new Color(120, 120, 120));
            lblGuide.setBounds(20, 318, 390, 38);
            card.add(lblGuide);
        }

        return card;
    }

    private void showHospitalDetails(
            String name,
            String address,
            String contact,
            String email,
            String hours,
            String departments,
            String emergency,
            String description
    ) {
        String message = "<html><body style='width:450px;'>"
                + "<center><h2>" + safe(name) + "</h2></center>"
                + "<b>Address:</b><br>" + safe(address) + "<br><br>"
                + "<b>Contact Number:</b> " + safe(contact) + "<br>"
                + "<b>Email:</b> " + safe(email) + "<br>"
                + "<b>Operating Hours:</b> " + safe(hours) + "<br>"
                + "<b>Emergency Contact:</b> " + safe(emergency) + "<br><br>"
                + "<b>Departments:</b><br>" + safe(departments) + "<br><br>"
                + "<b>Description:</b><br>" + safe(description)
                + "</body></html>";

        JOptionPane.showMessageDialog(
                this,
                message,
                "Hospital Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void showServicesPopup(String facilityUsername, String facilityName) {
        String query = "SELECT name, category, department, description, status, available_days "
                + "FROM facility_services WHERE facility_username = ? ORDER BY name ASC";

        DefaultListModel<String> listModel = new DefaultListModel<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, facilityUsername);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String item = "<html><b>" + safe(rs.getString("name")) + "</b>"
                        + "<br>Category: " + safe(rs.getString("category"))
                        + "<br>Department: " + safe(rs.getString("department"))
                        + "<br>Status: " + safe(rs.getString("status"))
                        + "<br>Available: " + safe(rs.getString("available_days"))
                        + "<br>Description: " + safe(rs.getString("description"))
                        + "<br><br></html>";
                listModel.addElement(item);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading services: " + e.getMessage());
            return;
        }

        if (listModel.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No services listed for " + facilityName + ".");
            return;
        }

        JList<String> list = new JList<>(listModel);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        JOptionPane.showMessageDialog(this, scrollPane, facilityName + " - Services", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showEquipmentPopup(String facilityUsername, String facilityName) {
        String query = "SELECT name, category, department, description, status, quantity "
                + "FROM facility_equipment WHERE facility_username = ? ORDER BY name ASC";

        DefaultListModel<String> listModel = new DefaultListModel<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, facilityUsername);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String item = "<html><b>" + safe(rs.getString("name")) + "</b>"
                        + "<br>Category: " + safe(rs.getString("category"))
                        + "<br>Department: " + safe(rs.getString("department"))
                        + "<br>Status: " + safe(rs.getString("status"))
                        + "<br>Quantity: " + rs.getInt("quantity")
                        + "<br>Description: " + safe(rs.getString("description"))
                        + "<br><br></html>";
                listModel.addElement(item);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading equipment: " + e.getMessage());
            return;
        }

        if (listModel.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No equipment listed for " + facilityName + ".");
            return;
        }

        JList<String> list = new JList<>(listModel);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        JOptionPane.showMessageDialog(this, scrollPane, facilityName + " - Equipment", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showEventsPopup(String facilityUsername, String facilityName) {
        String query = "SELECT event_name, address, opening_time, closing_time, event_date, requirements, description "
                + "FROM facility_events WHERE facility_username = ? ORDER BY event_date ASC";

        DefaultListModel<String> listModel = new DefaultListModel<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, facilityUsername);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String item = "<html><b>" + safe(rs.getString("event_name")) + "</b>"
                        + "<br>Date: " + safe(rs.getString("event_date"))
                        + "<br>Time: " + safe(rs.getString("opening_time")) + " - " + safe(rs.getString("closing_time"))
                        + "<br>Address: " + safe(rs.getString("address"))
                        + "<br>Requirements: " + safe(rs.getString("requirements"))
                        + "<br>Description: " + safe(rs.getString("description"))
                        + "<br><br></html>";
                listModel.addElement(item);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading events: " + e.getMessage());
            return;
        }

        if (listModel.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No events listed for " + facilityName + ".");
            return;
        }

        JList<String> list = new JList<>(listModel);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setPreferredSize(new Dimension(600, 400));

        JOptionPane.showMessageDialog(this, scrollPane, facilityName + " - Events", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private boolean loadPatientPendingAppointmentCards(JPanel cardsPanel) {
    String query = "SELECT id, facility_type, facility_username, facility_name, appointment_type, "
            + "preferred_doctor_username, preferred_doctor_name, preferred_date, preferred_time, "
            + "reason_for_visit, medical_history, payment_status, receipt_number, payment_method, appointment_fee "
            + "FROM appointment_pending "
            + "WHERE patient_username = ? "
            + "ORDER BY submission_date DESC";

    boolean hasData = false;

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, AppSession.loggedInUsername);

        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            hasData = true;

            cardsPanel.add(createPatientPendingAppointmentCard(
                    rs.getInt("id"),
                    rs.getString("facility_type"),
                    rs.getString("facility_username"),
                    rs.getString("facility_name"),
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
            ));
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading pending appointment requests: " + e.getMessage());
    }

    return hasData;
}

    
    private boolean loadPatientActiveAppointmentCards(JPanel cardsPanel) {
    String query = "SELECT id, assigned_doctor_username, assigned_doctor_name, facility_type, facility_username, "
            + "facility_name, appointment_type, appointment_date, appointment_time, reason_for_visit, medical_history, "
            + "appointment_status, payment_status, receipt_number, payment_method, appointment_fee "
            + "FROM appointments "
            + "WHERE patient_username = ? "
            + "ORDER BY created_at DESC";

    boolean hasData = false;

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, AppSession.loggedInUsername);

        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            hasData = true;

            cardsPanel.add(createPatientActiveAppointmentCard(
                    rs.getInt("id"),
                    rs.getString("assigned_doctor_username"),
                    rs.getString("assigned_doctor_name"),
                    rs.getString("facility_type"),
                    rs.getString("facility_username"),
                    rs.getString("facility_name"),
                    rs.getString("appointment_type"),
                    rs.getString("appointment_date"),
                    rs.getString("appointment_time"),
                    rs.getString("reason_for_visit"),
                    rs.getString("medical_history"),
                    rs.getString("appointment_status"),
                    rs.getString("payment_status"),
                    rs.getString("receipt_number"),
                    rs.getString("payment_method"),
                    rs.getDouble("appointment_fee")
            ));
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading active appointments: " + e.getMessage());
    }

    return hasData;
}

private JPanel createPatientActiveAppointmentCard(
        int appointmentId,
        String doctorUsername,
        String doctorName,
        String facilityType,
        String facilityUsername,
        String facilityName,
        String appointmentType,
        String appointmentDate,
        String appointmentTime,
        String reason,
        String medicalHistory,
        String appointmentStatus,
        String paymentStatus,
        String receiptNumber,
        String paymentMethod,
        double fee
) {
    JPanel card = new JPanel(null);
    card.setPreferredSize(new Dimension(430, 460));
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 230)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
    ));

    JLabel lblTitle = new JLabel("Appointment #" + appointmentId);
    lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
    lblTitle.setForeground(darkColor);
    lblTitle.setBounds(20, 12, 380, 30);
    card.add(lblTitle);

    JLabel lblDoctor = new JLabel("Doctor: " + safe(doctorName));
    lblDoctor.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblDoctor.setBounds(20, 50, 390, 22);
    card.add(lblDoctor);

    JLabel lblFacility = new JLabel("Facility: " + safe(facilityName));
    lblFacility.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblFacility.setBounds(20, 75, 390, 22);
    card.add(lblFacility);

    JLabel lblSchedule = new JLabel("Schedule: " + safe(appointmentDate) + " at " + safe(appointmentTime));
    lblSchedule.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblSchedule.setBounds(20, 100, 390, 22);
    card.add(lblSchedule);

    JLabel lblStatus = new JLabel("Status: " + safe(appointmentStatus));
    lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
    lblStatus.setForeground(getStatusColor(appointmentStatus));
    lblStatus.setBounds(20, 125, 390, 22);
    card.add(lblStatus);

    JLabel lblPayment = new JLabel("Payment: " + safe(paymentStatus) + " | " + safe(paymentMethod));
    lblPayment.setFont(new Font("Segoe UI", Font.BOLD, 13));
    lblPayment.setForeground(getStatusColor(paymentStatus));
    lblPayment.setBounds(20, 150, 390, 22);
    card.add(lblPayment);

    JLabel lblReceipt = new JLabel("Receipt: " + safe(receiptNumber));
    lblReceipt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblReceipt.setBounds(20, 175, 390, 22);
    card.add(lblReceipt);

    JTextArea txtReason = new JTextArea("Reason: " + safe(reason));
    txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    txtReason.setLineWrap(true);
    txtReason.setWrapStyleWord(true);
    txtReason.setEditable(false);
    txtReason.setBackground(Color.WHITE);
    txtReason.setBounds(20, 205, 390, 55);
    card.add(txtReason);

    JButton btnDetails = createPrimaryButton("Details", 20, 280, 185, 34);
    btnDetails.addActionListener(e -> showActiveAppointmentDetails(
            appointmentId, doctorName, facilityName, appointmentType,
            appointmentDate, appointmentTime, reason, medicalHistory,
            appointmentStatus, paymentStatus, receiptNumber, paymentMethod, fee
    ));
    card.add(btnDetails);

    if ("APPROVED".equalsIgnoreCase(appointmentStatus)) {
        JButton btnReschedule = createPrimaryButton("Request Reschedule", 215, 280, 195, 34);
        btnReschedule.addActionListener(e -> openPatientRescheduleDialog(appointmentId));
        card.add(btnReschedule);

        JButton btnVideo = createPrimaryButton("Join Video Call", 20, 325, 390, 36);
        btnVideo.addActionListener(e -> joinVideoConsultation(appointmentId));
        card.add(btnVideo);

        JButton btnCancel = createDangerButton("Cancel Appointment", 20, 370, 390, 36);
        btnCancel.addActionListener(e -> cancelActiveAppointment(appointmentId));
        card.add(btnCancel);
    } else {
        JButton btnCancel = createDangerButton("Cancel Appointment", 215, 280, 195, 34);
        btnCancel.addActionListener(e -> cancelActiveAppointment(appointmentId));
        card.add(btnCancel);
    }

    return card;
    }
    


    private void joinVideoConsultation(int appointmentId) {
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
    private void openPatientRescheduleDialog(int appointmentId) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Request Reschedule", true);
        dialog.setSize(560, 430);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);

        JLabel title = new JLabel("Request Appointment Reschedule");
        title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        title.setBounds(30, 25, 450, 35);
        dialog.add(title);

        DateTimeChooserPanel chooser = new DateTimeChooserPanel();
        chooser.setBounds(30, 80, 430, 90);
        dialog.add(chooser);

        JLabel lblMessage = new JLabel("Message to Doctor");
        lblMessage.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblMessage.setBounds(30, 180, 250, 25);
        dialog.add(lblMessage);

        JTextArea txtMessage = new JTextArea();
        txtMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtMessage.setLineWrap(true);
        txtMessage.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(txtMessage);
        scroll.setBounds(30, 210, 480, 80);
        dialog.add(scroll);

        JButton btnSubmit = createPrimaryButton("Submit Request", 30, 320, 180, 38);
        btnSubmit.addActionListener(e -> {
            if (!chooser.hasSelectedDate()) {
                JOptionPane.showMessageDialog(dialog, "Please choose requested date.");
                return;
            }

            try {
                RescheduleService.patientRequestReschedule(
                        appointmentId,
                        chooser.getSelectedDate(),
                        chooser.getSelectedTime(),
                        txtMessage.getText().trim()
                );

                JOptionPane.showMessageDialog(dialog,
                        "Reschedule request sent to doctor.\n\nYour appointment schedule will not change unless the doctor approves it.");

                dialog.dispose();
                showMyAppointments();

            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Error sending reschedule request: " + ex.getMessage());
            }
        });
        dialog.add(btnSubmit);

        JButton btnCancel = createSecondaryButton("Cancel", 230, 320, 140, 38);
        btnCancel.addActionListener(e -> dialog.dispose());
        dialog.add(btnCancel);

        dialog.setVisible(true);
    }
    

    private void showPatientAppointmentHistory() {
    clearContent();

    JLabel title = new JLabel("Appointment History");
    title.setFont(new Font("Segoe UI", Font.BOLD, 30));
    title.setForeground(new Color(40, 40, 40));
    title.setBounds(40, 25, 600, 45);
    contentPanel.add(title);

    JLabel subtitle = new JLabel("Completed, cancelled, and rejected appointment records with receipts.");
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    subtitle.setForeground(new Color(100, 100, 100));
    subtitle.setBounds(42, 70, 800, 30);
    contentPanel.add(subtitle);

    JPanel cardsPanel = new JPanel();
    cardsPanel.setLayout(new GridLayout(0, 2, 20, 20));
    cardsPanel.setBackground(contentPanel.getBackground());
    cardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    JScrollPane scrollPane = new JScrollPane(cardsPanel);
    scrollPane.setBounds(40, 120, 860, 500);
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    scrollPane.setBorder(null);
    contentPanel.add(scrollPane);

    String query = "SELECT original_appointment_id, doctor_name, facility_name, appointment_date, appointment_time, "
            + "final_status, final_message, receipt_number, amount_paid, no_refund_notice, history_date "
            + "FROM appointment_history "
            + "WHERE patient_username = ? "
            + "ORDER BY history_date DESC";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, AppSession.loggedInUsername);

        ResultSet rs = pst.executeQuery();

        boolean hasData = false;

        while (rs.next()) {
            hasData = true;

            JPanel card = new JPanel(null);
            card.setPreferredSize(new Dimension(400, 260));
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 225, 230)),
                    BorderFactory.createEmptyBorder(10, 10, 10, 10)
            ));

            JLabel lblId = new JLabel("Appointment ID: " + rs.getInt("original_appointment_id"));
            lblId.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lblId.setForeground(darkColor);
            lblId.setBounds(20, 15, 350, 25);
            card.add(lblId);

            JLabel lblDoctor = new JLabel("Doctor: " + safe(rs.getString("doctor_name")));
            lblDoctor.setBounds(20, 45, 350, 22);
            card.add(lblDoctor);

            JLabel lblFacility = new JLabel("Facility: " + safe(rs.getString("facility_name")));
            lblFacility.setBounds(20, 70, 350, 22);
            card.add(lblFacility);

            JLabel lblSchedule = new JLabel("Schedule: " + safe(rs.getString("appointment_date")) + " at " + safe(rs.getString("appointment_time")));
            lblSchedule.setBounds(20, 95, 350, 22);
            card.add(lblSchedule);

            JLabel lblStatus = new JLabel("Final Status: " + safe(rs.getString("final_status")));
            lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lblStatus.setForeground(getStatusColor(rs.getString("final_status")));
            lblStatus.setBounds(20, 120, 350, 22);
            card.add(lblStatus);

            JLabel lblReceipt = new JLabel("Medical Receipt: " + safe(rs.getString("receipt_number")));
            lblReceipt.setBounds(20, 145, 350, 22);
            card.add(lblReceipt);

            JLabel lblAmount = new JLabel("Amount Paid: PHP " + String.format("%.2f", rs.getDouble("amount_paid")));
            lblAmount.setBounds(20, 170, 350, 22);
            card.add(lblAmount);

            JTextArea msg = new JTextArea("Message: " + safe(rs.getString("final_message"))
                    + "\n" + safe(rs.getString("no_refund_notice")));
            msg.setLineWrap(true);
            msg.setWrapStyleWord(true);
            msg.setEditable(false);
            msg.setBackground(Color.WHITE);
            msg.setBounds(20, 198, 350, 50);
            card.add(msg);

            cardsPanel.add(card);
        }

        if (!hasData) {
            JLabel noData = new JLabel("No appointment history found.");
            noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
            noData.setForeground(new Color(100, 100, 100));
            noData.setBounds(45, 130, 600, 40);
            contentPanel.add(noData);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading appointment history: " + e.getMessage());
    }

    contentPanel.revalidate();
    contentPanel.repaint();
    }
    
    private void updateNotificationButtonText() {
    if (btnNotifications == null) {
        return;
    }

    int count = getNotificationCount();

    if (count > 0) {
        btnNotifications.setText("  Notifications (" + count + ")");
    } else {
        btnNotifications.setText("  Notifications");
    }
}

private int getNotificationCount() {
    String query = "SELECT COUNT(*) AS total FROM system_notifications WHERE recipient_username = ?";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, AppSession.loggedInUsername);

        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            return rs.getInt("total");
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return 0;
}

private void showNotificationsDialog() {
    JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "My Notifications", true);
    dialog.setSize(850, 500);
    dialog.setLocationRelativeTo(this);
    dialog.setLayout(null);

    JLabel title = new JLabel("Notifications");
    title.setFont(new Font("Segoe UI", Font.BOLD, 26));
    title.setBounds(30, 20, 400, 35);
    dialog.add(title);

    DefaultTableModel model = new DefaultTableModel();
    model.addColumn("ID");
    model.addColumn("Title");
    model.addColumn("Message");
    model.addColumn("Date");

    JTable table = new JTable(model);
    table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    table.setRowHeight(28);
    table.getColumnModel().getColumn(0).setPreferredWidth(50);
    table.getColumnModel().getColumn(1).setPreferredWidth(180);
    table.getColumnModel().getColumn(2).setPreferredWidth(420);
    table.getColumnModel().getColumn(3).setPreferredWidth(150);

    JScrollPane scrollPane = new JScrollPane(table);
    scrollPane.setBounds(30, 70, 780, 300);
    dialog.add(scrollPane);

    JButton btnDelete = createDangerButton("Delete Selected", 30, 390, 180, 38);
    dialog.add(btnDelete);

    JButton btnClose = createSecondaryButton("Close", 630, 390, 180, 38);
    btnClose.addActionListener(e -> {
        dialog.dispose();
        updateNotificationButtonText();
    });
    dialog.add(btnClose);

    loadNotificationsToTable(model);

    btnDelete.addActionListener(e -> {
        int selectedRow = table.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(dialog, "Please select a notification to delete.");
            return;
        }

        int notificationId = Integer.parseInt(model.getValueAt(selectedRow, 0).toString());

        deleteNotification(notificationId);
        loadNotificationsToTable(model);
        updateNotificationButtonText();
    });

    dialog.setVisible(true);
}

private void loadNotificationsToTable(DefaultTableModel model) {
    model.setRowCount(0);

    String query = "SELECT id, title, message, created_at "
            + "FROM system_notifications "
            + "WHERE recipient_username = ? "
            + "ORDER BY created_at DESC";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, AppSession.loggedInUsername);

        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("message"),
                    rs.getString("created_at")
            });
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading notifications: " + e.getMessage());
    }
}
    
    //mao ni
    private static class DoctorItem {
        String username;
        String fullName;
        String specialty;
        double consultationFee;
        boolean acceptsOnlinePayment;
        boolean acceptsF2FPayment;
        String gcashNumber;

        DoctorItem(String username, String fullName, String specialty,
                   double consultationFee, boolean acceptsOnlinePayment,
                   boolean acceptsF2FPayment, String gcashNumber) {
            this.username = username;
            this.fullName = fullName;
            this.specialty = specialty;
            this.consultationFee = consultationFee;
            this.acceptsOnlinePayment = acceptsOnlinePayment;
            this.acceptsF2FPayment = acceptsF2FPayment;
            this.gcashNumber = gcashNumber;
        }

        @Override
        public String toString() {
            if ("N/A".equals(username)) {
                return fullName;
            }
            return "Dr. " + fullName + " - " + specialty;
        }
    }

    private void deleteNotification(int notificationId) {
        String query = "DELETE FROM system_notifications WHERE id = ? AND recipient_username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, notificationId);
            pst.setString(2, AppSession.loggedInUsername);
            pst.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting notification: " + e.getMessage());
        }
    }
    
    private PatientAppointmentData getPatientAppointmentData(int appointmentId) {
    String query = "SELECT * FROM appointments WHERE id = ? AND patient_username = ?";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setInt(1, appointmentId);
        pst.setString(2, AppSession.loggedInUsername);

        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            return new PatientAppointmentData(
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

private void showPendingAppointmentDetails(
        int pendingId,
        String facilityType,
        String facilityName,
        String appointmentType,
        String doctorName,
        String date,
        String time,
        String reason,
        String medicalHistory,
        String paymentStatus,
        String receiptNumber,
        String paymentMethod,
        double fee
) {
    String details = "<html><body style='width:480px;'>"
            + "<center><h2>Pending Appointment #" + pendingId + "</h2></center>"
            + "<b>Facility Type:</b> " + safe(facilityType) + "<br>"
            + "<b>Facility Name:</b> " + safe(facilityName) + "<br>"
            + "<b>Appointment Type:</b> " + safe(appointmentType) + "<br>"
            + "<b>Preferred Doctor:</b> " + safe(doctorName) + "<br>"
            + "<b>Preferred Schedule:</b> " + safe(date) + " at " + safe(time) + "<br><br>"
            + "<b>Payment Method:</b> " + safe(paymentMethod) + "<br>"
            + "<b>Payment Status:</b> " + safe(paymentStatus) + "<br>"
            + "<b>Receipt:</b> " + safe(receiptNumber) + "<br>"
            + "<b>Fee:</b> PHP " + String.format("%.2f", fee) + "<br><br>"
            + "<b>Reason:</b><br>" + safe(reason) + "<br><br>"
            + "<b>Medical History:</b><br>" + safe(medicalHistory)
            + "</body></html>";

    JOptionPane.showMessageDialog(this, details, "Pending Appointment Details", JOptionPane.INFORMATION_MESSAGE);
}

private void showActiveAppointmentDetails(
        int appointmentId,
        String doctorName,
        String facilityName,
        String appointmentType,
        String date,
        String time,
        String reason,
        String medicalHistory,
        String status,
        String paymentStatus,
        String receiptNumber,
        String paymentMethod,
        double fee
) {
    String details = "<html><body style='width:480px;'>"
            + "<center><h2>Appointment #" + appointmentId + "</h2></center>"
            + "<b>Doctor:</b> " + safe(doctorName) + "<br>"
            + "<b>Facility:</b> " + safe(facilityName) + "<br>"
            + "<b>Appointment Type:</b> " + safe(appointmentType) + "<br>"
            + "<b>Schedule:</b> " + safe(date) + " at " + safe(time) + "<br><br>"
            + "<b>Status:</b> " + safe(status) + "<br>"
            + "<b>Payment Method:</b> " + safe(paymentMethod) + "<br>"
            + "<b>Payment Status:</b> " + safe(paymentStatus) + "<br>"
            + "<b>Receipt:</b> " + safe(receiptNumber) + "<br>"
            + "<b>Fee:</b> PHP " + String.format("%.2f", fee) + "<br><br>"
            + "<b>Reason:</b><br>" + safe(reason) + "<br><br>"
            + "<b>Medical History:</b><br>" + safe(medicalHistory)
            + "</body></html>";

    JOptionPane.showMessageDialog(this, details, "Appointment Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void cancelActiveAppointment(int appointmentId) {
    PatientAppointmentData data = getPatientAppointmentData(appointmentId);

    if (data == null) {
        JOptionPane.showMessageDialog(this, "Appointment not found.");
        return;
    }

    String noRefundNotice = "No refund will be processed for cancelled paid appointments.";

    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Cancel this appointment?\n\n" + noRefundNotice,
            "Confirm Cancellation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
    );

    if (confirm != JOptionPane.YES_OPTION) {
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
        message = "Patient cancelled the appointment.";
    }

    String insertHistory = "INSERT INTO appointment_history "
            + "(original_appointment_id, patient_username, doctor_username, doctor_name, "
            + "facility_type, facility_username, facility_name, appointment_date, appointment_time, "
            + "reason_for_visit, medical_history, final_status, final_message, receipt_number, amount_paid, no_refund_notice) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'CANCELLED_BY_PATIENT', ?, ?, ?, ?)";

    String deleteAppointment = "DELETE FROM appointments WHERE id = ? AND patient_username = ?";

    try (Connection conn = DBConnection.getConnection()) {
        conn.setAutoCommit(false);

        try (PreparedStatement pstHistory = conn.prepareStatement(insertHistory);
             PreparedStatement pstDelete = conn.prepareStatement(deleteAppointment)) {

            pstHistory.setInt(1, data.appointmentId);
            pstHistory.setString(2, data.patientUsername);
            pstHistory.setString(3, data.doctorUsername);
            pstHistory.setString(4, data.doctorName);
            pstHistory.setString(5, data.facilityType);
            pstHistory.setString(6, data.facilityUsername);
            pstHistory.setString(7, data.facilityName);
            pstHistory.setString(8, data.appointmentDate);
            pstHistory.setString(9, data.appointmentTime);
            pstHistory.setString(10, data.reasonForVisit);
            pstHistory.setString(11, data.medicalHistory);
            pstHistory.setString(12, message);
            pstHistory.setString(13, data.receiptNumber);
            pstHistory.setDouble(14, data.appointmentFee);
            pstHistory.setString(15, noRefundNotice);
            pstHistory.executeUpdate();

            pstDelete.setInt(1, appointmentId);
            pstDelete.setString(2, AppSession.loggedInUsername);
            pstDelete.executeUpdate();

            NotificationService.send(
                    conn,
                    data.doctorUsername,
                    AppSession.loggedInUsername,
                    "Patient",
                    "PATIENT_CANCELLED_APPOINTMENT",
                    appointmentId,
                    "Patient Cancelled Appointment",
                    "Patient cancelled the appointment.\n\nMessage: " + message
            );

            NotificationService.send(
                    conn,
                    data.facilityUsername,
                    AppSession.loggedInUsername,
                    "Patient",
                    "PATIENT_CANCELLED_APPOINTMENT",
                    appointmentId,
                    "Patient Cancelled Appointment",
                    "Patient cancelled an appointment at your facility.\n\nMessage: " + message
            );

            conn.commit();

            JOptionPane.showMessageDialog(this,
                    "Appointment cancelled.\n\n" + noRefundNotice);

            showMyAppointments();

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

    private void cancelPendingAppointment(
        int pendingId,
        String facilityUsername,
        String facilityType,
        String facilityName,
        String preferredDoctorUsername,
        String preferredDoctorName,
        String appointmentType,
        String preferredDate,
        String preferredTime,
        String reason,
        String medicalHistory,
        String paymentStatus,
        String receiptNumber,
        String paymentMethod,
        double fee
) {
    String noRefundNotice = "No refund will be processed for cancelled paid appointments.";

    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Cancel this appointment request?\n\n" + noRefundNotice,
            "Confirm Cancellation",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
    );

    if (confirm != JOptionPane.YES_OPTION) {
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
        message = "Patient cancelled the appointment request.";
    }

    String insertHistory = "INSERT INTO appointment_history "
            + "(original_appointment_id, patient_username, doctor_username, doctor_name, "
            + "facility_type, facility_username, facility_name, appointment_date, appointment_time, "
            + "reason_for_visit, medical_history, final_status, final_message, receipt_number, amount_paid, no_refund_notice) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'CANCELLED_BY_PATIENT', ?, ?, ?, ?)";

    String deletePending = "DELETE FROM appointment_pending WHERE id = ? AND patient_username = ?";

    try (Connection conn = DBConnection.getConnection()) {
        conn.setAutoCommit(false);

        try (PreparedStatement pstHistory = conn.prepareStatement(insertHistory);
             PreparedStatement pstDelete = conn.prepareStatement(deletePending)) {

            pstHistory.setInt(1, pendingId);
            pstHistory.setString(2, AppSession.loggedInUsername);
            pstHistory.setString(3, preferredDoctorUsername);
            pstHistory.setString(4, preferredDoctorName);
            pstHistory.setString(5, facilityType);
            pstHistory.setString(6, facilityUsername);
            pstHistory.setString(7, facilityName);
            pstHistory.setString(8, preferredDate);
            pstHistory.setString(9, preferredTime);
            pstHistory.setString(10, reason);
            pstHistory.setString(11, medicalHistory);
            pstHistory.setString(12, message);
            pstHistory.setString(13, receiptNumber);
            pstHistory.setDouble(14, fee);
            pstHistory.setString(15, noRefundNotice);
            pstHistory.executeUpdate();

            pstDelete.setInt(1, pendingId);
            pstDelete.setString(2, AppSession.loggedInUsername);
            pstDelete.executeUpdate();

            NotificationService.send(
                    conn,
                    facilityUsername,
                    AppSession.loggedInUsername,
                    "Patient",
                    "PATIENT_CANCELLED_PENDING_APPOINTMENT",
                    pendingId,
                    "Patient Cancelled Appointment Request",
                    "Patient cancelled an appointment request.\n\nMessage: " + message
            );

            if (preferredDoctorUsername != null && !preferredDoctorUsername.trim().isEmpty()
                    && !"N/A".equalsIgnoreCase(preferredDoctorUsername)) {
                NotificationService.send(
                        conn,
                        preferredDoctorUsername,
                        AppSession.loggedInUsername,
                        "Patient",
                        "PATIENT_CANCELLED_PENDING_APPOINTMENT",
                        pendingId,
                        "Patient Cancelled Appointment Request",
                        "Patient cancelled an appointment request.\n\nMessage: " + message
                );
            }

            conn.commit();

            JOptionPane.showMessageDialog(this,
                    "Appointment request cancelled.\n\n" + noRefundNotice);

            showMyAppointments();

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error cancelling appointment request: " + e.getMessage());
    }
    }

    private JPanel createPatientPendingAppointmentCard(
        int pendingId,
        String facilityType,
        String facilityUsername,
        String facilityName,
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
        double fee
) {
    JPanel card = new JPanel(null);
    card.setPreferredSize(new Dimension(430, 360));
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 230)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
    ));

    JLabel lblTitle = new JLabel("Pending Request #" + pendingId);
    lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
    lblTitle.setForeground(darkColor);
    lblTitle.setBounds(20, 12, 380, 30);
    card.add(lblTitle);

    JLabel lblFacility = new JLabel("Facility: " + safe(facilityName));
    lblFacility.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblFacility.setBounds(20, 50, 390, 22);
    card.add(lblFacility);

    JLabel lblDoctor = new JLabel("Preferred Doctor: " + safe(preferredDoctorName));
    lblDoctor.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblDoctor.setBounds(20, 75, 390, 22);
    card.add(lblDoctor);

    JLabel lblSchedule = new JLabel("Preferred Schedule: " + safe(preferredDate) + " at " + safe(preferredTime));
    lblSchedule.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblSchedule.setBounds(20, 100, 390, 22);
    card.add(lblSchedule);

    JLabel lblStatus = new JLabel("Status: WAITING FOR STAFF");
    lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
    lblStatus.setForeground(new Color(217, 119, 6));
    lblStatus.setBounds(20, 125, 390, 22);
    card.add(lblStatus);

    JLabel lblPayment = new JLabel("Payment: " + safe(paymentStatus) + " | " + safe(paymentMethod));
    lblPayment.setFont(new Font("Segoe UI", Font.BOLD, 13));
    lblPayment.setForeground(getStatusColor(paymentStatus));
    lblPayment.setBounds(20, 150, 390, 22);
    card.add(lblPayment);

    JLabel lblReceipt = new JLabel("Receipt: " + safe(receiptNumber));
    lblReceipt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblReceipt.setBounds(20, 175, 390, 22);
    card.add(lblReceipt);

    JTextArea txtReason = new JTextArea("Reason: " + safe(reason));
    txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    txtReason.setLineWrap(true);
    txtReason.setWrapStyleWord(true);
    txtReason.setEditable(false);
    txtReason.setBackground(Color.WHITE);
    txtReason.setBounds(20, 205, 390, 55);
    card.add(txtReason);

    JButton btnDetails = createPrimaryButton("Details", 20, 280, 185, 34);
    btnDetails.addActionListener(e -> showPendingAppointmentDetails(
            pendingId, facilityType, facilityName, appointmentType,
            preferredDoctorName, preferredDate, preferredTime,
            reason, medicalHistory, paymentStatus, receiptNumber, paymentMethod, fee
    ));
    card.add(btnDetails);

    JButton btnCancel = createDangerButton("Cancel Request", 215, 280, 195, 34);
    btnCancel.addActionListener(e -> cancelPendingAppointment(
            pendingId, facilityUsername, facilityType, facilityName,
            preferredDoctorUsername, preferredDoctorName, appointmentType,
            preferredDate, preferredTime, reason, medicalHistory,
            paymentStatus, receiptNumber, paymentMethod, fee
    ));
    card.add(btnCancel);

    return card;
    }
    
    private JPanel createClinicCard(
        int clinicId,
        String username,
        String name,
        String address,
        String contact,
        String email,
        String hours,
        String department,
        String emergency,
        String description
) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(430, 375));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(220, 225, 230)),
        BorderFactory.createEmptyBorder(10, 10, 10, 10)
    ));
        
    JLabel icon = createImageLabel("/medflow/assets/clinic.png", 360, 15, 45, 45);
    card.add(icon);

    JLabel lblName = new JLabel("<html><b>" + safe(name) + "</b></html>");
    lblName.setFont(new Font("Segoe UI", Font.BOLD, 18));
    lblName.setForeground(new Color(0, 100, 100));
    lblName.setBounds(20, 12, 320, 60);
    card.add(lblName);

    JLabel lblAddress = new JLabel("<html>Location: " + safe(address) + "</html>");
    lblAddress.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblAddress.setBounds(20, 75, 390, 40);
    card.add(lblAddress);

    JLabel lblContact = new JLabel("Contact: " + safe(contact));
    lblContact.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblContact.setBounds(20, 120, 350, 25);
    card.add(lblContact);

    JLabel lblHours = new JLabel("Hours: " + safe(hours));
    lblHours.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblHours.setBounds(20, 145, 350, 25);
    card.add(lblHours);

    JTextArea txtDesc = new JTextArea(safe(description));
    txtDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    txtDesc.setLineWrap(true);
    txtDesc.setWrapStyleWord(true);
    txtDesc.setEditable(false);
    txtDesc.setBackground(Color.WHITE);
    txtDesc.setBounds(20, 175, 390, 55);
    card.add(txtDesc);

    JButton btnDetails = createPrimaryButton("Details", 20, 240, 185, 32);
    btnDetails.addActionListener(e -> showClinicDetails(
            name, address, contact, email, hours, department, emergency, description
    ));
    card.add(btnDetails);

    JButton btnServices = createPrimaryButton("Services", 215, 240, 195, 32);
    btnServices.addActionListener(e -> showServicesPopup(username, name));
    card.add(btnServices);

    JButton btnEquip = createPrimaryButton("Equipment", 20, 278, 185, 32);
    btnEquip.addActionListener(e -> showEquipmentPopup(username, name));
    card.add(btnEquip);

    JButton btnEvents = createPrimaryButton("Events", 215, 278, 195, 32);
    btnEvents.addActionListener(e -> showEventsPopup(username, name));
    card.add(btnEvents);

    if (bookingMode && "Clinic".equalsIgnoreCase(recommendedFacilityType)) {
        JButton btnBook = createPrimaryButton("Book Appointment", 20, 318, 390, 38);
        btnBook.addActionListener(e -> showAppointmentBookingForm(
                "Clinic",
                username,
                name
        ));
        card.add(btnBook);
    } else {
        JLabel lblGuide = new JLabel("<html><i>Use Set Appointment for symptom-based booking.</i></html>");
        lblGuide.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblGuide.setForeground(new Color(120, 120, 120));
        lblGuide.setBounds(20, 318, 390, 38);
        card.add(lblGuide);
    }

    return card;
    }
    
    private void showClinicDetails(
        String name,
        String address,
        String contact,
        String email,
        String hours,
        String department,
        String emergency,
        String description
) {
    String message = "<html><body style='width:450px;'>"
            + "<center><h2>" + safe(name) + "</h2></center>"
            + "<b>Address:</b><br>" + safe(address) + "<br><br>"
            + "<b>Contact Number:</b> " + safe(contact) + "<br>"
            + "<b>Email:</b> " + safe(email) + "<br>"
            + "<b>Operating Hours:</b> " + safe(hours) + "<br>"
            + "<b>Emergency Contact:</b> " + safe(emergency) + "<br><br>"
            + "<b>Department:</b><br>" + safe(department) + "<br><br>"
            + "<b>Description:</b><br>" + safe(description)
            + "</body></html>";

    JOptionPane.showMessageDialog(
            this,
            message,
            "Clinic Details",
            JOptionPane.INFORMATION_MESSAGE
    );
    }
    
    /*
    private void startAppointmentAlertTimer() {
    Timer timer = new Timer(60000, e -> checkAppointmentAlerts());
    timer.setInitialDelay(5000);
    timer.start();
    }
    */
    
    private void loadDoctorsForFacility(JComboBox<DoctorItem> cmbDoctor, String facilityType, String facilityUsername) {
    cmbDoctor.removeAllItems();

    String query = "SELECT dp.username, dp.full_name, dp.specialty, "
            + "df.consultation_fee, df.accepts_online_payment, df.accepts_f2f_payment, df.gcash_number "
            + "FROM doctor_residencies dr "
            + "JOIN doctor_profiles dp ON dr.doctor_username = dp.username "
            + "JOIN users u ON dp.username = u.username "
            + "LEFT JOIN doctor_fees df ON dp.username = df.doctor_username "
            + "WHERE dr.facility_type = ? "
            + "AND dr.facility_username = ? "
            + "AND dr.status = 'active' "
            + "AND u.status = 'approved' "
            + "ORDER BY dp.full_name ASC";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, facilityType);
        pst.setString(2, facilityUsername);

        ResultSet rs = pst.executeQuery();

        while (rs.next()) {
            cmbDoctor.addItem(new DoctorItem(
                    rs.getString("username"),
                    rs.getString("full_name"),
                    rs.getString("specialty"),
                    rs.getDouble("consultation_fee"),
                    rs.getBoolean("accepts_online_payment"),
                    rs.getBoolean("accepts_f2f_payment"),
                    rs.getString("gcash_number")
            ));
        }

        if (cmbDoctor.getItemCount() == 0) {
            cmbDoctor.addItem(new DoctorItem(
                "N/A",
                "No approved doctor available",
                "N/A",
                0.00,
                false,
                false,
                null
            ));
        }

    } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Error loading doctors: " + e.getMessage());
    }
    }
    
    private void updateDoctorPaymentOptions(JComboBox<DoctorItem> cmbDoctor, Choice choicePayment, JLabel lblFeeValue) {
    choicePayment.removeAll();

    DoctorItem doctor = (DoctorItem) cmbDoctor.getSelectedItem();

    if (doctor == null || doctor.username.equals("N/A")) {
        lblFeeValue.setText("PHP 0.00");
        choicePayment.add("No payment option");
        return;
    }

    lblFeeValue.setText("PHP " + String.format("%.2f", doctor.consultationFee));

    if (doctor.acceptsOnlinePayment) {
        choicePayment.add("Online Payment");
    }

    if (doctor.acceptsF2FPayment) {
        choicePayment.add("Face-to-Face Payment");
    }

    if (choicePayment.getItemCount() == 0) {
        choicePayment.add("No payment option");
    }
    }
    
    private void submitAppointmentBooking(
        String facilityType,
        String facilityUsername,
        String facilityName,
        String appointmentType,
        DoctorItem doctor,
        DateTimeChooserPanel dateTimeChooser,
        String paymentMethod,
        String reasonForVisit,
        String medicalHistory
) {
    if (doctor == null || doctor.username.equals("N/A")) {
        JOptionPane.showMessageDialog(this, "No approved doctor is available for this facility.");
        return;
    }

    if (!dateTimeChooser.hasSelectedDate()) {
        JOptionPane.showMessageDialog(this, "Please choose an appointment date.");
        return;
    }

    if (paymentMethod == null || paymentMethod.equalsIgnoreCase("No payment option")) {
        JOptionPane.showMessageDialog(this, "No valid payment method is available for the selected doctor.");
        return;
    }

    if (reasonForVisit.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please enter the reason for visit or symptoms.");
        return;
    }

    if (medicalHistory.isEmpty()) {
        medicalHistory = "N/A";
    }

    PatientProfileData patient = getPatientProfile();

    if (patient == null) {
        JOptionPane.showMessageDialog(this, "Patient profile not found. Please complete your profile first.");
        return;
    }

    boolean isOnlinePayment = paymentMethod.equalsIgnoreCase("Online Payment");

    String paymentStatus;
    String receiptNumber = null;
    String onlinePaymentReference = null;
    String payeeGcashNumber = null;

    if (isOnlinePayment) {
        if (doctor.gcashNumber == null || doctor.gcashNumber.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "The selected doctor has no GCash number registered. Please choose another payment method.");
            return;
    }

    JOptionPane.showMessageDialog(this,
            "Please send the consultation fee using GCash.\n\n"
                    + "Doctor: Dr. " + doctor.fullName + "\n"
                    + "GCash Number: " + doctor.gcashNumber + "\n"
                    + "Amount: PHP " + String.format("%.2f", doctor.consultationFee) + "\n\n"
                    + "After paying, enter your GCash reference number.");

        onlinePaymentReference = JOptionPane.showInputDialog(
                this,
                "Enter your GCash Reference / Receipt Number:",
                "Online Payment Reference",
                JOptionPane.INFORMATION_MESSAGE
            );

            if (onlinePaymentReference == null) {
                return;
            }

            onlinePaymentReference = onlinePaymentReference.trim();

            if (onlinePaymentReference.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "GCash reference number is required for online payment.");
                return;
            }

            paymentStatus = "PENDING_CONFIRMATION";
            receiptNumber = onlinePaymentReference;
            payeeGcashNumber = doctor.gcashNumber;

        } else {
            paymentStatus = "PAY_ON_SITE";
        }

    String insertPending = "INSERT INTO appointment_pending "
        + "(patient_username, full_name, sex, date_of_birth, contact_number, email, address, "
        + "facility_type, facility_username, facility_name, appointment_type, "
        + "preferred_doctor_username, preferred_doctor_name, preferred_date, preferred_time, "
        + "reason_for_visit, medical_history, payment_status, receipt_number, payment_method, "
        + "appointment_fee, online_payment_reference, payee_gcash_number) "
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    String insertReceipt = "INSERT INTO medical_receipts "
            + "(receipt_number, patient_username, doctor_username, facility_type, facility_username, facility_name, "
            + "appointment_id, payment_type, amount, payment_status, payment_method) "
            + "VALUES (?, ?, ?, ?, ?, ?, NULL, 'Appointment Consultation Fee', ?, 'PAID', 'Online Payment Simulation')";

    try (Connection conn = DBConnection.getConnection()) {
        conn.setAutoCommit(false);

        try (PreparedStatement pstPending = conn.prepareStatement(insertPending)) {

            pstPending.setString(1, AppSession.loggedInUsername);
            pstPending.setString(2, patient.fullName);
            pstPending.setString(3, patient.sex);
            pstPending.setString(4, patient.dateOfBirth);
            pstPending.setString(5, patient.contactNumber);
            pstPending.setString(6, patient.email);
            pstPending.setString(7, patient.address);
            pstPending.setString(8, facilityType);
            pstPending.setString(9, facilityUsername);
            pstPending.setString(10, facilityName);
            pstPending.setString(11, appointmentType);
            pstPending.setString(12, doctor.username);
            pstPending.setString(13, "Dr. " + doctor.fullName + " - " + doctor.specialty);
            pstPending.setString(14, dateTimeChooser.getSelectedDate());
            pstPending.setString(15, dateTimeChooser.getSelectedTime());
            pstPending.setString(16, reasonForVisit);
            pstPending.setString(17, medicalHistory);
            pstPending.setString(18, paymentStatus);
            pstPending.setString(19, receiptNumber);
            pstPending.setString(20, paymentMethod);
            pstPending.setDouble(21, doctor.consultationFee);
            pstPending.setString(22, onlinePaymentReference);
            pstPending.setString(23, payeeGcashNumber);

            pstPending.executeUpdate();
            
            /*
            if (isOnlinePayment) {
                pstReceipt.setString(1, receiptNumber);
                pstReceipt.setString(2, AppSession.loggedInUsername);
                pstReceipt.setString(3, doctor.username);
                pstReceipt.setString(4, facilityType);
                pstReceipt.setString(5, facilityUsername);
                pstReceipt.setString(6, facilityName);
                pstReceipt.setDouble(7, doctor.consultationFee);
                pstReceipt.executeUpdate();
            }*/

            conn.commit();

            String message = isOnlinePayment
                    ? "Appointment request submitted successfully.\n\nOnline payment recorded.\nReceipt No.: " + receiptNumber
                    : "Appointment request submitted successfully.\n\nPayment method: Face-to-Face Payment.\nNo receipt yet. Receipt will be issued after on-site payment.";

            JOptionPane.showMessageDialog(this, message);

            showHomeContent();

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error booking appointment: " + e.getMessage());
    }
    }
    

    
    
    
    private PatientProfileData getPatientProfile() {
    String query = "SELECT full_name, sex, date_of_birth, contact_number, email, address "
            + "FROM patient_profiles "
            + "WHERE username = ?";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, AppSession.loggedInUsername);

        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            return new PatientProfileData(
                    rs.getString("full_name"),
                    rs.getString("sex"),
                    rs.getString("date_of_birth"),
                    rs.getString("contact_number"),
                    rs.getString("email"),
                    rs.getString("address")
            );
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return null;
    }
    
    private void showClinicCards() {
    clearContent();

    JLabel title = new JLabel("Available Clinics");
    title.setFont(new Font("Segoe UI", Font.BOLD, 30));
    title.setForeground(new Color(40, 40, 40));
    title.setBounds(40, 25, 500, 45);
    contentPanel.add(title);

    JLabel subtitle = new JLabel("Browse clinics, view details, and check available services, equipment, and events.");
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    subtitle.setForeground(new Color(100, 100, 100));
    subtitle.setBounds(42, 70, 750, 30);
    contentPanel.add(subtitle);

    JPanel cardsPanel = new JPanel();
    cardsPanel.setLayout(new GridLayout(0, 2, 20, 20));
    cardsPanel.setBackground(contentPanel.getBackground());
    cardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    JScrollPane scrollPane = new JScrollPane(cardsPanel);
    scrollPane.setBounds(40, 120, 860, 500);
    scrollPane.getVerticalScrollBar().setUnitIncrement(16);
    scrollPane.setBorder(null);
    contentPanel.add(scrollPane);

    String query = "SELECT id, username, clinic_name, address, contact_number, email, "
            + "operating_hours, department, emergency_contact_number, description "
            + "FROM clinics "
            + "WHERE status = 'active' "
            + "ORDER BY clinic_name ASC";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query);
         ResultSet rs = pst.executeQuery()) {

        while (rs.next()) {
            JPanel card = createClinicCard(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("clinic_name"),
                    rs.getString("address"),
                    rs.getString("contact_number"),
                    rs.getString("email"),
                    rs.getString("operating_hours"),
                    rs.getString("department"),
                    rs.getString("emergency_contact_number"),
                    rs.getString("description")
            );

            cardsPanel.add(card);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading clinics: " + e.getMessage());
    }

    contentPanel.revalidate();
    contentPanel.repaint();
    }
    
    
    @Override
    protected void showInfo() {
        String message = "<html><body style='width:420px;'>"
                + "<center><h3>Patient Dashboard Guide</h3></center>"
                + "<b>This page is for patient users.</b><br><br>"
                + "<b>Features:</b>"
                + "<ul>"
                + "<li><b>View Hospitals:</b> Browse hospital cards and view services, equipment, and events.</li>"
                + "<li><b>View Clinics:</b> Browse clinic cards and view available services.</li>"
                + "<li><b>Set Appointment:</b> Book an appointment with a hospital or clinic.</li>"
                + "<li><b>My Appointments:</b> View active appointment status.</li>"
                + "<li><b>History:</b> View completed or cancelled appointments.</li>"
                + "<li><b>Prescriptions:</b> View prescriptions sent by doctors.</li>"
                + "<li><b>Notifications:</b> View appointment messages and updates.</li>"
                + "</ul>"
                + "<center><b>Your records are filtered using your patient username.</b></center>"
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Patient Features", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /*
    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "N/A" : value;
    }
    */
    private void showAppointmentFacilityChoice() {
        clearContent();

        JLabel title = new JLabel("Set Appointment");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 35, 500, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Choose whether you want to book from a hospital or clinic.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 80, 700, 30);
        contentPanel.add(subtitle);

        JPanel hospitalCard = createCard(40, 150, 360, 200);
        JLabel hospitalTitle = new JLabel("Book from Hospital");
        hospitalTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        hospitalTitle.setBounds(25, 25, 280, 30);
        hospitalCard.add(hospitalTitle);

        JLabel hospitalDesc = new JLabel("<html>View approved hospitals and choose one for your appointment.</html>");
        hospitalDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        hospitalDesc.setBounds(25, 65, 300, 60);
        hospitalCard.add(hospitalDesc);

        JButton btnHospital = createPrimaryButton("View Hospitals", 25, 140, 160, 38);
        btnHospital.addActionListener(e -> showHospitalCards());
        hospitalCard.add(btnHospital);

        contentPanel.add(hospitalCard);

        JPanel clinicCard = createCard(440, 150, 360, 200);
        JLabel clinicTitle = new JLabel("Book from Clinic");
        clinicTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        clinicTitle.setBounds(25, 25, 280, 30);
        clinicCard.add(clinicTitle);

        JLabel clinicDesc = new JLabel("<html>View approved clinics and choose one for your appointment.</html>");
        clinicDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        clinicDesc.setBounds(25, 65, 300, 60);
        clinicCard.add(clinicDesc);

        JButton btnClinic = createPrimaryButton("View Clinics", 25, 140, 160, 38);
        btnClinic.addActionListener(e -> showClinicCards());
        clinicCard.add(btnClinic);

        contentPanel.add(clinicCard);

        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showSymptomAssessmentPage() {
    clearContent();

    JLabel title = new JLabel("Set Appointment");
    title.setFont(new Font("Segoe UI", Font.BOLD, 30));
    title.setForeground(new Color(40, 40, 40));
    title.setBounds(40, 35, 600, 45);
    contentPanel.add(title);

    JLabel subtitle = new JLabel("Answer a few questions so MediFlow can recommend a hospital or clinic.");
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
    subtitle.setForeground(new Color(100, 100, 100));
    subtitle.setBounds(42, 80, 800, 30);
    contentPanel.add(subtitle);

    JPanel formCard = createCard(40, 140, 860, 420);
    contentPanel.add(formCard);

    JLabel lblSymptom = createSmallLabel("Main Symptom / Concern", 30, 25);
    formCard.add(lblSymptom);

    Choice choiceSymptom = new Choice();
    choiceSymptom.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    choiceSymptom.setBounds(30, 55, 360, 35);

    choiceSymptom.add("General checkup");
    choiceSymptom.add("Cough, colds, sore throat");
    choiceSymptom.add("Fever");
    choiceSymptom.add("Headache or dizziness");
    choiceSymptom.add("Stomach pain or diarrhea");
    choiceSymptom.add("Skin rash or allergy");
    choiceSymptom.add("Body pain or fatigue");
    choiceSymptom.add("Dental concern");
    choiceSymptom.add("Follow-up consultation");
    choiceSymptom.add("Laboratory or diagnostic request");
    choiceSymptom.add("Chest pain");
    choiceSymptom.add("Difficulty breathing");
    choiceSymptom.add("Severe abdominal pain");
    choiceSymptom.add("Accident, injury, or bleeding");
    choiceSymptom.add("Pregnancy-related concern");
    choiceSymptom.add("High fever with weakness");
    choiceSymptom.add("Seizure or loss of consciousness");
    choiceSymptom.add("Possible stroke symptoms");
    choiceSymptom.add("Mental health urgent concern");

    formCard.add(choiceSymptom);

    JLabel lblSeverity = createSmallLabel("Severity Level", 430, 25);
    formCard.add(lblSeverity);

    Choice choiceSeverity = new Choice();
    choiceSeverity.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    choiceSeverity.setBounds(430, 55, 250, 35);
    choiceSeverity.add("Mild");
    choiceSeverity.add("Moderate");
    choiceSeverity.add("Severe");
    choiceSeverity.add("Emergency");
    formCard.add(choiceSeverity);

    JLabel lblDuration = createSmallLabel("Duration", 30, 110);
    formCard.add(lblDuration);

    Choice choiceDuration = new Choice();
    choiceDuration.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    choiceDuration.setBounds(30, 140, 250, 35);
    choiceDuration.add("Less than 1 day");
    choiceDuration.add("1 to 3 days");
    choiceDuration.add("4 to 7 days");
    choiceDuration.add("More than 1 week");
    choiceDuration.add("Recurring / long-term");
    formCard.add(choiceDuration);

    JLabel lblDetails = createSmallLabel("Additional Details", 30, 200);
    formCard.add(lblDetails);

    JTextArea txtDetails = new JTextArea();
    txtDetails.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    txtDetails.setLineWrap(true);
    txtDetails.setWrapStyleWord(true);

    JScrollPane detailsScroll = new JScrollPane(txtDetails);
    detailsScroll.setBounds(30, 230, 780, 90);
    formCard.add(detailsScroll);

    JButton btnRecommend = createPrimaryButton("Get Recommendation", 30, 350, 210, 42);
    btnRecommend.addActionListener(e -> {
        String symptom = choiceSymptom.getSelectedItem();
        String severity = choiceSeverity.getSelectedItem();
        String duration = choiceDuration.getSelectedItem();
        String details = txtDetails.getText().trim();

        String recommended = recommendFacilityType(symptom, severity, duration, details);

        String explanation = getRecommendationExplanation(recommended, symptom, severity);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "MediFlow recommends:\n\n"
                        + recommended.toUpperCase() + "\n\n"
                        + explanation + "\n\n"
                        + "Do you want to continue?",
                "Facility Recommendation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            bookingMode = true;
            recommendedFacilityType = recommended;

            if ("Hospital".equalsIgnoreCase(recommended)) {
                setContentBackground(new Color(239, 246, 255));
                showHospitalCards();
            } else {
                setContentBackground(new Color(253, 242, 248));
                showClinicCards();
            }
        }
    });
    formCard.add(btnRecommend);

    JButton btnHospitalAnyway = createSecondaryButton("Choose Hospital", 260, 350, 180, 42);
    btnHospitalAnyway.addActionListener(e -> {
        bookingMode = true;
        recommendedFacilityType = "Hospital";
        setContentBackground(new Color(239, 246, 255));
        showHospitalCards();
    });
    formCard.add(btnHospitalAnyway);

    JButton btnClinicAnyway = createSecondaryButton("Choose Clinic", 460, 350, 180, 42);
    btnClinicAnyway.addActionListener(e -> {
        bookingMode = true;
        recommendedFacilityType = "Clinic";
        setContentBackground(new Color(253, 242, 248));
        showClinicCards();
    });
    formCard.add(btnClinicAnyway);

    JLabel note = new JLabel("<html><b>Reminder:</b> This is only a system recommendation. For life-threatening symptoms, go to the nearest hospital immediately.</html>");
    note.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    note.setForeground(new Color(120, 120, 120));
    note.setBounds(42, 585, 820, 40);
    contentPanel.add(note);

    contentPanel.revalidate();
    contentPanel.repaint();
}
    
    
    private String getRecommendationExplanation(String recommended, String symptom, String severity) {
        if ("Hospital".equalsIgnoreCase(recommended)) {
            return "A hospital is recommended because the selected symptom or severity may require wider medical support, diagnostic services, or emergency care.";
        }

        return "A clinic is recommended because the selected symptom appears suitable for outpatient consultation or non-emergency care.";
    }
    
    private String recommendFacilityType(String symptom, String severity, String duration, String details) {
    String text = (symptom + " " + severity + " " + duration + " " + details).toLowerCase();

    if (severity.equalsIgnoreCase("Emergency") || severity.equalsIgnoreCase("Severe")) {
        return "Hospital";
    }

    if (text.contains("chest pain")
            || text.contains("difficulty breathing")
            || text.contains("shortness of breath")
            || text.contains("accident")
            || text.contains("injury")
            || text.contains("bleeding")
            || text.contains("seizure")
            || text.contains("loss of consciousness")
            || text.contains("stroke")
            || text.contains("weakness on one side")
            || text.contains("severe abdominal pain")
            || text.contains("high fever")
            || text.contains("dehydration")
            || text.contains("pregnancy")
            || text.contains("laboratory")
            || text.contains("diagnostic")
            || text.contains("x-ray")
            || text.contains("ultrasound")
            || text.contains("ct scan")) {
        return "Hospital";
    }

    if (text.contains("more than 1 week") && severity.equalsIgnoreCase("Moderate")) {
        return "Hospital";
    }

    return "Clinic";
}
    
    
    private void showAppointmentBookingForm(String facilityType, String facilityUsername, String facilityName) {
    clearContent();

    JLabel title = new JLabel("Book Appointment");
    title.setFont(new Font("Segoe UI", Font.BOLD, 30));
    title.setForeground(new Color(40, 40, 40));
    title.setBounds(40, 25, 600, 45);
    contentPanel.add(title);

    JLabel subtitle = new JLabel("Booking for: " + facilityName);
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
    subtitle.setForeground(new Color(100, 100, 100));
    subtitle.setBounds(42, 70, 800, 30);
    contentPanel.add(subtitle);

    JPanel formCard = createCard(40, 120, 860, 500);
    contentPanel.add(formCard);

    JLabel lblType = createSmallLabel("Appointment Type", 30, 25);
    formCard.add(lblType);

    Choice choiceType = new Choice();
    choiceType.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    choiceType.setBounds(30, 55, 250, 35);
    choiceType.add("Consultation");
    choiceType.add("Follow-up Checkup");
    choiceType.add("Laboratory Test");
    choiceType.add("Medical Certificate");
    choiceType.add("Emergency Consultation");
    formCard.add(choiceType);

    JLabel lblDoctor = createSmallLabel("Choose Doctor", 320, 25);
    formCard.add(lblDoctor);

    JComboBox<DoctorItem> cmbDoctor = new JComboBox<>();
    cmbDoctor.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    cmbDoctor.setBounds(320, 55, 480, 38);
    formCard.add(cmbDoctor);

    JLabel lblSchedule = createSmallLabel("Preferred Date and Time", 30, 115);
    formCard.add(lblSchedule);

    DateTimeChooserPanel dateTimeChooser = new DateTimeChooserPanel();
    dateTimeChooser.setBounds(30, 145, 430, 90);
    formCard.add(dateTimeChooser);

    JLabel lblFee = createSmallLabel("Consultation Fee", 500, 115);
    formCard.add(lblFee);

    JLabel lblFeeValue = new JLabel("PHP 0.00");
    lblFeeValue.setFont(new Font("Segoe UI", Font.BOLD, 18));
    lblFeeValue.setForeground(new Color(102, 81, 183));
    lblFeeValue.setBounds(500, 145, 250, 35);
    formCard.add(lblFeeValue);

    JLabel lblPayment = createSmallLabel("Payment Method", 500, 190);
    formCard.add(lblPayment);

    Choice choicePayment = new Choice();
    choicePayment.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    choicePayment.setBounds(500, 220, 250, 35);
    formCard.add(choicePayment);

    JLabel lblReason = createSmallLabel("Reason for Visit / Symptoms", 30, 260);
    formCard.add(lblReason);

    JTextArea txtReason = new JTextArea();
    txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    txtReason.setLineWrap(true);
    txtReason.setWrapStyleWord(true);

    JScrollPane reasonScroll = new JScrollPane(txtReason);
    reasonScroll.setBounds(30, 290, 370, 90);
    formCard.add(reasonScroll);

    JLabel lblHistory = createSmallLabel("Medical History", 430, 260);
    formCard.add(lblHistory);

    JTextArea txtHistory = new JTextArea();
    txtHistory.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    txtHistory.setLineWrap(true);
    txtHistory.setWrapStyleWord(true);

    JScrollPane historyScroll = new JScrollPane(txtHistory);
    historyScroll.setBounds(430, 290, 370, 90);
    formCard.add(historyScroll);

    JButton btnSubmit = createPrimaryButton("Submit Appointment", 30, 420, 250, 42);
    formCard.add(btnSubmit);

    JButton btnBack = createSecondaryButton("Back to Facilities", 300, 420, 180, 42);
    btnBack.addActionListener(e -> {
        if (facilityType.equalsIgnoreCase("Hospital")) {
            showHospitalCards();
        } else {
            showClinicCards();
        }
    });
    formCard.add(btnBack);

    loadDoctorsForFacility(cmbDoctor, facilityType, facilityUsername);

    cmbDoctor.addActionListener(e -> updateDoctorPaymentOptions(cmbDoctor, choicePayment, lblFeeValue));

    if (cmbDoctor.getItemCount() > 0) {
        cmbDoctor.setSelectedIndex(0);
        updateDoctorPaymentOptions(cmbDoctor, choicePayment, lblFeeValue);
    }

    btnSubmit.addActionListener(e -> submitAppointmentBooking(
            facilityType,
            facilityUsername,
            facilityName,
            choiceType.getSelectedItem(),
            (DoctorItem) cmbDoctor.getSelectedItem(),
            dateTimeChooser,
            choicePayment.getSelectedItem(),
            txtReason.getText().trim(),
            txtHistory.getText().trim()
    ));

    contentPanel.revalidate();
    contentPanel.repaint();
    }
}
