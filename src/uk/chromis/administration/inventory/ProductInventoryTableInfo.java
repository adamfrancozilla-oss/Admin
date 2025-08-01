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

import java.text.SimpleDateFormat;
import java.util.Calendar;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TextField;
import uk.chromis.administration.base.BaseLocaleInfo;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;
import uk.chromis.globals.SystemProperty;
import java.sql.Timestamp;
import java.util.Date;
import javafx.beans.property.SimpleIntegerProperty;

public class ProductInventoryTableInfo extends BaseLocaleInfo {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty reference = new SimpleStringProperty();
    private SimpleStringProperty barcode = new SimpleStringProperty();
    private SimpleStringProperty name = new SimpleStringProperty();
    private SimpleStringProperty category = new SimpleStringProperty();
    private SimpleStringProperty location = new SimpleStringProperty();
    private SimpleStringProperty locationid = new SimpleStringProperty();
    private SimpleStringProperty siteguid = new SimpleStringProperty();
    private SimpleIntegerProperty stockDiarySequence = new SimpleIntegerProperty();
    private SimpleStringProperty calculatedQty = new SimpleStringProperty();

    private final InventoryDataLogic inventoryDataLogic = new InventoryDataLogic();

    private TextField stockQty;
    private TextField countDate;
    private Calendar cal = Calendar.getInstance();
    private SimpleDateFormat dateFormat = new SimpleDateFormat(SystemProperty.DATE);
    private Timestamp timeStamp;

    public ProductInventoryTableInfo(String id, String reference, String barcode, String name, String category,
            String location, String locationid, String siteguid, Double count, Date countdate, Integer sequence, Double calculatedQty) {

        this.id = new SimpleStringProperty(id);
        this.reference = new SimpleStringProperty(reference);
        this.barcode = new SimpleStringProperty(barcode);
        this.name = new SimpleStringProperty(name);
        this.category = new SimpleStringProperty(category);
        this.location = new SimpleStringProperty(location);
        this.locationid = new SimpleStringProperty(locationid);
        this.siteguid = new SimpleStringProperty(siteguid);
        this.stockDiarySequence = new SimpleIntegerProperty(sequence);
        this.calculatedQty = new SimpleStringProperty(localeString(String.format("%.2f", calculatedQty)));

        if (!SystemProperty.DATE.isBlank()) {
            dateFormat = new SimpleDateFormat(SystemProperty.DATE);
        }

        stockQty = new TextField(localeString(String.format("%.2f", count)));
        stockQty.prefWidth(40);
        stockQty.prefHeight(17);

        stockQty.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                stockQty.setText(oldValue);
            }
            dirty.setValue(true);
        });

        stockQty.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                stockQty.setText(localeString(
                        (stockQty.getText().equals(".") || stockQty.getText().equals(",") || stockQty.getText().isEmpty()) ? 0.00 : parseLocaleString(stockQty.getText())));
                if (parseLocaleString(stockQty.getText()) != 0.00) {
                    countDate.setText(dateFormat.format(cal.getTime()));
                    timeStamp = new Timestamp(new java.util.Date().getTime());
                    this.stockDiarySequence = new SimpleIntegerProperty(inventoryDataLogic.getStockDiarySequence());
                }
            }
        });

        countDate = new TextField("");
        countDate.prefWidth(50);
        countDate.prefHeight(17);
        countDate.setEditable(false);

        if (countdate != null) {
            countDate.setText(dateFormat.format(countdate.getTime()));
            timeStamp = new Timestamp(countdate.getTime());
        }
    }

    public String getLocation() {
        return location.get();
    }

    public String getLocationID() {
        return locationid.get();
    }

    public String getSiteguid() {
        return siteguid.get();
    }

    public String getId() {
        return id.get();
    }

    public SimpleStringProperty idProperty() {
        return id;
    }

    public SimpleStringProperty calculatedQtyProperty() {
        return calculatedQty;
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

    public String getCategory() {
        return category.get();
    }

    public SimpleStringProperty categoryProperty() {
        return category;
    }

    public void setCategory(String category) {
        this.category.set(category);
    }

    public void resetOrderQty() {
        stockQty.setText("0.00");
    }

    public TextField getStockQty() {
        return stockQty;
    }

    public void setStockQty(TextField stockQty) {
        this.stockQty = stockQty;
    }

    public Double getQty() {
        return parseLocaleString(stockQty.getText());
    }

    public TextField getCountDate() {
        return countDate;
    }

    public Timestamp getCountedDate() {
        return timeStamp;
    }

    public Integer getStockDiarySequence() {
        return stockDiarySequence.get();
    }

    public static SerializerRead getSerializerRead() {

        return (DataRead dr) -> {
            ProductInventoryTableInfo stockProduct = new ProductInventoryTableInfo(
                    dr.getString(1), //id
                    dr.getString(2), //reference
                    dr.getString(3), //barcode
                    dr.getString(4), //name
                    dr.getString(5), //category
                    dr.getString(6), //location
                    dr.getString(7), //locationid
                    dr.getString(8), //siteguid 
                    dr.getDouble(9),
                    dr.getTimestamp(10),
                    dr.getInt(11),
                    dr.getDouble(12)
            );
            return stockProduct;
        };
    }

}
