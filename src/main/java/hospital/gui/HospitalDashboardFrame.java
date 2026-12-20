package hospital.gui;

import hospital.Hospital;
import hospital.designpattern.HospitalEvent;
import hospital.designpattern.HospitalEventObserver;
import hospital.gui.panels.HospitalPanels;
import hospital.users.Accountant;
import hospital.users.Administrator;
import hospital.users.Doctor;
import hospital.users.Pharmacist;
import hospital.users.Receptionist;
import hospital.users.User;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.event.ItemEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

/** Main frame following the reference app's dark sidebar and card-based content. */
public final class HospitalDashboardFrame extends JFrame implements HospitalEventObserver {
    private static final long serialVersionUID = 1L;
    private final Hospital hospital;
    private final User user;
    private final java.awt.CardLayout cards = new java.awt.CardLayout();
    private final JPanel content = new JPanel(cards);
    private final ButtonGroup navGroup = new ButtonGroup();
    private static final String DASHBOARD = "dashboard";
    private String activeCard = DASHBOARD;

    public HospitalDashboardFrame(Hospital hospital, User user) {
        super("Smart Hospital Management System");
        if (hospital == null || user == null || !user.isLoggedIn())
            throw new IllegalArgumentException("Logged-in user and hospital are required");
        this.hospital = hospital;
        this.user = user;
        Theme.setWindowIcon(this);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildContent(), BorderLayout.CENTER);
        hospital.getBillingManager().addObserver(this);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent event) {
                hospital.getBillingManager().removeObserver(HospitalDashboardFrame.this);
            }
        });
        setMinimumSize(new Dimension(1000, 650));
        setSize(1240, 790);
        setLocationRelativeTo(null);
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new javax.swing.BoxLayout(side, javax.swing.BoxLayout.Y_AXIS));
        side.setBackground(Theme.FOREST_GREEN);
        side.setPreferredSize(new Dimension(250, 0));
        side.setBorder(BorderFactory.createEmptyBorder(22, 18, 18, 18));
        JLabel logo = new JLabel(new HospitalIcon(HospitalIcon.Type.HOSPITAL, 49, Color.WHITE));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        side.add(logo); side.add(javax.swing.Box.createVerticalStrut(6));
        JLabel brand = new JLabel("<html><center>Smart Hospital<br>Management System</center></html>");
        brand.setFont(Theme.bold(17)); brand.setForeground(Color.WHITE);
        brand.setHorizontalAlignment(SwingConstants.CENTER); brand.setAlignmentX(Component.CENTER_ALIGNMENT);
        side.add(brand); side.add(javax.swing.Box.createVerticalStrut(22));

        addNavigation(side, "Dashboard", HospitalIcon.Type.DASHBOARD, DASHBOARD);
        if (user instanceof Administrator || user instanceof Receptionist) {
            addNavigation(side, "Patients", HospitalIcon.Type.PATIENTS, "patients");
            addNavigation(side, "Doctors", HospitalIcon.Type.DOCTOR, "doctors");
            addNavigation(side, "Departments", HospitalIcon.Type.HOSPITAL, "departments");
        }
        if (user instanceof Administrator || user instanceof Receptionist || user instanceof Doctor)
            addNavigation(side, "Appointments", HospitalIcon.Type.APPOINTMENT, "appointments");
        if (user instanceof Administrator || user instanceof Receptionist || user instanceof Doctor)
            addNavigation(side, "Queue", HospitalIcon.Type.QUEUE, "queue");
        if (user instanceof Administrator || user instanceof Doctor)
            addNavigation(side, "Consultations", HospitalIcon.Type.MEDICAL, "consultations");
        if (user instanceof Administrator || user instanceof Pharmacist)
            addNavigation(side, "Pharmacy", HospitalIcon.Type.PHARMACY, "pharmacy");
        if (user instanceof Administrator || user instanceof Accountant) {
            addNavigation(side, "Billing", HospitalIcon.Type.BILLING, "billing");
            addNavigation(side, "Reports", HospitalIcon.Type.REPORTS, "reports");
        }
        side.add(javax.swing.Box.createVerticalStrut(20));
        JPanel divider = new JPanel(); divider.setBackground(Theme.SIDEBAR_SEPARATOR);
        divider.setPreferredSize(new Dimension(180, 1)); divider.setMaximumSize(new Dimension(180, 1));
        divider.setAlignmentX(Component.CENTER_ALIGNMENT); side.add(divider);
        side.add(javax.swing.Box.createVerticalStrut(14));
        JToggleButton logout = new NavButton("Logout", HospitalIcon.Type.LOGOUT);
        logout.addActionListener(e -> { logout.setSelected(false); confirmLogout(); });
        side.add(logout); side.add(javax.swing.Box.createVerticalGlue());
        return side;
    }

    private void addNavigation(JPanel side, String text, HospitalIcon.Type icon, String key) {
        NavButton button = new NavButton(text, icon);
        button.addActionListener(e -> {
            activeCard = key;
            if (DASHBOARD.equals(key)) refreshDashboard();
            cards.show(content, key);
        });
        navGroup.add(button); side.add(button); side.add(javax.swing.Box.createVerticalStrut(5));
        if (DASHBOARD.equals(key)) button.setSelected(true);
    }

    @Override public void onHospitalEvent(HospitalEvent event) {
        if (!"INVOICE_CREATED".equals(event.getType()) && !"PAYMENT_RECORDED".equals(event.getType())) return;
        javax.swing.SwingUtilities.invokeLater(() -> {
            if (isDisplayable() && DASHBOARD.equals(activeCard)) refreshDashboard();
        });
    }

    private void refreshDashboard() {
        content.remove(content.getComponent(0));
        content.add(buildDashboard(), DASHBOARD, 0);
        content.revalidate();
        content.repaint();
    }

    private JPanel buildContent() {
        content.setBackground(Theme.IVORY);
        content.add(buildDashboard(), DASHBOARD);
        if (user instanceof Administrator || user instanceof Receptionist) {
            content.add(HospitalPanels.patients(hospital), "patients");
            content.add(HospitalPanels.doctors(hospital), "doctors");
            content.add(HospitalPanels.departments(hospital), "departments");
        }
        if (user instanceof Administrator || user instanceof Receptionist || user instanceof Doctor)
            content.add(HospitalPanels.appointments(hospital), "appointments");
        if (user instanceof Administrator || user instanceof Receptionist || user instanceof Doctor)
            content.add(HospitalPanels.queue(hospital), "queue");
        if (user instanceof Administrator || user instanceof Doctor)
            content.add(HospitalPanels.consultations(hospital), "consultations");
        if (user instanceof Administrator || user instanceof Pharmacist)
            content.add(HospitalPanels.pharmacy(hospital), "pharmacy");
        if (user instanceof Administrator || user instanceof Accountant) {
            content.add(HospitalPanels.billing(hospital), "billing");
            content.add(HospitalPanels.reports(hospital), "reports");
        }
        return content;
    }

    private JPanel buildDashboard() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false); page.setBorder(BorderFactory.createEmptyBorder(24, 34, 18, 34));
        page.add(Theme.header("Dashboard", new HospitalIcon(HospitalIcon.Type.DASHBOARD, 39, Theme.TITLE_GREEN)),
                BorderLayout.NORTH);
        var summary = hospital.getReportManager().getDashboardSummary();
        JPanel cards = new JPanel(new GridLayout(0, 3, 16, 16)); cards.setOpaque(false);
        cards.add(metric("Registered Patients", String.valueOf(summary.getTotalPatients()), HospitalIcon.Type.PATIENTS));
        cards.add(metric("Today's Appointments", String.valueOf(summary.getTodaysAppointments()), HospitalIcon.Type.APPOINTMENT));
        cards.add(metric("Waiting Patients", String.valueOf(summary.getWaitingPatients()), HospitalIcon.Type.QUEUE));
        cards.add(metric("Completed Consultations", String.valueOf(summary.getCompletedConsultations()), HospitalIcon.Type.MEDICAL));
        cards.add(metric("Today's Cancellations", String.valueOf(summary.getCancellations()), HospitalIcon.Type.REPORTS));
        cards.add(metric("Revenue Today", summary.getRevenueToday().getAmount().toPlainString(), HospitalIcon.Type.BILLING));
        cards.add(metric("Low Stock Medications", String.valueOf(summary.getLowStockMedicationCount()), HospitalIcon.Type.PHARMACY));
        page.add(cards, BorderLayout.CENTER);
        return page;
    }

    private JPanel metric(String label, String value, HospitalIcon.Type icon) {
        JPanel card = new JPanel(new BorderLayout(12, 8));
        card.setBackground(new Color(0x1B1B1B));
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.GRID_GRAY),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        card.add(new JLabel(new HospitalIcon(icon, 34, Theme.FOREST_GREEN)), BorderLayout.WEST);
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 5)); text.setOpaque(false);
        JLabel title = new JLabel(label); title.setFont(Theme.plain(14)); title.setForeground(Theme.TEXT);
        JLabel number = new JLabel(value); number.setFont(Theme.bold(23)); number.setForeground(Theme.TITLE_GREEN);
        text.add(title); text.add(number); card.add(text, BorderLayout.CENTER);
        return card;
    }

    private void confirmLogout() {
        int answer = JOptionPane.showConfirmDialog(this, "Do you want to log out?", "Logout", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            user.logout(); dispose(); new LoginFrame().setVisible(true);
        }
    }

    private static final class NavButton extends JToggleButton {
        private static final long serialVersionUID = 1L;
        private final HospitalIcon.Type iconType;
        NavButton(String text, HospitalIcon.Type iconType) {
            super(text); this.iconType = iconType;
            setFont(Theme.bold(14)); setHorizontalAlignment(SwingConstants.LEFT); setIconTextGap(12);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10)); setContentAreaFilled(false);
            setFocusPainted(false); setOpaque(false); setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.CENTER_ALIGNMENT); setPreferredSize(new Dimension(190, 43));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
            addItemListener(e -> refreshColours()); refreshColours();
        }
        private void refreshColours() {
            boolean selected = isSelected();
            setForeground(selected ? Theme.DARK_GREEN : Color.WHITE);
            setIcon(new HospitalIcon(iconType, 22, selected ? Theme.DARK_GREEN : Color.WHITE));
        }
        @Override protected void paintComponent(Graphics g) {
            g.setColor(isSelected() ? Theme.SELECTED_CREAM : Theme.FOREST_GREEN);
            g.fillRect(0, 0, getWidth(), getHeight()); super.paintComponent(g);
        }
    }
}
