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
package uk.chromis.administration.employees;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.image.ImageView;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;
import uk.chromis.globals.IconFactory;

public class ReasonsTableInfo {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty absenceReasons = new SimpleStringProperty();
    private SimpleStringProperty siteGuid = new SimpleStringProperty();

    private Boolean paid;
    private ImageView paidImage;

    public ReasonsTableInfo() {
    }

    public ReasonsTableInfo(String id, String absenceReasons, Boolean paid, String siteGuid) {
        this.id = new SimpleStringProperty(id);
        this.absenceReasons = new SimpleStringProperty(absenceReasons);
        this.siteGuid = new SimpleStringProperty(siteGuid);
        this.paid = paid;
        this.paidImage = (paid) ? IconFactory.getIconImage("tick.png") : null;
    }

    public ImageView getPaidImage() {
        return paidImage;
    }

    public String getId() {
        return id.get();
    }

    public SimpleStringProperty idProperty() {
        return id;
    }

    public Boolean isPaid() {
        return paid;
    }

    public String getAbsenceReasons() {
        return absenceReasons.get();
    }

    public SimpleStringProperty absenceReasonsProperty() {
        return absenceReasons;
    }

    public void setAbsenceReasons(String absenceReasons) {
        this.absenceReasons.set(absenceReasons);
    }

    public String getSiteGuid() {
        return siteGuid.get();
    }

    public SimpleStringProperty siteGuidProperty() {
        return siteGuid;
    }

    public void setSiteGuid(String siteGuid) {
        this.siteGuid.set(siteGuid);
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                return new ReasonsTableInfo(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getBoolean(3),
                        dr.getString(4)
                );
            }
        };
    }

}
