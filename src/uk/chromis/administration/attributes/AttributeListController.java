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
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import java.net.URL;
import java.util.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.util.Callback;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.globals.IconFactory;
import uk.chromis.pos.forms.LocalResource;

public class AttributeListController implements Initializable {

    public Label lblAttributeTitle;

    public Button btnAction;

    public TableView<AttributeListInfoTable> attributeListTable = new TableView<>();
    private ObservableList<AttributeListInfoTable> attributeSets = FXCollections.observableArrayList();
    private ObservableList<AttributeInfoTable> usedAttributes = FXCollections.observableArrayList();
    private AttributeListInfoTable selected;

    public TableColumn attribute;
    public TableColumn inUse;
    public Label lblAttributeType;

    public static final Integer MANAGEATTRIBUTES = 0;
    public static final Integer SELECTATTRIBUTE = 1;
    public static final Integer SHOWPRODUCTS = 2;
    public static final Integer SHOWSETS = 3;

    private final AttributeDataLogic attributeDataLogic = new AttributeDataLogic();

    private Integer mode = 0;
    private String value;

    public void initialize(URL location, ResourceBundle resources) {

    }

    public void setMode(Integer mode, String value) {
        this.mode = mode;
        this.value = value;
        btnAction.setText((mode == 0) ? LocalResource.getString("btn.deleteAttribute") : LocalResource.getString("btn.action"));
        buildTable();
    }

    public void usedAttributes(ObservableList<AttributeInfoTable> usedAttributes) {
        this.usedAttributes = usedAttributes;
    }

    public void buildTable() {
        attribute.getStyleClass().add("left");
        attribute.setCellValueFactory(new PropertyValueFactory<>("attribute"));

        //Manage Attributes
        if (mode == 0) {
            inUse.getStyleClass().add("center");
            inUse.setCellFactory((tableColumn) -> {
                return new TableCell<AttributeListInfoTable, String>() {
                    @Override
                    protected void updateItem(String text, boolean empty) {
                        if (!empty) {
                            setGraphic((getTableView().getItems().get(indexProperty().getValue()).isInUse()) ? IconFactory.getIconImage("tick.png") : null);
                        }
                    }
                };
            });

            List<AttributeCountInfo> attributes = new ArrayList<>(attributeDataLogic.getAttribueCount());
            attributes.forEach((a) -> {
                attributeSets.add(new AttributeListInfoTable(a.getId(), a.getName(), a.getCount()));
            });
        } else {
            attributeListTable.getColumns().remove(inUse);
            attribute.setPrefWidth(306);
            List<AttributeValueInfo> attributes;
            switch (mode) {
                case 1:
                    attributes = new ArrayList<>(attributeDataLogic.getAttributes());
                    attributes.forEach((AttributeValueInfo a) -> {
                        usedAttributes.forEach((AttributeInfoTable u) -> {
                            a.setValue(a.getValue().equals(u.getAttributeName()) ? "!!removed!!" : a.getValue());
                        });
                    });
                    attributes.forEach((a) -> {
                        if (!a.getValue().equals("!!removed!!")) {
                            attributeSets.add(new AttributeListInfoTable(a.getId(), a.getValue(), 0));
                        }
                    });
                    break;
                case 2:
                    btnAction.setVisible(false);
                    lblAttributeType.setText(LocalResource.getString("lbl.productUsingSet"));
                    attribute.setText(LocalResource.getString("lbl.productsTitle"));
                    attributes = new ArrayList<>(attributeDataLogic.getProductsByAtrributeSet(value));
                    attributes.forEach((a) -> {
                        attributeSets.add(new AttributeListInfoTable(a.getId(), a.getValue(), 0));
                    });
                    break;
                case 3:
                    btnAction.setVisible(false);
                    lblAttributeType.setText(LocalResource.getString("lbl.setUsingAttributes"));
                    attribute.setText(LocalResource.getString("lbl.attributeSet"));
                    attributes = new ArrayList<>(attributeDataLogic.getAtrributeSetByAttribute(value));
                    attributes.forEach((a) -> {
                        attributeSets.add(new AttributeListInfoTable(a.getId(), a.getValue(), 0));
                    });
                    break;
            }

        }
        attributeListTable.setItems(attributeSets);
    }

    public void action() {
        selected = attributeListTable.getSelectionModel().getSelectedItem();
        if (mode == 0) {
            if (selected == null) {
                attributeListTable.getSelectionModel().clearSelection();
                return;
            }
            if (selected.isInUse()) {
                Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.deleteFailedAttribute"), (Stage) btnAction.getScene().getWindow(), true);
                return;
            }
        }

        Stage current = (Stage) btnAction.getScene().getWindow();
        current.close();
    }

    public AttributeListInfoTable getSelected() {
        return selected;
    }

    public void exit() {
        selected = null;
        Stage current = (Stage) btnAction.getScene().getWindow();
        current.close();
    }

}
