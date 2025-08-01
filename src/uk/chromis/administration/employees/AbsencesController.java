/*
**    Chromis Administration  - Open Source Point of Sale
**
**    This file is part of Chromis Administration Version Chromis V1.5.4
**
**    Copyright (c) 2015-2023 Chromis & previous Openbravo POS related works   
**
**    https://www.chromis.co.uk
**   
**    Chromis POS is free software: you can redistribute it and/or modify
**    it under the terms of the GNU General Public License as published by
**    the Free Software Foundation, either version 3 of the License, or
**    (at your option) any later version.
**
**    Chromis POS is distributed in the hope that it will be useful,
**    but WITHOUT ANY WARRANTY; without even the implied warranty of
**    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
**    GNU General Public License for more details.
**
**    You should have received a copy of the GNU General Public License
**    along with Chromis POS.  If not, see <http://www.gnu.org/licenses/>
**
 */
package uk.chromis.administration.employees;

import java.net.URL;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.Initializable;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.apache.commons.validator.GenericValidator;
import uk.chromis.administration.DatabaseLogic;
import uk.chromis.administration.base.BasePanelController;
import uk.chromis.administration.base.FieldChecks;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.main.Start;
import uk.chromis.basic.BasicException;
import uk.chromis.custom.controls.ExtendedComboBox;
import uk.chromis.administration.KeyedData;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.custom.toggleswitch.ToggleSwitch;
import uk.chromis.pos.forms.LocalResource;

public class AbsencesController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public Label lblEmployeeName, lblLeaveReason, lblSeletedTitle, lblPanelName;
    public TabPane tpDataPane;
    public Tab tpReasons, tpLeaves, tpBreaks;
    public ExtendedComboBox cmbEmployee, cmdLeaveReason;
    public DatePicker dpLeaveStart, dpLeaveEnd;
    public TextArea txtAreaComments, txtAreaBreakComments;
    public TextField txtAbsenceReason, txtBreak;
    public TextField txtDays;
    public ToggleSwitch tsPaidAbsence, tsVisible;
    public StackPane tableHolder;

    public TableView<AbsencesTableInfo> mainTable = new TableView<>();
    public TableView<ReasonsTableInfo> reasonsTable = new TableView<>();
    public TableView<BreaksTableInfo> breaksTable = new TableView<>();

    public TableColumn employeeName;
    public TableColumn leaveReason;
    public TableColumn leaveStart;
    public TableColumn leaveEnd;
    public TableColumn paidLeave;
    public TableColumn leaveDays;
    public TableColumn comments;

    public TableColumn absenceReason;
    public TableColumn absencePaid;

    public TableColumn breakName;
    public TableColumn duration;
    public TableColumn visible;
    public TableColumn notes;

    public Spinner durationSpinner;

    private AbsenceDataLogic absenceDataLogic = new AbsenceDataLogic();

    private List<AbsencesTableInfo> absences;
    private List<ReasonsTableInfo> reasons;
    private List<BreaksTableInfo> breaks;
    private AbsencesTableInfo selectedAbsence = null;
    private ReasonsTableInfo selectedReason = null;
    private BreaksTableInfo selectedBreak = null;

    private ObservableList<AbsencesTableInfo> absenceData = FXCollections.observableArrayList();
    private ObservableList<ReasonsTableInfo> reasonsData = FXCollections.observableArrayList();
    private ObservableList<BreaksTableInfo> breaksData = FXCollections.observableArrayList();

    private HashMap<String, String> entries;
    private List<FieldChecks> fields;
    private final ZoneId defaultZoneId = ZoneId.systemDefault();
    private int result;
    Dialogs dialog = new Dialogs();

    private boolean absenceDirty;
    private boolean reasonsDirty;
    private boolean breaksDirty;

    @Override
    public void reloadData() {
        cmbEmployee.setItemListWithNull(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from people order by name")));
        cmdLeaveReason.setItemListWithNull(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, reason from absence_reasons order by reason")));

        absenceDirty = false;
        reasonsDirty = false;
        breaksDirty = false;
        dirty.setValue(false);
        clearSearchResults();

    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        //lock width & height to internal anchor
        apAnchor.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
        apAnchor.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(25));

        apAnchor.getChildren().add(actionButtons);
        actionButtons.addButtonListener(mainTable, this);
        actionButtons.addButtonListener(reasonsTable, this);
        actionButtons.addButtonListener(breaksTable, this);
        actionButtons.removeButton(actionButtons.btnSearch);
        actionButtons.removeButton(actionButtons.btnResetSearch);

        lblPanelName.setText("");

        //Create entries for duplicate checks
        entries = new HashMap<>();
        entries.put("name", "Absence Name already exists \n");

        //Create fields for compulsory fields
        fields = new ArrayList<>();

        if (Start.getUserRightsLevel() < 9) {
            tpDataPane.getTabs().remove(tpReasons);
            tpDataPane.getTabs().remove(tpBreaks);
        }

        cmbEmployee.setItemListWithNull(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from people order by name")));
        cmdLeaveReason.setItemListWithNull(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, reason from absence_reasons order by reason")));

        SpinnerValueFactory<Integer> valueFactoryPickup = new SpinnerValueFactory.IntegerSpinnerValueFactory(5, 120, 15, 1);
        durationSpinner.setValueFactory(valueFactoryPickup);
        durationSpinner.valueProperty().addListener((obs, oldValue, newValue)
                -> dirty.setValue(true)
        );

        buildMainTable();
        populateMainTable(new ArrayList(absenceDataLogic.getEmployeeLeavesList()));

        buildReasonsTable();
        populateReasonsTable(new ArrayList(absenceDataLogic.getAbsenceReasons()));

        buildBreaksTable();
        populateBreaksTable(new ArrayList(absenceDataLogic.getBreaks()));

        dpLeaveStart.setValue(LocalDate.now());
        dpLeaveEnd.setValue(LocalDate.now());

        cmbEmployee.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            dirty.setValue(true);
            absenceDirty = true;
        });

        cmdLeaveReason.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            dirty.setValue(true);
            absenceDirty = true;
        });

        dpLeaveStart.valueProperty().addListener(new ChangeListener<LocalDate>() {
            @Override
            public void changed(ObservableValue<? extends LocalDate> observable, LocalDate oldDate, LocalDate newDate) {
                //check if date is before system show warning
                // check if date is after end date show warning
                if (dpLeaveStart.getEditor().isFocused()) {
                    if (newDate.isBefore(LocalDate.now())) {
                        dialog.showDialog(300, 125, Dialogs.INFORMATION, LocalResource.getString("dialog.pastDate"), (Stage) apAnchor.getScene().getWindow(), true);
                    }
                    result = checkDateRelationship(dpLeaveStart.getValue(), dpLeaveEnd.getValue());
                    if (result > 0) {
                        dialog.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.startDateInvalid"), (Stage) apAnchor.getScene().getWindow(), true);
                        result = checkDateRelationship(dpLeaveStart.getValue(), dpLeaveEnd.getValue());
                    }
                    txtDays.setText((result < 0) ? String.valueOf((result * -1) + 1) : String.valueOf(result + 1));
                    dirty.setValue(true);
                    absenceDirty = true;
                }
            }
        });

        dpLeaveEnd.valueProperty().addListener(new ChangeListener<LocalDate>() {
            @Override
            public void changed(ObservableValue<? extends LocalDate> observable, LocalDate oldDate, LocalDate newDate) {
                //check if date is before system show warning
                // check if date is after end date show warning
                if (dpLeaveEnd.getEditor().isFocused()) {
                    if (newDate.isBefore(LocalDate.now())) {
                        dialog.showDialog(300, 125, Dialogs.INFORMATION, LocalResource.getString("dialog.pastDate"), (Stage) apAnchor.getScene().getWindow(), true);
                    }
                    result = checkDateRelationship(dpLeaveStart.getValue(), dpLeaveEnd.getValue());
                    if (result > 0) {
                        dialog.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.endDateInvalid"), (Stage) apAnchor.getScene().getWindow(), true);
                        result = checkDateRelationship(dpLeaveStart.getValue(), dpLeaveEnd.getValue());
                    }
                    txtDays.setText((result < 0) ? String.valueOf((result * -1) + 1) : String.valueOf(result + 1));
                    dirty.setValue(true);
                    absenceDirty = true;
                }
            }
        });

        txtAreaComments.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            dirty.setValue(true);
            absenceDirty = true;
        });

        txtAbsenceReason.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            dirty.setValue(true);
            reasonsDirty = true;
        });

        tsPaidAbsence.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            dirty.set(true);
            reasonsDirty = true;
        });

        txtBreak.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            dirty.setValue(true);
            breaksDirty = true;
        });

        tsVisible.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            dirty.set(true);
            breaksDirty = true;
        });

        txtAreaBreakComments.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            dirty.setValue(true);
            breaksDirty = true;
        });

        dpLeaveStart.focusedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (!newValue) {
                if (!GenericValidator.isDate(dpLeaveStart.getEditor().getCharacters().toString(), null)) {
                    dialog.showDialog(300, 150, Dialogs.ERROR, LocalResource.getString("dialog.inValidDate"),
                            (Stage) apAnchor.getScene().getWindow(), true);
                    dpLeaveStart.getEditor().setText(dpLeaveStart.getConverter().toString(dpLeaveStart.getValue()));
                    return;
                }
            };
        });

        dpLeaveEnd.focusedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (!newValue) {
                if (!GenericValidator.isDate(dpLeaveEnd.getEditor().getCharacters().toString(), null)) {
                    dialog.showDialog(300, 150, Dialogs.ERROR, LocalResource.getString("dialog.inValidDate"),
                            (Stage) apAnchor.getScene().getWindow(), true);
                    dpLeaveEnd.getEditor().setText(dpLeaveEnd.getConverter().toString(dpLeaveEnd.getValue()));
                    return;
                }
            };
        });

        tpDataPane.getSelectionModel().selectedItemProperty().addListener((ov, oldTab, newTab) -> {
            switch (newTab.getId()) {
                case "tpReasons":
                    mainTable.setVisible(false);
                    reasonsTable.setVisible(true);
                    breaksTable.setVisible(false);
                    break;
                case "tpBreaks":
                    mainTable.setVisible(false);
                    reasonsTable.setVisible(false);
                    breaksTable.setVisible(true);
                    break;
                case "tpLeaves":
                    mainTable.setVisible(true);
                    reasonsTable.setVisible(false);
                    breaksTable.setVisible(false);
                    break;
            }
        });

        addDirtyListener();

        tableHolder.getChildren().clear();
        tableHolder.getChildren().add(mainTable);
        tableHolder.getChildren().add(reasonsTable);
        tableHolder.getChildren().add(breaksTable);

        mainTable.setVisible(true);
        reasonsTable.setVisible(false);
        breaksTable.setVisible(false);

        absenceDirty = false;
        reasonsDirty = false;
        breaksDirty = false;
        dirty.setValue(false);
    }

    @Override
    public void checkDirty() {
        if (absenceDirty) {
            if (Dialogs.showDialog(350, 160, Dialogs.CONFIRMATION, LocalResource.getString("dialog.unsavedRecord"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
                saveRecord();
            } else {
                dirty.setValue(false);
                absenceDirty = false;
            }
        }
        if (breaksDirty) {
            if (Dialogs.showDialog(350, 160, Dialogs.CONFIRMATION, LocalResource.getString("dialog.unsavedRecord"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
                saveBreaks();
            } else {
                dirty.setValue(false);
                breaksDirty = false;
            }
        }
        if (reasonsDirty) {
            if (Dialogs.showDialog(350, 160, Dialogs.CONFIRMATION, LocalResource.getString("dialog.unsavedRecord"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
                saveReasons();
            } else {
                dirty.setValue(false);
                reasonsDirty = false;
            }
        }
    }

    private Integer calculateDirty() {
        return (absenceDirty ? 1 : 0) + (reasonsDirty ? 4 : 0) + (breaksDirty ? 4 : 0);
    }

    private int checkDateRelationship(LocalDate start, LocalDate end) {
        // - start before end
        // + start after end
        // 0 same day
        Period period = Period.between(end, start);
        return period.getDays();
    }

    private void buildMainTable() {
        employeeName.setCellValueFactory(new PropertyValueFactory<>("employee"));
        leaveReason.setCellValueFactory(new PropertyValueFactory<>("absenceReasons"));
        leaveStart.setCellValueFactory(new PropertyValueFactory<>("startdate"));
        leaveEnd.setCellValueFactory(new PropertyValueFactory<>("enddate"));
        leaveDays.setCellValueFactory(new PropertyValueFactory<>("leaveDays"));

        paidLeave.setCellValueFactory(new PropertyValueFactory<>("paidImage"));

        comments.setCellValueFactory(new PropertyValueFactory<>("notes"));

        mainTable.setItems(absenceData);

        mainTableListener();
    }

    private void populateMainTable(ArrayList list) {
        absences = list;
        absenceData.clear();
        absences.forEach((absence) -> {
            absenceData.add(new AbsencesTableInfo(absence.getId(), absence.getEmployee(), absence.getEmployeeID(), absence.getAbsenceReasons(), absence.getAbsenceReasonsId(),
                    absence.getDateStart(), absence.getDateEnd(), absence.isPaid(), absence.getNotes(), absence.getSiteGuid()));
        });
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                mainTable.requestFocus();
                mainTable.getSelectionModel().select(0);
                mainTable.getFocusModel().focus(0);
            }
        });
        lblSeletedTitle.setText(LocalResource.getString("lbl.absences") + " :- " + mainTable.getItems().size() + " records");
    }

    public void populateMainFields() {
        if (mainTable.getItems().isEmpty()) {
            return;
        }

        selectedAbsence = (mainTable.getSelectionModel().getSelectedIndex() == -1) ? (AbsencesTableInfo) mainTable.getItems().get(0)
                : (AbsencesTableInfo) mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());

        lblPanelName.setText("");
        cmbEmployee.setSelectedItem(selectedAbsence.getEmployeeID());
        cmdLeaveReason.setSelectedItem(selectedAbsence.getAbsenceReasonsId());
        txtAreaComments.setText(selectedAbsence.getNotes());
        dpLeaveStart.setValue(selectedAbsence.getDateStart().toInstant().atZone(defaultZoneId).toLocalDate());
        dpLeaveEnd.setValue(selectedAbsence.getDateEnd().toInstant().atZone(defaultZoneId).toLocalDate());
        int result = checkDateRelationship(dpLeaveStart.getValue(), dpLeaveEnd.getValue());
        txtDays.setText((result < 0) ? String.valueOf((result * -1) + 1) : String.valueOf(result + 1));
        lblPanelName.setText(selectedAbsence.getEmployee());
        dirty.setValue(false);
        absenceDirty = false;
        actionButtons.enableAfterNewRecord(mainTable);
    }

    private void buildReasonsTable() {
        absenceReason.setCellValueFactory(new PropertyValueFactory<>("absenceReasons"));
        absencePaid.setCellValueFactory(new PropertyValueFactory<>("paidImage"));

        reasonsTable.setItems(reasonsData);
        reasonsTableListener();
    }

    public void populateReasonsTable(ArrayList list) {
        reasons = list;
        reasonsData.clear();
        reasons.forEach((reason) -> {
            reasonsData.add(new ReasonsTableInfo(reason.getId(), reason.getAbsenceReasons(), reason.isPaid(), reason.getSiteGuid()));
        });
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                reasonsTable.requestFocus();
                reasonsTable.getSelectionModel().select(0);
                reasonsTable.getFocusModel().focus(0);
            }
        });
        reasonsDirty = false;
        dirty.setValue(false);
        lblSeletedTitle.setText(LocalResource.getString("lbl.reasons") + " :- " + reasonsTable.getItems().size() + " records");
    }

    public void populateReasonFields() {
        if (reasonsTable.getItems().isEmpty()) {
            return;
        }

        selectedReason = (reasonsTable.getSelectionModel().getSelectedIndex() == -1) ? (ReasonsTableInfo) reasonsTable.getItems().get(0)
                : (ReasonsTableInfo) reasonsTable.getItems().get(reasonsTable.getSelectionModel().getSelectedIndex());

        lblPanelName.setText("");
        txtAbsenceReason.setText(selectedReason.getAbsenceReasons());
        tsPaidAbsence.setSelected(selectedReason.isPaid());
        lblPanelName.setText(selectedReason.getAbsenceReasons());
        reasonsDirty = false;
        dirty.setValue(false);
        actionButtons.enableAfterNewRecord(reasonsTable);
    }

    private void buildBreaksTable() {
        breakName.setCellValueFactory(new PropertyValueFactory<>("description"));
        duration.setCellValueFactory(new PropertyValueFactory<>("duration"));
        visible.setCellValueFactory(new PropertyValueFactory<>("visibleImage"));
        notes.setCellValueFactory(new PropertyValueFactory<>("notes"));

        breaksTable.setItems(breaksData);
        breaksTableListener();
    }

    public void populateBreaksTable(ArrayList list) {
        breaks = list;
        breaksData.clear();
        breaks.forEach((b) -> {
            breaksData.add(new BreaksTableInfo(b.getId(), b.getDescription(), b.getDuration(), b.isVisible(), b.getNotes(), b.getSiteGuid()));
        });
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                breaksTable.requestFocus();
                breaksTable.getSelectionModel().select(0);
                breaksTable.getFocusModel().focus(0);
            }
        });
        breaksDirty = false;
        dirty.setValue(false);
        lblSeletedTitle.setText(LocalResource.getString("lbl.breaks") + " :- " + breaksTable.getItems().size() + " records");
    }

    public void populateBreakFields() {
        if (breaksTable.getItems().isEmpty()) {
            return;
        }

        selectedBreak = (breaksTable.getSelectionModel().getSelectedIndex() == -1) ? (BreaksTableInfo) breaksTable.getItems().get(0)
                : (BreaksTableInfo) breaksTable.getItems().get(breaksTable.getSelectionModel().getSelectedIndex());

        lblPanelName.setText("");

        txtBreak.setText(selectedBreak.getDescription());
        durationSpinner.getEditor().setText(String.valueOf(selectedBreak.getDuration()));

        tsVisible.setSelected(selectedBreak.isVisible());
        txtAreaBreakComments.setText(selectedBreak.getNotes());

        lblPanelName.setText(selectedBreak.getDescription());
        dirty.setValue(false);
        breaksDirty = false;
        actionButtons.enableAfterNewRecord(breaksTable);
    }

    public void saveReasons() {
        fields = new ArrayList<>();
        fields.add(new FieldChecks(txtAbsenceReason, "No 'Absence Reason' data entered. \n"));
        if (!checkCompulsoryFields(fields, (Stage) apAnchor.getScene().getWindow())) {
            return;
        }

        Object[] record = new Object[4];
        record[1] = txtAbsenceReason.getText();
        record[2] = tsPaidAbsence.isSelected();
        record[3] = localGuid;

        entries = new HashMap<>();
        entries.put("reason", "Absence reason already exists \n");
        List<KeyedData> results;

        try {
            if (selectedReason == null || selectedReason.getId() == null) {
                String id = UUID.randomUUID().toString();
                record[0] = id;
                results = absenceDataLogic.getReasonFieldChecks(txtAbsenceReason.getText(), (String) record[0]);
                if (!checkForDuplicateEntries(results, entries)) {
                    return;
                }
                absenceDataLogic.insertReasonRecord().exec(record);
                reasonsDirty = false;
                addTableRow(absenceDataLogic.getReason(id));
            } else {
                record[0] = selectedReason.getId();
                results = absenceDataLogic.getReasonFieldChecks(txtAbsenceReason.getText(), (String) record[0]);
                if (!checkForDuplicateEntries(results, entries)) {
                    return;
                }
                absenceDataLogic.insertReasonRecord().exec(record);
                reasonsDirty = false;
                updateRow(selectedRow, absenceDataLogic.getReason(selectedReason.getId()));
            }
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Save Error");
            return;
        }
        dirty.setValue(false);
        reasonsDirty = false;
    }

    public void saveBreaks() {
        fields = new ArrayList<>();
        fields.add(new FieldChecks(txtBreak, "No 'Description' data entered. \n"));
        if (!checkCompulsoryFields(fields, (Stage) apAnchor.getScene().getWindow())) {
            return;
        }

        Object[] record = new Object[6];
        record[1] = txtBreak.getText();
        record[2] = (Integer) durationSpinner.getValue();
        record[3] = tsVisible.isSelected();
        record[4] = txtAreaBreakComments.getText();
        record[5] = localGuid;

        entries = new HashMap<>();
        entries.put("name", "Break name already exists \n");
        List<KeyedData> results;

        try {
            if (selectedBreak.getId() == null) {
                String id = UUID.randomUUID().toString();
                record[0] = id;
                results = absenceDataLogic.getBreaksFieldChecks(txtBreak.getText(), (String) record[0]);
                if (!checkForDuplicateEntries(results, entries)) {
                    return;
                }
                absenceDataLogic.insertBreakRecord().exec(record);
                breaksDirty = false;
                addTableRow(absenceDataLogic.getBreak(id));
            } else {
                record[0] = selectedBreak.getId();
                results = absenceDataLogic.getBreaksFieldChecks(txtBreak.getText(), (String) record[0]);
                if (!checkForDuplicateEntries(results, entries)) {
                    return;
                }
                absenceDataLogic.insertBreakRecord().exec(record);
                breaksDirty = false;
                updateRow(selectedRow, absenceDataLogic.getBreak(selectedBreak.getId()));
            }
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Save Error");
            return;
        }
        dirty.setValue(false);
        breaksDirty = false;
    }

    public void reasonsTableListener() {
        reasonsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                if (reasonsDirty) {
                    if (Dialogs.showDialog(350, 160, Dialogs.CONFIRMATION, LocalResource.getString("dialog.unsavedRecord"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
                        saveReasons();
                    } else {
                        dirty.setValue(false);
                        reasonsDirty = false;
                    }
                }
                reasonsTable.requestFocus();
                reasonsTable.getFocusModel().focus(reasonsTable.getSelectionModel().getSelectedIndex());
                selectedRow = reasonsTable.getSelectionModel().getSelectedIndex();
                populateReasonFields();
            }
        }
        );
    }

    public void breaksTableListener() {
        breaksTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                if (breaksDirty) {
                    if (Dialogs.showDialog(350, 160, Dialogs.CONFIRMATION, LocalResource.getString("dialog.unsavedRecord"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
                        saveBreaks();
                    } else {
                        dirty.setValue(false);
                        breaksDirty = false;
                    }
                }
                breaksTable.requestFocus();
                breaksTable.getFocusModel().focus(breaksTable.getSelectionModel().getSelectedIndex());
                selectedRow = breaksTable.getSelectionModel().getSelectedIndex();
                populateBreakFields();
            }
        }
        );
    }

    @Override
    public void addTableRow(Object o) {
        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "tpReasons":
                ReasonsTableInfo reason = (ReasonsTableInfo) o;
                reasonsData.add(new ReasonsTableInfo(reason.getId(), reason.getAbsenceReasons(), reason.isPaid(), reason.getSiteGuid()));
                lblSeletedTitle.setText(LocalResource.getString("lbl.reasons") + " :- " + reasonsTable.getItems().size() + " records");
                lblPanelName.setText(reason.getAbsenceReasons());
                reasonsTable.getSelectionModel().select(reasonsTable.getItems().size() - 1);
                reasonsTable.scrollTo(reasonsTable.getItems().size() - 1);
                break;
            case "tpBreaks":
                BreaksTableInfo breaks = (BreaksTableInfo) o;
                breaksData.add(new BreaksTableInfo(breaks.getId(), breaks.getDescription(), breaks.getDuration(), breaks.isVisible(), breaks.getNotes(), breaks.getSiteGuid()));
                lblSeletedTitle.setText(LocalResource.getString("lbl.breaks") + " :- " + breaksTable.getItems().size() + " records");
                lblPanelName.setText(breaks.getDescription());
                breaksTable.getSelectionModel().select(breaksTable.getItems().size() - 1);
                breaksTable.scrollTo(breaksTable.getItems().size() - 1);
                break;
            case "tpLeaves":
                AbsencesTableInfo absence = (AbsencesTableInfo) o;
                absenceData.add(new AbsencesTableInfo(absence.getId(), absence.getEmployee(), absence.getEmployeeID(), absence.getAbsenceReasons(), absence.getAbsenceReasonsId(),
                        absence.getDateStart(), absence.getDateEnd(), absence.isPaid(), absence.getNotes(), absence.getSiteGuid()));
                lblSeletedTitle.setText(LocalResource.getString("lbl.absences") + " :- " + mainTable.getItems().size() + " records");
                lblPanelName.setText(absence.getEmployee());
                mainTable.getSelectionModel().select(mainTable.getItems().size() - 1);
                mainTable.scrollTo(mainTable.getItems().size() - 1);
                break;
        }
    }

    @Override
    public void deleteRecord() {
        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "tpReasons":
                if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.removeReason"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
                    ReasonsTableInfo selectedReason = (ReasonsTableInfo) reasonsTable.getItems().get(reasonsTable.getSelectionModel().getSelectedIndex());
                    try {
                        if (absenceDataLogic.reasonInUse(selectedReason.getId())) {
                            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.reasonInUse"), (Stage) apAnchor.getScene().getWindow(), true);
                            return;
                        };
                        absenceDataLogic.removeReason(selectedReason.getId(), selectedReason.getSiteGuid());
                        reasonsTable.getItems().removeAll(reasonsTable.getSelectionModel().getSelectedItems());
                        refreshRecords();
                    } catch (BasicException e) {
                        Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.deleteFailedContext"), (Stage) apAnchor.getScene().getWindow(), true);
                    }
                }
                break;
            case "tpBreaks":
                if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.removeBreak"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
                    BreaksTableInfo selectedbreak = (BreaksTableInfo) breaksTable.getItems().get(breaksTable.getSelectionModel().getSelectedIndex());
                    try {
                        if (absenceDataLogic.breakInUse(selectedBreak.getId())) {
                            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.breakInUse"), (Stage) apAnchor.getScene().getWindow(), true);
                            return;
                        };
                        absenceDataLogic.removeBreak(selectedBreak.getId(), selectedBreak.getSiteGuid());
                        breaksTable.getItems().removeAll(breaksTable.getSelectionModel().getSelectedItems());
                        refreshRecords();
                    } catch (BasicException e) {
                        Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.deleteFailedContext"), (Stage) apAnchor.getScene().getWindow(), true);
                    }
                }
                break;
            case "tpLeaves":
                AbsencesTableInfo selectedAbsence = (AbsencesTableInfo) mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
                if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionLeavesDelete"),
                        (Stage) apAnchor.getScene().getWindow(), new Object[]{selectedAbsence.getEmployee(), selectedAbsence.getStartdate(), selectedAbsence.getEnddate()}, true) == 0) {
                    try {
                        absenceDataLogic.removeLeave(selectedAbsence.getId(), selectedAbsence.getSiteGuid());
                        mainTable.getItems().removeAll(mainTable.getSelectionModel().getSelectedItems());
                        lblSeletedTitle.setText(LocalResource.getString("lbl.absences") + " :- " + mainTable.getItems().size() + " records");
                        resetFields();
                        refreshRecords();
                    } catch (BasicException e) {
                        Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.deleteFailedContext"), (Stage) apAnchor.getScene().getWindow(), true);
                    }
                }
                break;
        }
    }

    @Override
    public void mainTableListener() {
        mainTable.getSelectionModel().selectedIndexProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                if (absenceDirty) {
                    if (Dialogs.showDialog(350, 160, Dialogs.CONFIRMATION, LocalResource.getString("dialog.unsavedRecord"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
                        saveRecord();
                    } else {
                        dirty.setValue(false);
                        absenceDirty = false;
                    }
                }
                mainTable.requestFocus();
                mainTable.getFocusModel().focus(mainTable.getSelectionModel().getSelectedIndex());
                populateMainFields();
                selectedRow = mainTable.getSelectionModel().getSelectedIndex();
            } else {
                lblPanelName.setText("");
            }
        }
        );
    }

    @Override
    public void newRecord() {
        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "tpReasons":
                txtAbsenceReason.setText("");
                tsPaidAbsence.setSelected(false);
                lblPanelName.setText(LocalResource.getString("lbl.newRecord"));
                selectedReason = new ReasonsTableInfo();
                actionButtons.disableForNewRecord(reasonsTable);
                reasonsDirty = false;
                break;
            case "tpBreaks":
                txtBreak.setText("");
                txtAreaBreakComments.setText("");
                durationSpinner.getEditor().setText("15");
                tsVisible.setSelected(false);
                lblPanelName.setText(LocalResource.getString("lbl.newRecord"));
                selectedBreak = new BreaksTableInfo();
                actionButtons.disableForNewRecord(breaksTable);
                breaksDirty = false;
                break;
            case "tpLeaves":
                cmbEmployee.setSelectedItem(null);
                cmdLeaveReason.setSelectedItem(null);
                txtAreaComments.setText("");
                lblPanelName.setText(LocalResource.getString("lbl.newRecord"));
                dpLeaveStart.setValue(LocalDate.now());
                dpLeaveEnd.setValue(LocalDate.now());
                int result = checkDateRelationship(dpLeaveStart.getValue(), dpLeaveEnd.getValue());
                txtDays.setText((result < 0) ? String.valueOf((result * -1) + 1) : String.valueOf(result + 1));
                selectedAbsence = new AbsencesTableInfo();
                actionButtons.disableForNewRecord(mainTable);
                absenceDirty = false;
                break;
        }
        dirty.setValue(false);
    }

    @Override
    public void nextRow() {
        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "tpReasons":
                reasonsTable.getSelectionModel().selectBelowCell();
                break;
            case "tpBreaks":
                breaksTable.getSelectionModel().selectBelowCell();
                break;
            case "tpLeaves":
                mainTable.getSelectionModel().selectBelowCell();
                break;
        }

    }

    @Override
    public void previousRow() {
        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "tpReasons":
                reasonsTable.getSelectionModel().selectAboveCell();
                break;
            case "tpBreaks":
                breaksTable.getSelectionModel().selectAboveCell();
                break;
            case "tpLeaves":
                mainTable.getSelectionModel().selectAboveCell();
                break;
        }

    }

    @Override
    public void refreshRecords() {
        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "tpReasons":
                reasonsTable.getItems().clear();
                populateReasonsTable(new ArrayList(absenceDataLogic.getAbsenceReasons()));
                reasonsTable.getSelectionModel().selectFirst();
                actionButtons.enableAfterNewRecord(reasonsTable);
                absenceDirty = false;
                dirty.setValue(false);
                break;
            case "tpBreaks":
                breaksTable.getItems().clear();
                populateBreaksTable(new ArrayList(absenceDataLogic.getBreaks()));
                breaksTable.getSelectionModel().selectFirst();
                actionButtons.enableAfterNewRecord(breaksTable);
                absenceDirty = false;
                dirty.setValue(false);
                break;
            case "tpLeaves":
                mainTable.getItems().clear();
                populateMainTable(new ArrayList(absenceDataLogic.getEmployeeLeavesList()));
                mainTable.getSelectionModel().selectFirst();
                actionButtons.enableAfterNewRecord(mainTable);
                absenceDirty = false;
                dirty.setValue(false);
                break;
        }
    }

    @Override
    public void resetFields() {
        cmbEmployee.setSelectedItem(null);
        cmdLeaveReason.setSelectedItem(null);
        txtAreaComments.setText("");
        lblPanelName.setText("");
        selectedAbsence = new AbsencesTableInfo();
        dpLeaveStart.setValue(LocalDate.now());
        dpLeaveEnd.setValue(LocalDate.now());
        dirty.setValue(false);
        absenceDirty = false;
    }

    @Override
    public Boolean saveRecord() {
        if (tpDataPane.getSelectionModel().getSelectedItem().getId().equals("tpReasons")) {
            saveReasons();
            return false;
        }

        if (tpDataPane.getSelectionModel().getSelectedItem().getId().equals("tpBreaks")) {
            saveBreaks();
            return false;
        }

        if (cmbEmployee.getSelectedKey() == null || cmdLeaveReason.getSelectedKey() == null) {
            Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.missingEmployee"), (Stage) apAnchor.getScene().getWindow(), true);
            return false;
        }

        result = checkDateRelationship(dpLeaveStart.getValue(), dpLeaveEnd.getValue());

        if (result > 0) {
            Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.checkDates"), (Stage) apAnchor.getScene().getWindow(), true);
            return false;
        }

        Object[] record = new Object[10];
        record[1] = cmbEmployee.getSelectedKey();
        record[2] = cmbEmployee.getItem();
        record[3] = cmdLeaveReason.getSelectedKey();

        record[4] = java.sql.Date.valueOf(dpLeaveStart.getValue());
        record[5] = java.sql.Date.valueOf(dpLeaveEnd.getValue());
        record[6] = Integer.valueOf(txtDays.getText());
        record[7] = txtAreaComments.getText();
        record[8] = false;
        record[9] = localGuid;

        if (selectedAbsence == null || selectedAbsence.getId() == null) {
            String id = UUID.randomUUID().toString();
            record[0] = id;
            try {
                absenceDataLogic.insertRecord().exec(record);
                absenceDirty = false;
                addTableRow(absenceDataLogic.getAbsence(id));
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Save Error");
                return false;
            }
        } else {
            record[0] = selectedAbsence.getId();
            try {
                absenceDataLogic.updateRecord().exec(record);
                absenceDirty = false;
                updateRow(selectedRow, absenceDataLogic.getAbsence(selectedAbsence.getId()));
                selectedRow = mainTable.getSelectionModel().getSelectedIndex();
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Save Error");
                return false;
            }
        }
        dirty.setValue(false);
        absenceDirty = false;
        return true;
    }

    @Override
    public void searchRecords() {
        String searchStr = null;
        td = createTextDialog(actionButtons, "lbl.searchAbsences");
        Optional<String> result = td.showAndWait();
        if (result.isPresent()) {
            searchStr = result.get();
            if (searchStr.isBlank()) {
                return;
            }
        } else {
            return;
        }

        Pattern p;
        Matcher m;

        p = Pattern.compile("^[A-Za-z0-9-_ /&]++$");
        m = p.matcher(searchStr);
        if (m.matches()) {
            if (searchStr.length() > 0) {
                mainTable.getItems().clear();
                populateMainTable(new ArrayList(absenceDataLogic.searchAbsences("%" + searchStr + "%")));
            }
        }
    }

    @Override
    public void updateRow(Integer oldRow, Object o) {
        Integer row;
        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "tpReasons":
                ReasonsTableInfo reason = (ReasonsTableInfo) o;
                row = reasonsTable.getSelectionModel().getSelectedIndex();
                reasonsTable.getItems().set(oldRow, new ReasonsTableInfo(reason.getId(), reason.getAbsenceReasons(), reason.isPaid(), reason.getSiteGuid()));
                reasonsTable.getSelectionModel().select(row);
                break;
            case "tpBreaks":
                BreaksTableInfo breaks = (BreaksTableInfo) o;
                row = breaksTable.getSelectionModel().getSelectedIndex();
                breaksTable.getItems().set(oldRow, new BreaksTableInfo(breaks.getId(), breaks.getDescription(), breaks.getDuration(), breaks.isVisible(), breaks.getNotes(), breaks.getSiteGuid()));
                breaksTable.getSelectionModel().select(row);
                break;
            case "tpLeaves":
                AbsencesTableInfo absence = (AbsencesTableInfo) o;
                row = mainTable.getSelectionModel().getSelectedIndex();
                mainTable.getItems().set(oldRow, new AbsencesTableInfo(absence.getId(), absence.getEmployee(), absence.getEmployeeID(), absence.getAbsenceReasons(), absence.getAbsenceReasonsId(),
                        absence.getDateStart(), absence.getDateEnd(), absence.isPaid(), absence.getNotes(), absence.getSiteGuid()));
                mainTable.getSelectionModel().select(row);
                break;
        }
    }

    @Override
    public void topRow() {
        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "tpReasons":
                reasonsTable.getSelectionModel().selectFirst();
                break;
            case "tpBreaks":
                breaksTable.getSelectionModel().selectFirst();
                break;
            case "tpLeaves":
                mainTable.getSelectionModel().selectFirst();
                break;
        }
    }

    @Override
    public void bottomRow() {
        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "tpReasons":
                reasonsTable.getSelectionModel().selectLast();
                break;
            case "tpBreaks":
                breaksTable.getSelectionModel().selectLast();
                break;
            case "tpLeaves":
                mainTable.getSelectionModel().selectLast();
                break;
        }
    }

    @Override
    public void resetFilterLists() {

    }

    @Override
    public void clearSearchResults() {

    }

    @Override
    public void updateTable(Integer newRow) {

    }

    @Override
    public void cancelEdit() {
        dirty.setValue(false);
        updateTable(mainTable.getSelectionModel().getSelectedIndex());
        populateMainFields();
    }

    @Override
    public void enableTableView() {
        if (mainTable != null) {
            mainTable.setDisable(dirty.getValue());
        }
    }
}
