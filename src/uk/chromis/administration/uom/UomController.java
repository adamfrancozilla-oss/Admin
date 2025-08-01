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
package uk.chromis.administration.uom;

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
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import uk.chromis.administration.base.BasePanelController;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.base.FieldChecks;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.administration.KeyedData;
import uk.chromis.administration.main.Start;
import uk.chromis.pos.forms.LocalResource;

public class UomController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public Label lblPanelName;
    public Label lblSeletedTitle;
    public TabPane tpDataPane;
    public TextField txtUomCode;
    public TextField txtUomFactor;
    public TextField txtUomDescription;

    public TableView mainTable;
    public TableColumn uomCode;
    public TableColumn uomDescription;
    public TableColumn uomFactor;

    private UomInfo uomDetails;

    private final UomDataLogic uomDataLogic = new UomDataLogic();
    private List<UomInfo> uomcodes;
    private UomInfo selectedUom = null;

    private ObservableList<UomInfo> uomData = FXCollections.observableArrayList();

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

        lblPanelName.setText("");

        //Create entries for duplicate checks
        entries = new HashMap<>();
        entries.put("uomcode", "UOM code already exists \n");
        entries.put("uomdescription", "UOM description already exists \n");

        //Create fields for compulsory fields
        fields = new ArrayList<>();
        fields.add(new FieldChecks(txtUomCode, "No 'UOM Code' data entered. \n"));
        fields.add(new FieldChecks(txtUomDescription, "No 'Description' data entered. \n"));
        fields.add(new FieldChecks(txtUomFactor, LocalResource.getString("lbl.uomFactor"), "UOM Factor can not be 0.00 or less. \n", "<=", 0.00));

        setTextListener(txtUomCode);
        setTextListener(txtUomDescription);
        enableNumericWithDecimal(txtUomFactor);

        buildMainTable();
        populateUomTable(new ArrayList(uomDataLogic.getUomList()));

        addDirtyListener();
        dirty.setValue(false);

    }

    private void buildMainTable() {
        uomCode.setCellValueFactory(new PropertyValueFactory<>("uomCode"));
        uomDescription.setCellValueFactory(new PropertyValueFactory<>("uomDescription"));
        uomFactor.setCellValueFactory(new PropertyValueFactory<>("uomFactor"));
        mainTable.setItems(uomData);
        mainTableListener();
    }

    public void populateUomFields() {
        if (mainTable.getItems().isEmpty()) {
            return;
        }

        selectedUom = (mainTable.getSelectionModel().getSelectedIndex() == -1) ? (UomInfo) mainTable.getItems().get(0)
                : (UomInfo) mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());

        lblPanelName.setText("");
        txtUomCode.setText(selectedUom.getUomCode());
        txtUomDescription.setText(selectedUom.getUomDescription());
        txtUomFactor.setText(localeString(selectedUom.getUomFactor()));

        txtUomCode.setDisable(selectedUom.isSystemObject());
        txtUomDescription.setDisable(selectedUom.isSystemObject());
        txtUomFactor.setDisable(selectedUom.isSystemObject());
        lblPanelName.setText(selectedUom.getUomCode());
        dirty.setValue(false);
        actionButtons.enableAfterNewRecord(mainTable);
    }

    private void populateUomTable(ArrayList list) {
        uomcodes = list;
        uomData.clear();;
        uomcodes.forEach((uom) -> {
            uomData.add(new UomInfo(uom.getUomID(), uom.getUomCode(), uom.getUomDescription(), uom.getUomFactor(), uom.isSystemObject(), uom.getSiteGuid()));
        });
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                mainTable.requestFocus();
                mainTable.getSelectionModel().select(0);
                mainTable.getFocusModel().focus(0);
            }
        });
        lblSeletedTitle.setText(LocalResource.getString("lbl.uomTitle") + " :- " + mainTable.getItems().size() + " records");
    }

    @Override
    public void addTableRow(Object o) {
        UomInfo uom = (UomInfo) o;
        uomData.add(new UomInfo(uom.getUomID(), uom.getUomCode(), uom.getUomDescription(), uom.getUomFactor(), uom.isSystemObject(), uom.getSiteGuid()));
        lblSeletedTitle.setText(LocalResource.getString("lbl.uomTitle") + " :- " + mainTable.getItems().size() + " records");
        lblPanelName.setText(uom.getUomCode());
        mainTable.getSelectionModel().select(mainTable.getItems().size() - 1);
        mainTable.scrollTo(mainTable.getItems().size() - 1);
    }

    @Override
    public void deleteRecord() {
        UomInfo selectedUom = (UomInfo) mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
        if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionDelete"),
                (Stage) apAnchor.getScene().getWindow(), selectedUom.getUomCode() + " - " + selectedUom.getUomDescription(), true) == 0) {
            try {
                uomDataLogic.removeUom(selectedUom.getUomID(), selectedUom.getSiteGuid());
                mainTable.getItems().removeAll(mainTable.getSelectionModel().getSelectedItems());
                lblSeletedTitle.setText(LocalResource.getString("lbl.uomTitle") + " :- " + mainTable.getItems().size() + " records");
            } catch (BasicException e) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.deleteFailedContext"), (Stage) apAnchor.getScene().getWindow(), true);
            }
        }
    }

    @Override
    public void mainTableListener() {
        mainTable.getSelectionModel().selectedIndexProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                mainTable.requestFocus();
                mainTable.getFocusModel().focus(mainTable.getSelectionModel().getSelectedIndex());
                populateUomFields();
                selectedRow = mainTable.getSelectionModel().getSelectedIndex();
            } else {
                lblPanelName.setText("");
            }
        }
        );
    }

    @Override
    public void newRecord() {
        resetFields();
        lblPanelName.setText(LocalResource.getString("lbl.newRecord"));
        selectedUom = new UomInfo();
        tpDataPane.getSelectionModel().selectFirst();
        actionButtons.disableForNewRecord(mainTable);
        dirty.setValue(false);

    }

    @Override
    public void nextRow() {
        mainTable.getSelectionModel().selectBelowCell();
    }

    @Override
    public void previousRow() {
        mainTable.getSelectionModel().selectAboveCell();
    }

    @Override
    public void refreshRecords() {
        mainTable.getItems().clear();
        populateUomTable(new ArrayList(uomDataLogic.getUomList()));
        mainTable.getSelectionModel().selectFirst();
        actionButtons.enableAfterNewRecord(mainTable);
        dirty.setValue(false);
    }

    @Override
    public void resetFields() {
        txtUomCode.setText("");
        txtUomFactor.setText("1.00");
        txtUomDescription.setText("");
        txtUomCode.setDisable(false);
        txtUomDescription.setDisable(false);
        txtUomFactor.setDisable(false);
        dirty.setValue(false);
    }

    @Override
    public Boolean saveRecord() {
        if (!checkCompulsoryFields(fields, (Stage) apAnchor.getScene().getWindow())) {
            return false;
        }

        Object[] record = new Object[6];
        record[1] = txtUomCode.getText();
        record[2] = txtUomDescription.getText();
        record[3] = parseLocaleString(txtUomFactor.getText());
        // record[5] = selectedUom.getSiteGuid();

        if (selectedUom == null || selectedUom.getUomID() == null) {
            String id = UUID.randomUUID().toString();
            record[0] = id;
            List<KeyedData> results = uomDataLogic.getUomFieldChecks(txtUomCode.getText(), txtUomDescription.getText(), (String) record[0]);
            if (!checkForDuplicateEntries(results, entries)) {

                return false;
            }

            try {
                uomDataLogic.uomInsert().exec(record);
                dirty.setValue(false);
                addTableRow(uomDataLogic.getUom(id));
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Save Error");
                return false;
            }
        } else {
            record[0] = selectedUom.getUomID();
            record[5] = selectedUom.getSiteGuid();
            List<KeyedData> results = uomDataLogic.getUomFieldChecks(txtUomCode.getText(), txtUomDescription.getText(), (String) record[0]);
            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }

            try {
                uomDataLogic.uomUpdate().exec(record);
                dirty.setValue(false);
                updateRow(selectedRow, uomDataLogic.getUom(selectedUom.getUomID()));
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
        String searchStr = null;
        td = createTextDialog(actionButtons, "lbl.searchUom");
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
                populateUomTable(new ArrayList(uomDataLogic.searchUom("%" + searchStr + "%")));
            }
        }
    }

    @Override
    public void updateRow(Integer oldRow, Object o) {
        UomInfo uom = (UomInfo) o;
        Integer row = mainTable.getSelectionModel().getSelectedIndex();
        mainTable.getItems().set(oldRow, new UomInfo(uom.getUomID(), uom.getUomCode(), uom.getUomDescription(), uom.getUomFactor(), uom.isSystemObject(), uom.getSiteGuid()));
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
    public void resetFilterLists() {
        populateUomFields();
    }

    @Override
    public void clearSearchResults() {
        populateUomTable(new ArrayList(uomDataLogic.getUomList()));
    }

    @Override
    public void updateTable(Integer newRow) {

    }

    @Override
    public void cancelEdit() {
        populateUomFields();
        dirty.setValue(false);
        updateTable(mainTable.getSelectionModel().getSelectedIndex());

    }

    @Override
    public void enableTableView() {
        if (mainTable != null) {
            mainTable.setDisable(dirty.getValue());
        }
    }

}
