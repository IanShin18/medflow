/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.components;

import java.awt.*;
import java.time.*;
import javax.swing.*;

public class DateChooserPanel extends JPanel {

    private JTextField txtDate;
    private JButton btnChoose;
    private LocalDate selectedDate;

    public DateChooserPanel() {
        setLayout(null);
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(300, 45));

        txtDate = new JTextField();
        txtDate.setEditable(false);
        txtDate.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtDate.setBounds(0, 0, 180, 40);
        add(txtDate);

        btnChoose = new JButton("Choose Date");
        btnChoose.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnChoose.setBounds(190, 0, 120, 40);
        btnChoose.addActionListener(e -> openCalendarDialog());
        add(btnChoose);
    }

    private void openCalendarDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Choose Date", true);
        dialog.setSize(420, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);

        CalendarPanel calendarPanel = new CalendarPanel(dialog, YearMonth.now());
        calendarPanel.setBounds(10, 10, 390, 300);
        dialog.add(calendarPanel);

        dialog.setVisible(true);
    }

    public String getSelectedDate() {
        return txtDate.getText().trim();
    }

    public boolean hasSelectedDate() {
        return !txtDate.getText().trim().isEmpty();
    }

    private class CalendarPanel extends JPanel {

        private YearMonth yearMonth;
        private JLabel lblMonth;
        private JPanel daysPanel;
        private JDialog parentDialog;

        public CalendarPanel(JDialog parentDialog, YearMonth yearMonth) {
            this.parentDialog = parentDialog;
            this.yearMonth = yearMonth;

            setLayout(null);
            setBackground(Color.WHITE);

            JButton btnPrev = new JButton("<");
            btnPrev.setBounds(20, 10, 50, 30);
            btnPrev.addActionListener(e -> {
                this.yearMonth = this.yearMonth.minusMonths(1);
                refreshCalendar();
            });
            add(btnPrev);

            lblMonth = new JLabel("", SwingConstants.CENTER);
            lblMonth.setFont(new Font("Segoe UI", Font.BOLD, 16));
            lblMonth.setBounds(80, 10, 220, 30);
            add(lblMonth);

            JButton btnNext = new JButton(">");
            btnNext.setBounds(310, 10, 50, 30);
            btnNext.addActionListener(e -> {
                this.yearMonth = this.yearMonth.plusMonths(1);
                refreshCalendar();
            });
            add(btnNext);

            daysPanel = new JPanel(new GridLayout(0, 7, 3, 3));
            daysPanel.setBounds(15, 55, 360, 230);
            daysPanel.setBackground(Color.WHITE);
            add(daysPanel);

            refreshCalendar();
        }

        private void refreshCalendar() {
            daysPanel.removeAll();

            lblMonth.setText(yearMonth.getMonth() + " " + yearMonth.getYear());

            String[] headers = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

            for (String h : headers) {
                JLabel label = new JLabel(h, SwingConstants.CENTER);
                label.setFont(new Font("Segoe UI", Font.BOLD, 11));
                daysPanel.add(label);
            }

            LocalDate firstDay = yearMonth.atDay(1);
            int startDay = firstDay.getDayOfWeek().getValue() % 7;

            for (int i = 0; i < startDay; i++) {
                daysPanel.add(new JLabel(""));
            }

            int daysInMonth = yearMonth.lengthOfMonth();

            for (int day = 1; day <= daysInMonth; day++) {
                JButton btnDay = new JButton(String.valueOf(day));
                btnDay.setFont(new Font("Segoe UI", Font.BOLD, 10));
                btnDay.setMargin(new Insets(0, 0, 0, 0));
                btnDay.setFocusPainted(false);

                int selectedDay = day;
                btnDay.addActionListener(e -> {
                    selectedDate = yearMonth.atDay(selectedDay);
                    txtDate.setText(selectedDate.toString());
                    parentDialog.dispose();
                });

                daysPanel.add(btnDay);
            }

            daysPanel.revalidate();
            daysPanel.repaint();
        }
    }
}