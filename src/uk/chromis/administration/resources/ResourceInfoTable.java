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


package uk.chromis.administration.resources;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class ResourceInfoTable {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty name = new SimpleStringProperty();
    private SimpleIntegerProperty resType = new SimpleIntegerProperty();
    private SimpleStringProperty resource = new SimpleStringProperty();
    private SimpleStringProperty siteGuid = new SimpleStringProperty();

    public ResourceInfoTable(String id, String name, Integer resType, String siteGuid) {
        this.id = new SimpleStringProperty(id);
        this.name = new SimpleStringProperty(name);
        this.resType = new SimpleIntegerProperty(resType);
        this.siteGuid = new SimpleStringProperty(siteGuid);

        switch (resType) {
            case 0:
                this.resource = new SimpleStringProperty("Text");
                break;
            case 1:
                this.resource = new SimpleStringProperty("Image");
                break;
            case 2:
                this.resource = new SimpleStringProperty("Binary");
                break;
        }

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

    public void setName(String name) {
        this.name.set(name);
    }

    public String getResource() {
        return resource.get();
    }

    public SimpleStringProperty resourceProperty() {
        return resource;
    }

    public Integer getResType() {
        return resType.get();
    }

    public SimpleIntegerProperty resTypeProperty() {
        return resType;
    }

    public void setResType(Integer resType) {
        this.resType.set(resType);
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
}
