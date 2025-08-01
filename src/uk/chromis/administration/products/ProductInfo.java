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
package uk.chromis.administration.products;

import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;
import java.awt.image.BufferedImage;
import java.util.Date;
import javafx.scene.control.TableView;
import uk.chromis.data.loader.ImageUtils;

public class ProductInfo {

    private static final long serialVersionUID = 7587696873037L;

    protected String id = null;
    protected String reference = null;
    protected String code = null;
    protected String codetype = null;
    protected String name = null;
    protected Double pricebuy = 0.00;
    protected Double pricesell = 0.00;
    protected Double pricesellinc = 0.00;
    protected String category = null;
    protected String taxcat = null;
    protected String attributeset_id = null;
    protected Boolean iscom = false;
    protected Boolean isscale = false;
    protected Boolean iskitchen = false;
    protected String kitchendescription = "";
    protected Boolean isservice = false;
    protected String display = null;
    protected byte[] attributes = null;
    protected Boolean isvprice = false;
    protected Boolean isverpatrib = false;
    protected String texttip = null;
    protected Boolean warranty = false;
    protected BufferedImage image = null;
    protected String alias = null;
    protected Boolean alwaysavailable = false;
    protected Double candiscount = -1.00;
    protected Boolean iscatalog = true;
    protected Integer catorder = 0;
    protected Boolean managestock = true;
    protected Double commission = 0.00;
    protected Boolean remotedisplay = false;
    protected Double averagecost = 0.00;
    protected Integer burnvalue = 0;
    protected Integer earnvalue = 0;
    protected Double loyaltymultiplier = 0.00;
    protected String sellunit = null;
    protected String stockunit = null;
    protected String buyunit = null;
    protected Integer agerestricted = -1;
    protected Boolean isingredient = false;
    protected Boolean systemobject = false;
    protected Boolean retired = false;
    protected Date creationdate = null;
    protected String siteguid = null;
    protected TableView barcodes;
    protected TableView suppliers;
    protected String remoteprinter = null;
    protected Integer displayid = 0;
    protected String buytax = null;
    protected Boolean auxiliarypermitted = false;

    public ProductInfo() {

    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getCodeType() {
        return codetype;
    }

    public void setCodeType(String codetype) {
        this.codetype = codetype;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getPriceBuy() {
        return pricebuy;
    }

    public void setPriceBuy(Double pricebuy) {
        this.pricebuy = pricebuy;
    }

    public Double getPriceSell() {
        return pricesell;
    }

    public void setPriceSell(Double pricesell) {
        this.pricesell = pricesell;
    }

    public Double getPriceSellInc() {
        return pricesellinc;
    }

    public void setPriceSellInc(Double pricesellinc) {
        this.pricesellinc = pricesellinc;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getTaxcat() {
        return taxcat;
    }

    public void setTaxcat(String taxcat) {
        this.taxcat = taxcat;
    }

    public String getAttributeset_id() {
        return attributeset_id;
    }

    public void setAttributeset_id(String attributeset_id) {
        this.attributeset_id = attributeset_id;
    }

    public Boolean isCom() {
        return iscom;
    }

    public void setIscom(Boolean iscom) {
        this.iscom = iscom;
    }

    public Boolean isScale() {
        return isscale;
    }

    public void setIsscale(Boolean isscale) {
        this.isscale = isscale;
    }

    public Boolean isKitchen() {
        return iskitchen;
    }

    public void setIskitchen(Boolean iskitchen) {
        this.iskitchen = iskitchen;
    }

    public Boolean isService() {
        return isservice;
    }

    public void setIsservice(Boolean isservice) {
        this.isservice = isservice;
    }

    public String getDisplay() {
        return display;
    }

    public void setDisplay(String display) {
        this.display = display;
    }

    public byte[] getAttributes() {
        return attributes;
    }

    public void setAttributes(byte[] attributes) {
        this.attributes = attributes;
    }

    public Boolean isVprice() {
        return isvprice;
    }

    public void setIsvprice(Boolean isvprice) {
        this.isvprice = isvprice;
    }

    public Boolean isVerpatrib() {
        return isverpatrib;
    }

    public void setIsverpatrib(Boolean isverpatrib) {
        this.isverpatrib = isverpatrib;
    }

    public String getTexttip() {
        return texttip;
    }

    public void setTexttip(String texttip) {
        this.texttip = texttip;
    }

    public Boolean getWarranty() {
        return warranty;
    }

    public void setWarranty(Boolean warranty) {
        this.warranty = warranty;
    }

    public BufferedImage getImage() {
        return image;
    }

    public void setImage(BufferedImage image) {
        this.image = image;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public Boolean isAlwaysAvailable() {
        return alwaysavailable;
    }

    public void setAlwaysAvailable(Boolean alwaysavailable) {
        this.alwaysavailable = alwaysavailable;
    }

    public Boolean canDiscount() {
        return (candiscount != -1.00);
    }

    public Double getDiscount() {
        return candiscount;
    }

    public Boolean isAgeRestricted() {
        return (agerestricted != -1.00);
    }

    public Integer getRestrictionAge() {
        return agerestricted;
    }

    public Boolean isCatalog() {
        return iscatalog;
    }

    public void setIscatalog(Boolean iscatalog) {
        this.iscatalog = iscatalog;
    }

    public Integer getCatorder() {
        return catorder;
    }

    public void setCatorder(Integer catorder) {
        this.catorder = catorder;
    }

    public Boolean manageStock() {
        return managestock;
    }

    public void setManageStock(Boolean managestock) {
        this.managestock = managestock;
    }

    public Double getCommission() {
        return commission;
    }

    public void setCommission(Double commission) {
        this.commission = commission;
    }

    public Boolean getRemoteDisplay() {
        return remotedisplay;
    }

    public void setRemoteDisplay(Boolean remotedisplay) {
        this.remotedisplay = remotedisplay;
    }

    public Double getAverageCost() {
        return averagecost;
    }

    public void setAverageCost(Double averagecost) {
        this.averagecost = averagecost;
    }

    public Integer getBurnValue() {
        return burnvalue;
    }

    public void setBurnValue(Integer burnvalue) {
        this.burnvalue = burnvalue;
    }

    public Integer getEarnValue() {
        return earnvalue;
    }

    public void setEarnValue(Integer earnvalue) {
        this.earnvalue = earnvalue;
    }

    public Double getLoyaltyMultiplier() {
        return loyaltymultiplier;
    }

    public void setLoyaltyMultiplier(Double loyaltymultiplier) {
        this.loyaltymultiplier = loyaltymultiplier;
    }

    public String getSellUnit() {
        return sellunit;
    }

    public void setSellUnit(String sellunit) {
        this.sellunit = sellunit;
    }

    public String getstockUnit() {
        return stockunit;
    }

    public void setStockUnit(String stockunit) {
        this.stockunit = stockunit;
    }

    public String getBuyUnit() {
        return buyunit;
    }

    public void setBuyUnit(String buyunit) {
        this.buyunit = buyunit;
    }

    public Boolean isSystemObject() {
        return systemobject;
    }

    public void setSystemObject(Boolean systemobject) {
        this.systemobject = systemobject;
    }

    public Date getCreationDate() {
        return creationdate;
    }

    public String getSiteGuid() {
        return siteguid;
    }

    public void setSiteGuid(String siteguid) {
        this.siteguid = siteguid;
    }

    public String getRemotePrinter() {
        return remoteprinter;
    }

    public void setRemotePrinter(String remoteprinter) {
        this.remoteprinter = remoteprinter;
    }

    public Integer getDisplayid() {
        return displayid;
    }

    public void setDisplayID(Integer displayid) {
        this.displayid = displayid;
    }

    public Boolean getAuxiliaryPermitted() {
        return auxiliarypermitted;
    }

    public void setAuxiliaryPermitted(Boolean value) {
        this.auxiliarypermitted = value;
    }

    public TableView getBarcodes() {
        return barcodes;
    }

    public void setBarcodes(TableView barcodes) {
        this.barcodes = barcodes;
    }

    public Boolean isIngredient() {
        return isingredient;
    }

    public String getKitchenDescription() {
        return kitchendescription;
    }

    public void setKitchenDescription(String kitchendescription) {
        this.kitchendescription = kitchendescription;
    }

    public String getBuytax() {
        return buytax;
    }

    public void setBuytax(String buytax) {
        this.buytax = buytax;
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {

                // If this assert fails it is likely a coding error
                // Look at the number of fields fetched by the SELECT statement
                // and cross check for a mismatch in the INDEX_xxx fields in
                // DataLogicSales
                ProductInfo product = new ProductInfo();

                product.id = dr.getString(ProductData.INDEX_ID + 1);
                product.reference = dr.getString(ProductData.INDEX_REFERENCE + 1);
                product.code = dr.getString(ProductData.INDEX_CODE + 1);
                product.codetype = dr.getString(ProductData.INDEX_CODETYPE + 1);
                product.name = dr.getString(ProductData.INDEX_NAME + 1);
                product.pricebuy = dr.getDouble(ProductData.INDEX_PRICEBUY + 1);
                product.pricesell = dr.getDouble(ProductData.INDEX_PRICESELL + 1);
                product.pricesellinc = dr.getDouble(ProductData.INDEX_PRICESELLINC + 1);
                product.category = dr.getString(ProductData.INDEX_CATEGORY + 1);
                product.taxcat = dr.getString(ProductData.INDEX_TAXCAT + 1);
                product.attributeset_id = dr.getString(ProductData.INDEX_ATTRIBUTESET_ID + 1);
                product.iscom = dr.getBoolean(ProductData.INDEX_ISCOM + 1);
                product.isscale = dr.getBoolean(ProductData.INDEX_ISSCALE + 1);
                product.iskitchen = dr.getBoolean(ProductData.INDEX_ISKITCHEN + 1);
                product.kitchendescription = dr.getString(ProductData.INDEX_KITCHENDESCRIPTION + 1);
                product.isservice = dr.getBoolean(ProductData.INDEX_ISSERVICE + 1);
                product.display = dr.getString(ProductData.INDEX_DISPLAY + 1);
                product.attributes = dr.getBytes(ProductData.INDEX_ATTRIBUTES + 1);
                product.isvprice = dr.getBoolean(ProductData.INDEX_ISVPRICE + 1);
                product.isverpatrib = dr.getBoolean(ProductData.INDEX_ISVERPATRIB + 1);
                product.warranty = dr.getBoolean(ProductData.INDEX_WARRANTY + 1);
                product.image = ImageUtils.readImage(dr.getBytes(ProductData.INDEX_IMAGE + 1));
                product.alias = dr.getString(ProductData.INDEX_ALIAS + 1);
                product.alwaysavailable = dr.getBoolean(ProductData.INDEX_ALWAYSAVAILABLE + 1);
                product.candiscount = dr.getDouble(ProductData.INDEX_CANDISCOUNT + 1);
                product.iscatalog = dr.getBoolean(ProductData.INDEX_ISCATALOG + 1);
                product.catorder = dr.getInt(ProductData.INDEX_CATORDER + 1);
                product.managestock = dr.getBoolean(ProductData.INDEX_MANAGESTOCK + 1);
                product.commission = dr.getDouble(ProductData.INDEX_COMMISSION + 1);
                product.remotedisplay = dr.getBoolean(ProductData.INDEX_REMOTEDISPLAY + 1);
                product.averagecost = dr.getDouble(ProductData.INDEX_AVERAGECOST + 1);
                product.burnvalue = dr.getInt(ProductData.INDEX_BURNVALUE + 1);
                product.earnvalue = dr.getInt(ProductData.INDEX_EARNVALUE + 1);
                product.loyaltymultiplier = dr.getDouble(ProductData.INDEX_LOYALTYMULTIPLIER + 1);
                product.sellunit = dr.getString(ProductData.INDEX_SELLUNIT + 1);
                product.stockunit = dr.getString(ProductData.INDEX_STOCKUNIT + 1);
                product.buyunit = dr.getString(ProductData.INDEX_BUYUNIT + 1);
                product.agerestricted = dr.getInt(ProductData.INDEX_AGERESTRICTED + 1);
                product.isingredient = dr.getBoolean(ProductData.INDEX_ISINGREDIENT + 1);
                product.retired = dr.getBoolean(ProductData.INDEX_RETIRED + 1);
                product.auxiliarypermitted = dr.getBoolean(ProductData.INDEX_AUXILIARYPERMITTED + 1);
                product.systemobject = dr.getBoolean(ProductData.INDEX_SYSTEMOBJECT + 1);
                product.remoteprinter = dr.getString(ProductData.INDEX_REMOTEPRINTER + 1);
                product.displayid = dr.getInt(ProductData.INDEX_DISPLAYID + 1);
                product.buytax = dr.getString(ProductData.INDEX_BUYTAX + 1);
                product.siteguid = dr.getString(ProductData.INDEX_SITEGUID + 1);
                return product;
            }
        };
    }

    @Override
    public final String toString() {
        return id + " - " + name;
    }
}
