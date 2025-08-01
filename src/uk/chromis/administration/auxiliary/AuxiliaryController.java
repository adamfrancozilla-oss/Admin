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
package uk.chromis.administration.auxiliary;

import java.net.URL;
import java.util.*;
import java.util.List;
import java.util.regex.*;
import javafx.collections.*;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import static java.util.Arrays.asList;
import javafx.application.Platform;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.apache.commons.lang.StringUtils;
import uk.chromis.administration.base.BasePanelController;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.main.Start;
import uk.chromis.administration.products.ProductDataLogic;
import uk.chromis.administration.products.ProductTableInfo;
import uk.chromis.basic.BasicException;
import uk.chromis.pos.forms.LocalResource;

public class AuxiliaryController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public Label lblSeletedTitle, lblPanelName;

    public TableColumn reference, barcodeProdTable, name, category, sellIncTax, sellPrice, hasAuxiliaries;
    public TableColumn auxiliaryReference, auxiliaryDescription, auxiliarySell, auxiliarySellInc, auxiliaryAssigned;

    public TableView<AuxiliaryTableInfo> auxiliaryTable = new TableView<>();
    public TableView<ProductTableInfo> mainTable = new TableView<>();

    private ObservableList<ProductTableInfo> productData = FXCollections.observableArrayList();
    private ObservableList<AuxiliaryTableInfo> auxiliaryData = FXCollections.observableArrayList();

    private ProductTableInfo productInfo;

    private final ProductDataLogic productDataLogic = new ProductDataLogic();

    private String selectedProduct;
    private List<AuxiliaryTableInfo> auxiliaries;

    private ObservableList<ProductTableInfo> search = FXCollections.observableArrayList();
    private FilteredList<ProductTableInfo> filteredList;
    private SortedList<ProductTableInfo> sortedData;

    @Override
    public void reloadData() {
        productData = productDataLogic.getProductsForAuxiliaryTableViews(localGuid);
        auxiliaryData = productDataLogic.getAllAuxilaryProductList(localGuid);
        clearSearchResults();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        //lock width & height to internal anchor
        apAnchor.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
        apAnchor.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(25));

        apAnchor.getChildren().add(actionButtons);
        actionButtons.addButtonListener(mainTable, this);
        actionButtons.removeButton(actionButtons.btnDelete);
        actionButtons.removeButton(actionButtons.btnRefresh);
        actionButtons.removeButton(actionButtons.btnAddNew);

        lblPanelName.setText("");

        //Build & Populate the tables with the default data and signal that dirty is clean
        buildProductTable();
        buildAuxiliaryTable();

        //Populate the tableView with the default data from the database tables and set dirty to false
        populateProductTable();

        addDirtyListener();
        dirty.setValue(false);
        actionButtons.setDirty(false);

    }

    private void buildAuxiliaryTable() {
        auxiliaryReference.setCellValueFactory(new PropertyValueFactory<>("reference"));
        auxiliaryDescription.setCellValueFactory(new PropertyValueFactory<>("auxiliaryName"));
        auxiliarySellInc.setCellValueFactory(new PropertyValueFactory<>("sellPriceInc"));
        auxiliarySell.setCellValueFactory(new PropertyValueFactory<>("sellPrice"));
        auxiliaryAssigned.setCellValueFactory(new PropertyValueFactory<>("assigned"));

        auxiliaryTable.setItems(auxiliaryData);
    }

    private void buildProductTable() {
        reference.setCellValueFactory(new PropertyValueFactory<>("reference"));
        barcodeProdTable.setCellValueFactory(new PropertyValueFactory<>("barcode"));
        name.setCellValueFactory(new PropertyValueFactory<>("name"));
        category.setCellValueFactory(new PropertyValueFactory<>("category"));
        sellIncTax.setCellFactory((tableColumn) -> {
            return new TableCell<ProductTableInfo, String>() {
                @Override
                protected void updateItem(String text, boolean empty) {
                    if (!empty) {
                        setText(localeString(getTableView().getItems().get(indexProperty().getValue()).getSellPriceInc()));
                    } else {
                        setText("");
                    }
                }
            };
        });

        sellPrice.setCellFactory((tableColumn) -> {
            return new TableCell<ProductTableInfo, String>() {
                @Override
                protected void updateItem(String text, boolean empty) {
                    if (!empty) {
                        setText(localeString(getTableView().getItems().get(indexProperty().getValue()).getSellPrice()));
                    } else {
                        setText("");
                    }
                }
            };
        });

        hasAuxiliaries.setCellValueFactory(new PropertyValueFactory<>("hasAuxiliariesImage"));
        mainTable.setItems(productData);
        mainTableListener();
    }

    private void populateAuxiliaryTable() {
        auxiliaryTable.getItems().clear();
        auxiliaryData = productDataLogic.getAuxilaryProductList(mainTable.getSelectionModel().getSelectedItem().getId(), localGuid);
        auxiliaryTable.setItems(auxiliaryData);
    }

    private void populateProductTable() {
        productData = productDataLogic.getProductsForAuxiliaryTableViews(localGuid);
        filteredList = new FilteredList<>(productData, t -> t.isAuxiliary() == false);
        updateTable(0);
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
                checkDirty();
                mainTable.requestFocus();
                mainTable.getFocusModel().focus(mainTable.getSelectionModel().getSelectedIndex());
                populateAuxiliaryTable();
                lblPanelName.setText(mainTable.getSelectionModel().getSelectedItem().getName());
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
        checkDirty();
        mainTable.getSelectionModel().selectBelowCell();
    }

    @Override
    public void previousRow() {
        checkDirty();
        mainTable.getSelectionModel().selectAboveCell();
    }

    @Override
    public void refreshRecords() {

    }

    @Override
    public void resetFields() {

    }

    @Override
    public Boolean saveRecord() {
        Object[] record = new Object[1];
        record[0] = auxiliaryTable;
        try {
            productDataLogic.removeAuxiliaries(mainTable.getSelectionModel().getSelectedItem().getId(), localGuid);
            productDataLogic.processAuxiliary().exec(record);
            dirty.setValue(false);
            productData = productDataLogic.getProductsForAuxiliaryTableViews(localGuid);
            resetFilterLists();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Save Error");
            return false;
        }
        return true;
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
            resetFields();
            if (productDataLogic.getProductsByValueSearch(searchStr.substring(1), localGuid) != null) {
                search = productDataLogic.getProductsByValueSearch(searchStr.substring(1), localGuid);
                filteredList = new FilteredList<>(search, t -> true);
            } else {
                filteredList = new FilteredList<>(search, t -> false);
            }
            updateTable(0);
            return;
        }

        if (searchStr.startsWith("$") && searchStr.length() > 1) {
            resetFields();
            if (productDataLogic.getProductsFreeSearch(searchStr.substring(1)) != null) {
                search = productDataLogic.getProductsFreeSearch(searchStr.substring(1));
                filteredList = new FilteredList<>(search, t -> true);
            } else {
                filteredList = new FilteredList<>(search, t -> false);
            }
            updateTable(0);
            return;
        }

        Map<String, String> optionsMap = new LinkedHashMap<>();
        optionsMap.put("pricebuy", "pricebuy");
        optionsMap.put("buyprice", "pricebuy");
        optionsMap.put("buy", "pricebuy");
        optionsMap.put("sellpriceinc", "sellpriceinc");
        optionsMap.put("pricesellinc", "pricesellinc");
        optionsMap.put("pricesell", "pricesell");
        optionsMap.put("sellprice", "pricesell");
        optionsMap.put("sellinc", "pricesellinc");
        optionsMap.put("sell", "pricesell");
        optionsMap.put("profit", "(pricesell - pricebuy)");
        optionsMap.put("margin", "(((pricesell - pricebuy) / pricesell) * 100)");

        List<String> operators = new ArrayList(asList(">=", "<=", "<>", "!=", ">", "=", "<"));

        String option = null;
        String operator = null;
        StringBuilder sb = new StringBuilder(searchStr);

        for (String s : optionsMap.keySet()) {
            if (sb.toString().toLowerCase().contains(s)) {
                if (option != null) {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.searchParserContext"), (Stage) apAnchor.getScene().getWindow(), true);
                    return;
                }
                option = s;
                sb.replace(sb.indexOf(s), sb.indexOf(s) + (s.length()), "");
            }
        }

        sb = new StringBuilder(sb.toString().trim());
        for (String o : operators) {
            if (sb.toString().toLowerCase().contains(o)) {
                if (sb.indexOf(o) != 0) {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.searchParserContext"), (Stage) apAnchor.getScene().getWindow(), true);
                    return;
                }
                if (operator != null) {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.searchParserContext"), (Stage) apAnchor.getScene().getWindow(), true);
                    return;
                }
                operator = o;
                sb.replace(sb.indexOf(o), sb.indexOf(o) + (o.length()), "");
            }
        }

        Pattern p;
        Matcher m;
        if (option != null & operator != null) {
            p = Pattern.compile("^[0-9.]++$");
            m = p.matcher(sb.toString().trim());
            if (m.matches()) {
                resetFields();
                search = productDataLogic.getProductsByValueSearch(optionsMap.get(option) + operator + sb.toString().trim(), localGuid);
                filteredList = new FilteredList<>(search, t -> true);
                updateTable(0);
                return;
            } else {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.searchParserContext"), (Stage) apAnchor.getScene().getWindow(), true);
                return;
            }
        }

        p = Pattern.compile("^[A-Za-z0-9-_ /&]++$");
        m = p.matcher(searchStr);
        if (m.matches()) {
            if (searchStr.length() > 0) {
                resetFields();
                ObservableList<ProductTableInfo> search = mainTable.getItems();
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

    @Override
    public void resetFilterLists() {
        filteredList = new FilteredList<>(productData, t -> t.isAuxiliary() == false);
        sortedData = new SortedList<>(filteredList);
        sortedData.comparatorProperty().bind(mainTable.comparatorProperty());
        mainTable.setItems(sortedData);
        lblSeletedTitle.setText(LocalResource.getString("lbl.productsTitle") + " :- " + mainTable.getItems().size() + " records");
        mainTable.requestFocus();
        mainTable.getSelectionModel().select(0);
        mainTable.getFocusModel().focus(0);
    }

    @Override
    public void clearSearchResults() {
        filteredList = new FilteredList<>(productData, t -> t.isAuxiliary() == false);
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
        lblSeletedTitle.setText(LocalResource.getString("lbl.productsTitle") + " :- " + mainTable.getItems().size() + " records");
    }

    @Override
    public void cancelEdit() {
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
