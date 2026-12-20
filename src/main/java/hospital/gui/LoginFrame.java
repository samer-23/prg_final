package hospital.gui;

import hospital.Hospital;
import hospital.HospitalApplication;
import hospital.department.Department;
import hospital.users.Accountant;
import hospital.users.Administrator;
import hospital.users.Doctor;
import hospital.users.Pharmacist;
import hospital.users.Receptionist;
import hospital.users.User;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

/** Login screen based on the provided reference design. */
public final class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final String[] ROLES = {"Administrator", "Receptionist", "Doctor", "Pharmacist", "Accountant"};
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JComboBox<String> roleField = new JComboBox<>(ROLES);

    public LoginFrame() {
        super("Smart Hospital Management System");
        Theme.setWindowIcon(this);
        Theme.styleField(usernameField);
        Theme.styleField(passwordField);
        roleField.setFont(Theme.plain(15));
        roleField.setBackground(Color.WHITE);
        roleField.setPreferredSize(new Dimension(240, 36));
        roleField.setBorder(BorderFactory.createLineBorder(Theme.INPUT_BORDER));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setContentPane(buildBackground());
        setMinimumSize(new Dimension(520, 460));
        setSize(650, 560);
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(null);
    }

    private JPanel buildBackground() {
        JPanel background = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(Theme.FOREST_GREEN);
                g.fillOval(-150, -170, 380, 300);
                g.fillOval(getWidth() - 230, getHeight() - 110, 380, 260);
                g.dispose();
            }
        };
        background.setBackground(Theme.IVORY);
        JPanel column = new JPanel();
        column.setOpaque(false);
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        JLabel logo = new JLabel(new HospitalIcon(HospitalIcon.Type.HOSPITAL, 92, Theme.FOREST_GREEN));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        column.add(logo);
        column.add(Box.createVerticalStrut(8));
        JLabel title = new JLabel("Smart Hospital Management System");
        title.setFont(Theme.bold(27));
        title.setForeground(Theme.TITLE_GREEN);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        column.add(title);
        column.add(Box.createVerticalStrut(22));
        column.add(buildCard());
        background.add(column);
        return background;
    }

    private JPanel buildCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(new Color(0x1B1B1B));
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.GRID_GRAY),
                BorderFactory.createEmptyBorder(22, 26, 22, 26)));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 8, 7, 8);
        c.anchor = GridBagConstraints.WEST;
        addFormRow(card, c, 0, "Username:", usernameField);
        addFormRow(card, c, 1, "Password:", passwordField);
        addFormRow(card, c, 2, "Role:", roleField);
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2; c.anchor = GridBagConstraints.CENTER;
        c.insets = new Insets(18, 8, 0, 8);
        JButton login = Theme.button("Login", Theme.FOREST_GREEN, Color.WHITE, null,
                new HospitalIcon(HospitalIcon.Type.HOSPITAL, 18, Color.WHITE));
        JButton exit = Theme.button("Exit", Theme.SECONDARY_BG, Theme.SECONDARY_TEXT,
                Theme.SECONDARY_BORDER, null);
        login.setPreferredSize(new Dimension(145, 40));
        exit.setPreferredSize(new Dimension(145, 40));
        login.addActionListener(event -> login());
        exit.addActionListener(event -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        buttons.setOpaque(false); buttons.add(login); buttons.add(exit);
        card.add(buttons, c);
        getRootPane().setDefaultButton(login);
        return card;
    }

    private static void addFormRow(JPanel card, GridBagConstraints c, int row, String label, Component field) {
        c.gridy = row; c.gridx = 0; c.gridwidth = 1;
        JLabel text = new JLabel(label); text.setFont(Theme.bold(14)); text.setForeground(Theme.TEXT);
        card.add(text, c);
        c.gridx = 1; card.add(field, c);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isBlank() || password.isBlank()) {
            JOptionPane.showMessageDialog(this, "Enter your username and password.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String role = String.valueOf(roleField.getSelectedItem());
        String expectedUser = role.equals("Administrator") ? "admin" : role.toLowerCase();
        String expectedPassword = role.equals("Administrator") ? "admin123" : role.toLowerCase() + "123";
        if (!username.equalsIgnoreCase(expectedUser) || !password.equals(expectedPassword)) {
            JOptionPane.showMessageDialog(this, "Username or password is incorrect.",
                    "Login failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
            return;
        }

        User user = createDemoUser(role, expectedPassword);
        if (!user.login(password)) {
            JOptionPane.showMessageDialog(this, "The account could not be opened.",
                    "Login failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Hospital hospital;
        try {
            hospital = HospitalApplication.create(java.nio.file.Path.of(
                    System.getProperty("hospital.dataDirectory", "data")));
        } catch (RuntimeException exception) {
            JOptionPane.showMessageDialog(this, "Hospital data could not be loaded.\n" + exception.getMessage(),
                    "Data error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        dispose();
        new HospitalDashboardFrame(hospital, user).setVisible(true);
    }

    private static User createDemoUser(String role, String password) {
        String name = role.toLowerCase();
        switch (role) {
            case "Receptionist": return new Receptionist("USR-RECEPTION", name, password);
            case "Doctor": return new Doctor("USR-DOCTOR", name, password, "DEMO-DOC", "Demo Doctor",
                    "General Medicine", 0, new Department("DEMO-DEPT", "General Medicine"));
            case "Pharmacist": return new Pharmacist("USR-PHARMACY", name, password);
            case "Accountant": return new Accountant("USR-ACCOUNTING", name, password);
            default: return new Administrator("USR-ADMIN", name, password);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
