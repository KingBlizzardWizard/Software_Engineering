
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Image;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;

public class ProfilePictureManager {

    private ProfilePictureManager() {
        // Utility class.
    }

    // Apply application theme to the file chooser.
    private static void applyChooserTheme() {

        Color background = UITheme.PANEL_BACKGROUND;
        Color foreground = UITheme.TEXT_COLOR;
        Color accent = UITheme.ACCENT_COLOR;
        Color input = UITheme.INPUT_BACKGROUND;

        UIManager.put("Panel.background", background);
        UIManager.put("OptionPane.background", background);

        UIManager.put("Label.foreground", foreground);
        UIManager.put("Label.font",
            new Font("SansSerif", Font.PLAIN, 13));

        UIManager.put("Button.background", UITheme.BUTTON_BACKGROUND);
        UIManager.put("Button.foreground", foreground);
        UIManager.put("Button.font",
            new Font("SansSerif", Font.BOLD, 12));
        UIManager.put("Button.focus",
            accent);

        UIManager.put("List.background", input);
        UIManager.put("List.foreground", foreground);
        UIManager.put("List.selectionBackground", accent);
        UIManager.put("List.selectionForeground", background);

        UIManager.put("Tree.background", input);
        UIManager.put("Tree.foreground", foreground);
        UIManager.put("Tree.selectionBackground", accent);
        UIManager.put("Tree.selectionForeground", background);

        UIManager.put("TextField.background", input);
        UIManager.put("TextField.foreground", foreground);
        UIManager.put("TextField.caretForeground", accent);

        UIManager.put("FileChooser.background", background);
        UIManager.put("FileChooser.foreground", foreground);
        UIManager.put("FileChooser.listViewBackground", input);
        UIManager.put("FileChooser.listViewForeground", foreground);
        UIManager.put("FileChooser.listViewBorder",
            javax.swing.BorderFactory.createLineBorder(accent));

    }

    // Open chooser, validate image, and save it.
    public static String chooseAndSave(
        Component parent,
        int playerId
    ) throws IOException {

        applyChooserTheme();

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Choose a Profile Picture");
        chooser.setBackground(UITheme.PANEL_BACKGROUND);
        chooser.setFileSelectionMode(
            JFileChooser.FILES_ONLY
        );

        FileNameExtensionFilter imageFilter =
            new FileNameExtensionFilter(
                "Image Files (JPG, PNG, GIF, BMP)",
                "jpg", "jpeg", "png", "gif", "bmp"
            );

        chooser.setFileFilter(imageFilter);

        int result = chooser.showOpenDialog(parent);

        // User cancelled the file chooser.
        if (result != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        File selectedFile = chooser.getSelectedFile();

        // Verify that the selected file is a readable image.
        if (ImageIO.read(selectedFile) == null) {
            throw new IOException(
                "The selected file is not a valid image."
            );
        }

        String fileName = selectedFile.getName();
        int extensionIndex = fileName.lastIndexOf('.');

        if (extensionIndex == -1) {
            throw new IOException(
                "The image file must have an extension."
            );
        }

        String extension =
            fileName.substring(extensionIndex + 1).toLowerCase();

        // Create the storage folder if it does not exist.
        Path folder = Paths.get("profile_pictures");

        Files.createDirectories(folder);

        // Give each player their own picture file.
        String savedFileName =
            "player_" + playerId + "." + extension;

        Path destination = folder.resolve(savedFileName);

        Files.copy(
            selectedFile.toPath(),
            destination,
            StandardCopyOption.REPLACE_EXISTING
        );

        // Store a relative path in SQLite.
        return "profile_pictures/" + savedFileName;
    }
}
