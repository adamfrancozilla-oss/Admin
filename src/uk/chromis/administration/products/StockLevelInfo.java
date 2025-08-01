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


package uk.chromis.administration.products;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TextField;
import uk.chromis.administration.base.BaseLocaleInfo;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

/**
 *
 * @author Administrator
 */
public class StockLevelInfo extends BaseLocaleInfo {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty locationId = new SimpleStringProperty();
    private SimpleStringProperty locationName = new SimpleStringProperty();
    private SimpleStringProperty product = new SimpleStringProperty();
    private SimpleDoubleProperty current = new SimpleDoubleProperty();
    private SimpleStringProperty siteguid = new SimpleStringProperty();
    private TextField minimumLevel;
    private TextField maximimLevel;

    public StockLevelInfo(String id, String locationId, String locationName, String product, Double current, Double minimum, Double maximum, String siteguid) {

        this.id = new SimpleStringProperty(id);
        this.locationId = new SimpleStringProperty(locationId);
        this.locationName = new SimpleStringProperty(locationName);
        this.product = new SimpleStringProperty(product);
        this.siteguid = new SimpleStringProperty(siteguid);
        this.current = new SimpleDoubleProperty(current);

        minimumLevel = new TextField(localeString( minimum));
        minimumLevel.prefWidth(40);
        minimumLevel.prefHeight(17);

        maximimLevel = new TextField(localeString( maximum));
        maximimLevel.prefWidth(40);
        maximimLevel.prefHeight(17);

        minimumLevel.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                minimumLevel.setText(oldValue);
            }
            dirty.setValue(true);
        });

        minimumLevel.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                minimumLevel.setText(localeString(
                        (minimumLevel.getText().equals(".") || minimumLevel.getText().equals(",") || minimumLevel.getText().isEmpty()) ? 0.00 : parseLocaleString(minimumLevel.getText())));
            }
        });

        maximimLevel.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                maximimLevel.setText(oldValue);
            }
            dirty.setValue(true);
        });

        maximimLevel.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                maximimLevel.setText(localeString(
                        (maximimLevel.getText().equals(".") || maximimLevel.getText().equals(",") || maximimLevel.getText().isEmpty()) ? 0.00 : parseLocaleString(maximimLevel.getText())));
            }
        });

    }

    public StockLevelInfo() {

    }

    public void setId(String id) {
        this.id = new SimpleStringProperty(id);
    }

    public String getId() {
        return id.get();
    }

    public void setLocationIOd(String locationId) {
        this.locationId = new SimpleStringProperty(locationId);
    }

    public String getLocationId() {
        return locationId.get();
    }

    public void setLocationName(String locationName) {
        this.locationName = new SimpleStringProperty(locationName);
    }

    public String getLocationName() {
        return locationName.get();
    }

    public void setProduct(String product) {
        this.product = new SimpleStringProperty(product);
    }

    public String getProduct() {
        return product.get();
    }

    public void setSiteguid(String siteguid) {
        this.siteguid = new SimpleStringProperty(siteguid);
    }

    public String getSiteguid() {
        return siteguid.get();
    }

    public void resetMinimumLevel() {
        minimumLevel.setText("0");
    }

    public void setMinimumLevel(TextField orderQty) {
        this.minimumLevel = orderQty;
    }

    public Double getMinimum() {
        return parseLocaleString(minimumLevel.getText());
    }

    public TextField getMinimumLevel() {
        return minimumLevel;
    }

    public void resetMaximumLevel() {
        maximimLevel.setText("0");
    }

    public void setMaximumLevel(TextField orderQty) {
        this.maximimLevel = orderQty;
    }

    public TextField getMaximumLevel() {
        return maximimLevel;
    }

    public Double getMaximum() {
        return parseLocaleString(maximimLevel.getText());
    }

    public Double getCurrent() {
        return current.get();
    }
    
    public static SerializerRead getSerializerRead() {
        return (DataRead dr) -> {
            StockLevelInfo levels = new StockLevelInfo(
                    dr.getString(1),
                    dr.getString(2),
                    dr.getString(3),
                    dr.getString(4),
                    dr.getDouble(5),
                    dr.getDouble(6),
                    dr.getDouble(7),
                    dr.getString(8));
            return levels;
        };
    }
}
