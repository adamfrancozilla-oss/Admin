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
package uk.chromis.administration.reporting;

import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.ResourceBundle;
import java.util.UUID;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import uk.chromis.administration.base.BasePanelController;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.base.FieldChecks;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.custom.controls.ExtendedComboBox;
import uk.chromis.administration.KeyedData;
import uk.chromis.administration.main.Start;
import uk.chromis.pos.forms.LocalResource;

public class CustomQueryController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public TableView<QueryDefinitionInfo> mainTable = new TableView<>();
    public TextField txtCustomName;
    public TextArea txtQuery;

    public TableColumn reportSection;
    public TableColumn reportName;
    public TableColumn queryName;
    public TableColumn query;

    public ExtendedComboBox cmbReport;
    public ComboBox cmbSubReport;

    private ReportDataLogic reportDataLogic = new ReportDataLogic();

    private ObservableList<ReportDefinitionInfo> reportsData = FXCollections.observableArrayList();

    private ObservableList<QueryDefinitionInfo> queryData = FXCollections.observableArrayList();

    private List<QueryDefinitionInfo> queries;
    private QueryDefinitionInfo selectedReport = null;

    private HashMap<String, String> entries;
    private List<FieldChecks> fields;

    @Override
    public void reloadData() {

    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        //lock width & height to internal anchor
        apAnchor.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
        apAnchor.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(25));

        apAnchor.getChildren().add(actionButtons);
        actionButtons.addButtonListener(mainTable, this);

        actionButtons.removeButton(actionButtons.btnSearch);
        actionButtons.removeButton(actionButtons.btnResetSearch);

        //Create entries for duplicate checks
        entries = new HashMap<>();
        entries.put("query_name", "Query name already exists \n");

        //Create fields for compulsory fields
        fields = new ArrayList<>();
        fields.add(new FieldChecks(txtCustomName, "No 'Query Name' data entered. \n"));
        fields.add(new FieldChecks(txtQuery, "No 'Query ' data entered. \n"));

        cmbSubReport.getItems().addAll(new ArrayList<>(reportDataLogic.getCustomSubReports()));
        ObservableList<KeyedData> comboList = FXCollections.observableArrayList();

        cmbSubReport.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            if (nw != null) {
                reportsData = reportDataLogic.getCustomAllReports(nw.toString());
                cmbReport.getItems().clear();

                reportDataLogic.getCustomAllReports(nw.toString()).forEach(r -> {
                    cmbReport.getItems().add(new KeyedData(r.getId(), r.getReportName()));
                });

                Comparator<ReportDefinitionInfo> comparator = Comparator.comparing(ReportDefinitionInfo::getReportName);
                FXCollections.sort(reportsData, comparator);

                comboList.clear();
                reportsData.forEach(t -> {
                    comboList.add(new KeyedData(t.getId(), t.getReportName()));
                });

                cmbReport.setItemList(comboList);
                cmbReport.getSelectionModel().selectFirst();
                dirty.setValue(true);
            }
        });

        buildMainTable();
        populateQueryTable(new ArrayList(reportDataLogic.getAllQueries()));

        setTextListener(txtCustomName);
        setTextAreaListener(txtQuery);
        setComboListener(cmbReport);

        addDirtyListener();
        cmbSubReport.getSelectionModel().selectFirst();
        dirty.setValue(false);
        actionButtons.setDirty(false);

    }

    private void buildMainTable() {
        reportSection.setCellValueFactory(new PropertyValueFactory<>("reportSection"));
        reportName.setCellValueFactory(new PropertyValueFactory<>("reportTitle"));
        queryName.setCellValueFactory(new PropertyValueFactory<>("queryName"));
        query.setCellValueFactory(new PropertyValueFactory<>("query"));

        mainTable.setItems(queryData);
        mainTableListener();
    }

    public void populateReportFields() {
        if (mainTable.getItems().isEmpty()) {
            return;
        }

        selectedReport = (mainTable.getSelectionModel().getSelectedIndex() == -1) ? (QueryDefinitionInfo) mainTable.getItems().get(0)
                : (QueryDefinitionInfo) mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
        txtCustomName.setText(selectedReport.getQueryName());
        txtQuery.setText(selectedReport.getQuery());
        cmbSubReport.getSelectionModel().select(selectedReport.getSectionName());

        cmbReport.setSelectedItem(selectedReport.getReportId());
        dirty.setValue(false);
        actionButtons.enableAfterNewRecord(mainTable);
    }

    private void populateQueryTable(ArrayList list) {
        queries = list;
        queryData.clear();;
        queries.forEach((q) -> {
            queryData.add(new QueryDefinitionInfo(q.getId(), q.getSectionName(), q.getReportId(), q.getReportTitle(), q.getQueryName(), q.getQuery()));
        });
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                mainTable.requestFocus();
                mainTable.getSelectionModel().select(0);
                mainTable.getFocusModel().focus(0);
            }
        });
    }

    @Override
    public void clearSearchResults() {

    }

    @Override
    public void addTableRow(Object o) {
        QueryDefinitionInfo q = (QueryDefinitionInfo) o;
        queryData.add(new QueryDefinitionInfo(q.getId(), q.getSectionName(), q.getReportId(), q.getReportTitle(), q.getQueryName(), q.getQuery()));
        mainTable.getSelectionModel().select(mainTable.getItems().size() - 1);
        mainTable.scrollTo(mainTable.getItems().size() - 1);
    }

    @Override
    public void deleteRecord() {
        QueryDefinitionInfo selectedReport = (QueryDefinitionInfo) mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
        if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionDelete"),
                (Stage) apAnchor.getScene().getWindow(), "Query - " + selectedReport.getQueryName(), true) == 0) {
            try {
                reportDataLogic.removeCustomQuery(selectedReport.getId());
                resetFields();
                mainTable.getItems().removeAll(mainTable.getSelectionModel().getSelectedItems());
            } catch (BasicException e) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.deleteFailedContext"), (Stage) apAnchor.getScene().getWindow(), true);
            }
        }
    }

    @Override
    public void mainTableListener() {
        mainTable.getSelectionModel().selectedIndexProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                checkDirty();
                mainTable.requestFocus();
                mainTable.getFocusModel().focus(mainTable.getSelectionModel().getSelectedIndex());
                populateReportFields();
                selectedRow = mainTable.getSelectionModel().getSelectedIndex();

            }
        }
        );
    }

    @Override
    public void newRecord() {
        resetFields();
        selectedReport = new QueryDefinitionInfo();
        actionButtons.disableForNewRecord(mainTable);
        dirty.setValue(false);

    }

    @Override
    public void nextRow() {
        mainTable.getSelectionModel().selectBelowCell();
        checkDirty();
    }

    @Override
    public void previousRow() {
        mainTable.getSelectionModel().selectAboveCell();
    }

    @Override
    public void refreshRecords() {
        mainTable.getItems().clear();
        populateQueryTable(new ArrayList(reportDataLogic.getAllQueries()));
        mainTable.getSelectionModel().selectFirst();
        actionButtons.enableAfterNewRecord(mainTable);
        dirty.setValue(false);
    }

    @Override
    public void resetFields() {
        txtCustomName.setText("");
        txtQuery.setText("");
        cmbSubReport.getSelectionModel().selectFirst();
        dirty.setValue(false);
    }

    @Override
    public void resetFilterLists() {
        populateReportFields();
    }

    @Override
    public Boolean saveRecord() {
        if (!checkCompulsoryFields(fields, (Stage) apAnchor.getScene().getWindow())) {
            return false;
        }

        Object[] record = new Object[5];
        record[1] = cmbSubReport.getValue();
        record[2] = cmbReport.getSelectedKey();
        record[3] = txtCustomName.getText();
        record[4] = txtQuery.getText();

        if (selectedReport == null || selectedReport.getId() == null) {
            String id = UUID.randomUUID().toString();
            record[0] = id;

            List<KeyedData> results = reportDataLogic.getQueryFieldChecks(txtCustomName.getText(), (String) record[0]);
            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }
            try {
                reportDataLogic.customQueryInsert().exec(record);
                dirty.setValue(false);
                addTableRow(reportDataLogic.getCustomQuery(id));
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Save Error");
                return false;
            }
        } else {
            record[0] = selectedReport.getId();
            List<KeyedData> results = reportDataLogic.getQueryFieldChecks(txtCustomName.getText(), (String) record[0]);
            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }

            try {
                reportDataLogic.customQueryUpdate().exec(record);
                dirty.setValue(false);
                updateRow(selectedRow, reportDataLogic.getCustomQuery(selectedReport.getId()));
                selectedRow = mainTable.getSelectionModel().getSelectedIndex();
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Save Error");
                return false;
            }
        }
        dirty.setValue(false);
        return true;
    }

    @Override
    public void searchRecords() {

    }

    @Override
    public void updateRow(Integer oldRow, Object o) {
        QueryDefinitionInfo q = (QueryDefinitionInfo) o;
        Integer row = mainTable.getSelectionModel().getSelectedIndex();
        mainTable.getItems().set(oldRow, new QueryDefinitionInfo(q.getId(), q.getSectionName(), q.getReportId(), q.getReportTitle(), q.getQueryName(), q.getQuery()));
        mainTable.getSelectionModel().select(row);
    }

    @Override
    public void topRow() {
        mainTable.getSelectionModel().selectFirst();
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                mainTable.requestFocus();
                mainTable.scrollTo(0);
            }
        });
    }

    @Override
    public void bottomRow() {
        mainTable.getSelectionModel().selectLast();
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                mainTable.requestFocus();
                mainTable.scrollTo(mainTable.getItems().size() - 1);
            }
        });
    }

    @Override
    public void updateTable(Integer newRow) {

    }

    @Override
    public void cancelEdit() {
        resetFields();
        populateReportFields();
        dirty.setValue(false);

    }

    @Override
    public void enableTableView() {
        if (mainTable != null) {
            mainTable.setDisable(dirty.getValue());
        }
    }

}
