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


package uk.chromis.administration.floors;

import javafx.beans.property.SimpleStringProperty;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

/**
 *
 * @author John
 */
public class FloorsInfo {

    public FloorsInfo() {

    }

    private byte[] image;
    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty floorname = new SimpleStringProperty();
    private SimpleStringProperty siteguid = new SimpleStringProperty();

    public FloorsInfo(String id, String floorname, byte[] image, String siteguid) {
        this.id = new SimpleStringProperty(id);
        this.floorname = new SimpleStringProperty(floorname);
        this.siteguid = new SimpleStringProperty(siteguid);
        this.image = image;
    }

    public SimpleStringProperty getIdProperty() {
        return id;
    }

    public SimpleStringProperty getFloornameProperty() {
        return floorname;
    }

    public SimpleStringProperty getSiteguidProperty() {
        return siteguid;
    }

    public String getId() {
        return id.get();
    }

    public String getFloorname() {
        return floorname.get();
    }

    public void setId(String id) {
        this.id.setValue(id);        
    }

    public String getSiteguid() {
        return siteguid.get();
    }

    public byte[] getImage() {
        return image;
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                FloorsInfo tableInfo = new FloorsInfo(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getBytes(3),
                        dr.getString(4));
                return tableInfo;
            }
        };
    }

}
