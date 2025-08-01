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

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.image.ImageView;
import uk.chromis.administration.base.BaseLocaleInfo;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;
import uk.chromis.globals.IconFactory;

public class ProductTableInfo extends BaseLocaleInfo {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty reference = new SimpleStringProperty();
    private SimpleStringProperty barcode = new SimpleStringProperty();
    private SimpleStringProperty name = new SimpleStringProperty();
    private SimpleStringProperty shortName = new SimpleStringProperty();
    private SimpleStringProperty category = new SimpleStringProperty();
    private SimpleStringProperty sellPrice = new SimpleStringProperty();
    private SimpleStringProperty buyPrice = new SimpleStringProperty();
    private SimpleStringProperty sellPriceInc = new SimpleStringProperty();

    private Boolean isingredient;
    private Boolean isauxiliary;

    private ImageView ingredientImage;
    private ImageView auxiliariesImage;
    private ImageView hasAuxiliariesImage;
    private Boolean hasAuxiliaries;

    public ProductTableInfo(String id, String reference, String barcode, String name, String shortName, String category, String sellPrice,
            String buyPrice, String sellPriceInc, Boolean isingredient, Boolean isauxiliary) {
        this.id = new SimpleStringProperty(id);
        this.reference = new SimpleStringProperty(reference);
        this.barcode = new SimpleStringProperty(barcode);
        this.name = new SimpleStringProperty(name);
        this.shortName = new SimpleStringProperty(shortName);
        this.category = new SimpleStringProperty(category);
        this.sellPrice = new SimpleStringProperty(sellPrice);
        this.buyPrice = new SimpleStringProperty(buyPrice);
        this.sellPriceInc = new SimpleStringProperty(sellPriceInc);

        this.isingredient = isingredient;
        this.ingredientImage = (isingredient) ? IconFactory.getIconImage("tick.png") : null;

        this.isauxiliary = isauxiliary;
        this.auxiliariesImage = (isauxiliary) ? IconFactory.getIconImage("tick.png") : null;

    }

    public ProductTableInfo(String id, String reference, String barcode, String name, String shortName, String category, String sellPrice,
            String buyPrice, String sellPriceInc, Boolean isingredient, Boolean isauxiliary, Integer count) {
        this.id = new SimpleStringProperty(id);
        this.reference = new SimpleStringProperty(reference);
        this.barcode = new SimpleStringProperty(barcode);
        this.name = new SimpleStringProperty(name);
        this.shortName = new SimpleStringProperty(shortName);
        this.category = new SimpleStringProperty(category);
        this.sellPrice = new SimpleStringProperty(sellPrice);
        this.buyPrice = new SimpleStringProperty(buyPrice);
        this.sellPriceInc = new SimpleStringProperty(sellPriceInc);

        this.isingredient = isingredient;
        this.ingredientImage = (isingredient) ? IconFactory.getIconImage("tick.png") : null;

        this.isauxiliary = isauxiliary;
        this.auxiliariesImage = (isauxiliary) ? IconFactory.getIconImage("tick.png") : null;

        this.hasAuxiliariesImage = (count > 0) ? IconFactory.getIconImage("tick.png") : null;
    }

    public ImageView getHasAuxiliariesImage() {
        return hasAuxiliariesImage;
    }

    public ImageView getIngredientImage() {
        return ingredientImage;
    }

    public ImageView getAuxiliariesImage() {
        return auxiliariesImage;
    }

    public String getId() {
        return id.get();
    }

    public SimpleStringProperty idProperty() {
        return id;
    }

    public Boolean isAuxiliary() {
        return isauxiliary;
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

    public Boolean getIsIngredient() {
        return isingredient;
    }

    public static SerializerRead getSerializerRead() {
        return (DataRead dr) -> {
            ProductTableInfo product = new ProductTableInfo(
                    dr.getString(1), //id
                    dr.getString(2), //reference
                    dr.getString(3), //barcode
                    dr.getString(4), //name
                    dr.getString(5), //shortname
                    dr.getString(6), //category
                    dr.getString(7), //sellprice
                    dr.getString(8), //buyprice
                    dr.getString(9), //sellpriceinc
                    dr.getBoolean(10), //units
                    dr.getBoolean(11),
                    dr.getInt(12)//siteguid
            );
            return product;
        };
    }

}
