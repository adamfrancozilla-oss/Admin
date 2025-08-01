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

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import uk.chromis.administration.DatabaseLogic;
import uk.chromis.administration.base.BaseLocaleInfo;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

/**
 *
 * @author John
 */
public class SupplierReceiptInfo extends BaseLocaleInfo {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty supplierid = new SimpleStringProperty();
    private SimpleStringProperty ponumber = new SimpleStringProperty();
    private SimpleStringProperty orderdate = new SimpleStringProperty();
    private SimpleStringProperty user = new SimpleStringProperty();
    private SimpleStringProperty status = new SimpleStringProperty();
    private SimpleStringProperty invoiceno = new SimpleStringProperty();
    private SimpleStringProperty receiveddate = new SimpleStringProperty();
    private SimpleDoubleProperty shipping = new SimpleDoubleProperty();
    private SimpleStringProperty suppliername = new SimpleStringProperty();
    private SimpleStringProperty invoiceTotal = new SimpleStringProperty();

    public SupplierReceiptInfo() {

    }

    public SupplierReceiptInfo(String id, String supplierid, String ponumber, String orderdate, String user, String status, String receiveddate,
            String invoiceno, Double shipping, String suppliername, String invoiceTotal) {
        this.id = new SimpleStringProperty(id);
        this.supplierid = new SimpleStringProperty(supplierid);
        this.ponumber = new SimpleStringProperty(ponumber);
        this.orderdate = new SimpleStringProperty(orderdate);
        this.user = new SimpleStringProperty(user);
        this.status = new SimpleStringProperty(status);
        this.invoiceno = new SimpleStringProperty(invoiceno);
        this.receiveddate = new SimpleStringProperty(receiveddate);
        this.shipping = new SimpleDoubleProperty(shipping);
        this.suppliername = new SimpleStringProperty(suppliername);
        this.invoiceTotal = new SimpleStringProperty(invoiceTotal);
    }

    public SimpleStringProperty ponumberProperty() {
        return ponumber;
    }

    public SimpleStringProperty orderdateProperty() {
        return orderdate;
    }

    public SimpleStringProperty userProperty() {
        return user;
    }

    public SimpleStringProperty statusProperty() {
//        if (status.getValue().equalsIgnoreCase("balance cancelled")) {
//            return new SimpleStringProperty("Received-part order");
//        }
        return status;
    }

    public SimpleStringProperty invoicenoProperty() {
        return invoiceno;
    }

    public SimpleStringProperty receiveddateProperty() {
        return receiveddate;
    }

    public SimpleStringProperty invoiceTotalProperty() {
        return invoiceTotal;
    }

    public SimpleStringProperty suppliernameProperty() {
        return suppliername;
    }

    public String getId() {
        return id.get();
    }

    public String getSupplierId() {
        return supplierid.get();
    }

    public String getPoNumber() {
        return ponumber.get();
    }

    public String getOrderDate() {
        return orderdate.get();
    }

    public String getUser() {
        return user.get();
    }

    public String getStatus() {
        return status.get();
    }

    public void setStatus(String status) {
        this.status = new SimpleStringProperty(status);
    }

    public String getInvoiceNo() {
        return invoiceno.get();
    }

    public String getReceivedDate() {
        return receiveddate.get();
    }

    public Double getShipping() {
        return shipping.get();
    }

    public String getSupplierName() {
        return suppliername.get();
    }

    public Double getOrderTotal() {
        return getShipping() + parseLocaleString(invoiceTotal.get());
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                SupplierReceiptInfo order = new SupplierReceiptInfo();
                String pattern = "dd/MM/yyyy";
                DateFormat df = new SimpleDateFormat(pattern);
                order.id = new SimpleStringProperty(dr.getString(1));
                order.supplierid = new SimpleStringProperty(dr.getString(2));
                order.ponumber = new SimpleStringProperty(dr.getString(3));
                order.orderdate = new SimpleStringProperty((dr.getTimestamp(4) == null) ? "" : df.format(dr.getTimestamp(4)));
                order.user = new SimpleStringProperty(DatabaseLogic.getInstance().getUsername(dr.getString(5)));
                order.status = new SimpleStringProperty((dr.getBoolean(12)) ? "Received" : "Received-Part order");
                order.receiveddate = new SimpleStringProperty((dr.getTimestamp(7) == null) ? "" : df.format(dr.getTimestamp(7)));
                order.invoiceno = new SimpleStringProperty(dr.getString(8));
                order.shipping = new SimpleDoubleProperty((dr.getDouble(9) == null) ? 0.00 : dr.getDouble(9));
                order.suppliername = new SimpleStringProperty(dr.getString(10));
                order.invoiceTotal = new SimpleStringProperty((dr.getDouble(11) == null) ? "0.00" : String.format(currentLocale, "%.2f", dr.getDouble(11)));

                return order;
            }
        };
    }

}
