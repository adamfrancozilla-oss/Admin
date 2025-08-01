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


package uk.chromis.administration.suppliers;

import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

public class SupplierInfo {

    private static final long serialVersionUID = 7587696873037L;

    protected String id = null;
    protected String suppliername = null;
    protected String accountnumber = null;
    protected String address1 = null;
    protected String address2 = null;
    protected String city = null;
    protected String postcode = null;
    protected String email = null;
    protected String phone = null;
    protected String mobile = null;
    protected String fax = null;
    protected Double creditlimit = 0.00;
    protected String creditterms = null;
    protected String website = null;
    protected String contactname = null;
    protected Boolean accountactive = true;
    protected byte[] comments = null;
    protected String siteGuid = null;

    public SupplierInfo() {

    }

    public static long getSerialVersionUID() {
        return serialVersionUID;
    }

    public String getId() {
        return id;
    }

    public String getSuppliername() {
        return suppliername;
    }

    public String getAccountnumber() {
        return accountnumber;
    }

    public String getAddress1() {
        return address1;
    }

    public String getAddress2() {
        return address2;
    }

    public String getCity() {
        return city;
    }

    public String getPostcode() {
        return postcode;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getMobile() {
        return mobile;
    }

    public String getFax() {
        return fax;
    }

    public Double getCreditlimit() {
        return creditlimit;
    }

    public String getCreditterms() {
        return creditterms;
    }

    public String getWebsite() {
        return website;
    }

    public String getContactname() {
        return contactname;
    }

    public Boolean getAccountactive() {
        return accountactive;
    }

    public byte[] getComments() {
        return comments;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setSuppliername(String suppliername) {
        this.suppliername = suppliername;
    }

    public void setAccountnumber(String accountnumber) {
        this.accountnumber = accountnumber;
    }

    public void setAddress1(String address1) {
        this.address1 = address1;
    }

    public void setAddress2(String address2) {
        this.address2 = address2;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setPostcode(String postcode) {
        this.postcode = postcode;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public void setFax(String fax) {
        this.fax = fax;
    }

    public void setCreditlimit(Double creditlimit) {
        this.creditlimit = creditlimit;
    }

    public void setCreditterms(String creditterms) {
        this.creditterms = creditterms;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public void setContactname(String contactname) {
        this.contactname = contactname;
    }

    public void setAccountactive(Boolean accountactive) {
        this.accountactive = accountactive;
    }

    public void setComments(byte[] comments) {
        this.comments = comments;
    }

    public String getSiteGuid() {
        return siteGuid;
    }

    public void setSiteGuid(String siteGuid) {
        this.siteGuid = siteGuid;
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                SupplierInfo supplier = new SupplierInfo();

                supplier.id = dr.getString(SupplierData.INDEX_ID + 1);
                supplier.suppliername = dr.getString(SupplierData.INDEX_SUPPLIERNAME + 1);
                supplier.accountnumber = dr.getString(SupplierData.INDEX_ACCOUNTNUMBER + 1);
                supplier.address1 = dr.getString(SupplierData.INDEX_ADDRESS1 + 1);
                supplier.address2 = dr.getString(SupplierData.INDEX_ADDRESS2 + 1);
                supplier.city = dr.getString(SupplierData.INDEX_CITY + 1);
                supplier.postcode = dr.getString(SupplierData.INDEX_POSTCODE + 1);
                supplier.email = dr.getString(SupplierData.INDEX_EMAIL + 1);
                supplier.phone = dr.getString(SupplierData.INDEX_PHONE + 1);
                supplier.mobile = dr.getString(SupplierData.INDEX_MOBILE + 1);
                supplier.fax = dr.getString(SupplierData.INDEX_FAX + 1);
                supplier.creditlimit = dr.getDouble(SupplierData.INDEX_CREDITLIMIT + 1);
                supplier.creditterms = dr.getString(SupplierData.INDEX_CREDITTERMS + 1);
                supplier.website = dr.getString(SupplierData.INDEX_WEBSITE + 1);
                supplier.contactname = dr.getString(SupplierData.INDEX_CONTACTNAME + 1);
                supplier.accountactive = dr.getBoolean(SupplierData.INDEX_ACCOUNTACTIVE + 1);
                supplier.comments = dr.getBytes(SupplierData.INDEX_COMMENTS + 1);
                supplier.siteGuid = dr.getString(SupplierData.INDEX_SITEGUID + 1);
                return supplier;
            }
        };
    }

    @Override
    public final String toString() {
        return id + " - " + suppliername;
    }
}
