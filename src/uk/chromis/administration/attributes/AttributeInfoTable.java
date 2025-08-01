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

public class AttributeInfoTable {
    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty attributeSet = new SimpleStringProperty();
    private SimpleStringProperty attributeId = new SimpleStringProperty();
    private SimpleStringProperty attributeLineNo = new SimpleStringProperty();
    private SimpleStringProperty siteGuid = new SimpleStringProperty();
    private SimpleStringProperty attributeName = new SimpleStringProperty();


    public AttributeInfoTable(String id, String attributeSet, String attributeId, String attributeLineNo, String siteGuid, String attributeName) {
        this.id = new SimpleStringProperty(id);
        this.attributeSet = new SimpleStringProperty(attributeSet);
        this.attributeId = new SimpleStringProperty(attributeId);
        this.attributeLineNo = new SimpleStringProperty(attributeLineNo);
        this.siteGuid = new SimpleStringProperty(siteGuid);
        this.attributeName = new SimpleStringProperty(attributeName);
    }


    public String getId() {
        return id.get();
    }

    public SimpleStringProperty idProperty() {
        return id;
    }

    public void setId(String id) {
        this.id.set(id);
    }

    public String getAttributeSet() {
        return attributeSet.get();
    }

    public SimpleStringProperty attributeSetProperty() {
        return attributeSet;
    }

    public void setAttributeSet(String attributeSet) {
        this.attributeSet.set(attributeSet);
    }

    public String getAttributeId() {
        return attributeId.get();
    }

    public SimpleStringProperty attributeIdProperty() {
        return attributeId;
    }

    public void setAttributeId(String attributeId) {
        this.attributeId.set(attributeId);
    }

    public String getAttributeLineNo() {
        return attributeLineNo.get();
    }

    public SimpleStringProperty attributeLineNoProperty() {
        return attributeLineNo;
    }

    public void setAttributeLineNo(String attributeLineNo) {
        this.attributeLineNo.set(attributeLineNo);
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

    public String getAttributeName() {
        return attributeName.get();
    }

    public SimpleStringProperty attributeNameProperty() {
        return attributeName;
    }

    public void setAttributeName(String attributeName) {
        this.attributeName.set(attributeName);
    }
}