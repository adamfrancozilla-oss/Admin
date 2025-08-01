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
import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import uk.chromis.administration.customers.CustomerDataLogic;
import uk.chromis.administration.customers.CustomerInfo;
import uk.chromis.globals.SystemProperty;
import uk.chromis.basic.BasicException;
import uk.chromis.commons.dbmanager.DbUtils;
import uk.chromis.commons.utils.TerminalInfo;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializableRead;
import uk.chromis.format.Formats;

//import uk.chromis.pos.loyalty.LoyaltyCard;
import uk.chromis.pos.payment.PaymentInfo;

public final class TicketInfo implements SerializableRead, Externalizable {

    private static final long serialVersionUID = 2765650092387265178L;
    private SimpleDateFormat m_timeformat = new SimpleDateFormat("hh:mm:ss");
    private SimpleDateFormat m_dateformat = new SimpleDateFormat("dd/MM/yyyy");

    private String id;                  //ticket reference id
    private TicketType ticketType;      //ticket type sale or refund
    private int ticketId;            //ticket receipt number
    private java.util.Date receiptDate; //ticket date
    private String money;               //
    private Properties attributes;      //
    private String cashierId;           //
    private String cashier;             //
    private String customerId;            //customer id number
    private String terminal;            //terminal id of the transaction
    private Boolean taxInclusive;       //is the ticket from tax inclusive setup  
    private String eCardNumber;         //
    private Integer earnPoints;         //
    private Integer burnPoints;         //
    private Integer eCardBalance;       //
    private Double currentDebt;         //if customer current debt for the customer
    private Double ticketDiscount;      //Discount applied to the ticket
    private String tlvCode;             //Tvlcode for the qr code
    private String ticketOwner;         //ticket owner populated during sharedticket creation
    private String ticketOwnerName;         //ticket owner populated during sharedticket creation
    private String tableDetails;

    private CustomerDataLogic customerDataLogic = new CustomerDataLogic();
    private UserInfo m_User;
    private List<TicketLineInfo> ticketLines;
    private List<PaymentInfo> payments;
    private CustomerInfo customer;
    // private List<TicketTaxInfo> taxes;

    public TicketInfo() {
        id = UUID.randomUUID().toString();
        ticketType = TicketType.NORMAL;
        ticketId = 0;
        receiptDate = new Date();
        money = null;
        attributes = new Properties();
        cashierId = null;
        cashier = null;
        customerId = null;
        terminal = DbUtils.getTerminalName();            //terminal id of the transaction
        taxInclusive = SystemProperty.TAXINCLUDED;
        eCardNumber = null;
        earnPoints = 0;         //
        burnPoints = 0;
        eCardBalance = 0;
        currentDebt = 0.00;
        ticketDiscount = 0.00;
        tlvCode = null;
        ticketOwner = null;
        ticketOwnerName = null;
        tableDetails = null;
    }

    @Override
    public void writeExternal(ObjectOutput out) throws IOException {
    }

    public TicketType getTicketType() {
        return ticketType;
    }

    public String getHostname() {
        return terminal;
    }

    public String getTicketOwner() {
        return ticketOwner;
    }

    public String getTicketOwnerName() {
        return ticketOwnerName;
    }

    public Boolean isTaxInclusive() {
        return taxInclusive;
    }

    public String getId() {
        return id;
    }

    public String printId() {
        String receiptPrefix = (TerminalInfo.getReceiptPrefix());
        if (ticketId > 0) {
            String tmpTicketId = Integer.toString(ticketId);
            if (SystemProperty.RECEIPTSIZE <= tmpTicketId.length()) {
                if (receiptPrefix != null) {
                    tmpTicketId = receiptPrefix + tmpTicketId;
                }
                return tmpTicketId;
            }
            while (tmpTicketId.length() < SystemProperty.RECEIPTSIZE) {
                tmpTicketId = "0" + tmpTicketId;
            }
            if (receiptPrefix != null) {
                tmpTicketId = receiptPrefix + tmpTicketId;
            }
            return tmpTicketId;
        } else {
            return "";
        }
    }

    public int getTicketId() {
        return ticketId;
    }

    public String printDate() {
        return Formats.TIMESTAMP.formatValue(receiptDate);
    }

    public String printUser() {
        return cashier == null ? "" : cashier;
    }

    public String getTableDetails() {
        return tableDetails == null ? "" : tableDetails;
    }

    public String printTicketOwner() {
        return ticketOwner == null ? "" : ticketOwnerName;
    }

    public List<TicketLineInfo> getLines() {
        return ticketLines;
    }

    public void setLines(List<TicketLineInfo> l) {
        ticketLines = l;
    }

    public List<PaymentInfo> getPayments() {
        return payments;
    }

    public void setPayments(List<PaymentInfo> l) {
        payments = l;
    }

    public void resetPayments() {
        payments = new ArrayList<>();
    }

    public TicketLineInfo getLine(int index) {
        return ticketLines.get(index);
    }

    public String getCustomerType() {
        if (customer == null) {
            return null;
        } else {
            return customer.getCustomerType();
        }
    }

    public double getArticlesCount() {
        double dArticles = 0.0;
        TicketLineInfo oLine;

        for (Iterator<TicketLineInfo> i = ticketLines.iterator(); i.hasNext();) {
            oLine = i.next();
            dArticles += oLine.getMultiply();
        }
        return dArticles;
    }

    public Double getTaxAmountExcluding() {
        HashMap<Double, Double> taxAmounts = new HashMap();
        ticketLines.stream().map((t) -> {
            taxAmounts.putIfAbsent(t.getTaxRate(), 0.00);
            return t;
        }).forEachOrdered((t) -> {
            taxAmounts.put(t.getTaxRate(), taxAmounts.get(t.getTaxRate()) + t.getSubValue());
        });
        Double tax = 0.00;

        Iterator it = taxAmounts.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry pair = (Map.Entry) it.next();
            tax += roundHalfEven((Double) pair.getValue() * (Double) pair.getKey());
            it.remove();
        }
        return tax;
    }

    public Double getTicketTotal() {
        return (isTaxInclusive()) ? getTotalsIncluding() : getTotalsExcluding();
    }

    public Double getTotalsExcluding() {
        return getSubTotalExcluding() + getTaxAmountExcluding();
    }

    public Double getSubTotalIncluding() {
        return getTotalsIncluding() - getTaxAmountIncluding();
    }

    public Double getSubTotalExcluding() {
        Double subTotal = 0.00;
        subTotal = ticketLines.stream().map((t) -> t.getSubValue()).reduce(subTotal, (accumulator, _item) -> accumulator + _item);
        return subTotal;
    }

    public Double getTotalsIncluding() {
        Double retailTotal = 0.00;
        for (TicketLineInfo t : ticketLines) {
            retailTotal = retailTotal + t.getLinePrice();
        }
        return retailTotal;
    }

    public Double getTaxAmountIncluding() {
        HashMap<Double, Double> taxAmounts = new HashMap();
        ticketLines.stream().map((t) -> {
            taxAmounts.putIfAbsent(t.getTaxRate(), 0.00);
            return t;
        }).forEachOrdered((t) -> {
            taxAmounts.put(t.getTaxRate(), taxAmounts.get(t.getTaxRate()) + t.getLinePrice());
        });
        Double tax = 0.00;
        Iterator it = taxAmounts.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry pair = (Map.Entry) it.next();
            tax += ((Double) pair.getValue() - ((Double) pair.getValue() / (1 + (Double) pair.getKey())));
            it.remove();
        }
        return tax;
    }

    private Double roundHalfEven(Double value) {
        BigDecimal bd = new BigDecimal(value).setScale(2, RoundingMode.HALF_EVEN);
        return bd.doubleValue();
    }

    public String printTotal() {
        return Formats.CURRENCY.formatValue((isTaxInclusive()) ? getTotalsIncluding() : getTotalsExcluding());
    }

    public String printTotalTendered() {
        double sum = 0.0;
        for (PaymentInfo p : payments) {
            if (!"debtpaid".equals(p.getName())) {
                sum += p.getPaid();
            }
        }
        return Formats.CURRENCY.formatValue(sum);
    }

    public String printChange() {
        return Formats.CURRENCY.formatValue(getChange());
    }
//
//    public String getCustomerId() {
//        if (m_Customer == null) {
//            return null;
//        } else {
//            return m_Customer.getId();
//        }
//    }
//

    public String getCustomerName() {
        if (customer == null) {
            return null;
        } else {
            return customer.getName();
        }
    }

    public String getCustomerAccount() {
        if (customer == null) {
            return null;
        } else {
            return customer.getAccountNumber();
        }
    }

    public String getCustomerDebt() {
        if (customer == null) {
            return null;
        } else {
            return Formats.CURRENCY.formatValue(currentDebt);
        }
    }

    public Double getCustomerDiscount() {
        if (customer == null) {
            return null;
        } else {
            return customer.getCustomerDiscount();
        }
    }
//
//    public String getCustomerType() {
//        if (m_Customer == null) {
//            return null;
//        } else {
//            return m_Customer.getCustomerType();
//        }
//    }
//

    public String getECardNumber() {
        return (eCardNumber == null) ? "" : eCardNumber;
    }

    public Integer getECardBalance() {
        return eCardBalance;
    }

    public Integer getEarnPoints() {
        return earnPoints;
    }

    public Integer getBurnPoints() {
        return burnPoints;
    }

    public double getChange() {
        double sum = 0.0;
        sum = payments.stream().map(p -> p.getPaid()).reduce(sum, (accumulator, _item) -> accumulator + _item);
        return sum - getTicketTotal();
    }

    @Override
    public void readValues(DataRead dr) throws BasicException {
        id = dr.getString(1);
        ticketType = TicketType.get(dr.getInt(2));
        ticketId = dr.getInt(3);
        receiptDate = dr.getTimestamp(4);
        money = dr.getString(5);
        try {
            byte[] img = dr.getBytes(6);
            if (img != null) {
                attributes.loadFromXML(new ByteArrayInputStream(img));
            }
        } catch (IOException e) {
        }
        cashierId = dr.getString(7);
        cashier = dr.getString(8);
        customerId = dr.getString(9);
        terminal = dr.getString(10);
        taxInclusive = dr.getBoolean(11);
        eCardNumber = dr.getString(12);
        eCardBalance = dr.getInt(13);
        earnPoints = dr.getInt(14);
        burnPoints = dr.getInt(15);
        currentDebt = dr.getDouble(16);
        ticketDiscount = dr.getDouble(17);
        tlvCode = dr.getString(18);
        ticketOwner = dr.getString(19);
        ticketOwnerName = dr.getString(20);
        tableDetails = dr.getString(21);

        payments = new ArrayList<>();
        ticketLines = new ArrayList<>();
        customer = customerDataLogic.getCustomerById(customerId);
    }

    @Override
    public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException {
    }
}
