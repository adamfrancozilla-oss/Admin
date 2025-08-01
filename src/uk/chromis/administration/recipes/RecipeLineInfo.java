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


package uk.chromis.administration.recipes;

import javafx.beans.property.SimpleStringProperty;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

/**
 *
 * @author Administrator
 */
public class RecipeLineInfo {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty productid = new SimpleStringProperty();
    private SimpleStringProperty ingredient = new SimpleStringProperty();
    private SimpleStringProperty qty = new SimpleStringProperty();
    private SimpleStringProperty siteguid = new SimpleStringProperty();

    public RecipeLineInfo(String id, String productid, String ingredient, Double qty, String siteguid) {
        this.id = new SimpleStringProperty(id);
        this.productid = new SimpleStringProperty(productid);
        this.ingredient = new SimpleStringProperty(ingredient);
        this.qty = new SimpleStringProperty(String.format("%.2f", qty));
        this.siteguid = new SimpleStringProperty(siteguid);
    }

    public RecipeLineInfo() {

    }

    public SimpleStringProperty idProperty() {
        return id;
    }

    public SimpleStringProperty productidProperty() {
        return productid;
    }

    public SimpleStringProperty ingredientProperty() {
        return ingredient;
    }

    public SimpleStringProperty qtyProperty() {
        return qty;
    }

    public SimpleStringProperty siteguidProperty() {
        return siteguid;
    }

    public void setId(String id) {
        this.id = new SimpleStringProperty(id);
    }

    public void setSiteguid(String siteguid) {
        this.siteguid = new SimpleStringProperty(siteguid);
    }

    public void setProduct(String productid) {
        this.productid = new SimpleStringProperty(productid);
    }

    public void setIngredient(String ingredient) {
        this.ingredient = new SimpleStringProperty(ingredient);
    }

    public void setQty(Double qty) {
        this.qty = new SimpleStringProperty(String.format("%.2f", qty));
    }

    public String getId() {
        return id.get();
    }

    public String getSiteguid() {
        return siteguid.get();
    }

    public String getProductId() {
        return productid.get();
    }

    public String getIngredient() {
        return ingredient.get();
    }

    public String getQty() {
        return qty.get();
    }

    public Double getQtyUsed() {
        return Double.valueOf(qty.get());
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {

                RecipeLineInfo recipeLine = new RecipeLineInfo(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getString(3),
                        dr.getDouble(4),
                        dr.getString(5)
                );

                return recipeLine;
            }
        };
    }

    @Override
    public final String toString() {
        return id + " - " + productid;
    }
}
