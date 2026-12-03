
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Cursor;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class SettingsPanel extends JPanel {

    // Database operations remain in main.java.
    public interface Actions {
        boolean updateUsername(String username);
        boolean updateBirthday(String birthday);
        boolean updateBio(String bio);
        boolean changeProfilePicture();
        void logout();
    }

    private JButton profileButton;
    private JButton changeUsernameButton;
    private JButton changeBirthdayButton;
    private JButton changeBioButton;
    private JButton logoutButton;

    public SettingsPanel(JFrame parent, Actions actions) {

        super(new GridLayout(5, 1, 0, 12));

        setBorder(
            BorderFactory.createEmptyBorder(20, 50, 20, 50)
        );

        // Settings buttons.
        profileButton = new JButton("Change Profile Picture");
        changeUsernameButton = new JButton("Change Username");
        changeBirthdayButton = new JButton("Change Birthday");
        changeBioButton = new JButton("Change Bio");
        logoutButton = new JButton("Logout");

        add(profileButton);
        add(changeUsernameButton);
        add(changeBirthdayButton);
        add(changeBioButton);
        add(logoutButton);

        refreshStyle();

        // Open settings dialogs.
        profileButton.addActionListener(e ->
            actions.changeProfilePicture()
        );

        changeUsernameButton.addActionListener(e ->
            showUsernameDialog(parent, actions)
        );

        changeBirthdayButton.addActionListener(e ->
            showBirthdayDialog(parent, actions)
        );

        changeBioButton.addActionListener(e ->
            showBioDialog(parent, actions)
        );

        logoutButton.addActionListener(e ->
            actions.logout()
        );
    }

    // BUTTON STYLING
    public void refreshStyle() {
        styleButton(profileButton, false);
        styleButton(changeUsernameButton, false);
        styleButton(changeBirthdayButton, false);
        styleButton(changeBioButton, false);
        styleButton(logoutButton, false);
    }

    private void styleButton(JButton button, boolean primary) {
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBackground(primary ? UITheme.ACCENT_COLOR : UITheme.BUTTON_BACKGROUND);
        button.setForeground(primary ? UITheme.APP_BACKGROUND : UITheme.TEXT_COLOR);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.ACCENT_COLOR, 1),
            BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(UITheme.ACCENT_COLOR);
                button.setForeground(UITheme.APP_BACKGROUND);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(primary ? UITheme.ACCENT_COLOR : UITheme.BUTTON_BACKGROUND);
                button.setForeground(primary ? UITheme.APP_BACKGROUND : UITheme.TEXT_COLOR);
            }
        });
    }

    private void styleDialogButtons(JButton confirmButton, JButton cancelButton) {
        styleButton(confirmButton, true);
        styleButton(cancelButton, false);
        confirmButton.setPreferredSize(new Dimension(120, 38));
        cancelButton.setPreferredSize(new Dimension(120, 38));
    }

    // DIALOG STYLING
    private void styleDialog(JFrame window, JPanel panel) {
        window.getContentPane().setBackground(UITheme.APP_BACKGROUND);
        panel.setBackground(UITheme.PANEL_BACKGROUND);
        styleComponentTree(panel);
    }

    private void styleComponentTree(Container parent) {
        for (Component component : parent.getComponents()) {
            if (component instanceof JLabel label) {
                label.setForeground(UITheme.TEXT_COLOR);
                label.setFont(new Font("SansSerif", Font.PLAIN, 13));
            } else if (component instanceof JTextField field) {
                field.setFont(new Font("SansSerif", Font.PLAIN, 14));
                field.setForeground(UITheme.TEXT_COLOR);
                field.setBackground(UITheme.INPUT_BACKGROUND);
                field.setCaretColor(UITheme.ACCENT_COLOR);
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(59, 74, 92), 1),
                    BorderFactory.createEmptyBorder(9, 10, 9, 10)
                ));
            } else if (component instanceof JComboBox<?> combo) {
                combo.setBackground(UITheme.INPUT_BACKGROUND);
                combo.setForeground(UITheme.TEXT_COLOR);
                combo.setFont(new Font("SansSerif", Font.PLAIN, 13));
            } else if (component instanceof JPanel panel) {
                panel.setBackground(UITheme.PANEL_BACKGROUND);
            }

            if (component instanceof Container nested) {
                styleComponentTree(nested);
            }
        }
    }

    // USERNAME DIALOG
    private void showUsernameDialog(JFrame parent, Actions actions) {
        JFrame window = new JFrame("Enter New Username");
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        window.add(panel);
        window.setSize(500, 250);
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.setLocationRelativeTo(parent);

        JPanel usernamePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        JTextField textBox = new JTextField(15);
        usernamePanel.add(new JLabel("Username:"));
        usernamePanel.add(textBox);
        panel.add(usernamePanel);

        JButton confirmButton = new JButton("Confirm");
        JButton cancelButton = new JButton("Cancel");
        styleDialogButtons(confirmButton, cancelButton);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel);

        styleDialog(window, panel);

        confirmButton.addActionListener(e -> {
            String value = textBox.getText().trim();

            if (value.isEmpty()) {
                DialogTheme.showMessage(window, "Username cannot be empty.", "Invalid Username", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (actions.updateUsername(value)) {
                window.dispose();
            }
        });

        cancelButton.addActionListener(e -> window.dispose());
        window.setVisible(true);
    }

    // BIRTHDAY DIALOG
    private void showBirthdayDialog(JFrame parent, Actions actions) {
        JFrame window = new JFrame("Enter New Birthday");
        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        window.add(panel);
        window.setSize(450, 250);
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.setLocationRelativeTo(parent);

        JPanel birthdayPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 15));

        JComboBox<Integer> monthBox = new JComboBox<>();
        monthBox.setPreferredSize(new Dimension(75, 32));

        for (int i = 1; i < 13; i++) {
            monthBox.addItem(i);
        }

        birthdayPanel.add(new JLabel("Month:"));
        birthdayPanel.add(monthBox);

        JComboBox<Integer> dayBox = new JComboBox<>();
        dayBox.setPreferredSize(new Dimension(75, 32));

        for (int i = 1; i < 32; i++) {
            dayBox.addItem(i);
        }

        birthdayPanel.add(new JLabel("Day:"));
        birthdayPanel.add(dayBox);
        panel.add(birthdayPanel);

        JButton confirmButton = new JButton("Confirm");
        JButton cancelButton = new JButton("Cancel");
        styleDialogButtons(confirmButton, cancelButton);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel);

        styleDialog(window, panel);

        confirmButton.addActionListener(e -> {
            String month = monthBox.getSelectedItem().toString();
            String day = dayBox.getSelectedItem().toString();
            String birthday = month + "/" + day;

            if (actions.updateBirthday(birthday)) {
                DialogTheme.showMessage(window, "Your birthday has been successfully updated!", "Birthday Updated", JOptionPane.INFORMATION_MESSAGE);
                window.dispose();
            }
        });

        cancelButton.addActionListener(e -> window.dispose());
        window.setVisible(true);
    }

    // BIO DIALOG
    private void showBioDialog(JFrame parent, Actions actions) {
        JFrame window = new JFrame("Enter New Bio");
        JPanel panel = new JPanel(new GridLayout(2, 1, 10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));
        window.add(panel);
        window.setSize(500, 250);
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.setLocationRelativeTo(parent);

        JLabel bioLabel = new JLabel("Enter your new bio:");
        JTextField textBox = new JTextField();

        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.add(bioLabel, BorderLayout.NORTH);
        inputPanel.add(textBox, BorderLayout.CENTER);
        panel.add(inputPanel);

        JButton confirmButton = new JButton("Confirm");
        JButton cancelButton = new JButton("Cancel");
        styleDialogButtons(confirmButton, cancelButton);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel);

        styleDialog(window, panel);

        confirmButton.addActionListener(e -> {
            String value = textBox.getText();

            if (value.length() > 100) {
                DialogTheme.showMessage(window, "Bio must be less than 100 characters. Currently bio is " + value.length() + " characters.", "Bio Too Long", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (actions.updateBio(value)) {
                window.dispose();
            }
        });

        cancelButton.addActionListener(e -> window.dispose());
        window.setVisible(true);
    }
}
