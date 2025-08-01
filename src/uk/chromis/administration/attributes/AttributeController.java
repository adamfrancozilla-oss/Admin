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
package uk.chromis.administration.attributes;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import uk.chromis.data.loader.SentenceExec;
import java.net.URL;
import java.util.*;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import uk.chromis.administration.base.BasePanelController;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.custom.controls.ButtonPanel;
import uk.chromis.globals.IconFactory;

import uk.chromis.pos.forms.LocalResource;

public class AttributeController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public Separator separator;
    public Label lblAttributeProductUse, lblAttributeSetUse;

    public TableView<AttributeSetInfoTable> tableAttributeSets = new TableView<>();
    public TableView<AttributeInfoTable> tableAttributes = new TableView<>();
    public TableView<AttributeValueInfoTable> tableAttributeValues = new TableView<>();

    private final ObservableList<AttributeSetInfoTable> dataAttributeSets = FXCollections.observableArrayList();
    private final ObservableList<AttributeInfoTable> dataAttributes = FXCollections.observableArrayList();
    private final ObservableList<AttributeValueInfoTable> dataAttributeValues = FXCollections.observableArrayList();

    private final ContextMenu contextSetsMenu = new ContextMenu();
    private final ContextMenu contextAttributesMenu = new ContextMenu();
    private final ContextMenu contextValuesMenu = new ContextMenu();

    private ArrayList<String> deletedAttributes = new ArrayList<>();
    private ArrayList<String> deletedSets = new ArrayList<>();
    private ArrayList<String> deletedValues = new ArrayList<>();
    private ArrayList<String> removedAttributes = new ArrayList<>();

    private TableColumn attributeSetId, attributeSetName, attributeId, attributeName, attributeValueId, attributeValue, attributeLineNo;

    private String newEntry;

    protected SentenceExec attributeSetSave;

    private MenuItem contextDeleteSet;

    protected List<AttributeInfoTable> tmpAttributes;
    protected List<AttributeValueInfoTable> tmpvalues;

    private final AttributeDataLogic attributeDataLogic = new AttributeDataLogic();

    private TableView selectedTable;
    private Integer count;
    private Integer index;
    private Boolean found = false;

    private AttributeSetInfoTable selectedSet;
    private AttributeInfoTable selectedAttribute;
    private AttributeValueInfoTable selectedValue;
    private AttributeInfo attributeInfo;

    public static BooleanProperty setDirty = new SimpleBooleanProperty(false);
    public static BooleanProperty attributeDirty = new SimpleBooleanProperty(false);
    public static BooleanProperty valueDirty = new SimpleBooleanProperty(false);

    @Override
    public void reloadData() {

    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        actionButtons = new ButtonPanel();
        apAnchor.getChildren().add(actionButtons);

        actionButtons.removeButton(actionButtons.btnRefresh);
        actionButtons.removeButton(actionButtons.btnSearch);
        actionButtons.removeButton(actionButtons.btnTop);
        actionButtons.removeButton(actionButtons.btnBottom);
        actionButtons.removeButton(actionButtons.btnResetSearch);
        actionButtons.removeButton(actionButtons.btnCancel);

        buildTable();

        selectedTable = tableAttributeSets;

        mainTableListener();
        populateSetsTable();
        tableCommitChanges();

        actionButtons.addButtonListener(tableAttributeSets, this);
        actionButtons.addButtonListener(tableAttributes, this);
        actionButtons.addButtonListener(tableAttributeValues, this);

        addDirtyListener();
        setDirty.addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            actionButtons.setDirty(newValue);
        });
        attributeDirty.addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            actionButtons.setDirty(newValue);
        });

        valueDirty.addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            actionButtons.setDirty(newValue);
        });
    }

    public void setClean() {
        dirty.setValue(false);
        setDirty.setValue(false);
        attributeDirty.setValue(false);
        valueDirty.setValue(false);
    }

    private Boolean checkSetExists(String name) {
        found = false;
        dataAttributeSets.forEach(o -> {
            if (o.getAttributeSetName().equalsIgnoreCase(name)) {
                setFound();
            }
        });
        return found;
    }

    private Boolean checkAttributeExists(String name) {
        found = false;
        dataAttributes.forEach(o -> {
            if (o.getAttributeName().equalsIgnoreCase(name)) {
                setFound();
            }
        });
        return found;
    }

    private Boolean checkValueExists(String name) {
        found = false;
        dataAttributeValues.forEach(o -> {
            if (o.getAttributeValue().equalsIgnoreCase(name)) {
                setFound();
            }
        });
        return found;
    }

    private void setFound() {
        found = true;
    }

    public void buildTable() {
        tableAttributeSets.getColumns().clear();
        tableAttributes.getColumns().clear();
        tableAttributeValues.getColumns().clear();

        attributeSetName = createEditableColumn(LocalResource.getString("tablecol.name"), "left", AttributeSetInfoTable::attributeSetNameProperty);
        attributeName = createEditableColumn(LocalResource.getString("tablecol.name"), "left", AttributeInfoTable::attributeNameProperty);
        attributeLineNo = createEditableColumn(LocalResource.getString("tablecol.LineNo"), "center", AttributeInfoTable::attributeLineNoProperty);
        attributeValue = createEditableColumn(LocalResource.getString("tablecol.name"), "left", AttributeValueInfoTable::attributeValueProperty);

        attributeSetName.setPrefWidth(248.0);
        attributeName.setPrefWidth(252.0);
        attributeLineNo.setPrefWidth(60.0);
        attributeValue.setPrefWidth(248.0);

        tableAttributeSets.setItems(dataAttributeSets);
        tableAttributeSets.getColumns().addAll(attributeSetName);

        tableAttributes.setItems(dataAttributes);
        tableAttributes.getColumns().addAll(attributeName, attributeLineNo);

        tableAttributeValues.setItems(dataAttributeValues);
        tableAttributeValues.getColumns().addAll(attributeValue);

        createAttributeSetContext();
        createAttributeContext();
        createAttributeValueContext();
        tableAttributeSets.setStyle("-fx-border-color: red;");
    }

    private void addNewAttributeSet() {
        td = createTextDialog(actionButtons, "txtDialog.newAttributeSet");
        Optional<String> result = td.showAndWait();
        if (result.isPresent()) {
            newEntry = result.get();
            if (newEntry.isBlank()) {
                Dialogs.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.entryBlank"), (Stage) apAnchor.getScene().getWindow(), true);
                return;
            }
        } else {
            return;
        }
        if (!checkSetExists(newEntry)) {
            dataAttributeSets.add(new AttributeSetInfoTable(UUID.randomUUID().toString(), newEntry, localGuid));
            tableAttributeSets.getSelectionModel().selectLast();
            selectedSet = tableAttributeSets.getSelectionModel().getSelectedItem();
            setDirty.setValue(true);
        } else {
            Dialogs.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.entryExistsAttributeSet"), (Stage) apAnchor.getScene().getWindow(), newEntry, true);
            return;
        }
    }

    private void addNewAttribute() {
        td = createTextDialog(actionButtons, "txtDialog.newAttribute");
        Optional<String> result = td.showAndWait();
        if (result.isPresent()) {
            newEntry = result.get();
            if (newEntry.isBlank()) {
                Dialogs.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.entryBlank"), (Stage) apAnchor.getScene().getWindow(), true);
                return;
            }
        } else {
            return;
        }
        if (!checkAttributeExists(newEntry) && !attributeDataLogic.checkExists("attribute", "name", newEntry)) {
            selectedSet = tableAttributeSets.getSelectionModel().getSelectedItem();
            dataAttributes.add(new AttributeInfoTable(UUID.randomUUID().toString(), selectedSet.getId(), null, null, selectedSet.getSiteGuid(), newEntry));
            tableAttributes.getSelectionModel().selectLast();
            selectedAttribute = tableAttributes.getSelectionModel().getSelectedItem();
            attributeDirty.setValue(true);
        } else {
            Dialogs.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.entryExistsAttribute"), (Stage) apAnchor.getScene().getWindow(), newEntry, true);
        }
    }

    private void addNewAttributeValue() {
        selectedSet = tableAttributeSets.getSelectionModel().getSelectedItem();
        selectedAttribute = tableAttributes.getSelectionModel().getSelectedItem();
        if (selectedAttribute != null) {
            td = createTextDialog(actionButtons, "txtDialog.newAttributeValue");
            Optional<String> result = td.showAndWait();
            if (result.isPresent()) {
                newEntry = result.get();
                if (newEntry.isBlank()) {
                    Dialogs.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.entryBlank"), (Stage) apAnchor.getScene().getWindow(), true);
                    return;
                }
            } else {
                return;
            }
            if (!checkValueExists(newEntry) && !attributeDataLogic.checkExists("attributevalue", "attribute_id ='" + selectedAttribute.getAttributeId() + "' and value ", newEntry)) {
                dataAttributeValues.add(new AttributeValueInfoTable(UUID.randomUUID().toString(), selectedAttribute.getAttributeId(), newEntry, localGuid));
                tableAttributeValues.getSelectionModel().selectLast();
                selectedAttribute = tableAttributes.getSelectionModel().getSelectedItem();
                valueDirty.setValue(true);
            } else {
                Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.entryExistsAttributeValue"), (Stage) apAnchor.getScene().getWindow(),
                        new Object[]{newEntry, tableAttributes.getSelectionModel().getSelectedItem().getAttributeName()}, true);
            }
        }
    }

    private void deleteAttributeSet() {
        selectedSet = tableAttributeSets.getSelectionModel().getSelectedItem();
        if (attributeDataLogic.checkExists("products", "attributeset_id", selectedSet.getId())) {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.deleteFailedAttributeSetWithProduct"), (Stage) apAnchor.getScene().getWindow(), true);
            return;
        }
        if (attributeDataLogic.checkExists("attributeuse", "attributeset_id", selectedSet.getId())) {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.deleteFailedAttributeSet"), (Stage) apAnchor.getScene().getWindow(), true);
            return;
        }
        deletedSets.add(selectedSet.getId());
        tableAttributeSets.getItems().removeAll(tableAttributeSets.getSelectionModel().getSelectedItems());
        tableAttributeSets.getSelectionModel().selectFirst();
        selectedSet = tableAttributeSets.getSelectionModel().getSelectedItem();
        setDirty.setValue(true);
    }

    private void removeAttribute() {
        contextAttributesMenu.hide();
        selectedAttribute = tableAttributes.getSelectionModel().getSelectedItem();
        removedAttributes.add(selectedAttribute.getId());
        tableAttributes.getItems().removeAll(tableAttributes.getSelectionModel().getSelectedItems());
        tableAttributes.getSelectionModel().selectFirst();
        selectedAttribute = tableAttributes.getSelectionModel().getSelectedItem();
        attributeDirty.setValue(true);
    }

    private void deleteAttributeValue() {
        contextValuesMenu.hide();
        selectedValue = tableAttributeValues.getSelectionModel().getSelectedItem();
        deletedValues.add(selectedValue.getId());
        tableAttributeValues.getItems().removeAll(tableAttributeValues.getSelectionModel().getSelectedItems());
        valueDirty.setValue(true);
    }

    private void createAttributeSetContext() {
        //Add new entry
        MenuItem addNewSet = new MenuItem(LocalResource.getString("contextMenu.addAttributeSet", 32));
        addNewSet.setGraphic(IconFactory.getIconImage("add24.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextSetsMenu.getItems().add(addNewSet);
        addNewSet.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                addNewAttributeSet();
            }
        });

        MenuItem renameSet = new MenuItem(LocalResource.getString("contextMenu.renameEntry", 32));
        renameSet.setGraphic(IconFactory.getIconImage("rename.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextSetsMenu.getItems().add(renameSet);
        renameSet.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                td = createTextDialog(actionButtons, "contextMenu.renameAttributeSet");
                Optional<String> result = td.showAndWait();
                if (result.isPresent()) {
                    newEntry = result.get();
                    if (newEntry.isBlank()) {
                        Dialogs.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.entryBlank"), (Stage) apAnchor.getScene().getWindow(), true);
                        return;
                    }
                } else {
                    return;
                }
                if (!checkSetExists(newEntry)) {
                    index = tableAttributeSets.getSelectionModel().selectedIndexProperty().get();
                    tableAttributeSets.getItems().set(index, new AttributeSetInfoTable(selectedSet.getId(), newEntry, selectedSet.getSiteGuid()));
                    tableAttributeSets.getSelectionModel().select(index);
                    selectedSet = tableAttributeSets.getItems().get(index);
                    setDirty.setValue(true);
                } else {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.renameEntryExistsAttributeSet", 32), (Stage) apAnchor.getScene().getWindow(), newEntry, true);
                }
            }
        });
        contextSetsMenu.getItems().add(new SeparatorMenuItem());

        MenuItem saveSet = new MenuItem(LocalResource.getString("contextMenu.saveAttributeSet", 32));
        saveSet.setGraphic(IconFactory.getIconImage("save24.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextSetsMenu.getItems().add(saveSet);
        saveSet.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                contextSetsMenu.hide();
                saveSets();
            }
        });
        contextSetsMenu.getItems().add(new SeparatorMenuItem());

        contextDeleteSet = new MenuItem(LocalResource.getString("contextMenu.deleteAttributeSet"));
        contextDeleteSet.setGraphic(IconFactory.getIconImage("delete24.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextSetsMenu.getItems().add(contextDeleteSet);
        contextDeleteSet.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                deleteAttributeSet();
            }
        });
        tableAttributeSets.setContextMenu(contextSetsMenu);
    }

    private void createAttributeContext() {
//Create Context Menu for Attributes table        
        MenuItem showAvailableAttributes = new MenuItem(LocalResource.getString("contextMenu.showAttributes", 32));
        showAvailableAttributes.setGraphic(IconFactory.getIconImage("list24.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextAttributesMenu.getItems().add(showAvailableAttributes);
        showAvailableAttributes.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                Stage current = (Stage) apAnchor.getScene().getWindow();
                AttributeListController attributeListControl = null;
                try {
                    Stage showStage = new Stage();
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/uk/chromis/administration/attributes/attributelist.fxml"), LocalResource.resources);
                    attributeListControl = new AttributeListController();
                    loader.setController(attributeListControl);
                    Scene scene = new Scene(loader.load(), 340, 400);
                    scene.getStylesheets().add(LocalResource.cssResource);
                    attributeListControl.setMode(AttributeListController.MANAGEATTRIBUTES, null);
                    showStage.setScene(scene);
                    showStage.setX(current.getX() + (current.getWidth() / 2) - 170);
                    showStage.setY(current.getY() + (current.getHeight() / 2) - 200);
                    showStage.initStyle(StageStyle.UNDECORATED);
                    showStage.initModality(Modality.APPLICATION_MODAL);
                    showStage.showAndWait();
                } catch (Exception e) {
                    Dialogs.errorAlert(e, "AttributeList Panel ");
                }

                if (attributeListControl.getSelected() != null) {
                    deletedAttributes.add(attributeListControl.getSelected().getId());
                    attributeDirty.setValue(true);
                }
            }
        });

        MenuItem addNewAttribute = new MenuItem(LocalResource.getString("contextMenu.addExistingAttribute", 32));
        addNewAttribute.setGraphic(IconFactory.getIconImage("select24.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextAttributesMenu.getItems().add(addNewAttribute);
        addNewAttribute.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                Stage current = (Stage) apAnchor.getScene().getWindow();
                AttributeListController attributeListControl = null;
                try {
                    Stage showStage = new Stage();
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/uk/chromis/administration/attributes/attributelist.fxml"), LocalResource.resources);
                    attributeListControl = new AttributeListController();
                    loader.setController(attributeListControl);
                    Scene scene = new Scene(loader.load(), 340, 400);
                    scene.getStylesheets().add(LocalResource.cssResource);
                    attributeListControl.usedAttributes(tableAttributes.getItems());
                    attributeListControl.setMode(AttributeListController.SELECTATTRIBUTE, null);
                    showStage.setScene(scene);
                    showStage.setX(current.getX() + (current.getWidth() / 2) - 170);
                    showStage.setY(current.getY() + (current.getHeight() / 2) - 200);
                    showStage.initStyle(StageStyle.UNDECORATED);
                    showStage.initModality(Modality.APPLICATION_MODAL);
                    showStage.showAndWait();
                } catch (Exception e) {
                    Dialogs.errorAlert(e, "AttributeList Panel ");
                }

                if (attributeListControl.getSelected() != null) {
                    attributeInfo = attributeDataLogic.getAttributeInfoById(attributeListControl.getSelected().getId());
                    dataAttributes.add(new AttributeInfoTable(UUID.randomUUID().toString(),
                            selectedSet.getId(),
                            attributeInfo.getId(),
                            null,
                            attributeInfo.getSiteGuid(),
                            attributeInfo.getName()));
                    attributeDirty.setValue(true);
                }
            }
        });

        MenuItem createNewAttribute = new MenuItem(LocalResource.getString("contextMenu.addAttribute", 32));
        createNewAttribute.setGraphic(IconFactory.getIconImage("add24.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextAttributesMenu.getItems().add(createNewAttribute);
        createNewAttribute.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                addNewAttribute();
            }
        });

        MenuItem renameAttribute = new MenuItem(LocalResource.getString("contextMenu.renameEntry", 32));
        renameAttribute.setGraphic(IconFactory.getIconImage("rename.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextAttributesMenu.getItems().add(renameAttribute);
        renameAttribute.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                td = createTextDialog(actionButtons, "contextMenu.renameAttribute");
                Optional<String> result = td.showAndWait();
                if (result.isPresent()) {
                    newEntry = result.get();
                    if (newEntry.isBlank()) {
                        Dialogs.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.renameEntryBlank"), (Stage) apAnchor.getScene().getWindow(), true);
                        return;
                    }
                } else {
                    return;
                }

                if (!checkAttributeExists(newEntry) && !attributeDataLogic.checkExists("attribute", "name", newEntry)) {
                    index = tableAttributes.getSelectionModel().selectedIndexProperty().get();
                    tableAttributes.getItems().set(index, new AttributeInfoTable(selectedAttribute.getId(), selectedAttribute.getAttributeSet(),
                            selectedAttribute.getAttributeId(), selectedAttribute.getAttributeLineNo(), selectedAttribute.getSiteGuid(), newEntry));
                    tableAttributes.getSelectionModel().select(index);
                    selectedAttribute = tableAttributes.getItems().get(index);
                    attributeDirty.setValue(true);
                } else {
                    Dialogs.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.renameEntryExistsAttribute"), (Stage) apAnchor.getScene().getWindow(), newEntry, true);
                }
            }
        });
        contextAttributesMenu.getItems().add(new SeparatorMenuItem());

        MenuItem saveAttribute = new MenuItem(LocalResource.getString("contextMenu.saveAttribute", 32));
        saveAttribute.setGraphic(IconFactory.getIconImage("save24.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextAttributesMenu.getItems().add(saveAttribute);
        saveAttribute.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t
            ) {
                contextAttributesMenu.hide();
                saveAttributes();
            }
        });
        contextAttributesMenu.getItems().add(new SeparatorMenuItem());

        MenuItem removeAttribute = new MenuItem(LocalResource.getString("contextMenu.removeAttribute", 32));
        removeAttribute.setGraphic(IconFactory.getIconImage("remove24.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextAttributesMenu.getItems().add(removeAttribute);
        removeAttribute.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                removeAttribute();
            }
        });
        tableAttributes.setContextMenu(contextAttributesMenu);

        contextAttributesMenu.getItems().add(new SeparatorMenuItem());

        MenuItem deleteAttribute = new MenuItem(LocalResource.getString("contextMenu.deleteAttribute", 32));
        deleteAttribute.setGraphic(IconFactory.getIconImage("delete24.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextAttributesMenu.getItems().add(deleteAttribute);

        deleteAttribute.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {

                selectedAttribute = tableAttributes.getSelectionModel().getSelectedItem();
                if (!checkValueExists(newEntry)) {
                    Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.deleteFailedAttribute"), (Stage) apAnchor.getScene().getWindow(), true);
                    return;
                }
                removedAttributes.add(selectedAttribute.getId());
                deletedAttributes.add(selectedAttribute.getAttributeId());
                tableAttributes.getItems().removeAll(tableAttributes.getSelectionModel().getSelectedItems());
                tableAttributes.getSelectionModel().selectFirst();
                selectedAttribute = tableAttributes.getSelectionModel().getSelectedItem();
                attributeDirty.setValue(true);
            }
        });
        tableAttributes.setContextMenu(contextAttributesMenu);

    }

    private void createAttributeValueContext() {
        //Create Context Menu for Values table
        MenuItem addNewValue = new MenuItem(LocalResource.getString("contextMenu.addAttributeValue", 32));
        addNewValue.setGraphic(IconFactory.getIconImage("add24.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextValuesMenu.getItems().add(addNewValue);
        addNewValue.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                addNewAttributeValue();
            }
        });

        MenuItem renameValue = new MenuItem(LocalResource.getString("contextMenu.renameEntry", 32));
        renameValue.setGraphic(IconFactory.getIconImage("rename.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextValuesMenu.getItems().add(renameValue);
        renameValue.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                td = createTextDialog(actionButtons, "contextMenu.renameAttributeValue");
                Optional<String> result = td.showAndWait();
                if (result.isPresent()) {
                    newEntry = result.get();
                    if (newEntry.isBlank()) {
                        Dialogs.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.renameEntryBlank"), (Stage) apAnchor.getScene().getWindow(), true);
                        return;
                    }
                } else {
                    return;
                }

                if (!checkValueExists(newEntry) && !attributeDataLogic.checkExists("attributevalue", "attribute_id ='" + selectedAttribute.getAttributeId() + "' and value ", newEntry)) {
                    index = tableAttributeValues.getSelectionModel().selectedIndexProperty().get();
                    tableAttributeValues.getSelectionModel().select(index);
                    selectedValue = tableAttributeValues.getItems().get(index);
                    tableAttributeValues.getItems().set(index, new AttributeValueInfoTable(selectedValue.getId(), selectedValue.getAttributeId(),
                            newEntry, selectedValue.getSiteGuid()));
                    valueDirty.setValue(true);
                } else {
                    Dialogs.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.renameEntryExistsAttributeValue"), (Stage) apAnchor.getScene().getWindow(), newEntry, true);
                }
            }
        });
        contextValuesMenu.getItems().add(new SeparatorMenuItem());

        MenuItem saveValue = new MenuItem(LocalResource.getString("contextMenu.saveAttributeValues", 32));

        saveValue.setGraphic(IconFactory.getIconImage("save24.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextValuesMenu.getItems().add(saveValue);
        saveValue.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                contextValuesMenu.hide();
                List<AttributeValueInfoTable> list = tableAttributeValues.getItems();
                saveValues(list);
            }
        });
        contextValuesMenu.getItems().add(new SeparatorMenuItem());

        MenuItem deleteValue = new MenuItem(LocalResource.getString("contextMenu.deleteAttributeValue", 32));
        deleteValue.setGraphic(IconFactory.getIconImage("delete24.png", 23, 23));
        //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        contextValuesMenu.getItems().add(deleteValue);
        deleteValue.setOnAction(new EventHandler() {
            @Override
            public void handle(Event t) {
                deleteAttributeValue();
            }
        });
        tableAttributeValues.setContextMenu(contextValuesMenu);
    }

    private void populateSetsTable() {
        ArrayList<AttributeSetInfo> attributeSets = new ArrayList(attributeDataLogic.getAttributeSetsList());
        tableAttributeSets.getItems().clear();
        for (AttributeSetInfo c : attributeSets) {
            dataAttributeSets.add(new AttributeSetInfoTable(c.getId(), c.getName(), c.getSiteGuid()));
            tableAttributeSets.getSelectionModel().selectFirst();
        }
        selectedSet = tableAttributeSets.getSelectionModel().getSelectedItem();
    }

    private void saveAttributes() {
        removedAttributes.forEach((d) -> attributeDataLogic.runSQLQuery("delete from attributeuse where id = '" + d + "'"));
        deletedAttributes.forEach((d) -> attributeDataLogic.runSQLQuery("delete from attribute where id = '" + d + "'"));

        List<AttributeInfoTable> list = dataAttributes;

        list.forEach((s) -> {
            if (s.getAttributeId() == null) {
                String strAttributeID = UUID.randomUUID().toString();
                attributeDataLogic.attributeSave(new Object[]{strAttributeID, s.getAttributeName(), s.getSiteGuid()});
                s.setAttributeId(strAttributeID);
                attributeDataLogic.attributeUseSave(new Object[]{s.getId(), s.getAttributeSet(), strAttributeID, s.getAttributeLineNo(), s.getSiteGuid(), s.getAttributeName()});
            } else {
                attributeDataLogic.attributeSave(new Object[]{s.getAttributeId(), s.getAttributeName(), s.getSiteGuid()});
                if (s.getAttributeLineNo() == null || "".equals(s.getAttributeLineNo())) {
                    attributeDataLogic.attributeUseSave(new Object[]{s.getId(), s.getAttributeSet(), s.getAttributeId(), null, s.getSiteGuid(), s.getAttributeName()});
                } else {
                    attributeDataLogic.attributeUseSave(new Object[]{s.getId(), s.getAttributeSet(), s.getAttributeId(), Integer.valueOf(s.getAttributeLineNo()), s.getSiteGuid(), s.getAttributeName()});
                }
            }
        });
        Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.savedAttributes"), (Stage) apAnchor.getScene().getWindow(), true);
        attributeDirty.setValue(false);
    }

    private void saveSets() {
        deletedSets.forEach((d) -> attributeDataLogic.runSQLQuery("delete from attributeset where id = '" + d + "'"));
        tableAttributeSets.getItems().forEach((s) -> attributeDataLogic.attributeSetSave(new Object[]{s.getId(), s.getAttributeSetName(), s.getSiteGuid()}));
        Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.savedAttributeSets"), (Stage) apAnchor.getScene().getWindow(), true);
        setDirty.setValue(false);
    }

    private void saveValues(List<AttributeValueInfoTable> list) {
        deletedValues.forEach((d) -> attributeDataLogic.runSQLQuery("delete from attributevalue where id = '" + d + "'"));
        list.forEach((s) -> attributeDataLogic.attributeValueSave(new Object[]{s.getId(), s.getAttributeValue(), s.getSiteGuid(), s.getAttributeId()}));
        Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.savedAttributeValues"), (Stage) apAnchor.getScene().getWindow(), true);
        valueDirty.setValue(false);
    }

    public void showAttributeSets() {
        AttributeListController attributeListControl = null;
        if (tableAttributes.getItems().size() == 0) {
            return;
        }
        try {
            Stage showStage = new Stage();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uk/chromis/administration/attributes/attributelist.fxml"), LocalResource.resources);
            attributeListControl = new AttributeListController();
            loader.setController(attributeListControl);
            Scene scene = new Scene(loader.load(), 340, 400);
            scene.getStylesheets().add(LocalResource.cssResource);
            attributeListControl.usedAttributes(tableAttributes.getItems());
            attributeListControl.setMode(AttributeListController.SHOWSETS,
                    tableAttributes.getItems().get(tableAttributes.getSelectionModel().getSelectedIndex()).getAttributeId());
            showStage.setScene(scene);
            Stage current = (Stage) apAnchor.getScene().getWindow();
            showStage.setX(current.getX() + (current.getWidth() / 2) - 170);
            showStage.setY(current.getY() + (current.getHeight() / 2) - 200);
            showStage.initStyle(StageStyle.UNDECORATED);
            showStage.initModality(Modality.APPLICATION_MODAL);
            showStage.showAndWait();
        } catch (Exception e) {
            Dialogs.errorAlert(e, "AttributeList Panel ");
        }
    }

    public void showProducts() {
        AttributeListController attributeListControl = null;

        if (tableAttributeSets.getItems().size() == 0) {
            return;
        }
        try {
            Stage showStage = new Stage();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uk/chromis/administration/attributes/attributelist.fxml"), LocalResource.resources);
            attributeListControl = new AttributeListController();
            loader.setController(attributeListControl);
            Scene scene = new Scene(loader.load(), 340, 400);
            scene.getStylesheets().add(LocalResource.cssResource);
            attributeListControl.usedAttributes(tableAttributes.getItems());
            attributeListControl.setMode(AttributeListController.SHOWPRODUCTS,
                    tableAttributeSets.getItems().get(tableAttributeSets.getSelectionModel().getSelectedIndex()).getId());
            showStage.setScene(scene);
            Stage current = (Stage) apAnchor.getScene().getWindow();
            showStage.setX(current.getX() + (current.getWidth() / 2) - 170);
            showStage.setY(current.getY() + (current.getHeight() / 2) - 200);
            showStage.initStyle(StageStyle.UNDECORATED);
            showStage.initModality(Modality.APPLICATION_MODAL);
            showStage.showAndWait();
        } catch (Exception e) {
            Dialogs.errorAlert(e, "AttributeList Panel ");
        }
    }

    private void tableCommitChanges() {
        attributeSetName.setOnEditCommit(new EventHandler<TableColumn.CellEditEvent<AttributeSetInfoTable, String>>() {
            @Override
            public void handle(TableColumn.CellEditEvent<AttributeSetInfoTable, String> t) {
                index = t.getTablePosition().getRow();
                selectedSet = tableAttributeSets.getItems().get(index);

                if (t.getNewValue().isBlank()) {
                    tableAttributeSets.getItems().set(index, new AttributeSetInfoTable(selectedSet.getId(), t.getOldValue(), selectedSet.getSiteGuid()));
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.renameEntryBlank"), (Stage) apAnchor.getScene().getWindow(), true);
                    tableAttributeSets.getSelectionModel().select(index);
                    return;
                }

                if (!t.getOldValue().equals(t.getNewValue())) {
                    if (attributeDataLogic.checkExists("attributeset", "id !='" + selectedSet.getId() + "' and name", t.getNewValue())) {
                        tableAttributeSets.getItems().set(index, new AttributeSetInfoTable(selectedSet.getId(), t.getOldValue(), selectedSet.getSiteGuid()));
                        tableAttributeSets.getSelectionModel().select(index);
                        Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.renameEntryExistsAttributeSet"), (Stage) apAnchor.getScene().getWindow(), t.getNewValue(), true);
                    } else {
                        tableAttributeSets.getItems().set(index, new AttributeSetInfoTable(selectedSet.getId(), t.getNewValue(), selectedSet.getSiteGuid()));
                        setDirty.setValue(true);
                        tableAttributeSets.getSelectionModel().select(index);
                    }
                }
            }
        });

        attributeLineNo.setOnEditCommit(new EventHandler<TableColumn.CellEditEvent<AttributeInfoTable, String>>() {
            @Override
            public void handle(TableColumn.CellEditEvent<AttributeInfoTable, String> t) {
                index = t.getTablePosition().getRow();
                selectedAttribute = tableAttributes.getItems().get(index);
                tableAttributes.getItems().set(index, new AttributeInfoTable(selectedAttribute.getId(), selectedAttribute.getAttributeSet(),
                        selectedAttribute.getAttributeId(), t.getNewValue(), selectedAttribute.getSiteGuid(), selectedAttribute.getAttributeName()));
                attributeDirty.setValue(true);
            }
        });

        attributeName.setOnEditCommit(new EventHandler<TableColumn.CellEditEvent<AttributeInfoTable, String>>() {
            @Override
            public void handle(TableColumn.CellEditEvent<AttributeInfoTable, String> t) {
                index = t.getTablePosition().getRow();
                selectedAttribute = tableAttributes.getItems().get(index);
                if (t.getNewValue().isBlank()) {
                    tableAttributes.getItems().set(index, new AttributeInfoTable(selectedAttribute.getId(), selectedAttribute.getAttributeSet(),
                            selectedAttribute.getAttributeId(), selectedAttribute.getAttributeLineNo(), selectedAttribute.getSiteGuid(), t.getOldValue()));
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.renameEntryBlank"), (Stage) apAnchor.getScene().getWindow(), true);
                    tableAttributes.getSelectionModel().select(index);
                    return;
                }

                if (!t.getOldValue().equals(t.getNewValue())) {
                    if (attributeDataLogic.checkExists("attribute", "id !='" + selectedAttribute.getAttributeId() + "' and name ", t.getNewValue())) {
                        tableAttributes.getItems().set(index, new AttributeInfoTable(selectedAttribute.getId(), selectedAttribute.getAttributeSet(),
                                selectedAttribute.getAttributeId(), selectedAttribute.getAttributeLineNo(), selectedAttribute.getSiteGuid(), t.getOldValue()));
                        Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.renameEntryExistsAttribute"), (Stage) apAnchor.getScene().getWindow(), t.getNewValue(), true);
                    } else {
                        tableAttributes.getItems().set(index, new AttributeInfoTable(selectedAttribute.getId(), selectedAttribute.getAttributeSet(),
                                selectedAttribute.getAttributeId(), selectedAttribute.getAttributeLineNo(), selectedAttribute.getSiteGuid(), t.getNewValue()));
                        attributeDirty.setValue(true);
                        tableAttributes.getSelectionModel().select(index);
                    }
                }
            }
        }
        );

        attributeValue.setOnEditCommit(
                new EventHandler<TableColumn.CellEditEvent<AttributeValueInfoTable, String>>() {
            @Override
            public void handle(TableColumn.CellEditEvent<AttributeValueInfoTable, String> t) {
                index = t.getTablePosition().getRow();
                selectedValue = tableAttributeValues.getItems().get(index);

                if (t.getNewValue().isBlank()) {
                    tableAttributeValues.getItems().set(index, new AttributeValueInfoTable(selectedValue.getId(), selectedValue.getAttributeId(),
                            t.getOldValue(), selectedValue.getSiteGuid()));
                    Dialogs.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.renameEntryBlank"), (Stage) apAnchor.getScene().getWindow(), true);
                    tableAttributeValues.getSelectionModel().select(index);
                    return;
                }

                if (!t.getOldValue().equals(t.getNewValue())) {
                    if (!checkValueExists(t.getNewValue()) && !attributeDataLogic.checkExists("attributevalue", "attribute_id ='" + selectedAttribute.getAttributeId() + "' and value ", newEntry)) {
                        tableAttributeValues.getItems().set(index, new AttributeValueInfoTable(selectedValue.getId(), selectedValue.getAttributeId(),
                                t.getNewValue(), selectedValue.getSiteGuid()));
                        valueDirty.setValue(true);
                        tableAttributeValues.getSelectionModel().select(index);

                    } else {
                        tableAttributeValues.getItems().set(index, new AttributeValueInfoTable(selectedValue.getId(), selectedValue.getAttributeId(),
                                t.getOldValue(), selectedValue.getSiteGuid()));
                        Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.renameEntryExistsAttributeValue"), (Stage) apAnchor.getScene().getWindow(),
                                new Object[]{t.getNewValue(), tableAttributes.getSelectionModel().getSelectedItem().getAttributeName()}, true);
                        tableAttributeValues.getSelectionModel().select(index);
                    }
                }
            }
        }
        );
    }

    private void updateAttributesTable() {
        tableAttributes.getItems().clear();
        tableAttributeValues.getItems().clear();
        if (tableAttributeSets.getSelectionModel().getSelectedIndex() != -1) {
            selectedSet = tableAttributeSets.getSelectionModel().getSelectedItem();
            count = attributeDataLogic.countRecords("products", "attributeset_id", selectedSet.getId());
            lblAttributeProductUse.setText("Attribute set used by " + count + " product(s).");
            ArrayList<AttributeWithSetsInfo> attributeUse = new ArrayList(attributeDataLogic.getAttributesInSet(selectedSet.getId()));
            if (!attributeUse.isEmpty()) {
                attributeUse.forEach((c) -> dataAttributes.add(new AttributeInfoTable(c.getId(), c.getAttributeSet(), c.getAttributeId(), c.getLineNoString(), c.getSiteGuid(), c.getName())));
                tableAttributes.getSelectionModel().selectFirst();
                selectedAttribute = tableAttributes.getSelectionModel().getSelectedItem();
            } else {
                lblAttributeSetUse.setText("Attribute used in " + count + " attribute set(s).");
                selectedAttribute = null;
            }
        }
    }

    private void updateValuesTable() {
        if (tableAttributes.getSelectionModel().getSelectedIndex() != -1) {
            tableAttributeValues.getItems().clear();
            selectedAttribute = tableAttributes.getSelectionModel().getSelectedItem();
            count = attributeDataLogic.countRecords("attributeuse", "attribute_id", selectedAttribute.getAttributeId());
            lblAttributeSetUse.setText("Attribute used in " + count + " attribute set(s).");
            selectedSet = tableAttributeSets.getSelectionModel().getSelectedItem();
            ArrayList<AttributeValueInfo> attributeValues = new ArrayList(attributeDataLogic.getAttributeValueByUse(selectedAttribute.getAttributeId()));
            if (!attributeValues.isEmpty()) {
                attributeValues.forEach((c) -> dataAttributeValues.add(new AttributeValueInfoTable(c.getId(), selectedAttribute.getId(), c.getValue(), c.getSiteGuid())));
            }
            tableAttributeValues.getSelectionModel().selectFirst();
            selectedValue = tableAttributeValues.getSelectionModel().getSelectedItem();
        }
    }

    @Override
    public void addTableRow(Object o) {
    }

    @Override
    public void checkDirty() {
        saveRecord();
        return;
    }

    @Override
    public void deleteRecord() {
        AttributeSetInfoTable attributeSet;
        switch (selectedTable.getId()) {
            case "tableAttributeSets":
                deleteAttributeSet();
                break;
            case "tableAttributes":
                removeAttribute();
                break;
            case "tableAttributeValues":
                deleteAttributeValue();
                break;
        }
    }

    @Override
    public void mainTableListener() {
        // Add a focus listener for the Sets
        tableAttributeSets.focusedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (selectedTable.getId().equals("tableAttributeSets")) {
                return;
            }
            selectedTable = tableAttributeSets;
            tableAttributeSets.setStyle("-fx-border-color: red;");
            tableAttributes.setStyle("-fx-border-color: transparent;");
            tableAttributeValues.setStyle("-fx-border-color: transparent;");
            saveRecord();
        }
        );

        // Add a focus listener for the Attributes
        tableAttributes.focusedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (selectedTable.getId().equals("tableAttributes")) {
                return;
            }
            selectedTable = tableAttributes;
            tableAttributeSets.setStyle("-fx-border-color: transparent;");
            tableAttributes.setStyle("-fx-border-color: red;");
            tableAttributeValues.setStyle("-fx-border-color: transparent;");
            saveRecord();
        });

        // Add a focus listener for the Attributes
        tableAttributeValues.focusedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (selectedTable.getId().equals("tableAttributeValues")) {
                return;
            }
            selectedTable = tableAttributeValues;
            tableAttributeSets.setStyle("-fx-border-color: transparent;");
            tableAttributes.setStyle("-fx-border-color: transparent;");
            tableAttributeValues.setStyle("-fx-border-color: red;");
            saveRecord();
        });

        tableAttributeSets.getSelectionModel().selectedIndexProperty().addListener((obs, oldSelection, newSelection) -> {
            if (attributeDirty.getValue() & selectedTable.getId().equals("tableAttributes")) {
                return;
            }

            if (valueDirty.getValue() & selectedTable.getId().equals("tableAttributeValues")) {
                return;
            }

            updateAttributesTable();

            tableAttributeSets.getSelectionModel().select((Integer) newSelection);
            tableAttributeSets.getSelectionModel().getSelectedItem();
        });

        tableAttributes.getSelectionModel().selectedIndexProperty().addListener((obs, oldSelection, newSelection) -> {
            if (setDirty.getValue() & selectedTable.getId().equals("tableAttributeSets")) {
                updateValuesTable();
                return;
            }

            if (valueDirty.getValue() & selectedTable.getId().equals("tableAttributeValues")) {
                return;
            }
            updateValuesTable();
            tableAttributes.getSelectionModel().select((Integer) newSelection);
            tableAttributes.getSelectionModel().getSelectedItem();
        });

    }

    @Override
    public void newRecord() {
        AttributeSetInfoTable attributeSet;
        switch (selectedTable.getId()) {
            case "tableAttributeSets":
                addNewAttributeSet();
                break;
            case "tableAttributes":
                addNewAttribute();
                break;
            case "tableAttributeValues":
                addNewAttributeValue();
                break;
        }
    }

    @Override
    public void nextRow() {
        selectedTable.getSelectionModel().selectBelowCell();
        selectedTable.requestFocus();
    }

    @Override
    public void previousRow() {
        selectedTable.getSelectionModel().selectAboveCell();
        selectedTable.requestFocus();
    }

    @Override
    public void refreshRecords() {

    }

    @Override
    public void resetFields() {

    }

    @Override
    public Boolean saveRecord() {
        if (setDirty.getValue()) {
            if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.unsavedAttributeSets"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
                saveSets();
            }
            setDirty.setValue(false);
            deletedSets = new ArrayList<>();
            populateSetsTable();
        }

        if (attributeDirty.getValue()) {
            if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.unsavedAttributes"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
                saveAttributes();
            }
            attributeDirty.setValue(false);
            deletedAttributes = new ArrayList<>();
            removedAttributes = new ArrayList<>();
            populateSetsTable();
        }

        if (valueDirty.getValue()) {
            if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.unsavedAttributeValues"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
                List<AttributeValueInfoTable> list = tableAttributeValues.getItems();
                saveValues(list);
            }
            valueDirty.setValue(false);
            deletedValues = new ArrayList<>();
            populateSetsTable();
        }
        dirty.setValue(false);
        return true;
    }

    @Override
    public void searchRecords() {

    }

    @Override
    public void updateRow(Integer oldRow, Object o
    ) {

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
