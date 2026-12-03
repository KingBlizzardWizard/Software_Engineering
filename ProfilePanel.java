
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;

public class ProfilePanel extends JPanel {

    private JLabel username;
    private JLabel bio;
    private JLabel birthday;

    // Keep a reference so the picture can be updated.
    private JLabel profilePicture;

    public ProfilePanel(
        String retrievedUsername,
        String retrievedBio,
        String retrievedBirthday
    ) {
        super(new BorderLayout(5, 5));

        // Profile picture.
        JPanel picturePanel = new JPanel(new BorderLayout());
        picturePanel.setPreferredSize(new Dimension(160, 180));

        profilePicture = new JLabel("", JLabel.CENTER);

        // Load the default profile picture.
        setProfilePicture("profile.png");

        picturePanel.add(profilePicture, BorderLayout.CENTER);
        add(picturePanel, BorderLayout.NORTH);

        // Profile information.
        JPanel descriptionPanel = new JPanel(
            new GridLayout(0, 1, 0, 6)
        );

        username = new JLabel(
            retrievedUsername != null
                ? retrievedUsername : "No Username set yet!"
        );

        bio = new JLabel(
            retrievedBio != null
                ? retrievedBio : "No bio set yet!"
        );

        birthday = new JLabel(
            retrievedBirthday != null
                ? retrievedBirthday : "No birthday set yet!"
        );

        descriptionPanel.add(new JLabel("Username"));
        descriptionPanel.add(username);
        descriptionPanel.add(new JSeparator());

        descriptionPanel.add(new JLabel("Bio"));
        descriptionPanel.add(bio);
        descriptionPanel.add(new JSeparator());

        descriptionPanel.add(new JLabel("Birthday"));
        descriptionPanel.add(birthday);
        descriptionPanel.add(new JSeparator());

        descriptionPanel.setBorder(
            BorderFactory.createEmptyBorder(12, 8, 12, 8)
        );

        add(descriptionPanel, BorderLayout.CENTER);
    }

    // Load or replace the profile picture.
    public void setProfilePicture(String imagePath) {

        File imageFile = new File(imagePath);

        if (!imageFile.exists()) {
            return;
        }

        ImageIcon originalIcon = new ImageIcon(imagePath);

        Image scaledImage = originalIcon.getImage().getScaledInstance(
            140, 140, Image.SCALE_SMOOTH
        );

        profilePicture.setIcon(new ImageIcon(scaledImage));
        profilePicture.revalidate();
        profilePicture.repaint();
    }

    // Update profile information.
    public void setUsername(String value) {
        username.setText(value);
    }

    public void setBio(String value) {
        bio.setText(value);
    }

    public void setBirthday(String value) {
        birthday.setText(value);
    }

    // Retrieve displayed values.
    public String getUsernameText() {
        return username.getText();
    }

    public String getBioText() {
        return bio.getText();
    }

    public String getBirthdayText() {
        return birthday.getText();
    }
}
