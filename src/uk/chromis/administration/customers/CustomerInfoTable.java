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
package uk.chromis.administration.customers;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.image.ImageView;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;
import uk.chromis.globals.IconFactory;
import uk.chromis.globals.SystemProperty;

public class CustomerInfoTable {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty accountname = new SimpleStringProperty();
    private SimpleStringProperty accountnumber = new SimpleStringProperty();
    private SimpleStringProperty email = new SimpleStringProperty();
    private SimpleStringProperty searchStr = new SimpleStringProperty();
    private SimpleStringProperty reviewDate = new SimpleStringProperty();
    private Boolean taxexempt;
    private Boolean active;
    private Boolean marketable;
    private Boolean loyaltyenabled;
    private Boolean account;
    //  private Date reviewDate;

    private ImageView activeImage;
    private ImageView exemptImage;
    private ImageView marketableImage;
    private ImageView accountImage;
    private ImageView loyaltyImage;

    DateFormat dateFormat = new SimpleDateFormat(SystemProperty.DATE);
    //            String strDate = dateFormat.format(date);  

    public CustomerInfoTable(String id, String accountname, String accountnumber, Boolean taxExempt, Date reviewDate, Boolean active, Boolean marketable, String email, Boolean loyaltyenabled, Boolean account, String searchStr) {
        this.id = new SimpleStringProperty(id);
        this.accountname = new SimpleStringProperty(accountname);
        this.accountnumber = new SimpleStringProperty(accountnumber);
        this.email = new SimpleStringProperty(email);
        this.searchStr = new SimpleStringProperty(searchStr);

        if (reviewDate == null) {
            this.reviewDate = new SimpleStringProperty("");
        } else {
            this.reviewDate = new SimpleStringProperty(dateFormat.format(reviewDate));
        }
//        this.reviewDate =(reviewDate == null)?"": new SimpleStringProperty(dateFormat.format(reviewDate));

        this.taxexempt = taxExempt;
        this.exemptImage = (taxexempt) ? IconFactory.getIconImage("tick.png") : null;

        this.active = active;
        this.activeImage = (active) ? IconFactory.getIconImage("tick.png") : null;

        this.marketable = marketable;
        this.marketableImage = (marketable) ? IconFactory.getIconImage("tick.png") : null;

        this.loyaltyenabled = loyaltyenabled;
        this.loyaltyImage = (loyaltyenabled) ? IconFactory.getIconImage("tick.png") : null;

        this.account = account;
        this.accountImage = (account) ? IconFactory.getIconImage("tick.png") : null;

    }

    public SimpleStringProperty reviewDateProperty() {
        return reviewDate;
    }

    public ImageView getExemptImage() {
        return exemptImage;
    }

    public ImageView getActiveImage() {
        return activeImage;
    }

    public ImageView getAccountImage() {
        return accountImage;
    }

    public ImageView getMarketableImage() {
        return marketableImage;
    }

    public ImageView getLoyaltyImage() {
        return loyaltyImage;
    }

    public SimpleStringProperty idProperty() {
        return id;
    }

    public void setId(SimpleStringProperty id) {
        this.id = id;
    }

    public String getId() {
        return id.get();
    }

    public SimpleStringProperty accountnameProperty() {
        return accountname;
    }

    public void setAccountname(SimpleStringProperty accountname) {
        this.accountname = accountname;
    }

    public String getAccountName() {
        return accountname.get();
    }

    public SimpleStringProperty accountnumberProperty() {
        return accountnumber;
    }

    public void setAccountnumber(SimpleStringProperty accountnumber) {
        this.accountnumber = accountnumber;
    }

    public String getAccountNumber() {
        return accountnumber.get();
    }

    public SimpleStringProperty emailProperty() {
        return email;
    }

    public void setEmail(SimpleStringProperty email) {
        this.email = email;
    }

    public String getEmail() {
        return email.get();
    }

    public Boolean isExempt() {
        return taxexempt;
    }

    public Boolean isActive() {
        return active;
    }

    public Boolean isMarketable() {
        return marketable;
    }

    public Boolean isLoyaltyEnabled() {
        return loyaltyenabled;
    }

    public Boolean isAccount() {
        return account;
    }

    public String getSearchStr() {
        return searchStr.get();
    }

    public static SerializerRead getSerializerRead() {
        return (DataRead dr) -> {
            CustomerInfoTable customer = new CustomerInfoTable(
                    dr.getString(1), //id
                    dr.getString(2), //reference
                    dr.getString(3), //barcode
                    dr.getBoolean(4),
                    dr.getTimestamp(5),
                    dr.getBoolean(6), //name
                    dr.getBoolean(7), //shortname
                    dr.getString(8), //category
                    dr.getBoolean(9), //sellprice
                    dr.getBoolean(10),
                    dr.getString(11)
            );
            return customer;
        };
    }

}
