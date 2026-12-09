package medflow.components;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

import medflow.database.DBConnection;
import medflow.session.AppSession;

public class UniversalHelpDialog {

    private static JTextField txtUsername;
    private static JTextField txtRole;
    private static JTextField txtName;
    private static JTextField txtEmail;
    private static JTextField txtContact;
    private static JTextField txtSubject;
    private static JComboBox<String> cmbPriority;
    private static JTextArea txtMessage;

    public static void show(Component parent) {
        if (AppSession.loggedInUsername == null || AppSession.loggedInUsername.trim().isEmpty()) {
            JOptionPane.showMessageDialog(parent, "No logged-in account detected.");
            return;
        }

        JDialog dialog = createDialog(parent);

        JLabel dialogBg = AppUIConfig.createBackgroundOrPlaceholder(
                AppUIConfig.HELP_DIALOG_BG,
                780,
                640,
                "HELP DIALOG BACKGROUND PLACEHOLDER",
                AppUIConfig.BACKGROUND,
                new Color(180, 185, 200)
        );
        dialogBg.setBounds(0, 0, 780, 640);
        dialog.add(dialogBg);

        JLabel headerBg = AppUIConfig.createBackgroundOrPlaceholder(
                AppUIConfig.DIALOG_HEADER_BG,
                780,
                90,
                "DIALOG HEADER BACKGROUND PLACEHOLDER",
                new Color(238, 242, 255),
                AppUIConfig.PRIMARY_DARK
        );
        headerBg.setBounds(0, 0, 780, 90);
        dialog.add(headerBg);

        JLabel title = new JLabel("Help / Contact Programmer");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setBounds(30, 20, 500, 35);
        dialog.add(title);

        JLabel subtitle = new JLabel("Your account information is auto-filled so the programmer can contact you back.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(32, 55, 700, 25);
        dialog.add(subtitle);

        JPanel form = new JPanel(null);
        form.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBounds(30, 95, 700, 420);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        dialog.add(scroll);

        int y = 20;

        txtUsername = addField(form, "Username", 20, y, 300, false);
        txtRole = addField(form, "Role", 350, y, 300, false);
        y += 75;

        txtName = addField(form, "Name", 20, y, 300, false);
        txtEmail = addField(form, "Email", 350, y, 300, false);
        y += 75;

        txtContact = addField(form, "Contact Number", 20, y, 300, false);

        JLabel lblPriority = createLabel("Priority", 350, y, 300);
        form.add(lblPriority);

        cmbPriority = new JComboBox<>();
        cmbPriority.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbPriority.addItem("Normal");
        cmbPriority.addItem("High");
        cmbPriority.addItem("Urgent");
        cmbPriority.setBounds(350, y + 25, 300, 36);
        form.add(cmbPriority);
        y += 75;

        txtSubject = addField(form, "Subject", 20, y, 630, true);
        y += 75;

        JLabel lblMessage = createLabel("Message / Concern", 20, y, 630);
        form.add(lblMessage);

        txtMessage = new JTextArea();
        txtMessage.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtMessage.setLineWrap(true);
        txtMessage.setWrapStyleWord(true);

        JScrollPane msgScroll = new JScrollPane(txtMessage);
        msgScroll.setBounds(20, y + 25, 630, 140);
        form.add(msgScroll);
        y += 190;

        JLabel note = new JLabel("<html><b>Note:</b> Please describe what happened, what button/menu you used, and any error message shown.</html>");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        note.setForeground(new Color(120, 120, 120));
        note.setBounds(20, y, 630, 35);
        form.add(note);
        y += 50;

        form.setPreferredSize(new Dimension(670, y));

        JButton btnSend = createButton("Send Message", 30, 535, 170, new Color(102, 81, 183), Color.WHITE);
        dialog.add(btnSend);

        JButton btnCancel = createButton("Cancel", 220, 535, 120, Color.WHITE, new Color(102, 81, 183));
        btnCancel.addActionListener(e -> dialog.dispose());
        dialog.add(btnCancel);

        loadSenderInfo(parent);

        btnSend.addActionListener(e -> {
            boolean sent = sendHelpMessage(dialog);
            if (sent) {
                JOptionPane.showMessageDialog(dialog, "Help message sent to programmer successfully.");
                dialog.dispose();
            }
        });

        sendDialogBackgroundsToBack(dialog, dialogBg, headerBg);

        dialog.setVisible(true);
    }

    private static void loadSenderInfo(Component parent) {
        String username = AppSession.loggedInUsername;

        try (Connection conn = DBConnection.getConnection()) {
            String role = getValue(conn, "users", "username", username, "account_type");

            ProfileInfo profile = getProfileInfo(conn, username, role);

            txtUsername.setText(username);
            txtRole.setText(safe(role));
            txtName.setText(safe(profile.name));
            txtEmail.setText(safe(profile.email));
            txtContact.setText(safe(profile.contact));

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Error loading sender information: " + e.getMessage());
        }
    }

    private static ProfileInfo getProfileInfo(Connection conn, String username, String role) throws SQLException {
        if ("Patient".equalsIgnoreCase(role)) {
            return new ProfileInfo(
                    getValue(conn, "patient_profiles", "username", username, "full_name"),
                    getValue(conn, "patient_profiles", "username", username, "email"),
                    getValue(conn, "patient_profiles", "username", username, "contact_number")
            );
        }

        if ("Clinic".equalsIgnoreCase(role)) {
            return new ProfileInfo(
                    getValue(conn, "clinics", "username", username, "clinic_name"),
                    getValue(conn, "clinics", "username", username, "email"),
                    getValue(conn, "clinics", "username", username, "contact_number")
            );
        }

        if ("Doctor".equalsIgnoreCase(role)) {
            return new ProfileInfo(
                    getValue(conn, "doctor_profiles", "username", username, "full_name"),
                    getValue(conn, "doctor_profiles", "username", username, "email"),
                    getValue(conn, "doctor_profiles", "username", username, "contact_number")
            );
        }

        if ("Staff".equalsIgnoreCase(role) || "DoctorStaff".equalsIgnoreCase(role)) {
            return new ProfileInfo(
                    getValue(conn, "staff_profiles", "username", username, "full_name"),
                    getValue(conn, "staff_profiles", "username", username, "email"),
                    getValue(conn, "staff_profiles", "username", username, "contact_number")
            );
        }

        if ("Programmer".equalsIgnoreCase(role)) {
            return new ProfileInfo(
                    getValue(conn, "programmer_profiles", "username", username, "full_name"),
                    getValue(conn, "programmer_profiles", "username", username, "email"),
                    getValue(conn, "programmer_profiles", "username", username, "contact_number")
            );
        }

        String firstName = getValue(conn, "users", "username", username, "first_name");
        String lastName = getValue(conn, "users", "username", username, "last_name");
        return new ProfileInfo((firstName + " " + lastName).trim(), "", "");
    }

    private static boolean sendHelpMessage(Component parent) {
        String subject = txtSubject.getText().trim();
        String message = txtMessage.getText().trim();
        String priority = cmbPriority.getSelectedItem().toString();

        if (subject.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Please enter a subject.");
            return false;
        }

        if (message.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Please enter your message or concern.");
            return false;
        }

        String insert = "INSERT INTO help_messages "
                + "(sender_username, sender_role, sender_name, sender_email, sender_contact_number, "
                + "subject, priority, message, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'UNREAD')";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement pst = conn.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
                pst.setString(1, txtUsername.getText().trim());
                pst.setString(2, txtRole.getText().trim());
                pst.setString(3, txtName.getText().trim());
                pst.setString(4, txtEmail.getText().trim());
                pst.setString(5, txtContact.getText().trim());
                pst.setString(6, subject);
                pst.setString(7, priority);
                pst.setString(8, message);
                pst.executeUpdate();

                int messageId = 0;
                ResultSet keys = pst.getGeneratedKeys();
                if (keys.next()) {
                    messageId = keys.getInt(1);
                }

                notifyProgrammers(conn, messageId, subject, priority);

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Error sending help message: " + e.getMessage());
            return false;
        }
    }

    private static void notifyProgrammers(Connection conn, int messageId, String subject, String priority) throws SQLException {
        String query = "SELECT username FROM users WHERE account_type = 'Programmer' AND status <> 'deleted'";
        String insert = "INSERT INTO system_notifications "
                + "(recipient_username, sender_username, sender_role, notification_type, reference_id, title, message, notification_status, is_read) "
                + "VALUES (?, ?, ?, 'HELP_MESSAGE', ?, ?, ?, 'unread', 0)";

        try (PreparedStatement pstSelect = conn.prepareStatement(query);
             ResultSet rs = pstSelect.executeQuery()) {

            while (rs.next()) {
                try (PreparedStatement pstNotify = conn.prepareStatement(insert)) {
                    pstNotify.setString(1, rs.getString("username"));
                    pstNotify.setString(2, txtUsername.getText().trim());
                    pstNotify.setString(3, txtRole.getText().trim());
                    pstNotify.setInt(4, messageId);
                    pstNotify.setString(5, "New Help Message");
                    pstNotify.setString(6, "Priority: " + priority + "\nSubject: " + subject);
                    pstNotify.executeUpdate();
                }
            }
        }
    }

    private static String getValue(Connection conn, String table, String whereColumn, String whereValue, String targetColumn) throws SQLException {
        if (!hasColumn(conn, table, whereColumn) || !hasColumn(conn, table, targetColumn)) {
            return "";
        }

        String sql = "SELECT " + targetColumn + " FROM " + table + " WHERE " + whereColumn + " = ? LIMIT 1";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, whereValue);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String value = rs.getString(targetColumn);
                return value == null ? "" : value;
            }
        }

        return "";
    }

    private static boolean hasColumn(Connection conn, String table, String column) throws SQLException {
        String sql = "SELECT COUNT(*) AS total "
                + "FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() "
                + "AND TABLE_NAME = ? "
                + "AND COLUMN_NAME = ?";

        try (PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, table);
            pst.setString(2, column);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return rs.getInt("total") > 0;
            }
        }

        return false;
    }

    private static JDialog createDialog(Component parent) {
        Window owner = parent instanceof Window
                ? (Window) parent
                : SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(owner, "Help / Contact Programmer", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(780, 640);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);
        return dialog;
    }

    private static JLabel createLabel(String text, int x, int y, int width) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setBounds(x, y, width, 22);
        return label;
    }

    private static JTextField addField(JPanel panel, String labelText, int x, int y, int width, boolean editable) {
        panel.add(createLabel(labelText, x, y, width));

        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setEditable(editable);
        field.setBounds(x, y + 25, width, 36);
        panel.add(field);

        return field;
    }

    private static JButton createButton(String text, int x, int y, int width, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBounds(x, y, width, 38);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private static String safe(String value) {
        return value == null || value.trim().isEmpty() ? "N/A" : value;
    }
    
    
    private static void sendDialogBackgroundsToBack(JDialog dialog, JLabel dialogBg, JLabel headerBg) {
            if (dialog == null) {
                return;
            }

            SwingUtilities.invokeLater(() -> {
                Container content = dialog.getContentPane();

                if (dialogBg != null) {
                    content.setComponentZOrder(dialogBg, content.getComponentCount() - 1);
                }

                if (headerBg != null) {
                    int headerBackIndex = dialogBg == null
                            ? content.getComponentCount() - 1
                            : Math.max(0, content.getComponentCount() - 2);

                    content.setComponentZOrder(headerBg, headerBackIndex);
                }

                content.revalidate();
                content.repaint();
            });
        }

    private static class ProfileInfo {
        String name;
        String email;
        String contact;

        ProfileInfo(String name, String email, String contact) {
            this.name = name;
            this.email = email;
            this.contact = contact;
        }
    }
}
