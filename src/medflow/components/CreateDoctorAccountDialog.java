/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.components;

import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import medflow.services.DoctorAccountService;

public class CreateDoctorAccountDialog {

    public static void show(Component parent) {
        JDialog dialog = createDialog(parent);

        JLabel title = new JLabel("Create Doctor Account");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setBounds(30, 20, 500, 35);
        dialog.add(title);

        JLabel subtitle = new JLabel("Use the doctor's Gmail/email as username. Password will be auto-generated.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setBounds(32, 55, 650, 25);
        dialog.add(subtitle);

        JPanel formPanel = new JPanel(null);
        formPanel.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBounds(30, 95, 640, 430);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        dialog.add(scrollPane);

        int y = 20;

        JTextField txtUsername = addTextField(formPanel, "Doctor Gmail / Username", y);
        y += 75;

        JTextField txtFirstName = addTextField(formPanel, "First Name", y);
        y += 75;

        JTextField txtLastName = addTextField(formPanel, "Last Name", y);
        y += 75;

        JLabel lblSex = createLabel("Sex", 20, y);
        formPanel.add(lblSex);

        JComboBox<String> cmbSex = new JComboBox<>();
        cmbSex.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbSex.addItem("Male");
        cmbSex.addItem("Female");
        cmbSex.addItem("Prefer not to say");
        cmbSex.setBounds(20, y + 28, 560, 38);
        formPanel.add(cmbSex);
        y += 75;

        JTextField txtSpecialty = addTextField(formPanel, "Specialty", y);
        txtSpecialty.setToolTipText("Example: Pediatrics, General Medicine, Dermatology");
        y += 75;

        JTextField txtContact = addTextField(formPanel, "Contact Number", y);
        y += 75;

        JTextField txtMaxLimit = addTextField(formPanel, "Max Appointments Per Day", y);
        txtMaxLimit.setText("10");
        y += 75;

        JTextField txtFee = addTextField(formPanel, "Consultation Fee", y);
        txtFee.setText("500");
        y += 75;

        JTextField txtGcash = addTextField(formPanel, "GCash Number", y);
        y += 75;

        JLabel lblMode = createLabel("Available Consultation Mode", 20, y);
        formPanel.add(lblMode);

        JCheckBox chkOnline = new JCheckBox("Online Consultation");
        chkOnline.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chkOnline.setBackground(Color.WHITE);
        chkOnline.setSelected(true);
        chkOnline.setBounds(20, y + 30, 220, 30);
        formPanel.add(chkOnline);

        JCheckBox chkF2F = new JCheckBox("Face-to-Face Consultation");
        chkF2F.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chkF2F.setBackground(Color.WHITE);
        chkF2F.setSelected(true);
        chkF2F.setBounds(260, y + 30, 260, 30);
        formPanel.add(chkF2F);

        y += 85;

        formPanel.setPreferredSize(new Dimension(600, y));

        JButton btnCreate = createButton("Create Doctor", 30, 545, 170, new Color(102, 81, 183), Color.WHITE);
        dialog.add(btnCreate);

        JButton btnCancel = createButton("Cancel", 220, 545, 120, Color.WHITE, new Color(102, 81, 183));
        btnCancel.addActionListener(e -> dialog.dispose());
        dialog.add(btnCancel);

        btnCreate.addActionListener(e -> {
            String username = txtUsername.getText().trim();
            String firstName = txtFirstName.getText().trim();
            String lastName = txtLastName.getText().trim();
            String sex = cmbSex.getSelectedItem().toString();
            String specialty = txtSpecialty.getText().trim();
            String contact = txtContact.getText().trim();
            String maxLimitText = txtMaxLimit.getText().trim();
            String feeText = txtFee.getText().trim();
            String gcash = txtGcash.getText().trim();

            if (username.isEmpty()
                    || firstName.isEmpty()
                    || lastName.isEmpty()
                    || specialty.isEmpty()
                    || contact.isEmpty()
                    || maxLimitText.isEmpty()
                    || feeText.isEmpty()) {

                JOptionPane.showMessageDialog(dialog, "Please complete all required fields.");
                return;
            }

            if (!username.contains("@")) {
                JOptionPane.showMessageDialog(dialog, "Please use the doctor's Gmail/email as username.");
                return;
            }

            try {
                int maxLimit = Integer.parseInt(maxLimitText);
                double fee = Double.parseDouble(feeText);

                DoctorAccountService.DoctorAccountResult result =
                        DoctorAccountService.createDoctorAccount(
                                username,
                                firstName,
                                lastName,
                                sex,
                                specialty,
                                username,
                                contact,
                                maxLimit,
                                chkOnline.isSelected(),
                                chkF2F.isSelected(),
                                fee,
                                gcash
                        );

                JTextArea credentials = new JTextArea(
                        "Doctor account created successfully.\n\n"
                                + "Doctor Name: " + result.doctorName + "\n"
                                + "Clinic: " + result.clinicName + "\n"
                                + "Username: " + result.username + "\n"
                                + "Password: " + result.password + "\n\n"
                                + "Share these credentials with the doctor."
                );

                credentials.setEditable(false);
                credentials.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                credentials.setLineWrap(true);
                credentials.setWrapStyleWord(true);

                JOptionPane.showMessageDialog(
                        dialog,
                        new JScrollPane(credentials),
                        "Doctor Credentials",
                        JOptionPane.INFORMATION_MESSAGE
                );

                dialog.dispose();

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Max limit and consultation fee must be valid numbers.");
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(dialog, "Error creating doctor account: " + ex.getMessage());
            }
        });

        dialog.setVisible(true);
    }

    private static JDialog createDialog(Component parent) {
        Window owner = parent instanceof Window
                ? (Window) parent
                : SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(owner, "Create Doctor Account", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(720, 650);
        dialog.setLayout(null);
        dialog.setLocationRelativeTo(parent);
        return dialog;
    }

    private static JLabel createLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setBounds(x, y, 400, 25);
        return label;
    }

    private static JTextField addTextField(JPanel panel, String label, int y) {
        panel.add(createLabel(label, 20, y));

        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBounds(20, y + 28, 560, 38);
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
}