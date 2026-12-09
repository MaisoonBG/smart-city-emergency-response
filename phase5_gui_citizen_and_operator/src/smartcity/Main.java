package smartcity;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import smartcity.exception.DataStorageException;
import smartcity.gui.CitizenInterface;
import smartcity.gui.EmergencyOperatorInterface;

/**
 * Entry point. It starts the system and opens the citizen and emergency operator screens.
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
                new CitizenInterface(context).setVisible(true);
                new EmergencyOperatorInterface(context).setVisible(true);
            } catch (DataStorageException e) {
                JOptionPane.showMessageDialog(null, "The data files could not be used:\n" + e.getMessage(),
                        "Smart City Emergency Response System", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
