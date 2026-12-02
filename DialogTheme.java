
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

public class DialogTheme {

    private DialogTheme() {
        // Prevents creating instances of this utility class.
    }

    // Displays a message using the application's shared theme.
    public static void showMessage(
        Component parent,
        String message,
        String title,
        int messageType
    ) {

        JOptionPane optionPane = new JOptionPane(
            message,
            messageType
        );

        JDialog dialog = optionPane.createDialog(parent, title);

        dialog.getContentPane().setBackground(
            UITheme.APP_BACKGROUND
        );

        styleComponents(dialog.getContentPane());

        dialog.setVisible(true);
    }

    // Applies styling to the popup components.
    private static void styleComponents(Container parent) {

        for (Component component : parent.getComponents()) {

            if (component instanceof JPanel panel) {

                panel.setBackground(UITheme.PANEL_BACKGROUND);

            } else if (component instanceof JLabel label) {

                label.setForeground(UITheme.TEXT_COLOR);

                label.setFont(
                    new Font("SansSerif", Font.PLAIN, 13)
                );

            } else if (component instanceof JButton button) {

                styleButton(button);
            }

            if (component instanceof Container nested) {
                styleComponents(nested);
            }
        }
    }

    // Styles popup buttons.
    private static void styleButton(JButton button) {

        button.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        button.setBackground(UITheme.ACCENT_COLOR);
        button.setForeground(UITheme.APP_BACKGROUND);

        button.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    UITheme.ACCENT_COLOR, 1
                ),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)
            )
        );

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(UITheme.TEXT_COLOR);
                button.setForeground(UITheme.APP_BACKGROUND);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(UITheme.ACCENT_COLOR);
                button.setForeground(UITheme.APP_BACKGROUND);
            }
        });
    }
}
