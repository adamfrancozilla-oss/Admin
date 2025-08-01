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

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;


public class SupplierInfoTable {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty suppliername = new SimpleStringProperty();
    private SimpleStringProperty accountnumber = new SimpleStringProperty();
    private SimpleStringProperty address1 = new SimpleStringProperty();
    private SimpleStringProperty city = new SimpleStringProperty();
    private SimpleStringProperty postcode = new SimpleStringProperty();
    private SimpleStringProperty phone = new SimpleStringProperty();
    private SimpleDoubleProperty creditlimit = new SimpleDoubleProperty();
    private SimpleStringProperty contactname = new SimpleStringProperty();

    public SupplierInfoTable() {

    }

    public SupplierInfoTable(String id, String suppliername, String accountnumber, String address1, String city, String postcode, String phone, Double creditlimit,
            String contactname) {
        this.id = new SimpleStringProperty(id);
        this.suppliername = new SimpleStringProperty(suppliername);
        this.accountnumber = new SimpleStringProperty(accountnumber);
        this.address1 = new SimpleStringProperty(address1);
        this.city = new SimpleStringProperty(city);
        this.postcode = new SimpleStringProperty(postcode);
        this.phone = new SimpleStringProperty(phone);
        this.creditlimit = new SimpleDoubleProperty(creditlimit);
        this.contactname = new SimpleStringProperty(contactname);
    }

    public SimpleStringProperty idProperty() {
        return id;
    }

    public SimpleStringProperty getSuppliernameProperty() {
        return suppliername;
    }

    public SimpleStringProperty getAccountnumberProperty() {
        return accountnumber;
    }

    public SimpleStringProperty getAddress1Property() {
        return address1;
    }

    public SimpleStringProperty getCityProperty() {
        return city;
    }

    public SimpleStringProperty getPostcodeProperty() {
        return postcode;
    }

    public SimpleStringProperty getPhoneProperty() {
        return phone;
    }

    public SimpleDoubleProperty getCreditlimitProperty() {
        return creditlimit;
    }

    public SimpleStringProperty getContactnameProperty() {
        return contactname;
    }

    public String getId() {
        return id.get();
    }

    public String getSuppliername() {
        return suppliername.get();
    }

    public String getAccountnumber() {
        return accountnumber.get();
    }

    public String getAddress1() {
        return address1.get();
    }

    public String getCity() {
        return city.get();
    }

    public String getPostcode() {
        return postcode.get();
    }

    public String getPhone() {
        return phone.get();
    }

    public Double getCreditlimit() {
        return creditlimit.get();
    }

    public String getContactname() {
        return contactname.get();
    }

    public void setId(String id) {
        this.id.set(id);
    }

    public void setSuppliername(String suppliername) {
        this.suppliername.set(suppliername);
    }

    public void setAccountnumber(String accountnumber) {
        this.accountnumber.set(accountnumber);
    }

    public void setAddress1(String address1) {
        this.address1.set(address1);
    }

    public void setCity(String city) {
        this.city.set(city);
    }

    public void setPostcode(String postcode) {
        this.postcode.set(postcode);
    }

    public void setPhone(String phone) {
        this.phone.set(phone);
    }

    public void setCreditlimit(Double creditlimit) {
        this.creditlimit.set(creditlimit);
    }

    public void setContactname(String contactname) {
        this.contactname.set(contactname);
    }


public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                SupplierInfoTable supplier = new SupplierInfoTable(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getString(3),
                        dr.getString(4),
                        dr.getString(5),
                        dr.getString(6),
                        dr.getString(7),
                        dr.getDouble(8),
                        dr.getString(9));
                return supplier;
            }
        };
    }
   
}
