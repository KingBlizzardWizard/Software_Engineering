
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.CardLayout;

import java.io.IOException;

import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JTextArea;
import javax.swing.JSeparator;


// Main application class.
public class main {

    private static final String DB_URL = "jdbc:sqlite:userdata.db";
    private static final String DB_PostURL = "jdbc:sqlite:posts.db";

    public static String retrievedBio;
    public static String retrievedBirthday;
    public static String retrievedUsername;
    public static String accountName;

    public static void main(String[] args) {
        login.createWindow();
    }

    // Loads profile information and creates the application window.
    public static void initializeDefaultProfile(String user_ID) {
        accountName = user_ID;
        


        int playerId = -1;
        String retrievedProfilePicture = null;

        String sqlQuery =
            "SELECT player_id, Username, Bio, Birthday, ProfilePicture, name "
            + "FROM player WHERE name = ?";

        try (var conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(sqlQuery)) {

            stmt.setString(1, user_ID);

            try (var rs = stmt.executeQuery()) {
                if (rs.next()) {
                    playerId = rs.getInt("player_id");
                    retrievedUsername = rs.getString("Username");
                    retrievedBio = rs.getString("Bio");
                    retrievedBirthday = rs.getString("Birthday");
                    retrievedProfilePicture = rs.getString("ProfilePicture");
                }
            }

            System.out.println("Connected to SQLite Database");
            System.out.println("Username: " + retrievedUsername);
            System.out.println("Bio: " + retrievedBio);
            System.out.println("Birthday: " + retrievedBirthday);
            System.out.println("Player ID: " + playerId);
            System.out.println("Account name:" + user_ID);

        } catch (SQLException ex) {
            System.out.println("Profile loading failed: " + ex.getMessage());
        }

        final int currentPlayerId = playerId;

        // Main application window.
        JFrame frame = new JFrame("My Profile");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 650);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        // Main layout.
        JPanel mainPanel = new JPanel(new BorderLayout());

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(180, 0));

      //  OnlineFriendsPanel rightPanel = new OnlineFriendsPanel();
      //  rightPanel.setPreferredSize(new Dimension(180, 0));

        // PROFILE SIDEBAR.
        ProfilePanel profileSidebar = new ProfilePanel(
            retrievedUsername,
            retrievedBio,
            retrievedBirthday
        );

        if (retrievedProfilePicture != null
            && !retrievedProfilePicture.isBlank()) {

            profileSidebar.setProfilePicture(retrievedProfilePicture);
        }

        leftPanel.add(profileSidebar, BorderLayout.NORTH);

        // PAGE AND NAVIGATION SETUP.
        CardLayout pageLayout = new CardLayout();
        JPanel pagePanel = new JPanel(pageLayout);

        NavigationPanel navBar = new NavigationPanel(page -> {

            pageLayout.show(pagePanel, page);

            // Hide the left sidebar on the Profile page.
            if ("Profile".equals(page)) {
                mainPanel.remove(leftPanel);
            } else {
                mainPanel.add(leftPanel, BorderLayout.WEST);
            }

            mainPanel.revalidate();
            mainPanel.repaint();
        });

        frame.add(navBar, BorderLayout.NORTH);

        // HOME FEED PAGE.
        PostsPanel postsPage = new PostsPanel();

        JPanel posts = postsPage.getPostsList();
        JTextArea postInput = postsPage.getPostInput();
        JButton postsButton = postsPage.getCreatePostButton();

        // PERSONAL PROFILE PAGE.
        ProfilePage profilePage = new ProfilePage(
            profileSidebar.getUsernameText(),
            profileSidebar.getBioText(),
            profileSidebar.getBirthdayText()
        );

        // Load the saved profile picture into the full profile page.
        if (retrievedProfilePicture != null
            && !retrievedProfilePicture.isBlank()) {

            profilePage.setProfilePicture(retrievedProfilePicture);
        }

        // FRIENDS PAGE.
        FriendsPanel friends = new FriendsPanel();

        JTextField usernameSearchField =
            friends.getUsernameSearchField();

        JButton searchButton =
            friends.getSearchButton();

        JPanel resultsPanel =
            friends.getResultsPanel();

        searchButton.addActionListener(e ->
            searchUsers(
                usernameSearchField.getText(),
                user_ID,
                resultsPanel
            )
        );

        usernameSearchField.addActionListener(e ->
            searchUsers(
                usernameSearchField.getText(),
                user_ID,
                resultsPanel
            )
        );

        // SETTINGS PAGE.
        SettingsPanel settings = new SettingsPanel(
            frame,
            new SettingsPanel.Actions() {

                @Override
                public boolean updateUsername(String newUsername) {

                    String sql =
                        "UPDATE player SET Username = ? WHERE name = ?";

                    try (var conn = DriverManager.getConnection(DB_URL);
                         PreparedStatement stmt =
                             conn.prepareStatement(sql)) {

                        stmt.setString(1, newUsername);
                        stmt.setString(2, user_ID);

                        stmt.executeUpdate();

                        profileSidebar.setUsername(newUsername);
                        profilePage.setUsername(newUsername);

                        retrievedUsername = newUsername;

                        System.out.println("Username updated!");
                        return true;

                    } catch (SQLException ex) {
                        System.out.println(
                            "Username update failed: " + ex.getMessage()
                        );
                        return false;
                    }
                }

                @Override
                public boolean updateBirthday(String newBirthday) {

                    String sql =
                        "UPDATE player SET Birthday = ? WHERE name = ?";

                    try (var conn = DriverManager.getConnection(DB_URL);
                         PreparedStatement stmt =
                             conn.prepareStatement(sql)) {

                        stmt.setString(1, newBirthday);
                        stmt.setString(2, user_ID);

                        stmt.executeUpdate();

                        profileSidebar.setBirthday(newBirthday);
                        profilePage.setBirthday(newBirthday);

                        retrievedBirthday = newBirthday;

                        return true;

                    } catch (SQLException ex) {
                        System.out.println(
                            "Birthday update failed: " + ex.getMessage()
                        );
                        return false;
                    }
                }

                @Override
                public boolean updateBio(String newBio) {

                    String sql =
                        "UPDATE player SET Bio = ? WHERE name = ?";

                    try (var conn = DriverManager.getConnection(DB_URL);
                         PreparedStatement stmt =
                             conn.prepareStatement(sql)) {

                        stmt.setString(1, newBio);
                        stmt.setString(2, user_ID);

                        stmt.executeUpdate();

                        profileSidebar.setBio(newBio);
                        profilePage.setBio(newBio);

                        retrievedBio = newBio;

                        System.out.println("Bio updated!");
                        return true;

                    } catch (SQLException ex) {
                        System.out.println(
                            "Bio update failed: " + ex.getMessage()
                        );
                        return false;
                    }
                }

                @Override
                public boolean changeProfilePicture() {

                    if (currentPlayerId == -1) {
                        JOptionPane.showMessageDialog(
                            frame,
                            "Unable to identify your account.",
                            "Profile Picture Error",
                            JOptionPane.ERROR_MESSAGE
                        );
                        return false;
                    }

                    try {
                        String imagePath =
                            ProfilePictureManager.chooseAndSave(
                                frame,
                                currentPlayerId
                            );

                        if (imagePath == null) {
                            return false;
                        }

                        String sql =
                            "UPDATE player SET ProfilePicture = ? "
                            + "WHERE player_id = ?";

                        try (var conn = DriverManager.getConnection(DB_URL);
                             PreparedStatement stmt =
                                 conn.prepareStatement(sql)) {

                            stmt.setString(1, imagePath);
                            stmt.setInt(2, currentPlayerId);

                            int rowsUpdated = stmt.executeUpdate();

                            if (rowsUpdated > 0) {

                                profileSidebar.setProfilePicture(imagePath);
                                profilePage.setProfilePicture(imagePath);

                                JOptionPane.showMessageDialog(
                                    frame,
                                    "Your profile picture has been updated!",
                                    "Profile Picture Updated",
                                    JOptionPane.INFORMATION_MESSAGE
                                );

                                System.out.println(
                                    "Profile picture updated!"
                                );

                                return true;
                            }
                        }

                        JOptionPane.showMessageDialog(
                            frame,
                            "Could not update your profile picture.",
                            "Profile Picture Error",
                            JOptionPane.ERROR_MESSAGE
                        );

                    } catch (IOException ex) {

                        JOptionPane.showMessageDialog(
                            frame,
                            "Unable to load or save the selected image.",
                            "Image Error",
                            JOptionPane.ERROR_MESSAGE
                        );

                        System.out.println(
                            "Profile picture error: " + ex.getMessage()
                        );

                    } catch (SQLException ex) {

                        JOptionPane.showMessageDialog(
                            frame,
                            "Unable to save your profile picture to the database.",
                            "Database Error",
                            JOptionPane.ERROR_MESSAGE
                        );

                        System.out.println(
                            "Profile picture database error: "
                            + ex.getMessage()
                        );
                    }

                    return false;
                }

                @Override
                public void logout() {
                    login.createWindow();
                    frame.dispose();
                }
            }
        );

        // REGISTER PAGES.
        pagePanel.add(postsPage, "Posts");
        pagePanel.add(profilePage, "Profile");
        pagePanel.add(friends, "Friends");
        pagePanel.add(settings, "Settings");

        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(pagePanel, BorderLayout.CENTER);
      //  mainPanel.add(rightPanel, BorderLayout.EAST);

        frame.add(mainPanel, BorderLayout.CENTER);

        // LOAD EXISTING POSTS.
        String postSqlQuery =
            "SELECT PostText, Author FROM posts ORDER BY PostID DESC";

        try (var conn = DriverManager.getConnection(DB_PostURL);
             var stmt = conn.createStatement();
             var rs = stmt.executeQuery(postSqlQuery)) {

            System.out.println("Connected to posts database");

            while (rs.next()) {

                String retrievedText = rs.getString("PostText");
                String currentUsername = rs.getString("Author");
                
                profilePage.addProfilePost(retrievedText, currentUsername);

                posts.add(
                    PostsPanel.createPostCard(retrievedText,currentUsername)
                );

                posts.add(new JLabel(" "));
            }

        } catch (SQLException ex) {
            System.out.println(
                "Post loading failed: " + ex.getMessage()
            );
        }

        

        // CREATE POST.
        postsButton.addActionListener(e -> {

            String newPost = postInput.getText().trim();

            if (newPost.isEmpty()) {
                JOptionPane.showMessageDialog(
                    frame,
                    "Please enter something before posting."
                );
                return;
            }

            try (var conn = DriverManager.getConnection(DB_PostURL);
                 PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO posts (PostText, Author) VALUES (?,?)"
                 )) {

                stmt.setString(1, newPost);
                stmt.setString(2, retrievedUsername);
                stmt.executeUpdate();

                posts.add(PostsPanel.createPostCard(newPost, retrievedUsername));
                posts.add(new JLabel(" "));

                posts.revalidate();
                posts.repaint();

                postInput.setText("");

            } catch (SQLException ex) {
                System.out.println(
                    "Post creation failed: " + ex.getMessage()
                );
            }
        });

        // APPLY APPLICATION THEME.
        UITheme.applyApplicationTheme(frame.getContentPane());

        navBar.refreshStyle();
        settings.refreshStyle();

        frame.setVisible(true);
    }


    

    // USER SEARCH.
    private static void searchUsers(
        String searchText,
        String user_ID,
        JPanel resultsPanel
    ) {

        resultsPanel.removeAll();

        String search = searchText.trim();

        if (search.isEmpty()) {
            resultsPanel.add(
                new JLabel("Please enter a username.")
            );

            resultsPanel.revalidate();
            resultsPanel.repaint();
            return;
        }

        String sql =
            "SELECT Username FROM player "
            + "WHERE Username LIKE ? COLLATE NOCASE "
            + "AND name <> ? "
            + "ORDER BY Username";

        try (var conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + search + "%");
            stmt.setString(2, user_ID);

            try (var rs = stmt.executeQuery()) {

                boolean foundUsers = false;

                while (rs.next()) {

                    String foundUsername =
                        rs.getString("Username");

                    if (foundUsername != null
                        && !foundUsername.isBlank()) {

                        JLabel usernameLabel =
                            new JLabel(foundUsername);

                        usernameLabel.setForeground(UITheme.TEXT_COLOR);

                        resultsPanel.add(usernameLabel);
                        resultsPanel.add(new JSeparator());

                        foundUsers = true;
                    }
                }

                if (!foundUsers) {
                    resultsPanel.add(
                        new JLabel("No users found.")
                    );
                }
            }

        } catch (SQLException ex) {

            System.out.println(
                "User search failed: " + ex.getMessage()
            );

            resultsPanel.add(
                new JLabel("Unable to search users.")
            );
        }

        resultsPanel.revalidate();
        resultsPanel.repaint();




        
    }
}
