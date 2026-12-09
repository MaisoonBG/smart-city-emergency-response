package smartcity.gui;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import smartcity.ApplicationContext;
import smartcity.exception.EmergencyResponseException;
import smartcity.model.Emergency;
import smartcity.model.EmergencyStatus;

/**
 * Screen for citizens. A citizen can report an emergency and, with the incident ID received
 * when reporting, check the status of that emergency.
 * It uses the emergency management service of the logic tier.
 */
public class CitizenInterface extends BaseInterfaceFrame {
    private static final long serialVersionUID = 1L;

    private final JTextField locationField = new JTextField(30);
    private final JTextArea descriptionArea = new JTextArea(5, 30);
    private final JSpinner patientsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));

    private final JTextField statusIdField = new JTextField(12);
    private final JTextArea statusResult = createDetailsArea();

    /**
     * @param context the application context that provides the services
     */
    public CitizenInterface(ApplicationContext context) {
        super("Citizen Interface", context);
        setSize(560, 420);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Report Emergency", buildReportPanel());
        tabs.addTab("Check Emergency Status", buildStatusPanel());

        setLayout(new BorderLayout());
        add(createHeader("Citizen Interface"), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    /** The citizen screen shows no list that has to be reloaded. */
    @Override
    protected void refreshData() {
        // Nothing to reload.
    }

    private JPanel buildReportPanel() {
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        JButton reportButton = new JButton("Report Emergency");
        reportButton.addActionListener(event -> reportEmergency());

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        addRow(panel, 0, "Location:", locationField);
        addRow(panel, 1, "Description:", new JScrollPane(descriptionArea));
        addRow(panel, 2, "Number of patients:", patientsSpinner);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 1;
        constraints.gridy = 3;
        constraints.anchor = GridBagConstraints.EAST;
        constraints.insets = new Insets(10, 5, 5, 5);
        panel.add(reportButton, constraints);
        return panel;
    }

    private JPanel buildStatusPanel() {
        JButton checkButton = new JButton("Check Status");
        checkButton.addActionListener(event -> checkStatus());

        JPanel inputRow = new JPanel();
        inputRow.add(new JLabel("Incident ID:"));
        inputRow.add(statusIdField);
        inputRow.add(checkButton);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.add(inputRow, BorderLayout.NORTH);
        panel.add(new JScrollPane(statusResult), BorderLayout.CENTER);
        return panel;
    }

    /** Adds a label and a component as one row of a grid bag layout. */
    private void addRow(JPanel panel, int row, String label, JComponent component) {
        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = row;
        labelConstraints.anchor = GridBagConstraints.NORTHWEST;
        labelConstraints.insets = new Insets(5, 5, 5, 5);
        panel.add(new JLabel(label), labelConstraints);

        GridBagConstraints fieldConstraints = new GridBagConstraints();
        fieldConstraints.gridx = 1;
        fieldConstraints.gridy = row;
        fieldConstraints.weightx = 1.0;
        fieldConstraints.fill = GridBagConstraints.HORIZONTAL;
        fieldConstraints.insets = new Insets(5, 5, 5, 5);
        panel.add(component, fieldConstraints);
    }

    /** Sends the report to the service and tells the citizen the incident ID. */
    private void reportEmergency() {
        try {
            Emergency emergency = context.getEmergencyService().reportEmergency(
                    locationField.getText(), descriptionArea.getText(), (Integer) patientsSpinner.getValue());
            showInfo("Your emergency was reported.\nYour incident ID is " + emergency.getIncidentID()
                    + ".\nKeep it to check the status later.");
            statusIdField.setText(emergency.getIncidentID());
            locationField.setText("");
            descriptionArea.setText("");
            patientsSpinner.setValue(1);
        } catch (EmergencyResponseException e) {
            showError(e);
        }
    }

    /** Looks up the status of the emergency whose ID was typed and shows it. */
    private void checkStatus() {
        try {
            EmergencyStatus status = context.getEmergencyService().getEmergencyStatus(statusIdField.getText());
            statusResult.setText("Emergency " + statusIdField.getText().trim().toUpperCase()
                    + " is currently: " + status.getLabel());
        } catch (EmergencyResponseException e) {
            statusResult.setText("");
            showError(e);
        }
    }
}
