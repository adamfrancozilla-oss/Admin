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
package uk.chromis.administration.auxiliary;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.CheckBox;
import javafx.scene.image.ImageView;
import uk.chromis.administration.base.BaseLocaleInfo;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;
import uk.chromis.globals.IconFactory;

public class AuxiliaryTableInfo extends BaseLocaleInfo {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty reference = new SimpleStringProperty();
    private SimpleStringProperty auxiliaryName = new SimpleStringProperty();
    private SimpleStringProperty sellPrice = new SimpleStringProperty();
    private SimpleStringProperty sellPriceInc = new SimpleStringProperty();
    private SimpleStringProperty product = new SimpleStringProperty();
    private SimpleStringProperty siteguid = new SimpleStringProperty();
    private CheckBox assigned;

    public AuxiliaryTableInfo(String id, String reference, String auxiliaryName, String sellPrice,
            String sellPriceInc, String product, String siteguid, Boolean assigned) {

        this.id = new SimpleStringProperty(id);
        this.reference = new SimpleStringProperty(reference);
        this.auxiliaryName = new SimpleStringProperty(auxiliaryName);
        this.sellPrice = new SimpleStringProperty(localeString(sellPrice));
        this.sellPriceInc = new SimpleStringProperty(localeString(sellPriceInc));
        this.siteguid = new SimpleStringProperty(siteguid);
        this.product = new SimpleStringProperty(product);

        this.assigned = new CheckBox();
        this.assigned.setSelected(assigned);
        this.assigned.setStyle("-fx-opacity: 1;-fx-alignment: CENTER");

        this.assigned.selectedProperty().addListener((ObservableValue<? extends Boolean> ov, Boolean old_val, Boolean new_val) -> {
            dirty.setValue(true);
        });
        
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

    public String getProduct() {
        return product.get();
    }

    public SimpleStringProperty productProperty() {
        return product;
    }

    public void setProduct(String product) {
        this.product.set(product);
    }

    public String getAuxiliaryName() {
        return auxiliaryName.get();
    }

    public SimpleStringProperty auxiliaryNameProperty() {
        return auxiliaryName;
    }

    public void setAuxiliaryName(String auxiliaryName) {
        this.auxiliaryName.set(auxiliaryName);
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

    public String getSellPriceInc() {
        return sellPriceInc.get();
    }

    public SimpleStringProperty sellPriceIncProperty() {
        return sellPriceInc;
    }

    public void setSellPriceInc(String sellPriceInc) {
        this.sellPriceInc.set(sellPriceInc);
    }

    public String getSiteguid() {
        return siteguid.get();
    }

    public SimpleStringProperty siteguidProperty() {
        return siteguid;
    }

    public void setSiteguid(String siteguid) {
        this.siteguid.set(siteguid);
    }

    public Boolean isAssigned() {
        return assigned.isSelected();
    }

    public CheckBox getAssigned() {
        return assigned;
    }

    public void setAssigned(CheckBox assigned) {
        this.assigned = assigned;
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {

                AuxiliaryTableInfo auxiliaryLine = new AuxiliaryTableInfo(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getString(3),
                        dr.getString(4),
                        dr.getString(5),
                        dr.getString(6),
                        dr.getString(7),
                        dr.getBoolean(8));
                return auxiliaryLine;
            }
        };
    }

}
