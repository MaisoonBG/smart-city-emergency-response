package smartcity;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import smartcity.exception.DataStorageException;
import smartcity.gui.MainMenuFrame;

/**
 * Entry point of the Smart City Emergency Response System. It loads the data files and opens
 * the main menu, from which the screens for citizens, emergency operators, ambulance teams
 * and hospital staff are opened. Run it from the project folder so that the "data" folder is found.
 */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                 | UnsupportedLookAndFeelException e) {
            // The default look and feel is used when the system one is not available.
        }

        SwingUtilities.invokeLater(() -> {
            try {
                ApplicationContext context = new ApplicationContext();
                new MainMenuFrame(context).setVisible(true);
            } catch (DataStorageException e) {
                JOptionPane.showMessageDialog(null, "The data files could not be used:\n" + e.getMessage(),
                        "Smart City Emergency Response System", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
