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

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import uk.chromis.administration.base.BaseLocaleInfo;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

public class ProductStockTableInfo extends BaseLocaleInfo {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty reference = new SimpleStringProperty();
    private SimpleStringProperty barcode = new SimpleStringProperty();
    private SimpleStringProperty name = new SimpleStringProperty();
    private SimpleStringProperty shortName = new SimpleStringProperty();
    private SimpleStringProperty category = new SimpleStringProperty();
    private SimpleStringProperty sellPrice = new SimpleStringProperty();
    private SimpleStringProperty buyPrice = new SimpleStringProperty();
    private SimpleStringProperty sellPriceInc = new SimpleStringProperty();
    private SimpleStringProperty siteguid = new SimpleStringProperty();
    private SimpleStringProperty location = new SimpleStringProperty();
    private SimpleDoubleProperty stock = new SimpleDoubleProperty();
    // private SimpleDoubleProperty packSize = new SimpleDoubleProperty();
    private TextField packSize;
    private CheckBox isSelected;
    private TextField orderQty;
    private TextField packCost;
    private Double qty;
   private Double size;

    public ProductStockTableInfo(String id, String reference, String barcode, String name, String shortName, String category, String sellPrice,
            String buyPrice, String sellPriceInc, Double qty, String siteguid, String location, Double size) {

        ProductStockTableInfo(id, reference, barcode, name, shortName, category, sellPrice, buyPrice, sellPriceInc, qty, siteguid, location, size, null, false);

    }

    public ProductStockTableInfo(String id, String reference, String barcode, String name, String shortName, String category, String sellPrice,
            String buyPrice, String sellPriceInc, Double qty, String siteguid, String location, Double size, Double stock, Boolean selected) {

        ProductStockTableInfo(id, reference, barcode, name, shortName, category, sellPrice, buyPrice, sellPriceInc, qty, siteguid, location, size, stock, selected);

    }

    private void ProductStockTableInfo(String id, String reference, String barcode, String name, String shortName, String category, String sellPrice,
            String buyPrice, String sellPriceInc, Double qty, String siteguid, String location, Double size, Double stock, Boolean selected) {

        this.id = new SimpleStringProperty(id);
        this.reference = new SimpleStringProperty(reference);
        this.barcode = new SimpleStringProperty(barcode);
        this.name = new SimpleStringProperty(name);
        this.shortName = new SimpleStringProperty(shortName);
        this.category = new SimpleStringProperty(category);
        this.sellPrice = new SimpleStringProperty(localeString(sellPrice));
        this.buyPrice = new SimpleStringProperty(localeString(buyPrice));
        this.sellPriceInc = new SimpleStringProperty(localeString(sellPriceInc));
        this.siteguid = new SimpleStringProperty(siteguid);
        this.location = new SimpleStringProperty(location);
        //this.packSize = new SimpleDoubleProperty(packSize);
        if (stock != null) {
            this.stock = new SimpleDoubleProperty(stock);
        }

        this.qty = qty;
        this.size = size;

        this.isSelected = new CheckBox();
        this.isSelected.setSelected(selected);
        this.isSelected.setDisable(false);
        this.isSelected.setStyle("-fx-opacity: 1;-fx-alignment: CENTER");

        packSize = new TextField(localeString(this.size));
        packSize.prefWidth(40);
        packSize.prefHeight(17);

        orderQty = new TextField(localeString(this.qty));
        orderQty.prefWidth(40);
        orderQty.prefHeight(17);

        packCost = new TextField(localeString(0.00));
        packCost.prefWidth(40);
        packCost.prefHeight(17);

        packSize.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                packSize.setText(oldValue);
            }
            dirty.setValue(true);
        });

        packSize.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                packCost.setText(localeString(
                        (packSize.getText().equals(".") || orderQty.getText().equals(",") || orderQty.getText().isEmpty()) ? 0.00 : parseLocaleString(orderQty.getText())));
                packCost.setText(localeString(
                        (orderQty.getText().equals(".") || orderQty.getText().equals(",") || orderQty.getText().isEmpty()) ? 0.00 : 
                                parseLocaleString(packSize.getText()) * parseLocaleString(orderQty.getText()) * parseLocaleString(getBuyPrice())));

            }
        });

        orderQty.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                orderQty.setText(oldValue);
            }
            dirty.setValue(true);
        });

        orderQty.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                orderQty.setText(localeString(
                        (orderQty.getText().equals(".") || orderQty.getText().equals(",") || orderQty.getText().isEmpty()) ? 0.00 : parseLocaleString(orderQty.getText())));
                packCost.setText(localeString(
                        (orderQty.getText().equals(".") || orderQty.getText().equals(",") || orderQty.getText().isEmpty()) ? 0.00 : 
                                 parseLocaleString(packSize.getText()) * parseLocaleString(orderQty.getText()) * parseLocaleString(getBuyPrice())));

            }
        });

        packCost.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                packCost.setText(oldValue);
            }
            dirty.setValue(true);
        });

        packCost.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                packCost.setText(localeString(
                        (packCost.getText().equals(".") || packCost.getText().equals(",") || packCost.getText().isEmpty()) ? 0.00 : parseLocaleString(packCost.getText())));
            }
        });

//        orderQty.disableProperty().set(true);
//        packCost.disableProperty().set(true);
//        isSelected.selectedProperty().addListener((new ChangeListener<Boolean>() {
//            public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
//                orderQty.disableProperty().set(!newValue);
//                packCost.disableProperty().set(!newValue);
//                dirty.setValue(true);
//            }
//        }));

        packSize.disableProperty().set(true);
        orderQty.disableProperty().set(true);
        packCost.disableProperty().set(true);
        isSelected.selectedProperty().addListener((new ChangeListener<Boolean>() {
            public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
                packSize.disableProperty().set(!newValue);
                orderQty.disableProperty().set(!newValue);
                packCost.disableProperty().set(!newValue);
                dirty.setValue(true);
            }
        }));

        this.packSize.disableProperty().set(!selected);
        this.orderQty.disableProperty().set(!selected);
        this.packCost.disableProperty().set(!selected);
    }

    public String getLocation() {
        return location.get();
    }

    public Double getStock() {
        return Double.valueOf(stock.get());
    }

    public void setStock(Double stock) {
        this.stock = new SimpleDoubleProperty(stock);
    }

    public String getSiteguid() {
        return siteguid.get();
    }

    public void resetOrderQty() {
        orderQty.setText("0.00");
    }

        public void resetPackSize() {
        packSize.setText("100.00");
    }
    
    
    public TextField getOrderQty() {
        return orderQty;
    }

    
        public TextField getPackSize() {
        return packSize;
    }
    
    
    public void setOrderQty(TextField orderQty) {
        this.orderQty = orderQty;
    }

        public void setPackSize(TextField packSize) {
        this.packSize = packSize;
    }
    
    
    public Double getQty() {
        return parseLocaleString(orderQty.getText());
    }

        public Double getSize() {
        return parseLocaleString(packSize.getText());
    }
    
    
    public void restoreStockLevel() {
        orderQty.setText(localeString(getStock()));
    }

    
    public void setQty(Double qty) {
        this.qty = qty;
    }

       public void setSize(Double size) {
        this.size = size;
    }

    public void resetPackCost() {
        packCost.setText("0.00");
    }

    public TextField getPackCost() {
        return packCost;
    }

    public void setPackCost(TextField PackCost) {
        this.packCost = PackCost;
    }

    public Double getCost() {
        return parseLocaleString(packCost.getText());
    }

    public CheckBox getIsSelected() {
        return isSelected;
    }

    public void setIsSelected(CheckBox order) {
        this.isSelected = order;
    }

    public void setSelected(Boolean value) {
        isSelected.setSelected(value);
    }

    public String getId() {
        return id.get();
    }

    public SimpleStringProperty idProperty() {
        return id;
    }

    public String getReference() {
        return reference.get();
    }

    public SimpleStringProperty referenceProperty() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference.set(reference);
    }

    public String getBarcode() {
        return barcode.get();
    }

    public SimpleStringProperty barcodeProperty() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode.set(barcode);
    }

    public String getName() {
        return name.get();
    }

    public SimpleStringProperty nameProperty() {
        return name;
    }

    public void setName(String name) {
        this.name.set(name);
    }

    public String getShortName() {
        return shortName.get();
    }

    public SimpleStringProperty shortNameProperty() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName.set(shortName);
    }

    public String getCategory() {
        return category.get();
    }

    public SimpleStringProperty categoryProperty() {
        return category;
    }

    public void setCategory(String category) {
        this.category.set(category);
    }

    public String getSellPriceInc() {
        return sellPriceInc.get();
    }

    public SimpleStringProperty sellPriceIncProperty() {
        return sellPriceInc;
    }

    public void setSellPriceInc(String sellPriceInc) {
        this.sellPriceInc.set(sellPriceInc);
    }

    public String getSellPrice() {
        return sellPrice.get();
    }

    public SimpleStringProperty sellPriceProperty() {
        return sellPrice;
    }

    public void setSellPrice(String sellPrice) {
        this.sellPrice.set(sellPrice);
    }

    public String getBuyPrice() {
        return buyPrice.get();
    }

    public SimpleStringProperty buyPriceProperty() {
        return buyPrice;
    }

    public void setBuyPrice(String buyPrice) {
        this.buyPrice.set(buyPrice);
    }

    public static SerializerRead getSerializerRead() {
        return (DataRead dr) -> {
            ProductStockTableInfo stockProduct = new ProductStockTableInfo(
                    dr.getString(1), //id
                    dr.getString(2), //reference
                    dr.getString(3), //barcode
                    dr.getString(4), //name
                    dr.getString(5), //shortname
                    dr.getString(6), //category
                    dr.getString(7), //sellprice
                    dr.getString(8), //buyprice
                    dr.getString(9), //sellpriceinc
                    dr.getDouble(10), //units 
                    dr.getString(11), //siteguid
                    dr.getString(12), //location
                    dr.getDouble(13),
                    dr.getDouble(10),
                    false//stock
            );
            return stockProduct;
        };
    }

}
