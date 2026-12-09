package medflow.components;

import java.awt.*;
import javax.swing.*;

public class AppUIConfig {

    /*
     * Central UI configuration.
     * Put assets here:
     * src/medflow/assets/
     */

    public static final Color PRIMARY = new Color(0x1E7F8C);
    public static final Color PRIMARY_DARK = new Color(0x16606A);
    public static final Color BACKGROUND = new Color(0x1eaf7fb);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT_DARK = new Color(35, 35, 45);
    public static final Color TEXT_MUTED = new Color(105, 105, 120);
    public static final Color BORDER = new Color(220, 225, 235);
    public static final Color SUCCESS = new Color(22, 163, 74);

    public static final String FONT = "Segoe UI";

    public static final String BACKGROUND_COMPONENT_KEY = "MEDFLOW_BACKGROUND_COMPONENT";

    /*
     * Recommended Canva export sizes:
     *
     * MAIN MENU:
     * main_menu_purple_bg.png       = 1200 x 265 px
     * main_menu_white_bg.png        = 1200 x 485 px
     * main_menu_hero.png            = 420 x 220 px
     * feature images                = 430 x 220 px
     *
     * LOGIN:
     * login_left_bg.png             = 450 x 750 px
     * login_right_bg.png            = 750 x 750 px
     *
     * SIGN UP:
     * signup_left_bg.png            = 450 x 750 px
     * signup_right_bg.png           = 750 x 750 px
     *
     * PATIENT INFO PHASE:
     * patient_info_left_bg.png      = 420 x 750 px
     * patient_info_right_bg.png     = 780 x 750 px
     *
     * PATIENT DASHBOARD HOME:
     * patient_home_bg.png           = 950 x 660 px
     * patient_home_banner.png       = 860 x 150 px
     * patient card icons            = 128 x 128 px transparent PNG
     *
     * PATIENT INNER PAGES:
     * patient_set_appointment_bg.png       = 950 x 660 px
     * patient_browse_clinics_bg.png        = 950 x 660 px
     * patient_recommended_clinics_bg.png   = 950 x 660 px
     * patient_book_appointment_bg.png      = 950 x 660 px
     * patient_my_appointments_bg.png       = 950 x 660 px
     * patient_appointment_history_bg.png   = 950 x 660 px
     * patient_prescriptions_bg.png         = 950 x 660 px
     *
     * CLINIC DASHBOARD HOME:
     * clinic_home_bg.png            = 950 x 660 px
     * clinic_home_banner.png        = 860 x 150 px
     * clinic card icons             = 128 x 128 px transparent PNG
     *
     * CLINIC INNER PAGES:
     * clinic_doctors_bg.png         = 950 x 660 px
     * clinic_staff_bg.png           = 950 x 660 px
     * clinic_records_bg.png         = 950 x 660 px
     * clinic_services_bg.png        = 950 x 660 px
     * clinic_equipment_bg.png       = 950 x 660 px
     * clinic_events_bg.png          = 950 x 660 px
     * clinic_location_bg.png        = 950 x 660 px
     *
     * STAFF DASHBOARD HOME:
     * staff_home_bg.png             = 950 x 660 px
     * staff_home_banner.png         = 860 x 150 px
     * staff card icons              = 128 x 128 px transparent PNG
     *
     * STAFF INNER PAGES:
     * staff_pending_bg.png          = 950 x 660 px
     * staff_sent_bg.png             = 950 x 660 px
     * staff_all_appointments_bg.png = 950 x 660 px
     * staff_clinic_doctors_bg.png   = 950 x 660 px
     * staff_patient_history_bg.png  = 650 x 520 px optional dialog background
     *
     * DOCTOR STAFF DASHBOARD HOME:
     * doctorstaff_home_bg.png       = 950 x 660 px
     * doctorstaff_home_banner.png   = 860 x 150 px
     * doctor staff card icons       = 128 x 128 px transparent PNG
     *
     * DOCTOR DASHBOARD HOME:
     * doctor_home_bg.png            = 950 x 660 px
     * doctor_home_banner.png        = 860 x 150 px
     * doctor card icons             = 128 x 128 px transparent PNG
     *
     * PROGRAMMER DASHBOARD HOME:
     * programmer_home_bg.png        = 950 x 660 px
     * programmer_home_banner.png    = 860 x 150 px
     * programmer card icons         = 128 x 128 px transparent PNG
     *
     * DASHBOARD SIDEBAR:
     * dashboard_sidebar_bg.png      = 250 x 750 px
     * patient_sidebar_bg.png        = 250 x 750 px optional
     * clinic_sidebar_bg.png         = 250 x 750 px optional
     * staff_sidebar_bg.png          = 250 x 750 px optional
     * doctorstaff_sidebar_bg.png    = 250 x 750 px optional
     * doctor_sidebar_bg.png         = 250 x 750 px optional
     * programmer_sidebar_bg.png     = 250 x 750 px optional
     *
     * DASHBOARD HEADER:
     * dashboard_header_bg.png       = 950 x 90 px
     * patient_header_bg.png         = 950 x 90 px optional
     * clinic_header_bg.png          = 950 x 90 px optional
     * staff_header_bg.png           = 950 x 90 px optional
     * doctorstaff_header_bg.png     = 950 x 90 px optional
     * doctor_header_bg.png          = 950 x 90 px optional
     * programmer_header_bg.png      = 950 x 90 px optional
     *
     * UNIVERSAL DIALOGS:
     * dialog_header_bg.png             = 980 x 90 px recommended; scaled per dialog width
     * notification_dialog_bg.png       = 970 x 560 px
     * edit_profile_dialog_bg.png       = 800 x 680 px
     * help_dialog_bg.png               = 780 x 640 px
     * programmer_help_messages_bg.png  = 980 x 600 px
     *
     * LOGO / ICONS:
     * logo.png                      = 512 x 512 px transparent PNG
     * tab icons                     = 128 x 128 px transparent PNG
     */

    public static final String LOGO = "/medflow/assets/logo.png";

    public static final String DASHBOARD_SIDEBAR_BG = "/medflow/assets/dashboard_sidebar_bg.png";
    public static final String PATIENT_SIDEBAR_BG = "/medflow/assets/patient_sidebar_bg.png";
    public static final String CLINIC_SIDEBAR_BG = "/medflow/assets/clinic_sidebar_bg.png";
    public static final String STAFF_SIDEBAR_BG = "/medflow/assets/staff_sidebar_bg.png";
    public static final String DOCTORSTAFF_SIDEBAR_BG = "/medflow/assets/doctorstaff_sidebar_bg.png";
    public static final String DOCTOR_SIDEBAR_BG = "/medflow/assets/doctor_sidebar_bg.png";
    public static final String PROGRAMMER_SIDEBAR_BG = "/medflow/assets/programmer_sidebar_bg.png";

    public static final String DASHBOARD_HEADER_BG = "/medflow/assets/dashboard_header_bg.png";
    public static final String PATIENT_HEADER_BG = "/medflow/assets/patient_header_bg.png";
    public static final String CLINIC_HEADER_BG = "/medflow/assets/clinic_header_bg.png";
    public static final String STAFF_HEADER_BG = "/medflow/assets/staff_header_bg.png";
    public static final String DOCTORSTAFF_HEADER_BG = "/medflow/assets/doctorstaff_header_bg.png";
    public static final String DOCTOR_HEADER_BG = "/medflow/assets/doctor_header_bg.png";
    public static final String PROGRAMMER_HEADER_BG = "/medflow/assets/programmer_header_bg.png";

    public static final String DIALOG_HEADER_BG = "/medflow/assets/dialog_header_bg.png";
    public static final String NOTIFICATION_DIALOG_BG = "/medflow/assets/notification_dialog_bg.png";
    public static final String EDIT_PROFILE_DIALOG_BG = "/medflow/assets/edit_profile_dialog_bg.png";
    public static final String HELP_DIALOG_BG = "/medflow/assets/help_dialog_bg.png";
    public static final String PROGRAMMER_HELP_MESSAGES_BG = "/medflow/assets/programmer_help_messages_bg.png";

    public static final String MAIN_MENU_PURPLE_BG = "/medflow/assets/main_menu_purple_bg.png";
    public static final String MAIN_MENU_WHITE_BG = "/medflow/assets/main_menu_white_bg.png";
    public static final String MAIN_MENU_HERO = "/medflow/assets/main_menu_hero_bg.png";

    public static final String LOGIN_LEFT_BG = "/medflow/assets/login_left_bg.png";
    public static final String LOGIN_RIGHT_BG = "/medflow/assets/login_right_bg.png";

    public static final String SIGNUP_LEFT_BG = "/medflow/assets/signup_left_bg.png";
    public static final String SIGNUP_RIGHT_BG = "/medflow/assets/signup_right_bg.png";

    public static final String PATIENT_INFO_LEFT_BG = "/medflow/assets/patient_info_left_bg.png";
    public static final String PATIENT_INFO_RIGHT_BG = "/medflow/assets/patient_info_right_bg.png";

    public static final String PATIENT_HOME_BG = "/medflow/assets/patient_home_bg.png";
    public static final String PATIENT_HOME_BANNER = "/medflow/assets/patient_home_banner_bg.png";

    public static final String PATIENT_SET_APPOINTMENT_BG = "/medflow/assets/patient_set_appointment_bg.png";
    public static final String PATIENT_BROWSE_CLINICS_BG = "/medflow/assets/patient_browse_clinics_bg.png";
    public static final String PATIENT_RECOMMENDED_CLINICS_BG = "/medflow/assets/patient_recommended_clinics_bg.png";
    public static final String PATIENT_BOOK_APPOINTMENT_BG = "/medflow/assets/patient_book_appointment_bg.png";
    public static final String PATIENT_MY_APPOINTMENTS_BG = "/medflow/assets/patient_my_appointments_bg.png";
    public static final String PATIENT_APPOINTMENT_HISTORY_BG = "/medflow/assets/patient_appointment_history_bg.png";
    public static final String PATIENT_PRESCRIPTIONS_BG = "/medflow/assets/patient_prescriptions_bg.png";
    public static final String ICON_SET_APPOINTMENT = "/medflow/assets/icon_set_appointment.png";
    public static final String ICON_MY_APPOINTMENTS = "/medflow/assets/icon_my_appointments.png";
    public static final String ICON_BROWSE_CLINICS = "/medflow/assets/icon_browse_clinics.png";
    public static final String ICON_NOTIFICATIONS = "/medflow/assets/icon_notifications.png";
    public static final String ICON_PRESCRIPTIONS = "/medflow/assets/icon_prescriptions.png";
    public static final String ICON_HISTORY = "/medflow/assets/icon_history.png";

    public static final String CLINIC_HOME_BG = "/medflow/assets/clinic_home_bg.png";
    public static final String CLINIC_HOME_BANNER = "/medflow/assets/clinic_home_banner.png";
    public static final String ICON_CREATE_DOCTOR = "/medflow/assets/icon_create_doctor.png";
    public static final String ICON_CREATE_STAFF = "/medflow/assets/icon_create_staff.png";
    public static final String ICON_CLINIC_DOCTORS = "/medflow/assets/icon_clinic_doctors.png";
    public static final String ICON_CLINIC_STAFF = "/medflow/assets/icon_clinic_staff.png";
    public static final String ICON_CLINIC_RECORDS = "/medflow/assets/icon_clinic_records.png";
    public static final String ICON_CLINIC_SERVICES = "/medflow/assets/icon_clinic_services.png";
    public static final String ICON_CLINIC_EQUIPMENT = "/medflow/assets/icon_clinic_equipment.png";
    public static final String ICON_CLINIC_EVENTS = "/medflow/assets/icon_clinic_events.png";
    public static final String ICON_CLINIC_LOCATION = "/medflow/assets/icon_clinic_locations.png";

    public static final String CLINIC_DOCTORS_BG = "/medflow/assets/clinic_doctors_bg.png";
    public static final String CLINIC_STAFF_BG = "/medflow/assets/clinic_staff_bg.png";
    public static final String CLINIC_RECORDS_BG = "/medflow/assets/clinic_records_bg.png";
    public static final String CLINIC_SERVICES_BG = "/medflow/assets/clinic_services_bg.png";
    public static final String CLINIC_EQUIPMENT_BG = "/medflow/assets/clinic_equipment_bg.png";
    public static final String CLINIC_EVENTS_BG = "/medflow/assets/clinic_events_bg.png";
    public static final String CLINIC_LOCATION_BG = "/medflow/assets/clinic_location_bg.png";

    public static final String STAFF_HOME_BG = "/medflow/assets/staff_home_bg.png";
    public static final String STAFF_HOME_BANNER = "/medflow/assets/staff_home_banner.png";
    public static final String ICON_STAFF_PENDING = "/medflow/assets/icon_staff_pending.png";
    public static final String ICON_STAFF_SENT = "/medflow/assets/icon_staff_sent.png";
    public static final String ICON_STAFF_ALL_APPOINTMENTS = "/medflow/assets/icon_staff_all_appointments.png";
    public static final String ICON_STAFF_PATIENT_HISTORY = "/medflow/assets/icon_staff_patient_history.png";
    public static final String ICON_STAFF_DOCTORS = "/medflow/assets/icon_staff_doctors.png";
    public static final String ICON_STAFF_NOTIFICATIONS = "/medflow/assets/icon_staff_notifications.png";

    public static final String STAFF_PENDING_BG = "/medflow/assets/staff_pending_bg.png";
    public static final String STAFF_SENT_BG = "/medflow/assets/staff_sent_bg.png";
    public static final String STAFF_ALL_APPOINTMENTS_BG = "/medflow/assets/staff_all_appointments_bg.png";
    public static final String STAFF_CLINIC_DOCTORS_BG = "/medflow/assets/staff_clinic_doctors_bg.png";
    public static final String STAFF_PATIENT_HISTORY_BG = "/medflow/assets/staff_patient_history_bg.png";

    public static final String DOCTORSTAFF_PENDING_BG = "/medflow/assets/doctorstaff_pending_bg.png";
    public static final String DOCTORSTAFF_SCHEDULE_BG = "/medflow/assets/doctorstaff_schedule_bg.png";
    public static final String DOCTORSTAFF_FORWARDED_BG = "/medflow/assets/doctorstaff_forwarded_bg.png";
    public static final String DOCTORSTAFF_RETURNED_BG = "/medflow/assets/doctorstaff_returned_bg.png";

    public static final String DOCTOR_PENDING_BG = "/medflow/assets/doctor_pending_bg.png";
    public static final String DOCTOR_APPROVED_BG = "/medflow/assets/doctor_approved_bg.png";
    public static final String DOCTOR_DAILY_LOAD_BG = "/medflow/assets/doctor_daily_load_bg.png";
    public static final String DOCTOR_SCHEDULE_BG = "/medflow/assets/doctor_schedule_bg.png";
    public static final String DOCTOR_HISTORY_BG = "/medflow/assets/doctor_history_bg.png";
    public static final String DOCTOR_PRESCRIPTIONS_BG = "/medflow/assets/doctor_prescriptions_bg.png";

    public static final String PROGRAMMER_CLINIC_ACCOUNTS_BG = "/medflow/assets/programmer_clinic_accounts_bg.png";
    public static final String PROGRAMMER_CLINIC_PAYMENTS_BG = "/medflow/assets/programmer_clinic_payments_bg.png";
    public static final String PROGRAMMER_REPORTS_BG = "/medflow/assets/programmer_reports_bg.png";

    public static final String DOCTORSTAFF_HOME_BG = "/medflow/assets/doctorstaff_home_bg.png";
    public static final String DOCTORSTAFF_HOME_BANNER = "/medflow/assets/doctorstaff_home_banner_bg.png";
    public static final String ICON_DOCTORSTAFF_PENDING = "/medflow/assets/icon_doctorstaff_pending.png";
    public static final String ICON_DOCTORSTAFF_SCHEDULE = "/medflow/assets/icon_doctorstaff_schedule.png";
    public static final String ICON_DOCTORSTAFF_RESCHEDULE = "/medflow/assets/icon_doctorstaff_reschedule.png";
    public static final String ICON_DOCTORSTAFF_FORWARD = "/medflow/assets/icon_doctorstaff_forward.png";
    public static final String ICON_DOCTORSTAFF_RETURNED = "/medflow/assets/icon_doctorstaff_returned.png";
    public static final String ICON_DOCTORSTAFF_NOTIFICATIONS = "/medflow/assets/icon_doctorstaff_notifications.png";

    public static final String DOCTOR_HOME_BG = "/medflow/assets/doctor_home_bg.png";
    public static final String DOCTOR_HOME_BANNER = "/medflow/assets/doctor_home_banner_bg.png";
    public static final String ICON_DOCTOR_PENDING = "/medflow/assets/icon_doctor_pending.png";
    public static final String ICON_DOCTOR_APPROVED = "/medflow/assets/icon_doctor_approved.png";
    public static final String ICON_DOCTOR_DAILY_LOAD = "/medflow/assets/icon_doctor_daily_load.png";
    public static final String ICON_DOCTOR_SCHEDULE = "/medflow/assets/icon_doctor_schedule.png";
    public static final String ICON_DOCTOR_PRESCRIPTION = "/medflow/assets/icon_doctor_prescription.png";
    public static final String ICON_DOCTOR_HISTORY = "/medflow/assets/icon_doctor_history.png";

    public static final String PROGRAMMER_HOME_BG = "/medflow/assets/programmer_home_bg.png";
    public static final String PROGRAMMER_HOME_BANNER = "/medflow/assets/programmer_home_banner_bg.png";
    public static final String ICON_PROGRAMMER_CREATE_CLINIC = "/medflow/assets/icon_programmer_create_clinic.png";
    public static final String ICON_PROGRAMMER_CLINICS = "/medflow/assets/icon_programmer_clinics.png";
    public static final String ICON_PROGRAMMER_PAYMENTS = "/medflow/assets/icon_programmer_payments.png";
    public static final String ICON_PROGRAMMER_REPORTS = "/medflow/assets/icon_programmer_reports.png";
    public static final String ICON_PROGRAMMER_HELP_MESSAGES = "/medflow/assets/icon_programmer_help_messages.png";
    public static final String ICON_PROGRAMMER_REFRESH = "/medflow/assets/icon_programmer_refresh.png";

    public static final String IMG_WELCOME = "/medflow/assets/main_menu_welcome.png";
    public static final String IMG_BOOK_SELF = "/medflow/assets/feature_book_self.png";
    public static final String IMG_BOOK_CHILD = "/medflow/assets/feature_book_child.png";
    public static final String IMG_NEARBY_CLINIC = "/medflow/assets/feature_nearby_clinic.png";
    public static final String IMG_TRACK = "/medflow/assets/feature_track.png";
    public static final String IMG_EVENTS = "/medflow/assets/feature_events.png";

    public static final String ICON_WELCOME = "/medflow/assets/icon_welcome.png";
    public static final String ICON_BOOK = "/medflow/assets/icon_book.png";
    public static final String ICON_CHILD = "/medflow/assets/icon_child.png";
    public static final String ICON_LOCATION = "/medflow/assets/icon_location.png";
    public static final String ICON_TRACK = "/medflow/assets/icon_track.png";
    public static final String ICON_EVENTS = "/medflow/assets/icon_events.png";


    public static boolean assetExists(String path) {
        return path != null && AppUIConfig.class.getResource(path) != null;
    }

    public static String getDashboardSidebarPathForAccount(String accountType) {
        if (accountType == null) {
            return DASHBOARD_SIDEBAR_BG;
        }

        String normalized = accountType.trim().toLowerCase();

        switch (normalized) {
            case "patient":
                return PATIENT_SIDEBAR_BG;

            case "clinic":
                return CLINIC_SIDEBAR_BG;

            case "staff":
            case "general staff":
            case "general_staff":
                return STAFF_SIDEBAR_BG;

            case "doctor staff":
            case "doctorstaff":
            case "doctor_staff":
                return DOCTORSTAFF_SIDEBAR_BG;

            case "doctor":
                return DOCTOR_SIDEBAR_BG;

            case "programmer":
            case "admin":
            case "administrator":
                return PROGRAMMER_SIDEBAR_BG;

            default:
                return DASHBOARD_SIDEBAR_BG;
        }
    }


    public static String getDashboardHeaderPathForAccount(String accountType) {
        if (accountType == null) {
            return DASHBOARD_HEADER_BG;
        }

        String normalized = accountType.trim().toLowerCase();

        switch (normalized) {
            case "patient":
                return PATIENT_HEADER_BG;

            case "clinic":
                return CLINIC_HEADER_BG;

            case "staff":
            case "general staff":
            case "general_staff":
                return STAFF_HEADER_BG;

            case "doctor staff":
            case "doctorstaff":
            case "doctor_staff":
                return DOCTORSTAFF_HEADER_BG;

            case "doctor":
                return DOCTOR_HEADER_BG;

            case "programmer":
            case "admin":
            case "administrator":
                return PROGRAMMER_HEADER_BG;

            default:
                return DASHBOARD_HEADER_BG;
        }
    }

    public static JLabel createBackgroundWithFallback(String preferredImagePath,
                                                      String defaultImagePath,
                                                      int width,
                                                      int height,
                                                      String placeholderText,
                                                      Color fallbackBackground,
                                                      Color placeholderTextColor) {
        String finalPath = assetExists(preferredImagePath)
                ? preferredImagePath
                : defaultImagePath;

        return createBackgroundOrPlaceholder(
                finalPath,
                width,
                height,
                placeholderText,
                fallbackBackground,
                placeholderTextColor
        );
    }

    public static ImageIcon loadIcon(String path, int width, int height) {
        try {
            java.net.URL url = AppUIConfig.class.getResource(path);

            if (url == null) {
                return null;
            }

            ImageIcon icon = new ImageIcon(url);
            Image image = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(image);

        } catch (Exception e) {
            return null;
        }
    }

    public static JLabel createImageOrPlaceholder(String imagePath, int width, int height, String placeholderText) {
        ImageIcon icon = loadIcon(imagePath, width, height);

        JLabel label;

        if (icon != null) {
            label = new JLabel(icon);
        } else {
            label = new JLabel("<html><center>" + placeholderText + "<br><br>"
                    + width + " x " + height + " px<br>"
                    + "Replace image in /medflow/assets/</center></html>", SwingConstants.CENTER);
            label.setFont(new Font(FONT, Font.BOLD, 14));
            label.setForeground(PRIMARY_DARK);
            label.setOpaque(true);
            label.setBackground(new Color(238, 242, 255));
            label.setBorder(BorderFactory.createDashedBorder(PRIMARY, 5, 5));
        }

        label.setSize(width, height);
        return label;
    }

    public static JLabel createBackgroundOrPlaceholder(String imagePath, int width, int height,
                                                       String placeholderText,
                                                       Color fallbackBackground,
                                                       Color placeholderTextColor) {
        ImageIcon icon = loadIcon(imagePath, width, height);

        JLabel label;

        if (icon != null) {
            label = new JLabel(icon);
        } else {
            label = new JLabel("<html><center>" + placeholderText + "<br>"
                    + width + " x " + height + " px</center></html>", SwingConstants.CENTER);
            label.setFont(new Font(FONT, Font.BOLD, 13));
            label.setForeground(placeholderTextColor);
            label.setOpaque(true);
            label.setBackground(fallbackBackground);
            label.setBorder(BorderFactory.createDashedBorder(placeholderTextColor, 6, 6));
        }

        label.putClientProperty(BACKGROUND_COMPONENT_KEY, Boolean.TRUE);
        label.setSize(width, height);
        return label;
    }

    public static JLabel createIconOrDot(String imagePath, int width, int height, Color dotColor) {
        ImageIcon icon = loadIcon(imagePath, width, height);

        JLabel label;

        if (icon != null) {
            label = new JLabel(icon);
        } else {
            label = new JLabel("●", SwingConstants.CENTER);
            label.setFont(new Font(FONT, Font.BOLD, 28));
            label.setForeground(dotColor);
            label.setOpaque(true);
            label.setBackground(new Color(238, 242, 255));
            label.setBorder(BorderFactory.createLineBorder(new Color(225, 230, 245)));
        }

        label.setSize(width, height);
        return label;
    }

    public static JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font(FONT, Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setBackground(PRIMARY);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static JButton createLightButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font(FONT, Font.BOLD, 14));
        button.setForeground(PRIMARY);
        button.setBackground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
}
