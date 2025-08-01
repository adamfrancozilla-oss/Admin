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
package uk.chromis.administration.tax;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.CheckBox;
import javafx.scene.image.ImageView;
import uk.chromis.administration.base.BaseLocaleInfo;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;
import uk.chromis.globals.IconFactory;

public class TaxTableInfo extends BaseLocaleInfo {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty taxname = new SimpleStringProperty();
    private SimpleStringProperty rate = new SimpleStringProperty();
    private SimpleStringProperty taxcategory = new SimpleStringProperty();
    private SimpleStringProperty taxparent = new SimpleStringProperty();
    private SimpleStringProperty taxcategoryName = new SimpleStringProperty();
    private SimpleStringProperty taxparentName = new SimpleStringProperty();
    private SimpleStringProperty siteguid = new SimpleStringProperty();
    private SimpleBooleanProperty parent = new SimpleBooleanProperty();
    private SimpleBooleanProperty systemobject = new SimpleBooleanProperty();
    private Boolean child;
    private ImageView childImage;

    public TaxTableInfo() {

    }

    public TaxTableInfo(String id, String taxname, String taxcategory, String taxparent, Double rate, String taxcategoryname, String taxparentname, Boolean parent, Boolean systemobject, String siteguid) {
        this.id = new SimpleStringProperty(id);
        this.taxname = new SimpleStringProperty(taxname);
        this.rate = new SimpleStringProperty(localeString(rate * 10));
        this.taxcategory = new SimpleStringProperty(taxcategory);
        this.taxparent = new SimpleStringProperty(taxparent);
        this.taxcategoryName = new SimpleStringProperty(taxcategoryname);
        this.taxparentName = new SimpleStringProperty(taxparentname);
        this.siteguid = new SimpleStringProperty(siteguid);
        this.parent = new SimpleBooleanProperty(parent);
        this.systemobject = new SimpleBooleanProperty(systemobject);

        this.child = taxparent != null;
        this.childImage = (child) ? IconFactory.getIconImage("tick.png") : null;

    }

    public ImageView getChildImage() {
        return childImage;
    }

    public Boolean isChild() {
        return child;
    }

    public SimpleStringProperty idProperty() {
        return id;
    }

    public SimpleStringProperty taxnameProperty() {
        return taxname;
    }

    public SimpleStringProperty rateProperty() {
        return rate;
    }

    public SimpleStringProperty taxcategoryProperty() {
        return taxcategory;
    }

    public SimpleStringProperty taxparentProperty() {
        return taxparent;
    }

    public SimpleStringProperty taxcategoryNameProperty() {
        return taxcategoryName;
    }

    public SimpleStringProperty taxparentNameProperty() {
        return taxparentName;
    }

    public SimpleStringProperty siteguidProperty() {
        return siteguid;
    }

    public SimpleBooleanProperty parentProperty() {
        return parent;
    }

    public String getID() {
        return id.get();
    }

    public String getTaxName() {
        return taxname.get();
    }

    public Double getTaxRate() {
        return parseLocaleString(rate.get());
    }

    public String getTaxCategory() {
        return taxcategory.get();
    }

    public String getTaxParent() {
        return taxparent.get();
    }

    public String getTaxParentName() {
        return taxparentName.get();
    }

    public String getTaxCategoryName() {
        return taxcategoryName.get();
    }

    public String getSiteGuid() {
        return siteguid.get();
    }

    public Boolean isParent() {
        return parent.get();
    }

    public Boolean isSystemObject() {
        return systemobject.get();
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                return new TaxTableInfo(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getString(3),
                        dr.getString(4),
                        dr.getDouble(5),
                        dr.getString(6),
                        dr.getString(7),
                        dr.getBoolean(8),
                        dr.getBoolean(9),
                        dr.getString(10)
                );
            }
        };
    }

}
