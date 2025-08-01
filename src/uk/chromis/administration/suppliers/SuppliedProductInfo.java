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


package uk.chromis.administration.suppliers;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import uk.chromis.administration.base.BaseLocaleInfo;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

/**
 *
 * @author John
 */
public class SuppliedProductInfo extends BaseLocaleInfo {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty productId = new SimpleStringProperty();
    private SimpleStringProperty supplierId = new SimpleStringProperty();
    private SimpleStringProperty productName = new SimpleStringProperty();
    private SimpleStringProperty supplierCode = new SimpleStringProperty();
    private SimpleStringProperty uomId = new SimpleStringProperty();
    private SimpleDoubleProperty uomfactor = new SimpleDoubleProperty();
    private SimpleStringProperty uomdescription = new SimpleStringProperty();
    private CheckBox order;
    private TextField orderQty;
    private TextField packCost;
    private SimpleDoubleProperty taxrate = new SimpleDoubleProperty();

    public SuppliedProductInfo(String id, String productId, String supplierId, String productName, String supplierCode, String uomId,
            String uomdescription, Double uomfactor, Double packcost, Double taxrate) {
        this.id = new SimpleStringProperty(id);
        this.productId = new SimpleStringProperty(productId);
        this.supplierId = new SimpleStringProperty(supplierId);
        this.productName = new SimpleStringProperty(productName);
        this.supplierCode = new SimpleStringProperty(supplierCode);
        this.uomId = new SimpleStringProperty(uomId);
        this.uomdescription = new SimpleStringProperty(uomdescription);
        this.uomfactor = new SimpleDoubleProperty(uomfactor);
        this.taxrate = new SimpleDoubleProperty(taxrate);
        packCost = new TextField(String.format(currentLocale,"%.2f", packcost));
    }

    public SuppliedProductInfo(String id, String productId, String supplierId, String productName, String supplierCode, String uomId,
            String uomdescription, Double uomfactor, Boolean accountactive, Double packcost, Double taxrate) {
        this.id = new SimpleStringProperty(id);
        this.productId = new SimpleStringProperty(productId);
        this.supplierId = new SimpleStringProperty(supplierId);
        this.productName = new SimpleStringProperty(productName);
        this.supplierCode = new SimpleStringProperty(supplierCode);
        this.uomId = new SimpleStringProperty(uomId);
        this.uomdescription = new SimpleStringProperty(uomdescription);
        this.uomfactor = new SimpleDoubleProperty(uomfactor);
        this.taxrate = new SimpleDoubleProperty(taxrate);

        orderQty = new TextField("1");
        orderQty.prefWidth(40);
        orderQty.prefHeight(17);

        packCost = new TextField(localeString( packcost));
        packCost.prefWidth(40);
        packCost.prefHeight(17);

        this.order = new CheckBox();
        order.disableProperty().set(!accountactive);
        if (!accountactive) {
            order.setSelected(accountactive);
            packCost.disableProperty().set(!accountactive);
        }

        orderQty.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("\\d*?")) {
                orderQty.setText(oldValue);
            }
        });

        orderQty.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                orderQty.setText((orderQty.getText().isEmpty()) ? "1" : orderQty.getText());
            }
        });

        packCost.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                packCost.setText(oldValue);
            }
        });

        packCost.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                packCost.setText(String.format(currentLocale,"%.2f",
                        (packCost.getText().equals(".") || packCost.getText().equals(",") || packCost.getText().isEmpty()) ? 0.00 : Double.valueOf(packCost.getText())));
            }
        });

        orderQty.disableProperty().set(true);
        packCost.disableProperty().set(true);
        order.selectedProperty().addListener((new ChangeListener<Boolean>() {
            public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
                orderQty.disableProperty().set(!newValue);
                packCost.disableProperty().set(!newValue);
            }
        }));
    }

    public void setSelected(Boolean value) {
        order.setSelected(value);
    }

    public void restoreStockLevel() {
        orderQty.setText("1");
    }

    public SimpleStringProperty supplierCodeProperty() {
        return supplierCode;
    }

    public SimpleStringProperty productNameProperty() {
        return productName;
    }

    public SimpleStringProperty uomdescriptionProperty() {
        return uomdescription;
    }

    public SimpleDoubleProperty uomfactorProperty() {
        return uomfactor;
    }

    public void resetOrderQty() {
        orderQty.setText("1");
    }

    public TextField getOrderQty() {
        return orderQty;
    }

    public void setOrderQty(TextField orderQty) {
        this.orderQty = orderQty;
    }

    public Double getQty() {
        return parseLocaleString(orderQty.getText());
    }

    public TextField getPackCost() {
        return packCost;
    }

    public Double getCost() {
        return parseLocaleString(packCost.getText());
    }

    public void setPackCost(TextField packcost) {
        this.packCost = orderQty;
    }

    public CheckBox getOrder() {
        return order;
    }

    public void setOrder(CheckBox order) {
        this.order = order;
    }

    public void setOrder(Boolean value) {
        order.setSelected(value);
    }

    public String getId() {
        return id.get();
    }

    public String getProductId() {
        return productId.get();
    }

    public String getSupplierId() {
        return supplierId.get();
    }

    public String getSupplierCode() {
        return supplierCode.get();
    }

    public String getUomId() {
        return uomId.get();
    }

    public String getProductName() {
        return productName.get();
    }

    public Boolean getOrderProduct() {
        return order.isSelected();
    }

    public String getUomDescription() {
        return uomdescription.get();
    }

    public Double getUomFactor() {
        return uomfactor.get();
    }

    public Double getTaxRate() {
        return taxrate.get();
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                return new SuppliedProductInfo(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getString(3),
                        dr.getString(4),
                        dr.getString(5),
                        dr.getString(6),
                        dr.getString(7),
                        dr.getDouble(8),
                        dr.getBoolean(9),
                        dr.getDouble(10),
                        dr.getDouble(11)
                );
            }
        };
    }

}
