import gui.LoginFrame;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Use system look and feel for better native integration on Kali Linux
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to default Swing look and feel
            }

            // Ensure readable default font
            UIManager.put("Table.font", new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
            UIManager.put("Label.font", new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));
            UIManager.put("Button.font", new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 13));

            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
