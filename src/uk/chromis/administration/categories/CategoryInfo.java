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


package uk.chromis.administration.categories;

import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.IKeyed;
import uk.chromis.data.loader.ImageUtils;
import uk.chromis.data.loader.SerializerRead;

import java.awt.image.BufferedImage;

public class CategoryInfo implements IKeyed {

    private static final long serialVersionUID = 8612449444103L;
    protected String id;
    protected String name;
    protected String parentid;
    protected BufferedImage image;
    protected Boolean catShowName;
    protected Boolean isavailable = false;
    protected Integer catOrder;
    protected String siteguid;
    protected Boolean systemObject;
    protected Integer ageRestricted;
    protected String buttontext;

    public CategoryInfo() {
        id = null;
        name = null;
        parentid = null;
        image = null;
        catShowName = false;
        catOrder = null;
        ageRestricted = -1;
        systemObject = false;
        siteguid = null;

    }

    public CategoryInfo(String id, String name, String parentid, BufferedImage image, Boolean catshowname, Boolean isavailable, String buttontext, Integer catorder, Integer ageRestricted, Boolean systemObject, String siteguid) {
        this.id = id;
        this.name = name;
        this.parentid = parentid;
        this.image = image;
        this.catShowName = catshowname;
        this.isavailable = isavailable;
        this.ageRestricted = ageRestricted;
        this.catOrder = catorder;
        this.systemObject = systemObject;
        this.siteguid = siteguid;
        this.buttontext = buttontext;
    }

    @Override
    public Object getKey() {
        return id;
    }

    public void setID(String id) {
        id = id;
    }

    public String getID() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getButtonText() {
        return buttontext;
    }

    public void setButtonText(String buttontext) {
        this.buttontext = buttontext;
    }

    public Boolean getCatShowName() {
        return catShowName;
    }

    public void setCatShowName(Boolean bcatshowname) {
        this.catShowName = bcatshowname;
    }

    public Boolean isAvailable() {
        return isavailable;
    }

    public void setIsAvailable(Boolean isavailable) {
        this.isavailable = isavailable;
    }

    public Integer getCatOrder() {
        return catOrder;
    }

    public String getCatOrderString() {
        if (catOrder == null) {
            return "";
        }
        return catOrder.toString();
    }

    public void setColour(Integer catorder) {
        this.catOrder = catorder;
    }

    public BufferedImage getImage() {
        return image;
    }

    public void setImage(BufferedImage img) {
        this.image = img;
    }

    public void setSiteguid(String siteguid) {
        this.siteguid = siteguid;
    }

    public String getSiteguid() {
        return siteguid;
    }

    @Override
    public String toString() {
        return name;
    }

    public String getParentID() {
        return parentid;
    }

    public void setParentID(String parentid) {
        this.parentid = parentid;
    }

    public Integer getRestrictionAge() {
        return ageRestricted;
    }

    public void setRestrictionAge(Integer age) {
        ageRestricted = age;
    }

    public Boolean isAgeRestricted() {
        return ageRestricted != -1;
    }

    public Boolean isSystemObject() {
        return systemObject;
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                return new CategoryInfo(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getString(3),
                        ImageUtils.readImage(dr.getBytes(4)),
                        dr.getBoolean(5),
                        dr.getBoolean(6),
                        dr.getString(7),
                        dr.getInt(8),
                        dr.getInt(9),
                        dr.getBoolean(10),
                        dr.getString(11));

            }
        };
    }

}
