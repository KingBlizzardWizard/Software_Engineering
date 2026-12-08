
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.BoxLayout;
import javax.swing.border.TitledBorder;

public class PostsPanel extends JPanel {

    private JPanel posts;
    private JTextArea postInput;
    private JButton createPostButton;

    public PostsPanel() {
        super(new BorderLayout());

        // Feed title.
        JLabel postsTitle = new JLabel("Feed", JLabel.CENTER);
        postsTitle.setBorder(
            BorderFactory.createEmptyBorder(15, 5, 15, 5)
        );

        add(postsTitle, BorderLayout.NORTH);

        // Post list.
        posts = new JPanel();
        posts.setLayout(new BoxLayout(posts, BoxLayout.Y_AXIS));
        posts.setBackground(UITheme.PANEL_BACKGROUND);
        posts.setBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        JScrollPane postsScroll = new JScrollPane(posts);
        postsScroll.setBorder(BorderFactory.createEmptyBorder());
        postsScroll.getViewport().setBackground(UITheme.PANEL_BACKGROUND);

        add(postsScroll, BorderLayout.CENTER);

        // Post creation area.
        JPanel createPostPanel = new JPanel(
            new BorderLayout(5, 5)
        );

        createPostPanel.setBackground(UITheme.PANEL_BACKGROUND);
        createPostPanel.setBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        postInput = new JTextArea(3, 25);
        postInput.setLineWrap(true);
        postInput.setWrapStyleWord(true);
        postInput.setBackground(UITheme.INPUT_BACKGROUND);
        postInput.setForeground(UITheme.TEXT_COLOR);
        postInput.setCaretColor(UITheme.ACCENT_COLOR);

        JScrollPane inputScroll = new JScrollPane(postInput);
        inputScroll.getViewport().setBackground(UITheme.INPUT_BACKGROUND);

        // Style the input title.
        TitledBorder inputBorder =
            BorderFactory.createTitledBorder("What's on your mind?");

        inputBorder.setTitleColor(UITheme.TEXT_COLOR);
        inputBorder.setTitleFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        inputScroll.setBorder(inputBorder);

        createPostPanel.add(inputScroll, BorderLayout.CENTER);

        createPostButton = new JButton("Create Post");
        createPostPanel.add(createPostButton, BorderLayout.SOUTH);

        add(createPostPanel, BorderLayout.SOUTH);
    }

    // Allows Main to access the post list.
    public JPanel getPostsList() {
        return posts;
    }

    // Allows Main to access the post input.
    public JTextArea getPostInput() {
        return postInput;
    }

    // Allows Main to attach the database action.
    public JButton getCreatePostButton() {
        return createPostButton;
    }

    // Creates the visual layout for an individual post.
    public static JPanel createPostCard(String content,String username) {

        JPanel postCard = new JPanel(new BorderLayout(5, 5));

        postCard.setBackground(UITheme.PANEL_BACKGROUND);
        postCard.setOpaque(true);
        // Style the post title.
        TitledBorder postBorder =
            BorderFactory.createTitledBorder(username);

        postBorder.setTitleColor(UITheme.TEXT_COLOR);
        postBorder.setTitleFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        postCard.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
                postBorder
            )
        );

        postCard.setPreferredSize(
            new Dimension(450, 120)
        );

        postCard.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 140)
        );

        // Post content.
        JLabel postText = new JLabel(content);
        postText.setForeground(UITheme.TEXT_COLOR);

        postText.setBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        postCard.add(postText, BorderLayout.CENTER);

        // Post management buttons.
        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 5)
        );

        buttonPanel.setBackground(UITheme.PANEL_BACKGROUND);

        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");

        editButton.setForeground(UITheme.TEXT_COLOR);
        editButton.setBackground(UITheme.PANEL_BACKGROUND);

        deleteButton.setForeground(UITheme.TEXT_COLOR);
        deleteButton.setBackground(UITheme.PANEL_BACKGROUND);

        // Visual placeholders until functionality is connected.
        editButton.setEnabled(false);
        deleteButton.setEnabled(true);

       // buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);

        postCard.add(buttonPanel, BorderLayout.SOUTH);

        deleteButton.addActionListener(e -> {
            String postTextDelete = postText.getText();
            dbManager.deletePost(postTextDelete);
            postCard.revalidate();
            postCard.repaint();
            




        });

        return postCard;
    }
}
