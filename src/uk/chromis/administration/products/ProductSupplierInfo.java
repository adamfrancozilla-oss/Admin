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
 * @author John
 */
public class ProductSupplierInfo extends BaseLocaleInfo {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty productId = new SimpleStringProperty();
    private SimpleStringProperty supplierId = new SimpleStringProperty();
    private SimpleStringProperty supplierName = new SimpleStringProperty();
    private SimpleStringProperty supplierCode = new SimpleStringProperty();
    private SimpleStringProperty uomId = new SimpleStringProperty();
    //  private SimpleDoubleProperty uomfactor = new SimpleDoubleProperty();
    private SimpleStringProperty uomfactor = new SimpleStringProperty();
    private SimpleStringProperty uomdescription = new SimpleStringProperty();
    private SimpleDoubleProperty packcost = new SimpleDoubleProperty();
    private SimpleDoubleProperty taxrate = new SimpleDoubleProperty();
    private SimpleStringProperty cost = new SimpleStringProperty();

    public ProductSupplierInfo(String id, String productId, String supplierId, String supplierName, String supplierCode, String uomId, Double uomfactor, String uomdescription, Double packcost, Double taxrate) {
        this.id = new SimpleStringProperty(id);
        this.productId = new SimpleStringProperty(productId);
        this.supplierId = new SimpleStringProperty(supplierId);
        this.supplierName = new SimpleStringProperty(supplierName);
        this.supplierCode = new SimpleStringProperty(supplierCode);
        this.uomId = new SimpleStringProperty(uomId);
        this.uomdescription = new SimpleStringProperty(uomdescription);
        this.uomfactor = new SimpleStringProperty(localeString(uomfactor));
        this.packcost = new SimpleDoubleProperty(packcost);
        this.taxrate = new SimpleDoubleProperty(taxrate);
        this.cost = new SimpleStringProperty(localeString(packcost));
    }

    public SimpleStringProperty supplierCodeProperty() {
        return supplierCode;
    }

    public SimpleStringProperty supplierNameProperty() {
        return supplierName;
    }

    public SimpleStringProperty uomfactorProperty() {
        return uomfactor;
    }

    public SimpleDoubleProperty packcostProperty() {
        return packcost;
    }

    public SimpleStringProperty uomdescriptionProperty() {
        return uomdescription;
    }

    public SimpleStringProperty costProperty() {
        return cost;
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

    public String getSupplierName() {
        return supplierName.get();
    }

    public String getSupplierCode() {
        return supplierCode.get();
    }

    public String getUomId() {
        return uomId.get();
    }

    public Double getUomFactor() {
        return parseLocaleString(uomfactor.get());
    }

    public String getUomDescription() {
        return uomdescription.get();
    }

    public Double getPackCost() {
        return packcost.get();
    }

    public Double getTaxRate() {
        return taxrate.get();
    }

    public void setPackcost(Double packcost) {
        this.packcost = new SimpleDoubleProperty(packcost);
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                return new ProductSupplierInfo(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getString(3),
                        dr.getString(4),
                        dr.getString(5),
                        dr.getString(6),
                        dr.getDouble(7),
                        dr.getString(8),
                        dr.getDouble(9),
                        dr.getDouble(10)
                );
            }
        };
    }

}
