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


package uk.chromis.administration.roles;

import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;


public class CustomInfo {

    private static final long serialVersionUID = 8612449444103L;
    protected String id;
    protected String name;
    protected Integer rightslevel;
    protected String siteguid;

    public CustomInfo() {
        id = null;
        name = null;
        rightslevel = 3;
        siteguid = null;
    }

    public CustomInfo(String id, String name, Integer rightslevel, String siteguid) {
        this.id = id;
        this.name = name;
        this.rightslevel = rightslevel;
        this.siteguid = siteguid;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getRightslevel() {
        return rightslevel;
    }

    public void setRightslevel(Integer rightslevel) {
        this.rightslevel = rightslevel;
    }

    public String getSiteguid() {
        return siteguid;
    }

    public void setSiteguid(String siteguid) {
        this.siteguid = siteguid;
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                return new CustomInfo(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getInt(3),
                        dr.getString(4));

            }
        };
    }

}
