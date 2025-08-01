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

import java.util.Date;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

public class CustomerTransactionsTable {

    private SimpleStringProperty receiptNumber = new SimpleStringProperty();
    private SimpleStringProperty ticketType = new SimpleStringProperty();
    private SimpleDoubleProperty total = new SimpleDoubleProperty();
    private Date transactionDate;
    private SimpleStringProperty ticketId = new SimpleStringProperty();

    public CustomerTransactionsTable(String receiptNumber, String ticketType, Date transactionDate, Double total, String ticketId) {
        this.receiptNumber = new SimpleStringProperty(receiptNumber);
        this.ticketType = new SimpleStringProperty(ticketType);
        this.transactionDate = transactionDate;
        this.total = new SimpleDoubleProperty(total);
        this.ticketId = new SimpleStringProperty(ticketId);
    }

    public SimpleStringProperty receiptNumberProperty() {
        return receiptNumber;
    }

    public SimpleStringProperty ticketTypeProperty() {
        return ticketType;
    }

    public SimpleDoubleProperty totalProperty() {
        return total;
    }

    public SimpleStringProperty ticketIdProperty() {
        return ticketId;
    }

    public String getReceiptNumber() {
        return receiptNumber.get();
    }

    public String getTicketType() {
        return ticketType.get();
    }

    public Date getTransactionDate() {
        return transactionDate;
    }

    public Double getTotal() {
        return total.get();
    }

    public String getTicketId() {
        return ticketId.get();
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                return new CustomerTransactionsTable(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getTimestamp(3),
                        dr.getDouble(4),
                        dr.getString(5));
            }
        };
    }

}
