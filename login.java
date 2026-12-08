
import org.mindrot.jbcrypt.BCrypt;

import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class login {

    static String DB_URL = "jdbc:sqlite:userdata.db";

    // UI colors.
    private static final Color BACKGROUND = new Color(18, 26, 36);
    private static final Color PANEL = new Color(32, 44, 58);
    private static final Color INPUT = new Color(17, 27, 40);
    private static final Color CYAN = new Color(6, 182, 212);
    private static final Color WHITE = new Color(241, 245, 249);
    private static final Color MUTED = new Color(148, 163, 184);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(login::createWindow);
    }

    public static void createWindow() {

        JFrame frame = new JFrame("Login");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(460, 390);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);

        // Main background.
        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(25, 35, 25, 35));

        // Header.
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(
            new BoxLayout(headerPanel, BoxLayout.Y_AXIS)
        );
        headerPanel.setBackground(BACKGROUND);

        JLabel titleLabel = new JLabel("Start Sharing");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 26));
        titleLabel.setForeground(WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(
            "Sign in or create an account to continue"
        );
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitleLabel.setForeground(MUTED);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(subtitleLabel);

        // Login card.
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(PANEL);
        panel.setBorder(new EmptyBorder(20, 22, 20, 22));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(5, 0, 5, 0);

        // Username.
        JLabel usernameLabel = new JLabel("Username");
        styleLabel(usernameLabel);

        JTextField usernameField = new JTextField();
        styleField(usernameField);

        gbc.gridy = 0;
        panel.add(usernameLabel, gbc);

        gbc.gridy = 1;
        panel.add(usernameField, gbc);

        // Password.
        JLabel passwordLabel = new JLabel("Password");
        styleLabel(passwordLabel);

        JPasswordField passwordField = new JPasswordField();
        styleField(passwordField);

        gbc.gridy = 2;
        gbc.insets = new Insets(12, 0, 5, 0);
        panel.add(passwordLabel, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(5, 0, 12, 0);
        panel.add(passwordField, gbc);

        // Buttons.
        JButton registerButton = new JButton("Register");
        JButton loginButton = new JButton("Login");

        styleButton(registerButton, false);
        styleButton(loginButton, true);

        JPanel buttonPanel = new JPanel(
            new GridLayout(1, 2, 12, 0)
        );
        buttonPanel.setBackground(PANEL);
        buttonPanel.add(registerButton);
        buttonPanel.add(loginButton);

        gbc.gridy = 4;
        gbc.insets = new Insets(5, 0, 0, 0);
        panel.add(buttonPanel, gbc);

        // Footer.
        JLabel footerLabel = new JLabel("INSERT NAME HERE");
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        footerLabel.setForeground(MUTED);
        footerLabel.setHorizontalAlignment(SwingConstants.CENTER);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(panel, BorderLayout.CENTER);
        mainPanel.add(footerLabel, BorderLayout.SOUTH);

        // --------------------------------------------------
        // REGISTRATION FUNCTIONALITY
        // --------------------------------------------------

        registerButton.addActionListener(e -> {

            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {

                DialogTheme.showMessage(
                    frame,
                    "Enter a username and password.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            try (Connection con = DriverManager.getConnection(DB_URL)) {

                String checkSql =
                    "SELECT 1 FROM player WHERE name = ?";

                try (PreparedStatement check =
                         con.prepareStatement(checkSql)) {

                    check.setString(1, username);

                    try (ResultSet rs = check.executeQuery()) {

                        if (rs.next()) {

                            DialogTheme.showMessage(
                                frame,
                                "That username is already taken.",
                                "Username Unavailable",
                                JOptionPane.WARNING_MESSAGE
                            );

                            return;
                        }
                    }
                }

                String hashedPassword = hashPassword(password);

                String sql =
                    "INSERT INTO player (name, password, username) VALUES (?, ?, ?)";

                try (PreparedStatement stmt =
                         con.prepareStatement(sql)) {

                    stmt.setString(1, username);
                    stmt.setString(2, hashedPassword);
                    stmt.setString(3, username);

                    stmt.executeUpdate();
                }

                DialogTheme.showMessage(
                    frame,
                    "Account created successfully!",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE
                );

                passwordField.setText("");

            } catch (SQLException ex) {

                DialogTheme.showMessage(
                    frame,
                    "Registration failed: " + ex.getMessage(),
                    "Registration Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });

        // --------------------------------------------------
        // LOGIN FUNCTIONALITY
        // --------------------------------------------------

        loginButton.addActionListener(e -> {

            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            String sql =
                "SELECT player_id, password FROM player WHERE name = ?";

            try (Connection con = DriverManager.getConnection(DB_URL);
                 PreparedStatement stmt = con.prepareStatement(sql)) {

                stmt.setString(1, username);

                try (ResultSet rs = stmt.executeQuery()) {

                    if (rs.next()) {

                        String storedHash = rs.getString("password");

                        if (verifyPassword(password, storedHash)) {

                            DialogTheme.showMessage(
                                frame,
                                "Login successful! Welcome, " + username
                                + "!\nPlayer ID: " + rs.getInt("player_id"),
                                "Login Successful",
                                JOptionPane.INFORMATION_MESSAGE
                            );

                            main.initializeDefaultProfile(username);

                            frame.dispose();

                        } else {

                            DialogTheme.showMessage(
                                frame,
                                "Incorrect username or password.",
                                "Login Failed",
                                JOptionPane.ERROR_MESSAGE
                            );
                        }

                    } else {

                        DialogTheme.showMessage(
                            frame,
                            "Incorrect username or password.",
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE
                        );
                    }
                }

            } catch (SQLException ex) {

                DialogTheme.showMessage(
                    frame,
                    "Login failed: " + ex.getMessage(),
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });

        frame.setContentPane(mainPanel);
        frame.setVisible(true);
    }

    // --------------------------------------------------
    // LOGIN SCREEN STYLING
    // --------------------------------------------------

    // Styles labels.
    private static void styleLabel(JLabel label) {
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(WHITE);
    }

    // Styles text fields.
    private static void styleField(JTextField field) {
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setForeground(WHITE);
        field.setBackground(INPUT);
        field.setCaretColor(CYAN);
        field.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(59, 74, 92), 1),
            new EmptyBorder(9, 10, 9, 10)
        ));
    }

    // Styles buttons.
    private static void styleButton(JButton button, boolean primary) {

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 38));

        if (primary) {
            button.setBackground(CYAN);
            button.setForeground(new Color(8, 32, 42));
            button.setBorder(
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
            );
        } else {
            button.setBackground(PANEL);
            button.setForeground(new Color(103, 232, 249));
            button.setBorder(new LineBorder(CYAN, 1));
        }

        button.setOpaque(true);
    }

    // --------------------------------------------------
    // PASSWORD HASHING
    // --------------------------------------------------

    public static String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    // Password verification.
    public static boolean verifyPassword(
        String password, String hashedPassword
    ) {
        return BCrypt.checkpw(password, hashedPassword);
    }
}
