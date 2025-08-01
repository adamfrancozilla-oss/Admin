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


package uk.chromis.pos.cards;

import java.text.MessageFormat;
import java.util.Optional;
import java.util.UUID;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.Datas;
import uk.chromis.data.loader.PreparedSentence;
import uk.chromis.data.loader.SentenceFind;
import uk.chromis.data.loader.SerializerReadBasic;
import uk.chromis.data.loader.SerializerReadBoolean;
import uk.chromis.data.loader.SerializerReadInteger;
import uk.chromis.data.loader.SerializerReadString;
import uk.chromis.data.loader.SerializerWriteBasicExt;
import uk.chromis.data.loader.SerializerWriteString;
import uk.chromis.data.loader.Session;
import uk.chromis.data.loader.SessionFactory;
import uk.chromis.data.loader.StaticSentence;
import uk.chromis.custom.controls.ButtonPanel;
import uk.chromis.data.loader.Transaction;
import uk.chromis.pos.forms.LocalResource;

public class CardDataLogic {

    protected static final Session session;
    protected static SentenceFind sLoyaltyPresent;
    protected static SentenceFind sLoyaltyActive;
    protected static SentenceFind sLoyaltyLocked;
    protected static SentenceFind sLoyaltyAvailable;
    protected static SentenceFind sLoyaltyCardRetired;
    protected static SentenceFind sLoyaltyCardBalance;
    protected static SentenceFind sCustomerActive;
    protected static SentenceFind sLoyaltyCustomerID;
    protected static SentenceFind sLoyaltyReplaced;
    protected static SentenceFind sLoyaltyCount;
    protected static SentenceFind sIsCardEnabled;
    protected static SentenceFind sLoyaltyBalanceByCard;
    protected static SentenceFind sGetCardByCustomerID;
    protected static SentenceFind sGetCardIdByCustomerID;
    protected static SentenceFind sIsCardAssignedToAnotherCustomer;
    protected static SentenceFind sCardHasCustomerAssigned;
    protected static SentenceFind sLoyaltyID;
    protected static SentenceFind sCustomerHasCard;
    protected static SentenceFind sCustomerHasLoyaltyCard;
    protected static SentenceFind sCardID;
    protected static SentenceFind sLoyaltyCardLastActivity;
    protected static SentenceFind sCurrentCustomerCard;
    protected static SentenceFind sCardRetired;
    protected static SentenceFind sCurrentLoyaltyCard;

    private static Stage currentStage;
    private static Alert alert;

    static {
        session = SessionFactory.getInstance().getSession();

        //card status's
        sCardRetired = new PreparedSentence(session, "select count(*) from retiredcards where cardnumber = ? ", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);
        sCurrentCustomerCard = new PreparedSentence(session, "select card from customers where id = ? ", SerializerWriteString.INSTANCE, SerializerReadString.INSTANCE);
        sCurrentLoyaltyCard = new PreparedSentence(session, "select loyaltycardnumber from customers where id = ? ", SerializerWriteString.INSTANCE, SerializerReadString.INSTANCE);
        sLoyaltyPresent = new PreparedSentence(session, "select count(*) from loyaltycards where cardnumber = ? ", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);
        sLoyaltyActive = new PreparedSentence(session, "select count(*) from loyaltycards where cardnumber = ? and active = true ", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);
        sLoyaltyLocked = new PreparedSentence(session, "select count(*) from loyaltycards where cardnumber = ? and cardlocked = true and replaced = false and removed = false ", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);
        sLoyaltyReplaced = new PreparedSentence(session, "select count(*) from loyaltycards where cardnumber = ? and replaced = true ", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);
        sLoyaltyAvailable = new PreparedSentence(session, "select count(*) from loyaltycards where cardnumber = ? and active = true and replaced = false and removed = false ", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);
        sLoyaltyCardRetired = new PreparedSentence(session, "select count(*) from loyaltycards where cardnumber = ? and (replaced = true or removed = true) ", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);
        sCustomerActive = new PreparedSentence(session, "select active from customers where id = ? ", SerializerWriteString.INSTANCE, SerializerReadBoolean.INSTANCE);
        sLoyaltyCustomerID = new PreparedSentence(session, "select customerid from loyaltycards where cardnumber = ? ", SerializerWriteString.INSTANCE, SerializerReadString.INSTANCE);
        sIsCardEnabled = new PreparedSentence(session, "select loyaltyenabled from customers where id = ? ", SerializerWriteString.INSTANCE, SerializerReadBoolean.INSTANCE);

        //card balances        
        sLoyaltyCardBalance = new PreparedSentence(session, "select currentpoints from loyaltycards where id = ? ", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);
        sLoyaltyBalanceByCard = new PreparedSentence(session, "select cardbalance from loyaltytrans where cardnumber = (select id from loyaltycards where cardnumber = ?) order by id desc limit 1", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);

        sLoyaltyCount = new PreparedSentence(session, "select count(*) from loyaltycards ", null, SerializerReadInteger.INSTANCE);

        sGetCardByCustomerID = new StaticSentence(session, "select loyaltycardnumber from customers where id = ? ", SerializerWriteString.INSTANCE, SerializerReadString.INSTANCE);
        sGetCardIdByCustomerID = new StaticSentence(session, "select loyaltycardid from customers where id = ? ", SerializerWriteString.INSTANCE, SerializerReadString.INSTANCE);
        sIsCardAssignedToAnotherCustomer = new PreparedSentence(session, "select count(*) from loyaltycards where cardnumber = ? and customerid is not null", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);
        sCardHasCustomerAssigned = new PreparedSentence(session, "select count(*) from loyaltycards where cardnumber = ? and active = true and customerid is null", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);
        sLoyaltyID = new PreparedSentence(session, "select id from loyaltycards where cardnumber = ? ", SerializerWriteString.INSTANCE, SerializerReadString.INSTANCE);
        sCustomerHasCard = new PreparedSentence(session, "select count(*) from loyaltycards where customerid = ? ", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);
        sCustomerHasLoyaltyCard = new PreparedSentence(session, "select count(*) from customers where card = ? and loyaltyenabled = true ", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);
        sCardID = new PreparedSentence(session, "select cardnumber from loyaltycards where id = ?", SerializerWriteString.INSTANCE, SerializerReadString.INSTANCE);

        sLoyaltyCardLastActivity = new StaticSentence(session, "select id, cardbalance, activity, activitypoints, activitydate from loyaltytrans where cardnumber = ? order by id desc limit 1 ",
                SerializerWriteString.INSTANCE,
                new SerializerReadBasic(new Datas[]{
            Datas.STRING,
            Datas.INT,
            Datas.STRING,
            Datas.INT,
            Datas.TIMESTAMP}));

//      m_loyaltyCardTransBalance = new PreparedSentence(session, "select cardbalance from loyaltytrans where cardnumber = ? order by id desc limit 1", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);        
    }

    public CardDataLogic() {
    }

    public static void setStage(ButtonPanel buttons) {
        currentStage = (Stage) buttons.getScene().getWindow();
    }

    public static boolean addAccountLoyaltyCard(String cardNumber, String customerID, String customerName, Boolean active, String siteGuid) throws BasicException {
        String cardID = UUID.randomUUID().toString();
        Object values[] = new Object[]{cardID, cardNumber, customerID, siteGuid};
        if (!isCardPresent(cardNumber)) {
            try {
                createNewCard(new Object[]{cardID, cardNumber, customerID, customerName, active, siteGuid});
                new PreparedSentence(session, "update customers set loyaltycardid = ?, loyaltycardnumber = ? where id = ? and siteguid = ? ",
                        new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING, Datas.STRING, Datas.STRING}, new int[]{0, 1, 2, 3})).exec(values);
                return true;
            } catch (BasicException e) {
                return false;
            }
        }
        return true;
    }

    public static boolean cardHasCustomerAssigned(String cardNumber) {
        try {
            Integer i = (Integer) sCardHasCustomerAssigned.find(cardNumber);
            return (i > 0);
        } catch (BasicException ex) {
            return false;
        }
    }

    public static boolean cardReplaced(String cardNumber) {
        try {
            Integer i = (Integer) sLoyaltyReplaced.find(cardNumber);
            return (i > 0);
        } catch (BasicException ex) {
            return false;
        }
    }

    public static boolean customerHasCardAssigned(String customerId) {
        try {
            Integer i = (Integer) sCustomerHasCard.find(customerId);
            return (i > 0);
        } catch (BasicException ex) {
            return false;
        }
    }

    public static boolean customerHasLoyaltyCard(String cardNumber) {
        try {
            Integer i = (Integer) sCustomerHasLoyaltyCard.find(cardNumber);
            return (i > 0);
        } catch (BasicException ex) {
            return false;
        }
    }

    public static boolean isCardActive(String cardNumber) {
        try {
            Integer i = (Integer) sLoyaltyActive.find(cardNumber);
            return (i > 0);
        } catch (BasicException ex) {
            return false;
        }
    }

    public static boolean isCardAssignedToAnotherCustomer(String cardNumber) {
        try {
            Integer i = (Integer) sIsCardAssignedToAnotherCustomer.find(cardNumber);
            return (i > 0);
        } catch (BasicException ex) {
            return false;
        }
    }

    public static boolean isCardAvailable(String cardNumber) {
        try {
            Integer i = (Integer) sLoyaltyAvailable.find(cardNumber);
            return (i > 0);
        } catch (BasicException ex) {
            return false;
        }
    }

    public static boolean isCardEnabled(String customerID) {
        try {
            return (boolean) sIsCardEnabled.find(customerID);
        } catch (BasicException ex) {
            return false;
        }
    }

    public static boolean isCardLocked(String cardNumber) {
        try {
            Integer i = (Integer) sLoyaltyLocked.find(cardNumber);
            return (i > 0);
        } catch (BasicException ex) {
            return false;
        }
    }

    public static boolean isCardPresent(String cardNumber) {
        try {
            Integer i = (Integer) sLoyaltyPresent.find(cardNumber);
            return (i > 0);
        } catch (BasicException ex) {
            return false;
        }
    }

    public static boolean isCardRetired(String cardNumber) {
        try {
            Integer i = (Integer) sCardRetired.find(cardNumber);
            return (i > 0);
        } catch (BasicException ex) {
            return false;
        }
    }

    public static boolean isCustomerActive(String customerID) {
        try {
            return (boolean) sCustomerActive.find(customerID);
        } catch (BasicException ex) {
            return false;
        }
    }

    public static void retireCard(String cardNumber) throws BasicException {
        if (cardNumber.isBlank()) {
            return;
        }
        new PreparedSentence(session, "insert into retiredcards (cardnumber) values (?) ", SerializerWriteString.INSTANCE).exec(cardNumber);
    }

    public static String getCurrentCustomerCard(String customerID) {
        try {
            return ((String) sCurrentCustomerCard.find(customerID) == null) ? ""
                    : (String) sCurrentCustomerCard.find(customerID);
        } catch (BasicException ex) {
            return "";
        }
    }

    public static String getCurrentLoyaltyCard(String customerID) {
        try {
            return (String) sCurrentLoyaltyCard.find(customerID);
        } catch (BasicException ex) {
            return "";
        }
    }

    public static Integer getCardPoints(String cardNumber) {
        Object[] values = new Object[]{cardNumber};
        try {
            return (Integer) sLoyaltyCardBalance.find(cardNumber);
        } catch (BasicException ex) {
            return 0;
        }
    }

    public Integer getCardBalance(String cardID) {
        try {
            Integer i = (Integer) sLoyaltyCardBalance.find(cardID);
            return (i > 0) ? i : 0;
        } catch (BasicException ex) {
            return 0;
        }
    }

    public static Integer getBalanceByCardNumber(String cardNumber) {
        try {
            Integer i = (Integer) sLoyaltyBalanceByCard.find(cardNumber);
            return (i == null || i < 1) ? 0 : i;
        } catch (BasicException ex) {

        }
        return 0;
    }

    public static int getLoyaltyCount() {
        try {
            Integer i = (Integer) sLoyaltyCount.find();
            return i;
        } catch (BasicException ex) {
            return 0;
        }

    }

    public static String getCardByCustomerId(String customerID) {
        if (customerID.length() != 0) {
            try {
                return (String) sGetCardByCustomerID.find(customerID);
            } catch (BasicException ex) {
                return "";
            }
        }
        return "";
    }

    public static String getCardIdByCustomerId(String customerID) {
        if (customerID.length() != 0) {
            try {
                return (String) sGetCardIdByCustomerID.find(customerID);
            } catch (BasicException ex) {
                return "";
            }
        }
        return "";
    }

    public static String getCardID(String cardNumber) {
        if (cardNumber.length() != 0) {
            try {
                return (String) sLoyaltyID.find(cardNumber);
            } catch (BasicException ex) {
                return null;
            }
        }
        return null;
    }

    public static String getLoyaltyCustomerID(String cardNumber) {
        try {
            return (String) sLoyaltyCustomerID.find(cardNumber);
        } catch (BasicException ex) {
            return null;
        }
    }

    public static String getCardNumber(String cardID) {
        if (cardID.length() != 0) {
            try {
                return (String) sCardID.find(cardID);
            } catch (BasicException ex) {
                return null;
            }
        }
        return null;
    }

    //create a new loyalty card  record transaction - tested 21-03-2021
    public static void createNewCard(Object[] params) throws BasicException {
        Object[] values = (Object[]) params;
        new PreparedSentence(session, "insert into loyaltycards (id, cardnumber, customerid, active, cardlocked, siteguid) values(?, ?, ?, ?, ?, ? )",
                new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING, Datas.STRING, Datas.BOOLEAN, Datas.BOOLEAN, Datas.STRING},
                new int[]{0, 1, 2, 3, 4, 5})).exec((String) values[0], (String) values[1], (String) values[2], (Boolean) values[4], !(Boolean) values[4], (String) values[5]);

        new PreparedSentence(session, "update customers set loyaltycardid = ?, loyaltycardnumber = ?  where id = ? ",
                new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING, Datas.STRING}, new int[]{0, 1, 2})).exec((String) values[0], (String) values[1], (String) values[2]);

        addTransaction((String) values[1], (String) values[2],
                ((Boolean) values[4]) ? (String) values[1] + " : New card created, activated and assigned to customer : " + (String) values[3] + "'."
                        : (String) values[1] + " : New card created and assigned to customer : '" + (String) values[3] + "'.");

    }

    public static void addCustomerIDToLoyaltyCard(String cardNumber, String customerId, String customerName, Boolean active, String siteGuid) throws BasicException {
        if (isCardPresent(cardNumber)) {
            addCustomerIDtoLoyaltyCard(cardNumber, customerId);
            addTransaction(cardNumber, customerId, cardNumber + " : Card has been assigned to a customer  '" + customerName + "'", 0, getBalanceByCardNumber(cardNumber));
        } else {
            createNewCard(new Object[]{UUID.randomUUID().toString(), cardNumber, customerId, customerName, active, siteGuid});
            addCustomerIDtoLoyaltyCard(cardNumber, customerId);
            alert = createAlert(Alert.AlertType.WARNING, "alert.customersLoyaltyHeaderActivatedFailed",
                    (active) ? "alert.customersLoyaltyContextActivateFailed" : "alert.customersLoyaltyContextCreateFailed", cardNumber);
            alert.showAndWait();
        }
    }

    private static void addCustomerIDtoLoyaltyCard(String cardNumber, String customerId) throws BasicException {
        Object[] values = new Object[]{customerId, cardNumber};
        new PreparedSentence(session, "update loyaltycards "
                + "set customerid = ? "
                + "where cardnumber = ? ",
                new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING}, new int[]{0, 1})).exec(values);
        new PreparedSentence(session, "update customers set loyaltycardid = (select id from loyaltycards where cardnumber = ?) where id = ? ",
                new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING}, new int[]{1, 0})).exec(values);
    }

    public final void activateCard(String cardNumber) throws BasicException {
        new PreparedSentence(session, "update loyaltycards set active = true where cardnumber = ? ", SerializerWriteString.INSTANCE).exec(cardNumber);
    }

    public static void deactivateAndLockCard(String cardNumber, String customerId, String reason) throws BasicException {
        new PreparedSentence(session, "update loyaltycards "
                + "set cardlocked = true, active = false "
                + "where cardnumber = ? ",
                SerializerWriteString.INSTANCE).exec(cardNumber);

        addTransaction(cardNumber, customerId, cardNumber + " : Card deactivated and Locked. " + reason, 0, getBalanceByCardNumber(cardNumber));
    }

    public static void reactivateAndUnlockCard(String cardNumber, String customerId, String reason) throws BasicException {
        Object[] values = new Object[]{cardNumber};
        new PreparedSentence(session, "update loyaltycards "
                + "set cardlocked = false, active = true "
                + "where cardnumber = ? ",
                SerializerWriteString.INSTANCE).exec(cardNumber);

        addTransaction(cardNumber, customerId, cardNumber + " : Card reactivated and unlocked. " + reason, 0, getBalanceByCardNumber(cardNumber));
    }

    public static void replaceCard(String oldCardNumber, String newCardNumber, String customerId, String customerName, Boolean active, Boolean loyaltyEnabled, String siteGuid) throws BasicException {
        //card numbers are the same
        if (oldCardNumber.equals(newCardNumber)) {
            return;
        }
        if (oldCardNumber.isEmpty() & loyaltyEnabled) {
            createNewCard(new Object[]{UUID.randomUUID().toString(), newCardNumber, customerId, customerName, active, siteGuid});
            return;
        } else if (oldCardNumber.isEmpty() & !loyaltyEnabled) {
            return;
        }

        Integer cardBalance = getBalanceByCardNumber(oldCardNumber);
        if (newCardNumber.isEmpty()) {

            //remove the card from customer account
            //    Object values[] = new Object[]{oldCardNumber, newCardNumber, customerId};
            new PreparedSentence(session, "update customers set loyaltycardnumber = null, loyaltycardid = null, loyaltyenabled = false where id = ? ",
                    SerializerWriteString.INSTANCE).exec(customerId);

            new PreparedSentence(session, "update loyaltycards set cardlocked = true, removed = true, active = false where cardnumber = ? ",
                    SerializerWriteString.INSTANCE).exec(oldCardNumber);

            retireCard(oldCardNumber);
            addTransaction(oldCardNumber, customerId, oldCardNumber + " : Card removed from customer account : '" + customerName + "'", 0);
            addTransaction(oldCardNumber, customerId, oldCardNumber + " : " + cardBalance + " Points removed from removed card", 0);

        } else {
            Object values[] = new Object[]{oldCardNumber, newCardNumber, customerId};
            createNewCard(new Object[]{UUID.randomUUID().toString(), newCardNumber, customerId, customerName, active, siteGuid});

            //retire the old card
            new PreparedSentence(session, "update customers set taxid = ?  where customertype = 'loyalty' and id = ? ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING, Datas.STRING}, new int[]{1, 2})).exec(values);

            new PreparedSentence(session, "update loyaltycards set replaced = true, cardlocked = true, active = false where cardnumber = ? ",
                    SerializerWriteString.INSTANCE).exec(oldCardNumber);

            new PreparedSentence(session, "update loyaltycards set oldcardnumber = ? where cardnumber = ? ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING}, new int[]{0, 1})).exec(values);

            retireCard(oldCardNumber);
            addTransaction(oldCardNumber, customerId, oldCardNumber + " : Card replaced, with new card : " + newCardNumber);
            addTransaction(oldCardNumber, customerId, oldCardNumber + " : " + cardBalance + " Points removed from old card  ", -cardBalance, 0);
            addTransaction(newCardNumber, customerId, newCardNumber + " : " + cardBalance + " Points transfered to new card  ", cardBalance);

        }

    }

    private static void showMessage(String cardNumber, Boolean active) {
        alert = createAlert(Alert.AlertType.WARNING,
                (active) ? "alert.customersLoyaltyReActivated" : "alert.customersLoyaltyDeActivated",
                (active) ? "alert.customersLoyaltyContextReActivate" : "alert.customersLoyaltyContextDeActivated", cardNumber);
        alert.showAndWait();
    }

    private static int showAlert(String headerText, String contextText, String value) {
        alert = createAlert(Alert.AlertType.WARNING, headerText, contextText, value);
        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.get() == ButtonType.YES) {
            return 5;
        } else {
            return 6;
        }
    }

    private static int showAlertHeaderValue(String headerText, String value, String contextText) {
        alert = createAlertHeaderValue(Alert.AlertType.WARNING, headerText, value, contextText);
        alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.get() == ButtonType.YES) {
            return 5;
        } else {
            return 6;
        }
    }

    public static void addTransaction(String cardNumber, String customerId, String activity) throws BasicException {
        addLoyaltyTransaction(new Object[]{
            getCardID(cardNumber),
            customerId,
            activity,
            0,
            0,
            null,
            null
        });
    }

    public static void addTransaction(String cardNumber, String customerId, String activity, Integer activityPoints) throws BasicException {
        addLoyaltyTransaction(new Object[]{
            getCardID(cardNumber),
            customerId,
            activity,
            activityPoints,
            activityPoints,
            null,
            null
        });
    }

    public static void addTransaction(String cardNumber, String customerId, String activity, Integer activityPoints, Integer cardBalance) throws BasicException {
        addLoyaltyTransaction(new Object[]{
            getCardID(cardNumber),
            customerId,
            activity,
            activityPoints,
            cardBalance,
            null,
            null
        });
    }

    public static void addLoyaltyTransaction(Object[] values) throws BasicException {
        new PreparedSentence(session, "insert into loyaltytrans (cardnumber, customerid, activity, activitypoints, cardbalance, ticketid, ticketdetails) values(?, ?, ?, ?, ?, ?, ?) ",
                new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING, Datas.STRING, Datas.INT, Datas.INT, Datas.STRING, Datas.SERIALIZABLE},
                new int[]{0, 1, 2, 3, 4, 5, 6})).exec(values);

        new PreparedSentence(session, "update loyaltycards set currentpoints = ? where id = ? ",
                new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.INT, Datas.INT, Datas.INT, Datas.INT},
                new int[]{4, 0})).exec(values);
    }

    public static final void updateLoyalty(Object params, Boolean prevLoyaltyEnabledState, Boolean prevActiveState) throws BasicException {
        Transaction t;
        t = new Transaction(session) {
            @Override
            public Object transact() throws BasicException {
                Object[] values = (Object[]) params;

                String newCardNumber;
                String loyaltyCard;

                String oldLoyaltyCard = getCurrentLoyaltyCard(values[0].toString());
                String oldCustomerCard = getCurrentCustomerCard(values[0].toString());
                String customerId = (String) values[0];
                String customerName = (String) values[2];

                Boolean loyaltyEnabled = (Boolean) values[25];
                Boolean active = (Boolean) values[17];

                int activeChanged = (Boolean.compare(prevActiveState, (Boolean) values[17]) == 0) ? 0 : 1;
                int enabledChanged = (Boolean.compare(loyaltyEnabled, prevLoyaltyEnabledState) == 0) ? 0 : 2;
                int loyaltyCardChanged = (oldLoyaltyCard.equalsIgnoreCase((String) values[24])) ? 0 : 4;
                int cardChanged = (oldCustomerCard.equalsIgnoreCase((String) values[4])) ? 0 : 4;

                try {
                    new PreparedSentence(session, "update customers set "
                            + " customertype = ? , name  = ? , taxid  = ? , card  = ? , maxdebt  = ? , address  = ? , address2  = ? , postal  = ? ,"
                            + " city  = ? , firstname  = ? , lastname  = ? , email  = ? , phone  = ? , phone2  = ? , fax  = ? , notes  = ? , active  = ? ,"
                            + " curdate  = ? , curdebt  = ? , image  = ? , discount  = ? , dob  = ? , loyaltycardId  = ? , loyaltycardnumber  = ? ,"
                            + " loyaltyenabled  = ? , marketable  = ? "
                            + " where id = ? and siteguid = ? ",
                            new SerializerWriteBasicExt(new Datas[]{
                        Datas.STRING, Datas.STRING, Datas.STRING, Datas.STRING, Datas.STRING, Datas.DOUBLE, Datas.STRING, Datas.STRING, Datas.STRING,
                        Datas.STRING, Datas.STRING, Datas.STRING, Datas.STRING, Datas.STRING, Datas.STRING, Datas.STRING, Datas.STRING, Datas.BOOLEAN,
                        Datas.TIMESTAMP, Datas.DOUBLE, Datas.IMAGE, Datas.DOUBLE, Datas.TIMESTAMP, Datas.STRING, Datas.STRING, Datas.BOOLEAN,
                        Datas.BOOLEAN, Datas.STRING},
                            new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 0, 27})).exec(params);

                    //what type of customer are we working with
                    switch (values[1].toString()) {
                        case "loyalty":
                            loyaltyCard = (String) values[3];
                            newCardNumber = (String) values[24];

                            switch (activeChanged + loyaltyCardChanged) {
                                case 0: //No change to loyalty
                                    break;
                                case 1: //loyalty active status changed
                                    if (active) {
                                        reactivateAndUnlockCard(loyaltyCard, customerId, "Status change in Customer panel for '" + customerName + "'");
                                    } else {
                                        deactivateAndLockCard(loyaltyCard, customerId, "Status change in Customer panel for '" + customerName + "'");
                                    }
                                    break;
                                case 4:
                                case 5:
                                    replaceCard(loyaltyCard, newCardNumber, (String) values[0], (String) values[2], active, loyaltyEnabled, (String) values[27]);
                                    break;
                            }
                            break;
                        case "account":
                            loyaltyCard = (String) values[24];
                            newCardNumber = (String) values[4];
                            switch (activeChanged + enabledChanged + cardChanged) {
                                case 0:
                                    break;
                                case 1:
                                    //Account active changed only
                                    break;
                                case 2:
                                    //Loyaly status chnaged only
                                    if (loyaltyCard.isEmpty()) {
                                        createNewCard(new Object[]{UUID.randomUUID().toString(), newCardNumber, (String) values[0], (String) values[2], active, (String) values[27]});
                                    } else if (loyaltyEnabled) {
                                        reactivateAndUnlockCard(loyaltyCard, customerId, "Status change in Customer panel for '" + customerName + "'");
                                    } else {
                                        deactivateAndLockCard(loyaltyCard, customerId, "Status change in Customer panel for '" + customerName + "'");
                                    }
                                    break;
                                case 3:
                                    //Active and Loyalty enabled changed
                                    if (!loyaltyCard.isEmpty()) {
                                        if (active) {
                                            if (loyaltyEnabled) {
                                                reactivateAndUnlockCard(loyaltyCard, customerId, "Status change in Customer panel for '" + customerName + "'");
                                            }
                                        } else {
                                            if (!loyaltyEnabled) {
                                                deactivateAndLockCard(loyaltyCard, customerId, "Status change in Customer panel for '" + customerName + "'");
                                            }
                                        }
                                    }
                                    break;
                                case 4:
                                case 5:
                                    replaceCard(loyaltyCard, newCardNumber, (String) values[0], (String) values[2], active, loyaltyEnabled, (String) values[27]);
                                    break;
                                case 6:
                                case 7:
                                    // All 3 parameters changed active, loyalty emabled & card number
                                    replaceCard(loyaltyCard, newCardNumber, (String) values[0], (String) values[2], active, loyaltyEnabled, (String) values[27]);
                                    Object update[] = new Object[]{loyaltyEnabled, !loyaltyEnabled, newCardNumber};
                                    new PreparedSentence(session, "update loyaltycards set active = ?, cardlocked = ? where cardnumber = ? ",
                                            new SerializerWriteBasicExt(new Datas[]{Datas.BOOLEAN, Datas.BOOLEAN, Datas.STRING},
                                            new int[]{0, 1, 2})).exec(update);
                                    break;
                            }
                    }
                } catch (Exception e) {
                    Dialogs.showDialog(400, 200, Dialogs.ERROR, LocalResource.getString("dialog.saveFailed") + "\n\n" + e.getMessage(), currentStage, true);
                    throw e;
                }
                return null;
            }
        };
        t.execute();

    }

    public final Object[] getLastCardActivity(String id) throws BasicException {
        return (Object[]) sLoyaltyCardLastActivity.find(id);
    }

    private static Alert createAlert(Alert.AlertType type, String headerText, String contextText) {
        Alert alert = new Alert(type);
        alert.setTitle(null);
        alert.setHeaderText(LocalResource.getString(headerText));
        alert.setContentText(LocalResource.getString(contextText) + "\n\n");
        alert.setX(currentStage.getX() + (currentStage.getWidth() / 2) - 120);
        alert.setY(currentStage.getY() + (currentStage.getHeight() / 2) - 200);
        alert.initStyle(StageStyle.UNDECORATED);
        alert.initModality(Modality.APPLICATION_MODAL);
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(LocalResource.cssResource);
        dialogPane.getStyleClass().add("myDialog");
        return alert;
    }

    private static Alert createAlert(Alert.AlertType type, String headerText, String contextText, String value) {
        Alert alert = new Alert(type);
        alert.setTitle(null);
        alert.setHeaderText(LocalResource.getString(headerText));
        alert.setContentText(MessageFormat.format(LocalResource.getString(contextText) + "\n\n", value));
        alert.setX(currentStage.getX() + (currentStage.getWidth() / 2) - 120);
        alert.setY(currentStage.getY() + (currentStage.getHeight() / 2) - 200);
        alert.initStyle(StageStyle.UNDECORATED);
        alert.initModality(Modality.APPLICATION_MODAL);
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(LocalResource.cssResource);
        dialogPane.getStyleClass().add("myDialog");
        return alert;
    }

    private static Alert createAlertHeaderValue(Alert.AlertType type, String headerText, String value, String contextText) {
        Alert alert = new Alert(type);
        alert.setTitle(null);
        alert.setHeaderText(MessageFormat.format(LocalResource.getString(headerText), value));
        alert.setContentText(LocalResource.getString(contextText) + "\n\n");
        alert.setX(currentStage.getX() + (currentStage.getWidth() / 2) - 120);
        alert.setY(currentStage.getY() + (currentStage.getHeight() / 2) - 200);
        alert.initStyle(StageStyle.UNDECORATED);
        alert.initModality(Modality.APPLICATION_MODAL);
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.getStylesheets().add(LocalResource.cssResource);
        dialogPane.getStyleClass().add("myDialog");
        return alert;
    }

    public static final void template(Object[] params) throws BasicException {
        Transaction t;
        t = new Transaction(session) {
            @Override
            public Object transact() throws BasicException {

                return null;
            }
        };
        t.execute();
    }

}
