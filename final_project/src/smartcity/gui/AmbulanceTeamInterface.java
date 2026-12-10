package smartcity.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import smartcity.ApplicationContext;
import smartcity.exception.EmergencyResponseException;
import smartcity.model.Emergency;
import smartcity.model.EmergencyStatus;

/**
 * Screen for ambulance teams. A team sees the emergencies and the hospitals, can check the
 * details of an emergency, update its status, select a hospital for it and confirm the
 * patient transfer. The hospital list is read from the hospital management service every time
 * the screen is refreshed, so the team always sees current hospital information before it
 * selects a hospital.
 */
public class AmbulanceTeamInterface extends BaseInterfaceFrame {
    private static final long serialVersionUID = 1L;

    private final DefaultTableModel emergencyModel = createEmergencyTableModel();
    private final JTable emergencyTable = new JTable(emergencyModel);
    private final DefaultTableModel hospitalModel = createHospitalTableModel();
    private final JTable hospitalTable = new JTable(hospitalModel);
    private final JTextArea detailsArea = createDetailsArea();
    private final JComboBox<EmergencyStatus> statusCombo = new JComboBox<>(EmergencyStatus.values());

    /**
     * @param context the application context that provides the services
     */
    public AmbulanceTeamInterface(ApplicationContext context) {
        super("Ambulance Team Interface", context);
        setSize(1100, 700);

        emergencyTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        hospitalTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        emergencyTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                showSelectedDetails();
            }
        });

        JSplitPane tables = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                createTitledPanel("Emergencies", new JScrollPane(emergencyTable)),
                createTitledPanel("Hospitals (select one for the chosen emergency)", new JScrollPane(hospitalTable)));
        tables.setResizeWeight(0.6);

        JSplitPane center = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tables,
                createTitledPanel("Emergency details", new JScrollPane(detailsArea)));
        center.setResizeWeight(0.6);

        setLayout(new BorderLayout());
        add(createHeader("Ambulance Team Interface"), BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(buildActionPanel(), BorderLayout.SOUTH);

        refreshData();
    }

    private JPanel buildActionPanel() {
        JButton detailsButton = new JButton("Check the Emergency Details");
        detailsButton.addActionListener(event -> showSelectedDetails());
        JButton updateButton = new JButton("Update Emergency Status");
        updateButton.addActionListener(event -> updateStatus());
        JButton selectButton = new JButton("Select Hospital");
        selectButton.addActionListener(event -> selectHospital());
        JButton confirmButton = new JButton("Confirm Patient Transfer");
        confirmButton.addActionListener(event -> confirmTransfer());
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(event -> refreshData());

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.add(detailsButton);
        row.add(new JLabel("New status:"));
        row.add(statusCombo);
        row.add(updateButton);
        row.add(selectButton);
        row.add(confirmButton);
        row.add(refreshButton);
        return row;
    }

    /** Reloads both tables and keeps the selected emergency and hospital selected. */
    @Override
    protected void refreshData() {
        String selectedEmergency = getSelectedValue(emergencyTable, 0);
        String selectedHospital = getSelectedValue(hospitalTable, 0);

        fillEmergencyTable(emergencyModel, context.getEmergencyService().getAllEmergencies());
        fillHospitalTable(hospitalModel, context.getHospitalService().getHospitalInformation());

        selectRowWithValue(emergencyTable, 0, selectedEmergency);
        selectRowWithValue(hospitalTable, 0, selectedHospital);
        if (emergencyTable.getSelectedRow() < 0) {
            detailsArea.setText("");
        }
    }

    /** Shows the details of the selected emergency, or clears the details when nothing is selected. */
    private void showSelectedDetails() {
        String id = getSelectedValue(emergencyTable, 0);
        if (id == null) {
            detailsArea.setText("");
            return;
        }
        try {
            Emergency emergency = context.getEmergencyService().getEmergencyDetails(id);
            detailsArea.setText(describeEmergency(emergency));
            detailsArea.setCaretPosition(0);
        } catch (EmergencyResponseException e) {
            detailsArea.setText("");
            showError(e);
        }
    }

    private void updateStatus() {
        String id = getSelectedValue(emergencyTable, 0);
        if (id == null) {
            showInfo("Please select an emergency first.");
            return;
        }
        try {
            context.getEmergencyService().updateEmergencyStatus(id, (EmergencyStatus) statusCombo.getSelectedItem());
            refreshData();
        } catch (EmergencyResponseException e) {
            showError(e);
        }
    }

    private void selectHospital() {
        String emergencyId = getSelectedValue(emergencyTable, 0);
        String hospitalId = getSelectedValue(hospitalTable, 0);
        if (emergencyId == null || hospitalId == null) {
            showInfo("Please select an emergency and a hospital first.");
            return;
        }
        try {
            Emergency emergency = context.getEmergencyService().getEmergencyDetails(emergencyId);
            context.getHospitalService().selectHospital(hospitalId, emergency);
            showInfo("Hospital " + hospitalId + " has been selected for emergency " + emergencyId + ".");
            refreshData();
            showSelectedDetails();
        } catch (EmergencyResponseException e) {
            showError(e);
        }
    }

    private void confirmTransfer() {
        String id = getSelectedValue(emergencyTable, 0);
        if (id == null) {
            showInfo("Please select an emergency first.");
            return;
        }
        try {
            context.getEmergencyService().confirmPatientTransfer(id);
            showInfo("The patient transfer for emergency " + id + " has been confirmed.");
            refreshData();
            showSelectedDetails();
        } catch (EmergencyResponseException e) {
            showError(e);
        }
    }
}
