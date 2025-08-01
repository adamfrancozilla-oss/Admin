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

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import uk.chromis.administration.base.BaseLocaleInfo;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

public class StockDiaryInfo extends BaseLocaleInfo {

    private SimpleStringProperty sequenceid = new SimpleStringProperty();
    private SimpleStringProperty diaryDate = new SimpleStringProperty();
    private SimpleIntegerProperty reason = new SimpleIntegerProperty();
    private SimpleStringProperty location = new SimpleStringProperty();
    private SimpleStringProperty product = new SimpleStringProperty();
    private SimpleStringProperty units = new SimpleStringProperty();
    private SimpleStringProperty price = new SimpleStringProperty();
    private SimpleStringProperty supplierName = new SimpleStringProperty();
    private SimpleStringProperty orderNumber = new SimpleStringProperty();
    private SimpleStringProperty user = new SimpleStringProperty();

    public StockDiaryInfo() {

    }

    public StockDiaryInfo(String sequenceid, String diaryDate, Integer reason, String location, String product, Double units, Double price, String supplierName, String orderNumber, String user) {
        this.sequenceid = new SimpleStringProperty(sequenceid);
        this.diaryDate = new SimpleStringProperty(diaryDate);
        this.reason = new SimpleIntegerProperty(reason);
        this.location = new SimpleStringProperty(location);
        this.product = new SimpleStringProperty(product);
        this.units = new SimpleStringProperty(localeString(units));
        this.price = new SimpleStringProperty(localeString(units * price));
        this.supplierName = new SimpleStringProperty(supplierName);
        this.orderNumber = new SimpleStringProperty(orderNumber);
        this.user = new SimpleStringProperty(user);
    }

    public String getSequenceId() {
        return sequenceid.get();
    }

    public SimpleStringProperty sequenceidProperty() {
        return sequenceid;
    }

    public SimpleStringProperty diaryDateProperty() {
        return diaryDate;
    }

    public SimpleStringProperty reasonProperty() {
        return new SimpleStringProperty(MovementReason.getReason(reason.getValue()));
    }

    public SimpleStringProperty locationProperty() {
        return location;
    }

    public SimpleStringProperty productProperty() {
        return product;
    }

    public SimpleStringProperty unitsProperty() {
        return units;
    }

    public SimpleStringProperty priceProperty() {
        if (price.getValue().contains("-")) {
            return new SimpleStringProperty(price.getValue().replace("-", ""));
        }
        return price;
    }

    public SimpleStringProperty supplierNameProperty() {
        return supplierName;
    }

    public SimpleStringProperty orderNumberProperty() {
        return orderNumber;
    }

    public SimpleStringProperty userProperty() {
        return user;
    }

    public String getDiaryDate() {
        return diaryDate.getValue();
    }

    public Integer getReason() {
        return reason.getValue();
    }

    public String getLocation() {
        return location.getValue();
    }

    public String getProduct() {
        return product.getValue();
    }

    public Double getUnits() {
        return parseLocaleString(units.getValue());
    }

    public Double getPrice() {
        return parseLocaleString(price.getValue());
    }

    public String getSupplierName() {
        return supplierName.getValue();
    }

    public String getOrderNumber() {
        return orderNumber.getValue();
    }

    public String getUser() {
        return user.getValue();
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                return new StockDiaryInfo(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getInt(3),
                        dr.getString(4),
                        dr.getString(5),
                        dr.getDouble(6),
                        dr.getDouble(7),
                        dr.getString(8),
                        dr.getString(9),
                        dr.getString(10)
                );
            }
        };
    }

}
