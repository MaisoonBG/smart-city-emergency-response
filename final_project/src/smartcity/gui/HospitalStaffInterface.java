package smartcity.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import smartcity.ApplicationContext;
import smartcity.exception.EmergencyResponseException;
import smartcity.model.Hospital;

/**
 * Screen for hospital staff (hospital attendants). Staff pick a hospital from the list and
 * update its free beds, emergency capacity and medical specialties. The hospital list can
 * be searched by hospital ID or specialty.
 * It uses the hospital management service.
 */
public class HospitalStaffInterface extends BaseInterfaceFrame {
    private static final long serialVersionUID = 1L;

    private final DefaultTableModel tableModel = createHospitalTableModel();
    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField(20);
    private final JSpinner bedsSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 1));
    private final JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 1));
    private final JTextField specialtiesField = new JTextField(30);

    /**
     * @param context the application context that provides the services
     */
    public HospitalStaffInterface(ApplicationContext context) {
        super("Hospital Staff Interface", context);
        setSize(900, 560);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillFormFromSelection();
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
        searchRow.add(new JLabel("Search by ID or specialty:"));
        searchRow.add(searchField);
        searchRow.add(searchButton);
        searchRow.add(showAllButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(createHeader("Hospital Staff Interface"), BorderLayout.NORTH);
        top.add(searchRow, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(createTitledPanel("Hospitals", new JScrollPane(table)), BorderLayout.CENTER);
        add(buildFormPanel(), BorderLayout.SOUTH);

        refreshData();
    }

    private JPanel buildFormPanel() {
        JButton updateButton = new JButton("Update Hospital Information");
        updateButton.addActionListener(event -> updateHospital());

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.add(new JLabel("Free beds:"));
        row.add(bedsSpinner);
        row.add(new JLabel("Emergency capacity:"));
        row.add(capacitySpinner);
        row.add(new JLabel("Specialties (comma separated):"));
        row.add(specialtiesField);
        row.add(updateButton);
        return createTitledPanel("Selected hospital", row);
    }

    /**
     * The edit form holds unsaved input, so the screen is not reloaded automatically
     * when its window becomes active; it reloads when opened, searched or updated.
     */
    @Override
    protected boolean refreshOnActivation() {
        return false;
    }

    /** Reloads the table, applying the search text, and keeps the selected hospital selected. */
    @Override
    protected void refreshData() {
        String selectedId = getSelectedValue(table, 0);
        String keyword = searchField.getText().trim();
        List<Hospital> hospitals = keyword.isEmpty()
                ? context.getHospitalService().getHospitalInformation()
                : context.getHospitalService().searchHospitals(keyword);
        fillHospitalTable(tableModel, hospitals);
        selectRowWithValue(table, 0, selectedId);
    }

    /** Copies the values of the selected hospital into the edit form. */
    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        bedsSpinner.setValue(tableModel.getValueAt(row, 1));
        capacitySpinner.setValue(tableModel.getValueAt(row, 2));
        specialtiesField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
    }

    /** Sends the values of the edit form to the service. */
    private void updateHospital() {
        String id = getSelectedValue(table, 0);
        if (id == null) {
            showInfo("Please select a hospital in the table first.");
            return;
        }
        List<String> specialties = new ArrayList<>();
        for (String part : specialtiesField.getText().split(",")) {
            if (!part.isBlank()) {
                specialties.add(part.trim());
            }
        }
        try {
            context.getHospitalService().updateHospitalInformation(id,
                    (Integer) bedsSpinner.getValue(), (Integer) capacitySpinner.getValue(), specialties);
            showInfo("Hospital " + id + " has been updated.");
            refreshData();
        } catch (EmergencyResponseException e) {
            showError(e);
        }
    }
}
