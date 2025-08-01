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


package uk.chromis.administration;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

public class KeyedData {

    private final StringProperty id;
    private final StringProperty name;

    public KeyedData(String id, String name) {
        this.id = new SimpleStringProperty(id);
        this.name = new SimpleStringProperty(name);
    }

    public KeyedData(Integer id, String name) {
        this.id = new SimpleStringProperty(String.valueOf(id));
        this.name = new SimpleStringProperty(name);
    }

    public StringProperty idProperty() {
        return id;
    }

    public StringProperty nameProperty() {
        return name;
    }

    public String getId() {
        return id.get();
    }

    public Integer getIDInt() {
        return Integer.valueOf(id.get().trim());
    }

    public Integer getInt() {
        return Integer.valueOf(name.get().trim());
    }

    public String getName() {
        return name.get();
    }

    public String getTrimmedName() {
        return name.get().trim();
    }

    public static SerializerRead getSerializerRead() {
        return (DataRead dr) -> new KeyedData(dr.getString(1), dr.getString(2));
    }    
    
    //Check if keyeddata list contains passed value
    @Override
    public boolean equals(Object object) {
        if ((this.getId() == null) || object == null || object.getClass() != getClass()) {
            return false;
        } else {
            KeyedData test = (KeyedData) object;
            if (this.getId().equals(test.getId()) && this.getName().equals(test.getName())) {
                return true;
            }
        }
        return false;
    }

}
