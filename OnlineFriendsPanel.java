
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class OnlineFriendsPanel extends JPanel {

    private static final Color CYAN = new Color(0, 220, 235);

    public OnlineFriendsPanel() {

        super(new BorderLayout());

        setPreferredSize(new Dimension(190, 0));
        setBackground(UITheme.PANEL_BACKGROUND);

        setBorder(
            BorderFactory.createMatteBorder(
                0, 1, 0, 0, UITheme.BORDER_COLOR
            )
        );

        JPanel content = new JPanel();
        content.setLayout(
            new BoxLayout(content, BoxLayout.Y_AXIS)
        );
        content.setBackground(UITheme.PANEL_BACKGROUND);
        content.setBorder(
            BorderFactory.createEmptyBorder(18, 12, 18, 12)
        );

        // Header.
        JLabel title = new JLabel("ONLINE FRIENDS");
        title.setFont(new Font("SansSerif", Font.BOLD, 12));
        title.setForeground(UITheme.MUTED_TEXT);
        title.setAlignmentX(CENTER_ALIGNMENT);

        content.add(title);
        content.add(Box.createVerticalStrut(8));

        // Centered online count with cyan indicator.
        JPanel countPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 5, 0)
        );
        countPanel.setBackground(UITheme.PANEL_BACKGROUND);

        JLabel countIndicator = createCyanIndicator();

        JLabel count = new JLabel("3 friends online");
        count.setFont(new Font("SansSerif", Font.BOLD, 12));
        count.setForeground(CYAN);

        countPanel.add(countIndicator);
        countPanel.add(count);

        content.add(countPanel);
        content.add(Box.createVerticalStrut(18));

        // Friend cards.
        content.add(createFriendCard("Joey"));
        content.add(Box.createVerticalStrut(8));

        content.add(createFriendCard("John"));
        content.add(Box.createVerticalStrut(8));

        content.add(createFriendCard("Owen"));

        add(content, BorderLayout.NORTH);
    }

    // Creates a cyan indicator that resists theme overrides.
    private JLabel createCyanIndicator() {

        JLabel indicator = new JLabel("●") {
            @Override
            public void setForeground(Color color) {
                super.setForeground(CYAN);
            }
        };

        indicator.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        indicator.setForeground(CYAN);

        return indicator;
    }

    // Creates an individual friend card.
    private JPanel createFriendCard(String username) {

        JPanel card = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 10)
        );

        card.setBackground(UITheme.INPUT_BACKGROUND);

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(2, 5, 2, 5)
            )
        );

        JLabel name = new JLabel(username);
        name.setForeground(UITheme.TEXT_COLOR);
        name.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        card.add(createCyanIndicator());
        card.add(name);

        return card;
    }
}
