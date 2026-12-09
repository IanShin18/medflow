/*
 * Clean revised ProgrammerDashboard.java
 * Clinic-only post-defense revision
 */
package medflow.admin;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

import medflow.components.DashboardFrame;
import medflow.components.UITheme;
import medflow.components.CreateClinicAccountDialog;
import medflow.database.DBConnection;
import medflow.session.AppSession;
import medflow.components.UniversalNotificationDialog;
import medflow.components.UniversalEditProfileDialog;
import medflow.components.ProgrammerHelpMessagesDialog;
import medflow.components.AppUIConfig;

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

    private void buildSidebar() {
        btnHome = addSidebarButton("  Home");
        JButton btnCreateClinic = addSidebarButton("  Create Clinic");
        JButton btnClinicAccounts = addSidebarButton("  Clinic Accounts");
        JButton btnClinicPayments = addSidebarButton("  Clinic Payments");
        JButton btnReports = addSidebarButton("  Reports");
        JButton btnEditProfile = addSidebarButton("  Edit Profile");
        JButton btnNotifications = addSidebarButton("  Notifications");
        JButton btnHelpMessages = addSidebarButton("  Help Messages");

        btnHome.addActionListener(e -> {
            setActiveSidebarButton(btnHome);
            setContentBackground(new Color(240, 253, 244));
            showHomeContent();
        });

        btnCreateClinic.addActionListener(e -> {
            setActiveSidebarButton(btnCreateClinic);
            setContentBackground(new Color(245, 245, 245));
            CreateClinicAccountDialog.show(this);
            showClinicAccounts();
        });

        btnClinicAccounts.addActionListener(e -> {
            setActiveSidebarButton(btnClinicAccounts);
            setContentBackground(new Color(252, 231, 243));
            showClinicAccounts();
        });

        btnClinicPayments.addActionListener(e -> {
            setActiveSidebarButton(btnClinicPayments);
            setContentBackground(new Color(255, 251, 235));
            showClinicPayments();
        });

        btnReports.addActionListener(e -> {
            setActiveSidebarButton(btnReports);
            setContentBackground(new Color(245, 245, 245));
            showProgrammerReports();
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
        
        btnHelpMessages.addActionListener(e -> {
            setActiveSidebarButton(btnHelpMessages);
            setContentBackground(new Color(245, 245, 245));
            ProgrammerHelpMessagesDialog.show(this);
        });
    }

    private void showHomeContent() {
        clearContent();

        JLabel homeBg = AppUIConfig.createBackgroundOrPlaceholder(
                AppUIConfig.PROGRAMMER_HOME_BG,
                950,
                660,
                "PROGRAMMER HOME BACKGROUND PLACEHOLDER",
                new Color(240, 253, 244),
                new Color(140, 190, 160)
        );
        homeBg.setBounds(0, 0, 950, 660);
        contentPanel.add(homeBg);

        JLabel banner = AppUIConfig.createImageOrPlaceholder(
                AppUIConfig.PROGRAMMER_HOME_BANNER,
                860,
                150,
                "PROGRAMMER HOME BANNER PLACEHOLDER"
        );
        banner.setBounds(40, 30, 860, 150);
        contentPanel.add(banner);

        JLabel title = new JLabel("Programmer Dashboard");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(65, 55, 700, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Create clinic accounts, monitor clinic payment status, and view system reports.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(90, 90, 100));
        subtitle.setBounds(67, 100, 850, 30);
        contentPanel.add(subtitle);

        JLabel note = new JLabel("Clinic-only post-defense revision");
        note.setFont(new Font("Segoe UI", Font.BOLD, 15));
        note.setForeground(darkColor);
        note.setBounds(67, 132, 850, 30);
        contentPanel.add(note);

        JPanel card1 = createHomeActionCard(
                40,
                215,
                "Create Clinic",
                "Create a clinic login account with generated credentials.",
                "Create",
                AppUIConfig.ICON_PROGRAMMER_CREATE_CLINIC
        );
        JButton c1Btn = (JButton) card1.getClientProperty("actionButton");
        c1Btn.addActionListener(e -> {
            CreateClinicAccountDialog.show(this);
            showClinicAccounts();
        });
        contentPanel.add(card1);

        JPanel card2 = createHomeActionCard(
                330,
                215,
                "Clinic Accounts",
                "View clinic usernames, passwords, info status, and account status.",
                "View",
                AppUIConfig.ICON_PROGRAMMER_CLINICS
        );
        JButton c2Btn = (JButton) card2.getClientProperty("actionButton");
        c2Btn.addActionListener(e -> showClinicAccounts());
        contentPanel.add(card2);

        JPanel card3 = createHomeActionCard(
                620,
                215,
                "Clinic Payments",
                "Review registration payment records and mark payments as paid.",
                "Open",
                AppUIConfig.ICON_PROGRAMMER_PAYMENTS
        );
        JButton c3Btn = (JButton) card3.getClientProperty("actionButton");
        c3Btn.addActionListener(e -> showClinicPayments());
        contentPanel.add(card3);

        JPanel card4 = createHomeActionCard(
                40,
                430,
                "Reports",
                "View clinic-only account, appointment, payment, and activity summary.",
                "Reports",
                AppUIConfig.ICON_PROGRAMMER_REPORTS
        );
        JButton c4Btn = (JButton) card4.getClientProperty("actionButton");
        c4Btn.addActionListener(e -> showProgrammerReports());
        contentPanel.add(card4);

        JPanel card5 = createHomeActionCard(
                330,
                430,
                "Help Messages",
                "Read help/contact messages submitted by users.",
                "Open",
                AppUIConfig.ICON_PROGRAMMER_HELP_MESSAGES
        );
        JButton c5Btn = (JButton) card5.getClientProperty("actionButton");
        c5Btn.addActionListener(e -> ProgrammerHelpMessagesDialog.show(this));
        contentPanel.add(card5);

        JPanel card6 = createHomeActionCard(
                620,
                430,
                "Refresh",
                "Reload this dashboard home screen and update the view.",
                "Refresh",
                AppUIConfig.ICON_PROGRAMMER_REFRESH
        );
        JButton c6Btn = (JButton) card6.getClientProperty("actionButton");
        c6Btn.addActionListener(e -> showHomeContent());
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



    private void addProgrammerInnerPageBackground(String imagePath, String placeholderText) {
        JLabel bg = AppUIConfig.createBackgroundOrPlaceholder(
                imagePath,
                950,
                660,
                placeholderText,
                new Color(240, 253, 244),
                new Color(140, 190, 160)
        );

        bg.setBounds(0, 0, 950, 660);
        contentPanel.add(bg);
    }

    private void showClinicAccounts() {
        clearContent();

        
        addProgrammerInnerPageBackground(AppUIConfig.PROGRAMMER_CLINIC_ACCOUNTS_BG, "PROGRAMMER CLINIC ACCOUNTS BACKGROUND PLACEHOLDER");
JLabel title = new JLabel("Clinic Accounts");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 600, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Clinic-only account list. No pending hospital/clinic approval flow is used in the revised system.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 850, 30);
        contentPanel.add(subtitle);

        JButton btnRefresh = createPrimaryButton("Refresh", 760, 70, 120, 32);
        btnRefresh.addActionListener(e -> showClinicAccounts());
        contentPanel.add(btnRefresh);

        JPanel cardsPanel = new JPanel();
        cardsPanel.setLayout(new GridLayout(0, 2, 20, 20));
        cardsPanel.setBackground(contentPanel.getBackground());
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(cardsPanel);
        scrollPane.setBounds(40, 120, 860, 500);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);
        contentPanel.add(scrollPane);

        String query =
                "SELECT u.username, u.password, u.status AS user_status, u.info_status, "
                        + "c.clinic_name, c.clinic_type, c.specialization, c.address, "
                        + "c.contact_number, c.email, c.opening_time, c.closing_time, "
                        + "c.registration_status, c.payment_status, c.status AS clinic_status, "
                        + "c.created_at "
                        + "FROM users u "
                        + "LEFT JOIN clinics c ON u.username = c.username "
                        + "WHERE u.account_type = 'Clinic' "
                        + "ORDER BY c.clinic_name ASC, u.username ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;

                JPanel card = createClinicAccountCard(
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("user_status"),
                        rs.getString("info_status"),
                        rs.getString("clinic_name"),
                        rs.getString("clinic_type"),
                        rs.getString("specialization"),
                        rs.getString("address"),
                        rs.getString("contact_number"),
                        rs.getString("email"),
                        rs.getString("opening_time"),
                        rs.getString("closing_time"),
                        rs.getString("registration_status"),
                        rs.getString("payment_status"),
                        rs.getString("clinic_status"),
                        rs.getString("created_at")
                );

                cardsPanel.add(card);
            }

            if (!hasData) {
                JLabel noData = new JLabel("No clinic accounts found.");
                noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
                noData.setForeground(new Color(100, 100, 100));
                noData.setBounds(45, 130, 500, 40);
                contentPanel.add(noData);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading clinic accounts: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createClinicAccountCard(
            String username,
            String password,
            String userStatus,
            String infoStatus,
            String clinicName,
            String clinicType,
            String specialization,
            String address,
            String contactNumber,
            String email,
            String openingTime,
            String closingTime,
            String registrationStatus,
            String paymentStatus,
            String clinicStatus,
            String createdAt
    ) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(430, 390));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        String displayName = "N/A".equals(safe(clinicName)) ? safe(username) : safe(clinicName);

        JLabel lblName = new JLabel("<html><b>" + displayName + "</b></html>");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblName.setForeground(new Color(190, 24, 93));
        lblName.setBounds(20, 12, 390, 45);
        card.add(lblName);

        JLabel lblUsername = new JLabel("Username: " + safe(username));
        lblUsername.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUsername.setBounds(20, 60, 390, 22);
        card.add(lblUsername);

        JLabel lblPassword = new JLabel("Password: " + safe(password));
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPassword.setBounds(20, 85, 390, 22);
        card.add(lblPassword);

        JLabel lblUserStatus = new JLabel("Account Status: " + safe(userStatus));
        lblUserStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUserStatus.setForeground(getStatusColor(userStatus));
        lblUserStatus.setBounds(20, 110, 390, 22);
        card.add(lblUserStatus);

        String displayInfoStatus = "N/A".equals(safe(registrationStatus)) ? safe(infoStatus) : safe(registrationStatus);
        JLabel lblInfoStatus = new JLabel("Info Status: " + displayInfoStatus);
        lblInfoStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblInfoStatus.setBounds(20, 135, 390, 22);
        card.add(lblInfoStatus);

        JLabel lblPayment = new JLabel("Payment Status: " + safe(paymentStatus));
        lblPayment.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPayment.setForeground(getStatusColor(paymentStatus));
        lblPayment.setBounds(20, 160, 390, 22);
        card.add(lblPayment);

        JLabel lblContact = new JLabel("Contact: " + safe(contactNumber));
        lblContact.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblContact.setBounds(20, 185, 390, 22);
        card.add(lblContact);

        JLabel lblEmail = new JLabel("Email: " + safe(email));
        lblEmail.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblEmail.setBounds(20, 210, 390, 22);
        card.add(lblEmail);

        JLabel lblTime = new JLabel("Hours: " + safe(openingTime) + " - " + safe(closingTime));
        lblTime.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTime.setBounds(20, 235, 390, 22);
        card.add(lblTime);

        JTextArea txtAddress = new JTextArea("Address: " + safe(address));
        txtAddress.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtAddress.setLineWrap(true);
        txtAddress.setWrapStyleWord(true);
        txtAddress.setEditable(false);
        txtAddress.setBackground(Color.WHITE);
        txtAddress.setBounds(20, 265, 390, 45);
        card.add(txtAddress);

        JButton btnDetails = createPrimaryButton("Details", 20, 330, 120, 32);
        btnDetails.addActionListener(e -> showClinicDetails(
                username,
                password,
                userStatus,
                infoStatus,
                clinicName,
                clinicType,
                specialization,
                address,
                contactNumber,
                email,
                openingTime,
                closingTime,
                registrationStatus,
                paymentStatus,
                clinicStatus,
                createdAt
        ));
        card.add(btnDetails);

        JButton btnDelete = createDangerButton("Delete", 155, 330, 120, 32);
        btnDelete.addActionListener(e -> deleteClinic(username, displayName));
        card.add(btnDelete);

        return card;
    }

    private void showClinicDetails(
            String username,
            String password,
            String userStatus,
            String infoStatus,
            String clinicName,
            String clinicType,
            String specialization,
            String address,
            String contactNumber,
            String email,
            String openingTime,
            String closingTime,
            String registrationStatus,
            String paymentStatus,
            String clinicStatus,
            String createdAt
    ) {
        String displayName = "N/A".equals(safe(clinicName)) ? safe(username) : safe(clinicName);
        String displayInfoStatus = "N/A".equals(safe(registrationStatus)) ? safe(infoStatus) : safe(registrationStatus);

        String message = "<html><body style='width:500px;'>"
                + "<center><h2>" + displayName + "</h2></center>"
                + "<b>Username:</b> " + safe(username) + "<br>"
                + "<b>Password:</b> " + safe(password) + "<br>"
                + "<b>User Status:</b> " + safe(userStatus) + "<br>"
                + "<b>Info Status:</b> " + displayInfoStatus + "<br>"
                + "<b>Payment Status:</b> " + safe(paymentStatus) + "<br><br>"
                + "<b>Clinic Type:</b> " + safe(clinicType) + "<br>"
                + "<b>Specialization:</b> " + safe(specialization) + "<br>"
                + "<b>Address:</b><br>" + safe(address) + "<br><br>"
                + "<b>Contact Number:</b> " + safe(contactNumber) + "<br>"
                + "<b>Email:</b> " + safe(email) + "<br>"
                + "<b>Operating Time:</b> " + safe(openingTime) + " - " + safe(closingTime) + "<br>"
                + "<b>Clinic Status:</b> " + safe(clinicStatus) + "<br>"
                + "<b>Created At:</b> " + safe(createdAt)
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Clinic Details", JOptionPane.INFORMATION_MESSAGE);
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
        String insertNotification = "INSERT INTO system_notifications "
                + "(recipient_username, sender_username, sender_role, notification_type, reference_id, title, message, notification_status, is_read) "
                + "VALUES (?, ?, 'Programmer', 'ACCOUNT_DELETED', NULL, 'Clinic Account Deleted', ?, 'unread', 0)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstClinic = conn.prepareStatement(updateClinic);
                 PreparedStatement pstUser = conn.prepareStatement(updateUser);
                 PreparedStatement pstNotif = conn.prepareStatement(insertNotification)) {

                pstClinic.setString(1, username);
                pstClinic.executeUpdate();

                pstUser.setString(1, username);
                pstUser.executeUpdate();

                pstNotif.setString(1, username);
                pstNotif.setString(2, AppSession.loggedInUsername);
                pstNotif.setString(3, "Your clinic account has been deleted.\n\nReason: " + reason);
                pstNotif.executeUpdate();

                conn.commit();

                JOptionPane.showMessageDialog(this, "Clinic account marked as deleted.");
                showClinicAccounts();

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

    private void showClinicPayments() {
        clearContent();

        
        addProgrammerInnerPageBackground(AppUIConfig.PROGRAMMER_CLINIC_PAYMENTS_BG, "PROGRAMMER CLINIC PAYMENTS BACKGROUND PLACEHOLDER");
JLabel title = new JLabel("Clinic Registration Payments");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 700, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Review clinic registration payment records.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 800, 30);
        contentPanel.add(subtitle);

        JButton btnRefresh = createPrimaryButton("Refresh", 760, 70, 120, 32);
        btnRefresh.addActionListener(e -> showClinicPayments());
        contentPanel.add(btnRefresh);

        JPanel cardsPanel = new JPanel();
        cardsPanel.setLayout(new GridLayout(0, 2, 20, 20));
        cardsPanel.setBackground(contentPanel.getBackground());
        cardsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(cardsPanel);
        scrollPane.setBounds(40, 120, 860, 500);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);
        contentPanel.add(scrollPane);

        String query = "SELECT clinic_username, clinic_name, amount, payment_method, payment_status, "
                + "receipt_number, payment_note, payee_gcash_number, online_payment_reference, paid_at, created_at "
                + "FROM clinic_registration_payments "
                + "ORDER BY created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {

            boolean hasData = false;

            while (rs.next()) {
                hasData = true;

                JPanel card = createClinicPaymentCard(
                        rs.getString("clinic_username"),
                        rs.getString("clinic_name"),
                        rs.getDouble("amount"),
                        rs.getString("payment_method"),
                        rs.getString("payment_status"),
                        rs.getString("receipt_number"),
                        rs.getString("payment_note"),
                        rs.getString("payee_gcash_number"),
                        rs.getString("online_payment_reference"),
                        rs.getString("paid_at"),
                        rs.getString("created_at")
                );

                cardsPanel.add(card);
            }

            if (!hasData) {
                JLabel noData = new JLabel("No clinic payment records found.");
                noData.setFont(new Font("Segoe UI", Font.BOLD, 18));
                noData.setForeground(new Color(100, 100, 100));
                noData.setBounds(45, 130, 600, 40);
                contentPanel.add(noData);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading clinic payments: " + e.getMessage());
        }

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createClinicPaymentCard(
            String clinicUsername,
            String clinicName,
            double amount,
            String paymentMethod,
            String paymentStatus,
            String receiptNumber,
            String paymentNote,
            String payeeGcashNumber,
            String onlinePaymentReference,
            String paidAt,
            String createdAt
    ) {
        JPanel card = new JPanel(null);
        card.setPreferredSize(new Dimension(430, 385));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 230)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblName = new JLabel("<html><b>" + safe(clinicName) + "</b></html>");
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblName.setForeground(new Color(22, 101, 52));
        lblName.setBounds(20, 12, 380, 45);
        card.add(lblName);

        JLabel lblUsername = new JLabel("Clinic Username: " + safe(clinicUsername));
        lblUsername.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUsername.setBounds(20, 60, 390, 22);
        card.add(lblUsername);

        JLabel lblAmount = new JLabel("Amount: PHP " + String.format("%.2f", amount));
        lblAmount.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblAmount.setBounds(20, 85, 390, 22);
        card.add(lblAmount);

        JLabel lblStatus = new JLabel("Payment Status: " + safe(paymentStatus));
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblStatus.setForeground(getStatusColor(paymentStatus));
        lblStatus.setBounds(20, 110, 390, 22);
        card.add(lblStatus);

        JLabel lblMethod = new JLabel("Payment Method: " + safe(paymentMethod));
        lblMethod.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMethod.setBounds(20, 135, 390, 22);
        card.add(lblMethod);

        JLabel lblReceipt = new JLabel("Receipt: " + safe(receiptNumber));
        lblReceipt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblReceipt.setBounds(20, 160, 390, 22);
        card.add(lblReceipt);

        JLabel lblGcash = new JLabel("Programmer GCash No.: " + safe(payeeGcashNumber));
        lblGcash.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblGcash.setBounds(20, 185, 390, 22);
        card.add(lblGcash);

        JLabel lblRef = new JLabel("GCash Reference No.: " + safe(onlinePaymentReference));
        lblRef.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblRef.setBounds(20, 210, 390, 22);
        card.add(lblRef);

        JLabel lblCreated = new JLabel("Created: " + safe(createdAt));
        lblCreated.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblCreated.setBounds(20, 235, 390, 22);
        card.add(lblCreated);

        JLabel lblPaid = new JLabel("Paid At: " + safe(paidAt));
        lblPaid.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblPaid.setBounds(20, 260, 390, 22);
        card.add(lblPaid);

        JTextArea txtNote = new JTextArea("Note: " + safe(paymentNote));
        txtNote.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtNote.setLineWrap(true);
        txtNote.setWrapStyleWord(true);
        txtNote.setEditable(false);
        txtNote.setBackground(Color.WHITE);
        txtNote.setBounds(20, 290, 390, 40);
        card.add(txtNote);

        if (!"PAID".equalsIgnoreCase(paymentStatus)) {
            JButton btnMarkPaid = createPrimaryButton("Mark as Paid", 20, 340, 160, 32);
            btnMarkPaid.addActionListener(e -> {
                markClinicPaymentPaid(clinicUsername, clinicName);
                showClinicPayments();
            });
            card.add(btnMarkPaid);
        } else {
            JLabel lblConfirmed = new JLabel("Payment already confirmed.");
            lblConfirmed.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            lblConfirmed.setForeground(new Color(22, 101, 52));
            lblConfirmed.setBounds(20, 340, 250, 25);
            card.add(lblConfirmed);
        }

        return card;
    }

    private void markClinicPaymentPaid(String clinicUsername, String clinicName) {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Mark registration payment as PAID for:\n\n" + clinicName,
                "Confirm Payment",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String receiptNumber = "MF-CLINIC-" + System.currentTimeMillis();

        String updatePayment = "UPDATE clinic_registration_payments "
                + "SET payment_status = 'PAID', receipt_number = ?, paid_at = CURRENT_TIMESTAMP "
                + "WHERE clinic_username = ?";

        String updateClinic = "UPDATE clinics SET payment_status = 'PAID' WHERE username = ?";

        String insertNotification = "INSERT INTO system_notifications "
                + "(recipient_username, sender_username, sender_role, notification_type, reference_id, title, message, notification_status, is_read) "
                + "VALUES (?, ?, 'Programmer', 'CLINIC_PAYMENT_PAID', NULL, 'Clinic Payment Confirmed', ?, 'unread', 0)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pstPayment = conn.prepareStatement(updatePayment);
                 PreparedStatement pstClinic = conn.prepareStatement(updateClinic);
                 PreparedStatement pstNotif = conn.prepareStatement(insertNotification)) {

                pstPayment.setString(1, receiptNumber);
                pstPayment.setString(2, clinicUsername);
                pstPayment.executeUpdate();

                pstClinic.setString(1, clinicUsername);
                pstClinic.executeUpdate();

                pstNotif.setString(1, clinicUsername);
                pstNotif.setString(2, AppSession.loggedInUsername);
                pstNotif.setString(3, "Your clinic registration payment has been confirmed.\n\nReceipt No.: " + receiptNumber);
                pstNotif.executeUpdate();

                conn.commit();

                JOptionPane.showMessageDialog(this,
                        "Clinic payment marked as PAID.\n\nReceipt No.: " + receiptNumber);

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error marking clinic payment as paid: " + e.getMessage());
        }
    }

    private void showProgrammerReports() {
        clearContent();

        
        addProgrammerInnerPageBackground(AppUIConfig.PROGRAMMER_REPORTS_BG, "PROGRAMMER REPORTS BACKGROUND PLACEHOLDER");
JLabel title = new JLabel("System Reports");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(40, 40, 40));
        title.setBounds(40, 25, 600, 45);
        contentPanel.add(title);

        JLabel subtitle = new JLabel("Clinic-only MediFlow account, appointment, payment, and activity summary.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(42, 70, 800, 30);
        contentPanel.add(subtitle);

        int totalPatients = getReportCount("SELECT COUNT(*) FROM users WHERE account_type = 'Patient'");
        int totalClinics = getReportCount("SELECT COUNT(*) FROM users WHERE account_type = 'Clinic'");
        int activeClinics = getReportCount("SELECT COUNT(*) FROM clinics WHERE status = 'active'");
        int deletedClinics = getReportCount("SELECT COUNT(*) FROM users WHERE account_type = 'Clinic' AND status = 'deleted'");

        int registeredClinics = getReportCount("SELECT COUNT(*) FROM clinics WHERE registration_status = 'registered'");
        int infoClinics = getReportCount("SELECT COUNT(*) FROM clinics WHERE registration_status = 'info'");

        int paidClinics = getReportCount("SELECT COUNT(*) FROM clinic_registration_payments WHERE payment_status = 'PAID'");
        int unpaidClinics = getReportCount("SELECT COUNT(*) FROM clinic_registration_payments WHERE payment_status <> 'PAID'");

        int totalDoctors = getReportCount("SELECT COUNT(*) FROM users WHERE account_type = 'Doctor'");
        int totalStaff = getReportCount("SELECT COUNT(*) FROM users WHERE account_type = 'Staff' OR account_type = 'Doctor Staff'");

        int pendingBookings = getReportCount("SELECT COUNT(*) FROM appointment_pending");
        int activeAppointments = getReportCount("SELECT COUNT(*) FROM appointments");
        int completedAppointments = getReportCount("SELECT COUNT(*) FROM appointment_history WHERE final_status = 'DONE'");

        double clinicPaymentTotal = getReportAmount("SELECT IFNULL(SUM(amount), 0) FROM clinic_registration_payments WHERE payment_status = 'PAID'");
        double medicalPaymentTotal = getReportAmount("SELECT IFNULL(SUM(amount), 0) FROM medical_receipts WHERE payment_status = 'PAID'");

        int x1 = 40;
        int x2 = 330;
        int x3 = 620;

        int y1 = 125;
        int y2 = 260;
        int y3 = 395;

        contentPanel.add(createReportStatCard("Patients", totalPatients, "Registered patient users", x1, y1));
        contentPanel.add(createReportStatCard("Clinics", totalClinics, "Active: " + activeClinics + " | Deleted: " + deletedClinics, x2, y1));
        contentPanel.add(createReportStatCard("Clinic Info", registeredClinics, "Registered: " + registeredClinics + " | Info: " + infoClinics, x3, y1));

        contentPanel.add(createReportStatCard("Clinic Payments", paidClinics, "Paid: " + paidClinics + " | Unpaid: " + unpaidClinics, x1, y2));
        contentPanel.add(createReportStatCard("Doctors", totalDoctors, "Doctor accounts created by clinics", x2, y2));
        contentPanel.add(createReportStatCard("Staff", totalStaff, "General and doctor staff accounts", x3, y2));

        contentPanel.add(createReportStatCard("Pending Bookings", pendingBookings, "Waiting for staff routing", x1, y3));
        contentPanel.add(createReportStatCard("Active Appointments", activeAppointments, "Appointments currently active", x2, y3));
        contentPanel.add(createReportMoneyCard("Payments Collected", clinicPaymentTotal + medicalPaymentTotal,
                "Clinic: PHP " + String.format("%.2f", clinicPaymentTotal)
                        + " | Medical: PHP " + String.format("%.2f", medicalPaymentTotal),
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

    private Color getStatusColor(String status) {
        if (status == null) {
            return new Color(100, 100, 100);
        }

        switch (status.toLowerCase()) {
            case "active":
            case "approved":
            case "registered":
            case "paid":
                return new Color(22, 163, 74);

            case "pending":
            case "info":
            case "unpaid":
            case "pending_confirmation":
                return new Color(217, 119, 6);

            case "rejected":
            case "deleted":
            case "cancelled":
                return new Color(153, 27, 27);

            default:
                return new Color(100, 100, 100);
        }
    }

    @Override
    protected void showInfo() {
        String message = "<html><body style='width:430px;'>"
                + "<center><h3>Programmer Dashboard Guide</h3></center>"
                + "<b>This dashboard is for the programmer/admin account.</b><br><br>"
                + "<b>Clinic-only revision features:</b>"
                + "<ul>"
                + "<li><b>Create Clinic:</b> Creates clinic login credentials.</li>"
                + "<li><b>Clinic Accounts:</b> Shows clinic usernames, generated passwords, info status, and payment status.</li>"
                + "<li><b>Clinic Payments:</b> Reviews and marks clinic registration payments as paid.</li>"
                + "<li><b>Reports:</b> Shows clinic-only system summary.</li>"
                + "</ul>"
                + "<b>Reminder:</b><br>"
                + "Hospitals and pending approval flow were removed from this revised programmer dashboard."
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "Programmer Features", JOptionPane.INFORMATION_MESSAGE);
    }

    private String safe(String value) {
        return value == null || value.trim().isEmpty() ? "N/A" : value;
    }
}
