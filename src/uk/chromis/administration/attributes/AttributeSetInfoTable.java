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

public class AttributeSetInfoTable {
    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty attributeSetName = new SimpleStringProperty();
    private SimpleStringProperty siteGuid = new SimpleStringProperty();

    public AttributeSetInfoTable(String id, String attributeSetName, String siteGuid) {
        this.id = new SimpleStringProperty(id);
        this.attributeSetName = new SimpleStringProperty(attributeSetName);
        this.siteGuid =  new SimpleStringProperty(siteGuid);
    }

    public String getId() {
        return id.get();
    }

    public SimpleStringProperty idProperty() {
        return id;
    }

    public String getAttributeSetName() {
        return attributeSetName.get();
    }

    public SimpleStringProperty attributeSetNameProperty() {
        return attributeSetName;
    }

    public void setId(String id) {
        this.id.set(id);
    }

    public void setAttributeSetName(String attributeSetName) {
        this.attributeSetName.set(attributeSetName);
    }

    public void setName(String attributeSetName) {
        this.attributeSetName.set(attributeSetName);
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