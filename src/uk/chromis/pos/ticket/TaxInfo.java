/*
**    Chromis Administration  - Open Source Point of Sale
**
**    This file is part of Chromis Administration Version Chromis V1.5.4
**
**    Copyright (c) 2015-2022 Chromis & previous Openbravo POS related works   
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


package uk.chromis.pos.ticket;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import uk.chromis.administration.tax.TaxDataLogic;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.DataWrite;
import uk.chromis.data.loader.IKeyed;
import uk.chromis.data.loader.SerializableWrite;
import uk.chromis.data.loader.SerializerRead;

public class TaxInfo implements Serializable, SerializableWrite, IKeyed {

    private static final long serialVersionUID = -2705212098856473043L;
    private String id;
    private String name;
    private String taxcategoryid;
    private String taxcustcategoryid;
    private String parentid;
    private double rate;
    private boolean cascade;
    private Integer order;
    private boolean hasChildTax = false;
    private TaxDataLogic taxDataLogic = new TaxDataLogic();


    public TaxInfo(String id, String name, String taxcategoryid, String taxcustcategoryid, String parentid, double rate, boolean cascade, Integer order, Boolean hasChildTax) {
        this.id = id;
        this.name = name;
        this.taxcategoryid = taxcategoryid;
        this.taxcustcategoryid = taxcustcategoryid;
        this.parentid = parentid;
        this.rate = rate;
        this.cascade = cascade;
        this.order = order;
        this.hasChildTax = hasChildTax;
    }

    public List getChildren(String parentid) {
        try {
            return taxDataLogic.getTaxChildrenList(parentid);
        } catch (BasicException ex) {
            
        }
        return null;
    }

    public Object getKey() {
        return id;
    }

    public void setID(String value) {
        id = value;
    }

    public String getId() {
        return id;
    }

    public Boolean hasChildTax() {
        return hasChildTax;
    }

    public String getName() {
        return name;
    }

    public void setName(String value) {
        name = value;
    }

    public String getTaxCategoryID() {
        return taxcategoryid;
    }

    public void setTaxCategoryID(String value) {
        taxcategoryid = value;
    }

    public String getTaxCustCategoryID() {
        return taxcustcategoryid;
    }

    public void setTaxCustCategoryID(String value) {
        taxcustcategoryid = value;
    }

    public String getParentID() {
        return parentid;
    }

    public void setParentID(String value) {
        parentid = value;
    }

    public double getRate() {
        return rate;
    }

    public void setRate(double value) {
        rate = value;
    }

    public boolean isCascade() {
        return cascade;
    }

    public void setCascade(boolean value) {
        cascade = value;
    }

    public Integer getOrder() {
        return order;
    }

    public Integer getApplicationOrder() {
        return order == null ? Integer.MAX_VALUE : order.intValue();
    }

    public void setOrder(Integer value) {
        order = value;
    }

    public static double ROUNDUP(double value, int places) {
        if (places < 0) {
            throw new IllegalArgumentException();
        }
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    public static double ROUNDDOWN(double value, int places) {
        if (places < 0) {
            throw new IllegalArgumentException();
        }
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(places, RoundingMode.HALF_DOWN);
        return bd.doubleValue();
    }

    public static double ROUNDEVEN(double value, int places) {
        if (places < 0) {
            throw new IllegalArgumentException();
        }
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(places, RoundingMode.HALF_EVEN);
        return bd.doubleValue();
    }

    @Override
    public String toString() {
        return name;
    }

    public static SerializerRead getSerializerRead() {
        return (DataRead dr) -> new TaxInfo(
                dr.getString(1),
                dr.getString(2),
                dr.getString(3),
                dr.getString(4),
                dr.getString(5),
                dr.getDouble(6),
                dr.getBoolean(7),
                dr.getInt(8),
                dr.getBoolean(9)
        );

    }

    @Override
    public void writeValues(DataWrite dp) throws BasicException {
        dp.setString(1, id);
        dp.setString(2, name);
        dp.setString(3, taxcategoryid);
        dp.setString(4, taxcustcategoryid);
        dp.setString(5, parentid);
        dp.setDouble(6, rate);
        dp.setBoolean(7, cascade);
        dp.setInt(8, order);
        dp.setBoolean(9, hasChildTax);
    }

}
