/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.components;

import java.awt.*;
import java.time.*;
import javax.swing.*;

public class DateTimeChooserPanel extends JPanel {

    private JTextField txtDate;
    private JButton btnCalendar;
    private Choice choiceTime;

    private LocalDate selectedDate;

    public DateTimeChooserPanel() {
        setLayout(null);
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(430, 90));

        JLabel lblDate = new JLabel("Date");
        lblDate.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblDate.setBounds(0, 0, 150, 25);
        add(lblDate);

        txtDate = new JTextField();
        txtDate.setEditable(false);
        txtDate.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtDate.setBounds(0, 30, 160, 38);
        add(txtDate);

        btnCalendar = new JButton("Choose");
        btnCalendar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCalendar.setBounds(170, 30, 90, 38);
        btnCalendar.addActionListener(e -> openCalendarDialog());
        add(btnCalendar);

        JLabel lblTime = new JLabel("Time");
        lblTime.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTime.setBounds(280, 0, 150, 25);
        add(lblTime);

        choiceTime = new Choice();
        choiceTime.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        choiceTime.setBounds(280, 35, 140, 35);
        loadTimeChoices();
        add(choiceTime);
    }

    private void loadTimeChoices() {
        String[] times = {
            "08:00 AM", "08:30 AM",
            "09:00 AM", "09:30 AM",
            "10:00 AM", "10:30 AM",
            "11:00 AM", "11:30 AM",
            "12:00 PM", "12:30 PM",
            "01:00 PM", "01:30 PM",
            "02:00 PM", "02:30 PM",
            "03:00 PM", "03:30 PM",
            "04:00 PM", "04:30 PM",
            "05:00 PM"
        };

        for (String time : times) {
            choiceTime.add(time);
        }
    }

    private void openCalendarDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Choose Date", true);
        dialog.setSize(420, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);

        LocalDate today = LocalDate.now();
        YearMonth currentMonth = YearMonth.from(today);

        CalendarPanel calendarPanel = new CalendarPanel(dialog, currentMonth);
        calendarPanel.setBounds(10, 10, 390, 300);
        dialog.add(calendarPanel);

        dialog.setVisible(true);
    }

    public String getSelectedDate() {
        return txtDate.getText().trim();
    }

    public String getSelectedTime() {
        return choiceTime.getSelectedItem();
    }

    public String getDateTimeText() {
        return getSelectedDate() + " " + getSelectedTime();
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

            daysPanel = new JPanel(new GridLayout(0, 7, 5, 5));
            daysPanel.setBounds(20, 55, 340, 230);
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
                btnDay.setFont(new Font("Segoe UI", Font.PLAIN, 11));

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
