/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.components;

import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.*;

public class DateTimeChooserPanel extends JPanel {

    private JTextField txtDate;
    private JButton btnCalendar;
    private Choice choiceTime;

    private LocalDate selectedDate;

    private static final DateTimeFormatter DB_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final DateTimeFormatter DISPLAY_DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH);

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
        txtDate.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtDate.setBounds(0, 30, 210, 38);
        add(txtDate);

        btnCalendar = new JButton("Choose");
        btnCalendar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnCalendar.setBounds(220, 30, 85, 38);
        btnCalendar.addActionListener(e -> openCalendarDialog());
        add(btnCalendar);

        JLabel lblTime = new JLabel("Time");
        lblTime.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTime.setBounds(320, 0, 100, 25);
        add(lblTime);

        choiceTime = new Choice();
        choiceTime.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        choiceTime.setBounds(320, 35, 100, 35);
        loadTimeChoices();
        add(choiceTime);
    }

    private void loadTimeChoices() {
        choiceTime.removeAll();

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
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog;

        if (owner instanceof Frame) {
            dialog = new JDialog((Frame) owner, "Choose Date", true);
        } else if (owner instanceof Dialog) {
            dialog = new JDialog((Dialog) owner, "Choose Date", true);
        } else {
            dialog = new JDialog((Frame) null, "Choose Date", true);
        }

        dialog.setSize(440, 390);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(null);

        LocalDate baseDate = selectedDate != null ? selectedDate : LocalDate.now();
        YearMonth currentMonth = YearMonth.from(baseDate);

        CalendarPanel calendarPanel = new CalendarPanel(dialog, currentMonth);
        calendarPanel.setBounds(10, 10, 410, 330);
        dialog.add(calendarPanel);

        dialog.setVisible(true);
    }

    /*
     * For database saving:
     * Keeps the original yyyy-MM-dd format so existing SQL filters will not break.
     */
    public String getSelectedDate() {
        if (selectedDate == null) {
            return "";
        }
        return selectedDate.format(DB_DATE_FORMAT);
    }

    /*
     * For UI display:
     * Example: Monday, May 18, 2026
     */
    public String getSelectedDateDisplay() {
        if (selectedDate == null) {
            return "";
        }
        return selectedDate.format(DISPLAY_DATE_FORMAT);
    }

    public String getSelectedDayName() {
        if (selectedDate == null) {
            return "";
        }
        return selectedDate.getDayOfWeek().toString();
    }

    /*
     * Uses 12-hour AM/PM format.
     * Example: 08:30 AM
     */
    public String getSelectedTime() {
        return choiceTime.getSelectedItem();
    }

    public String getDateTimeText() {
        if (!hasSelectedDate()) {
            return "";
        }
        return getSelectedDateDisplay() + " at " + getSelectedTime();
    }

    public boolean hasSelectedDate() {
        return selectedDate != null;
    }

    public void setSelectedDate(LocalDate date) {
        selectedDate = date;

        if (selectedDate == null) {
            txtDate.setText("");
        } else {
            txtDate.setText(getSelectedDateDisplay());
        }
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
            lblMonth.setBounds(80, 10, 240, 30);
            add(lblMonth);

            JButton btnNext = new JButton(">");
            btnNext.setBounds(330, 10, 50, 30);
            btnNext.addActionListener(e -> {
                this.yearMonth = this.yearMonth.plusMonths(1);
                refreshCalendar();
            });
            add(btnNext);

            daysPanel = new JPanel(new GridLayout(0, 7, 5, 5));
            daysPanel.setBounds(20, 55, 360, 250);
            daysPanel.setBackground(Color.WHITE);
            add(daysPanel);

            refreshCalendar();
        }

        private void refreshCalendar() {
            daysPanel.removeAll();

            DateTimeFormatter monthFormat =
                    DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);

            lblMonth.setText(yearMonth.atDay(1).format(monthFormat));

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
            LocalDate today = LocalDate.now();

            for (int day = 1; day <= daysInMonth; day++) {
                LocalDate dateForButton = yearMonth.atDay(day);
                JButton btnDay = new JButton(String.valueOf(day));
                btnDay.setFont(new Font("Segoe UI", Font.PLAIN, 11));

                if (dateForButton.isBefore(today)) {
                    btnDay.setEnabled(false);
                    btnDay.setToolTipText("Past dates are not allowed.");
                }

                if (selectedDate != null && selectedDate.equals(dateForButton)) {
                    btnDay.setFont(new Font("Segoe UI", Font.BOLD, 11));
                }

                btnDay.addActionListener(e -> {
                    setSelectedDate(dateForButton);
                    parentDialog.dispose();
                });

                daysPanel.add(btnDay);
            }

            daysPanel.revalidate();
            daysPanel.repaint();
        }
    }
}
