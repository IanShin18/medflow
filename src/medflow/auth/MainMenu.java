/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package medflow.auth;

import java.awt.*;
import javax.swing.*;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

import medflow.components.AppUIConfig;

public class MainMenu extends JFrame {

    private JPanel root;
    private JPanel tabPanel;
    private JPanel detailsPanel;
    private JButton selectedTab;

    public MainMenu() {
        setTitle("MediFlow - Main Menu");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        root = new JPanel(null);
        root.setBackground(AppUIConfig.BACKGROUND);
        setContentPane(root);

        buildHeroSection();
        buildFeatureSection();
        buildFooter();

        showFeature(
                null,
                "Welcome to MediFlow",
                "A clinic appointment system designed to help patients book consultations, find nearby clinics, and track appointment updates in one place.",
                "Start by exploring the features below. Patients can sign up, complete their profile, set their location, and book an appointment for themselves or for a family member.",
                AppUIConfig.IMG_WELCOME,
                "WELCOME IMAGE"
        );
    }
    
    //JUSTIFY TEXT METHOD
    private JTextPane createJustifiedText(String text, int fontSize, Color fg) {
        JTextPane pane = new JTextPane();
        pane.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, fontSize));
        pane.setForeground(fg);
        pane.setEditable(false);
        pane.setOpaque(false);
        pane.setFocusable(false);
        pane.setBorder(null);

        // Force plain text (no HTML)
        pane.setContentType("text/plain");
        pane.setText(text);

        // Apply justified alignment to the whole document
        StyledDocument doc = pane.getStyledDocument();
        SimpleAttributeSet justify = new SimpleAttributeSet();
        StyleConstants.setAlignment(justify, StyleConstants.ALIGN_JUSTIFIED);
        doc.setParagraphAttributes(0, doc.getLength(), justify, false);

        return pane;
    }
    
    
    private void buildHeroSection() {
        JPanel heroPanel = new JPanel(null);
        heroPanel.setBackground(new Color(0x163c9d6));
        heroPanel.setBounds(0, 0, 1200, 265);
        root.add(heroPanel);

        JLabel title = new JLabel("MediFlow");
        title.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 72));
        title.setForeground(Color.WHITE);
        title.setBounds(70, 35, 420, 65);
        heroPanel.add(title);
        
        JLabel titles = new JLabel("MediFlow");
        titles.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 72));
        titles.setForeground(AppUIConfig.PRIMARY_DARK);
        titles.setBounds(72, 35, 420, 65);
        heroPanel.add(titles);

        JLabel subtitle = new JLabel("Clinic Appointment and Patient Access System");
        subtitle.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 22));
        subtitle.setForeground(AppUIConfig.PRIMARY_DARK);
        subtitle.setBounds(74, 102, 620, 35);
        heroPanel.add(subtitle);

        JLabel description = new JLabel("<html>Book clinic appointments, search nearby clinics, manage appointment updates, "
                + "and receive notifications through an organized clinic-based healthcare workflow.</html>");
        description.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 16));
        description.setForeground(new Color(238, 238, 255));
        description.setBounds(74, 145, 610, 58);
        heroPanel.add(description);

        JButton btnLogin = AppUIConfig.createLightButton("LOGIN");
        btnLogin.setBounds(73, 215, 145, 38);
        btnLogin.addActionListener(e -> {
            dispose();
            new Login().setVisible(true);
        });
        heroPanel.add(btnLogin);

        JButton btnSignUp = AppUIConfig.createLightButton("SIGN UP");
        btnSignUp.setBounds(233, 215, 145, 38);
        btnSignUp.addActionListener(e -> {
            dispose();
            new SignUp().setVisible(true);
        });
        heroPanel.add(btnSignUp);

        JButton btnAbout = AppUIConfig.createLightButton("ABOUT");
        btnAbout.setBounds(393, 215, 145, 38);
        btnAbout.addActionListener(e -> showAbout());
        heroPanel.add(btnAbout);

        JLabel heroImage = AppUIConfig.createImageOrPlaceholder(
                AppUIConfig.MAIN_MENU_HERO,
                420,
                220,
                "MAIN MENU HERO PLACEHOLDER"
        );
        heroImage.setBounds(715, 25, 420, 220);
        heroPanel.add(heroImage);
    }

    private void buildFeatureSection() {
        JLabel sectionTitle = new JLabel("What patients can do in MediFlow");
        sectionTitle.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 28));
        sectionTitle.setForeground(AppUIConfig.TEXT_DARK);
        sectionTitle.setBounds(55, 292, 550, 38);
        root.add(sectionTitle);

        JLabel sectionSub = new JLabel("Choose a feature tab to view how the system helps patients before they sign up.");
        sectionSub.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 14));
        sectionSub.setForeground(AppUIConfig.TEXT_MUTED);
        sectionSub.setBounds(58, 328, 650, 24);
        root.add(sectionSub);

        tabPanel = new JPanel(null);
        tabPanel.setBackground(AppUIConfig.BACKGROUND);
        tabPanel.setBounds(55, 365, 280, 265);
        root.add(tabPanel);

        detailsPanel = new JPanel(null);
        detailsPanel.setBackground(Color.WHITE);
        detailsPanel.setBorder(BorderFactory.createLineBorder(AppUIConfig.BORDER));
        detailsPanel.setBounds(360, 365, 785, 265);
        root.add(detailsPanel);

        addFeatureTab("Welcome", "Overview", 0, AppUIConfig.ICON_WELCOME,
                "Welcome to MediFlow",
                "A clinic appointment system designed to help patients book consultations, find nearby clinics, and track appointment updates in one place.",
                "Start by exploring the features below. Patients can sign up, complete their profile, set their location, and book an appointment for themselves or for a family member.",
                AppUIConfig.IMG_WELCOME,
                "WELCOME IMAGE");

        addFeatureTab("Book Yourself", "Use your saved profile", 1, AppUIConfig.ICON_BOOK,
                "Book an appointment for yourself",
                "Patients can use their saved profile information when booking appointments. This helps avoid repeated typing and keeps appointment records consistent.",
                "The system can use symptoms, location, clinic hours, and clinic specialization to help organize clinic recommendations and appointment requests.",
                AppUIConfig.IMG_BOOK_SELF,
                "BOOK YOURSELF IMAGE");

        addFeatureTab("Book for Child", "For parent or guardian use", 2, AppUIConfig.ICON_CHILD,
                "Book for a child or family member",
                "Patients may book appointments for someone else, such as a child or family member. The system asks for beneficiary information only when needed.",
                "This supports cases where a parent wants to book a pediatric appointment for a child without creating a separate account for the child.",
                AppUIConfig.IMG_BOOK_CHILD,
                "BOOK FOR CHILD IMAGE");

        addFeatureTab("Nearby Clinics", "Sort by location", 3, AppUIConfig.ICON_LOCATION,
                "Find nearby clinics",
                "MediFlow stores patient and clinic coordinates so clinic cards can be arranged by nearest location.",
                "Patients can also browse clinics alphabetically, review services, check clinic events, and view available equipment details.",
                AppUIConfig.IMG_NEARBY_CLINIC,
                "NEARBY CLINIC IMAGE");

        addFeatureTab("Track Updates", "Notifications and status", 4, AppUIConfig.ICON_TRACK,
                "Track appointment updates",
                "Patients receive notifications as the appointment moves through clinic staff, doctor staff, and doctor review.",
                "This helps patients know whether an appointment is pending, rescheduled, approved, rejected, completed, or marked for follow-up.",
                AppUIConfig.IMG_TRACK,
                "TRACKING IMAGE");

        addFeatureTab("Events", "Services and clinic events", 5, AppUIConfig.ICON_EVENTS,
                "View clinic services and events",
                "Patients can view clinic services, equipment, and health events before booking.",
                "This makes the main menu a useful preview of what the system can offer even before the patient logs in.",
                AppUIConfig.IMG_EVENTS,
                "EVENTS IMAGE");
    }

    private void addFeatureTab(String title, String caption, int index, String iconPath,
                               String detailTitle, String detailBody, String detailNote,
                               String imagePath, String placeholderText) {
        int y = index * 43;

        JButton tab = new JButton();
        tab.setLayout(null);
        tab.setBounds(0, y, 270, 38);
        tab.setBackground(Color.WHITE);
        tab.setFocusPainted(false);
        tab.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tab.setBorder(BorderFactory.createLineBorder(AppUIConfig.BORDER));

        ImageIcon icon = AppUIConfig.loadIcon(iconPath, 24, 24);
        JLabel iconLabel;

        if (icon != null) {
            iconLabel = new JLabel(icon);
        } else {
            iconLabel = new JLabel("●", SwingConstants.CENTER);
            iconLabel.setForeground(AppUIConfig.PRIMARY);
            iconLabel.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 14));
        }

        iconLabel.setBounds(12, 7, 24, 24);
        tab.add(iconLabel);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 12));
        titleLabel.setForeground(AppUIConfig.TEXT_DARK);
        titleLabel.setBounds(45, 3, 185, 18);
        tab.add(titleLabel);

        JLabel captionLabel = new JLabel(caption);
        captionLabel.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 10));
        captionLabel.setForeground(AppUIConfig.TEXT_MUTED);
        captionLabel.setBounds(45, 19, 205, 15);
        tab.add(captionLabel);

        tab.addActionListener(e -> showFeature(tab, detailTitle, detailBody, detailNote, imagePath, placeholderText));

        tabPanel.add(tab);

        if (index == 0) {
            selectedTab = tab;
            setTabSelected(tab);
        }
    }

    private void showFeature(JButton tab, String titleText, String bodyText, String noteText,
                             String imagePath, String placeholderText) {
        if (tab != null) {
            if (selectedTab != null) {
                setTabNormal(selectedTab);
            }

            selectedTab = tab;
            setTabSelected(selectedTab);
        }

        detailsPanel.removeAll();

        JLabel image = AppUIConfig.createImageOrPlaceholder(imagePath, 430, 220, placeholderText);
        image.setBounds(25, 22, 430, 220);
        detailsPanel.add(image);

        JLabel title = new JLabel("<html>" + titleText + "</html>");
        title.setFont(new Font(AppUIConfig.FONT, Font.BOLD, 23));
        title.setForeground(AppUIConfig.PRIMARY_DARK);
        title.setBounds(485, 25, 270, 60);
        detailsPanel.add(title);
        
        /*

        JTextArea body = createReadOnlyText(bodyText, 15);
        body.setBounds(485, 88, 260, 80);
        detailsPanel.add(body);

        JTextArea note = createReadOnlyText(noteText, 13);
        note.setForeground(AppUIConfig.TEXT_MUTED);
        note.setBounds(485, 178, 260, 58);
        detailsPanel.add(note); */
        
        // Old lines:
// JTextArea body = createReadOnlyText(bodyText, 15);
// body.setBounds(485, 88, 260, 80);
// detailsPanel.add(body);
// JTextArea note = createReadOnlyText(noteText, 13);
// note.setForeground(AppUIConfig.TEXT_MUTED);
// note.setBounds(485, 178, 260, 58);
// detailsPanel.add(note);

// New justified version:
        JTextPane body = createJustifiedText(bodyText, 14, new Color(70, 70, 80));
        body.setBounds(485, 88, 260, 80);
        detailsPanel.add(body);

        JTextPane note = createJustifiedText(noteText, 11, AppUIConfig.TEXT_MUTED);
        note.setBounds(485, 178, 260, 58);
        detailsPanel.add(note);
        
        

        detailsPanel.revalidate();
        detailsPanel.repaint();
    }

    private JTextArea createReadOnlyText(String text, int fontSize) {
        JTextArea area = new JTextArea(text);
        area.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, fontSize));
        area.setForeground(new Color(70, 70, 80));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setOpaque(false);
        return area;
    }

    private void setTabSelected(JButton tab) {
        tab.setBackground(new Color(238, 242, 255));
        tab.setBorder(BorderFactory.createLineBorder(AppUIConfig.PRIMARY, 2));
    }

    private void setTabNormal(JButton tab) {
        tab.setBackground(Color.WHITE);
        tab.setBorder(BorderFactory.createLineBorder(AppUIConfig.BORDER));
    }

    private void buildFooter() {
        JLabel footer = new JLabel("MediFlow | Clinic Appointment and Patient Access System");
        footer.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 13));
        footer.setForeground(new Color(120, 120, 120));
        footer.setBounds(55, 665, 560, 30);
        root.add(footer);

        JLabel team = new JLabel("By Alvarez, Belarma, Dosdos, Emperial, Sigara, Sagarino");
        team.setFont(new Font(AppUIConfig.FONT, Font.PLAIN, 13));
        team.setForeground(new Color(120, 120, 120));
        team.setHorizontalAlignment(SwingConstants.RIGHT);
        team.setBounds(700, 665, 445, 30);
        root.add(team);
    }

    private void showAbout() {
        String message = "<html><body style='width:440px;'>"
                + "<center><h2>MediFlow</h2></center>"
                + "<b>MediFlow</b> is a clinic appointment and patient access system developed using Java Swing and MySQL.<br><br>"
                + "It helps patients book clinic appointments, find nearby clinics, view services and events, "
                + "receive notifications, and track appointment status through a role-based clinic workflow.<br><br>"
                + "<b>Main Patient Workflow:</b>"
                + "<ul>"
                + "<li>Patient signs up and completes profile information.</li>"
                + "<li>Patient sets location coordinates.</li>"
                + "<li>Patient selects symptoms and books an appointment.</li>"
                + "<li>Clinic staff, doctor staff, and doctor process the request.</li>"
                + "<li>Patient receives notifications and updates.</li>"
                + "</ul>"
                + "</body></html>";

        JOptionPane.showMessageDialog(this, message, "About MediFlow", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenu().setVisible(true));
    }
}
