
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;

public class UITheme {

    public static final Color APP_BACKGROUND =
        new Color(24, 28, 34);

    public static final Color PANEL_BACKGROUND =
        new Color(31, 37, 45);

    public static final Color INPUT_BACKGROUND =
        new Color(42, 49, 59);

    public static final Color TEXT_COLOR =
        new Color(232, 237, 242);

    public static final Color MUTED_TEXT =
        new Color(190, 198, 208);

    public static final Color ACCENT_COLOR =
        new Color(0, 190, 205);

    public static final Color BUTTON_BACKGROUND =
        new Color(48, 58, 68);

    public static final Color BORDER_COLOR =
        new Color(68, 80, 92);

    // Applies the application theme to existing components.
    public static void applyApplicationTheme(Container container) {

        container.setBackground(PANEL_BACKGROUND);

        for (Component component : container.getComponents()) {

            if (component instanceof JPanel) {

                component.setBackground(PANEL_BACKGROUND);

            } else if (component instanceof JLabel) {

                component.setForeground(TEXT_COLOR);
                component.setFont(
                    new Font("SansSerif", Font.PLAIN, 13)
                );

            } else if (component instanceof JButton) {

                JButton button = (JButton) component;

                button.setFont(
                    new Font("SansSerif", Font.BOLD, 13)
                );

                button.setForeground(TEXT_COLOR);
                button.setBackground(BUTTON_BACKGROUND);
                button.setFocusPainted(false);
                button.setOpaque(true);

                button.setBorder(
                    BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR),
                        BorderFactory.createEmptyBorder(8, 16, 8, 16)
                    )
                );

            } else if (component instanceof JTextArea) {

                JTextArea textArea = (JTextArea) component;

                textArea.setBackground(INPUT_BACKGROUND);
                textArea.setForeground(TEXT_COLOR);
                textArea.setCaretColor(ACCENT_COLOR);
                textArea.setSelectionColor(new Color(0, 105, 120));
                textArea.setSelectedTextColor(TEXT_COLOR);

                textArea.setFont(
                    new Font("SansSerif", Font.PLAIN, 14)
                );

                textArea.setOpaque(true);

            } else if (component instanceof JTextField) {

                JTextField textField = (JTextField) component;

                textField.setBackground(INPUT_BACKGROUND);
                textField.setForeground(TEXT_COLOR);
                textField.setCaretColor(ACCENT_COLOR);
                textField.setSelectionColor(new Color(0, 105, 120));
                textField.setSelectedTextColor(TEXT_COLOR);

                textField.setFont(
                    new Font("SansSerif", Font.PLAIN, 14)
                );

                textField.setOpaque(true);

            } else if (component instanceof JScrollPane) {

                JScrollPane scrollPane = (JScrollPane) component;

                scrollPane.setBackground(PANEL_BACKGROUND);
                scrollPane.getViewport().setBackground(INPUT_BACKGROUND);

                // Preserve titled borders instead of replacing them.
                if (scrollPane.getBorder() instanceof TitledBorder) {

                    TitledBorder titledBorder =
                        (TitledBorder) scrollPane.getBorder();

                    titledBorder.setTitleColor(TEXT_COLOR);
                    titledBorder.setTitleFont(
                        new Font("SansSerif", Font.BOLD, 12)
                    );

                } else {

                    scrollPane.setBorder(
                        BorderFactory.createLineBorder(BORDER_COLOR)
                    );
                }

            } else if (component instanceof JSeparator) {

                component.setForeground(BORDER_COLOR);
                component.setBackground(BORDER_COLOR);
            }

            // Style titled borders on panels.
            if (component instanceof JPanel
                && ((JPanel) component).getBorder() instanceof TitledBorder) {

                TitledBorder titledBorder =
                    (TitledBorder) ((JPanel) component).getBorder();

                titledBorder.setTitleColor(TEXT_COLOR);
                titledBorder.setTitleFont(
                    new Font("SansSerif", Font.BOLD, 12)
                );
            }

            // Recursively apply the theme to child components.
            if (component instanceof Container) {
                applyApplicationTheme((Container) component);
            }
        }
    }

    // Styles the selected navigation button.
    public static void updateNavigationStyle(
        JButton selected,
        JButton second,
        JButton third,
        JButton fourth
    ) {

        styleNavigationButton(selected, true);
        styleNavigationButton(second, false);
        styleNavigationButton(third, false);
        styleNavigationButton(fourth, false);
    }

    private static void styleNavigationButton(
        JButton button,
        boolean selected
    ) {

        button.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        button.setForeground(
            selected ? new Color(12, 25, 30) : TEXT_COLOR
        );

        button.setBackground(
            selected ? ACCENT_COLOR : new Color(35, 42, 50)
        );

        button.setFocusPainted(false);
        button.setOpaque(true);

        button.setBorder(
            BorderFactory.createEmptyBorder(9, 20, 9, 20)
        );
    }
}
