import com.ui.LoginWindow;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * The main class for the Finance Management System.
 * This class sets the Look and Feel and launches the application's 
 * entry point (the LoginWindow) on the Event Dispatch Thread (EDT).
 */
public class Main {
    public static void main(String[] args) {
        // 1. Set the professional Look and Feel (Nimbus)
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            // This happens if the Nimbus L&F isn't available, but the program can still run.
            System.err.println("Could not set Nimbus L&F. Using default. Error: " + e.getMessage());
        }

        // 2. Start the application on the Event Dispatch Thread (EDT).
        // All Swing UI work MUST be done on the EDT for thread safety.
        SwingUtilities.invokeLater(() -> {
            // The application starts by creating and showing the LoginWindow.
            new LoginWindow();
        });
    }
}