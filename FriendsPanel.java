
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class FriendsPanel extends JPanel {

    private JTextField usernameSearchField;
    private JButton searchButton;
    private JPanel resultsPanel;

    private JPanel friendsListPanel;
    private JPanel incomingRequestsPanel;
    private JPanel outgoingRequestsPanel;
    private static final String DB_URL = "jdbc:sqlite:userdata.db";

    public FriendsPanel() {

        super(new BorderLayout(10, 15));

        setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        // Page heading.
        JLabel friendsTitle = new JLabel("Friends");

        friendsTitle.setFont(
            new Font("SansSerif", Font.BOLD, 22)
        );

        friendsTitle.setForeground(UITheme.TEXT_COLOR);

        JLabel description = new JLabel(
            "Find users, manage your connections, and view friend requests."
        );

        description.setForeground(UITheme.MUTED_TEXT);

        JPanel headingPanel = new JPanel(
            new BorderLayout(5, 5)
        );

        headingPanel.add(friendsTitle, BorderLayout.NORTH);
        headingPanel.add(description, BorderLayout.CENTER);

        add(headingPanel, BorderLayout.NORTH);

        // Main Friends tabs.
        JTabbedPane friendsTabs = new JTabbedPane();

        friendsTabs.setBackground(UITheme.PANEL_BACKGROUND);
        friendsTabs.setForeground(UITheme.TEXT_COLOR);
        friendsTabs.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );

        friendsTabs.addTab("My Friends", createFriendsTab());
        friendsTabs.addTab("Find Friends", createSearchTab());
        friendsTabs.addTab("Requests", createRequestsTab());

        add(friendsTabs, BorderLayout.CENTER);
    }

    // My Friends tab.
    private JPanel createFriendsTab() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UITheme.PANEL_BACKGROUND);
        panel.setBorder(
            BorderFactory.createEmptyBorder(15, 5, 5, 5)
        );

        JLabel title = new JLabel("Your Connections");

        title.setFont(
            new Font("SansSerif", Font.BOLD, 17)
        );

        title.setForeground(UITheme.TEXT_COLOR);

        friendsListPanel = createListPanel();

        

        JScrollPane scrollPane = new JScrollPane(friendsListPanel);
        scrollPane.setBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR)
        );

        scrollPane.getViewport().setBackground(UITheme.PANEL_BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(title, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);


        String sql = "SELECT user2 FROM friends WHERE status = 'ACCEPTED' AND user1 = '" + main.retrievedUsername + "'" ;
        try (var conn = DriverManager.getConnection(DB_URL);
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery(sql)) {

            System.out.println("Retrieving user friends");
            System.out.println(rs.getString("user2"));

            while (rs.next()) {;
                String user2 = rs.getString("user2");
                addFriendCard(user2);
            }
        }catch (SQLException e){}
            

        



        return panel;

    }

    // Find Friends tab.
    private JPanel createSearchTab() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(UITheme.PANEL_BACKGROUND);
        panel.setBorder(
            BorderFactory.createEmptyBorder(15, 5, 5, 5)
        );

        JLabel description = new JLabel(
            "Search for other users by their username."
        );

        description.setForeground(UITheme.MUTED_TEXT);

        // Search input.
        usernameSearchField = new JTextField();

        usernameSearchField.setFont(
            new Font("SansSerif", Font.PLAIN, 14)
        );

        usernameSearchField.setPreferredSize(
            new Dimension(200, 40)
        );

        usernameSearchField.setToolTipText(
            "Enter the username you want to find"
        );


        JButton sendFriendRequestButton = new JButton("Add Friend");
        sendFriendRequestButton.setPreferredSize(new Dimension(110,40));

        searchButton = new JButton("Search");

        searchButton.setPreferredSize(
            new Dimension(110, 40)
        );

        JPanel searchInputPanel = new JPanel(
            new BorderLayout(8, 0)
        );

        searchInputPanel.add(
            usernameSearchField,
            BorderLayout.CENTER
        );

        searchInputPanel.add(
            searchButton,
            BorderLayout.EAST
        );
        
        searchInputPanel.add(sendFriendRequestButton,BorderLayout.SOUTH);

            sendFriendRequestButton.addActionListener(e -> FriendManager.sendFriendRequest(main.accountName, usernameSearchField.getText()));
        // Search results.
        resultsPanel = createListPanel();

        JLabel initialMessage = new JLabel(
            "Search for someone to see matching users.",
            SwingConstants.CENTER
        );

        initialMessage.setForeground(UITheme.MUTED_TEXT);

        resultsPanel.add(initialMessage);

        JScrollPane resultsScroll = new JScrollPane(resultsPanel);

        resultsScroll.setBorder(
            BorderFactory.createTitledBorder("Search Results")
        );

        resultsScroll.getViewport().setBackground(
            UITheme.PANEL_BACKGROUND
        );

        resultsScroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel searchTop = new JPanel(
            new BorderLayout(8, 10)
        );

        searchTop.setBackground(UITheme.PANEL_BACKGROUND);
        searchTop.add(description, BorderLayout.NORTH);
        searchTop.add(searchInputPanel, BorderLayout.CENTER);

        panel.add(searchTop, BorderLayout.NORTH);
        panel.add(resultsScroll, BorderLayout.CENTER);

        return panel;
    }

    // Friend Requests tab.
    private JPanel createRequestsTab() {

        JPanel panel = new JPanel(
            new GridLayout(1, 2, 15, 0)
        );

        panel.setBackground(UITheme.PANEL_BACKGROUND);
        panel.setBorder(
            BorderFactory.createEmptyBorder(15, 5, 5, 5)
        );

        incomingRequestsPanel = createListPanel();
        outgoingRequestsPanel = createListPanel();

        // Temporary sample requests.
        // addIncomingRequest("Jordan Lee");
        // addIncomingRequest("Morgan Chen");

        // addOutgoingRequest("Casey Brooks");

        String sqlQuery = "SELECT user2 FROM friends WHERE status = 'PENDING' AND user1 = '" + main.retrievedUsername + "'";
        try (var conn = DriverManager.getConnection(DB_URL);
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery(sqlQuery)) {

            System.out.println("Retrieving user friends");
            System.out.println(rs.getString("user2"));

            while (rs.next()) {
                System.out.println("adding requests");
                String user2 = rs.getString("user2");
                addIncomingRequest(user2);
            }
        }catch(SQLException e){}

        panel.add(
            createRequestSection(
                "Incoming Requests",
                incomingRequestsPanel
            )
        );

        panel.add(
            createRequestSection(
                "Outgoing Requests",
                outgoingRequestsPanel
            )
        );

        return panel;
    }

    // Creates a reusable vertical list.
    private JPanel createListPanel() {

        JPanel panel = new JPanel();

        panel.setLayout(
            new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setBackground(UITheme.PANEL_BACKGROUND);

        return panel;
    }

    // Creates a request section.
    private JPanel createRequestSection(
        String title,
        JPanel list
    ) {

        JPanel section = new JPanel(new BorderLayout(8, 10));

        section.setBackground(UITheme.PANEL_BACKGROUND);

        section.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
            )
        );

        JLabel heading = new JLabel(title);

        heading.setFont(
            new Font("SansSerif", Font.BOLD, 16)
        );

        heading.setForeground(UITheme.ACCENT_COLOR);

        JScrollPane scrollPane = new JScrollPane(list);

        scrollPane.setBorder(null);

        scrollPane.getViewport().setBackground(
            UITheme.PANEL_BACKGROUND
        );

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        section.add(heading, BorderLayout.NORTH);
        section.add(scrollPane, BorderLayout.CENTER);

        return section;
    }

    // Creates a friend card.
    private void addFriendCard(String username) {
        JButton sendRequestButton = new JButton("Send friend request");

        JPanel card = createUserCard(username);

        JLabel status = new JLabel("Connected");
        JButton removeFriend = new JButton("Remove Friend");


        status.setForeground(UITheme.ACCENT_COLOR);

        JPanel statusPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        statusPanel.setBackground(UITheme.INPUT_BACKGROUND);
        statusPanel.add(status);
        statusPanel.add(removeFriend);

        card.add(statusPanel, BorderLayout.SOUTH);

        friendsListPanel.add(card);
        
        friendsListPanel.add(Box.createVerticalStrut(10));

        removeFriend.addActionListener(e ->{
            FriendManager.denyFriendRequest(main.retrievedUsername, username);




        }
        );

        
    }


    // try (var conn = DriverManager.getConnection(DB_URL);
    //          var stmt = conn.createStatement();
    //          var rs = stmt.executeQuery(sqlQuery)) {

    // Creates an incoming request card.
    private void addIncomingRequest(String username) {

        JPanel card = createUserCard(username);

        JButton acceptButton = new JButton("Accept");
        JButton declineButton = new JButton("Decline");

        // Disabled until request functionality is connected.
        acceptButton.setEnabled(true);
        declineButton.setEnabled(true);

        JPanel buttons = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 6, 0)
        );

        buttons.setBackground(UITheme.INPUT_BACKGROUND);
        buttons.add(acceptButton);
        buttons.add(declineButton);

        card.add(buttons, BorderLayout.SOUTH);

        incomingRequestsPanel.add(card);
        incomingRequestsPanel.add(Box.createVerticalStrut(10));
        acceptButton.addActionListener(e ->{

            FriendManager.acceptFriendRequest(main.retrievedUsername,username);
            buttons.getParent().getParent().remove(card);
            friendsListPanel.revalidate();
            friendsListPanel.repaint();
        });
        declineButton.addActionListener(e ->{

            FriendManager.denyFriendRequest(main.retrievedUsername, username);
            buttons.getParent().getParent().remove(card);
            friendsListPanel.revalidate();
            friendsListPanel.repaint();





        });




    }

    // Creates an outgoing request card.
    private void addOutgoingRequest(String username) {

        JPanel card = createUserCard(username);

        JLabel pending = new JLabel("Pending");

        pending.setForeground(UITheme.ACCENT_COLOR);
        pending.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        JPanel statusPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        statusPanel.setBackground(UITheme.INPUT_BACKGROUND);
        statusPanel.add(pending);

        card.add(statusPanel, BorderLayout.SOUTH);

        outgoingRequestsPanel.add(card);
        outgoingRequestsPanel.add(Box.createVerticalStrut(10));
    }

    // Reusable user card.
    private JPanel createUserCard(String username) {

        JPanel card = new JPanel(new BorderLayout(8, 8));

        card.setBackground(UITheme.INPUT_BACKGROUND);

        card.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 100)
        );

        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
            )
        );

        JLabel name = new JLabel(username);

        name.setFont(
            new Font("SansSerif", Font.BOLD, 14)
        );

        name.setForeground(UITheme.TEXT_COLOR);

        card.add(name, BorderLayout.CENTER);

        return card;
    }

    // Existing search methods used by main.java.
    public JTextField getUsernameSearchField() {
        return usernameSearchField;
    }

    public JButton getSearchButton() {
        return searchButton;
    }

    public JPanel getResultsPanel() {
        return resultsPanel;
    }
}
