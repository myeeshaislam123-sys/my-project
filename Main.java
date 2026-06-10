import util.DBConnection;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Starting Banking Application Window Engine ===");
        
        try {
            // 1. Establish background link with Oracle 10g database instance
            System.out.println("Opening server data streams...");
            DBConnection.getConnection();
            
            // 2. Safely initialize and open our new graphic user login form window
            SwingUtilities.invokeLater(() -> {
                LoginFrame viewWindow = new LoginFrame();
                viewWindow.setVisible(true); // Makes the interface physically appear on your desktop screen!
            });
            
            System.out.println("Graphical User Interface active on execution main thread.");
            
        } catch (Exception e) {
            System.err.println("Fatal Error initializing application engine instance structure:");
            e.printStackTrace();
        }
    }
}