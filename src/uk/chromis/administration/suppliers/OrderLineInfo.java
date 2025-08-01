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

import java.util.Date;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import uk.chromis.administration.base.BaseLocaleInfo;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;
import uk.chromis.pos.forms.LocalResource;

/**
 *
 * @author John
 */
public class OrderLineInfo extends BaseLocaleInfo {

    private static final long serialVersionUID = 7587696873037L;

    private String id = null;
    private Integer lineno;
    private String stockcode;
    private String orderid = null;
    private String productid = null;
    private String productname = null;
    private Double uomfactor = 0.00;
    private String uomdescription = null;
    private Double qty = 0.00;
    private Double orderBalance = 0.00;
    private Date orderdate;
    private Double packcost = 0.00;
    private Date receiptdate;
    private String siteGuid = null;
    private Double taxrate = 0.00;
    private TextField receivedQty;
    private TextField packcoststr;

    public OrderLineInfo() {

    }

    public OrderLineInfo(String id, Integer lineno, String stockcode, String orderid, String productid, String productname, Double uomfactor,
            String uomdescription, Double qty, Double packcost,  Double taxrate, String siteGuid) {
        this.id = id;
        this.lineno = lineno;
        this.stockcode = stockcode;
        this.orderid = orderid;
        this.productid = productid;
        this.productname = productname;
        this.qty = qty;
        this.uomfactor = uomfactor;
        this.uomdescription = uomdescription;
        this.packcost = packcost;
        this.taxrate = taxrate;
        this.siteGuid = siteGuid;

        //packcoststr = localeString( packcost);
        receivedQty = new TextField(String.valueOf(qty));
        receivedQty.prefWidth(40);
        receivedQty.prefHeight(17);

        receivedQty.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                receivedQty.setText(oldValue);
            }
        });

        receivedQty.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                receivedQty.setText((receivedQty.getText().isEmpty()) ? String.valueOf(qty) : receivedQty.getText());
            }
        });

        packcoststr = new TextField(localeString(packcost));
        packcoststr.prefWidth(40);
        packcoststr.prefHeight(17);

        packcoststr.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                packcoststr.setText(oldValue);
            }
        });

        packcoststr.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                packcoststr.setText(localeString(
                        (packcoststr.getText().equals(".") || packcoststr.getText().equals(",") || packcoststr.getText().isEmpty()) ? 0.00 : parseLocaleString(packcoststr.getText())));
            }
        });

    }

    public OrderLineInfo(String id, Integer lineno, String stockcode, String orderid, String productid, String productname, Double uomfactor,
            String uomdescription, Double qty, Double orderbalance, Double packcost, Double taxrate, Double receivedqty,  Double receivedprice, String siteGuid) {
        this.id = id;
        this.lineno = lineno;
        this.stockcode = stockcode;
        this.orderid = orderid;
        this.productid = productid;
        this.productname = productname;
        this.qty = qty;
        this.uomfactor = uomfactor;
        this.uomdescription = uomdescription;
        this.packcost = packcost;
        this.taxrate = taxrate;
        this.siteGuid = siteGuid;
        this.orderBalance = orderbalance;

        receivedQty = new TextField(String.valueOf(orderBalance));
        receivedQty.prefWidth(40);
        receivedQty.prefHeight(17);
        
        if (orderBalance == 0){
            receivedQty.setDisable(true);
            receivedQty.setText(String.valueOf(qty));
        }

        receivedQty.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                receivedQty.setText(oldValue);
            }
        });

        receivedQty.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                receivedQty.setText((receivedQty.getText().isEmpty()) ? String.valueOf(qty) : receivedQty.getText());
                if (Double.valueOf(receivedQty.getText()) > orderBalance){                    
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.incorrectReceivedQty"), 
                            (Stage) receivedQty.getScene().getWindow(), "", true);
                    receivedQty.setText("0.00");
                }  
            }
        });

        packcoststr = new TextField(localeString(packcost));
        packcoststr.prefWidth(40);
        packcoststr.prefHeight(17);

        packcoststr.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                packcoststr.setText(oldValue);
            }
        });

        packcoststr.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                packcoststr.setText(localeString(
                        (packcoststr.getText().equals(".") || packcoststr.getText().equals(",") || packcoststr.getText().isEmpty()) ? packcost : parseLocaleString(packcoststr.getText())));
            }
        });

    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getLineno() {
        return lineno;
    }

    public void setLineno(Integer lineno) {
        this.lineno = lineno;
    }

    public String getStockcode() {
        return stockcode;
    }

    public void setStockcode(String stockcode) {
        this.stockcode = stockcode;
    }

    public String getOrderid() {
        return orderid;
    }

    public void setOrderid(String orderid) {
        this.orderid = orderid;
    }

    public String getProductid() {
        return productid;
    }

    public void setProductid(String productid) {
        this.productid = productid;
    }

    public String getProductName() {
        return productname;
    }

    public void setProductName(String productName) {
        this.productname = productName;
    }

    public Double getUomfactor() {
        return uomfactor;
    }

    public void setUomfactor(Double uomfactor) {
        this.uomfactor = uomfactor;
    }

    public String getUomdescription() {
        return uomdescription;
    }

    public void setUomdescription(String uomdescription) {
        this.uomdescription = uomdescription;
    }

    public Double getQty() {
        return qty;
    }

    public void setQty(Double qty) {
        this.qty = qty;
    }

    public Date getOrderdate() {
        return orderdate;
    }

    public void setOrderdate(Date orderdate) {
        this.orderdate = orderdate;
    }

    public Double getPackCost() {
        return packcost;
    }

    public Date getReceiptdate() {
        return receiptdate;
    }

    public void setReceiptdate(Date receiptdate) {
        this.receiptdate = receiptdate;
    }

    public String getSiteGuid() {
        return siteGuid;
    }

    public void setSiteGuid(String siteGuid) {
        this.siteGuid = siteGuid;
    }

    public Double getTaxrate() {
        return taxrate;
    }

    public void setTaxrate(Double taxrate) {
        this.taxrate = taxrate;
    }

    public void setReceivedQty(TextField received) {
        this.receivedQty = received;
    }

    public Double getQtyReceived() {
        return parseLocaleString(receivedQty.getText());
    }

    public TextField getReceivedQty() {
        return receivedQty;
    }

    public Double getReceivedPrice() {
        return parseLocaleString(packcoststr.getText());
    }

    public Double getLineCost() {
        return getReceivedPrice() * getQtyReceived();
    }

    public TextField getPackCostStr() {
        return packcoststr;
    }

    public void setPackCost(Double packcost) {
        this.packcost = packcost;
    }

    public Double getOrderBalance() {
        return orderBalance;
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                OrderLineInfo orderLine = new OrderLineInfo();

                orderLine.id = dr.getString(1);
                orderLine.lineno = dr.getInt(2);
                orderLine.stockcode = dr.getString(3);
                orderLine.orderid = dr.getString(4);
                orderLine.productid = dr.getString(5);
                orderLine.productname = dr.getString(6);
                orderLine.uomfactor = dr.getDouble(7);
                orderLine.uomdescription = dr.getString(8);
                orderLine.qty = dr.getDouble(9);
                orderLine.orderBalance = dr.getDouble(10);                
                orderLine.orderdate = dr.getTimestamp(11);
                orderLine.packcost = dr.getDouble(12);
                orderLine.taxrate = dr.getDouble(13);
                orderLine.receiptdate = dr.getTimestamp(14);
                orderLine.siteGuid = dr.getString(15);
                return orderLine;
            }
        };
    }

    @Override
    public final String toString() {
        return id + " - " + id;
    }

}
