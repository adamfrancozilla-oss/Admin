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

import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.IKeyed;
import uk.chromis.data.loader.ImageUtils;
import uk.chromis.data.loader.SerializerRead;

import java.awt.image.BufferedImage;
import java.util.Date;

public class CustomerInfo implements IKeyed {

    private static final long serialVersionUID = 9083257536541L;
    protected String id;
    protected String customerType;
    protected String name;
    protected String accountNumber;
    protected Boolean taxExempt;
    protected Date reviewDate;
    protected String customerCard;
    protected Double creditLimit;
    protected String address;
    protected String address2;
    protected String postal;
    protected String city;
    protected String firstName;
    protected String lastName;
    protected String email;
    protected String phone;
    protected String mobile;
    protected String fax;
    protected String notes;
    protected Boolean ActiveCustomer;
    protected Date curDate;
    protected Double currentDebt;
    protected BufferedImage image = null;
    protected Double customerDiscount;
    protected Date dob;
    protected String loyaltyCardId;
    protected String loyaltyCardNumber;
    protected Boolean loyaltyenabled;
    protected Boolean marketable;
    protected String siteguid;
    protected static String searchStr;

    public CustomerInfo() {
    }

    public CustomerInfo(String id, String customerType, String accountNumber, String name, String customerCard, Double creditLimit, String address,
            String address2, String postal, String city, String firstName, String lastName, String email,
            String phone, String mobile, String fax, String notes, Boolean ActiveCustomer, Date curDate, Double currentDebt,
            BufferedImage image, Double customerDiscount, Date dob, String loyaltyCardId, String loyaltyCardNumber, Boolean loyaltyenabled, Boolean marketable, Boolean taxExempt, Date reviewDate) {
        this.id = id;
        this.customerType = customerType;
        this.name = name;
        this.accountNumber = accountNumber;
        this.taxExempt = taxExempt;
        this.reviewDate = reviewDate;
        this.customerCard = customerCard;
        this.creditLimit = creditLimit;
        this.address = address;
        this.address2 = address2;
        this.postal = postal;
        this.city = city;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.mobile = mobile;
        this.fax = fax;
        this.notes = notes;
        this.ActiveCustomer = ActiveCustomer;
        this.curDate = curDate;
        this.currentDebt = currentDebt;
        this.image = image;
        this.customerDiscount = customerDiscount;
        this.dob = dob;
        this.loyaltyCardId = loyaltyCardId;
        this.loyaltyCardNumber = loyaltyCardNumber;
        this.loyaltyenabled = loyaltyenabled;
        this.marketable = marketable;

    }

    @Override
    public Object getKey() {
        return id;
    }

    public String getId() {
        return id;
    }

    public String getCustomerType() {
        return customerType;
    }

    public Boolean isTaxExempt() {
        return taxExempt;
    }

    public Date getReviewDate() {
        return reviewDate;
    }

    public Boolean isAccount() {
        return customerType.equalsIgnoreCase("account");
    }

    public void setCustomerType(String customerType) {
        this.customerType = customerType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getCustomerCard() {
        return customerCard;
    }

    public void setCustomerCard(String customerCard) {
        this.customerCard = customerCard;
    }

    public Double getCreditLimit() {
        return creditLimit;
    }

    public void setCreditLimit(Double creditLimit) {
        this.creditLimit = creditLimit;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getAddress2() {
        return address2;
    }

    public void setAddress2(String address2) {
        this.address2 = address2;
    }

    public String getPostal() {
        return postal;
    }

    public void setPostal(String postal) {
        this.postal = postal;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getFax() {
        return fax;
    }

    public void setFax(String fax) {
        this.fax = fax;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Boolean isActiveCustomer() {
        return ActiveCustomer;
    }

    public void setActiveCustomer(Boolean ActiveCustomer) {
        this.ActiveCustomer = ActiveCustomer;
    }

    public Date getCurDate() {
        return curDate;
    }

    public void setCurDate(Date curDate) {
        this.curDate = curDate;
    }

    public Double getCurrentDebt() {
        return currentDebt;
    }

    public void setCurrentDebt(Double currentDebt) {
        this.currentDebt = currentDebt;
    }

    public BufferedImage getImage() {
        return image;
    }

    public void setImage(BufferedImage image) {
        this.image = image;
    }

    public Double getCustomerDiscount() {
        return customerDiscount;
    }

    public void setCustomerDiscount(Double customerDiscount) {
        this.customerDiscount = customerDiscount;
    }

    public Date getDob() {
        return dob;
    }

    public void setDob(Date dob) {
        this.dob = dob;
    }

    public String getLoyaltyCardId() {
        return loyaltyCardId;
    }

    public void setLoyaltyCardId(String loyaltyCardId) {
        this.loyaltyCardId = loyaltyCardId;
    }

    public String getLoyaltyCardNumber() {
        return loyaltyCardNumber;
    }

    public void setLoyaltyCardNumber(String loyaltyCardNumber) {
        this.loyaltyCardNumber = loyaltyCardNumber;
    }

    public Boolean isLoyaltyenabled() {
        return loyaltyenabled;
    }

    public void setLoyaltyenabled(Boolean loyaltyenabled) {
        this.loyaltyenabled = loyaltyenabled;
    }

    public Boolean isMarketable() {
        return marketable;
    }

    public void setMarketable(Boolean marketable) {
        this.marketable = marketable;
    }

    public String getSiteguid() {
        return siteguid;
    }

    public void setSiteguid(String siteguid) {
        this.siteguid = siteguid;
    }

    public String getSearchStr() {
        return searchStr.toString();
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                StringBuilder search = new StringBuilder(" ");
                CustomerInfo record = new CustomerInfo();
                record.id = dr.getString(1);

                record.customerType = dr.getString(2);
                record.name = dr.getString(3);
                record.accountNumber = dr.getString(4);
                record.customerCard = dr.getString(5);
                record.creditLimit = dr.getDouble(6);
                record.address = dr.getString(7);
                record.address2 = dr.getString(8);
                record.postal = dr.getString(9);
                record.city = dr.getString(10);
                record.firstName = dr.getString(11);
                record.lastName = dr.getString(12);
                record.email = dr.getString(13);
                record.phone = dr.getString(14);
                record.mobile = dr.getString(15);
                record.fax = dr.getString(16);
                record.notes = dr.getString(17);
                record.ActiveCustomer = dr.getBoolean(18);
                record.curDate = dr.getTimestamp(19);
                record.currentDebt = dr.getDouble(20);
                record.image = ImageUtils.readImage(dr.getBytes(21));
                record.customerDiscount = dr.getDouble(22);
                record.dob = dr.getTimestamp(23);
                record.loyaltyCardId = dr.getString(24);
                record.loyaltyCardNumber = dr.getString(25);
                record.loyaltyenabled = dr.getBoolean(26);
                record.marketable = dr.getBoolean(27);
                record.taxExempt = dr.getBoolean(28);
                record.reviewDate = dr.getTimestamp(29);
                record.siteguid = dr.getString(30);

                search.append(dr.getString(1) + " ");
                search.append(dr.getString(3) + " ");
                search.append(dr.getString(4) + " ");
                search.append(dr.getString(5) + " ");
                search.append(dr.getString(7) + " ");
                search.append(dr.getString(8) + " ");
                search.append(dr.getString(9) + " ");
                search.append(dr.getString(10) + " ");
                search.append(dr.getString(11) + " ");
                search.append(dr.getString(12) + " ");
                search.append(dr.getString(13) + " ");
                search.append(dr.getString(14) + " ");
                search.append(dr.getString(15) + " ");
                search.append(dr.getString(16) + " ");
                search.append(dr.getString(25) + " ");

                searchStr = search.toString();
                return record;
            }
        };

    }
}
