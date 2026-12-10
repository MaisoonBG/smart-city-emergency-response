package smartcity.gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import smartcity.ApplicationContext;

/**
 * Start screen of the system. It offers one button for each user role and opens the matching
 * interface. Closing this window ends the program.
 */
public class MainMenuFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    /**
     * @param context the application context handed to every interface that is opened
     */
    public MainMenuFrame(ApplicationContext context) {
        super("Smart City Emergency Response System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 360);
        setLocationRelativeTo(null);

        JLabel title = new JLabel("Smart City Emergency Response System", SwingConstants.CENTER);
        title.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));

        JPanel buttons = new JPanel(new GridLayout(0, 1, 10, 10));
        buttons.setBorder(BorderFactory.createEmptyBorder(10, 40, 30, 40));
        buttons.add(createOpenButton("Citizen", () -> new CitizenInterface(context)));
        buttons.add(createOpenButton("Emergency Operator", () -> new EmergencyOperatorInterface(context)));
        buttons.add(createOpenButton("Ambulance Team", () -> new AmbulanceTeamInterface(context)));
        buttons.add(createOpenButton("Hospital Staff", () -> new HospitalStaffInterface(context)));

        setLayout(new BorderLayout());
        add(title, BorderLayout.NORTH);
        add(buttons, BorderLayout.CENTER);
    }

    /**
     * Creates a button that opens a new interface window each time it is pressed.
     *
     * @param text    the button text
     * @param factory creates the interface window to open
     * @return the button
     */
    private JButton createOpenButton(String text, java.util.function.Supplier<JFrame> factory) {
        JButton button = new JButton(text);
        button.addActionListener(event -> factory.get().setVisible(true));
        return button;
    }
}
