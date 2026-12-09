/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.admin;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

import medflow.components.DashboardFrame;
import medflow.components.UITheme;
import medflow.database.DBConnection;
import medflow.session.AppSession;
import medflow.services.NotificationService;


public class ProgrammerDashboard extends DashboardFrame {

    private JButton btnHome;

    public ProgrammerDashboard() {
        super("MediFlow - Programmer Dashboard", "Programmer Dashboard",
                UITheme.PROGRAMMER_PRIMARY, UITheme.PROGRAMMER_DARK);

        buildSidebar();

        setActiveSidebarButton(btnHome);
        setContentBackground(new Color(240, 253, 244));
        showHomeContent();
    }
    
    private boolean isFacilityPaymentPaid(String facilityUsername, String facilityType) {
    String query = "SELECT payment_status "
            + "FROM facility_registration_payments "
            + "WHERE facility_username = ? AND facility_type = ? "
            + "ORDER BY created_at DESC LIMIT 1";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, facilityUsername);
        pst.setString(2, facilityType);

        ResultSet rs = pst.executeQuery();

        if (rs.next()) {
            return "PAID".equalsIgnoreCase(rs.getString("payment_status"));
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return false;
    }
    
    
    private void buildSidebar() {
        btnHome = addSidebarButton("  Home");
        JButton btnPendingHospitals = addSidebarButton("  Pending Hospitals");
        JButton btnAllHospitals = addSidebarButton("  All Hospitals");
        JButton btnPendingClinics = addSidebarButton("  Pending Clinics");
        JButton btnAllClinics = addSidebarButton("  All Clinics");
        JButton btnPayments = addSidebarButton("  Payments");
        JButton btnReports = addSidebarButton("  Reports");

        btnHome.addActionListener(e -> {
            setActiveSidebarButton(btnHome);
            setContentBackground(new Color(240, 253, 244));
            showHomeContent();
        });

        btnPendingHospitals.addActionListener(e -> {
            setActiveSidebarButton(btnPendingHospitals);
            setContentBackground(new Color(239, 246, 255));
            showPendingHospitalCards();
        });

        btnAllHospitals.addActionListener(e -> {
            setActiveSidebarButton(btnAllHospitals);
            setContentBackground(new Color(240, 249, 255));
            showAllHospitalCards();
        });

        btnPendingClinics.addActionListener(e -> {
            setActiveSidebarButton(btnPendingClinics);
            setContentBackground(new Color(253, 242, 248));
            showPendingClinicCards();
        });

        btnAllClinics.addActionListener(e -> {
            setActiveSidebarButton(btnAllClinics);
            setContentBackground(new Color(252, 231, 243));
            showAllClinicCards();
        });

        btnReports.addActionListener(e -> {
            setActiveSidebarButton(btnReports);
            setContentBackground(new Color(245, 245, 245));
            showProgrammerReports();
        });

       btnPayments.addActionListener(e -> {
            setActiveSidebarButton(btnPayments);
            setContentBackground(new Color(255, 251, 235));
            showFacilityPayments();
        });
    }

    private void showHomeContent() {
        clearContent();

        JLabel title = new JLabel("Welcome to Programmer Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 35, 650, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Manage hospital and clinic approvals, payments, reports, and deleted accounts.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 80, 750, 30);
        contentPanel.add(subtitle);

        JPanel card1 = createCard(40, 140, 260, 190);
        JLabel c1Title = new JLabel("Pending Hospitals");
        c1Title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c1Title.setBounds(20, 20, 220, 30);
        card1.add(c1Title);

        JLabel c1Desc = new JLabel("<html>Review hospital accounts waiting for programmer approval.</html>");
        c1Desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c1Desc.setBounds(20, 60, 210, 75);
        card1.add(c1Desc);

        JButton c1Btn = createPrimaryButton("Review", 20, 145, 110, 32);
        c1Btn.addActionListener(e -> showPendingHospitalCards());
        card1.add(c1Btn);
        contentPanel.add(card1);

        JPanel card2 = createCard(330, 140, 260, 190);
        JLabel c2Title = new JLabel("All Hospitals");
        c2Title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c2Title.setBounds(20, 20, 220, 30);
        card2.add(c2Title);

        JLabel c2Desc = new JLabel("<html>View all hospital records and delete accounts if necessary.</html>");
        c2Desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c2Desc.setBounds(20, 60, 210, 75);
        card2.add(c2Desc);

        JButton c2Btn = createPrimaryButton("View", 20, 145, 110, 32);
        c2Btn.addActionListener(e -> showAllHospitalCards());
        card2.add(c2Btn);
        contentPanel.add(card2);

        JPanel card3 = createCard(620, 140, 260, 190);
        JLabel c3Title = new JLabel("Payments");
        c3Title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c3Title.setBounds(20, 20, 220, 30);
        card3.add(c3Title);

        JLabel c3Desc = new JLabel("<html>Review payment records before activating paid system features.</html>");
        c3Desc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        c3Desc.setBounds(20, 60, 210, 75);
        card3.add(c3Desc);

        JButton c3Btn = createPrimaryButton("Open", 20, 145, 110, 32);
        c3Btn.addActionListener(e -> showFacilityPayments());
        card3.add(c3Btn);
        contentPanel.add(card3);

        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    
    private void showPendingClinicCards() {
    clearContent();

    JLabel title = new JLabel("Pending Clinic Applications");
    title.setFont(new Font("Segoe UI", Font.BOLD, 30));
    title.setForeground(new Color(40, 40, 40));
    title.setBounds(40, 25, 600, 45);
    contentPanel.add(title);

    JLabel subtitle = new JLabel("Review submitted clinic profiles and approve, reject, or delete accounts.");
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

    String query = "SELECT c.username, c.clinic_name, c.clinic_type, c.address, "
            + "c.dohlto_number, c.dohlto_expiry, c.nhfr_code, c.philhealth_status, "
            + "c.philhealth_expiry, c.contact_number, c.email, c.operating_hours, "
            + "c.department, c.emergency_contact_number, c.description, c.status, "
            + "u.status AS user_status "
            + "FROM clinics c "
            + "JOIN users u ON c.username = u.username "
            + "WHERE c.status = 'pending' OR u.status = 'pending' "
            + "ORDER BY c.created_at DESC";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query);
         ResultSet rs = pst.executeQuery()) {

        boolean hasData = false;

        while (rs.next()) {
            hasData = true;

            JPanel card = createClinicApprovalCard(
                    rs.getString("username"),
                    rs.getString("clinic_name"),
                    rs.getString("clinic_type"),
                    rs.getString("address"),
                    rs.getString("dohlto_number"),
                    rs.getString("dohlto_expiry"),
                    rs.getString("nhfr_code"),
                    rs.getString("philhealth_status"),
                    rs.getString("philhealth_expiry"),
                    rs.getString("contact_number"),
                    rs.getString("email"),
                    rs.getString("operating_hours"),
                    rs.getString("department"),
                    rs.getString("emergency_contact_number"),
                    rs.getString("description"),
                    rs.getString("status"),
                    true
            );

            cardsPanel.add(card);
        }

        if (!hasData) {
            JLabel noData = new JLabel("No pending clinic applications found.");
            noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
            noData.setForeground(new Color(100, 100, 100));
            noData.setBounds(45, 130, 500, 40);
            contentPanel.add(noData);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading pending clinics: " + e.getMessage());
    }

    contentPanel.revalidate();
    contentPanel.repaint();
    }
    
    private void showPendingHospitalCards() {
        clearContent();

        JLabel title = new JLabel("Pending Hospital Applications");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 600, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Review submitted hospital profiles and approve, reject, or delete accounts.");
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

        String query = "SELECT h.username, h.display_name, h.hospital_address, h.hospital_category, "
                + "h.dohlto_number, h.dohlto_expiry, h.nhfr_code, h.philhealth_status, "
                + "h.philhealth_expiry, h.contact_number, h.email, h.operating_hours, "
                + "h.departments, h.emergency_contact_number, h.description, h.status, u.status AS user_status "
                + "FROM hospitals h "
                + "JOIN users u ON h.username = u.username "
                + "WHERE h.status = 'pending' OR u.status = 'pending' "
                + "ORDER BY h.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;

                JPanel card = createHospitalApprovalCard(
                        rs.getString("username"),
                        rs.getString("display_name"),
                        rs.getString("hospital_address"),
                        rs.getString("hospital_category"),
                        rs.getString("dohlto_number"),
                        rs.getString("dohlto_expiry"),
                        rs.getString("nhfr_code"),
                        rs.getString("philhealth_status"),
                        rs.getString("philhealth_expiry"),
                        rs.getString("contact_number"),
                        rs.getString("email"),
                        rs.getString("operating_hours"),
                        rs.getString("departments"),
                        rs.getString("emergency_contact_number"),
                        rs.getString("description"),
                        rs.getString("status"),
                        true
                );

                cardsPanel.add(card);
            }

            if (!hasData) {
                JLabel noData = new JLabel("No pending hospital applications found.");
                noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
                noData.setForeground(new Color(100, 100, 100));
                noData.setBounds(45, 130, 500, 40);
                contentPanel.add(noData);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading pending hospitals: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    
    private void showAllClinicCards() {
    clearContent();

    JLabel title = new JLabel("All Clinic Accounts");
    title.setFont(new Font("Segoe UI", Font.BOLD, 30));
    title.setForeground(new Color(40, 40, 40));
    title.setBounds(40, 25, 600, 45);
    contentPanel.add(title);

    JLabel subtitle = new JLabel("View clinic accounts and delete accounts when needed.");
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

    String query = "SELECT username, clinic_name, clinic_type, address, "
            + "dohlto_number, dohlto_expiry, nhfr_code, philhealth_status, "
            + "philhealth_expiry, contact_number, email, operating_hours, "
            + "department, emergency_contact_number, description, status "
            + "FROM clinics "
            + "ORDER BY clinic_name ASC";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query);
         ResultSet rs = pst.executeQuery()) {

        boolean hasData = false;

        while (rs.next()) {
            hasData = true;

            JPanel card = createClinicApprovalCard(
                    rs.getString("username"),
                    rs.getString("clinic_name"),
                    rs.getString("clinic_type"),
                    rs.getString("address"),
                    rs.getString("dohlto_number"),
                    rs.getString("dohlto_expiry"),
                    rs.getString("nhfr_code"),
                    rs.getString("philhealth_status"),
                    rs.getString("philhealth_expiry"),
                    rs.getString("contact_number"),
                    rs.getString("email"),
                    rs.getString("operating_hours"),
                    rs.getString("department"),
                    rs.getString("emergency_contact_number"),
                    rs.getString("description"),
                    rs.getString("status"),
                    false
            );

            cardsPanel.add(card);
        }

        if (!hasData) {
            JLabel noData = new JLabel("No clinic records found.");
            noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
            noData.setForeground(new Color(100, 100, 100));
            noData.setBounds(45, 130, 500, 40);
            contentPanel.add(noData);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading clinics: " + e.getMessage());
    }

    contentPanel.revalidate();
    contentPanel.repaint();
    }
    
    private void showAllHospitalCards() {
        clearContent();

        JLabel title = new JLabel("All Hospital Accounts");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 600, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("View hospital accounts and delete accounts when needed.");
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

        String query = "SELECT h.username, h.display_name, h.hospital_address, h.hospital_category, "
                + "h.dohlto_number, h.dohlto_expiry, h.nhfr_code, h.philhealth_status, "
                + "h.philhealth_expiry, h.contact_number, h.email, h.operating_hours, "
                + "h.departments, h.emergency_contact_number, h.description, h.status "
                + "FROM hospitals h "
                + "ORDER BY h.display_name ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;

                JPanel card = createHospitalApprovalCard(
                        rs.getString("username"),
                        rs.getString("display_name"),
                        rs.getString("hospital_address"),
                        rs.getString("hospital_category"),
                        rs.getString("dohlto_number"),
                        rs.getString("dohlto_expiry"),
                        rs.getString("nhfr_code"),
                        rs.getString("philhealth_status"),
                        rs.getString("philhealth_expiry"),
                        rs.getString("contact_number"),
                        rs.getString("email"),
                        rs.getString("operating_hours"),
                        rs.getString("departments"),
                        rs.getString("emergency_contact_number"),
                        rs.getString("description"),
                        rs.getString("status"),
                        false
                );

                cardsPanel.add(card);
            }

            if (!hasData) {
                JLabel noData = new JLabel("No hospital records found.");
                noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
                noData.setForeground(new Color(100, 100, 100));
                noData.setBounds(45, 130, 500, 40);
                contentPanel.add(noData);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading hospitals: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    
    private JPanel createClinicApprovalCard(
        String username,
        String name,
        String clinicType,
        String address,
        String dohltoNumber,
        String dohltoExpiry,
        String nhfrCode,
        String philhealthStatus,
        String philhealthExpiry,
        String contact,
        String email,
        String hours,
        String department,
        String emergency,
        String description,
        String status,
        boolean pendingMode
) {
    JPanel card = new JPanel(null);
    card.setPreferredSize(new Dimension(430, 375));
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 230)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
    ));

    JLabel lblName = new JLabel("<html><b>" + safe(name) + "</b></html>");
    lblName.setFont(new Font("Segoe UI", Font.BOLD, 18));
    lblName.setForeground(new Color(190, 24, 93));
    lblName.setBounds(20, 12, 380, 55);
    card.add(lblName);

    JLabel lblUsername = new JLabel("Username: " + safe(username));
    lblUsername.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblUsername.setBounds(20, 70, 390, 22);
    card.add(lblUsername);

    JLabel lblStatus = new JLabel("Status: " + safe(status));
    lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
    lblStatus.setForeground(getStatusColor(status));
    lblStatus.setBounds(20, 95, 390, 22);
    card.add(lblStatus);

    JLabel lblAddress = new JLabel("<html>Address: " + safe(address) + "</html>");
    lblAddress.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblAddress.setBounds(20, 120, 390, 40);
    card.add(lblAddress);

    JLabel lblType = new JLabel("Clinic Type: " + safe(clinicType));
    lblType.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblType.setBounds(20, 165, 390, 22);
    card.add(lblType);

    JTextArea txtDesc = new JTextArea(safe(description));
    txtDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    txtDesc.setLineWrap(true);
    txtDesc.setWrapStyleWord(true);
    txtDesc.setEditable(false);
    txtDesc.setBackground(Color.WHITE);
    txtDesc.setBounds(20, 195, 390, 55);
    card.add(txtDesc);

    JButton btnDetails = createPrimaryButton("Details", 20, 265, 185, 32);
    btnDetails.addActionListener(e -> showClinicDetails(
            username, name, clinicType, address, dohltoNumber, dohltoExpiry,
            nhfrCode, philhealthStatus, philhealthExpiry, contact, email,
            hours, department, emergency, description, status
    ));
    card.add(btnDetails);

    JButton btnDelete = createDangerButton("Delete", 215, 265, 195, 32);
    btnDelete.addActionListener(e -> deleteClinic(username, name));
    card.add(btnDelete);

    if (pendingMode) {
        JButton btnApprove = createPrimaryButton("Approve", 20, 305, 185, 38);
        btnApprove.addActionListener(e -> approveClinic(username, name));
        card.add(btnApprove);

        JButton btnReject = createWarningButton("Reject", 215, 305, 195, 38);
        btnReject.addActionListener(e -> rejectClinic(username, name));
        card.add(btnReject);
    }

    return card;
    }
    
    private JPanel createHospitalApprovalCard(
            String username,
            String name,
            String address,
            String category,
            String dohltoNumber,
            String dohltoExpiry,
            String nhfrCode,
            String philhealthStatus,
            String philhealthExpiry,
            String contact,
            String email,
            String hours,
            String departments,
            String emergency,
            String description,
            String status,
            boolean pendingMode
    ) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(430, 375));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblName = new JLabel("<html><b>" + safe(name) + "</b></html>");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblName.setForeground(new Color(22, 101, 52));
        lblName.setBounds(20, 12, 380, 55);
        card.add(lblName);

        JLabel lblUsername = new JLabel("Username: " + safe(username));
        lblUsername.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUsername.setBounds(20, 70, 390, 22);
        card.add(lblUsername);

        JLabel lblStatus = new JLabel("Status: " + safe(status));
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatus.setForeground(getStatusColor(status));
        lblStatus.setBounds(20, 95, 390, 22);
        card.add(lblStatus);

        JLabel lblAddress = new JLabel("<html>Address: " + safe(address) + "</html>");
        lblAddress.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblAddress.setBounds(20, 120, 390, 40);
        card.add(lblAddress);

        JLabel lblCategory = new JLabel("Category: " + safe(category));
        lblCategory.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblCategory.setBounds(20, 165, 390, 22);
        card.add(lblCategory);

        JTextArea txtDesc = new JTextArea(safe(description));
        txtDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setEditable(false);
        txtDesc.setBackground(Color.WHITE);
        txtDesc.setBounds(20, 195, 390, 55);
        card.add(txtDesc);

        JButton btnDetails = createPrimaryButton("Details", 20, 265, 185, 32);
        btnDetails.addActionListener(e -> showHospitalDetails(
                username, name, address, category, dohltoNumber, dohltoExpiry,
                nhfrCode, philhealthStatus, philhealthExpiry, contact, email,
                hours, departments, emergency, description, status
        ));
        card.add(btnDetails);

        JButton btnDelete = createDangerButton("Delete", 215, 265, 195, 32);
        btnDelete.addActionListener(e -> deleteHospital(username, name));
        card.add(btnDelete);

        if (pendingMode) {
            JButton btnApprove = createPrimaryButton("Approve", 20, 305, 185, 38);
            btnApprove.addActionListener(e -> approveHospital(username, name));
            card.add(btnApprove);

            JButton btnReject = createWarningButton("Reject", 215, 305, 195, 38);
            btnReject.addActionListener(e -> rejectHospital(username, name));
            card.add(btnReject);
        }

        return card;
    }

    private JButton createDangerButton(String text, int x, int y, int w, int h) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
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
    
    private void markFacilityPaymentPaid(String facilityUsername, String facilityType, String facilityName) {
    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Mark registration payment as PAID for:\n\n" + facilityName,
            "Confirm Payment",
            JOptionPane.YES_NO_OPTION
    );

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    String receiptNumber = "MF-FAC-" + System.currentTimeMillis();

    String query = "UPDATE facility_registration_payments "
            + "SET payment_status = 'PAID', "
            + "receipt_number = ?, "
            + "paid_at = CURRENT_TIMESTAMP "
            + "WHERE facility_username = ? AND facility_type = ?";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query)) {

        pst.setString(1, receiptNumber);
        pst.setString(2, facilityUsername);
        pst.setString(3, facilityType);

        int rows = pst.executeUpdate();

        if (rows > 0) {
            NotificationService.sendOutsideTransaction(
                    facilityUsername,
                    AppSession.loggedInUsername,
                    "Programmer",
                    "FACILITY_PAYMENT_PAID",
                    null,
                    "Registration Payment Confirmed",
                    "Your " + facilityType.toLowerCase() + " registration payment has been confirmed.\n\n"
                            + "Receipt No.: " + receiptNumber
            );

            JOptionPane.showMessageDialog(this,
                    "Payment marked as PAID.\n\nReceipt No.: " + receiptNumber);
        } else {
            JOptionPane.showMessageDialog(this,
                    "No payment record found for this " + facilityType.toLowerCase() + ".");
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error marking payment as paid: " + e.getMessage());
    }
    }
    
    private void approveClinic(String username, String name) {
        
    if (!isFacilityPaymentPaid(username, "Clinic")) {
        JOptionPane.showMessageDialog(this,
                "This clinic cannot be approved yet.\n\nRegistration payment is still UNPAID.");
        return;
    }
    int confirm = JOptionPane.showConfirmDialog(
            this,
            "Approve this clinic account?\n\n" + name,
            "Confirm Approval",
            JOptionPane.YES_NO_OPTION
    );

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    String updateClinic = "UPDATE clinics SET status = 'active' WHERE username = ?";
    String updateUser = "UPDATE users SET status = 'approved' WHERE username = ?";

    try (Connection conn = DBConnection.getConnection()) {
        conn.setAutoCommit(false);

        try (PreparedStatement pstClinic = conn.prepareStatement(updateClinic);
             PreparedStatement pstUser = conn.prepareStatement(updateUser)) {

            pstClinic.setString(1, username);
            pstClinic.executeUpdate();

            pstUser.setString(1, username);
            pstUser.executeUpdate();

            NotificationService.send(
                    conn,
                    username,
                    AppSession.loggedInUsername,
                    "Programmer",
                    "ACCOUNT_APPROVED",
                    null,
                    "Clinic Application Approved",
                    "Your clinic application has been approved. You may now access your clinic dashboard."
            );

            conn.commit();

            JOptionPane.showMessageDialog(this, "Clinic approved successfully.");
            showPendingClinicCards();

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error approving clinic: " + e.getMessage());
    }
    }
    
    private void approveHospital(String username, String name) {
        
        
        if (!isFacilityPaymentPaid(username, "Hospital")) {
            JOptionPane.showMessageDialog(this,
                    "This hospital cannot be approved yet.\n\nRegistration payment is still UNPAID.");
            return;
        }
        
        
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Approve this hospital account?\n\n" + name,
                "Confirm Approval",
                JOptionPane.YES_NO_OPTION
        );
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String updateHospital = "UPDATE hospitals SET status = 'active' WHERE username = ?";
        String updateUser = "UPDATE users SET status = 'approved' WHERE username = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstHospital = conn.prepareStatement(updateHospital);
                 PreparedStatement pstUser = conn.prepareStatement(updateUser)) {

                pstHospital.setString(1, username);
                pstHospital.executeUpdate();

                pstUser.setString(1, username);
                pstUser.executeUpdate();

                conn.commit();

                JOptionPane.showMessageDialog(this, "Hospital approved successfully.");
                showPendingHospitalCards();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error approving hospital: " + e.getMessage());
        }
    }
    
    private void rejectClinic(String username, String name) {
    String reason = JOptionPane.showInputDialog(
            this,
            "Enter rejection reason for:\n" + name,
            "Reject Clinic",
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

    String updateClinic = "UPDATE clinics SET status = 'rejected' WHERE username = ?";
    String updateUser = "UPDATE users SET status = 'rejected' WHERE username = ?";
    String insertReason = "INSERT INTO account_rejection_reasons "
            + "(username, account_type, rejected_by_username, rejected_by_role, reason) "
            + "VALUES (?, 'Clinic', ?, 'Programmer', ?)";

    try (Connection conn = DBConnection.getConnection()) {
        conn.setAutoCommit(false);

        try (PreparedStatement pstClinic = conn.prepareStatement(updateClinic);
             PreparedStatement pstUser = conn.prepareStatement(updateUser);
             PreparedStatement pstReason = conn.prepareStatement(insertReason)) {

            pstClinic.setString(1, username);
            pstClinic.executeUpdate();

            pstUser.setString(1, username);
            pstUser.executeUpdate();

            pstReason.setString(1, username);
            pstReason.setString(2, AppSession.loggedInUsername);
            pstReason.setString(3, reason);
            pstReason.executeUpdate();

            NotificationService.send(
                    conn,
                    username,
                    AppSession.loggedInUsername,
                    "Programmer",
                    "ACCOUNT_REJECTED",
                    null,
                    "Clinic Application Rejected",
                    "Your clinic application was rejected.\n\nReason: " + reason
            );

            conn.commit();

            JOptionPane.showMessageDialog(this, "Clinic rejected successfully.");
            showPendingClinicCards();

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error rejecting clinic: " + e.getMessage());
    }
    }
    
    private void rejectHospital(String username, String name) {
    String reason = JOptionPane.showInputDialog(
            this,
            "Enter rejection reason for:\n" + name,
            "Reject Hospital",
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

    String updateHospital = "UPDATE hospitals SET status = 'rejected' WHERE username = ?";
    String updateUser = "UPDATE users SET status = 'rejected' WHERE username = ?";
    String insertReason = "INSERT INTO account_rejection_reasons "
            + "(username, account_type, rejected_by_username, rejected_by_role, reason) "
            + "VALUES (?, 'Hospital', ?, 'Programmer', ?)";

    try (Connection conn = DBConnection.getConnection()) {
        conn.setAutoCommit(false);

        try (PreparedStatement pstHospital = conn.prepareStatement(updateHospital);
             PreparedStatement pstUser = conn.prepareStatement(updateUser);
             PreparedStatement pstReason = conn.prepareStatement(insertReason)) {

            pstHospital.setString(1, username);
            pstHospital.executeUpdate();

            pstUser.setString(1, username);
            pstUser.executeUpdate();

            pstReason.setString(1, username);
            pstReason.setString(2, AppSession.loggedInUsername);
            pstReason.setString(3, reason);
            pstReason.executeUpdate();

            NotificationService.send(
                    conn,
                    username,
                    AppSession.loggedInUsername,
                    "Programmer",
                    "ACCOUNT_REJECTED",
                    null,
                    "Hospital Application Rejected",
                    "Your hospital application was rejected.\n\nReason: " + reason
            );

            conn.commit();

            JOptionPane.showMessageDialog(this, "Hospital rejected successfully.");
            showPendingHospitalCards();

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error rejecting hospital: " + e.getMessage());
    }
    }
    
    
    private void deleteClinic(String username, String name) {
    String reason = JOptionPane.showInputDialog(
            this,
            "Enter deletion reason for:\n" + name,
            "Delete Clinic Account",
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
            "This will mark the clinic account as deleted.\n\nContinue?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
    );

    if (confirm != JOptionPane.YES_OPTION) {
        return;
    }

    String updateClinic = "UPDATE clinics SET status = 'deleted' WHERE username = ?";
    String updateUser = "UPDATE users SET status = 'deleted' WHERE username = ?";
    String insertReason = "INSERT INTO account_deletion_reasons "
            + "(username, account_type, deleted_by_username, deleted_by_role, reason) "
            + "VALUES (?, 'Clinic', ?, 'Programmer', ?)";

    try (Connection conn = DBConnection.getConnection()) {
        conn.setAutoCommit(false);

        try (PreparedStatement pstClinic = conn.prepareStatement(updateClinic);
             PreparedStatement pstUser = conn.prepareStatement(updateUser);
             PreparedStatement pstReason = conn.prepareStatement(insertReason)) {

            pstClinic.setString(1, username);
            pstClinic.executeUpdate();

            pstUser.setString(1, username);
            pstUser.executeUpdate();

            pstReason.setString(1, username);
            pstReason.setString(2, AppSession.loggedInUsername);
            pstReason.setString(3, reason);
            pstReason.executeUpdate();

            NotificationService.send(
                    conn,
                    username,
                    AppSession.loggedInUsername,
                    "Programmer",
                    "ACCOUNT_DELETED",
                    null,
                    "Clinic Account Deleted",
                    "Your clinic account has been deleted.\n\nReason: " + reason
            );

            conn.commit();

            JOptionPane.showMessageDialog(this, "Clinic account deleted successfully.");
            showAllClinicCards();

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error deleting clinic: " + e.getMessage());
    }
    }
    
    private void deleteHospital(String username, String name) {
        String reason = JOptionPane.showInputDialog(
                this,
                "Enter deletion reason for:\n" + name,
                "Delete Hospital Account",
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
                "This will mark the hospital account as deleted.\n\nContinue?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String updateHospital = "UPDATE hospitals SET status = 'deleted' WHERE username = ?";
        String updateUser = "UPDATE users SET status = 'deleted' WHERE username = ?";
        String insertReason = "INSERT INTO account_deletion_reasons "
                + "(username, account_type, deleted_by_username, deleted_by_role, reason) "
                + "VALUES (?, 'Hospital', ?, 'Programmer', ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstHospital = conn.prepareStatement(updateHospital);
                 PreparedStatement pstUser = conn.prepareStatement(updateUser);
                 PreparedStatement pstReason = conn.prepareStatement(insertReason)) {

                pstHospital.setString(1, username);
                pstHospital.executeUpdate();

                pstUser.setString(1, username);
                pstUser.executeUpdate();

                pstReason.setString(1, username);
                pstReason.setString(2, AppSession.loggedInUsername);
                pstReason.setString(3, reason);
                pstReason.executeUpdate();

                conn.commit();

                JOptionPane.showMessageDialog(this, "Hospital account deleted successfully.");
                showAllHospitalCards();

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error deleting hospital: " + e.getMessage());
        }
    }
    
    
    private void showClinicDetails(
        String username,
        String name,
        String clinicType,
        String address,
        String dohltoNumber,
        String dohltoExpiry,
        String nhfrCode,
        String philhealthStatus,
        String philhealthExpiry,
        String contact,
        String email,
        String hours,
        String department,
        String emergency,
        String description,
        String status
) {
    String message = "<html><body style='width:480px;'>"
            + "<center><h2>" + safe(name) + "</h2></center>"
            + "<b>Username:</b> " + safe(username) + "<br>"
            + "<b>Status:</b> " + safe(status) + "<br><br>"
            + "<b>Clinic Type:</b> " + safe(clinicType) + "<br>"
            + "<b>Address:</b><br>" + safe(address) + "<br><br>"
            + "<b>DOH LTO Number:</b> " + safe(dohltoNumber) + "<br>"
            + "<b>DOH LTO Expiry:</b> " + safe(dohltoExpiry) + "<br>"
            + "<b>NHFR Code:</b> " + safe(nhfrCode) + "<br>"
            + "<b>PhilHealth Status:</b> " + safe(philhealthStatus) + "<br>"
            + "<b>PhilHealth Expiry:</b> " + safe(philhealthExpiry) + "<br><br>"
            + "<b>Contact:</b> " + safe(contact) + "<br>"
            + "<b>Email:</b> " + safe(email) + "<br>"
            + "<b>Operating Hours:</b> " + safe(hours) + "<br>"
            + "<b>Emergency Contact:</b> " + safe(emergency) + "<br><br>"
            + "<b>Department / Services Area:</b><br>" + safe(department) + "<br><br>"
            + "<b>Description:</b><br>" + safe(description)
            + "</body></html>";

    JOptionPane.showMessageDialog(this, message, "Clinic Details", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showHospitalDetails(
            String username,
            String name,
            String address,
            String category,
            String dohltoNumber,
            String dohltoExpiry,
            String nhfrCode,
            String philhealthStatus,
            String philhealthExpiry,
            String contact,
            String email,
            String hours,
            String departments,
            String emergency,
            String description,
            String status
    ) {
        String message = "<html><body style='width:480px;'>"
                + "<center><h2>" + safe(name) + "</h2></center>"
                + "<b>Username:</b> " + safe(username) + "<br>"
                + "<b>Status:</b> " + safe(status) + "<br><br>"
                + "<b>Address:</b><br>" + safe(address) + "<br><br>"
                + "<b>Category:</b> " + safe(category) + "<br>"
                + "<b>DOH LTO Number:</b> " + safe(dohltoNumber) + "<br>"
                + "<b>DOH LTO Expiry:</b> " + safe(dohltoExpiry) + "<br>"
                + "<b>NHFR Code:</b> " + safe(nhfrCode) + "<br>"
                + "<b>PhilHealth Status:</b> " + safe(philhealthStatus) + "<br>"
                + "<b>PhilHealth Expiry:</b> " + safe(philhealthExpiry) + "<br><br>"
                + "<b>Contact:</b> " + safe(contact) + "<br>"
                + "<b>Email:</b> " + safe(email) + "<br>"
                + "<b>Operating Hours:</b> " + safe(hours) + "<br>"
                + "<b>Emergency Contact:</b> " + safe(emergency) + "<br><br>"
                + "<b>Departments:</b><br>" + safe(departments) + "<br><br>"
                + "<b>Description:</b><br>" + safe(description)
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Hospital Details", JOptionPane.INFORMATION_MESSAGE);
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
    
    
    
    
    private void showProgrammerReports() {
        clearContent();

        JLabel title = new JLabel("System Reports");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 600, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Overall MediFlow account, appointment, payment, and activity summary.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 800, 30);
        contentPanel.add(subtitle);

        int totalHospitals = getReportCount("SELECT COUNT(*) FROM hospitals");
        int activeHospitals = getReportCount("SELECT COUNT(*) FROM hospitals WHERE status = 'active'");
        int pendingHospitals = getReportCount("SELECT COUNT(*) FROM hospitals WHERE status = 'pending'");

        int totalClinics = getReportCount("SELECT COUNT(*) FROM clinics");
        int activeClinics = getReportCount("SELECT COUNT(*) FROM clinics WHERE status = 'active'");
        int pendingClinics = getReportCount("SELECT COUNT(*) FROM clinics WHERE status = 'pending'");

        int totalDoctors = getReportCount("SELECT COUNT(*) FROM users WHERE account_type = 'Doctor'");
        int approvedDoctors = getReportCount("SELECT COUNT(*) FROM users WHERE account_type = 'Doctor' AND status = 'approved'");

        int totalStaff = getReportCount("SELECT COUNT(*) FROM users WHERE account_type = 'Staff'");
        int approvedStaff = getReportCount("SELECT COUNT(*) FROM users WHERE account_type = 'Staff' AND status = 'approved'");

        int activeAppointments = getReportCount("SELECT COUNT(*) FROM appointments");
        int pendingDoctorAppointments = getReportCount("SELECT COUNT(*) FROM appointments WHERE appointment_status = 'PENDING_DOCTOR'");
        int approvedAppointments = getReportCount("SELECT COUNT(*) FROM appointments WHERE appointment_status = 'APPROVED'");

        int completedAppointments = getReportCount("SELECT COUNT(*) FROM appointment_history WHERE final_status = 'DONE'");
        int cancelledAppointments = getReportCount("SELECT COUNT(*) FROM appointment_history WHERE final_status LIKE 'CANCELLED%'");
        int rejectedAppointments = getReportCount("SELECT COUNT(*) FROM appointment_history WHERE final_status LIKE 'REJECTED%'");

        int deletedAccounts = getReportCount("SELECT COUNT(*) FROM account_deletion_reasons");

        double medicalReceiptTotal = getReportAmount("SELECT IFNULL(SUM(amount), 0) FROM medical_receipts WHERE payment_status = 'PAID'");
        double facilityPaymentTotal = getReportAmount("SELECT IFNULL(SUM(amount), 0) FROM facility_registration_payments WHERE payment_status = 'PAID'");

        int x1 = 40;
        int x2 = 330;
        int x3 = 620;

        int y1 = 125;
        int y2 = 260;
        int y3 = 395;

        contentPanel.add(createReportStatCard("Hospitals", totalHospitals, "Active: " + activeHospitals + " | Pending: " + pendingHospitals, x1, y1));
        contentPanel.add(createReportStatCard("Clinics", totalClinics, "Active: " + activeClinics + " | Pending: " + pendingClinics, x2, y1));
        contentPanel.add(createReportStatCard("Deleted Accounts", deletedAccounts, "Accounts marked as deleted", x3, y1));

        contentPanel.add(createReportStatCard("Doctors", totalDoctors, "Approved: " + approvedDoctors, x1, y2));
        contentPanel.add(createReportStatCard("Staff", totalStaff, "Approved: " + approvedStaff, x2, y2));
        contentPanel.add(createReportStatCard("Active Appointments", activeAppointments, "Pending Doctor: " + pendingDoctorAppointments + " | Approved: " + approvedAppointments, x3, y2));

        contentPanel.add(createReportStatCard("Completed Appointments", completedAppointments, "Marked as done", x1, y3));
        contentPanel.add(createReportStatCard("Cancelled / Rejected", cancelledAppointments + rejectedAppointments, "Cancelled: " + cancelledAppointments + " | Rejected: " + rejectedAppointments, x2, y3));
        contentPanel.add(createReportMoneyCard("Payments Collected", medicalReceiptTotal + facilityPaymentTotal,
                "Medical: PHP " + String.format("%.2f", medicalReceiptTotal)
                        + " | Facility: PHP " + String.format("%.2f", facilityPaymentTotal),
                x3, y3));

        JButton btnRefresh = createPrimaryButton("Refresh Reports", 40, 545, 180, 40);
        btnRefresh.addActionListener(e -> showProgrammerReports());
        contentPanel.add(btnRefresh);

        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    
    private JPanel createReportStatCard(String title, int value, String description, int x, int y) {
        JPanel card = createCard(x, y, 260, 110);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(70, 70, 70));
        lblTitle.setBounds(20, 15, 220, 25);
        card.add(lblTitle);

        JLabel lblValue = new JLabel(String.valueOf(value));
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblValue.setForeground(new Color(22, 101, 52));
        lblValue.setBounds(20, 40, 220, 40);
        card.add(lblValue);

        JLabel lblDesc = new JLabel("<html>" + safe(description) + "</html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDesc.setForeground(new Color(100, 100, 100));
        lblDesc.setBounds(20, 78, 220, 25);
        card.add(lblDesc);

        return card;
    }

    private JPanel createReportMoneyCard(String title, double value, String description, int x, int y) {
        JPanel card = createCard(x, y, 260, 110);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(70, 70, 70));
        lblTitle.setBounds(20, 15, 220, 25);
        card.add(lblTitle);

        JLabel lblValue = new JLabel("PHP " + String.format("%.2f", value));
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblValue.setForeground(new Color(22, 101, 52));
        lblValue.setBounds(20, 43, 230, 35);
        card.add(lblValue);

        JLabel lblDesc = new JLabel("<html>" + safe(description) + "</html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblDesc.setForeground(new Color(100, 100, 100));
        lblDesc.setBounds(20, 78, 230, 28);
        card.add(lblDesc);

        return card;
    }

    private int getReportCount(String query) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Report count error: " + e.getMessage());
        }

        return 0;
    }

    private double getReportAmount(String query) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Report amount error: " + e.getMessage());
        }

        return 0.00;
    }

    private void showFacilityPayments() {
    clearContent();

    JLabel title = new JLabel("Facility Registration Payments");
    title.setFont(new Font("Segoe UI", Font.BOLD, 30));
    title.setForeground(new Color(40, 40, 40));
    title.setBounds(40, 25, 700, 45);
    contentPanel.add(title);

    JLabel subtitle = new JLabel("Review hospital and clinic registration payments before approval.");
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

    String query = "SELECT facility_username, facility_type, facility_name, amount, "
         + "payment_method, payment_status, receipt_number, payee_gcash_number, "
         + "online_payment_reference, created_at, paid_at "
         + "FROM facility_registration_payments "
         + "ORDER BY created_at DESC";

    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pst = conn.prepareStatement(query);
         ResultSet rs = pst.executeQuery()) {

        boolean hasData = false;

        while (rs.next()) {
            hasData = true;

            JPanel card = createFacilityPaymentCard(
                    rs.getString("facility_username"),
                    rs.getString("facility_type"),
                    rs.getString("facility_name"),
                    rs.getDouble("amount"),
                    rs.getString("payment_method"),
                    rs.getString("payment_status"),
                    rs.getString("receipt_number"),
                    rs.getString("created_at"),
                    rs.getString("paid_at"),
                    rs.getString("payee_gcash_number"),
                    rs.getString("online_payment_reference")
            );

            cardsPanel.add(card);
        }

        if (!hasData) {
            JLabel noData = new JLabel("No facility payment records found.");
            noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
            noData.setForeground(new Color(100, 100, 100));
            noData.setBounds(45, 130, 600, 40);
            contentPanel.add(noData);
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading facility payments: " + e.getMessage());
    }

    contentPanel.revalidate();
    contentPanel.repaint();
}

private JPanel createFacilityPaymentCard(
        String facilityUsername,
        String facilityType,
        String facilityName,
        double amount,
        String paymentMethod,
        String paymentStatus,
        String receiptNumber,
        String createdAt,
        String paidAt,
        String payeeGcashNumber,
        String onlinePaymentReference
) {
    JPanel card = new JPanel(null);
    card.setPreferredSize(new Dimension(430, 380));
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 225, 230)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
    ));

    JLabel lblName = new JLabel("<html><b>" + safe(facilityName) + "</b></html>");
    lblName.setFont(new Font("Segoe UI", Font.BOLD, 18));
    lblName.setForeground(new Color(22, 101, 52));
    lblName.setBounds(20, 12, 380, 45);
    card.add(lblName);

    JLabel lblUsername = new JLabel("Username: " + safe(facilityUsername));
    lblUsername.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblUsername.setBounds(20, 60, 390, 22);
    card.add(lblUsername);

    JLabel lblType = new JLabel("Facility Type: " + safe(facilityType));
    lblType.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblType.setBounds(20, 85, 390, 22);
    card.add(lblType);

    JLabel lblAmount = new JLabel("Amount: PHP " + String.format("%.2f", amount));
    lblAmount.setFont(new Font("Segoe UI", Font.BOLD, 13));
    lblAmount.setBounds(20, 110, 390, 22);
    card.add(lblAmount);

    JLabel lblStatus = new JLabel("Payment Status: " + safe(paymentStatus));
    lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
    lblStatus.setForeground(getStatusColor(paymentStatus));
    lblStatus.setBounds(20, 135, 390, 22);
    card.add(lblStatus);

    JLabel lblMethod = new JLabel("Payment Method: " + safe(paymentMethod));
    lblMethod.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblMethod.setBounds(20, 160, 390, 22);
    card.add(lblMethod);

    JLabel lblReceipt = new JLabel("Receipt: " + safe(receiptNumber));
    lblReceipt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblReceipt.setBounds(20, 185, 390, 22);
    card.add(lblReceipt);

    JLabel lblGcash = new JLabel("Programmer GCash No.: " + safe(payeeGcashNumber));
    lblGcash.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblGcash.setBounds(20, 210, 390, 22);
    card.add(lblGcash);

    JLabel lblRef = new JLabel("GCash Reference No.: " + safe(onlinePaymentReference));
    lblRef.setFont(new Font("Segoe UI", Font.BOLD, 13));
    lblRef.setBounds(20, 235, 390, 22);
    card.add(lblRef);

    JLabel lblCreated = new JLabel("Created: " + safe(createdAt));
    lblCreated.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblCreated.setBounds(20, 260, 390, 22);
    card.add(lblCreated);

    JLabel lblPaid = new JLabel("Paid At: " + safe(paidAt));
    lblPaid.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    lblPaid.setBounds(20, 285, 390, 22);
    card.add(lblPaid);

    if (!"PAID".equalsIgnoreCase(paymentStatus)) {
        JButton btnMarkPaid = createPrimaryButton("Mark as Paid", 20, 325, 160, 32);
        btnMarkPaid.addActionListener(e -> {
            markFacilityPaymentPaid(facilityUsername, facilityType, facilityName);
            showFacilityPayments();
        });
        card.add(btnMarkPaid);
    } else {
        JLabel lblConfirmed = new JLabel("Payment already confirmed.");
        lblConfirmed.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        lblConfirmed.setForeground(new Color(22, 101, 52));
        lblConfirmed.setBounds(20, 325, 250, 25);
        card.add(lblConfirmed);
    }

    return card;
}
    
    
    @Override
    protected void showInfo() {
        String message = "<html><body style='width:430px;'>"
                + "<center><h3>Programmer Dashboard Guide</h3></center>"
                + "<b>This page is for programmer/admin account users.</b><br><br>"
                + "<b>Features:</b>"
                + "<ul>"
                + "<li><b>Pending Hospitals:</b> Review hospital applications.</li>"
                + "<li><b>Approve:</b> Allows the hospital to access its dashboard.</li>"
                + "<li><b>Reject:</b> Marks the hospital application as rejected.</li>"
                + "<li><b>Delete:</b> Marks account as deleted and saves reason.</li>"
                + "<li><b>All Hospitals:</b> View all submitted hospital accounts.</li>"
                + "</ul>"
                + "<b>Reminder:</b><br>"
                + "Deleted accounts are not removed from the database. Their status is changed to deleted."
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Programmer Features", JOptionPane.INFORMATION_MESSAGE);
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "N/A" : value;
    }
}