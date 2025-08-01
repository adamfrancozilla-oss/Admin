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


package uk.chromis.administration.attributes;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.CheckBox;

public class AttributeListInfoTable {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty attribute = new SimpleStringProperty();
    private CheckBox inUse;

    // public AttributeListInfoTable(String id, String attribute, Boolean inUse) {
    public AttributeListInfoTable(String id, String attribute, Integer inUse) {
        this.id = new SimpleStringProperty(id);
        this.attribute = new SimpleStringProperty(attribute);
        this.inUse = new CheckBox();
        this.inUse.setSelected(inUse > 0);
        this.inUse.setDisable(true);
        this.inUse.setStyle("-fx-opacity: 1;-fx-alignment: CENTER");
    }

    public String getId() {
        return id.get();
    }

    public SimpleStringProperty idProperty() {
        return id;
    }

    public Boolean isInUse() {
        return inUse.isSelected();
    }

    public CheckBox getInUse() {
        return inUse;
    }

    public void setInUse(CheckBox inUse) {
        this.inUse = inUse;
    }

    public String getAttribute() {
        return attribute.get();
    }

    public SimpleStringProperty attributeProperty() {
        return attribute;
    }

    public void setAttribute(String attribute) {
        this.attribute.set(attribute);
    }
}
