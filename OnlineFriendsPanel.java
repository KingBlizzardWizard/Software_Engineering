
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

public class OnlineFriendsPanel extends JPanel {

    private JPanel friendsList;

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

        // Friends heading.
        JLabel title = new JLabel("FRIENDS");
        title.setFont(new Font("SansSerif", Font.BOLD, 12));
        title.setForeground(UITheme.MUTED_TEXT);
        title.setAlignmentX(CENTER_ALIGNMENT);

        content.add(title);
        content.add(Box.createVerticalStrut(15));

        // Friends list.
        friendsList = new JPanel();
        friendsList.setLayout(
            new BoxLayout(friendsList, BoxLayout.Y_AXIS)
        );
        friendsList.setBackground(UITheme.PANEL_BACKGROUND);

        // Placeholder friends until the database is connected.
        addFriend("Joey");
        addFriend("John");
        addFriend("Owen");

        JScrollPane friendsScroll = new JScrollPane(friendsList);
        friendsScroll.setBorder(BorderFactory.createEmptyBorder());
        friendsScroll.setBackground(UITheme.PANEL_BACKGROUND);
        friendsScroll.getViewport().setBackground(
            UITheme.PANEL_BACKGROUND
        );

        content.add(friendsScroll);

        add(content, BorderLayout.CENTER);
    }

    // Adds a friend to the list.
    public void addFriend(String username) {

        JPanel friendCard = createFriendCard(username);

        friendsList.add(friendCard);
        friendsList.add(Box.createVerticalStrut(8));

        friendsList.revalidate();
        friendsList.repaint();
    }

    // Removes all friends from the list.
    public void clearFriends() {
        friendsList.removeAll();
        friendsList.revalidate();
        friendsList.repaint();
    }

    // Replaces the displayed friends with an updated list.
    public void setFriends(java.util.List<String> usernames) {

        clearFriends();

        for (String username : usernames) {
            addFriend(username);
        }
    }

    // Creates an individual friend card.
    private JPanel createFriendCard(String username) {

        JPanel card = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 10)
        );

        card.setBackground(UITheme.INPUT_BACKGROUND);
        card.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 45)
        );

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

        card.add(name);

        return card;
    }
}
