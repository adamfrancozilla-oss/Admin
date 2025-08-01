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
import uk.chromis.administration.base.BaseLocaleInfo;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

/**
 *
 * @author Administrator
 */
public class BarcodeInfo extends BaseLocaleInfo {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty productid = new SimpleStringProperty();
    private SimpleStringProperty barcode = new SimpleStringProperty();
    private SimpleStringProperty sellQty = new SimpleStringProperty();
    private SimpleStringProperty uomid = new SimpleStringProperty();
    private SimpleDoubleProperty uomfactor = new SimpleDoubleProperty();
    private SimpleStringProperty uomdescription = new SimpleStringProperty();

    public BarcodeInfo(String id, String productid, String barcode, Double sellQty, String uomid, Double uomfactor, String uomdescription) {
        this.id = new SimpleStringProperty(id);
        this.productid = new SimpleStringProperty(productid);
        this.barcode = new SimpleStringProperty(barcode);
        this.sellQty = new SimpleStringProperty(localeString(sellQty));
        this.uomid = new SimpleStringProperty(uomid);
        this.uomfactor = new SimpleDoubleProperty(uomfactor);
        this.uomdescription = new SimpleStringProperty(uomdescription);
    }

    public BarcodeInfo() {

    }

    public SimpleStringProperty getBarcodeProperty() {
        return barcode;
    }

    public SimpleStringProperty getUomdescriptionProperty() {
        return uomdescription;
    }

    public void setId(String id) {
        this.id = new SimpleStringProperty(id);
    }

    public SimpleStringProperty sellQtyProperty() {
        return sellQty;
    }
    
    public void setProductId(String productid) {
        this.productid = new SimpleStringProperty(productid);
    }

    public void setBarcode(String barcode) {
        this.barcode = new SimpleStringProperty(barcode);
    }

    public void setSellQty(Double sellQty) {
        this.sellQty = new SimpleStringProperty(localeString(sellQty));
    }

    public void setUomId(String uomid) {
        this.uomid = new SimpleStringProperty(uomid);
    }

    public void setUomFactor(Double uomfactor) {
        this.uomfactor = new SimpleDoubleProperty(uomfactor);
    }

    public void setUomDescription(String uomdescription) {
        this.uomdescription = new SimpleStringProperty(uomdescription);
    }

    public String getId() {
        return id.get();
    }

    public String getProductid() {
        return productid.get();
    }

    public String getBarcode() {
        return barcode.get();
    }

    public Double getSellQty() {
        return parseLocaleString(sellQty.get());
    }

    public String getUomid() {
        return uomid.get();
    }

    public Double getUomfactor() {
        return uomfactor.get();
    }

    public String getUomdescription() {
        return uomdescription.get();
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                BarcodeInfo barcode = new BarcodeInfo();
                barcode.setId(dr.getString(1));
                barcode.setProductId(dr.getString(2));
                barcode.setBarcode(dr.getString(3));
                barcode.setSellQty(dr.getDouble(4));
                barcode.setUomId(dr.getString(5));
                barcode.setUomFactor(dr.getDouble(6));
                barcode.setUomDescription(dr.getString(7));
                return barcode;
            }
        };
    }

}
