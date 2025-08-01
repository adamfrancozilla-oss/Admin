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
package uk.chromis.administration.tax;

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
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.fxml.Initializable;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Separator;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import uk.chromis.administration.base.BasePanelController;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.base.FieldChecks;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.custom.controls.ExtendedComboBox;
import uk.chromis.administration.KeyedData;
import uk.chromis.administration.main.Start;
import uk.chromis.globals.IconFactory;
import uk.chromis.pos.forms.LocalResource;

public class TaxController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public Label lblPanelName;
    public Label lblSeletedTitle;
    public Label lblTaxCategory;
    public Label lblParent;
    public TabPane tpDataPane;
    public TextField txtTaxName;
    public TextField txtTaxRate;

    public ExtendedComboBox cmbTaxCategory;
    public ExtendedComboBox cmbParent;

    public TableView<TaxCategoryInfo> categoryTable = new TableView<>();
    public TableColumn category;
    public TableColumn categoryInUse;

    public TableView<TaxTableInfo> parentTable = new TableView<>();
    public TableColumn parentTaxes;
    public TableColumn parentRates;

    public TableView<TaxTableInfo> childTable = new TableView<>();
    public TableColumn childTaxes;
    public TableColumn childRates;

    public TableView<TaxTableInfo> taxTable = new TableView<>();
    public TableColumn taxName;
    public TableColumn taxRate;
    public TableColumn taxCategory;
    public TableColumn taxParent;
    public TableColumn isChild;

    public StackPane taxSPane;
    public StackPane childSPane;
    public Pane taxPane;
    public Pane childPane;
    public Pane mainPane;

    private final ContextMenu contextTaxCategoriesMenu = new ContextMenu();
    public Separator separator;
    private String newEntry;
    private Integer index;

    private Boolean found = false;

    private TaxTableInfo taxDetails;
    private TaxCategoryInfo taxCategoryDetails;

    private final TaxDataLogic taxDataLogic = new TaxDataLogic();
    private List<TaxCategoryInfo> taxCategories;
    private TaxCategoryInfo selectedTaxCategory = null;
    private ArrayList<String> deletedTaxCategories = new ArrayList<>();

    private List<TaxTableInfo> taxes;
    private TaxTableInfo selectedTax = null;

    private ObservableList<TaxCategoryInfo> taxCategoryData = FXCollections.observableArrayList();
    private ObservableList<TaxTableInfo> taxData = FXCollections.observableArrayList();
    private ObservableList<TaxTableInfo> parentData = FXCollections.observableArrayList();
    private ObservableList<TaxTableInfo> childData = FXCollections.observableArrayList();

    private HashMap<String, String> entries;
    private List<FieldChecks> fields;

    public static BooleanProperty categoryDirty = new SimpleBooleanProperty(false);
    public static BooleanProperty taxDirty = new SimpleBooleanProperty(false);

    private TableView selectedTable;

    @Override
    public void reloadData() {

    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        //lock width & height to internal anchor
        apAnchor.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
        apAnchor.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(25));

        apAnchor.getChildren().add(actionButtons);
        actionButtons.addButtonListener(taxTable, this);
        actionButtons.removeButton(actionButtons.btnTop);
        actionButtons.removeButton(actionButtons.btnBottom);
        actionButtons.removeButton(actionButtons.btnResetSearch);

        lblPanelName.setText("");

        //Create entries for duplicate checks
        entries = new HashMap<>();
        entries.put("name", "Tax name already exists \n");

        //Create fields for compulsory fields
        fields = new ArrayList<>();
        fields.add(new FieldChecks(txtTaxName, "No 'Tax Name' data entered. \n"));
        fields.add(new FieldChecks(txtTaxRate, "No 'Tax Rate' data entered. \n"));

        txtTaxName.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            taxDirty.setValue(true);
        });
        txtTaxRate.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,3})?)?$")) {
                txtTaxRate.setText(oldValue);
            }
            taxDirty.setValue(true);
        });

        txtTaxRate.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                txtTaxRate.setText(String.format(currentLocale, "%.3f",
                        (txtTaxRate.getText().equals(".") || txtTaxRate.getText().equals(",") || txtTaxRate.getText().isEmpty()) ? 0.000 : parseLocaleString(txtTaxRate.getText())));
            }
        });

        buildCategoryTable();
        populateCategoryTable();

        buildTaxTable();
        populateTaxTable(new ArrayList(taxDataLogic.getTaxes()));

        addDirtyListener();
        categoryDirty.addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            actionButtons.setDirty(newValue);
        });
        taxDirty.addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            actionButtons.setDirty(newValue);
        });

        cmbTaxCategory.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            taxDirty.setValue(true);
        });

        cmbParent.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            taxDirty.setValue(true);
        });

        parentTable.focusedProperty().addListener((observable, wasFocused, isNowFocused) -> {
            actionButtons.setDisableStatus(actionButtons.btnDelete, true);
            if (!isNowFocused) {
                selectedTable = parentTable;
            }
        });

        childTable.focusedProperty().addListener((observable, wasFocused, isNowFocused) -> {
            actionButtons.setDisableStatus(actionButtons.btnDelete, true);
            if (!isNowFocused) {
                selectedTable = childTable;
            }
        });

        dirty.setValue(false);
    }

    private Boolean checkExists(String name) {
        found = false;
        taxCategoryData.forEach(category -> {
            if (category.getCategoryName().equalsIgnoreCase(name)) {
                setFound();
            }
        });
        return found;
    }

    private void setFound() {
        found = true;
    }

    private void buildCategoryTable() {
        MenuItem addNewValue = new MenuItem(LocalResource.getString("contextMenu.addCategory", 32));
        addNewValue.setGraphic(IconFactory.getIconImage("add24.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextTaxCategoriesMenu.getItems().add(addNewValue);
        addNewValue.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                selectedTaxCategory = categoryTable.getSelectionModel().getSelectedItem();
                if (selectedTaxCategory != null) {
                    td = createTextDialog(actionButtons, "txtDialog.newTaxCategory");
                    Optional<String> result = td.showAndWait();
                    if (result.isPresent()) {
                        newEntry = result.get();
                        if (newEntry.isBlank()) {
                            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.entryBlank"), (Stage) apAnchor.getScene().getWindow(), true);
                            return;
                        }
                    } else {
                        return;
                    }

                    if (!checkExists(newEntry)) {
                        taxCategoryData.add(new TaxCategoryInfo(UUID.randomUUID().toString(), newEntry, 0, false, localGuid));
                        categoryTable.getSelectionModel().selectLast();
                        selectedTaxCategory = categoryTable.getSelectionModel().getSelectedItem();
                        categoryDirty.setValue(true);
                    } else {
                        Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.entryExistsTaxCategory"), (Stage) apAnchor.getScene().getWindow(), true);
                    }
                }
            }
        }
        );

        MenuItem renameValue = new MenuItem(LocalResource.getString("contextMenu.renameCategory", 32));
        renameValue.setGraphic(IconFactory.getIconImage("remane.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextTaxCategoriesMenu.getItems().add(renameValue);
        renameValue.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                td = createTextDialog(actionButtons, "contextMenu.renameCategory");

                Optional<String> result = td.showAndWait();
                if (result.isPresent()) {
                    newEntry = result.get();
                    if (newEntry.isBlank()) {
                        Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.entryBlank"), (Stage) apAnchor.getScene().getWindow(), true);
                        return;
                    }
                } else {
                    return;
                }

                if (!checkExists(newEntry)) {
                    index = categoryTable.getSelectionModel().selectedIndexProperty().get();
                    categoryTable.getSelectionModel().select(index);
                    selectedTaxCategory = categoryTable.getItems().get(index);
                    categoryTable.getItems().set(index, new TaxCategoryInfo(selectedTaxCategory.getID(), newEntry, selectedTaxCategory.getCount(),
                            selectedTaxCategory.isSystemObject(), selectedTaxCategory.getSiteGuid()));
                    categoryDirty.setValue(true);
                } else {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.entryExistsTaxCategory"), (Stage) apAnchor.getScene().getWindow(), true);
                }
            }
        }
        );
        contextTaxCategoriesMenu.getItems().add(new SeparatorMenuItem());

        MenuItem saveValue = new MenuItem(LocalResource.getString("contextMenu.saveCategories", 32));
        saveValue.setGraphic(IconFactory.getIconImage("save24.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextTaxCategoriesMenu.getItems().add(saveValue);
        saveValue.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                saveCategories();
                categoryDirty.setValue(false);
                dirty.setValue(false);
            }
        });
        contextTaxCategoriesMenu.getItems().add(new SeparatorMenuItem());

        MenuItem deleteCategory = new MenuItem(LocalResource.getString("contextMenu.deleteCategory", 32));
        deleteCategory.setGraphic(IconFactory.getIconImage("delete24.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextTaxCategoriesMenu.getItems().add(deleteCategory);
        deleteCategory.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                selectedTaxCategory = categoryTable.getSelectionModel().getSelectedItem();
                if (selectedTaxCategory.inUse()) {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.taxCategoryInUse"), (Stage) apAnchor.getScene().getWindow(), true);
                    return;
                }

                if (taxDataLogic.hasTaxes(selectedTaxCategory.getID())) {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.taxCategoryAssigned"), (Stage) apAnchor.getScene().getWindow(), true);
                    return;
                }

                deletedTaxCategories.add(selectedTaxCategory.getID());
                categoryTable.getItems().removeAll(categoryTable.getSelectionModel().getSelectedItems());
                categoryDirty.setValue(true);
            }
        });
        categoryTable.setContextMenu(contextTaxCategoriesMenu);

        category.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        category.getStyleClass().add("left");

        categoryInUse.setCellValueFactory(new PropertyValueFactory<>("inUseImage"));

        categoryTable.focusedProperty().addListener((observable, wasFocused, isNowFocused) -> {
            actionButtons.setDisableStatus(actionButtons.btnDelete, false);
            if (!isNowFocused) {
                if (categoryDirty.getValue()) {
                    if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.unsavedTaxCategory"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
                        saveCategories();
                        categoryDirty.setValue(false);
                        dirty.setValue(false);
                    } else {
                        categoryDirty.setValue(false);
                        dirty.setValue(false);
                        populateCategoryTable();
                    }
                }
                selectedTable = categoryTable;

            }
        });

        parentTaxes.setCellValueFactory(new PropertyValueFactory<>("taxname"));
        parentTaxes.getStyleClass().add("left");

        parentRates.setCellValueFactory(new PropertyValueFactory<>("rate"));
        parentRates.getStyleClass().add("center");

        childTaxes.setCellValueFactory(new PropertyValueFactory<>("taxname"));
        childTaxes.getStyleClass().add("left");

        childRates.setCellValueFactory(new PropertyValueFactory<>("rate"));
        childRates.getStyleClass().add("center");

        categoryTable.setItems(taxCategoryData);
        parentTable.setItems(parentData);
        childTable.setItems(childData);

        categoryTable.getSelectionModel().selectedIndexProperty().addListener((obs, oldSelection, newSelection) -> {
            showTaxDetails();
        }
        );
    }

    private void showTaxDetails() {
        TaxCategoryInfo selectedCategory = (categoryTable.getSelectionModel().getSelectedIndex() == -1) ? (TaxCategoryInfo) categoryTable.getItems().get(0)
                : (TaxCategoryInfo) categoryTable.getItems().get(categoryTable.getSelectionModel().getSelectedIndex());
        TaxTableInfo parent = taxDataLogic.getParentTax(selectedCategory.getID(), selectedCategory.getSiteGuid());
        parentData.clear();
        if (parent == null) {
            childData.clear();
            return;
        }
        parentData.add(new TaxTableInfo(parent.getID(), parent.getTaxName(), parent.getTaxCategory(), parent.getTaxParent(), parent.getTaxRate(),
                parent.getTaxCategoryName(), parent.getTaxParentName(), parent.isParent(), parent.isSystemObject(), parent.getSiteGuid()));
        List<TaxTableInfo> children = taxDataLogic.getChildren(parent.getID(), localGuid);
        childData.clear();
        children.forEach((child) -> {
            childData.add(new TaxTableInfo(child.getID(), child.getTaxName(), child.getTaxCategory(), child.getTaxParent(), child.getTaxRate(),
                    child.getTaxCategoryName(), child.getTaxParentName(), child.isParent(), parent.isSystemObject(), child.getSiteGuid()));
        });
    }

    private void populateCategoryTable() {
        taxCategories = new ArrayList(taxDataLogic.getTaxCategories());
        taxCategoryData.clear();
        taxCategories.forEach((taxCategory) -> {
            taxCategoryData.add(new TaxCategoryInfo(taxCategory.getID(), taxCategory.getCategoryName(), taxCategory.getCount(),
                    taxCategory.isSystemObject(), taxCategory.getSiteGuid()));
        });
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                categoryTable.requestFocus();
                categoryTable.getSelectionModel().select(0);
                categoryTable.getFocusModel().focus(0);
            }
        });
    }

    private void buildTaxTable() {
        taxTable.setRowFactory(tv -> new TableRow<TaxTableInfo>() {
            @Override
            public void updateItem(TaxTableInfo item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null) {
                    setStyle("");
                } else if (item.isParent()) {
                    setStyle("-fx-font-weight: bold;");
                } else {
                    setStyle("");
                }
            }
        });

        taxName.setCellValueFactory(new PropertyValueFactory<>("taxname"));
        taxName.getStyleClass().add("left");

        taxRate.setCellValueFactory(new PropertyValueFactory<>("rate"));
        taxRate.getStyleClass().add("right");

        taxCategory.setCellValueFactory(new PropertyValueFactory<>("taxcategoryName"));
        taxCategory.getStyleClass().add("left");

        isChild.setCellValueFactory(new PropertyValueFactory<>("childImage"));

        taxParent.setCellValueFactory(new PropertyValueFactory<>("taxparentName"));
        taxParent.getStyleClass().add("left");

        taxTable.setItems(taxData);
        mainTableListener();

        taxTable.focusedProperty().addListener((observable, wasFocused, isNowFocused) -> {
            actionButtons.setDisableStatus(actionButtons.btnDelete, false);
            if (!isNowFocused) {
                selectedTable = taxTable;
            }
        });
    }

    public void populateTaxFields() {
        if (taxTable.getItems().isEmpty()) {
            return;
        }

        selectedTax = (taxTable.getSelectionModel().getSelectedIndex() == -1) ? (TaxTableInfo) taxTable.getItems().get(0)
                : (TaxTableInfo) taxTable.getItems().get(taxTable.getSelectionModel().getSelectedIndex());

        lblPanelName.setText("");
        txtTaxName.setText(selectedTax.getTaxName());
        txtTaxRate.setText(String.format(currentLocale, "%.3f", selectedTax.getTaxRate()));

        cmbTaxCategory.setItemListWithNull(taxDataLogic.getNotUsedCategories(selectedTax.getTaxCategory(), localGuid));
        cmbTaxCategory.setSelectedItem(selectedTax.getTaxCategory());
        cmbTaxCategory.setDisable(selectedTax.isSystemObject());
        txtTaxRate.setDisable(taxDataLogic.hasChildren(selectedTax.getID()) || selectedTax.isSystemObject());
        cmbParent.setDisable(selectedTax.isSystemObject());

        cmbParent.setItemListWithNull(taxDataLogic.getParents(selectedTax.getTaxName(), localGuid));
        cmbParent.setSelectedItem(selectedTax.getTaxParent());
        if (!selectedTax.isSystemObject()) {
            cmbParent.setDisable(taxDataLogic.hasChildren(selectedTax.getID()));
        }
        lblParent.setDisable(taxDataLogic.hasChildren(selectedTax.getID()));

        lblPanelName.setText(selectedTax.getTaxName());
        taxDirty.setValue(false);
        actionButtons.enableAfterNewRecord(taxTable);

    }

    private void populateTaxTable(ArrayList list) {
        taxes = list;
        taxData.clear();;
        taxes.forEach((tax) -> {
            taxData.add(new TaxTableInfo(tax.getID(), tax.getTaxName(), tax.getTaxCategory(), tax.getTaxParent(), tax.getTaxRate(),
                    tax.getTaxCategoryName(), tax.getTaxParentName(), tax.isParent(), tax.isSystemObject(), tax.getSiteGuid()));
        });
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                taxTable.requestFocus();
                taxTable.getSelectionModel().select(0);
                taxTable.getFocusModel().focus(0);
            }
        });
    }

    public void updateTaxes() {

        taxDataLogic.refreshProductTaxes("828a7ee9-ff73-44ec-8836-968db1a3812d");
    }

    private void saveCategories() {
        List<TaxCategoryInfo> list = categoryTable.getItems();
        deletedTaxCategories.forEach((d) -> taxDataLogic.runSQLQuery("delete from taxcategories where id = '" + d + "'"));
        list.forEach((s) -> taxDataLogic.taxCategorySave(new Object[]{s.getID(), s.getCategoryName(), s.getSiteGuid()}));
    }

    private void deleteRecordEntry() {
        if (selectedTable.getId().equalsIgnoreCase("taxTable")) {
            TaxTableInfo selectedTax = (TaxTableInfo) taxTable.getItems().get(taxTable.getSelectionModel().getSelectedIndex());
            if ((selectedTax.getTaxParent() == null & selectedTax.getTaxCategory() == null) & !selectedTax.isParent()) {
                if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionDelete"),
                        (Stage) apAnchor.getScene().getWindow(), selectedTax.getTaxName(), true) == 0) {
                    taxDataLogic.removeTax(selectedTax.getID(), selectedTax.getSiteGuid());
                    taxTable.getItems().removeAll(taxTable.getSelectionModel().getSelectedItems());
                    lblPanelName.setText(selectedTax.getTaxName());
                } else {
                    return;
                }
            } else {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.taxInUse"), (Stage) apAnchor.getScene().getWindow(), true);
                return;
            }
        }

        if (selectedTable.getId().equalsIgnoreCase("categoryTable")) {
            selectedTaxCategory = categoryTable.getSelectionModel().getSelectedItem();
            if (selectedTaxCategory.inUse()) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.taxCategoryInUse"), (Stage) apAnchor.getScene().getWindow(), true);
                return;
            }
            deletedTaxCategories.add(selectedTaxCategory.getID());
            categoryTable.getItems().removeAll(categoryTable.getSelectionModel().getSelectedItems());
            categoryDirty.setValue(true);
        }
    }

    @Override
    public void addTableRow(Object o) {
        TaxTableInfo tax = (TaxTableInfo) o;
        taxData.add(new TaxTableInfo(tax.getID(), tax.getTaxName(), tax.getTaxCategory(), tax.getTaxParent(), tax.getTaxRate(),
                tax.getTaxCategoryName(), tax.getTaxParentName(), tax.isParent(), tax.isSystemObject(), tax.getSiteGuid()));
        lblPanelName.setText(tax.getTaxName());
        taxTable.getSelectionModel().select(taxTable.getItems().size() - 1);
        taxTable.scrollTo(taxTable.getItems().size() - 1);
    }

    @Override
    public void deleteRecord() {
        if (selectedTable.getId().equalsIgnoreCase("taxTable")) {
            TaxTableInfo selectedTax = (TaxTableInfo) taxTable.getItems().get(taxTable.getSelectionModel().getSelectedIndex());
            if ((selectedTax.getTaxParent() == null & selectedTax.getTaxCategory() == null) & !selectedTax.isParent()) {
                if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionDelete"),
                        (Stage) apAnchor.getScene().getWindow(), selectedTax.getTaxName(), true) == 0) {
                    taxDataLogic.removeTax(selectedTax.getID(), selectedTax.getSiteGuid());
                    taxTable.getItems().removeAll(taxTable.getSelectionModel().getSelectedItems());
                    lblPanelName.setText(selectedTax.getTaxName());
                } else {
                    return;
                }
            } else {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.taxInUse"), (Stage) apAnchor.getScene().getWindow(), true);
                return;
            }
        }

        if (selectedTable.getId().equalsIgnoreCase("categoryTable")) {
            selectedTaxCategory = categoryTable.getSelectionModel().getSelectedItem();
            if (selectedTaxCategory.inUse()) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.taxCategoryInUse"), (Stage) apAnchor.getScene().getWindow(), newEntry, true);
                return;
            }
            deletedTaxCategories.add(selectedTaxCategory.getID());
            categoryTable.getItems().removeAll(categoryTable.getSelectionModel().getSelectedItems());
            categoryDirty.setValue(true);
        }
    }

    @Override
    public void mainTableListener() {
        taxTable.getSelectionModel().selectedIndexProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                checkDirty();
                taxTable.requestFocus();
                taxTable.getFocusModel().focus(taxTable.getSelectionModel().getSelectedIndex());
                populateTaxFields();
                selectedRow = taxTable.getSelectionModel().getSelectedIndex();

                TaxTableInfo selected = (TaxTableInfo) taxTable.getSelectionModel().getSelectedItem();

                if (selected != null) {
                    if (selected.getTaxParent() != null) {
                        actionButtons.setDisableStatus(actionButtons.btnDelete, taxDataLogic.isParentCategoryInUse(selected.getTaxParent()));
                        cmbTaxCategory.setDisable(taxDataLogic.isParentCategoryInUse(selected.getTaxParent()));
                        lblTaxCategory.setDisable(taxDataLogic.isParentCategoryInUse(selected.getTaxParent()));
                    } else {
                        actionButtons.setDisableStatus(actionButtons.btnDelete, taxDataLogic.isCategoryInUse(selected.getTaxCategory()));
                        cmbTaxCategory.setDisable(taxDataLogic.isCategoryInUse(selected.getTaxCategory()));
                        lblTaxCategory.setDisable(taxDataLogic.isCategoryInUse(selected.getTaxCategory()));
                    }
                }
            } else {
                lblPanelName.setText("");
            }
        }
        );
    }

    @Override
    public void checkDirty() {
        if (taxDirty.getValue()) {
            if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.unsavedRecord"), (Stage) actionButtons.getScene().getWindow(), true) == 0) {
                saveRecord();
                taxDirty.setValue(false);
            } else {
                taxDirty.setValue(false);
            }
        }

        return;
    }

    @Override
    public void newRecord() {
        txtTaxName.setText("");
        txtTaxRate.setText("0.0");
        lblPanelName.setText(LocalResource.getString("lbl.newRecord"));
        selectedTax = new TaxTableInfo();
        tpDataPane.getSelectionModel().selectFirst();
        cmbTaxCategory.setItemListWithNull(taxDataLogic.getNotUsedCategories(selectedTax.getTaxCategory(), localGuid));
        cmbTaxCategory.getSelectionModel().selectFirst();
        lblTaxCategory.setDisable(false);
        cmbTaxCategory.setDisable(false);
        cmbParent.setItemListWithNull(taxDataLogic.getAllowedParents(localGuid));
        cmbParent.getSelectionModel().selectFirst();
        cmbParent.setDisable(false);
        //     txtTaxRate.setDisable(false);
        actionButtons.disableForNewRecord(taxTable);
        taxDirty.setValue(false);

    }

    @Override
    public void nextRow() {
        taxTable.getSelectionModel().selectBelowCell();
    }

    @Override
    public void previousRow() {
        taxTable.getSelectionModel().selectAboveCell();
    }

    @Override
    public void refreshRecords() {
        checkDirty();
        taxTable.getItems().clear();
        populateTaxTable(new ArrayList(taxDataLogic.getTaxes()));
        taxTable.getSelectionModel().selectFirst();
        actionButtons.enableAfterNewRecord(taxTable);
        taxDirty.setValue(false);
    }

    @Override
    public void resetFields() {
        lblPanelName.setText("");
        txtTaxName.setText("");
        txtTaxRate.setText("");

        cmbTaxCategory.setItemListWithNull(taxDataLogic.getNotUsedCategories(selectedTax.getTaxCategory(), localGuid));
        cmbTaxCategory.setSelectedItem(selectedTax.getTaxCategory());

        cmbParent.setItemListWithNull(taxDataLogic.getParents(selectedTax.getTaxName(), localGuid));
        cmbParent.setSelectedItem(selectedTax.getTaxParentName());

        taxDirty.setValue(false);
    }

    @Override
    public Boolean saveRecord() {
        if (categoryDirty.getValue()) {
            saveCategories();
            categoryDirty.setValue(false);
            populateCategoryTable();
        }

        if (!checkCompulsoryFields(fields, (Stage) apAnchor.getScene().getWindow())) {
            return false;
        }

        Object[] record = new Object[6];
        record[1] = txtTaxName.getText();
        record[2] = cmbTaxCategory.getSelectedKey();
        record[3] = cmbParent.getSelectedKey();
        record[4] = parseLocaleString(txtTaxRate.getText()) / 100;
        record[5] = localGuid;

        if (selectedTax == null || selectedTax.getID() == null) {
            String id = UUID.randomUUID().toString();
            record[0] = id;
            List<KeyedData> results = taxDataLogic.getTaxFieldChecks(txtTaxName.getText(), (String) record[0]);
            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }

            try {
                taxDataLogic.taxInsert().exec(record);
                taxDirty.setValue(false);
                addTableRow(taxDataLogic.getTax(id));
                refreshRecords();
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Save Error");
                return false;
            }
        } else {
            record[0] = selectedTax.getID();
            List<KeyedData> results = taxDataLogic.getTaxFieldChecks(txtTaxName.getText(), (String) record[0]);
            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }

            try {
                taxDataLogic.taxUpdate().exec(record);
                taxDataLogic.refreshProductTaxes(selectedTax.getID());
                taxDirty.setValue(false);
                updateRow(selectedRow, taxDataLogic.getTax(selectedTax.getID()));
                selectedRow = taxTable.getSelectionModel().getSelectedIndex();
                refreshRecords();

            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Save Error");
                return false;
            }
        }

        //      taxDataLogic.refreshProductTaxes((String) record[0], (String)  record[2] );
        categoryDirty.setValue(false);
        taxDirty.setValue(false);
        showTaxDetails();
        return true;
    }

    @Override
    public void searchRecords() {

        String searchStr = null;
        td = createTextDialog(actionButtons, "lbl.searchTax");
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
                taxTable.getItems().clear();
                populateTaxTable(new ArrayList(taxDataLogic.searchTax("%" + searchStr + "%")));
            }
        }
    }

    @Override
    public void updateRow(Integer oldRow, Object o) {
        TaxTableInfo tax = (TaxTableInfo) o;
        Integer row = taxTable.getSelectionModel().getSelectedIndex();
        taxTable.getItems().set(oldRow, new TaxTableInfo(tax.getID(), tax.getTaxName(), tax.getTaxCategory(), tax.getTaxParent(), tax.getTaxRate(),
                tax.getTaxCategoryName(), tax.getTaxParentName(), tax.isParent(), tax.isSystemObject(), tax.getSiteGuid()));
        taxTable.getSelectionModel().select(row);
    }

    @Override
    public void topRow() {

    }

    @Override
    public void bottomRow() {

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
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void enableTableView() {
        
    }
}
