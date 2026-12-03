
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;

public class NavigationPanel extends JPanel {

    private JButton homeButton;
    private JButton profileButton;
    private JButton friendsButton;
    private JButton settingsButton;

    public NavigationPanel(Consumer<String> onNavigate) {

        super(new FlowLayout(FlowLayout.CENTER, 14, 12));

        setBorder(
            BorderFactory.createEmptyBorder(2, 8, 2, 8)
        );

        // Navigation buttons.
        homeButton = new JButton("Home");
        profileButton = new JButton("Profile");
        friendsButton = new JButton("Friends");
        settingsButton = new JButton("Settings");

        add(homeButton);
        add(profileButton);
        add(friendsButton);
        add(settingsButton);

        // Navigation actions.
        homeButton.addActionListener(e ->
            navigate("Posts", onNavigate, homeButton)
        );

        profileButton.addActionListener(e ->
            navigate("Profile", onNavigate, profileButton)
        );

        friendsButton.addActionListener(e ->
            navigate("Friends", onNavigate, friendsButton)
        );

        settingsButton.addActionListener(e ->
            navigate("Settings", onNavigate, settingsButton)
        );

        refreshStyle();
    }

    // Changes the page and updates the selected button.
    private void navigate(
        String page,
        Consumer<String> onNavigate,
        JButton selected
    ) {

        onNavigate.accept(page);

        if (selected == homeButton) {

            UITheme.updateNavigationStyle(
                homeButton,
                profileButton,
                friendsButton,
                settingsButton
            );

        } else if (selected == profileButton) {

            UITheme.updateNavigationStyle(
                profileButton,
                homeButton,
                friendsButton,
                settingsButton
            );

        } else if (selected == friendsButton) {

            UITheme.updateNavigationStyle(
                friendsButton,
                homeButton,
                profileButton,
                settingsButton
            );

        } else {

            UITheme.updateNavigationStyle(
                settingsButton,
                homeButton,
                profileButton,
                friendsButton
            );
        }
    }

    // Applies navigation styling.
    public void refreshStyle() {

        setBackground(new Color(20, 24, 30));

        UITheme.updateNavigationStyle(
            homeButton,
            profileButton,
            friendsButton,
            settingsButton
        );
    }
}
