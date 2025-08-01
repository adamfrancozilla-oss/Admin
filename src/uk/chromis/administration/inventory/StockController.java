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
package uk.chromis.administration.inventory;

import uk.chromis.administration.products.*;
import java.net.URL;
import java.time.LocalDate;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.regex.*;
import javafx.collections.*;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.stage.Stage;
import org.apache.commons.lang.StringUtils;
import uk.chromis.custom.toggleswitch.ToggleSwitch;
import uk.chromis.administration.DatabaseLogic;
import uk.chromis.administration.base.BasePanelController;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.main.Start;
import uk.chromis.administration.locations.LocationDataLogic;
import uk.chromis.basic.BasicException;
import uk.chromis.custom.controls.ExtendedComboBox;
import uk.chromis.administration.KeyedData;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.pos.forms.LocalResource;

public class StockController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;

    public Label lblPanelName, lblSeletedTitle, lblTransferFrom, lblTransferTo, lblIncludePOS, lblsupplier, lblReference;
    public Tab openingTab, stockDiaryTab;
    public TabPane tpDataPane;
    public TableView<ProductStockTableInfo> mainTable = new TableView<>();
    public TableView<StockDiaryInfo> stockDiaryTable = new TableView<>();
    public TextField txtReference, txtBarcode, txtDescription, txtEntryReference;
    public ToggleSwitch tswtPosDetails;

    public ExtendedComboBox cmbTransferFrom, cmbTransferTo, cmbMovementReason, cmbSuppliers;

    public DatePicker date, fromDate;

    public TableColumn reference, barcodeProdTable, name, category, sellIncTax, sellPrice, buyPrice, size, selected, qty, cost;
    public TableColumn transferDate, reason, location, product, units, price, supplierName, orderNumber, user, entryId;

    private ObservableList<ProductStockTableInfo> productData = FXCollections.observableArrayList();
    private ObservableList<StockDiaryInfo> stockData = FXCollections.observableArrayList();

    private final ProductDataLogic productDataLogic = new ProductDataLogic();
    private final LocationDataLogic warehouseDataLogic = new LocationDataLogic();
    private final InventoryDataLogic inventoryDataLogic = new InventoryDataLogic();

    private Boolean validated = true;

    private List<KeyedData> locations = new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from locations order by name"));

    private ObservableList<ProductStockTableInfo> search = FXCollections.observableArrayList();
    private FilteredList<ProductStockTableInfo> filteredList;
    private SortedList<ProductStockTableInfo> sortedData;

    private ObservableList<StockDiaryInfo> searchDiary = FXCollections.observableArrayList();
    private FilteredList<StockDiaryInfo> filteredListDiary;
    private SortedList<StockDiaryInfo> sortedDataDiary;

    @Override
    public void reloadData() {
        lblSeletedTitle.setText("");
        tswtPosDetails.setSelected(false);
        productData = inventoryDataLogic.getStockDiaryProducts(localGuid);
        cmbTransferFrom.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from taxcategories order by name")));
        cmbTransferTo.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from taxcategories order by name")));
        locations = new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from locations order by name"));
        cmbMovementReason.setItemList(MovementReason.getReasonList(warehouseDataLogic.getWarehouseCount(localGuid) > 1));
        cmbTransferFrom.setItemList(locations);
        cmbTransferTo.setItemList(locations);
        cmbSuppliers.setItemListWithNull(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, suppliername from suppliers where accountactive = true order by suppliername")));
        cmbSuppliers.setSelectedItem(null);
        lblsupplier.setVisible(false);
        cmbSuppliers.setVisible(false);
        dirty.setValue(false);
        clearSearchResults();

    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        fromDate.setDayCellFactory(picker -> new DateCell() {
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                LocalDate today = LocalDate.now().minusDays(120);

                setDisable(empty || date.compareTo(today) < 0);
            }
        });

        //lock width & height to internal anchor
        apAnchor.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
        apAnchor.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(25));

        apAnchor.getChildren().add(actionButtons);
        actionButtons.addButtonListener(mainTable, this);
        actionButtons.addButtonListener(stockDiaryTable, this);

        actionButtons.removeButton(actionButtons.btnDelete);
        actionButtons.removeButton(actionButtons.btnAddNew);
        actionButtons.disableBtn(actionButtons.btnSearch);

        lblPanelName.setText("");
        lblIncludePOS.setVisible(false);
        tswtPosDetails.setVisible(false);

        lblsupplier.setVisible(false);
        cmbSuppliers.setVisible(false);

        productData = inventoryDataLogic.getStockDiaryProducts(localGuid);

        //Build the tables
        buildProductTable();
        buildStockDiaryTable();

        resetFields();

        cmbSuppliers.setItemListWithNull(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, suppliername from suppliers where accountactive = true order by suppliername")));
        cmbSuppliers.setSelectedItem(null);

        cmbMovementReason.setItemList(MovementReason.getReasonList(warehouseDataLogic.getWarehouseCount(localGuid) > 1));
        cmbTransferFrom.setItemList(locations);
        cmbTransferTo.setItemList(locations);

        fromDate.valueProperty().addListener((observable, oldValue, newValue) -> populateStockDiaryTable());

        LocalDate dateNow = LocalDate.now();
        LocalDate dateFrom;

        date.setValue(LocalDate.of(dateNow.getYear(), dateNow.getMonth(), dateNow.getDayOfMonth()));
        dateFrom = dateNow.minusMonths(1);
        fromDate.setValue(LocalDate.of(dateFrom.getYear(), dateFrom.getMonth(), dateFrom.getDayOfMonth()));

        cmbTransferTo.setDisable(true);
        cmbTransferFrom.setDisable(true);
        lblTransferFrom.setDisable(true);
        lblTransferTo.setDisable(true);

        cmbMovementReason.getSelectionModel().selectedItemProperty().addListener((o, oldValue, newValue) -> {
            //Any change of movement reason reset locations
            cmbTransferFrom.setSelectedItem(null);
            cmbTransferTo.setSelectedItem(null);
            cmbTransferFrom.setItemList(locations);
            cmbTransferTo.setItemList(locations);

            //clear the table
            filteredList = new FilteredList<>(productData, t -> false);
            clearAnySelections();
            mainTable.setItems(filteredList);

            if (newValue == null) {
                cmbTransferTo.setDisable(true);
                cmbTransferFrom.setDisable(true);
                lblTransferFrom.setDisable(true);
                lblTransferTo.setDisable(true);
                lblsupplier.setVisible(false);
                cmbSuppliers.setVisible(false);
                dirty.setValue(false);
                return;
            }

            KeyedData keyed = (KeyedData) newValue;

            Boolean showSupplier = (Integer.valueOf(keyed.getId()) == 1 || Integer.valueOf(keyed.getId()) == -10);
            lblsupplier.setVisible(showSupplier);
            cmbSuppliers.setVisible(showSupplier);
            cmbSuppliers.setSelectedItem(null);

            if (Integer.valueOf(keyed.getId()) == 1000) {
                cmbTransferTo.setDisable(false);
                lblTransferTo.setDisable(false);
                cmbTransferFrom.setDisable(false);
                lblTransferFrom.setDisable(false);
            }
            if (Integer.valueOf(keyed.getId()) < 0) {
                cmbTransferFrom.setDisable(false);
                lblTransferFrom.setDisable(false);
                cmbTransferTo.setDisable(true);
                lblTransferTo.setDisable(true);
            } else if (Integer.valueOf(keyed.getId()) < 1000) {
                cmbTransferTo.setDisable(false);
                lblTransferTo.setDisable(false);
                cmbTransferFrom.setDisable(true);
                lblTransferFrom.setDisable(true);
            }

        });

        cmbTransferFrom.getSelectionModel().selectedItemProperty().addListener((o, oldValue, newValue) -> {
            actionButtons.setDisableStatus(actionButtons.btnSearch, newValue == null);
            if (oldValue != null) {
                KeyedData keyed = (KeyedData) oldValue;
                cmbTransferTo.getItems().add(keyed);
            }
            KeyedData keyed = (KeyedData) newValue;
            cmbTransferTo.getItems().remove(keyed);

            if (cmbMovementReason.getSelectedKey() != null) {
                if (cmbTransferFrom.getSelectedKey() == null) {
                    filteredList = new FilteredList<>(productData, t -> false);
                } else {
                    filteredList = new FilteredList<>(productData, t -> t.getLocation().equalsIgnoreCase(cmbTransferFrom.getItem()));
                }
                updateTable(0);
            }
        });

        cmbTransferTo.getSelectionModel().selectedItemProperty().addListener((o, oldValue, newValue) -> {
            if (oldValue != null) {
                KeyedData keyed = (KeyedData) oldValue;
                cmbTransferFrom.getItems().add(keyed);
            }
            KeyedData keyed = (KeyedData) newValue;
            cmbTransferFrom.getItems().remove(keyed);

            if (cmbMovementReason.getSelectedKey() != null) {
                if (Double.valueOf(cmbMovementReason.getSelectedKey()) == 1000) {
                    updateTable(0);
                } else if ((Double.valueOf(cmbMovementReason.getSelectedKey()) == 1)) {
                    filteredList = new FilteredList<>(productData, t -> t.getLocation().equalsIgnoreCase(cmbTransferTo.getItem()));
                    filteredList.forEach(p -> p.resetOrderQty());
                    updateTable(0);
                } else {
                    if (cmbTransferTo.getSelectedKey() != null) {
                        filteredList = new FilteredList<>(productData, t -> t.getLocation().equalsIgnoreCase(cmbTransferTo.getItem()));
                        updateTable(0);
                    }
                }
            }
        });

        tpDataPane.getSelectionModel().selectedItemProperty().addListener((ov, oldTab, newTab) -> {
            switch (newTab.getId()) {
                case "openingTab":
                    stockDiaryTable.setVisible(false);
                    mainTable.setVisible(true);
                    actionButtons.setDisableStatus(actionButtons.btnSearch, false);
                    filteredList = new FilteredList<>(productData, t -> false);
                    resetFields();
                    break;
                case "stockDiaryTab":
                    stockDiaryTable.setVisible(true);
                    mainTable.setVisible(false);
                    actionButtons.setDisableStatus(actionButtons.btnSearch, true);
                    lblSeletedTitle.setText("");
                    checkDirty();
                    populateStockDiaryTable();
                    break;
            }
        });

        addDirtyListener();
        tswtPosDetails.setSelected(false);

        tswtPosDetails.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (newValue) {
                filteredListDiary = new FilteredList<>(stockData, t -> t.getReason() != -11);
            } else {
                filteredListDiary = new FilteredList<>(stockData, t -> t.getReason() != -1 && t.getReason() != -99 && t.getReason() != 2 && t.getReason() != -11);
            }
            updateDiaryTable();
            lblSeletedTitle.setText("");
        });

        filteredList = new FilteredList<>(productData, t -> false);
//        resetFilterLists() ;
//         clearProductTable();

        lblSeletedTitle.setText("");
        dirty.setValue(false);
    }

    private void clearAnySelections() {
        productData.forEach(t -> {
            t.restoreStockLevel();
            t.setSelected(false);
        });
    }

    private void buildStockDiaryTable() {
        entryId.setCellValueFactory(new PropertyValueFactory<>("sequenceid"));
        transferDate.setCellValueFactory(new PropertyValueFactory<>("diaryDate"));
        reason.setCellValueFactory(new PropertyValueFactory<>("reason"));
        location.setCellValueFactory(new PropertyValueFactory<>("location"));
        product.setCellValueFactory(new PropertyValueFactory<>("product"));
        units.setCellValueFactory(new PropertyValueFactory<>("units"));
        price.setCellValueFactory(new PropertyValueFactory<>("price"));
        supplierName.setCellValueFactory(new PropertyValueFactory<>("supplierName"));
        orderNumber.setCellValueFactory(new PropertyValueFactory<>("orderNumber"));
        user.setCellValueFactory(new PropertyValueFactory<>("user"));

        stockDiaryTable.setItems(stockData);
    }

    public void buildProductTable() {
        reference.setCellValueFactory(new PropertyValueFactory<>("reference"));
        barcodeProdTable.setCellValueFactory(new PropertyValueFactory<>("barcode"));
        name.setCellValueFactory(new PropertyValueFactory<>("name"));
        category.setCellValueFactory(new PropertyValueFactory<>("category"));
        sellIncTax.setCellValueFactory(new PropertyValueFactory<>("sellPriceInc"));
        sellPrice.setCellValueFactory(new PropertyValueFactory<>("sellPrice"));
        buyPrice.setCellValueFactory(new PropertyValueFactory<>("buyPrice"));
        size.setCellValueFactory(new PropertyValueFactory<>("packSize"));
        selected.setCellValueFactory(new PropertyValueFactory<>("isSelected"));
        qty.setCellValueFactory(new PropertyValueFactory<>("orderQty"));
        cost.setCellValueFactory(new PropertyValueFactory<>("packCost"));

        mainTable.setItems(productData);
        mainTableListener();
    }

    public void clearProductTable() {
        productData.forEach(t -> t.resetPackCost());
        filteredList = new FilteredList<>(productData, t -> false);
        updateTable(0);
    }

    public void populateStockDiaryTable() {
        Timestamp defaultDate = Timestamp.valueOf(LocalDateTime.of(fromDate.getValue().minusDays(1),
                LocalTime.now()).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        stockData = FXCollections.observableArrayList(new ArrayList(inventoryDataLogic.getStockDiaryEntries(localGuid, defaultDate)));
        //  filteredListDiary = new FilteredList<>(stockData, t -> true);
        filteredListDiary = new FilteredList<>(stockData, t -> t.getReason() != -1 && t.getReason() != -99 && t.getReason() != 2 && t.getReason() != -11);
        updateDiaryTable();
        lblSeletedTitle.setText("");
        lblPanelName.setText("");
    }

    @Override
    public void addTableRow(Object o) {
    }

    @Override
    public void deleteRecord() {
    }

    @Override
    public void mainTableListener() {
        mainTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                if (oldSelection != null && oldSelection.getIsSelected().isSelected()) {
                    dirty.setValue(true);
                }
                mainTable.requestFocus();
                mainTable.getFocusModel().focus(mainTable.getSelectionModel().getSelectedIndex());
                txtReference.setText(newSelection.getReference());
                txtBarcode.setText(newSelection.getBarcode());
                txtDescription.setText(newSelection.getName());
            } else {
                lblPanelName.setText("");
            }
        });
    }

    @Override
    public void newRecord() {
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
        String tab = tpDataPane.getSelectionModel().getSelectedItem().getId();
        switch (tab) {
            case "openingTab":
                actionButtons.enableAfterNewRecord(mainTable);
                resetFields();
                dirty.setValue(false);
                break;
            case "stockDiaryTab":
                populateStockDiaryTable();
                break;
        }
        cmbSuppliers.setSelectedItem(null);
        lblsupplier.setVisible(false);
        cmbSuppliers.setVisible(false);
    }

    private void refreshMovement() {
        resetFields();
        cmbSuppliers.setSelectedItem(null);
        lblsupplier.setVisible(false);
        cmbSuppliers.setVisible(false);
        dirty.setValue(false);
    }

    @Override
    public void resetFields() {
        cmbMovementReason.setSelectedItem(null);
        cmbTransferFrom.setSelectedItem(null);
        cmbTransferTo.setSelectedItem(null);
        txtReference.setText("");
        txtBarcode.setText("");
        txtDescription.setText("");
        txtEntryReference.setText("");
    }

    @Override
    public Boolean saveRecord() {
        FilteredList<ProductStockTableInfo> filteredProducts = new FilteredList<>(productData, t -> t.getIsSelected().isSelected());
        if (cmbMovementReason.getSelectedKey() == null) {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.saveNoMovementReasonFailed"), (Stage) actionButtons.getScene().getWindow(), true);
            return false;
        } else {
            if (Integer.valueOf(cmbMovementReason.getSelectedKey()) == 1000) {
                if (cmbTransferTo.getSelectedKey() == null || cmbTransferFrom.getSelectedKey() == null) {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.locationsEmpty"), (Stage) actionButtons.getScene().getWindow(), true);
                    return false;
                }
                if (cmbTransferFrom.getSelectedKey() == cmbTransferTo.getSelectedKey()) {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.noMovementSameLocation"), (Stage) actionButtons.getScene().getWindow(), true);
                    return false;
                }
            } else {
                if (Integer.valueOf(cmbMovementReason.getSelectedKey()) < 0) {
                    if (cmbTransferFrom.getSelectedKey() == null) {
                        Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.noMovementSource"), (Stage) actionButtons.getScene().getWindow(), true);
                        return false;
                    }
                } else {
                    if (cmbTransferTo.getSelectedKey() == null) {
                        Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.noMovementTarget"), (Stage) actionButtons.getScene().getWindow(), true);
                        return false;
                    }
                }
            }
        }

        //process any transfers between store areas
        if (Integer.valueOf(cmbMovementReason.getSelectedKey()) == 1000) {
            validated = true;
            filteredProducts.forEach(f -> {
                if (f.getQty() > f.getStock() || f.getStock() < 0) {
                    validated = false;
                }
            });

            if (!validated) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.saveMovementFailed"), (Stage) actionButtons.getScene().getWindow(), true);
                return false;
            }

            filteredProducts.forEach(f -> {
                saveMovement(f, -1000, cmbTransferFrom.getSelectedKey(), true);
            });

            filteredProducts.forEach(f -> {
                saveMovement(f, 1000, cmbTransferTo.getSelectedKey(), false);
            });

            refreshMovement();
            cmbSuppliers.setSelectedItem(null);
            lblsupplier.setVisible(false);
            cmbSuppliers.setVisible(false);
            dirty.setValue(false);
            return true;
        }

        //process any outbound movement 
        if (Integer.valueOf(cmbMovementReason.getSelectedKey()) < 0) {
            validated = true;
            filteredProducts.forEach(f -> {
                if (f.getQty() > f.getStock() || f.getStock() < 0) {
                    validated = false;
                }
            });

            if (!validated) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.saveMovementFailed"), (Stage) actionButtons.getScene().getWindow(), true);
                return false;
            }

            filteredProducts.forEach(f -> {
                saveMovement(f, Integer.valueOf(cmbMovementReason.getSelectedKey()), cmbTransferFrom.getSelectedKey(), true);
            });

            // print report
            //
            /*
            current date
            current time
            current user
            reason
            supplier if applicable
            reason\order no
            list of items
            
            
             */
            refreshMovement();
            cmbSuppliers.setSelectedItem(null);
            lblsupplier.setVisible(false);
            cmbSuppliers.setVisible(false);
            dirty.setValue(false);
            return true;
        }

        //process any inbound stock movement
        if (Integer.valueOf(cmbMovementReason.getSelectedKey()) >= 0) {
            validated = false;
            filteredProducts.forEach(f -> {
                if (f.getQty() > 0) {
                    validated = true;
                }
            });

            if (!validated) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.noMovementEnter"), (Stage) actionButtons.getScene().getWindow(), true);
                return false;
            }

            filteredProducts.forEach(f -> {
                saveMovement(f, Integer.valueOf(cmbMovementReason.getSelectedKey()), cmbTransferTo.getSelectedKey(), false);
            });

            refreshMovement();
            cmbSuppliers.setSelectedItem(null);
            lblsupplier.setVisible(false);
            cmbSuppliers.setVisible(false);
            dirty.setValue(false);
            return true;

        }
        return false;
    }

    private void saveMovement(ProductStockTableInfo product, Integer reason, String location, Boolean negative) {
        KeyedData kd = (KeyedData) cmbMovementReason.getSelectionModel().getSelectedItem();
        KeyedData supplier = (KeyedData) cmbSuppliers.getSelectionModel().getSelectedItem();
        String supplierID = null;

        if (supplier != null && (Integer.valueOf(kd.getId()) == 1 || Integer.valueOf(kd.getId()) == -10)) {
            supplierID = supplier.getId();
        }

        try {
            productDataLogic.stockDiaryInsert().exec(new Object[]{
                Timestamp.valueOf(LocalDateTime.of(date.getValue(),
                LocalTime.now()).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))),
                reason,//movement reason
                location, //location
                product.getId(), //Product Id              
                (negative) ? -1 * product.getQty() * product.getSize() : product.getQty() * product.getSize(),
                product.getCost() / ((product.getQty()) * product.getSize()), //Cost
                Double.valueOf(product.getSellPriceInc()), //sell price
                // Start.getActiveUser(), //user

                Start.getActiveUserId(),
                product.getSiteguid(),
                supplierID,
                txtEntryReference.getText()
            });
        } catch (BasicException ex) {
            Logger.getLogger(StockController.class.getName()).log(Level.SEVERE, null, ex);
        }

        if (reason < 0) {
            product.setStock(product.getStock() - product.getQty());
            product.setQty(product.getStock());
            product.setSelected(false);
        } else {
            filteredList = new FilteredList<>(productData, t -> t.getLocation().equalsIgnoreCase(cmbTransferTo.getItem()) && t.getId().equals(product.getId()));
            filteredList.forEach(t -> {
                t.setStock(t.getStock() + product.getQty());
                t.restoreStockLevel();
            });
        }
    }

    @Override
    public void searchRecords() {
        td = createTextDialog(actionButtons, "txtDialog.searchProducts");
        Optional<String> result = td.showAndWait();
        if (result.isPresent()) {
            searchStr = result.get();
            if (searchStr.isBlank()) {
                return;
            }
        } else {
            return;
        }

        if (searchStr.startsWith("!") && searchStr.length() > 1) {
            if (inventoryDataLogic.getStockDiaryProductsByValueSearch(searchStr.substring(1), cmbTransferFrom.getSelectedKey(), localGuid) != null) {
                search = inventoryDataLogic.getStockDiaryProductsByValueSearch(searchStr.substring(1), cmbTransferFrom.getSelectedKey(), localGuid);
                filteredList = new FilteredList<>(search, t -> true);
            } else {
                filteredList = new FilteredList<>(search, t -> false);
            }
            updateTable(0);
            return;
        }

        Pattern p;
        Matcher m;

        p = Pattern.compile("^[A-Za-z0-9-_ /&]++$");
        m = p.matcher(searchStr);
        if (m.matches()) {
            if (searchStr.length() > 0) {
                search = mainTable.getItems();
                filteredList = new FilteredList<>(search,
                        t -> StringUtils.containsIgnoreCase(t.getName(), searchStr)
                        || StringUtils.containsIgnoreCase(t.getId(), searchStr)
                        || StringUtils.containsIgnoreCase(t.getReference(), searchStr)
                        || StringUtils.containsIgnoreCase(t.getBarcode(), searchStr)
                        || StringUtils.containsIgnoreCase(t.getCategory(), searchStr)
                        || (t.getShortName() != null && StringUtils.containsIgnoreCase(t.getShortName(), searchStr))
                );
                updateTable(0);
            }
        } else {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.searchParserError"), (Stage) apAnchor.getScene().getWindow(), true);
        }
    }

    @Override
    public void updateRow(Integer oldRow, Object o) {

    }

    @Override
    public void topRow() {
        checkDirty();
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
        checkDirty();
        mainTable.getSelectionModel().selectLast();
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                mainTable.requestFocus();
                mainTable.scrollTo(mainTable.getItems().size() - 1);
            }
        });
    }

    public void updateDiaryTable() {
        sortedDataDiary = new SortedList<>(filteredListDiary);
        sortedDataDiary.comparatorProperty().bind(stockDiaryTable.comparatorProperty());
        stockDiaryTable.setItems(sortedDataDiary);
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                stockDiaryTable.requestFocus();
                stockDiaryTable.getSelectionModel().select(0);
                stockDiaryTable.getFocusModel().focus(0);
            }
        });
    }

    @Override
    public void resetFilterLists() {
        filteredList = new FilteredList<>(productData, t -> true);
        sortedData = new SortedList<>(filteredList);
        sortedData.comparatorProperty().bind(mainTable.comparatorProperty());
        mainTable.setItems(sortedData);
        resetFields();
    }

    @Override
    public void clearSearchResults() {
        filteredList = new FilteredList<>(productData, t -> true);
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
    }

    @Override
    public void cancelEdit() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void enableTableView() {
        
    }
}
