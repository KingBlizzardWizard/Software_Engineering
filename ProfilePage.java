
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.io.File;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

public class ProfilePage extends JPanel {

    private JLabel profilePicture;
    private JLabel profileUsername;
    private JTextArea profileBio;
    private JLabel profileBirthday;

    private JPanel profilePosts;

    public ProfilePage(String username, String bio, String birthday) {

        super(new BorderLayout(15, 20));

        setBackground(UITheme.APP_BACKGROUND);

        setBorder(
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        // Profile header.
        JPanel profileHeader = new JPanel(new BorderLayout(25, 10));
        profileHeader.setBackground(UITheme.PANEL_BACKGROUND);

        profileHeader.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
            )
        );

        // Profile picture.
        profilePicture = new JLabel("", SwingConstants.CENTER);
        profilePicture.setPreferredSize(new Dimension(160, 160));

        setProfilePicture("profile.png");

        profileHeader.add(profilePicture, BorderLayout.WEST);

        // Profile information.
        JPanel informationPanel = new JPanel(new BorderLayout(0, 12));
        informationPanel.setBackground(UITheme.PANEL_BACKGROUND);

        profileUsername = new JLabel(username);
        profileUsername.setFont(
            new Font("SansSerif", Font.BOLD, 26)
        );
        profileUsername.setForeground(UITheme.TEXT_COLOR);

        // Bio text that automatically wraps onto multiple lines.
        profileBio = new JTextArea(
            bio == null || bio.isEmpty() ? "No bio set yet!" : bio
        );
        profileBio.setFont(
            new Font("SansSerif", Font.PLAIN, 15)
        );
        profileBio.setForeground(UITheme.MUTED_TEXT);
        profileBio.setBackground(UITheme.PANEL_BACKGROUND);
        profileBio.setLineWrap(true);
        profileBio.setWrapStyleWord(true);
        profileBio.setEditable(false);
        profileBio.setFocusable(false);
        profileBio.setOpaque(false);
        profileBio.setBorder(null);

        profileBirthday = new JLabel(
            "Birthday: " +
            (birthday == null || birthday.isEmpty()
                ? "Not set" : birthday)
        );
        profileBirthday.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );
        profileBirthday.setForeground(UITheme.MUTED_TEXT);

        JPanel textInformation = new JPanel(
            new BorderLayout(0, 10)
        );
        textInformation.setBackground(UITheme.PANEL_BACKGROUND);

        textInformation.add(profileUsername, BorderLayout.NORTH);
        textInformation.add(profileBio, BorderLayout.CENTER);
        textInformation.add(profileBirthday, BorderLayout.SOUTH);

        informationPanel.add(textInformation, BorderLayout.CENTER);

        profileHeader.add(informationPanel, BorderLayout.CENTER);

        add(profileHeader, BorderLayout.NORTH);

        // Your posts section.
        JPanel postsContainer = new JPanel(new BorderLayout(0, 5));
        postsContainer.setBackground(UITheme.APP_BACKGROUND);

        JLabel postsTitle = new JLabel("Posts");
        postsTitle.setFont(
            new Font("SansSerif", Font.BOLD, 20)
        );
        postsTitle.setForeground(UITheme.TEXT_COLOR);

        postsContainer.add(postsTitle, BorderLayout.NORTH);

        profilePosts = new JPanel();
        profilePosts.setLayout(new javax.swing.BoxLayout(
            profilePosts, javax.swing.BoxLayout.Y_AXIS
        ));
        profilePosts.setBackground(UITheme.APP_BACKGROUND);

        profilePosts.setBorder(
            BorderFactory.createEmptyBorder(0, 10, 10, 10)
        );

       // showEmptyPostsMessage();

        JScrollPane postsScroll = new JScrollPane(profilePosts);
        postsScroll.setBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR)
        );
        postsScroll.getViewport().setBackground(UITheme.APP_BACKGROUND);

        postsContainer.add(postsScroll, BorderLayout.CENTER);

        add(postsContainer, BorderLayout.CENTER);
    }

    // Load or update the profile picture.
    public void setProfilePicture(String imagePath) {

        File imageFile = new File(imagePath);

        if (!imageFile.exists()) {
            return;
        }

        ImageIcon originalIcon = new ImageIcon(imagePath);

        Image scaledImage = originalIcon.getImage().getScaledInstance(
            160, 160, Image.SCALE_SMOOTH
        );

        profilePicture.setIcon(new ImageIcon(scaledImage));
        profilePicture.revalidate();
        profilePicture.repaint();
    }

    // Update profile information.
    public void setUsername(String username) {
        profileUsername.setText(username);
    }

    public void setBio(String bio) {
        profileBio.setText(
            bio == null || bio.isEmpty() ? "No bio set yet!" : bio
        );
        profileBio.revalidate();
        profileBio.repaint();
    }

    public void setBirthday(String birthday) {
        profileBirthday.setText(
            "Birthday: " +
            (birthday == null || birthday.isEmpty()
                ? "Not set" : birthday)
        );
    }

    // Allows Main or the database manager to access profile posts.
    public JPanel getProfilePosts() {
        return profilePosts;
    }

    // Adds a post to the profile page.
    public void addProfilePost(String content, String username) {

        if (profilePosts.getComponentCount() == 1
                && profilePosts.getComponent(0) instanceof JLabel) {
            profilePosts.removeAll();
        }

        JPanel postCard = PostsPanel.createPostCard(content,username );

        profilePosts.add(postCard);
        profilePosts.add(javax.swing.Box.createVerticalStrut(10));

        profilePosts.revalidate();
        profilePosts.repaint();
    }

    // Displays a message when the user has no posts.
    public void showEmptyPostsMessage() {

       profilePosts.removeAll();

        JLabel emptyPosts = new JLabel(
            "Posts will appear here.",
            SwingConstants.CENTER
        );

        emptyPosts.setForeground(UITheme.MUTED_TEXT);
        profilePosts.add(emptyPosts);

        profilePosts.revalidate();
        profilePosts.repaint();
    }
}
