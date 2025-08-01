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
package uk.chromis.administration.locations;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.apache.commons.lang.StringUtils;
import uk.chromis.custom.toggleswitch.ToggleSwitch;
import uk.chromis.administration.base.BasePanelController;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.base.FieldChecks;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.administration.KeyedData;
import uk.chromis.administration.main.Start;
import uk.chromis.pos.forms.LocalResource;

public class LocationController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public Label lblPanelName, lblSeletedTitle;
    public TabPane tpDataPane;
    public TextField txtWarehouseName, txtWarehouseDescription, txtWarehouseAddress;

    public TableView mainTable;
    public TableColumn warehouseName, warehouseDescription, warehouseAddr, defaultlocation;

    public HBox hbox;
    public StackPane spane;
    public Pane pane;
    public ToggleSwitch tswtDefault;

    private LocationInfo warehouseDetails;

    private final LocationDataLogic warehouseDataLogic = new LocationDataLogic();
    private List<LocationInfo> warehouses;
    private LocationInfo selectedWarehouse = null;

    private ObservableList<LocationInfo> warehouseData = FXCollections.observableArrayList();
    private HashMap<String, String> entries;
    private List<FieldChecks> fields;

    private ObservableList<LocationInfo> search = FXCollections.observableArrayList();
    private FilteredList<LocationInfo> filteredList;
    private SortedList<LocationInfo> sortedData;

    @Override
    public void reloadData() {
        warehouseData = FXCollections.observableArrayList(new ArrayList(warehouseDataLogic.getWarehouseList(localGuid)));
        clearSearchResults();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        //lock width & height to internal anchor
        apAnchor.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
        apAnchor.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(25));

        apAnchor.getChildren().add(actionButtons);
        actionButtons.addButtonListener(mainTable, this);

        lblPanelName.setText("");
        tswtDefault.setSelected(false);

        //Create entries for duplicate checks
        entries = new HashMap<>();
        entries.put("name", "Warehouse Name already exists \n");

        //Create fields for compulsory fields
        fields = new ArrayList<>();
        fields.add(new FieldChecks(txtWarehouseName, "No 'Warehouse Name' data entered. \n"));

        setTextListener(txtWarehouseName);
        setTextListener(txtWarehouseDescription);
        setTextListener(txtWarehouseAddress);
        setToggleListener(tswtDefault);

        buildMainTable();
        populateWarehouseTable();

        addDirtyListener();

        dirty.setValue(false);
    }

    private void buildMainTable() {
        warehouseName.setCellValueFactory(new PropertyValueFactory<>("warehouseName"));
        warehouseDescription.setCellValueFactory(new PropertyValueFactory<>("warehouseDescription"));
        warehouseAddr.setCellValueFactory(new PropertyValueFactory<>("warehouseAddr"));
        defaultlocation.setCellValueFactory(new PropertyValueFactory<>("locationImage"));

        mainTable.setItems(warehouseData);
        mainTableListener();
    }

    public void populateWarehouseFields() {
        if (mainTable.getItems().isEmpty()) {
            return;
        }

        selectedWarehouse = (mainTable.getSelectionModel().getSelectedIndex() == -1) ? (LocationInfo) mainTable.getItems().get(0)
                : (LocationInfo) mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());

        lblPanelName.setText("");
        txtWarehouseName.setText(selectedWarehouse.getWarehouseName());
        txtWarehouseDescription.setText(selectedWarehouse.getWarehouseDescription());
        txtWarehouseAddress.setText(selectedWarehouse.getWarehouseAddr());
        tswtDefault.setSelected(selectedWarehouse.isDefaultLocation());

        lblPanelName.setText(selectedWarehouse.getWarehouseName());
        dirty.setValue(false);
        actionButtons.enableAfterNewRecord(mainTable);
    }

    private void populateWarehouseTable() {
        warehouseData = FXCollections.observableArrayList(new ArrayList(warehouseDataLogic.getWarehouseList(localGuid)));
        filteredList = new FilteredList<>(warehouseData, t -> true);
        updateTable(0);
    }

    @Override
    public void addTableRow(Object o) {
        LocationInfo location = (LocationInfo) o;
        warehouseData.add(new LocationInfo(location.getWarehouseID(), location.getWarehouseName(), location.getWarehouseDescription(),
                location.getWarehouseAddr(), location.isDefaultLocation(), location.isSystemObject(), location.getSiteGuid()));

        lblSeletedTitle.setText(LocalResource.getString("lbl.warehouseTitle") + " :- " + mainTable.getItems().size() + " records");
        lblPanelName.setText(location.getWarehouseName());
        mainTable.getSelectionModel().select(mainTable.getItems().size() - 1);
        mainTable.scrollTo(mainTable.getItems().size() - 1);
        filteredList = new FilteredList<>(warehouseData, t -> true);
        updateTable(0);
    }

    @Override
    public void deleteRecord() {
        LocationInfo selectedLocation = (LocationInfo) mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());

        if (selectedLocation.isSystemObject()) {
            Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.deleteFailedContextSystem"),
                    (Stage) apAnchor.getScene().getWindow(), selectedLocation.getWarehouseName(), true);
            return;
        } else {
            if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionDelete"),
                    (Stage) apAnchor.getScene().getWindow(), selectedWarehouse.getWarehouseName(), true) == 0) {
                try {
                    if (selectedWarehouse.isDefaultLocation()) {
                        Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.deleteDefaultLocation"),
                                (Stage) apAnchor.getScene().getWindow(), selectedLocation.getWarehouseName(), true);
                    }
                    warehouseDataLogic.removeWarehouse(selectedWarehouse.getWarehouseID(), selectedWarehouse.isDefaultLocation(), selectedWarehouse.getSiteGuid());
                    resetFields();
                    populateWarehouseTable();
                } catch (BasicException e) {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.deleteFailedContext"), (Stage) apAnchor.getScene().getWindow(), true);
                }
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
                populateWarehouseFields();
                selectedRow = mainTable.getSelectionModel().getSelectedIndex();
            } else {
                lblPanelName.setText("");
            }
        }
        );
    }

    @Override
    public void newRecord() {
        if (checkDirty((Stage) apAnchor.getScene().getWindow())) {
            resetFields();
            lblPanelName.setText(LocalResource.getString("lbl.newRecord"));
            selectedWarehouse = new LocationInfo();
            tpDataPane.getSelectionModel().selectFirst();
            actionButtons.disableForNewRecord(mainTable);
            dirty.setValue(false);
        }
    }

    @Override
    public void nextRow() {
        if (checkDirty((Stage) apAnchor.getScene().getWindow())) {
            mainTable.getSelectionModel().selectBelowCell();
        }
    }

    @Override
    public void previousRow() {
        if (checkDirty((Stage) apAnchor.getScene().getWindow())) {
            mainTable.getSelectionModel().selectAboveCell();
        }
    }

    @Override
    public void refreshRecords() {
        if (checkDirty((Stage) apAnchor.getScene().getWindow())) {
            warehouseData = FXCollections.observableArrayList(new ArrayList(warehouseDataLogic.getWarehouseList(localGuid)));
            filteredList = new FilteredList<>(warehouseData, t -> true);
            mainTable.getSortOrder().clear();
            mainTable.getSelectionModel().selectFirst();
            updateTable(0);
            actionButtons.enableAfterNewRecord(mainTable);
            dirty.setValue(false);
        }
    }

    @Override
    public void resetFields() {
        txtWarehouseName.setText("");
        txtWarehouseDescription.setText("");
        txtWarehouseAddress.setText("");
        txtWarehouseName.setDisable(false);
        txtWarehouseDescription.setDisable(false);
        txtWarehouseAddress.setDisable(false);
        tswtDefault.setSelected(false);
        selectedWarehouse = new LocationInfo();
        dirty.setValue(false);
    }

    @Override
    public Boolean saveRecord() {
        if (!checkCompulsoryFields(fields, (Stage) apAnchor.getScene().getWindow())) {
            return false;
        }

        Object[] record = new Object[6];
        record[1] = txtWarehouseName.getText();
        record[2] = txtWarehouseDescription.getText();
        record[3] = txtWarehouseAddress.getText();
        record[4] = tswtDefault.isSelected();
        record[5] = selectedWarehouse.getSiteGuid();

        if (selectedWarehouse == null || selectedWarehouse.getWarehouseID() == null) {
            String id = UUID.randomUUID().toString();
            record[0] = id;
            List<KeyedData> results = warehouseDataLogic.getWarehouseFieldChecks(txtWarehouseName.getText(), (String) record[0]);
            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }

            try {
                warehouseDataLogic.warehouseInsert().exec(record);
                dirty.setValue(false);
                addTableRow(warehouseDataLogic.getWarehouse(id));
                refreshRecords();
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Save Error");
                return false;
            }
        } else {
            record[0] = selectedWarehouse.getWarehouseID();
            List<KeyedData> results = warehouseDataLogic.getWarehouseFieldChecks(txtWarehouseName.getText(), (String) record[0]);
            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }

            try {
                warehouseDataLogic.warehouseUpdate().exec(record);
                dirty.setValue(false);
                updateRow(selectedRow, warehouseDataLogic.getWarehouse(selectedWarehouse.getWarehouseID()));
                selectedRow = mainTable.getSelectionModel().getSelectedIndex();
                refreshRecords();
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
        checkDirty((Stage) apAnchor.getScene().getWindow());

        td = createTextDialog(actionButtons, "lbl.searchWarehouse");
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
                resetFields();
                ObservableList<LocationInfo> search = mainTable.getItems();
                filteredList = new FilteredList<>(search,
                        t -> StringUtils.containsIgnoreCase(t.getWarehouseName(), searchStr)
                        || StringUtils.containsIgnoreCase(t.getWarehouseDescription(), searchStr)
                        || StringUtils.containsIgnoreCase(t.getWarehouseAddr(), searchStr)
                );
                updateTable(0);
            }
        } else {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.searchParserError"), (Stage) apAnchor.getScene().getWindow(), true);
        }
    }

    @Override
    public void updateRow(Integer oldRow, Object o) {
        LocationInfo p = (LocationInfo) o;
        ObservableList<LocationInfo> tempList = FXCollections.observableArrayList();
        filteredList.forEach(f -> {
            if (f.getWarehouseID().equals(p.getWarehouseID())) {
                tempList.add(new LocationInfo(p.getWarehouseID(), p.getWarehouseName(), p.getWarehouseDescription(), p.getWarehouseAddr(),
                        p.isDefaultLocation(), p.isSystemObject(), p.getSiteGuid()));
            } else {
                tempList.add(f);
            }
        });
        filteredList = new FilteredList<>(tempList, t -> true);
        updateTable(0);
    }

    @Override
    public void topRow() {
        if (checkDirty((Stage) apAnchor.getScene().getWindow())) {
            mainTable.getSelectionModel().selectFirst();
            Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    mainTable.requestFocus();
                    mainTable.scrollTo(0);
                }
            });
        }
    }

    @Override
    public void bottomRow() {
        if (checkDirty((Stage) apAnchor.getScene().getWindow())) {
            mainTable.getSelectionModel().selectLast();
            Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    mainTable.requestFocus();
                    mainTable.scrollTo(mainTable.getItems().size() - 1);
                }
            });
        }
    }

    @Override
    public void resetFilterLists() {
        filteredList = new FilteredList<>(warehouseData, t -> true);
        sortedData = new SortedList<>(filteredList);
        sortedData.comparatorProperty().bind(mainTable.comparatorProperty());
        mainTable.setItems(sortedData);
        lblSeletedTitle.setText(LocalResource.getString("lbl.warehouseTitle") + " :- " + mainTable.getItems().size() + " records");
        mainTable.requestFocus();
        mainTable.getSelectionModel().select(0);
        mainTable.getFocusModel().focus(0);
    }

    @Override
    public void clearSearchResults() {
        filteredList = new FilteredList<>(warehouseData, t -> true);
        updateTable(0);
    }

    @Override
    public void updateTable(Integer row) {
        sortedData = new SortedList<>(filteredList);
        sortedData.comparatorProperty().bind(mainTable.comparatorProperty());
        mainTable.setItems(sortedData);
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                mainTable.requestFocus();
                mainTable.getSelectionModel().select(row);
                mainTable.getFocusModel().focus(row);
            }
        });
        lblSeletedTitle.setText(LocalResource.getString("lbl.warehouseTitle") + " :- " + mainTable.getItems().size() + " records");
    }

    @Override
    public void cancelEdit() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void enableTableView() {
        
    }

}
