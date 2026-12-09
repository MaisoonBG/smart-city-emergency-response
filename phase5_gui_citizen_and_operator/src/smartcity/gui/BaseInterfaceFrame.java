package smartcity.gui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import smartcity.ApplicationContext;
import smartcity.model.Ambulance;
import smartcity.model.Emergency;
import smartcity.model.Hospital;

/**
 * Common base of every screen of the presentation tier (Citizen, Emergency Operator,
 * Ambulance Team and Hospital Staff interfaces).
 *
 * It holds what all screens share, so the screens themselves only contain what is specific to
 * their role: the application context that gives access to the services, the window settings,
 * dialogs for messages and errors, the table layouts for emergencies and hospitals, and the
 * text that describes an emergency. A screen is refreshed when it is opened and each time its
 * window becomes active again, so changes made in another window become visible.
 */
public abstract class BaseInterfaceFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final String DIALOG_TITLE = "Smart City Emergency Response System";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** Gives the screen access to the logic tier. */
    protected final transient ApplicationContext context;

    /**
     * @param title   the window title
     * @param context the application context that provides the services
     */
    protected BaseInterfaceFrame(String title, ApplicationContext context) {
        super(title);
        this.context = context;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationByPlatform(true);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowActivated(WindowEvent event) {
                if (refreshOnActivation()) {
                    refreshData();
                }
            }
        });
    }

    /**
     * Reloads the information shown on the screen from the services.
     */
    protected abstract void refreshData();

    /**
     * Tells whether the screen reloads its data every time its window becomes active.
     * Screens with an edit form turn this off so that unsaved input is not overwritten.
     *
     * @return true when the screen should reload when activated
     */
    protected boolean refreshOnActivation() {
        return true;
    }

    /**
     * Creates the heading shown at the top of a screen.
     *
     * @param text the heading text
     * @return the heading label
     */
    protected JLabel createHeader(String text) {
        JLabel header = new JLabel(text, SwingConstants.CENTER);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 18f));
        header.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        return header;
    }

    /**
     * Creates a read-only text area for showing details.
     *
     * @return the text area
     */
    protected JTextArea createDetailsArea() {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        return area;
    }

    /**
     * Wraps a component in a panel with a titled border.
     *
     * @param title     the border title
     * @param component the component to wrap
     * @return the panel
     */
    protected JPanel createTitledPanel(String title, JComponent component) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Creates a table model whose cells cannot be edited.
     *
     * @param columns the column titles
     * @return the table model
     */
    protected static DefaultTableModel createReadOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /**
     * @return a read-only table model with the columns used to list emergencies; column 0 is the ID
     */
    protected static DefaultTableModel createEmergencyTableModel() {
        return createReadOnlyModel("ID", "Location", "Type", "Severity", "Patients", "Status", "Reported");
    }

    /**
     * @return a read-only table model with the columns used to list hospitals; column 0 is the ID
     */
    protected static DefaultTableModel createHospitalTableModel() {
        return createReadOnlyModel("ID", "Free beds", "Emergency capacity", "Medical specialties");
    }

    /**
     * Replaces the rows of an emergency table.
     *
     * @param model       a model made by {@link #createEmergencyTableModel()}
     * @param emergencies the emergencies to show
     */
    protected void fillEmergencyTable(DefaultTableModel model, List<Emergency> emergencies) {
        model.setRowCount(0);
        for (Emergency emergency : emergencies) {
            model.addRow(new Object[] {
                    emergency.getIncidentID(),
                    emergency.getLocation(),
                    emergency.getType() == null ? "-" : emergency.getType(),
                    emergency.getSeverity() == null ? "-" : emergency.getSeverity(),
                    emergency.getNoOfPatients(),
                    emergency.getStatus().getLabel(),
                    emergency.getDateTime().format(DATE_FORMAT)
            });
        }
    }

    /**
     * Replaces the rows of a hospital table.
     *
     * @param model     a model made by {@link #createHospitalTableModel()}
     * @param hospitals the hospitals to show
     */
    protected void fillHospitalTable(DefaultTableModel model, List<Hospital> hospitals) {
        model.setRowCount(0);
        for (Hospital hospital : hospitals) {
            model.addRow(new Object[] {
                    hospital.getHospitalID(),
                    hospital.getAvailableBeds(),
                    hospital.getEmergencyCapacity(),
                    String.join(", ", hospital.getMedicalSpecialties())
            });
        }
    }

    /**
     * Selects the table row whose cell in the given column equals a value. Nothing happens
     * when the value is null or no row matches. Used to keep the selection after a reload.
     *
     * @param table  the table
     * @param column the column to compare
     * @param value  the value to look for
     */
    protected static void selectRowWithValue(JTable table, int column, String value) {
        if (value == null) {
            return;
        }
        for (int row = 0; row < table.getRowCount(); row++) {
            if (value.equals(table.getValueAt(row, column))) {
                table.setRowSelectionInterval(row, row);
                return;
            }
        }
    }

    /**
     * @param table  the table
     * @param column the column to read
     * @return the text in the given column of the selected row, or null when no row is selected
     */
    protected static String getSelectedValue(JTable table, int column) {
        int row = table.getSelectedRow();
        return row < 0 ? null : String.valueOf(table.getValueAt(row, column));
    }

    /**
     * Builds the text that describes an emergency in full, including its ambulance and hospital.
     *
     * @param emergency the emergency to describe
     * @return the description, one detail per line
     */
    protected String describeEmergency(Emergency emergency) {
        StringBuilder text = new StringBuilder();
        text.append("Incident ID:  ").append(emergency.getIncidentID()).append('\n');
        text.append("Status:       ").append(emergency.getStatus().getLabel()).append('\n');
        text.append("Reported at:  ").append(emergency.getDateTime().format(DATE_FORMAT)).append('\n');
        text.append("Location:     ").append(emergency.getLocation()).append('\n');
        text.append("Description:  ").append(emergency.getDescription()).append('\n');
        text.append("Type:         ").append(emergency.getType() == null ? "not set" : emergency.getType()).append('\n');
        text.append("Severity:     ").append(emergency.getSeverity() == null ? "not set" : emergency.getSeverity()).append('\n');
        text.append("Patients:     ").append(emergency.getNoOfPatients()).append('\n');

        Ambulance ambulance = emergency.getAssignedAmbulance();
        if (ambulance == null) {
            text.append("Ambulance:    none assigned\n");
        } else {
            int number = context.getDispatchService().getAmbulances().indexOf(ambulance) + 1;
            text.append("Ambulance:    number ").append(number).append('\n');
        }

        Hospital hospital = emergency.getTransferredHospital();
        text.append("Hospital:     ").append(hospital == null ? "none selected" : hospital.getHospitalID());
        return text.toString();
    }

    /**
     * Shows an error dialog with the message of an exception.
     *
     * @param exception the problem to report
     */
    protected void showError(Exception exception) {
        JOptionPane.showMessageDialog(this, exception.getMessage(), DIALOG_TITLE, JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Shows an information dialog.
     *
     * @param message the text to show
     */
    protected void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, DIALOG_TITLE, JOptionPane.INFORMATION_MESSAGE);
    }
}
