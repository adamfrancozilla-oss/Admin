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

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TextField;
import uk.chromis.administration.base.BaseLocaleInfo;
import static uk.chromis.administration.base.BasePanelController.dirty;

public class IngredientsTableInfo extends BaseLocaleInfo {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty reference = new SimpleStringProperty();
    private SimpleStringProperty name = new SimpleStringProperty();
    private SimpleDoubleProperty buyprice = new SimpleDoubleProperty();
    private SimpleDoubleProperty qty = new SimpleDoubleProperty();
    private SimpleStringProperty ingredient = new SimpleStringProperty();
    private SimpleStringProperty product = new SimpleStringProperty();
    private SimpleStringProperty siteguid = new SimpleStringProperty();
    private SimpleStringProperty cost = new SimpleStringProperty();
    private TextField orderQty;

    private Double newTotalCost;

    public IngredientsTableInfo(String id, String reference, String name, Double buyPrice, Double qty, String ingredient, String product, String siteguid) {
        this.id = new SimpleStringProperty(id);
        this.reference = new SimpleStringProperty(reference);
        this.name = new SimpleStringProperty(name);
        this.buyprice = new SimpleDoubleProperty(buyPrice);
        this.qty = new SimpleDoubleProperty(qty);
        this.ingredient = new SimpleStringProperty(ingredient);
        this.product = new SimpleStringProperty(product);
        this.siteguid = new SimpleStringProperty(siteguid);

        orderQty = new TextField(localeString(qty));
        orderQty.prefWidth(30);
        orderQty.prefHeight(17);

        newTotalCost = qty * buyprice.get();
        this.cost = new SimpleStringProperty(localeString(newTotalCost));

        orderQty.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                orderQty.setText(oldValue);
            } else {
                if (newValue.equals(".")) {
                    newTotalCost = 0.00;
                } else {
                    newTotalCost = (newValue.isEmpty()) ? parseLocaleString("0.00") : parseLocaleString(newValue) * buyprice.get();
                }
                this.cost.set(localeString(newTotalCost));
                dirty.setValue(true);
            }
        });
        orderQty.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                orderQty.setText((orderQty.getText().isEmpty() || orderQty.getText().equals(".")) ? Double.toString(parseLocaleString("1.00")) : orderQty.getText());              
                newTotalCost = parseLocaleString(orderQty.getText()) * buyprice.get();
                this.cost.set(localeString(newTotalCost));
            }
        });

    }

    public Double getTotalCost() {
        return parseLocaleString(orderQty.getText()) * buyprice.get();
    }

    public SimpleStringProperty costProperty() {
        return cost;
    }

    public void resetOrderQty() {
        orderQty.setText("1");
    }

    public TextField getOrderQty() {
        return orderQty;
    }

    public Double getQty() {
        return parseLocaleString(orderQty.getText());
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

    public String getIngredient() {
        return ingredient.get();
    }

    public SimpleStringProperty ingredientProperty() {
        return ingredient;
    }

    public String getProduct() {
        return product.get();
    }

    public SimpleStringProperty productProperty() {
        return product;
    }

    public String getName() {
        return name.get();
    }

    public SimpleStringProperty nameProperty() {
        return name;
    }

    public Double getBuyPrice() {
        return buyprice.get();
    }

    public SimpleStringProperty buypriceProperty() {
        return new SimpleStringProperty(localeString(buyprice.getValue()));
    }

    public SimpleStringProperty qtyProperty() {
        return new SimpleStringProperty(localeString(qty.get()));
    }

    public String getSiteguid() {
        return siteguid.get();
    }

    public SimpleStringProperty siteguidProperty() {
        return siteguid;
    }

}
