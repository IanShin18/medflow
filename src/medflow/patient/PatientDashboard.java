/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.patient;

import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import medflow.components.DashboardFrame;
import medflow.components.DateTimeChooserPanel;
import medflow.components.UITheme;
import medflow.database.DBConnection;
import medflow.session.AppSession;
import medflow.components.UniversalEditProfileDialog;
import medflow.components.MapPickerDialog;
import medflow.components.AppUIConfig;

public class PatientDashboard extends DashboardFrame {

    private JButton btnHome;
    private JButton btnNotifications;

    private List<SymptomItem> currentSelectedSymptoms = new ArrayList<>();
    private String currentRecommendedSpecialization = "";
    private String currentAdditionalSymptomDetails = "";

    public PatientDashboard() {
        super("MediFlow - Patient Dashboard", "Patient Dashboard",
                UITheme.PATIENT_PRIMARY, UITheme.PATIENT_DARK);

        buildSidebar();

        setActiveSidebarButton(btnHome);
        setContentBackground(new Color(248, 245, 255));
        showHomeContent();
        updateNotificationButtonText();
    }

    private void buildSidebar() {
        btnHome = addSidebarButton("  Home");
        JButton btnAppointment = addSidebarButton("  Set Appointment");
        JButton btnClinics = addSidebarButton("  Browse Clinics");
        JButton btnViewAppointments = addSidebarButton("  My Appointments");
        JButton btnHistory = addSidebarButton("  Appointment History");
        JButton btnPrescriptions = addSidebarButton("  Prescriptions");
        JButton btnEditProfile = addSidebarButton("  Edit Profile");
        btnNotifications = addSidebarButton("  Notifications");

        btnHome.addActionListener(e -> {
            setActiveSidebarButton(btnHome);
            setContentBackground(new Color(248, 245, 255));
            showHomeContent();
        });

        btnAppointment.addActionListener(e -> {
            setActiveSidebarButton(btnAppointment);
            setContentBackground(new Color(240, 249, 255));
            showSymptomAssessmentPage();
        });

        btnClinics.addActionListener(e -> {
            setActiveSidebarButton(btnClinics);
            setContentBackground(new Color(253, 242, 248));
            showClinicCards(false, "");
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
        
        btnEditProfile.addActionListener(e -> {
            setActiveSidebarButton(btnEditProfile);
            setContentBackground(new Color(245, 245, 245));
            UniversalEditProfileDialog.show(this);
        });
    }


    private JLabel addPatientInnerPageBackground(String imagePath, String placeholderText) {
        JLabel pageBg = AppUIConfig.createBackgroundOrPlaceholder(
                imagePath,
                950,
                660,
                placeholderText,
                new Color(248, 245, 255),
                new Color(180, 170, 210)
        );

        pageBg.setBounds(0, 0, 950, 660);
        contentPanel.add(pageBg);
        contentPanel.setComponentZOrder(pageBg, contentPanel.getComponentCount() - 1);

        return pageBg;
    }

    private void showHomeContent() {
        clearContent();

        JLabel homeBg = AppUIConfig.createBackgroundOrPlaceholder(
                AppUIConfig.PATIENT_HOME_BG,
                950,
                660,
                "PATIENT DASHBOARD HOME BACKGROUND PLACEHOLDER",
                new Color(248, 245, 255),
                new Color(180, 170, 210)
        );
        homeBg.setBounds(0, 0, 950, 660);
        contentPanel.add(homeBg);

        JLabel banner = AppUIConfig.createImageOrPlaceholder(
                AppUIConfig.PATIENT_HOME_BANNER,
                860,
                150,
                "PATIENT HOME BANNER PLACEHOLDER"
        );
        banner.setBounds(40, 30, 860, 150);
        contentPanel.add(banner);

        JLabel title = new JLabel("Welcome to MediFlow");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(65, 55, 600, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Clinic-based appointment booking, notifications, prescriptions, and appointment records.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(90, 90, 100));
        subtitle.setBounds(67, 100, 790, 30);
        contentPanel.add(subtitle);

        JPanel card1 = createHomeActionCard(
                40,
                215,
                "Book Appointment",
                "Choose symptoms first, then select a clinic and doctor.",
                "Start",
                AppUIConfig.ICON_SET_APPOINTMENT
        );
        JButton c1Btn = (JButton) card1.getClientProperty("actionButton");
        c1Btn.addActionListener(e -> showSymptomAssessmentPage());
        contentPanel.add(card1);

        JPanel card2 = createHomeActionCard(
                330,
                215,
                "Browse Clinics",
                "View clinics, services, equipment, and events.",
                "Browse",
                AppUIConfig.ICON_BROWSE_CLINICS
        );
        JButton c2Btn = (JButton) card2.getClientProperty("actionButton");
        c2Btn.addActionListener(e -> showClinicCards(false, ""));
        contentPanel.add(card2);

        JPanel card3 = createHomeActionCard(
                620,
                215,
                "Notifications",
                "View appointment updates, prescriptions, and clinic messages.",
                "View",
                AppUIConfig.ICON_NOTIFICATIONS
        );
        JButton c3Btn = (JButton) card3.getClientProperty("actionButton");
        c3Btn.addActionListener(e -> showNotificationsDialog());
        contentPanel.add(card3);

        JPanel card4 = createHomeActionCard(
                40,
                430,
                "My Appointments",
                "Track pending requests and approved appointments.",
                "Open",
                AppUIConfig.ICON_MY_APPOINTMENTS
        );
        JButton c4Btn = (JButton) card4.getClientProperty("actionButton");
        c4Btn.addActionListener(e -> showMyAppointments());
        contentPanel.add(card4);

        JPanel card5 = createHomeActionCard(
                330,
                430,
                "Prescriptions",
                "View RX prescriptions sent by your doctor.",
                "View RX",
                AppUIConfig.ICON_PRESCRIPTIONS
        );
        JButton c5Btn = (JButton) card5.getClientProperty("actionButton");
        c5Btn.addActionListener(e -> showPatientPrescriptions());
        contentPanel.add(card5);

        JPanel card6 = createHomeActionCard(
                620,
                430,
                "History",
                "Review completed, cancelled, and rejected appointments.",
                "View",
                AppUIConfig.ICON_HISTORY
        );
        JButton c6Btn = (JButton) card6.getClientProperty("actionButton");
        c6Btn.addActionListener(e -> showPatientAppointmentHistory());
        contentPanel.add(card6);

        contentPanel.setComponentZOrder(homeBg, contentPanel.getComponentCount() - 1);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createHomeActionCard(int x, int y, String titleText, String descText, String buttonText, String iconPath) {
        JPanel card = createCard(x, y, 260, 190);

        JLabel icon = AppUIConfig.createIconOrDot(iconPath, 42, 42, new Color(102, 81, 183));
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

        JButton btn = createPrimaryButton(buttonText, 20, 145, 100, 32);
        card.add(btn);
        card.putClientProperty("actionButton", btn);

        return card;
    }


    private void showSymptomAssessmentPage() {
        clearContent();
        addPatientInnerPageBackground(
                AppUIConfig.PATIENT_SET_APPOINTMENT_BG,
                "PATIENT SET APPOINTMENT BACKGROUND PLACEHOLDER"
        );
        currentSelectedSymptoms.clear();
        currentRecommendedSpecialization = "";
        currentAdditionalSymptomDetails = "";

        JLabel title = new JLabel("Set Appointment");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 600, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Select symptoms, severity, and number of days. MediFlow will recommend the best clinic specialization.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 850, 30);
        contentPanel.add(subtitle);

        JButton btnSetLocation = createSecondaryButton("Set / Update My Location", 690, 35, 210, 32);
        btnSetLocation.addActionListener(e -> openPatientLocationPicker());
        contentPanel.add(btnSetLocation);

        JPanel formCard = createCard(40, 115, 860, 500);
        contentPanel.add(formCard);

        JLabel lblSymptoms = createSmallLabel("Symptoms / Concerns with Severity and Duration", 25, 20);
        formCard.add(lblSymptoms);

        JPanel checkPanel = new JPanel();
        checkPanel.setLayout(new GridLayout(0, 1, 6, 6));
        checkPanel.setBackground(Color.WHITE);
        checkPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        List<SymptomItem> symptomItems = loadSymptoms();
        for (SymptomItem item : symptomItems) {
            JPanel row = new JPanel(null);
            row.setPreferredSize(new Dimension(760, 42));
            row.setBackground(Color.WHITE);
            row.setBorder(BorderFactory.createLineBorder(new Color(235, 235, 235)));

            JCheckBox chk = new JCheckBox(item.symptomName);
            chk.setBackground(Color.WHITE);
            chk.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            chk.setBounds(10, 7, 280, 28);
            item.checkBox = chk;
            row.add(chk);

            JComboBox<String> cmbSeverity = new JComboBox<>();
            cmbSeverity.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            cmbSeverity.addItem("Mild");
            cmbSeverity.addItem("Moderate");
            cmbSeverity.addItem("Severe");
            cmbSeverity.addItem("Urgent");
            if (item.severityTag != null && item.severityTag.toLowerCase().contains("urgent")) {
                cmbSeverity.setSelectedItem("Urgent");
            } else {
                cmbSeverity.setSelectedItem("Mild");
            }
            cmbSeverity.setBounds(310, 7, 130, 28);
            item.severityCombo = cmbSeverity;
            row.add(cmbSeverity);

            JLabel lblDays = new JLabel("Days:");
            lblDays.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblDays.setBounds(465, 8, 45, 24);
            row.add(lblDays);

            JTextField txtDays = new JTextField("1");
            txtDays.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            txtDays.setBounds(510, 7, 55, 28);
            item.daysField = txtDays;
            row.add(txtDays);

            JLabel lblRecommended = new JLabel("→ " + safe(item.recommendedSpecialization));
            lblRecommended.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lblRecommended.setForeground(new Color(100, 100, 100));
            lblRecommended.setBounds(585, 8, 175, 24);
            row.add(lblRecommended);

            checkPanel.add(row);
        }

        JScrollPane symptomScroll = new JScrollPane(checkPanel);
        symptomScroll.setBounds(25, 50, 805, 250);
        symptomScroll.getVerticalScrollBar().setUnitIncrement(16);
        formCard.add(symptomScroll);

        JLabel lblDetails = createSmallLabel("Additional Details", 25, 320);
        formCard.add(lblDetails);

        JTextArea txtDetails = new JTextArea();
        txtDetails.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtDetails.setLineWrap(true);
        txtDetails.setWrapStyleWord(true);

        JScrollPane detailsScroll = new JScrollPane(txtDetails);
        detailsScroll.setBounds(25, 350, 805, 70);
        formCard.add(detailsScroll);

        JButton btnContinue = createPrimaryButton("Recommend Clinics", 25, 445, 210, 38);
        btnContinue.addActionListener(e -> {
            currentSelectedSymptoms.clear();

            for (SymptomItem item : symptomItems) {
                if (item.checkBox != null && item.checkBox.isSelected()) {
                    item.selectedSeverity = item.severityCombo == null ? "Mild" : item.severityCombo.getSelectedItem().toString();
                    item.durationDays = normalizeDays(item.daysField == null ? "1" : item.daysField.getText());
                    currentSelectedSymptoms.add(item);
                }
            }

            if (currentSelectedSymptoms.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select at least one symptom or concern.");
                return;
            }

            currentAdditionalSymptomDetails = txtDetails.getText().trim();
            currentRecommendedSpecialization = getRecommendedSpecialization(currentSelectedSymptoms);
            boolean hasUrgent = hasUrgentSymptom(currentSelectedSymptoms);

            String message = "Recommended specialization:\n\n"
                    + safe(currentRecommendedSpecialization)
                    + "\n\nSelected symptoms:\n"
                    + getSelectedSymptomsText(currentSelectedSymptoms);

            if (hasUrgent) {
                message += "\n\nReminder: Some selected symptoms are marked urgent. For life-threatening symptoms, go to the nearest emergency facility immediately.";
            }

            if (!currentAdditionalSymptomDetails.isEmpty()) {
                message += "\n\nAdditional Details:\n" + currentAdditionalSymptomDetails;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    message + "\n\nContinue to clinic selection?",
                    "MediFlow Recommendation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                setContentBackground(new Color(253, 242, 248));
                showClinicCards(true, currentRecommendedSpecialization);
            }
        });
        formCard.add(btnContinue);

        JButton btnBrowseAll = createSecondaryButton("Browse All Clinics", 255, 445, 180, 38);
        btnBrowseAll.addActionListener(e -> showClinicCards(true, ""));
        formCard.add(btnBrowseAll);

        JLabel note = new JLabel("<html><b>Note:</b> MediFlow provides clinic recommendations only. It is not a medical diagnosis.</html>");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        note.setForeground(new Color(120, 120, 120));
        note.setBounds(42, 625, 850, 30);
        contentPanel.add(note);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private List<SymptomItem> loadSymptoms() {
        List<SymptomItem> list = new ArrayList<>();
        String query = "SELECT id, symptom_name, recommended_specialization, severity_tag "
                + "FROM symptom_masterlist WHERE is_active = 1 ORDER BY symptom_name ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                list.add(new SymptomItem(
                        rs.getInt("id"),
                        rs.getString("symptom_name"),
                        rs.getString("recommended_specialization"),
                        rs.getString("severity_tag")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (list.isEmpty()) {
            list.add(new SymptomItem(0, "General checkup", "General Medicine", "Non-Emergency"));
            list.add(new SymptomItem(0, "Fever", "General Medicine", "Non-Emergency"));
            list.add(new SymptomItem(0, "Cough", "Pulmonology", "Non-Emergency"));
            list.add(new SymptomItem(0, "Chest pain", "Cardiology", "Urgent"));
            list.add(new SymptomItem(0, "Child checkup", "Pediatrics", "Non-Emergency"));
        }

        return list;
    }

    private String getRecommendedSpecialization(List<SymptomItem> symptoms) {
        LinkedHashSet<String> specs = new LinkedHashSet<>();

        for (SymptomItem item : symptoms) {
            if (item.recommendedSpecialization != null && !item.recommendedSpecialization.trim().isEmpty()) {
                specs.add(item.recommendedSpecialization.trim());
            }
        }

        if (specs.isEmpty()) {
            return "General Medicine";
        }

        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (String spec : specs) {
            if (count > 0) {
                sb.append(", ");
            }
            sb.append(spec);
            count++;
            if (count >= 3) {
                break;
            }
        }
        return sb.toString();
    }

    private boolean hasUrgentSymptom(List<SymptomItem> symptoms) {
        for (SymptomItem item : symptoms) {
            if ((item.selectedSeverity != null && item.selectedSeverity.toLowerCase().contains("urgent"))
                    || (item.severityTag != null && item.severityTag.toLowerCase().contains("urgent"))) {
                return true;
            }
        }
        return false;
    }

    private String getSelectedSymptomsText(List<SymptomItem> symptoms) {
        StringBuilder sb = new StringBuilder();
        for (SymptomItem item : symptoms) {
            String severity = item.selectedSeverity == null || item.selectedSeverity.trim().isEmpty()
                    ? safe(item.severityTag)
                    : item.selectedSeverity;
            String days = item.durationDays == null || item.durationDays.trim().isEmpty()
                    ? "1"
                    : item.durationDays;

            sb.append("- ")
                    .append(item.symptomName)
                    .append(" | Severity: ").append(severity)
                    .append(" | Duration: ").append(days).append(" day(s)")
                    .append(" | Recommended: ").append(safe(item.recommendedSpecialization))
                    .append("\n");
        }
        return sb.toString();
    }

    private String normalizeDays(String text) {
        try {
            int value = Integer.parseInt(text == null ? "1" : text.trim());
            if (value <= 0) {
                return "1";
            }
            if (value > 365) {
                return "365";
            }
            return String.valueOf(value);
        } catch (Exception e) {
            return "1";
        }
    }

    private void openPatientLocationPicker() {
        PatientLocation current = getPatientLocation();
        double startLat = current.hasLocation ? current.latitude : 10.3157;
        double startLng = current.hasLocation ? current.longitude : 123.8854;

        MapPickerDialog.show(this, startLat, startLng, (lat, lng) -> {
            savePatientLocation(lat, lng);
            JOptionPane.showMessageDialog(this,
                    "Location saved successfully.\n\nLatitude: " + String.format("%.6f", lat)
                            + "\nLongitude: " + String.format("%.6f", lng));
        });
    }

    private void savePatientLocation(double latitude, double longitude) {
        String update = "UPDATE patient_profiles SET latitude = ?, longitude = ? WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(update)) {

            pst.setDouble(1, latitude);
            pst.setDouble(2, longitude);
            pst.setString(3, AppSession.loggedInUsername);
            pst.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error saving patient location: " + e.getMessage());
        }
    }

    private PatientLocation getPatientLocation() {
        String query = "SELECT latitude, longitude FROM patient_profiles WHERE username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                double lat = rs.getDouble("latitude");
                double lng = rs.getDouble("longitude");
                boolean hasLocation = !rs.wasNull() && lat != 0 && lng != 0;
                return new PatientLocation(lat, lng, hasLocation);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return new PatientLocation(0, 0, false);
    }

    private double calculateDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        final double earthRadiusKm = 6371.0;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return earthRadiusKm * c;
    }

    private void showClinicCards(boolean bookingMode, String specializationFilter) {
        clearContent();

        addPatientInnerPageBackground(
                bookingMode ? AppUIConfig.PATIENT_RECOMMENDED_CLINICS_BG : AppUIConfig.PATIENT_BROWSE_CLINICS_BG,
                bookingMode ? "PATIENT RECOMMENDED CLINICS BACKGROUND PLACEHOLDER" : "PATIENT BROWSE CLINICS BACKGROUND PLACEHOLDER"
        );

        JLabel title = new JLabel(bookingMode ? "Recommended Clinics" : "Available Clinics");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 600, 45);
        contentPanel.add(title);

        String subText = bookingMode
                ? "Choose how clinic cards are arranged, then select a clinic to book your appointment."
                : "Browse clinic profiles, services, equipment, and events.";

        JLabel subtitle = new JLabel(subText);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 850, 30);
        contentPanel.add(subtitle);

        JTextField txtSearch = createSmallTextField(40, 105, 280);
        contentPanel.add(txtSearch);

        Choice choiceSort = new Choice();
        choiceSort.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        if (bookingMode) {
            choiceSort.add("Recommended First");
            choiceSort.add("Nearest First");
            choiceSort.add("Alphabetical A-Z");
        } else {
            choiceSort.add("Nearest First");
            choiceSort.add("Alphabetical A-Z");
        }

        choiceSort.setBounds(335, 110, 165, 30);
        contentPanel.add(choiceSort);

        JButton btnSearch = createPrimaryButton("Search", 515, 105, 100, 36);
        contentPanel.add(btnSearch);

        JButton btnShowAll = createSecondaryButton("Show All", 630, 105, 100, 36);
        contentPanel.add(btnShowAll);

        JButton btnSetLocation = createSecondaryButton("Set Location", 745, 105, 155, 36);
        btnSetLocation.addActionListener(e -> openPatientLocationPicker());
        contentPanel.add(btnSetLocation);

        JPanel cardsPanel = new JPanel();
        cardsPanel.setLayout(new GridLayout(0, 2, 20, 20));
        cardsPanel.setBackground(contentPanel.getBackground());
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(cardsPanel);
        scrollPane.setBounds(40, 155, 860, 465);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);
        contentPanel.add(scrollPane);

        Runnable loader = () -> loadClinicCards(cardsPanel, bookingMode, specializationFilter,
                txtSearch.getText().trim(), choiceSort.getSelectedItem());

        btnSearch.addActionListener(e -> loader.run());
        choiceSort.addItemListener(e -> loader.run());
        btnShowAll.addActionListener(e -> {
            txtSearch.setText("");
            loadClinicCards(cardsPanel, bookingMode, "", "", choiceSort.getSelectedItem());
        });

        loader.run();

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void loadClinicCards(JPanel cardsPanel, boolean bookingMode, String specializationFilter, String searchText, String sortMode) {
        cardsPanel.removeAll();

        PatientLocation patientLocation = getPatientLocation();
        List<ClinicCardData> clinics = new ArrayList<>();

        StringBuilder query = new StringBuilder();
        query.append("SELECT id, username, clinic_name, clinic_type, specialization, address, contact_number, email, ")
                .append("operating_hours, department, emergency_contact_number, description, latitude, longitude ")
                .append("FROM clinics WHERE status = 'active' ");

        List<String> params = new ArrayList<>();

        if (searchText != null && !searchText.trim().isEmpty()) {
            query.append("AND (clinic_name LIKE ? OR clinic_type LIKE ? OR specialization LIKE ? OR address LIKE ? OR department LIKE ?) ");
            String like = "%" + searchText.trim() + "%";
            for (int i = 0; i < 5; i++) {
                params.add(like);
            }
        }

        query.append("ORDER BY clinic_name ASC");

        String specKey = getPrimarySpecializationKey(specializationFilter);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query.toString())) {

            for (int i = 0; i < params.size(); i++) {
                pst.setString(i + 1, params.get(i));
            }

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                double clinicLat = rs.getDouble("latitude");
                double clinicLng = rs.getDouble("longitude");
                boolean clinicHasLocation = clinicLat != 0 && clinicLng != 0;

                double distanceKm = Double.MAX_VALUE;
                if (patientLocation.hasLocation && clinicHasLocation) {
                    distanceKm = calculateDistanceKm(patientLocation.latitude, patientLocation.longitude, clinicLat, clinicLng);
                }

                String combined = (safe(rs.getString("specialization")) + " "
                        + safe(rs.getString("department")) + " "
                        + safe(rs.getString("clinic_type")) + " "
                        + safe(rs.getString("description"))).toLowerCase();

                boolean matchesRecommendation = specKey == null || specKey.trim().isEmpty()
                        || combined.contains(specKey.toLowerCase());

                clinics.add(new ClinicCardData(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("clinic_name"),
                        rs.getString("clinic_type"),
                        rs.getString("specialization"),
                        rs.getString("address"),
                        rs.getString("contact_number"),
                        rs.getString("email"),
                        rs.getString("operating_hours"),
                        rs.getString("department"),
                        rs.getString("emergency_contact_number"),
                        rs.getString("description"),
                        clinicLat,
                        clinicLng,
                        clinicHasLocation,
                        distanceKm,
                        matchesRecommendation
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading clinics: " + e.getMessage());
            return;
        }

        if (clinics.isEmpty()) {
            JLabel noData = new JLabel("No clinic records found for the current filter.");
            noData.setFont(new Font("Segoe UI", Font.BOLD, 16));
            noData.setForeground(new Color(100, 100, 100));
            cardsPanel.add(noData);
            cardsPanel.revalidate();
            cardsPanel.repaint();
            return;
        }

        sortClinics(clinics, sortMode);

        for (ClinicCardData clinic : clinics) {
            cardsPanel.add(createClinicCard(clinic, bookingMode, false));
        }

        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private void sortClinics(List<ClinicCardData> clinics, String sortMode) {
        if (sortMode == null) {
            sortMode = "Recommended First";
        }

        if (sortMode.equalsIgnoreCase("Nearest First")) {
            clinics.sort(Comparator
                    .comparingDouble((ClinicCardData c) -> c.distanceKm)
                    .thenComparing(c -> safe(c.name).toLowerCase()));
            return;
        }

        if (sortMode.equalsIgnoreCase("Alphabetical A-Z")) {
            clinics.sort(Comparator.comparing(c -> safe(c.name).toLowerCase()));
            return;
        }

        clinics.sort(Comparator
                .comparing((ClinicCardData c) -> !c.matchesRecommendation)
                .thenComparingDouble(c -> c.distanceKm)
                .thenComparing(c -> safe(c.name).toLowerCase()));
    }

    private JPanel createSectionHeader(String text) {
        JPanel panel = new JPanel(null);
        panel.setPreferredSize(new Dimension(400, 45));
        panel.setBackground(contentPanel.getBackground());

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setForeground(new Color(102, 81, 183));
        label.setBounds(5, 8, 380, 30);
        panel.add(label);

        return panel;
    }

    private String getPrimarySpecializationKey(String specializationFilter) {
        if (specializationFilter == null || specializationFilter.trim().isEmpty()) {
            return "";
        }

        String value = specializationFilter.split(",")[0].trim();
        value = value.split("/")[0].trim();

        if (value.equalsIgnoreCase("General Medicine")) {
            return "General";
        }
        return value;
    }

    private JPanel createClinicCard(ClinicCardData clinic, boolean bookingMode, boolean highlightedRecommendation) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(430, bookingMode ? 465 : 420));
        card.setBackground(highlightedRecommendation ? new Color(250, 245, 255) : Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(highlightedRecommendation ? new Color(102, 81, 183) : new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblName = new JLabel("<html><b>" + safe(clinic.name) + "</b></html>");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblName.setForeground(new Color(0, 100, 100));
        lblName.setBounds(20, 12, 380, 42);
        card.add(lblName);

        JLabel lblMatch = new JLabel(highlightedRecommendation || clinic.matchesRecommendation ? "Recommended Match" : "General Clinic Option");
        lblMatch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMatch.setForeground(clinic.matchesRecommendation ? new Color(22, 163, 74) : new Color(100, 100, 100));
        lblMatch.setBounds(20, 55, 180, 22);
        card.add(lblMatch);

        JLabel lblDistance = new JLabel(getDistanceText(clinic));
        lblDistance.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblDistance.setForeground(new Color(217, 119, 6));
        lblDistance.setBounds(215, 55, 190, 22);
        card.add(lblDistance);

        JLabel lblType = new JLabel("Type: " + safe(clinic.clinicType));
        lblType.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblType.setBounds(20, 80, 390, 22);
        card.add(lblType);

        JLabel lblSpec = new JLabel("Specialization: " + safe(clinic.specialization));
        lblSpec.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSpec.setBounds(20, 105, 390, 22);
        card.add(lblSpec);

        JLabel lblAddress = new JLabel("<html>Location: " + safe(clinic.address) + "</html>");
        lblAddress.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblAddress.setBounds(20, 130, 390, 40);
        card.add(lblAddress);

        JLabel lblContact = new JLabel("Contact: " + safe(clinic.contact));
        lblContact.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblContact.setBounds(20, 175, 350, 22);
        card.add(lblContact);

        JLabel lblHours = new JLabel("Hours: " + safe(clinic.hours));
        lblHours.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblHours.setBounds(20, 200, 350, 22);
        card.add(lblHours);

        JTextArea txtDesc = new JTextArea(safe(clinic.description));
        txtDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setEditable(false);
        txtDesc.setBackground(card.getBackground());
        txtDesc.setBounds(20, 230, 390, 55);
        card.add(txtDesc);

        JButton btnDetails = createPrimaryButton("Details", 20, 300, 185, 32);
        btnDetails.addActionListener(e -> showClinicDetails(clinic.name, clinic.clinicType, clinic.specialization, clinic.address,
                clinic.contact, clinic.email, clinic.hours, clinic.department, clinic.emergency, clinic.description));
        card.add(btnDetails);

        JButton btnServices = createPrimaryButton("Services", 215, 300, 195, 32);
        btnServices.addActionListener(e -> showServicesPopup(clinic.username, clinic.name));
        card.add(btnServices);

        JButton btnEquip = createPrimaryButton("Equipment", 20, 338, 185, 32);
        btnEquip.addActionListener(e -> showEquipmentPopup(clinic.username, clinic.name));
        card.add(btnEquip);

        JButton btnEvents = createPrimaryButton("Events", 215, 338, 195, 32);
        btnEvents.addActionListener(e -> showEventsPopup(clinic.username, clinic.name));
        card.add(btnEvents);

        if (bookingMode) {
            JButton btnBook = createPrimaryButton("Book Appointment", 20, 380, 390, 38);
            btnBook.addActionListener(e -> showAppointmentBookingForm(clinic.username, clinic.name));
            card.add(btnBook);
        }

        return card;
    }

    private String getDistanceText(ClinicCardData clinic) {
        if (clinic.distanceKm == Double.MAX_VALUE) {
            if (!clinic.hasLocation) {
                return "Clinic location not set";
            }
            return "Set your location";
        }
        return String.format("%.2f km away", clinic.distanceKm);
    }

    private void showClinicDetails(String name, String clinicType, String specialization, String address,
                                   String contact, String email, String hours, String department,
                                   String emergency, String description) {
        String message = "<html><body style='width:450px;'>"
                + "<center><h2>" + safe(name) + "</h2></center>"
                + "<b>Clinic Type:</b> " + safe(clinicType) + "<br>"
                + "<b>Specialization:</b> " + safe(specialization) + "<br><br>"
                + "<b>Address:</b><br>" + safe(address) + "<br><br>"
                + "<b>Contact Number:</b> " + safe(contact) + "<br>"
                + "<b>Email:</b> " + safe(email) + "<br>"
                + "<b>Operating Hours:</b> " + safe(hours) + "<br>"
                + "<b>Emergency Contact:</b> " + safe(emergency) + "<br><br>"
                + "<b>Department / Service Area:</b><br>" + safe(department) + "<br><br>"
                + "<b>Description:</b><br>" + safe(description)
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Clinic Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showAppointmentBookingForm(String clinicUsername, String clinicName) {
        clearContent();

        addPatientInnerPageBackground(
                AppUIConfig.PATIENT_BOOK_APPOINTMENT_BG,
                "PATIENT BOOK APPOINTMENT BACKGROUND PLACEHOLDER"
        );

        JLabel title = new JLabel("Book Appointment");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 20, 600, 40);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Clinic: " + clinicName);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 60, 800, 25);
        contentPanel.add(subtitle);

        JPanel formCard = createCard(40, 95, 860, 520);
        contentPanel.add(formCard);

        JLabel lblBookingFor = createSmallLabel("Booking For", 25, 15);
        formCard.add(lblBookingFor);

        Choice choiceBookingFor = new Choice();
        choiceBookingFor.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        choiceBookingFor.add("SELF");
        choiceBookingFor.add("OTHER");
        choiceBookingFor.setBounds(25, 42, 180, 32);
        formCard.add(choiceBookingFor);

        JLabel lblType = createSmallLabel("Appointment Type", 230, 15);
        formCard.add(lblType);

        Choice choiceType = new Choice();
        choiceType.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        choiceType.add("Consultation");
        choiceType.add("Follow-up Checkup");
        choiceType.add("Medical Certificate");
        choiceType.add("Laboratory Request");
        choiceType.setBounds(230, 42, 220, 32);
        formCard.add(choiceType);

        JLabel lblDoctor = createSmallLabel("Doctor", 480, 15);
        formCard.add(lblDoctor);

        JComboBox<DoctorItem> cmbDoctor = new JComboBox<>();
        cmbDoctor.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbDoctor.setBounds(480, 42, 340, 34);
        formCard.add(cmbDoctor);

        JLabel lblMode = createSmallLabel("Consultation Mode", 25, 88);
        formCard.add(lblMode);

        Choice choiceMode = new Choice();
        choiceMode.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        choiceMode.setBounds(25, 115, 220, 32);
        formCard.add(choiceMode);

        JLabel lblPayment = createSmallLabel("Payment Method", 280, 88);
        formCard.add(lblPayment);

        Choice choicePayment = new Choice();
        choicePayment.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        choicePayment.setBounds(280, 115, 250, 32);
        formCard.add(choicePayment);

        JLabel lblFee = createSmallLabel("Consultation Fee", 560, 88);
        formCard.add(lblFee);

        JLabel lblFeeValue = new JLabel("PHP 0.00");
        lblFeeValue.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblFeeValue.setForeground(new Color(102, 81, 183));
        lblFeeValue.setBounds(560, 115, 250, 32);
        formCard.add(lblFeeValue);

        JLabel lblSchedule = createSmallLabel("Preferred Date and Time", 25, 160);
        formCard.add(lblSchedule);

        DateTimeChooserPanel dateTimeChooser = new DateTimeChooserPanel();
        dateTimeChooser.setBounds(25, 188, 430, 90);
        formCard.add(dateTimeChooser);

        JLabel lblBeneficiary = createSmallLabel("Beneficiary Name / Contact", 480, 160);
        formCard.add(lblBeneficiary);

        JTextField txtBeneficiaryName = createSmallTextField(480, 188, 160);
        formCard.add(txtBeneficiaryName);

        JTextField txtBeneficiaryContact = createSmallTextField(655, 188, 165);
        formCard.add(txtBeneficiaryContact);

        lblBeneficiary.setVisible(false);
        txtBeneficiaryName.setVisible(false);
        txtBeneficiaryContact.setVisible(false);

        choiceBookingFor.addItemListener(e -> {
            boolean bookingOther = "OTHER".equalsIgnoreCase(choiceBookingFor.getSelectedItem());
            lblBeneficiary.setVisible(bookingOther);
            txtBeneficiaryName.setVisible(bookingOther);
            txtBeneficiaryContact.setVisible(bookingOther);
            formCard.repaint();
        });

        JLabel lblReason = createSmallLabel("Reason / Symptoms", 25, 285);
        formCard.add(lblReason);

        JTextArea txtReason = new JTextArea(buildDefaultReasonText());
        txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        JScrollPane reasonScroll = new JScrollPane(txtReason);
        reasonScroll.setBounds(25, 313, 380, 70);
        formCard.add(reasonScroll);

        JLabel lblHistory = createSmallLabel("Medical History", 430, 285);
        formCard.add(lblHistory);

        JTextArea txtHistory = new JTextArea();
        txtHistory.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtHistory.setLineWrap(true);
        txtHistory.setWrapStyleWord(true);
        JScrollPane historyScroll = new JScrollPane(txtHistory);
        historyScroll.setBounds(430, 313, 390, 70);
        formCard.add(historyScroll);

        JCheckBox chkNoRefund = new JCheckBox("I understand and agree that confirmed/paid appointments are subject to the clinic/doctor no-refund policy.");
        chkNoRefund.setBackground(Color.WHITE);
        chkNoRefund.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkNoRefund.setBounds(25, 395, 790, 25);
        formCard.add(chkNoRefund);

        JButton btnSubmit = createPrimaryButton("Submit Appointment", 25, 440, 230, 36);
        formCard.add(btnSubmit);

        JButton btnBack = createSecondaryButton("Back to Clinics", 275, 440, 160, 36);
        btnBack.addActionListener(e -> showClinicCards(true, currentRecommendedSpecialization));
        formCard.add(btnBack);

        loadDoctorsForClinic(cmbDoctor, clinicUsername);
        cmbDoctor.addActionListener(e -> updateDoctorOptions(cmbDoctor, choiceMode, choicePayment, lblFeeValue));

        if (cmbDoctor.getItemCount() > 0) {
            cmbDoctor.setSelectedIndex(0);
            updateDoctorOptions(cmbDoctor, choiceMode, choicePayment, lblFeeValue);
        }

        btnSubmit.addActionListener(e -> submitAppointmentBooking(
                clinicUsername,
                clinicName,
                choiceBookingFor.getSelectedItem(),
                txtBeneficiaryName.getText().trim(),
                txtBeneficiaryContact.getText().trim(),
                choiceType.getSelectedItem(),
                (DoctorItem) cmbDoctor.getSelectedItem(),
                choiceMode.getSelectedItem(),
                dateTimeChooser,
                choicePayment.getSelectedItem(),
                txtReason.getText().trim(),
                txtHistory.getText().trim(),
                chkNoRefund.isSelected()
        ));

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private String buildDefaultReasonText() {
        if (currentSelectedSymptoms == null || currentSelectedSymptoms.isEmpty()) {
            return "";
        }
        String text = "Selected symptoms:\n" + getSelectedSymptomsText(currentSelectedSymptoms)
                + "\nRecommended specialization: " + safe(currentRecommendedSpecialization);
        if (currentAdditionalSymptomDetails != null && !currentAdditionalSymptomDetails.trim().isEmpty()) {
            text += "\nAdditional details: " + currentAdditionalSymptomDetails.trim();
        }
        return text;
    }

    private void loadDoctorsForClinic(JComboBox<DoctorItem> cmbDoctor, String clinicUsername) {
        cmbDoctor.removeAllItems();
        cmbDoctor.addItem(new DoctorItem("RECOMMEND", "Let clinic staff recommend doctor", "Based on symptoms", 0, false, false, false, false, ""));

        String query = "SELECT dp.username, dp.full_name, dp.specialty, "
                + "dp.allows_online_appointment, dp.allows_f2f_appointment, "
                + "df.consultation_fee, df.accepts_online_payment, df.accepts_f2f_payment, df.gcash_number "
                + "FROM doctor_residencies dr "
                + "JOIN doctor_profiles dp ON dr.doctor_username = dp.username "
                + "LEFT JOIN doctor_fees df ON dp.username = df.doctor_username "
                + "WHERE dr.clinic_username = ? "
                + "AND dr.status = 'active' "
                + "AND dp.status = 'active' "
                + "ORDER BY dp.full_name ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, clinicUsername);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                cmbDoctor.addItem(new DoctorItem(
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("specialty"),
                        rs.getDouble("consultation_fee"),
                        rs.getBoolean("accepts_online_payment"),
                        rs.getBoolean("accepts_f2f_payment"),
                        rs.getBoolean("allows_online_appointment"),
                        rs.getBoolean("allows_f2f_appointment"),
                        rs.getString("gcash_number")
                ));
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading doctors: " + e.getMessage());
        }
    }

    private void updateDoctorOptions(JComboBox<DoctorItem> cmbDoctor, Choice choiceMode, Choice choicePayment, JLabel lblFeeValue) {
        choiceMode.removeAll();
        choicePayment.removeAll();

        DoctorItem doctor = (DoctorItem) cmbDoctor.getSelectedItem();

        if (doctor == null || doctor.username.equals("RECOMMEND")) {
            lblFeeValue.setText("To be confirmed");
            choiceMode.add("To be confirmed by clinic staff");
            choicePayment.add("To be confirmed by clinic staff");
            return;
        }

        lblFeeValue.setText("PHP " + String.format("%.2f", doctor.consultationFee));

        if (doctor.allowsOnlineAppointment) {
            choiceMode.add("Online");
        }
        if (doctor.allowsF2FAppointment) {
            choiceMode.add("Face-to-Face");
        }
        if (choiceMode.getItemCount() == 0) {
            choiceMode.add("No consultation mode available");
        }

        if (doctor.acceptsOnlinePayment) {
            choicePayment.add("Online Payment");
        }
        if (doctor.acceptsF2FPayment) {
            choicePayment.add("Face-to-Face Payment");
        }
        if (choicePayment.getItemCount() == 0) {
            choicePayment.add("No payment option available");
        }
    }

    private void submitAppointmentBooking(
            String clinicUsername,
            String clinicName,
            String bookingFor,
            String beneficiaryName,
            String beneficiaryContact,
            String appointmentType,
            DoctorItem doctor,
            String consultationMode,
            DateTimeChooserPanel dateTimeChooser,
            String paymentMethod,
            String reasonForVisit,
            String medicalHistory,
            boolean noRefundAgreed
    ) {
        if (!dateTimeChooser.hasSelectedDate()) {
            JOptionPane.showMessageDialog(this, "Please choose an appointment date.");
            return;
        }

        if (reasonForVisit.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter the reason for visit or symptoms.");
            return;
        }

        if (!noRefundAgreed) {
            JOptionPane.showMessageDialog(this, "Please agree to the no-refund policy before submitting.");
            return;
        }

        if ("OTHER".equalsIgnoreCase(bookingFor) && (beneficiaryName.isEmpty() || beneficiaryContact.isEmpty())) {
            JOptionPane.showMessageDialog(this, "Please enter beneficiary name and contact number.");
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

        boolean staffWillRecommend = doctor == null || doctor.username.equals("RECOMMEND");
        String preferredDoctorUsername = staffWillRecommend ? "" : doctor.username;
        String preferredDoctorName = staffWillRecommend ? "Clinic staff will recommend" : doctor.fullName;
        int recommendedDoctorAllowed = staffWillRecommend ? 1 : 0;
        double fee = staffWillRecommend ? 0.00 : doctor.consultationFee;

        String receiptNumber = null;
        String onlinePaymentReference = null;
        String payeeGcashNumber = null;
        String paymentStatus;

        if (staffWillRecommend) {
            paymentMethod = "To be confirmed by clinic staff";
            consultationMode = "To be confirmed by clinic staff";
            paymentStatus = "PENDING_STAFF_REVIEW";
        } else if (paymentMethod.equalsIgnoreCase("Online Payment")) {
            if (doctor.gcashNumber == null || doctor.gcashNumber.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "The selected doctor has no GCash number registered.");
                return;
            }

            JOptionPane.showMessageDialog(this,
                    "Please send the consultation fee using GCash.\n\n"
                            + "Doctor: " + doctor.fullName + "\n"
                            + "GCash Number: " + doctor.gcashNumber + "\n"
                            + "Amount: PHP " + String.format("%.2f", doctor.consultationFee) + "\n\n"
                            + "After payment, enter your GCash reference number.");

            onlinePaymentReference = JOptionPane.showInputDialog(this,
                    "Enter your GCash Reference / Receipt Number:",
                    "Online Payment Reference",
                    JOptionPane.INFORMATION_MESSAGE);

            if (onlinePaymentReference == null) {
                return;
            }

            onlinePaymentReference = onlinePaymentReference.trim();
            if (onlinePaymentReference.isEmpty()) {
                JOptionPane.showMessageDialog(this, "GCash reference number is required for online payment.");
                return;
            }

            receiptNumber = onlinePaymentReference;
            payeeGcashNumber = doctor.gcashNumber;
            paymentStatus = "PENDING_CONFIRMATION";
        } else if (paymentMethod.equalsIgnoreCase("Face-to-Face Payment")) {
            paymentStatus = "PAY_ON_SITE";
        } else {
            JOptionPane.showMessageDialog(this, "No valid payment method is available.");
            return;
        }

        String selectedSymptoms = currentSelectedSymptoms.isEmpty()
                ? "N/A"
                : getSelectedSymptomsText(currentSelectedSymptoms);

        String insertPending = "INSERT INTO appointment_pending "
                + "(patient_username, full_name, sex, date_of_birth, contact_number, email, address, "
                + "booking_for, beneficiary_name, beneficiary_contact_number, "
                + "clinic_username, clinic_name, appointment_type, consultation_mode, "
                + "preferred_doctor_username, preferred_doctor_name, recommended_doctor_allowed, "
                + "preferred_date, preferred_time, selected_symptoms, reason_for_visit, medical_history, "
                + "payment_status, receipt_number, payment_method, appointment_fee, "
                + "online_payment_reference, payee_gcash_number, no_refund_agreed, "
                + "general_staff_status, doctor_staff_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, "
                + "'PENDING_GENERAL_STAFF', 'WAITING_FOR_GENERAL_STAFF')";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pst = conn.prepareStatement(insertPending, Statement.RETURN_GENERATED_KEYS)) {
                pst.setString(1, AppSession.loggedInUsername);
                pst.setString(2, patient.fullName);
                pst.setString(3, patient.sex);
                pst.setString(4, patient.dateOfBirth);
                pst.setString(5, patient.contactNumber);
                pst.setString(6, patient.email);
                pst.setString(7, patient.address);
                pst.setString(8, bookingFor);
                pst.setString(9, beneficiaryName);
                pst.setString(10, beneficiaryContact);
                pst.setString(11, clinicUsername);
                pst.setString(12, clinicName);
                pst.setString(13, appointmentType);
                pst.setString(14, consultationMode);
                pst.setString(15, preferredDoctorUsername);
                pst.setString(16, preferredDoctorName);
                pst.setInt(17, recommendedDoctorAllowed);
                pst.setString(18, dateTimeChooser.getSelectedDate());
                pst.setString(19, dateTimeChooser.getSelectedTime());
                pst.setString(20, selectedSymptoms);
                pst.setString(21, reasonForVisit);
                pst.setString(22, medicalHistory);
                pst.setString(23, paymentStatus);
                pst.setString(24, receiptNumber);
                pst.setString(25, paymentMethod);
                pst.setDouble(26, fee);
                pst.setString(27, onlinePaymentReference);
                pst.setString(28, payeeGcashNumber);
                pst.setInt(29, 1);
                pst.executeUpdate();

                int pendingId = 0;
                ResultSet keys = pst.getGeneratedKeys();
                if (keys.next()) {
                    pendingId = keys.getInt(1);
                }

                sendNotification(conn, clinicUsername, "New Appointment Request",
                        "A patient submitted an appointment request for " + clinicName + ".", "APPOINTMENT_PENDING", pendingId);
                notifyGeneralStaff(conn, clinicUsername, pendingId, patient.fullName);

                conn.commit();

                String message = "Appointment request submitted successfully.\n\n"
                        + "Status: Waiting for clinic staff review.\n"
                        + "Clinic: " + clinicName;

                if (paymentMethod.equalsIgnoreCase("Online Payment")) {
                    message += "\n\nOnline payment reference recorded: " + receiptNumber;
                }

                JOptionPane.showMessageDialog(this, message);
                showMyAppointments();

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

    private void notifyGeneralStaff(Connection conn, String clinicUsername, int pendingId, String patientName) throws SQLException {
        String query = "SELECT username FROM staff_profiles "
                + "WHERE clinic_username = ? AND staff_type = 'GENERAL_STAFF' AND status = 'active'";

        try (PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, clinicUsername);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                sendNotification(conn,
                        rs.getString("username"),
                        "New Appointment Request",
                        "A new appointment request from " + patientName + " is waiting for staff review.",
                        "APPOINTMENT_PENDING",
                        pendingId);
            }
        }
    }

    private PatientProfileData getPatientProfile() {
        String query = "SELECT full_name, sex, date_of_birth, contact_number, email, address "
                + "FROM patient_profiles WHERE username = ?";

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

    private void showMyAppointments() {
        clearContent();

        addPatientInnerPageBackground(
                AppUIConfig.PATIENT_MY_APPOINTMENTS_BG,
                "PATIENT MY APPOINTMENTS BACKGROUND PLACEHOLDER"
        );

        JLabel title = new JLabel("My Appointments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 600, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("View clinic appointment requests and active appointments.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 800, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        boolean hasPending = loadPatientPendingAppointmentCards(cardsPanel);
        boolean hasActive = loadPatientActiveAppointmentCards(cardsPanel);

        if (!hasPending && !hasActive) {
            addNoDataLabel("No appointment records found.");
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private boolean loadPatientPendingAppointmentCards(JPanel cardsPanel) {
        String query = "SELECT id, clinic_username, clinic_name, appointment_type, consultation_mode, "
                + "preferred_doctor_username, preferred_doctor_name, preferred_date, preferred_time, "
                + "selected_symptoms, reason_for_visit, medical_history, general_staff_status, doctor_staff_status, "
                + "payment_status, receipt_number, payment_method, appointment_fee "
                + "FROM appointment_pending WHERE patient_username = ? ORDER BY submission_date DESC";

        boolean hasData = false;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                hasData = true;
                cardsPanel.add(createPatientPendingAppointmentCard(
                        rs.getInt("id"),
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
                        rs.getString("general_staff_status"),
                        rs.getString("doctor_staff_status"),
                        rs.getString("payment_status"),
                        rs.getString("receipt_number"),
                        rs.getString("payment_method"),
                        rs.getDouble("appointment_fee")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading pending appointments: " + e.getMessage());
        }

        return hasData;
    }

    private boolean loadPatientActiveAppointmentCards(JPanel cardsPanel) {
        String query = "SELECT id, assigned_doctor_username, assigned_doctor_name, clinic_username, clinic_name, "
                + "appointment_type, consultation_mode, appointment_date, appointment_time, reason_for_visit, medical_history, "
                + "appointment_status, payment_status, receipt_number, payment_method, appointment_fee "
                + "FROM appointments WHERE patient_username = ? ORDER BY created_at DESC";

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
                        rs.getString("clinic_username"),
                        rs.getString("clinic_name"),
                        rs.getString("appointment_type"),
                        rs.getString("consultation_mode"),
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

    private JPanel createPatientPendingAppointmentCard(
            int pendingId,
            String clinicUsername,
            String clinicName,
            String appointmentType,
            String consultationMode,
            String preferredDoctorUsername,
            String preferredDoctorName,
            String preferredDate,
            String preferredTime,
            String selectedSymptoms,
            String reason,
            String medicalHistory,
            String generalStaffStatus,
            String doctorStaffStatus,
            String paymentStatus,
            String receiptNumber,
            String paymentMethod,
            double fee
    ) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(430, 420));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        String flowStatus = getPendingFlowStatus(generalStaffStatus, doctorStaffStatus);

        JLabel lblTitle = new JLabel("Pending Request #" + pendingId);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitle.setForeground(darkColor);
        lblTitle.setBounds(20, 12, 380, 30);
        card.add(lblTitle);

        JLabel lblClinic = new JLabel("Clinic: " + safe(clinicName));
        lblClinic.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblClinic.setBounds(20, 50, 390, 22);
        card.add(lblClinic);

        JLabel lblDoctor = new JLabel("Preferred Doctor: " + safe(preferredDoctorName));
        lblDoctor.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDoctor.setBounds(20, 75, 390, 22);
        card.add(lblDoctor);

        JLabel lblSchedule = new JLabel("Preferred Schedule: " + safe(preferredDate) + " at " + safe(preferredTime));
        lblSchedule.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSchedule.setBounds(20, 100, 390, 22);
        card.add(lblSchedule);

        JLabel lblMode = new JLabel("Mode: " + safe(consultationMode));
        lblMode.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMode.setBounds(20, 125, 390, 22);
        card.add(lblMode);

        JLabel lblFlow = new JLabel("Current Step: " + flowStatus);
        lblFlow.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblFlow.setForeground(getStatusColor(generalStaffStatus));
        lblFlow.setBounds(20, 150, 390, 22);
        card.add(lblFlow);

        JLabel lblRawStatus = new JLabel("System Status: " + safe(generalStaffStatus) + " / " + safe(doctorStaffStatus));
        lblRawStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblRawStatus.setForeground(new Color(120, 120, 120));
        lblRawStatus.setBounds(20, 175, 390, 22);
        card.add(lblRawStatus);

        JLabel lblPayment = new JLabel("Payment: " + getFriendlyPaymentStatus(paymentStatus) + " | " + safe(paymentMethod));
        lblPayment.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPayment.setForeground(getStatusColor(paymentStatus));
        lblPayment.setBounds(20, 200, 390, 22);
        card.add(lblPayment);

        JTextArea txtReason = new JTextArea("Reason: " + safe(reason));
        txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        txtReason.setEditable(false);
        txtReason.setBackground(Color.WHITE);
        txtReason.setBounds(20, 230, 390, 60);
        card.add(txtReason);

        JButton btnDetails = createPrimaryButton("Details", 20, 310, 185, 34);
        btnDetails.addActionListener(e -> showPendingAppointmentDetails(
                pendingId, clinicName, appointmentType, consultationMode, preferredDoctorName,
                preferredDate, preferredTime, selectedSymptoms, reason, medicalHistory,
                generalStaffStatus, doctorStaffStatus, paymentStatus, receiptNumber, paymentMethod, fee
        ));
        card.add(btnDetails);

        JButton btnCancel = createDangerButton("Cancel Request", 215, 310, 195, 34);
        btnCancel.addActionListener(e -> cancelPendingAppointment(
                pendingId, clinicUsername, clinicName, preferredDoctorUsername, preferredDoctorName,
                appointmentType, consultationMode, preferredDate, preferredTime, reason,
                medicalHistory, paymentStatus, receiptNumber, paymentMethod, fee
        ));
        card.add(btnCancel);

        JLabel lblGuide = new JLabel("<html><i>Flow: Patient → Clinic Staff → Doctor Staff → Doctor.</i></html>");
        lblGuide.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblGuide.setForeground(new Color(120, 120, 120));
        lblGuide.setBounds(20, 355, 390, 40);
        card.add(lblGuide);

        return card;
    }

    private JPanel createPatientActiveAppointmentCard(
            int appointmentId,
            String doctorUsername,
            String doctorName,
            String clinicUsername,
            String clinicName,
            String appointmentType,
            String consultationMode,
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
        card.setPreferredSize(new Dimension(430, 445));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        String flowStatus = getActiveFlowStatus(appointmentStatus);

        JLabel lblTitle = new JLabel("Appointment #" + appointmentId);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitle.setForeground(darkColor);
        lblTitle.setBounds(20, 12, 380, 30);
        card.add(lblTitle);

        JLabel lblDoctor = new JLabel("Doctor: " + safe(doctorName));
        lblDoctor.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDoctor.setBounds(20, 50, 390, 22);
        card.add(lblDoctor);

        JLabel lblClinic = new JLabel("Clinic: " + safe(clinicName));
        lblClinic.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblClinic.setBounds(20, 75, 390, 22);
        card.add(lblClinic);

        JLabel lblSchedule = new JLabel("Schedule: " + safe(appointmentDate) + " at " + safe(appointmentTime));
        lblSchedule.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSchedule.setBounds(20, 100, 390, 22);
        card.add(lblSchedule);

        JLabel lblMode = new JLabel("Mode: " + safe(consultationMode));
        lblMode.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMode.setBounds(20, 125, 390, 22);
        card.add(lblMode);

        JLabel lblStatus = new JLabel("Current Step: " + flowStatus);
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatus.setForeground(getStatusColor(appointmentStatus));
        lblStatus.setBounds(20, 150, 390, 22);
        card.add(lblStatus);

        JLabel lblRawStatus = new JLabel("System Status: " + safe(appointmentStatus));
        lblRawStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblRawStatus.setForeground(new Color(120, 120, 120));
        lblRawStatus.setBounds(20, 175, 390, 22);
        card.add(lblRawStatus);

        JLabel lblPayment = new JLabel("Payment: " + getFriendlyPaymentStatus(paymentStatus) + " | " + safe(paymentMethod));
        lblPayment.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPayment.setForeground(getStatusColor(paymentStatus));
        lblPayment.setBounds(20, 200, 390, 22);
        card.add(lblPayment);

        JTextArea txtReason = new JTextArea("Reason: " + safe(reason));
        txtReason.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtReason.setLineWrap(true);
        txtReason.setWrapStyleWord(true);
        txtReason.setEditable(false);
        txtReason.setBackground(Color.WHITE);
        txtReason.setBounds(20, 230, 390, 60);
        card.add(txtReason);

        JButton btnDetails = createPrimaryButton("Details", 20, 310, 185, 34);
        btnDetails.addActionListener(e -> showActiveAppointmentDetails(
                appointmentId, doctorName, clinicName, appointmentType, consultationMode,
                appointmentDate, appointmentTime, reason, medicalHistory,
                appointmentStatus, paymentStatus, receiptNumber, paymentMethod, fee
        ));
        card.add(btnDetails);

        if ("APPROVED".equalsIgnoreCase(appointmentStatus)) {
            JButton btnReschedule = createPrimaryButton("Request Reschedule", 215, 310, 195, 34);
            btnReschedule.addActionListener(e -> requestRescheduleByNotification(appointmentId, doctorUsername));
            card.add(btnReschedule);
        }

        JButton btnCancel = createDangerButton("Cancel Appointment", 20, 355, 390, 36);
        btnCancel.addActionListener(e -> cancelActiveAppointment(appointmentId));
        card.add(btnCancel);

        return card;
    }

    private void requestRescheduleByNotification(int appointmentId, String doctorUsername) {
        DateTimeChooserPanel chooser = new DateTimeChooserPanel();
        JTextArea txtMessage = new JTextArea();
        txtMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtMessage.setLineWrap(true);
        txtMessage.setWrapStyleWord(true);

        JPanel panel = new JPanel(null);
        panel.setPreferredSize(new Dimension(520, 230));
        chooser.setBounds(20, 15, 430, 90);
        panel.add(chooser);

        JLabel lbl = new JLabel("Message to Doctor");
        lbl.setBounds(20, 115, 250, 25);
        panel.add(lbl);

        JScrollPane scroll = new JScrollPane(txtMessage);
        scroll.setBounds(20, 145, 470, 70);
        panel.add(scroll);

        int result = JOptionPane.showConfirmDialog(this, panel, "Request Reschedule", JOptionPane.OK_CANCEL_OPTION);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        if (!chooser.hasSelectedDate()) {
            JOptionPane.showMessageDialog(this, "Please choose requested date.");
            return;
        }

        String msg = "Patient requested to reschedule appointment #" + appointmentId
                + " to " + chooser.getSelectedDate() + " at " + chooser.getSelectedTime()
                + ".\n\nMessage: " + safe(txtMessage.getText().trim())
                + "\n\nNote: The appointment schedule will not change unless the doctor agrees.";

        try (Connection conn = DBConnection.getConnection()) {
            sendNotification(conn, doctorUsername, "Patient Reschedule Request", msg, "RESCHEDULE_REQUEST", appointmentId);
            JOptionPane.showMessageDialog(this, "Reschedule request sent to doctor.");
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error sending reschedule request: " + e.getMessage());
        }
    }

    private void cancelPendingAppointment(int pendingId, String clinicUsername, String clinicName,
                                          String preferredDoctorUsername, String preferredDoctorName,
                                          String appointmentType, String consultationMode, String preferredDate,
                                          String preferredTime, String reason, String medicalHistory,
                                          String paymentStatus, String receiptNumber, String paymentMethod,
                                          double fee) {
        String noRefundNotice = "No refund will be processed for cancelled paid appointments.";

        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel this appointment request?\n\n" + noRefundNotice,
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String message = JOptionPane.showInputDialog(this, "Optional cancellation message:");
        if (message == null) {
            return;
        }
        if (message.trim().isEmpty()) {
            message = "Patient cancelled the appointment request.";
        }

        String insertHistory = "INSERT INTO appointment_history "
                + "(original_appointment_id, patient_username, doctor_username, doctor_name, "
                + "clinic_username, clinic_name, appointment_date, appointment_time, consultation_mode, "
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
                pstHistory.setString(5, clinicUsername);
                pstHistory.setString(6, clinicName);
                pstHistory.setString(7, preferredDate);
                pstHistory.setString(8, preferredTime);
                pstHistory.setString(9, consultationMode);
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

                sendNotification(conn, clinicUsername, "Patient Cancelled Appointment Request",
                        "Patient cancelled an appointment request.\n\nMessage: " + message,
                        "PATIENT_CANCELLED_PENDING_APPOINTMENT", pendingId);

                if (preferredDoctorUsername != null && !preferredDoctorUsername.trim().isEmpty()) {
                    sendNotification(conn, preferredDoctorUsername, "Patient Cancelled Appointment Request",
                            "Patient cancelled an appointment request.\n\nMessage: " + message,
                            "PATIENT_CANCELLED_PENDING_APPOINTMENT", pendingId);
                }

                conn.commit();
                JOptionPane.showMessageDialog(this, "Appointment request cancelled.\n\n" + noRefundNotice);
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

    private void cancelActiveAppointment(int appointmentId) {
        ActiveAppointmentData data = getActiveAppointmentData(appointmentId);
        if (data == null) {
            JOptionPane.showMessageDialog(this, "Appointment not found.");
            return;
        }

        String noRefundNotice = "No refund will be processed for cancelled paid appointments.";
        int confirm = JOptionPane.showConfirmDialog(this,
                "Cancel this appointment?\n\n" + noRefundNotice,
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String message = JOptionPane.showInputDialog(this, "Optional cancellation message:");
        if (message == null) {
            return;
        }
        if (message.trim().isEmpty()) {
            message = "Patient cancelled the appointment.";
        }

        String insertHistory = "INSERT INTO appointment_history "
                + "(original_appointment_id, patient_username, doctor_username, doctor_name, clinic_username, clinic_name, "
                + "appointment_date, appointment_time, consultation_mode, reason_for_visit, medical_history, "
                + "final_status, final_message, receipt_number, amount_paid, no_refund_notice) "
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
                pstHistory.setString(5, data.clinicUsername);
                pstHistory.setString(6, data.clinicName);
                pstHistory.setString(7, data.appointmentDate);
                pstHistory.setString(8, data.appointmentTime);
                pstHistory.setString(9, data.consultationMode);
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

                sendNotification(conn, data.doctorUsername, "Patient Cancelled Appointment",
                        "Patient cancelled appointment #" + appointmentId + ".\n\nMessage: " + message,
                        "PATIENT_CANCELLED_APPOINTMENT", appointmentId);

                sendNotification(conn, data.clinicUsername, "Patient Cancelled Appointment",
                        "Patient cancelled appointment #" + appointmentId + ".\n\nMessage: " + message,
                        "PATIENT_CANCELLED_APPOINTMENT", appointmentId);

                conn.commit();
                JOptionPane.showMessageDialog(this, "Appointment cancelled.\n\n" + noRefundNotice);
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

    private ActiveAppointmentData getActiveAppointmentData(int appointmentId) {
        String query = "SELECT * FROM appointments WHERE id = ? AND patient_username = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, appointmentId);
            pst.setString(2, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new ActiveAppointmentData(
                        rs.getInt("id"),
                        rs.getString("patient_username"),
                        rs.getString("assigned_doctor_username"),
                        rs.getString("assigned_doctor_name"),
                        rs.getString("clinic_username"),
                        rs.getString("clinic_name"),
                        rs.getString("appointment_date"),
                        rs.getString("appointment_time"),
                        rs.getString("consultation_mode"),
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

    private void showPendingAppointmentDetails(int pendingId, String clinicName, String appointmentType,
                                               String consultationMode, String doctorName, String date, String time,
                                               String selectedSymptoms, String reason, String medicalHistory,
                                               String generalStaffStatus, String doctorStaffStatus,
                                               String paymentStatus, String receiptNumber,
                                               String paymentMethod, double fee) {
        String details = "<html><body style='width:500px;'>"
                + "<center><h2>Pending Appointment #" + pendingId + "</h2></center>"
                + "<b>Clinic:</b> " + safe(clinicName) + "<br>"
                + "<b>Appointment Type:</b> " + safe(appointmentType) + "<br>"
                + "<b>Consultation Mode:</b> " + safe(consultationMode) + "<br>"
                + "<b>Preferred Doctor:</b> " + safe(doctorName) + "<br>"
                + "<b>Preferred Schedule:</b> " + safe(date) + " at " + safe(time) + "<br><br>"
                + "<b>Current Step:</b> " + getPendingFlowStatus(generalStaffStatus, doctorStaffStatus) + "<br>"
                + "<b>General Staff Status:</b> " + safe(generalStaffStatus) + "<br>"
                + "<b>Doctor Staff Status:</b> " + safe(doctorStaffStatus) + "<br><br>"
                + "<b>Payment:</b> " + getFriendlyPaymentStatus(paymentStatus) + " | " + safe(paymentMethod) + "<br>"
                + "<b>Receipt:</b> " + safe(receiptNumber) + "<br>"
                + "<b>Fee:</b> PHP " + String.format("%.2f", fee) + "<br><br>"
                + "<b>Selected Symptoms:</b><br>" + safe(selectedSymptoms).replace("\n", "<br>") + "<br>"
                + "<b>Reason:</b><br>" + safe(reason) + "<br><br>"
                + "<b>Medical History:</b><br>" + safe(medicalHistory)
                + "</body></html>";

        JOptionPane.showMessageDialog(this, details, "Pending Appointment Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showActiveAppointmentDetails(int appointmentId, String doctorName, String clinicName,
                                              String appointmentType, String consultationMode, String date,
                                              String time, String reason, String medicalHistory, String status,
                                              String paymentStatus, String receiptNumber, String paymentMethod,
                                              double fee) {
        String details = "<html><body style='width:500px;'>"
                + "<center><h2>Appointment #" + appointmentId + "</h2></center>"
                + "<b>Doctor:</b> " + safe(doctorName) + "<br>"
                + "<b>Clinic:</b> " + safe(clinicName) + "<br>"
                + "<b>Appointment Type:</b> " + safe(appointmentType) + "<br>"
                + "<b>Consultation Mode:</b> " + safe(consultationMode) + "<br>"
                + "<b>Schedule:</b> " + safe(date) + " at " + safe(time) + "<br><br>"
                + "<b>Current Step:</b> " + getActiveFlowStatus(status) + "<br>"
                + "<b>System Status:</b> " + safe(status) + "<br><br>"
                + "<b>Payment:</b> " + getFriendlyPaymentStatus(paymentStatus) + " | " + safe(paymentMethod) + "<br>"
                + "<b>Receipt:</b> " + safe(receiptNumber) + "<br>"
                + "<b>Fee:</b> PHP " + String.format("%.2f", fee) + "<br><br>"
                + "<b>Reason:</b><br>" + safe(reason) + "<br><br>"
                + "<b>Medical History:</b><br>" + safe(medicalHistory)
                + "</body></html>";

        JOptionPane.showMessageDialog(this, details, "Appointment Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showPatientAppointmentHistory() {
        clearContent();

        addPatientInnerPageBackground(
                AppUIConfig.PATIENT_APPOINTMENT_HISTORY_BG,
                "PATIENT APPOINTMENT HISTORY BACKGROUND PLACEHOLDER"
        );

        JLabel title = new JLabel("Appointment History");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 600, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Completed, cancelled, and rejected clinic appointment records.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 800, 30);
        contentPanel.add(subtitle);

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT original_appointment_id, doctor_name, clinic_name, appointment_date, appointment_time, "
                + "consultation_mode, final_status, final_message, receipt_number, amount_paid, no_refund_notice, history_date "
                + "FROM appointment_history WHERE patient_username = ? ORDER BY history_date DESC";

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
                card.setBorder(BorderFactory.createLineBorder(new Color(220, 225, 230)));

                JLabel lblId = new JLabel("Appointment ID: " + rs.getInt("original_appointment_id"));
                lblId.setFont(new Font("Segoe UI", Font.BOLD, 15));
                lblId.setForeground(darkColor);
                lblId.setBounds(20, 15, 350, 25);
                card.add(lblId);

                JLabel lblDoctor = new JLabel("Doctor: " + safe(rs.getString("doctor_name")));
                lblDoctor.setBounds(20, 45, 350, 22);
                card.add(lblDoctor);

                JLabel lblClinic = new JLabel("Clinic: " + safe(rs.getString("clinic_name")));
                lblClinic.setBounds(20, 70, 350, 22);
                card.add(lblClinic);

                JLabel lblSchedule = new JLabel("Schedule: " + safe(rs.getString("appointment_date")) + " at " + safe(rs.getString("appointment_time")));
                lblSchedule.setBounds(20, 95, 350, 22);
                card.add(lblSchedule);

                JLabel lblStatus = new JLabel("Final Status: " + safe(rs.getString("final_status")));
                lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lblStatus.setForeground(getStatusColor(rs.getString("final_status")));
                lblStatus.setBounds(20, 120, 350, 22);
                card.add(lblStatus);

                JLabel lblReceipt = new JLabel("Receipt: " + safe(rs.getString("receipt_number")));
                lblReceipt.setBounds(20, 145, 350, 22);
                card.add(lblReceipt);

                JLabel lblAmount = new JLabel("Amount Paid: PHP " + String.format("%.2f", rs.getDouble("amount_paid")));
                lblAmount.setBounds(20, 170, 350, 22);
                card.add(lblAmount);

                JTextArea msg = new JTextArea("Message: " + safe(rs.getString("final_message")) + "\n" + safe(rs.getString("no_refund_notice")));
                msg.setLineWrap(true);
                msg.setWrapStyleWord(true);
                msg.setEditable(false);
                msg.setBackground(Color.WHITE);
                msg.setBounds(20, 198, 350, 50);
                card.add(msg);

                cardsPanel.add(card);
            }

            if (!hasData) {
                addNoDataLabel("No appointment history found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading appointment history: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showPatientPrescriptions() {
        clearContent();

        addPatientInnerPageBackground(
                AppUIConfig.PATIENT_PRESCRIPTIONS_BG,
                "PATIENT PRESCRIPTIONS BACKGROUND PLACEHOLDER"
        );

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

        JPanel cardsPanel = createScrollCardsPanel();

        String query = "SELECT id, rx_number, appointment_id, doctor_name, clinic_name, diagnosis, "
                + "prescription_details, dosage_instructions, additional_notes, created_at "
                + "FROM medical_prescriptions WHERE patient_username = ? ORDER BY created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, AppSession.loggedInUsername);
            ResultSet rs = pst.executeQuery();
            boolean hasData = false;

            while (rs.next()) {
                hasData = true;
                cardsPanel.add(createPrescriptionCard(
                        rs.getInt("id"),
                        rs.getString("rx_number"),
                        rs.getInt("appointment_id"),
                        rs.getString("doctor_name"),
                        rs.getString("clinic_name"),
                        rs.getString("diagnosis"),
                        rs.getString("prescription_details"),
                        rs.getString("dosage_instructions"),
                        rs.getString("additional_notes"),
                        rs.getString("created_at")
                ));
            }

            if (!hasData) {
                addNoDataLabel("No prescriptions found.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading prescriptions: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createPrescriptionCard(int prescriptionId, String rxNumber, int appointmentId, String doctorName,
                                          String clinicName, String diagnosis, String prescriptionDetails,
                                          String dosageInstructions, String additionalNotes, String createdAt) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(430, 380));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblTitle = new JLabel("RX: " + safe(rxNumber));
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTitle.setForeground(darkColor);
        lblTitle.setBounds(20, 12, 380, 30);
        card.add(lblTitle);

        JLabel lblAppointment = new JLabel("Appointment ID: " + appointmentId);
        lblAppointment.setBounds(20, 50, 390, 22);
        card.add(lblAppointment);

        JLabel lblDoctor = new JLabel("Doctor: " + safe(doctorName));
        lblDoctor.setBounds(20, 75, 390, 22);
        card.add(lblDoctor);

        JLabel lblClinic = new JLabel("Clinic: " + safe(clinicName));
        lblClinic.setBounds(20, 100, 390, 22);
        card.add(lblClinic);

        JLabel lblDate = new JLabel("Date Issued: " + safe(createdAt));
        lblDate.setBounds(20, 125, 390, 22);
        card.add(lblDate);

        JTextArea txtDiagnosis = new JTextArea("Diagnosis: " + safe(diagnosis));
        txtDiagnosis.setLineWrap(true);
        txtDiagnosis.setWrapStyleWord(true);
        txtDiagnosis.setEditable(false);
        txtDiagnosis.setBackground(Color.WHITE);
        txtDiagnosis.setBounds(20, 155, 390, 45);
        card.add(txtDiagnosis);

        JTextArea txtPrescription = new JTextArea("Prescription: " + safe(prescriptionDetails));
        txtPrescription.setLineWrap(true);
        txtPrescription.setWrapStyleWord(true);
        txtPrescription.setEditable(false);
        txtPrescription.setBackground(Color.WHITE);
        txtPrescription.setBounds(20, 205, 390, 65);
        card.add(txtPrescription);

        JTextArea txtDosage = new JTextArea("Dosage: " + safe(dosageInstructions));
        txtDosage.setLineWrap(true);
        txtDosage.setWrapStyleWord(true);
        txtDosage.setEditable(false);
        txtDosage.setBackground(Color.WHITE);
        txtDosage.setBounds(20, 275, 390, 45);
        card.add(txtDosage);

        JButton btnDetails = createPrimaryButton("View Full Details", 20, 335, 180, 32);
        btnDetails.addActionListener(e -> showPrescriptionDetails(rxNumber, appointmentId, doctorName, clinicName,
                diagnosis, prescriptionDetails, dosageInstructions, additionalNotes, createdAt));
        card.add(btnDetails);

        return card;
    }

    private void showPrescriptionDetails(String rxNumber, int appointmentId, String doctorName, String clinicName,
                                         String diagnosis, String prescriptionDetails, String dosageInstructions,
                                         String additionalNotes, String createdAt) {
        String details = "<html><body style='width:500px;'>"
                + "<center><h2>Medical Prescription</h2></center>"
                + "<b>RX Number:</b> " + safe(rxNumber) + "<br>"
                + "<b>Appointment ID:</b> " + appointmentId + "<br>"
                + "<b>Doctor:</b> " + safe(doctorName) + "<br>"
                + "<b>Clinic:</b> " + safe(clinicName) + "<br>"
                + "<b>Date Issued:</b> " + safe(createdAt) + "<br><br>"
                + "<b>Diagnosis:</b><br>" + safe(diagnosis) + "<br><br>"
                + "<b>Prescription Details:</b><br>" + safe(prescriptionDetails) + "<br><br>"
                + "<b>Dosage Instructions:</b><br>" + safe(dosageInstructions) + "<br><br>"
                + "<b>Additional Notes:</b><br>" + safe(additionalNotes)
                + "</body></html>";

        JOptionPane.showMessageDialog(this, details, "Prescription Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showServicesPopup(String clinicUsername, String clinicName) {
        String query = "SELECT name, category, department, description, status, available_days "
                + "FROM facility_services WHERE facility_username = ? ORDER BY name ASC";
        showFacilityListPopup(query, clinicUsername, clinicName + " - Services", true);
    }

    private void showEquipmentPopup(String clinicUsername, String clinicName) {
        String query = "SELECT name, category, department, description, status, quantity "
                + "FROM facility_equipment WHERE facility_username = ? ORDER BY name ASC";
        showFacilityListPopup(query, clinicUsername, clinicName + " - Equipment", false);
    }

    private void showFacilityListPopup(String query, String username, String title, boolean serviceMode) {
        DefaultListModel<String> model = new DefaultListModel<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, username);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String item = "<html><b>" + safe(rs.getString("name")) + "</b>"
                        + "<br>Category: " + safe(rs.getString("category"))
                        + "<br>Department: " + safe(rs.getString("department"))
                        + "<br>Status: " + safe(rs.getString("status"));

                if (serviceMode) {
                    item += "<br>Available: " + safe(rs.getString("available_days"));
                } else {
                    item += "<br>Quantity: " + rs.getInt("quantity");
                }

                item += "<br>Description: " + safe(rs.getString("description")) + "<br><br></html>";
                model.addElement(item);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading records: " + e.getMessage());
            return;
        }

        if (model.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No records listed.");
            return;
        }

        JList<String> list = new JList<>(model);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(600, 400));
        JOptionPane.showMessageDialog(this, scroll, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void showEventsPopup(String clinicUsername, String clinicName) {
        String query = "SELECT event_name, address, opening_time, closing_time, event_date, requirements, description "
                + "FROM facility_events WHERE facility_username = ? ORDER BY event_date ASC";
        DefaultListModel<String> model = new DefaultListModel<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setString(1, clinicUsername);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String item = "<html><b>" + safe(rs.getString("event_name")) + "</b>"
                        + "<br>Date: " + safe(rs.getString("event_date"))
                        + "<br>Time: " + safe(rs.getString("opening_time")) + " - " + safe(rs.getString("closing_time"))
                        + "<br>Address: " + safe(rs.getString("address"))
                        + "<br>Requirements: " + safe(rs.getString("requirements"))
                        + "<br>Description: " + safe(rs.getString("description"))
                        + "<br><br></html>";
                model.addElement(item);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading events: " + e.getMessage());
            return;
        }

        if (model.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No events listed for " + clinicName + ".");
            return;
        }

        JList<String> list = new JList<>(model);
        list.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(600, 400));
        JOptionPane.showMessageDialog(this, scroll, clinicName + " - Events", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showNotificationsDialog() {
        JDialog dialog = createDialog("My Notifications", 850, 500);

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

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(30, 70, 780, 300);
        dialog.add(scrollPane);

        JButton btnDelete = createDangerButton("Delete Selected", 30, 390, 180, 38);
        dialog.add(btnDelete);

        JButton btnClose = createSecondaryButton("Close", 630, 390, 180, 38);
        btnClose.addActionListener(e -> {
            markNotificationsRead();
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
        String query = "SELECT id, title, message, created_at FROM system_notifications "
                + "WHERE recipient_username = ? ORDER BY created_at DESC";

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

    private void updateNotificationButtonText() {
        if (btnNotifications == null) {
            return;
        }
        int count = getUnreadNotificationCount();
        btnNotifications.setText(count > 0 ? "  Notifications (" + count + ")" : "  Notifications");
    }

    private int getUnreadNotificationCount() {
        String query = "SELECT COUNT(*) AS total FROM system_notifications WHERE recipient_username = ? AND is_read = 0";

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

    private void markNotificationsRead() {
        String query = "UPDATE system_notifications SET is_read = 1, read_at = CURRENT_TIMESTAMP "
                + "WHERE recipient_username = ? AND is_read = 0";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query)) {
            pst.setString(1, AppSession.loggedInUsername);
            pst.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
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

    private void sendNotification(Connection conn, String recipient, String title, String message, String type, int referenceId) throws SQLException {
        if (recipient == null || recipient.trim().isEmpty()) {
            return;
        }

        String insert = "INSERT INTO system_notifications "
                + "(recipient_username, sender_username, sender_role, notification_type, reference_id, title, message, notification_status, is_read) "
                + "VALUES (?, ?, 'Patient', ?, ?, ?, ?, 'unread', 0)";

        try (PreparedStatement pst = conn.prepareStatement(insert)) {
            pst.setString(1, recipient);
            pst.setString(2, AppSession.loggedInUsername);
            pst.setString(3, type);
            pst.setInt(4, referenceId);
            pst.setString(5, title);
            pst.setString(6, message);
            pst.executeUpdate();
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

    private JDialog createDialog(String title, int width, int height) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(width, height);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);
        return dialog;
    }

    private JLabel createSmallLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(50, 50, 50));
        label.setBounds(x, y, 300, 22);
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

    
private String getPendingFlowStatus(String generalStaffStatus, String doctorStaffStatus) {
        String general = normalizeStatus(generalStaffStatus);
        String doctorStaff = normalizeStatus(doctorStaffStatus);

        if (general.isEmpty()
                || general.equals("PENDING_GENERAL_STAFF")
                || general.equals("WAITING_FOR_GENERAL_STAFF")
                || doctorStaff.equals("WAITING_FOR_GENERAL_STAFF")) {
            return "Waiting for clinic staff review";
        }

        if (general.equals("RETURNED_BY_STAFF") || general.equals("RETURNED_TO_PATIENT")) {
            return "Returned by clinic staff";
        }

        if (general.equals("REJECTED_BY_GENERAL_STAFF")) {
            return "Rejected by clinic staff";
        }

        if (general.equals("FOR_DOCTOR_STAFF")
                || doctorStaff.equals("PENDING_DOCTOR_STAFF")
                || doctorStaff.equals("FOR_DOCTOR_STAFF")) {
            return "Under doctor staff screening";
        }

        if (doctorStaff.equals("RETURNED_TO_GENERAL_STAFF")) {
            return "Returned to clinic staff for correction";
        }

        return makeStatusReadable(!general.isEmpty() ? general : doctorStaff);
    }

    private String getActiveFlowStatus(String appointmentStatus) {
        String status = normalizeStatus(appointmentStatus);

        switch (status) {
            case "PENDING_DOCTOR_STAFF":
                return "Under doctor staff screening";
            case "RETURNED_TO_GENERAL_STAFF":
                return "Returned to clinic staff for correction";
            case "FOR_DOCTOR_REVIEW":
                return "Forwarded to doctor for final review";
            case "APPROVED":
                return "Approved by doctor";
            case "REJECTED_BY_DOCTOR_STAFF":
                return "Rejected by doctor staff";
            case "REJECTED_BY_DOCTOR":
                return "Rejected by doctor";
            case "RESCHEDULED_BY_DOCTOR":
                return "Rescheduled by doctor";
            case "DONE":
                return "Completed";
            case "CANCELLED":
            case "CANCELLED_BY_PATIENT":
            case "CANCELLED_BY_DOCTOR":
                return "Cancelled";
            case "PENDING_DOCTOR":
                return "Waiting for doctor review";
            default:
                return makeStatusReadable(status);
        }
    }

    private String getFriendlyPaymentStatus(String paymentStatus) {
        String status = normalizeStatus(paymentStatus);

        switch (status) {
            case "PENDING_STAFF_REVIEW":
                return "To be confirmed by clinic staff";
            case "PENDING_CONFIRMATION":
                return "Pending online payment confirmation";
            case "PAY_ON_SITE":
                return "Pay on site";
            case "PAID":
                return "Paid";
            case "UNPAID":
                return "Unpaid";
            default:
                return makeStatusReadable(status);
        }
    }

    private String normalizeStatus(String status) {
        return status == null ? "" : status.trim().toUpperCase().replace(" ", "_");
    }

    private String makeStatusReadable(String status) {
        if (status == null || status.trim().isEmpty()) {
            return "N/A";
        }

        String normalized = status.trim().replace("_", " ").toLowerCase();
        String[] words = normalized.split("\\s+");
        StringBuilder result = new StringBuilder();

        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }

            if (result.length() > 0) {
                result.append(" ");
            }

            result.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) {
                result.append(word.substring(1));
            }
        }

        return result.toString();
    }

    private Color getStatusColor(String status) {
        if (status == null) {
            return new Color(100, 100, 100);
        }

        switch (normalizeStatus(status)) {
            case "PAID":
            case "APPROVED":
            case "ACTIVE":
            case "DONE":
            case "FOR_DOCTOR_REVIEW":
                return new Color(22, 163, 74);

            case "PAY_ON_SITE":
            case "PENDING_CONFIRMATION":
            case "PENDING_STAFF_REVIEW":
            case "PENDING_GENERAL_STAFF":
            case "PENDING_DOCTOR_STAFF":
            case "PENDING_DOCTOR":
            case "PENDING":
            case "WAITING_FOR_GENERAL_STAFF":
            case "WAITING_FOR_DOCTOR":
            case "FOR_DOCTOR_STAFF":
                return new Color(217, 119, 6);

            case "RETURNED_BY_STAFF":
            case "RETURNED_TO_PATIENT":
            case "RETURNED_TO_GENERAL_STAFF":
            case "REJECTED":
            case "REJECTED_BY_GENERAL_STAFF":
            case "REJECTED_BY_DOCTOR_STAFF":
            case "REJECTED_BY_DOCTOR":
            case "CANCELLED":
            case "CANCELLED_BY_PATIENT":
            case "CANCELLED_BY_DOCTOR":
            case "DELETED":
                return new Color(153, 27, 27);

            default:
                return new Color(100, 100, 100);
        }
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "N/A" : value;
    }

    @Override
    protected void showInfo() {
        String message = "<html><body style='width:430px;'>"
                + "<center><h3>Patient Dashboard Guide</h3></center>"
                + "<b>This page is for patient users under the revised clinic-only MediFlow flow.</b><br><br>"
                + "<b>Features:</b>"
                + "<ul>"
                + "<li><b>Set Appointment:</b> Select symptoms, receive clinic specialization recommendation, then book.</li>"
                + "<li><b>Browse Clinics:</b> View clinic details, services, equipment, and events.</li>"
                + "<li><b>My Appointments:</b> View each appointment stage from clinic staff review to doctor approval.</li>"
                + "<li><b>History:</b> View completed, cancelled, and rejected appointments.</li>"
                + "<li><b>Prescriptions:</b> View RX prescriptions sent by doctors.</li>"
                + "<li><b>Notifications:</b> View appointment updates and clinic/doctor messages.</li>"
                + "</ul>"
                + "</body></html>";
        JOptionPane.showMessageDialog(this, message, "Patient Features", JOptionPane.INFORMATION_MESSAGE);
    }

    private static class SymptomItem {
        int id;
        String symptomName;
        String recommendedSpecialization;
        String severityTag;
        JCheckBox checkBox;
        JComboBox<String> severityCombo;
        JTextField daysField;
        String selectedSeverity = "Mild";
        String durationDays = "1";

        SymptomItem(int id, String symptomName, String recommendedSpecialization, String severityTag) {
            this.id = id;
            this.symptomName = symptomName;
            this.recommendedSpecialization = recommendedSpecialization;
            this.severityTag = severityTag;
        }
    }

    private static class PatientLocation {
        double latitude;
        double longitude;
        boolean hasLocation;

        PatientLocation(double latitude, double longitude, boolean hasLocation) {
            this.latitude = latitude;
            this.longitude = longitude;
            this.hasLocation = hasLocation;
        }
    }

    private static class ClinicCardData {
        int clinicId;
        String username;
        String name;
        String clinicType;
        String specialization;
        String address;
        String contact;
        String email;
        String hours;
        String department;
        String emergency;
        String description;
        double latitude;
        double longitude;
        boolean hasLocation;
        double distanceKm;
        boolean matchesRecommendation;

        ClinicCardData(int clinicId, String username, String name, String clinicType, String specialization,
                       String address, String contact, String email, String hours, String department,
                       String emergency, String description, double latitude, double longitude,
                       boolean hasLocation, double distanceKm, boolean matchesRecommendation) {
            this.clinicId = clinicId;
            this.username = username;
            this.name = name;
            this.clinicType = clinicType;
            this.specialization = specialization;
            this.address = address;
            this.contact = contact;
            this.email = email;
            this.hours = hours;
            this.department = department;
            this.emergency = emergency;
            this.description = description;
            this.latitude = latitude;
            this.longitude = longitude;
            this.hasLocation = hasLocation;
            this.distanceKm = distanceKm;
            this.matchesRecommendation = matchesRecommendation;
        }
    }

    private static class DoctorItem {
        String username;
        String fullName;
        String specialty;
        double consultationFee;
        boolean acceptsOnlinePayment;
        boolean acceptsF2FPayment;
        boolean allowsOnlineAppointment;
        boolean allowsF2FAppointment;
        String gcashNumber;

        DoctorItem(String username, String fullName, String specialty, double consultationFee,
                   boolean acceptsOnlinePayment, boolean acceptsF2FPayment,
                   boolean allowsOnlineAppointment, boolean allowsF2FAppointment,
                   String gcashNumber) {
            this.username = username;
            this.fullName = fullName;
            this.specialty = specialty;
            this.consultationFee = consultationFee;
            this.acceptsOnlinePayment = acceptsOnlinePayment;
            this.acceptsF2FPayment = acceptsF2FPayment;
            this.allowsOnlineAppointment = allowsOnlineAppointment;
            this.allowsF2FAppointment = allowsF2FAppointment;
            this.gcashNumber = gcashNumber;
        }

        @Override
        public String toString() {
            if ("RECOMMEND".equals(username)) {
                return fullName;
            }
            return fullName + " - " + specialty;
        }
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

    private static class ActiveAppointmentData {
        int appointmentId;
        String patientUsername;
        String doctorUsername;
        String doctorName;
        String clinicUsername;
        String clinicName;
        String appointmentDate;
        String appointmentTime;
        String consultationMode;
        String reasonForVisit;
        String medicalHistory;
        String receiptNumber;
        double appointmentFee;

        ActiveAppointmentData(int appointmentId, String patientUsername, String doctorUsername, String doctorName,
                              String clinicUsername, String clinicName, String appointmentDate, String appointmentTime,
                              String consultationMode, String reasonForVisit, String medicalHistory,
                              String receiptNumber, double appointmentFee) {
            this.appointmentId = appointmentId;
            this.patientUsername = patientUsername;
            this.doctorUsername = doctorUsername;
            this.doctorName = doctorName;
            this.clinicUsername = clinicUsername;
            this.clinicName = clinicName;
            this.appointmentDate = appointmentDate;
            this.appointmentTime = appointmentTime;
            this.consultationMode = consultationMode;
            this.reasonForVisit = reasonForVisit;
            this.medicalHistory = medicalHistory;
            this.receiptNumber = receiptNumber;
            this.appointmentFee = appointmentFee;
        }
    }
}


