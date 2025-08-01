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


package uk.chromis.administration.categories;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

public class CategoryInfoTable {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty name = new SimpleStringProperty();
    private SimpleStringProperty category = new SimpleStringProperty();
    private SimpleStringProperty catOrder = new SimpleStringProperty();
    private SimpleIntegerProperty restrictedAge = new SimpleIntegerProperty();
    private SimpleStringProperty siteguid = new SimpleStringProperty();
    private SimpleBooleanProperty systemObject = new SimpleBooleanProperty();

    public CategoryInfoTable(String id, String name, String category, String catOrder, Integer age, Boolean systemObject, String siteguid) {
        this.id = new SimpleStringProperty(id);
        this.name = new SimpleStringProperty(name);
        this.category = new SimpleStringProperty(category);
        this.catOrder = new SimpleStringProperty(catOrder);
        this.restrictedAge = new SimpleIntegerProperty(age);
        this.siteguid = new SimpleStringProperty(siteguid);
        this.systemObject = new SimpleBooleanProperty(systemObject);
    }

    public String getId() {
        return id.get();
    }

    public SimpleStringProperty idProperty() {
        return id;
    }

    public String getName() {
        return name.get();
    }

    public SimpleStringProperty nameProperty() {
        return name;
    }

    public String getSiteguid() {
        return siteguid.get();
    }

    public SimpleStringProperty siteguidProperty() {
        return siteguid;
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

    public String getCatOrder() {
        return catOrder.get();
    }

    public SimpleStringProperty catOrderProperty() {
        return catOrder;
    }

    public void setCatOrder(String catOrder) {
        this.catOrder.set(catOrder);
    }

    public SimpleStringProperty restrictedAgeProperty() {
        if (restrictedAge.get() == -1) {
            return new SimpleStringProperty("");
        }
        return new SimpleStringProperty(String.valueOf(restrictedAge.get()));
    }

    public void setRestrictionAge(Integer age) {
        this.restrictedAge.set(age);
    }

    public Integer getRestrictionAge() {
        return restrictedAge.get();
    }

    public Boolean isSystemObject() {
        return systemObject.getValue();
    }

    public static SerializerRead getSerializerRead() {
        return (DataRead dr) -> {
            CategoryInfoTable category = new CategoryInfoTable(
                    dr.getString(1), //id
                    dr.getString(2), //name
                    dr.getString(3), //parent name
                    dr.getString(4), //catorder
                    dr.getInt(5), //age
                    dr.getBoolean(6), //systemobject
                    dr.getString(7) //siteguid
            );
            return category;
        };
    }

}
