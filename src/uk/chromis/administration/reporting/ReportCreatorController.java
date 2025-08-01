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

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.net.URL;
import java.nio.file.Files;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.TextFieldListCell;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.util.Callback;
import org.apache.commons.io.FileUtils;
import uk.chromis.custom.toggleswitch.ToggleSwitch;
import uk.chromis.administration.base.BasePanelController;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.base.FieldChecks;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.administration.KeyedData;
import uk.chromis.administration.main.Start;
import uk.chromis.data.loader.ConnectionFactory;
import uk.chromis.globals.IconFactory;
import uk.chromis.globals.SystemProperty;
import uk.chromis.pos.forms.LocalResource;

public class ReportCreatorController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public TableView mainTable = new TableView<>();
    public TextField txtReportName;
    public TextField dateField1;
    public TextField dateField2;
    public TextField locationField;
    public TextField categoryField;
    public TextArea txtQuery;
    public TextArea txtDescription;

    public ComboBox cmbSubReport;
    public RadioButton btnPortrait;
    public RadioButton btnLandscape;

    public ToggleSwitch tswtEnableLogo;
    public ToggleSwitch tswtEnableDates;
    public ToggleSwitch tswtEnableLocation;
    public ToggleSwitch tswtEnableCategory;
    public ToggleSwitch tswtEnableSearch;

    public ListView searchItems;

    private final ReportDataLogic reportDataLogic = new ReportDataLogic();

    private final ContextMenu listMenu = new ContextMenu();

    private final ArrayList<TableColumn> columns = new ArrayList<>();

    private HashMap<String, String> entries;
    private List<FieldChecks> fields;

    private ToggleGroup pageFormat;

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
        actionButtons.removeAllButtons();
        actionButtons.addNewButton(actionButtons.btnSave);
        actionButtons.addNewButton(actionButtons.btnCancel);

        pageFormat = new ToggleGroup();
        btnPortrait.setToggleGroup(pageFormat);
        btnLandscape.setToggleGroup(pageFormat);

        //Create entries for duplicate checks
        entries = new HashMap<>();
        entries.put("report_title", "Report name already exists \n");

        //Create fields for compulsory fields
        fields = new ArrayList<>();
        fields.add(new FieldChecks(txtReportName, "No 'Report Name' data entered. \n"));
        fields.add(new FieldChecks(txtQuery, "No 'Query' data entered. \n"));
        fields.add(new FieldChecks(txtDescription, "No 'Description' data entered. \n"));

        cmbSubReport.getItems().addAll(new ArrayList<>(reportDataLogic.getCustomSubReports()));
        ObservableList<KeyedData> comboList = FXCollections.observableArrayList();

        setTextListener(txtReportName);
        setTextAreaListener(txtQuery);
        setTextAreaListener(txtDescription);

        cmbSubReport.getSelectionModel().selectFirst();

        setComboListener(cmbSubReport);
        setToggleListener(tswtEnableLogo);

        tswtEnableDates.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            dateField1.setDisable(!newValue);
            dateField2.setDisable(!newValue);
            dirty.set(true);
        });

        tswtEnableLocation.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            locationField.setDisable(!newValue);
            dirty.set(true);
        });

        tswtEnableCategory.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            categoryField.setDisable(!newValue);
            dirty.set(true);
        });

        tswtEnableSearch.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            searchItems.setDisable(!newValue);
            dirty.set(true);
        });

        dateField1.setDisable(true);
        dateField2.setDisable(true);
        locationField.setDisable(true);
        categoryField.setDisable(true);

        searchItems.setEditable(true);
        searchItems.setDisable(true);
        searchItems.setCellFactory(TextFieldListCell.forListView());

        MenuItem addSearchItem = new MenuItem(LocalResource.getString("contextMenu.addSearchEntry", 32));
        addSearchItem.setGraphic(IconFactory.getIconImage("add24.png", 23, 23));
        listMenu.getItems().add(addSearchItem);
        addSearchItem.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                td = createTextDialog(actionButtons, "txtDialog.newSearchEntry");
                Optional<String> result = td.showAndWait();
                if (result.isPresent()) {
                    String newEntry = result.get();
                    if (newEntry.isBlank()) {
                        Dialogs.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.entryBlank"), (Stage) apAnchor.getScene().getWindow(), true);
                        return;
                    }
                    searchItems.getItems().add(newEntry);
                } else {
                }
            }
        });

        MenuItem removeSearchItem = new MenuItem(LocalResource.getString("contextMenu.deleteSearchEntry"));
        removeSearchItem.setGraphic(IconFactory.getIconImage("delete24.png", 23, 23));
        listMenu.getItems().add(removeSearchItem);
        removeSearchItem.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                searchItems.getItems().remove(searchItems.getSelectionModel().getSelectedIndex());
            }
        });
        searchItems.setContextMenu(listMenu);

        addDirtyListener();
        dirty.setValue(false);
        actionButtons.setDirty(false);
    }

    private void executeQuery(String query) {
        Connection connection = ConnectionFactory.getInstance().getConnection();

        mainTable.getColumns().clear();
        columns.clear();

        ObservableList<ObservableList> reportData = FXCollections.observableArrayList();

        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            ResultSetMetaData rsmd = rs.getMetaData();

            List<List<String>> records = new ArrayList<>();

            while (rs.next()) {
                rsmd = rs.getMetaData();
                String[] newArray = new String[rsmd.getColumnCount()];
                for (int i = 1; i <= rsmd.getColumnCount(); i++) {
                    if (rsmd.getColumnType(i) == 12) {
                        //String
                        newArray[i - 1] = (rs.getString(i) == null) ? "" : rs.getString(i);
                    } else if (rsmd.getColumnType(i) == -7) {
                        //Binary
                        newArray[i - 1] = (rs.getBoolean(i)) ? "true" : "false";
                    } else if (rsmd.getColumnType(i) == 4) {
                        //integer
                        newArray[i - 1] = String.valueOf(rs.getInt(i));
                    } else if (rsmd.getColumnType(i) == 4 || rsmd.getColumnType(i) == 3) {
                        //double or decimal
                        newArray[i - 1] = String.valueOf(rs.getDouble(i));
                    } else if (rsmd.getColumnType(i) == -4) {
                        newArray[i - 1] = "BLOB";
                    } else if (rsmd.getColumnType(i) == 93) {
                        newArray[i - 1] = (rs.getTimestamp(i) == null) ? "" : new SimpleDateFormat("yyyy.MM.dd. HH.mm.ss").format(rs.getTimestamp(i));
                    } else {
                        newArray[i - 1] = "";
                    }

                }
                records.add(Arrays.asList(newArray));
            }

            records.stream().map(dataList -> {
                ObservableList<String> row = FXCollections.observableArrayList();
                dataList.forEach(rowData -> {
                    row.add(rowData);
                });
                return row;
            }).forEachOrdered(row -> {
                reportData.add(row);
            });

            TableColumn cl = null;
            for (int i = 0; i <= rsmd.getColumnCount() - 1; i++) {

                cl = new TableColumn(rsmd.getColumnName(i + 1));
                final int k = i;
                cl.setCellFactory(TextFieldTableCell.<String>forTableColumn());
                cl.getStyleClass().add("left");
                cl.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<ObservableList, String>, ObservableValue<String>>() {
                    public ObservableValue<String> call(TableColumn.CellDataFeatures<ObservableList, String> param) {
                        return new SimpleStringProperty(param.getValue().get(k).toString());
                    }
                });
                columns.add(cl);
            }
            mainTable.getColumns().addAll(columns);
            mainTable.setItems(reportData);

        } catch (SQLException ex) {
            Dialogs.showDialog(500, 250, Dialogs.WARNING, LocalResource.getString("dialog.queryError"),
                    (Stage) actionButtons.getScene().getWindow(), ex.toString(), true);
            System.out.println(ex);
        }
    }

    public void testQuery() {
        String query = txtQuery.getText();;
        if (query.toLowerCase().contains("delete") || query.toLowerCase().contains("truncate")
                || query.toLowerCase().contains("drop") || query.toLowerCase().contains("insert")
                || query.toLowerCase().contains("replace") || query.toLowerCase().contains("update")
                || query.toLowerCase().contains("create") || query.toLowerCase().contains("alter")
                || query.toLowerCase().contains("rename") || query.toLowerCase().contains("grant")
                || query.toLowerCase().contains("revoke")) {

            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.badQuery"),
                    (Stage) actionButtons.getScene().getWindow(), true);
            return;
        }
        executeQuery(query);
    }

    @Override
    public void clearSearchResults() {

    }

    @Override
    public void addTableRow(Object o) {
    }

    @Override
    public void deleteRecord() {
    }

    @Override
    public void mainTableListener() {
    }

    @Override
    public void newRecord() {
    }

    @Override
    public void nextRow() {
    }

    @Override
    public void previousRow() {
    }

    @Override
    public void refreshRecords() {
    }

    @Override
    public void resetFields() {
        txtReportName.setText("");
        txtQuery.setText("");
        txtDescription.setText("");
        dateField1.setText("");
        dateField2.setText("");
        locationField.setText("");
        categoryField.setText("");
        searchItems.setDisable(true);
        cmbSubReport.getSelectionModel().selectFirst();
        tswtEnableLogo.setSelected(false);
        tswtEnableDates.setSelected(false);
        tswtEnableLocation.setSelected(false);
        tswtEnableCategory.setSelected(false);
        tswtEnableSearch.setSelected(false);
        btnPortrait.setSelected(true);
        searchItems.getItems().clear();
        mainTable.getColumns().clear();
        columns.clear();
        dirty.setValue(false);
    }

    @Override
    public void resetFilterLists() {
    }

    @Override
    public Boolean saveRecord() {
        if (!checkCompulsoryFields(fields, (Stage) apAnchor.getScene().getWindow())) {
            return false;
        }

        if (!Pattern.matches("^[a-zA-Z].[a-zA-Z0-9]+", txtReportName.getText())) {
            Dialogs.showDialog(400, 150, Dialogs.ERROR, LocalResource.getString("dialog.fileNameError"), (Stage) apAnchor.getScene().getWindow(), true);
            return false;
        }

        Object[] record = new Object[8];

        try {
            record[0] = "creport" + reportDataLogic.getNextCustomReportIndex();
        } catch (BasicException ex) {
            String id = UUID.randomUUID().toString();
            record[0] = id;
        }

        record[1] = cmbSubReport.getValue();
        record[2] = txtReportName.getText();
        record[3] = "/reports/mysql/" + txtReportName.getText();
        record[4] = tswtEnableSearch.isSelected();
        record[5] = tswtEnableDates.isSelected();
        record[6] = tswtEnableCategory.isSelected();
        record[7] = tswtEnableLocation.isSelected();

        List<KeyedData> results = reportDataLogic.getReportFieldChecks(txtReportName.getText(), (String) record[0]);
        if (!checkForDuplicateEntries(results, entries)) {
            return false;
        }
        try {
            reportDataLogic.reportInsert().exec(record);

            String currenPath = System.getProperty("user.dir");
            File newBS = new File(currenPath + "/reports/mysql/" + txtReportName.getText() + ".bs");
            File bsSource = new File(currenPath + "/reports/templates/template_header.bs");

            File jrxmlSource;
            if (btnPortrait.isSelected()) {
                if (tswtEnableDates.isSelected()) {
                    jrxmlSource = new File(currenPath + "/reports/templates/template_portrait.jrxml");
                } else {
                    jrxmlSource = new File(currenPath + "/reports/templates/template_portrait_nodates.jrxml");
                }
            } else {
                if (tswtEnableDates.isSelected()) {
                    jrxmlSource = new File(currenPath + "/reports/templates/template_landscape.jrxml");
                } else {
                    jrxmlSource = new File(currenPath + "/reports/templates/template_landscape_nodates.jrxml");
                }
            }
            File jrxmlDest = new File(currenPath + "/reports/mysql/" + txtReportName.getText() + ".jrxml");
            File bsDest = new File(currenPath + "/reports/mysql/" + txtReportName.getText() + ".bs");
            try {
                FileUtils.copyFile(jrxmlSource, jrxmlDest);
                // FileUtils.copyFile(bsSource, bsDest);
                String actual = Files.readString(bsSource.toPath());

                FileWriter myWriter = new FileWriter(currenPath + "/reports/mysql/" + txtReportName.getText() + ".bs");
                myWriter.write(actual);
                myWriter.write("report.setReport(\"/reports/mysql/" + txtReportName.getText() + "\");\n\n");

                myWriter.write("report.setQuery(\"");

                String[] queryArray = txtQuery.getText().split("\\n", -1);
                for (int i = 0; i < queryArray.length; i++) {
                    if (i == 0) {
                        myWriter.write(queryArray[i] + " \"\n");
                    } else {
                        if (queryArray[i].trim().length() != 0) {
                            myWriter.write("               + \"" + queryArray[i] + " \"");
                            if (i < queryArray.length - 1) {
                                myWriter.write(" \n");
                            }
                        }
                    }
                }
                myWriter.write(");\n\n");

                if (tswtEnableDates.isSelected()) {
                    myWriter.write("report.addDateParameter(\"" + dateField1.getText() + "\");\n");
                    myWriter.write("report.addDateParameter(\"" + dateField2.getText() + "\");\n\n");
                }

                if (tswtEnableLocation.isSelected()) {
                    myWriter.write("report.setLocation(\"" + locationField.getText() + "\");\n\n");
                }

                if (tswtEnableCategory.isSelected()) {
                    myWriter.write("report.setCategory(\"" + categoryField.getText() + "\");\n\n");
                }

                if (tswtEnableSearch.isSelected()) {
                    searchItems.getItems().forEach(t -> {
                        try {
                            myWriter.write("report.addSearchField(\"" + t.toString() + "\");\n");
                        } catch (IOException ex) {
                            Logger.getLogger(ReportCreatorController.class.getName()).log(Level.SEVERE, null, ex);
                        }
                    });
                    myWriter.write("\n");

                }

                if (tswtEnableLogo.isSelected()) {
                    myWriter.write("report.includeLogo(true);\n\n");
                }
                myWriter.write("report;\n\n");
                myWriter.close();

                String language = new Locale(SystemProperty.USERLANGUAGE).toString();

                String propertiesFileLocation = System.getProperty("user.dir") + "/locales/chromisadmin_" + language + ".properties";
                File f = new File(propertiesFileLocation);
                if (!f.exists() && !f.isDirectory()) {
                    propertiesFileLocation = System.getProperty("user.dir") + "/locales/chromisadmin.properties";
                }

                FileOutputStream fos = new FileOutputStream(propertiesFileLocation, true);
                String description = "\ndescription." + record[0] + "=" + txtDescription.getText();
                fos.write(description.getBytes());
                fos.close();

                resetFields();
            } catch (IOException ex) {
                Logger.getLogger(ReportCreatorController.class.getName()).log(Level.SEVERE, null, ex);
            }

            dirty.setValue(false);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Save Error");
            return false;
        }

        dirty.setValue(false);
        return true;
    }

    @Override
    public void searchRecords() {

    }

    @Override
    public void updateRow(Integer oldRow, Object o) {
    }

    @Override
    public void topRow() {
    }

    @Override
    public void bottomRow() {
    }

    @Override
    public void updateTable(Integer newRow) {

    }

    @Override
    public void cancelEdit() {
        resetFields();
        dirty.setValue(false);
    }

    @Override
    public void enableTableView() {
    }

}
