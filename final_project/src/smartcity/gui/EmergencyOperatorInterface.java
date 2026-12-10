package smartcity.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import smartcity.ApplicationContext;
import smartcity.exception.EmergencyResponseException;
import smartcity.model.Emergency;
import smartcity.model.EmergencyStatus;

/**
 * Screen for emergency operators. An operator sees all emergencies, can search them,
 * review a reported emergency, verify it (recording its type and severity), assign an
 * available ambulance and update the status of an emergency.
 * It uses the emergency management service and the dispatch management service.
 */
public class EmergencyOperatorInterface extends BaseInterfaceFrame {
    private static final long serialVersionUID = 1L;

    private final DefaultTableModel tableModel = createEmergencyTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextArea detailsArea = createDetailsArea();
    private final JTextField searchField = new JTextField(20);
    private final JTextField typeField = new JTextField(12);
    private final JComboBox<String> severityCombo =
            new JComboBox<>(new String[] {"Low", "Medium", "High", "Critical"});
    private final JComboBox<EmergencyStatus> statusCombo = new JComboBox<>(EmergencyStatus.values());

    /**
     * @param context the application context that provides the services
     */
    public EmergencyOperatorInterface(ApplicationContext context) {
        super("Emergency Operator Interface", context);
        setSize(1050, 650);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                showSelectedDetails();
            }
        });

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(event -> refreshData());
        JButton showAllButton = new JButton("Show All");
        showAllButton.addActionListener(event -> {
            searchField.setText("");
            refreshData();
        });
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchRow.add(new JLabel("Search emergencies:"));
        searchRow.add(searchField);
        searchRow.add(searchButton);
        searchRow.add(showAllButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(createHeader("Emergency Operator Interface"), BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.SOUTH);

        JSplitPane center = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                createTitledPanel("Emergencies", new JScrollPane(table)),
                createTitledPanel("Emergency details", new JScrollPane(detailsArea)));
        center.setResizeWeight(0.55);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(buildActionPanel(), BorderLayout.SOUTH);

        refreshData();
    }

    private JPanel buildActionPanel() {
        JButton reviewButton = new JButton("Review Reported Emergency");
        reviewButton.addActionListener(event -> reviewSelected());
        JButton verifyButton = new JButton("Verify Reported Emergency");
        verifyButton.addActionListener(event -> verifySelected());
        JButton assignButton = new JButton("Assign Available Ambulance");
        assignButton.addActionListener(event -> assignAmbulance());
        JButton updateButton = new JButton("Update Emergency Status");
        updateButton.addActionListener(event -> updateStatus());

        JPanel reviewRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        reviewRow.add(reviewButton);
        reviewRow.add(new JLabel("Type:"));
        reviewRow.add(typeField);
        reviewRow.add(new JLabel("Severity:"));
        reviewRow.add(severityCombo);
        reviewRow.add(verifyButton);
        reviewRow.add(assignButton);

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusRow.add(new JLabel("New status:"));
        statusRow.add(statusCombo);
        statusRow.add(updateButton);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(reviewRow, BorderLayout.NORTH);
        panel.add(statusRow, BorderLayout.SOUTH);
        return panel;
    }

    /** Reloads the table, applying the search text, and keeps the selected emergency selected. */
    @Override
    protected void refreshData() {
        String selectedId = getSelectedValue(table, 0);
        String keyword = searchField.getText().trim();
        List<Emergency> emergencies = keyword.isEmpty()
                ? context.getEmergencyService().getAllEmergencies()
                : context.getEmergencyService().searchEmergencies(keyword);
        fillEmergencyTable(tableModel, emergencies);
        selectRowWithValue(table, 0, selectedId);
        if (table.getSelectedRow() < 0) {
            detailsArea.setText("");
        }
    }

    /** Shows the details of the selected emergency, or clears the details when nothing is selected. */
    private void showSelectedDetails() {
        String id = getSelectedValue(table, 0);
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

    /** @return the ID of the selected emergency, or null after asking the operator to select one */
    private String requireSelectedId() {
        String id = getSelectedValue(table, 0);
        if (id == null) {
            showInfo("Please select an emergency in the table first.");
        }
        return id;
    }

    private void reviewSelected() {
        String id = requireSelectedId();
        if (id == null) {
            return;
        }
        try {
            context.getDispatchService().reviewReportedEmergency(id);
            showSelectedDetails();
        } catch (EmergencyResponseException e) {
            showError(e);
        }
    }

    private void verifySelected() {
        String id = requireSelectedId();
        if (id == null) {
            return;
        }
        try {
            context.getDispatchService().verifyReportedEmergency(id, typeField.getText(),
                    (String) severityCombo.getSelectedItem());
            showInfo("Emergency " + id + " has been verified.");
            refreshData();
        } catch (EmergencyResponseException e) {
            showError(e);
        }
    }

    private void assignAmbulance() {
        String id = requireSelectedId();
        if (id == null) {
            return;
        }
        try {
            context.getDispatchService().assignAvailableAmbulance(id);
            showInfo("An ambulance has been assigned to emergency " + id + ".");
            refreshData();
        } catch (EmergencyResponseException e) {
            showError(e);
        }
    }

    private void updateStatus() {
        String id = requireSelectedId();
        if (id == null) {
            return;
        }
        try {
            context.getEmergencyService().updateEmergencyStatus(id, (EmergencyStatus) statusCombo.getSelectedItem());
            refreshData();
        } catch (EmergencyResponseException e) {
            showError(e);
        }
    }
}
