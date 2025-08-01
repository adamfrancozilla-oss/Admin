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
package uk.chromis.administration.locations;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.CheckBox;
import javafx.scene.image.ImageView;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;
import uk.chromis.globals.IconFactory;

public class LocationInfo {

    private SimpleStringProperty warehouseID = new SimpleStringProperty();
    private SimpleStringProperty warehouseName = new SimpleStringProperty();
    private SimpleStringProperty warehouseDescription = new SimpleStringProperty();
    private SimpleStringProperty warehouseAddr = new SimpleStringProperty();
    private SimpleStringProperty siteguid = new SimpleStringProperty();
    private SimpleBooleanProperty systemObject = new SimpleBooleanProperty();

    private Boolean defaultlocation;
    private ImageView locationImage;

    public LocationInfo() {

    }

    public LocationInfo(String warehouseID, String warehouseName, String warehouseDescription, String warehouseAddr, Boolean defaultlocation, Boolean systemObject, String siteguid) {
        this.warehouseID = new SimpleStringProperty(warehouseID);
        this.warehouseName = new SimpleStringProperty(warehouseName);
        this.warehouseDescription = new SimpleStringProperty(warehouseDescription);
        this.warehouseAddr = new SimpleStringProperty(warehouseAddr);
        this.systemObject = new SimpleBooleanProperty(systemObject);
        this.siteguid = new SimpleStringProperty(siteguid);

        this.defaultlocation = defaultlocation;
        this.locationImage = (defaultlocation) ? IconFactory.getIconImage("tick.png") : null;
    }

    public ImageView getLocationImage() {
        return locationImage;
    }    
    
    public SimpleStringProperty warehouseIDProperty() {
        return warehouseID;
    }

    public SimpleStringProperty warehouseNameProperty() {
        return warehouseName;
    }

    public SimpleStringProperty warehouseDescriptionProperty() {
        return warehouseDescription;
    }

    public SimpleStringProperty warehouseAddrProperty() {
        return warehouseAddr;
    }

    public String getWarehouseID() {
        return warehouseID.get();
    }

    public String getWarehouseName() {
        return warehouseName.get();
    }

    public String getWarehouseDescription() {
        return warehouseDescription.get();
    }

    public String getWarehouseAddr() {
        return warehouseAddr.get();
    }

    public String getSiteGuid() {
        return siteguid.get();
    }

    public Boolean isSystemObject() {
        return systemObject.get();
    }

    public Boolean isDefaultLocation() {
        return defaultlocation;
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                return new LocationInfo(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getString(3),
                        dr.getString(4),
                        dr.getBoolean(5),
                        dr.getBoolean(6),
                        dr.getString(7)
                );
            }
        };
    }

}
