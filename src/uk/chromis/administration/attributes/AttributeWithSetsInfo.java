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

import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

public class AttributeWithSetsInfo {

    private String id;
    private String attributeSet;
    private String attributeId;
    private Integer lineno;
    private String siteGuid;
    private String name;

    //this info set is create from 2 tables Attributeuse and attribute
    public AttributeWithSetsInfo(String id, String attributeSet, String attributeId, Integer lineno, String siteGuid, String name) {
        this.id = id;
        this.attributeSet = attributeSet;
        this.attributeId = attributeId;
        this.lineno = lineno;
        this.siteGuid = siteGuid;
        this.name = name;
    }

    public String getSiteGuid() {
        return siteGuid;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getLineno() {
        return lineno;
    }

    public void setLineno(Integer lineno) {
        this.lineno = lineno;
    }

    public String getLineNoString() {
        return (lineno == null) ? "" : String.valueOf(lineno);
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setSiteGuid(String siteGuid) {
        this.siteGuid = siteGuid;
    }

    public String getAttributeSet() {
        return attributeSet;
    }

    public void setAttributeSet(String attributeSet) {
        this.attributeSet = attributeSet;
    }

    public String getAttributeId() {
        return attributeId;
    }

    public void setAttributeId(String attributeId) {
        this.attributeId = attributeId;
    }

    @Override
    public String toString() {
        return name;
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                String id = dr.getString(1);
                String attributeSet = dr.getString(2);
                String attributeId = dr.getString(3);
                Integer lineno = dr.getInt(4);
                String siteguid = dr.getString(5);
                String name = dr.getString(6);
                return new AttributeWithSetsInfo(id, attributeSet, attributeId, lineno, siteguid, name);
            }
        };
    }

}
