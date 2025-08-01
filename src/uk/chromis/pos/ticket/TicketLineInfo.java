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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.Properties;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.DataWrite;
import uk.chromis.data.loader.SerializableRead;
import uk.chromis.data.loader.SerializableWrite;
import uk.chromis.format.Formats;
import uk.chromis.globals.SystemProperty;
//import uk.chromis.pos.forms.AppLocal;
//import uk.chromis.pos.forms.DataLogicSales;
import uk.chromis.pos.util.StringUtils;

public class TicketLineInfo implements SerializableWrite, SerializableRead, Serializable {

    private static final long serialVersionUID = 6608012948284450199L;
    private String m_sTicket;
    private int m_iLine;
    private double multiply;
    private double price;
    private double priceinc;
    private double priceexc;
    private double pricebuy;
    private TaxInfo tax;
    private Properties attributes;
    private String productid;
    private String attsetinstid;
    private Boolean updated = false;
    private Double refundQty;
    private Double orderQty;
    private Boolean systemobject;
    private String siteGuid;
    private Double taxRate;
    private Double taxAmount;
    private Double commission;
    private int burnValue;
//    private ProductInfoExt product;
    private Boolean taxinclusive;
    private String cardnumber;

     public TicketLineInfo() {
        this.taxinclusive = SystemProperty.TAXINCLUDED;
        init(null, null, 0.0, 0.0, null, new Properties(), 0.0, 0.0);
    }
     
     
    private void init(String productid, String attsetinstid, double dMultiply,
            double dPrice, TaxInfo tax, Properties attributes, double refund, double commission) {
        this.productid = productid;
        this.attsetinstid = attsetinstid;
        multiply = dMultiply;
        price = dPrice;
        this.tax = tax;
        this.attributes = attributes;
        m_sTicket = null;
        m_iLine = -1;
        refundQty = refund;
        this.commission = commission;

    }

    public Double getDiscount() {
       // return (product.canDiscount()) ? product.getDiscount() : 0.00;
        return 0.00;
    }

    public boolean canDiscount() {
//        if (product == null) {
//            return false;
//        }

        //return (product.getDiscount() != -1.00);
        return true;
    }

    public Boolean isSystemObject() {
        return Boolean.valueOf(attributes.getProperty("product.systemobject"));
    }

    public void setSystemObject(Boolean value) {
        systemobject = value;
    }

    public String getDefaultDisplay() {
        return attributes.getProperty("displayno");
    }

    public String getDefaultPrinter() {
        return attributes.getProperty("kitchen.printer");
    }

    public void setDefaultPrinter(String ptr) {
        attributes.setProperty("kitchen.printer", ptr);
    }

    public void setDefaultDisplay(String display) {
        attributes.setProperty("displayno", display);
    }

    public Boolean getPtrOverride() {
        return "true".equals(attributes.getProperty("product.ptroverride"));
    }

    public int getBurnValue() {
        return Integer.valueOf(attributes.getProperty("product.loyaltyburn"));
    }

    public int getEarnValue() {
        return Integer.valueOf(attributes.getProperty("product.loyaltyearn"));
    }

    void setTicket(String ticket, int line) {
        m_sTicket = ticket;
        m_iLine = line;
    }

    public String getTicket() {
        return m_sTicket;
    }

    public void setRefundTicket(String ticket, int line) {
        m_sTicket = ticket;
        m_iLine = line;
    }

    //Set up the ticketline to save to database
    @Override
    public void writeValues(DataWrite dp) throws BasicException {
//        dp.setString(1, m_sTicket);
//        dp.setInt(2, m_iLine);
//        dp.setString(3, productid);
//        dp.setString(4, attsetinstid);
//        dp.setDouble(5, multiply);
//        dp.setDouble(6, price);
//        dp.setDouble(7, priceinc);
//        dp.setDouble(8, priceexc);
//        dp.setDouble(9, pricebuy);
//        dp.setString(10, tax.getId());
//        try {
//            ByteArrayOutputStream o = new ByteArrayOutputStream();
//            attributes.storeToXML(o, AppLocal.APP_NAME, "UTF-8");
//            dp.setBytes(11, o.toByteArray());
//        } catch (IOException e) {
//            dp.setBytes(11, null);
//        }
//        dp.setDouble(12, refundQty);
//        dp.setBoolean(13, taxinclusive);
//        dp.setDouble(14, tax.getRate());
//        if (taxinclusive) {
//            dp.setDouble(15, (multiply * price) - ((multiply * price) / (1 + tax.getRate())));
//        } else {
//            dp.setDouble(15, tax.getRate() * price * multiply);
//        }
//        dp.setDouble(16, commission);
//        dp.setString(17, cardnumber);
    }

    @Override
    public void readValues(DataRead dr) throws BasicException {
        m_sTicket = dr.getString(1);
        m_iLine = dr.getInt(2);
        productid = dr.getString(3);
        attsetinstid = dr.getString(4);
        multiply = dr.getDouble(5);
        price = dr.getDouble(6);

//        tax = new TaxInfo(
//                dr.getString(7),
//                dr.getString(8),
//                dr.getString(9),
//                dr.getString(10),
//                dr.getString(11),
//                dr.getDouble(12),
//                dr.getBoolean(13),
//                dr.getInt(14),
//                dr.getBoolean(15));
        attributes = new Properties();
        try {
            byte[] img = dr.getBytes(16);
            if (img != null) {
                attributes.loadFromXML(new ByteArrayInputStream(img));
            }
        } catch (IOException e) {
        }
        refundQty = dr.getDouble(17);
        taxinclusive = dr.getBoolean(18);
    }


    public Boolean getManageStock() {
        return "true".equals(attributes.getProperty("product.managestock"));
    }

    public void setManageStock(Boolean value) {
        attributes.setProperty("product.managestock", value ? "true" : "false");
    }

    public int getTicketLine() {
        return m_iLine;
    }

    public void setTicketLine(int line) {
        m_iLine = line;
    }

    public Double getRefundQty() {
        return refundQty;
    }

    public void setRefundQty(double qty) {
        refundQty = qty;
    }

    public String getProductID() {
        return productid;
    }

    public Double getOrderQty() {
        return orderQty;
    }

    public void setOrderQty(double qty) {
        orderQty = qty;
    }

    public void setProductID(String value) {
        productid = value;
    }

    public String getProductName() {
        return attributes.getProperty("product.name");
    }

    public String getProductAttSetId() {
        return attributes.getProperty("product.attsetid");
    }

    public String getProductAttSetInstDesc() {
        return attributes.getProperty("product.attsetdesc", "");
    }

    public void setProductAttSetInstDesc(String value) {
        if (value == null) {
            attributes.remove(value);
        } else {
            attributes.setProperty("product.attsetdesc", value);
        }
    }

    public String getProductAttSetInstId() {
        return attsetinstid;
    }

    public void setProductAttSetInstId(String value) {
        attsetinstid = value;
    }

    public boolean isProductCom() {
        return "true".equals(attributes.getProperty("product.com"));
    }

    public String getProductTaxCategoryID() {
        return (attributes.getProperty("product.taxcategoryid"));
    }

    public void setProductTaxCategoryID(String taxID) {
        attributes.setProperty("product.taxcategoryid", taxID);
    }

    public String getProductCategoryID() {
        return (attributes.getProperty("product.categoryid"));
    }

    public double getMultiply() {
        if (multiply < 0) {
            return multiply * -1;
        } else {
            return multiply;
        }
    }

    public void setMultiply(double dValue) {
        multiply = dValue;
    }

    public double getPrice() {
        return price;
    }

    public double getLinePrice() {
        return price * getMultiply();
    }

    public void setPrice(double dValue) {
        price = dValue;
    }

    public double getPriceTax() {
        if (price < 0) {
            return price * -1 * (1.0 + getTaxRate());
        } else {
            return price * (1.0 + getTaxRate());
        }
    }

    public void setPriceTax(double dValue) {
        price = dValue / (1.0 + getTaxRate());
    }

//    public TaxInfo getTaxInfo() {
//        return tax;
//    }
//
//    public void setTaxInfo(TaxInfo value) {
//        tax = value;
//    }

    public Boolean isSystemProperty() {
        return true;
        //return product.isSystemObject();
    }

    public String getProperty(String key) {
        if (attributes.getProperty(key) == null) {
            return null;
        }
        return attributes.getProperty(key);
    }

    public String getProperty(String key, String defaultvalue) {
        return attributes.getProperty(key, defaultvalue);
    }

    public void setProperty(String key, String value) {
        attributes.setProperty(key, value);
    }

    public Properties getProperties() {
        return attributes;
    }

    public double getTaxRate() {
        return 0.00;
        //return tax == null ? 0.0 : tax.getRate();
    }

    public double getSubValue() {
        return price * multiply;
    }

    public double getTax() {
        return price * multiply * getTaxRate();
    }

    public double getValue() {
        return price * multiply * (1.0 + getTaxRate());
    }

    public double getValueExcl() {
        return price * multiply;
    }

    public String printName() {
        return StringUtils.encodeXML(attributes.getProperty("product.name"));
    }

    public String printBarcode() {
        return StringUtils.encodeXML(attributes.getProperty("product.code"));
    }

    public String getBarcode() {
        return attributes.getProperty("product.code");
    }

    public String printMultiply() {
        return Formats.DOUBLE.formatValue(getMultiply());
    }

    public String printRefundQty() {
        return Formats.DOUBLE.formatValue(refundQty);
    }

    public String printPrice() {
        return Formats.CURRENCY.formatValue(getPrice());
    }

    public String printPriceTax() {
        return Formats.CURRENCY.formatValue(getPriceTax());
    }

    public String printTax() {
        return Formats.CURRENCY.formatValue(getTax());
    }

    public String printTaxRate() {
        return Formats.PERCENT.formatValue(getTaxRate());
    }

    public String printSubValue() {
        return Formats.CURRENCY.formatValue(getSubValue());
    }

    public String printValue() {
        return Formats.CURRENCY.formatValue(getValue());
    }

    public String printValueExcl() {
        return Formats.CURRENCY.formatValue(getValueExcl());
    }

    public boolean isProductKitchen() {
        return "true".equals(attributes.getProperty("product.kitchen"));
    }

    public boolean isProductDisplay() {
        return "true".equals(attributes.getProperty("usedisplay"));
    }

    public boolean isProductService() {
        return "true".equals(attributes.getProperty("product.service"));
    }

    public boolean isProductVprice() {
        return "true".equals(attributes.getProperty("product.vprice"));
    }

    public boolean isProductVerpatrib() {
        return "true".equals(attributes.getProperty("product.verpatrib"));
    }

    public String printTextTip() {
        return attributes.getProperty("product.texttip");
    }

    public boolean isProductWarranty() {
        return "true".equals(attributes.getProperty("product.warranty"));
    }

    public boolean isAlwaysAvailable() {
        return "true".equals(attributes.getProperty("product.alwaysavailable"));
    }

    public String getDiscounted() {
        return (attributes.getProperty("product.discounted"));
    }

    public void setDiscounted(String value) {
        attributes.setProperty("product.discounted", value);
    }

    public Integer getEarnPoints() {
        return Integer.valueOf(attributes.getProperty("product.loyaltypoints"));
    }

    public String printAlias() {
        return StringUtils.encodeXML(attributes.getProperty("product.alias"));
    }

    public void setUpdated(Boolean value) {
        updated = value;
    }

    public boolean getUpdated() {
        return updated;
    }

    public Boolean isTaxInclusive() {
        return taxinclusive;
    }

    public String getSingleRetailPrice() {
        return Formats.CURRENCY.formatValue(price);
    }

    public String getRetail() {
       return "0.00";
     //   return Formats.CURRENCY.formatValue(product.getUnitPrice(multiply));
    }

    public Double getSellingPrice() {
        return Double.valueOf(attributes.getProperty("product.sellpriceinc"));
    }

    public void setSellingPrice(Double value) {
        //product.setSellingPrice(value);
    }

    public String printPriceIncludingTax() {
        return Formats.CURRENCY.formatValue(getPriceTax());
    }
}
