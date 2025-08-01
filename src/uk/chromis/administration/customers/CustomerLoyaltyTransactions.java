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
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

public class CustomerLoyaltyTransactions {

    private Date activityDate;
    private SimpleStringProperty activity = new SimpleStringProperty();
    private SimpleIntegerProperty activityPoints = new SimpleIntegerProperty();
    private SimpleIntegerProperty cardBalance = new SimpleIntegerProperty();
    private SimpleStringProperty ticketId = new SimpleStringProperty();
    private SimpleStringProperty receiptNumber = new SimpleStringProperty();

    public CustomerLoyaltyTransactions(Date activityDate, String activity, Integer activityPoints, Integer cardBalance, String ticketId, String receiptNumber) {
        this.activityDate = activityDate;
        this.activity = new SimpleStringProperty(activity);
        this.activityPoints = new SimpleIntegerProperty(activityPoints);
        this.cardBalance = new SimpleIntegerProperty(cardBalance);
        this.ticketId = new SimpleStringProperty(ticketId);
        this.receiptNumber = new SimpleStringProperty(receiptNumber);
    }

    public Date getactivityDate() {
        return activityDate;
    }

    public SimpleStringProperty activityProperty() {
        return activity;
    }

    public String getActivity() {
        return activity.get();
    }

    public SimpleIntegerProperty activityPointsProperty() {
        return activityPoints;
    }

    public Integer getActivityPoints() {
        return activityPoints.getValue();
    }

    public SimpleIntegerProperty cardBalanceProperty() {
        return cardBalance;
    }

    public Integer getCardBalance() {
        return cardBalance.getValue();
    }

    public SimpleStringProperty ticketIdProperty() {
        return ticketId;
    }

    public SimpleStringProperty receiptNumberProperty() {
        return receiptNumber;
    }

    public String getReceiptNumber() {
        return receiptNumber.get();
    }

    public String getTicketId() {
        return ticketId.get();
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                return new CustomerLoyaltyTransactions(
                        dr.getTimestamp(1),
                        dr.getString(2),
                        dr.getInt(3),
                        dr.getInt(4),
                        dr.getString(5),
                        dr.getString(6));
            }
        };
    }

}
