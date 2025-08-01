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

import java.sql.Timestamp;
import static java.util.Arrays.asList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.*;
import uk.chromis.data.model.Row;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.scene.control.Alert;
import javafx.scene.control.DialogPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import uk.chromis.administration.KeyedData;
import uk.chromis.data.model.Field;
import uk.chromis.format.Formats;
import uk.chromis.custom.controls.ButtonPanel;
import uk.chromis.globals.SystemProperty;
import uk.chromis.pos.forms.LocalResource;
import uk.chromis.pos.cards.CardDataLogic;
import uk.chromis.pos.payment.PaymentInfoTicket;
import uk.chromis.pos.ticket.TicketInfo;
import uk.chromis.pos.ticket.TicketLineInfo;
import javafx.collections.ObservableList;

public class CustomerDataLogic {

    protected Session session;
    protected Row customerRow;
    private SentenceFind m_CustomerPresent;
    private String fieldList;

    protected StaticSentence customerFieldChecks;
    protected StaticSentence customerLoyaltyFieldChecks;
    protected StaticSentence checkCardNumber;

    private static final String EMAIL_PATTERN = "^[_A-Za-z0-9-]+(\\.[_A-Za-z0-9-]+)*@[A-Za-z0-9]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";
    private Pattern pattern;
    private Matcher matcher;

    private Stage currentStage;
    private static Alert alert;

    public CustomerDataLogic() {
        pattern = Pattern.compile(EMAIL_PATTERN);

        session = SessionFactory.getInstance().getSession();

        m_CustomerPresent = new PreparedSentence(session, "select count(*) from customers where customertype = 'account' and card = ? ", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);

        customerRow = new Row(
                new Field("id", Datas.STRING, Formats.STRING),
                new Field("name", Datas.STRING, Formats.STRING),
                new Field("customertype", Datas.STRING, Formats.STRING),
                new Field("taxid", Datas.STRING, Formats.STRING),
                new Field("card", Datas.STRING, Formats.STRING),
                new Field("maxdebt", Datas.DOUBLE, Formats.DOUBLE),
                new Field("address", Datas.STRING, Formats.STRING),
                new Field("address2", Datas.STRING, Formats.STRING),
                new Field("postal", Datas.STRING, Formats.STRING),
                new Field("city", Datas.STRING, Formats.STRING),
                new Field("firstname", Datas.STRING, Formats.STRING),
                new Field("lastname", Datas.STRING, Formats.STRING),
                new Field("email", Datas.STRING, Formats.STRING),
                new Field("phone", Datas.STRING, Formats.STRING),
                new Field("phone2", Datas.STRING, Formats.STRING),
                new Field("fax", Datas.STRING, Formats.STRING),
                new Field("notes", Datas.STRING, Formats.STRING),
                new Field("active", Datas.BOOLEAN, Formats.BOOLEAN),
                new Field("curdate", Datas.TIMESTAMP, Formats.TIMESTAMP),
                new Field("curdebt", Datas.DOUBLE, Formats.DOUBLE),
                new Field("image", Datas.IMAGE, Formats.NULL),
                new Field("discount", Datas.DOUBLE, Formats.DOUBLE),
                new Field("dob", Datas.TIMESTAMP, Formats.TIMESTAMP),
                new Field("loyaltycardid", Datas.STRING, Formats.STRING),
                new Field("loyaltycardnumber", Datas.STRING, Formats.STRING),
                new Field("loyaltyenabled", Datas.BOOLEAN, Formats.BOOLEAN),
                new Field("marketable", Datas.BOOLEAN, Formats.BOOLEAN),
                new Field("taxexempt", Datas.BOOLEAN, Formats.BOOLEAN),
                new Field("reviewdate", Datas.TIMESTAMP, Formats.TIMESTAMP),
                new Field("siteguid", Datas.STRING, Formats.STRING));

        customerFieldChecks = new StaticSentence(SessionFactory.getInstance().getSession(), "select "
                + " 'name', CAST(count(*) as CHAR(5)) "
                + " from customers "
                + " where name = ? "
                + " and id <> ? "
                + " union "
                + " select "
                + " 'name', CAST(count(*) as CHAR(5)) "
                + " from customers "
                + " where taxid = ? "
                + " and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING}), KeyedData.getSerializerRead());

        customerLoyaltyFieldChecks = new StaticSentence(SessionFactory.getInstance().getSession(), "select "
                + " 'name', CAST(count(*) as CHAR(5)) "
                + " from customers "
                + " where name = ? "
                + " and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING}), KeyedData.getSerializerRead());

        checkCardNumber = new StaticSentence(session,
                "select sum(total) from ("
                + " select count(*) as total"
                + " from people where card = ? and siteguid = ?"
                + " union all"
                + " select count(*)  as total"
                + " from giftcards where cardnumber = ? and siteguid = ?"
                + " union  all"
                + " select count(*)  as total"
                + " from customers where card = ? and siteguid = ?"
                + " union all"
                + " select count(*) as total"
                + " from customers where loyaltycardnumber = ? and siteguid = ?"
                + " ) as checks",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING}), SerializerReadInteger.INSTANCE);

    }

    public void setStage(ButtonPanel buttons) {
        currentStage = (Stage) buttons.getScene().getWindow();
        CardDataLogic.setStage(buttons);
    }

    private LinkedHashSet getCustomerTableInsert() {
        return new LinkedHashSet<>(asList("id", "customertype", "name", "taxid", "card", "maxdebt", "address", "address2", "postal", "city", "firstname", "lastname", "email", "phone",
                "phone2", "fax", "notes", "active", "curdate", "curdebt", "image", "discount", "dob", "loyaltycardId", "loyaltycardnumber",
                "loyaltyenabled", "marketable", "taxexempt", "reviewdate", "siteguid"
        ));
    }

    private LinkedHashSet getCustomerTableUpdate() {
        return new LinkedHashSet<>(asList("customertype ", "name ", "taxid ", "card ", "maxdebt ", "address ", "address2 ", "postal ", "city ", "firstname ", "lastname ", "email ", "phone ",
                "phone2 ", "fax ", "notes ", "active ", "curdate ", "curdebt ", "image ", "discount ", "dob ", "loyaltycardId ", "loyaltycardnumber ",
                "loyaltyenabled ", "marketable ", "taxexempt", "reviewdate"
        ));
    }

    public ObservableList<CustomerInfoTable> getCustomersForTableView(String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " id,"
                    + " name,"
                    + " taxid,"
                    + " taxexempt,"
                    + " reviewDate,"
                    + " active,"
                    + " marketable,"
                    + " email,"
                    + " loyaltyenabled,"
                    + " customertype = 'account', "
                    + " concat_ws(' ', id,  name, card, taxid ,  address, address2, "
                    + " postal,  city,  region, country,firstname, lastname, "
                    + " phone, phone2, fax, loyaltycardnumber)  as seatchStr "
                    + " from customers "
                    + " where siteguid = ? "
                    + " order by name ",
                    SerializerWriteString.INSTANCE,
                    CustomerInfoTable.getSerializerRead()).observablelist(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get customers list Error");
        }
        return null;
    }

    public ObservableList<CustomerInfoTable> getCustomersByValueSearch(String searchStr, String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " id,"
                    + " name,"
                    + " taxid,"
                    + " taxexempt,"
                    + " reviewDate,"
                    + " active,"
                    + " marketable,"
                    + " email,"
                    + " loyaltyenabled,"
                    + " customertype = 'account', "
                    + " concat_ws(' ', id,  name, card, taxid ,  address, address2, "
                    + " postal,  city,  region, country,firstname, lastname, "
                    + " phone, phone2, fax, loyaltycardnumber)  as seatchStr "
                    + " from customers "
                    + " where "
                    + searchStr
                    + " and siteguid = ? "
                    + " order by name ",
                    SerializerWriteString.INSTANCE,
                    CustomerInfoTable.getSerializerRead()).observablelist(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get customers list Error");
        }
        return null;
    }

    public ObservableList<CustomerTransactionsTable> getCustomersTransactionList(String id, Timestamp fromDate) {
        try {
            return new PreparedSentence(session,
                    " select"
                    + " t.ticketid,"
                    + " CASE WHEN t.tickettype = 0 THEN 'Sale'"
                    + " WHEN t.tickettype = 1 THEN 'Refund'"
                    + " WHEN t.tickettype = 2 THEN 'Debt Payment'"
                    + " WHEN t.tickettype = 4 THEN 'No Sale'"
                    + " WHEN t.tickettype = 4 THEN 'Invoice'"
                    + " END as type,"
                    + " r.datenew,"
                    + " p.total as total, "
                    + " t.id"
                    + " from tickets as t join customers as c on c.id = t.customer"
                    + " join receipts as r on r.id = t.id"
                    + " join payments as p on p.receipt = r.id"
                    + " where ((p.total > 0 and t.tickettype <> 1 ) or t.tickettype = 1)"
                    + " and c.id = ? "
                    + " and r.datenew >= ? "
                    //  + " group by t.ticketid"
                    + " order by t.ticketid desc",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.TIMESTAMP}, new int[]{0, 1}),
                    CustomerTransactionsTable.getSerializerRead()).observablelist(id, fromDate);
        } catch (BasicException ex) {
            Logger.getLogger(CustomerDataLogic.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }
    }

//    public ObservableList<CustomerTransactionsTable> getCustomersTransactionList(String id, Timestamp fromDate) {
//        try {
//            return new PreparedSentence(session,
//                    " select"
//                    + " t.ticketid,"
//                    + " CASE WHEN t.tickettype = 0 THEN 'Sale'"
//                    + " WHEN t.tickettype = 1 THEN 'Refund'"
//                    + " WHEN t.tickettype = 4 THEN 'No Sale'"
//                    + " WHEN t.tickettype = 4 THEN 'Invoice'"
//                    + " END as type,"
//                    + " r.datenew,"
//                    + " sum(p.total) as total, "
//                    + " t.id"
//                    + " from tickets as t join customers as c on c.id = t.customer"
//                    + " join receipts as r on r.id = t.id"
//                    + " join payments as p on p.receipt = r.id"
//                    + " where c.id = ? "
//                    + " and r.datenew >= ? "
//                    + " group by t.ticketid"
//                    + " order by t.ticketid desc",
//                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.TIMESTAMP}, new int[]{0, 1}),
//                    CustomerTransactionsTable.getSerializerRead()).observablelist(id, fromDate);
//        } catch (BasicException ex) {
//            Logger.getLogger(CustomerDataLogic.class.getName()).log(Level.SEVERE, null, ex);
//            return null;
//        }
//    }
    public ObservableList<CustomerLoyaltyTransactions> getCustomersLoyaltyTransactionList(String id, Timestamp fromDate) {
        System.out.println("getCustomersLoyaltyTransactionList");
        try {
            return new PreparedSentence(session,
                    " select"
                    + " l.activitydate,"
                    + " l.activity,"
                    + " l.activitypoints,"
                    + " l.cardbalance,"
                    + " l.ticketid,"
                    + " t.ticketid"
                    + " from loyaltytrans as l"
                    + " left join tickets as t on t.id = l.ticketid"
                    + " where customerid  = ? "
                    + " and l.activitydate >= ? "
                    + " order by l.id desc",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.TIMESTAMP}, new int[]{0, 1}),
                    CustomerLoyaltyTransactions.getSerializerRead()).observablelist(id, fromDate);
        } catch (BasicException ex) {
            Logger.getLogger(CustomerDataLogic.class.getName()).log(Level.SEVERE, null, ex);
            return null;
        }
    }

    public Integer getLoyaltyRecordCount(String id) {
        try {
            Integer count = (Integer) new StaticSentence(session,
                    "select "
                    + " count(*)"
                    + " from loyaltytrans as l"
                    + " left join tickets as t on t.id = l.ticketid"
                    + " where customerid  = ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadInteger.INSTANCE).find(id);
            return count;
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get count Data error");
        }
        return 0;
    }

    public Integer getTransactionRecordCount(String id) {
        try {
            Integer count = (Integer) new StaticSentence(session,
                    "select "
                    + " count(*)"
                    + " from tickets as t join customers as c on c.id = t.customer"
                    + " join receipts as r on r.id = t.id"
                    + " join payments as p on p.receipt = r.id"
                    + " where c.id = ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadInteger.INSTANCE).find(id);
            return count;
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get count Data error");
        }
        return 0;
    }

    public List<CustomerInfo> getAllCustomers(String siteguid) {
        try {
            return new StaticSentence(session, "select "
                    + getCustomerFieldList("")
                    + " from customers "
                    + " where siteguid = ?"
                    + " order by name",
                    SerializerWriteString.INSTANCE,
                    CustomerInfo.getSerializerRead()).list(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get customers Data error");
        }
        return null;
    }

    public CustomerInfo getCustomerById(String id) {
        try {
            return (CustomerInfo) new PreparedSentence(session, "select "
                    + getCustomerFieldList("")
                    + " from customers "
                    + " where id = ? "
                    + " order by name",
                    SerializerWriteString.INSTANCE,
                    CustomerInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get customers Data error");
        }
        return null;
    }

    public List<KeyedData> getDepartmentKeyedData() {//throws BasicException {
        try {
            return new StaticSentence(session, "select "
                    + "id, "
                    + "name "
                    + "from categories "
                    + "order by name", null, KeyedData.getSerializerRead()).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get CategoryKeyed Data error");
        }
        return null;
    }

    public Integer checkCardNumber(String number, String siteGuid) {
        try {
            return (Integer) checkCardNumber.find(number, siteGuid, number, siteGuid, number, siteGuid, number, siteGuid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get check duplicate numbers Data error");
        }
        return 0;
    }

    public final Boolean customerExists(String customerCard) {
        try {
            Integer i = (Integer) m_CustomerPresent.find(customerCard);
            return (i > 0);
        } catch (BasicException ex) {
            return false;
        }
    }

    public final Boolean customerExists(String customerCard, Boolean activeStatus) {
        try {
            Integer i = (Integer) m_CustomerPresent.find(customerCard);
            return (i > 0);
        } catch (BasicException ex) {
            return false;
        }
    }

    public final TicketInfo loadTicket(String ticketid) throws BasicException {
        TicketInfo ticket = (TicketInfo) new PreparedSentence(session, "select "
                + "t.id, "
                + "t.tickettype, "
                + "t.ticketid, "
                + "r.datenew, "
                + "r.money, "
                + "r.attributes, "
                + "p.id, "
                + "p.name, "
                + "t.customer, "
                + "t.terminal, "
                + "t.taxinclusive, "
                + "t.ecardnumber, "
                + "t.ecardbalance, "
                + "t.earnpoints, "
                + "t.burnpoints, "
                + "t.currentdebt, "
                + "t.ticketdiscount, "
                + "t.tlvcode, "
                + "t.ticketowner, "
                + "pt.name, "
                + "t.tabledetails "
                + "from receipts r "
                + "join tickets t on r.id = t.id "
                + "left outer join people p on t.person = p.id "
                + "left outer join people pt on t.ticketowner = pt.id "
                + "where  t.id = ?  "
                + "order by r.datenew desc", SerializerWriteParams.INSTANCE, new SerializerReadClass(TicketInfo.class
                ))
                .find(new DataParams() {
                    @Override
                    public void writeValues() throws BasicException {
                        setString(1, ticketid);
                    }
                });
        if (ticket != null) {
            ticket.setLines(new PreparedSentence(session, "Select l.ticket, l.line, l.product, l.attributesetinstance_id, l.units, l.soldprice, t.id, t.name, t.category,  "
                    + "t.custcategory, t.parentid, t.rate, t.ratecascade, t.rateorder, "
                    + "if ((select count(a.id) from taxes as a "
                    + "join taxes as b on a.id=b.parentid where a.id = t.id)>0, true ,false ) as haschildren, "
                    + "l.attributes, l.refundqty, l.taxinclusive  "
                    + "from ticketlines l, taxes t where l.taxid = t.id and l.ticket = ? order by l.line", SerializerWriteString.INSTANCE, new SerializerReadClass(TicketLineInfo.class
                    )).list(ticket.getId()));
            ticket.setPayments(new PreparedSentence(session,
                    "select payment, total, transid, tendered, cardname, ecardnumber, ecardbalance from payments where receipt = ? ", SerializerWriteString.INSTANCE, new SerializerReadClass(PaymentInfoTicket.class
                    )).list(ticket.getId()));
        }
        return ticket;

    }

    private String getCustomerFieldList(String prefix) {
        Iterator<String> i = getCustomerTableInsert().iterator();
        StringBuilder fieldList = new StringBuilder();

        while (i.hasNext()) {
            if (prefix != null) {
                fieldList.append(prefix);
            }
            fieldList.append(i.next());
            fieldList.append(", ");
        }
        fieldList.setLength(fieldList.length() - 2);
        return fieldList.toString();
    }

    private String getCustomerFieldValues() {
        Iterator<String> i = getCustomerTableInsert().iterator();
        StringBuilder fieldList = new StringBuilder();

        while (i.hasNext()) {
            fieldList.append("?,");
            i.next();
        }
        fieldList.deleteCharAt(fieldList.length() - 1);
        return fieldList.toString();
    }

    private String getCustomerFieldUpdate(String prefix) {
        Iterator<String> i = getCustomerTableUpdate().iterator();
        StringBuilder fieldList = new StringBuilder();

        while (i.hasNext()) {
            if (prefix != null) {
                fieldList.append(prefix);
            }
            fieldList.append(i.next());
            fieldList.append(" = ?, ");
        }
        fieldList.setLength(fieldList.length() - 2);
        return fieldList.toString();
    }

    //Tested with loyalty 21/03/2021
    public final void customerInsert(Object[] params) throws BasicException {
        Transaction t;
        t = new Transaction(session) {
            @Override
            public Object transact() throws BasicException {
                Object[] values = (Object[]) params;

                if ((Boolean) values[26] & !isValidEmail(values[12])) {
                    alert = createAlert(Alert.AlertType.WARNING, "alert.customersEmailContextActivateFailed", "alert.noUpdate");
                    alert.showAndWait();
                    return 0;
                }

                try {
                    //Save the customer record
                    new PreparedSentence(session, "insert into customers ("
                            + getCustomerFieldList("")
                            + ") values ("
                            + getCustomerFieldValues()
                            + ")",
                            new SerializerWriteBasicExt(customerRow.getDatas(), getCustomerIndexInsert())).exec(params);

                    //Loyalty
                    if (((String) values[1]).equals("loyalty")) {
                        values[3] = values[24];
                        if (!CardDataLogic.addAccountLoyaltyCard((String) values[24], (String) values[0], (String) values[2], (Boolean) values[17], (String) values[27])) {
                            throw new BasicException("alert.customersLoyaltyHeaderActivatedFailed");
                        }
                        //Account
                    } else {
                        if ((Boolean) values[25]) {
                            if (!CardDataLogic.addAccountLoyaltyCard((String) values[4], (String) values[0], (String) values[2], (Boolean) values[17], (String) values[27])) {
                                throw new BasicException("alert.customersLoyaltyHeaderActivatedFailed");
                            };
                        }
                    }

                    //Update loyalty transaction table for the customer
                    new PreparedSentence(session, "update loyaltytrans set customerid = ? "
                            + "Where customerid is null "
                            + "and cardnumber = (select id from loyaltycards where cardnumber = ?) ",
                            new SerializerWriteBasic(new Datas[]{Datas.STRING, Datas.STRING})).exec((String) values[0], (String) values[3]);
                } catch (Exception e) {
                    Dialogs.showDialog(400, 200, Dialogs.ERROR, LocalResource.getString("dialog.saveFailed") + "\n\n" + e.getMessage(), currentStage, true);
                    throw e;
                }
                return null;
            }
        };
        t.execute();
    }

    public final void customerUpdate(Object[] params) throws BasicException {
        Object[] values = (Object[]) params;
        Boolean prevLoyaltyEnabledState = CardDataLogic.isCardEnabled((String) values[0]);
        Boolean prevActiveState = CardDataLogic.isCustomerActive((String) values[0]);

        values[4] = (((String) values[4]) == null) ? "" : (String) values[4];

        int cardChanged = (!CardDataLogic.getCurrentCustomerCard((String) values[0]).equalsIgnoreCase((String) values[4])) ? 1 : 0;
        int loyaltyStateChanged = (Boolean.compare(prevLoyaltyEnabledState, (Boolean) values[25]) == 0) ? 0 : 1;
        int loyaltyState = ((Boolean) values[25]) ? 1 : 0;
        int callLoyalty = loyaltyStateChanged + (cardChanged * loyaltyState);

        if (values[1].toString().equalsIgnoreCase("account")) {
            if (!SystemProperty.LOYALTYENABLED || (SystemProperty.LOYALTYENABLED && !SystemProperty.LOYALTYONACCOUNTENABLED)
                    || (callLoyalty == 0)) {
                Transaction t;
                t = new Transaction(session) {
                    @Override
                    public Object transact() throws BasicException {
                        if ((Boolean) values[26] & !isValidEmail(values[12])) {
                            alert = createAlert(Alert.AlertType.WARNING, "alert.customersEmailContextActivateFailed", "alert.noUpdate");
                            alert.showAndWait();
                            return 0;
                        }
                        try {
                            String currentCard = CardDataLogic.getCurrentCustomerCard((String) values[0]);
                            int i = new PreparedSentence(session, "update customers set "
                                    + getCustomerFieldUpdate("")
                                    + " where id = ? and siteguid = ? ",
                                    new SerializerWriteBasicExt(customerRow.getDatas(), getCustomerIndexUpdate())).exec(params);
                            //deactivate old card move card to retiredcards table                        
                            if (!currentCard.equalsIgnoreCase((String) values[4])) {
                                CardDataLogic.retireCard(currentCard);
                            }
                        } catch (Exception e) {
                            Dialogs.showDialog(400, 200, Dialogs.ERROR, LocalResource.getString("dialog.saveFailed") + "\n\n" + e.getMessage(), currentStage, true);
                            throw new BasicException("alert.customerSaveFailed");
                        }
                        return true;
                    }
                };
                t.execute();
                return;
            }
        }
        CardDataLogic.updateLoyalty(values, prevLoyaltyEnabledState, prevActiveState);
    }

    public List<KeyedData> getCustomerFieldChecks(String reference, String code, String id) {
        try {
            return customerFieldChecks.list(reference, id, code, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get customerFieldChecks Data error");
        }
        return null;
    }

    public List<KeyedData> getCustomerLoyaltyFieldChecks(String reference, String code, String id) {
        try {
            return customerLoyaltyFieldChecks.list(reference, id, code, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get customerFieldChecks Data error");
        }
        return null;
    }

    public List<CustomerInfo> searchCustomers(String searchStr) {
        try {
            return new PreparedSentence(session, "select "
                    + getCustomerFieldList("")
                    + " from customers "
                    + " where CONCAT_WS(name, taxid, firstname, lastname, postal ) LIKE ? ",
                    SerializerWriteString.INSTANCE,
                    CustomerInfo.getSerializerRead()).list(searchStr);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get search Product error");
        }
        return null;
    }

    public void removeCustomer(String id, String siteGUID) throws BasicException {
        new PreparedSentence(session, "delete from customers where id ='"
                + id + "'  and siteguid ='" + siteGUID + "'", null).exec();
    }

    private int[] getCustomerIndexInsert() {
        return new int[]{
            0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
            11, 12, 13, 14, 15, 16, 17, 18, 19, 20,
            21, 22, 23, 24, 25, 26, 27, 28, 29
        };
    }

    private int[] getCustomerIndexUpdate() {
        return new int[]{
            1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
            11, 12, 13, 14, 15, 16, 17, 18, 19, 20,
            21, 22, 23, 24, 25, 26, 27, 28, 0, 29
        };
    }

    private Boolean isValidEmail(Object email) {
        if (email == null) {
            return false;
        } else {
            return (pattern.matcher((String) email).matches());
        }
    }

    private Alert createAlert(Alert.AlertType type, String headerText, String contextText) {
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

}
