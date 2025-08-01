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

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import uk.chromis.administration.base.BaseLocaleInfo;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

public class InventoryInfo extends BaseLocaleInfo {

    private SimpleStringProperty uomID = new SimpleStringProperty();
    private SimpleStringProperty uomCode = new SimpleStringProperty();
    private SimpleStringProperty uomDescription = new SimpleStringProperty();
    private SimpleStringProperty uomFactor = new SimpleStringProperty();
    private SimpleStringProperty siteguid = new SimpleStringProperty();
    private SimpleBooleanProperty systemobject = new SimpleBooleanProperty(false);


     public InventoryInfo(){
         
     }
    
    public InventoryInfo(String uomID, String uomCode, String uomDescription, Double uomFactor, Boolean systemobject, String siteguid) {
        this.uomID = new SimpleStringProperty(uomID);
        this.uomCode = new SimpleStringProperty(uomCode);
        this.uomDescription = new SimpleStringProperty(uomDescription);
        this.uomFactor = new SimpleStringProperty(localeString( uomFactor));
        this.siteguid = new SimpleStringProperty(siteguid);
        this.systemobject = new SimpleBooleanProperty(systemobject);
    }

    public SimpleStringProperty uomIDProperty() {
        return uomID;
    }

    public SimpleStringProperty uomCodeProperty() {
        return uomCode;
    }

    public SimpleStringProperty uomDescriptionProperty() {
        return uomDescription;
    }

    public SimpleStringProperty uomFactorProperty() {
        return uomFactor;
    }

    public String getUomID() {
        return uomID.get();
    }

    public String getUomCode() {
        return uomCode.get();
    }

    public String getUomDescription() {
        return uomDescription.get();
    }

    public Double getUomFactor() {
        return Double.valueOf(uomFactor.get());
    }

    public String getSiteGuid() {
        return siteguid.get();
    }

    public Boolean isSystemObject() {
        return systemobject.get();
    }

//    @Override
//    public Object getKey() {
//        return uomID.get();
//    }
//
//    @Override
//    public String toString() {
//        return uomDescription.get();
//    }
    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                return new InventoryInfo(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getString(3),
                        dr.getDouble(4),
                        dr.getBoolean(5),
                        dr.getString(6)
                );
            }
        };
    }

}
