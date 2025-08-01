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

import java.sql.Connection;
import java.util.Iterator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.ObservableList;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.main.Start;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.*;
import uk.chromis.data.model.Field;
import uk.chromis.data.model.Row;
import uk.chromis.format.Formats;
import uk.chromis.administration.KeyedData;

public class SupplierDataLogic {

    protected Session session;
    protected Connection connection;
    protected Row supplierRow;
    protected StaticSentence supplierFieldChecks;
    protected SentenceFind uniqueOrder;
    protected Datas[] stockAdjustDatas;

    public SupplierDataLogic() {
        session = SessionFactory.getInstance().getSession();
        connection = ConnectionFactory.getInstance().getConnection();

        stockAdjustDatas = new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.DOUBLE,
            Datas.STRING,
            Datas.DOUBLE,
            Datas.DOUBLE
        };

        supplierRow = new Row(
                new Field("id", Datas.STRING, Formats.STRING),
                new Field("suppliername", Datas.STRING, Formats.STRING),
                new Field("accountnumber", Datas.STRING, Formats.STRING),
                new Field("address1", Datas.STRING, Formats.STRING),
                new Field("address2", Datas.STRING, Formats.STRING),
                new Field("city", Datas.STRING, Formats.STRING),
                new Field("postcode", Datas.STRING, Formats.STRING),
                new Field("email", Datas.STRING, Formats.STRING),
                new Field("phone", Datas.STRING, Formats.STRING),
                new Field("mobile", Datas.STRING, Formats.STRING),
                new Field("fax", Datas.STRING, Formats.STRING),
                new Field("creditlimit", Datas.DOUBLE, Formats.DOUBLE),
                new Field("creditterms", Datas.STRING, Formats.STRING),
                new Field("website", Datas.STRING, Formats.STRING),
                new Field("contactname", Datas.STRING, Formats.STRING),
                new Field("accountactive", Datas.BOOLEAN, Formats.BOOLEAN),
                new Field("comments", Datas.BYTES, Formats.NULL),
                new Field("siteguid", Datas.STRING, Formats.STRING)
        );

        supplierFieldChecks = new StaticSentence(session, "select "
                + " 'suppliername', CAST(count(*) as CHAR(5)) "
                + " from suppliers "
                + " where suppliername = ? "
                + " and id <> ? "
                + " union all "
                + " select "
                + " 'accountnumber', CAST(count(*) as CHAR(5)) "
                + " from suppliers "
                + " where accountnumber = ? "
                + " and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING
        }), KeyedData.getSerializerRead());

        uniqueOrder = new PreparedSentence(session, "select count(*) from supplierorders where ponumber = ? ", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);

    }

    public List<KeyedData> getActiveSuppliers() {
        try {
            return new StaticSentence(session, "select id, suppliername from suppliers where accountactive = true order by suppliername", null, KeyedData.getSerializerRead()).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get SupplierKeyed Data error");
        }
        return null;
    }

    public List<KeyedData> getSupplierFieldChecks(String name, String account, String id) {//throws BasicException {
        try {
            return supplierFieldChecks.list(name, id, account, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get supplierFieldChecks Data error");
        }
        return null;
    }

    public ObservableList<SuppliedProductInfo> getAllSuppliedProducts(String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " ps.id,"
                    + " ps.productid,"
                    + " ps.supplierid,"
                    + " p.name as productname, "
                    + " ps.stockcode,"
                    + " ps.uomid,"
                    + " u.uomdescription,"
                    + " u.uomfactor,"
                    + " s.accountactive,"
                    + " ps.packcost, "
                    + " ps.taxrate "
                    + " from productsuppliers as ps"
                    + " join products as p on ps.productid = p.id"
                    + " join uom as u on ps.uomid=u.id"
                    + " join suppliers as s on ps.supplierid=s.id"
                    + " where ps.siteguid = ? "
                    + " order by productname ",
                    SerializerWriteString.INSTANCE,
                    SuppliedProductInfo.getSerializerRead()).observablelist(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public ObservableList<SuppliedProductInfo> getSuppliedProductsFreeSearch(String searchStr, String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " ps.id,"
                    + " ps.productid,"
                    + " ps.supplierid,"
                    + " p.name as productname, "
                    + " ps.stockcode,"
                    + " ps.uomid,"
                    + " u.uomdescription,"
                    + " u.uomfactor,"
                    + " s.accountactive,"
                    + " ps.packcost, "
                    + " ps.taxrate "
                    + " from productsuppliers as ps"
                    + " join products as p on ps.productid = p.id"
                    + " join uom as u on ps.uomid=u.id"
                    + " join suppliers as s on ps.supplierid=s.id"
                    + " where where ps.siteguid = ? and "
                    + searchStr
                    + " order by productname ",
                    SerializerWriteString.INSTANCE,
                    SuppliedProductInfo.getSerializerRead()).observablelist(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public ObservableList<SuppliedProductInfo> getSupplierProductsByValueSearch(String searchStr, String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " ps.id,"
                    + " ps.productid,"
                    + " ps.supplierid,"
                    + " p.name as productname, "
                    + " ps.stockcode,"
                    + " ps.uomid,"
                    + " u.uomdescription,"
                    + " u.uomfactor,"
                    + " s.accountactive,"
                    + " ps.packcost, "
                    + " ps.taxrate "
                    + " from productsuppliers as ps"
                    + " join products as p on ps.productid = p.id"
                    + " join uom as u on ps.uomid=u.id"
                    + " join suppliers as s on ps.supplierid=s.id"
                    + " where ps.siteguid = ? and "
                    + searchStr
                    + " order by productname ",
                    SerializerWriteString.INSTANCE,
                    SuppliedProductInfo.getSerializerRead()).observablelist(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public ObservableList<SupplierInfoTable> getSuppliersForTableView(String siteGuid) {
        try {
            return new PreparedSentence(session, "select "
                    + " id,"
                    + " suppliername,"
                    + " accountnumber,"
                    + " address1,"
                    + " city,"
                    + " postcode,"
                    + " phone,"
                    + " creditlimit,"
                    + " contactname "
                    + " from suppliers "
                    + " where siteguid = ? "
                    + " order by suppliername ",
                    SerializerWriteString.INSTANCE,
                    SupplierInfoTable.getSerializerRead()).observablelist(siteGuid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public ObservableList<SupplierReceiptInfo> getAllReceipts(String siteguid) {
        try {
            return new PreparedSentence(session,
                    " select "
                    + " s.id,"
                    + " s.supplierid,"
                    + " s.ponumber,"
                    + " s.orderdate,"
                    + " s.user, "
                    + " s.status,"
                    + " s.receiptdate,"
                    + " rl.invoiceno,"
                    + " s.shipping,"
                    + " su.suppliername, "
                    + " sum((rl.qtyreceived * rl.receivedcost)+ ((rl.qtyreceived * rl.receivedcost)*rl.taxrate)) as invoicetotal, "
                    + " rl.fullorder"
                    + " from supplierorders as s"
                    + " left join receiptedorderlines as rl on s.id = rl.orderid"
                    + " join suppliers as su on s.supplierid = su.id"
                    + " where s.siteguid = ? "
                    + " and rl.qty IS not null "
                    + " group by s.orderdate, rl.invoiceno ",
                    SerializerWriteString.INSTANCE,
                    SupplierReceiptInfo.getSerializerRead()).observablelist(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get order list error");
        }
        return null;
    }

    public ObservableList<SupplierPOInfo> getAllSupplierOrders(String siteguid) {
        try {
            return new PreparedSentence(session,
                    "select "
                    + " s.id,"
                    + " s.supplierid,"
                    + " s.ponumber,"
                    + " s.orderdate,"
                    + " s.user, "
                    + " s.status,"
                    + " s.receiptdate,"
                    + " s.invoiceno,"
                    + " s.shipping,"
                    + " sum((ol.qty * ol.packcost)+ ((ol.qty * ol.packcost)*ol.taxrate))  as total,"
                    + " su.suppliername"
                    + " from supplierorders as s"
                    + " join supplierorderlines as ol on s.id = ol.orderid"
                    + " join suppliers as su on s.supplierid = su.id"
                    + " where s.siteguid = ? "
                    + " group by s.orderdate ",
                    SerializerWriteString.INSTANCE,
                    SupplierPOInfo.getSerializerRead()).observablelist(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get order list error");
        }
        return null;
    }

    public ObservableList<SupplierPOInfo> getSupplierOrders(String supplier) {
        try {
            return new PreparedSentence(session,
                    "select "
                    + " s.id,"
                    + " s.supplierid,"
                    + " s.ponumber,"
                    + " s.orderdate,"
                    + " s.user, "
                    + " s.status,"
                    + " s.receiptdate,"
                    + " s.invoiceno,"
                    + " s.shipping,"
                    + " sum((ol.qty * ol.packcost)+ ((ol.qty * ol.packcost)*ol.taxrate))  as total,"
                    + " su.suppliername, "
                    + " 0.00 "
                    + " from supplierorders as s"
                    + " join supplierorderlines as ol on s.id = ol.orderid"
                    + " join suppliers as su on s.supplierid = su.id"
                    + " where s.supplierid = ? "
                    + " group by s.orderdate ",
                    SerializerWriteString.INSTANCE,
                    SupplierPOInfo.getSerializerRead()).observablelist(supplier);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get order list error");
        }
        return null;
    }

    public final SupplierInfo getSupplierInfo(String id) {
        try {
            return (SupplierInfo) new StaticSentence(session, "SELECT "
                    + SupplierData.getFieldList()
                    + " from suppliers where id = ? ",
                    SerializerWriteString.INSTANCE,
                    SupplierInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get SupplierInfo error");
        }
        return null;
    }

    public String getOrderId(String poNumber) {
        try {
            return (String) new PreparedSentence(session, "select id from supplierorders where ponumber = ? ",
                    SerializerWriteString.INSTANCE, SerializerReadString.INSTANCE).find(poNumber);
        } catch (BasicException ex) {
            Logger.getLogger(SupplierDataLogic.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    private String getSupplierFieldList(String prefix) {
        Iterator<String> i = SupplierData.getSupplierTableInsert().iterator();
        StringBuilder fieldList = new StringBuilder();

        while (i.hasNext()) {
            if (prefix != null) {
                fieldList.append(prefix);
                fieldList.append(i.next());
            } else {
                fieldList.append(i.next());
            }
        }
        return fieldList.toString();
    }

    private String getSupplierFieldUpdate(String prefix) {
        Iterator<String> i = SupplierData.getSupplierTableUpdate().iterator();
        StringBuilder fieldList = new StringBuilder();

        while (i.hasNext()) {
            if (prefix != null) {
                fieldList.append(prefix);
                fieldList.append(i.next());
            } else {
                fieldList.append(i.next());
            }
        }
        return fieldList.toString();
    }

    private String getSupplierFieldValues() {
        Iterator<String> i = SupplierData.getSupplierTableInsert().iterator();
        StringBuilder fieldList = new StringBuilder();

        while (i.hasNext()) {
            fieldList.append("?,");
            i.next();
        }
        fieldList.deleteCharAt(fieldList.length() - 1);
        return fieldList.toString();
    }

    private int[] getSupplierIndexInsert() {
        return new int[]{
            0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
            11, 12, 13, 14, 15, 16, 17
        };
    }

    private int[] getSupplierIndexUpdate() {
        return new int[]{
            1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
            11, 12, 13, 14, 15, 16, 0, 17
        };
    }

    public List<SuppliedProductInfo> getProductsSupplied(String supplierId) {
        try {
            return new PreparedSentence(session, "select "
                    + " id,"
                    + " productid,"
                    + " supplierid,"
                    + " (select name from products where id = productid) as productname, "
                    + " stockcode,"
                    + " uomid,"
                    + " (select uomdescription from uom where id=uomid),"
                    + " (select uomfactor from uom where id=uomid),"
                    + " packcost, "
                    + " taxrate "
                    + " from productsuppliers where supplierid = ?"
                    + " order by productname ",
                    SerializerWriteString.INSTANCE,
                    SuppliedProductInfo.getSerializerRead()).list(supplierId);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Suppled Products error");
        }
        return null;
    }

    public void removeSupplier(String id, String siteGUID) throws BasicException {
        new PreparedSentence(session, "delete from suppliers where id ='"
                + id + "'  and siteguid ='" + siteGUID + "'", null).exec();
    }

    public void removeProductSuppliers(String supplierID, String siteGUID) throws BasicException {
        new PreparedSentence(session, "delete from productsuppliers where supplierid ='"
                + supplierID + "'  and siteguid ='" + siteGUID + "'", null).exec();
    }

    public List<SupplierInfo> searchSupplier(String searchStr) {
        try {
            return new PreparedSentence(session, "select "
                    + SupplierData.getFieldList()
                    + " from suppliers "
                    + " where CONCAT_WS(suppliername, accountnumber, contactname, address1, address2, city, postcode, phone, mobile, fax) LIKE ? ",
                    SerializerWriteString.INSTANCE,
                    SupplierInfo.getSerializerRead()).list(searchStr);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get search Product error");
        }
        return null;
    }

    public List<SupplierPOInfo> searchSupplierOrders(String searchStr) {
        try {
            return new PreparedSentence(session,
                    "select "
                    + " s.id,"
                    + " s.supplierid,"
                    + " s.ponumber,"
                    + " s.orderdate,"
                    + " s.user, "
                    + " s.status,"
                    + " s.receiptdate,"
                    + " s.invoiceno,"
                    + " s.shipping,"
                    + " sum((ol.qty * ol.packcost)+ ((ol.qty * ol.packcost)*ol.taxrate))  as total,"
                    + " su.suppliername"
                    + " from supplierorders as s"
                    + " join supplierorderlines as ol on s.id = ol.orderid"
                    + " join suppliers as su on s.supplierid = su.id"
                    + " where s.ponumber like ? "
                    + " group by s.orderdate ",
                    SerializerWriteString.INSTANCE,
                    SupplierPOInfo.getSerializerRead()).list(searchStr);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get order list error");
        }
        return null;
    }

    public void cancelOrder(String orderId) throws BasicException {
        Object[] values = new Object[]{orderId};
        new PreparedSentence(session, "update supplierorders"
                + " set status = 'Cancelled' "
                + " where id = ? ",
                new SerializerWriteBasicExt(new Datas[]{Datas.STRING}, new int[]{0})).exec(values);
    }

    public void cancelOrderBalance(String orderId) throws BasicException {
        Object[] values = new Object[]{orderId};
        new PreparedSentence(session, "update supplierorders"
                + " set status = 'Balance Cancelled' "
                + " where id = ? ",
                new SerializerWriteBasicExt(new Datas[]{Datas.STRING}, new int[]{0})).exec(values);
    }

    public final SentenceExec supplierDelete() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "delete from  supplier where where id = ? and siteguid = ?  ",
                        new SerializerWriteBasicExt(supplierRow.getDatas(), getSupplierIndexUpdate())).exec(params);
                return i;
            }
        };
    }

    public final SentenceExec supplierInsert() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into suppliers ("
                        + getSupplierFieldList("")
                        + ") values ("
                        + getSupplierFieldValues()
                        + ")",
                        new SerializerWriteBasicExt(supplierRow.getDatas(), getSupplierIndexInsert())).exec(params);

                return i;
            }
        };
    }

    public final SentenceExec supplierUpdate() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "update suppliers set "
                        + getSupplierFieldUpdate("")
                        + " where id = ? and siteguid = ? ",
                        new SerializerWriteBasicExt(supplierRow.getDatas(), getSupplierIndexUpdate())).exec(params);
                return i;
            }
        };
    }

    public final SentenceExec receiptOrder() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                Boolean fullReceipt = true;
                List<OrderLineInfo> orderLines = (List<OrderLineInfo>) values[4];
                for (OrderLineInfo ol : orderLines) {
                    if (ol.getOrderBalance() - ol.getQtyReceived() > 0) {
                        values[2] = "Received-Part order";
                        fullReceipt = false;
                    } else if (ol.getOrderBalance() - ol.getQtyReceived() == 0 && ol.getOrderBalance() - ol.getQty() < 0) {
                        fullReceipt = false;
                    }
                }

                int i = new PreparedSentence(session, "update supplierorders set "
                        + " invoiceno = ? ,"
                        + " receiptdate = ? ,"
                        + " status = ? "
                        + " where id = ? ",
                        new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.TIMESTAMP, Datas.STRING, Datas.STRING},
                        new int[]{0, 1, 2, 3})).exec(values);

                for (OrderLineInfo ol : orderLines) {
                    new PreparedSentence(session, "update supplierorderlines "
                            + " set receiptdate = ?,"
                            + " packcost = ? ,"
                            + " orderbalance = ? ,"
                            + " receivedcost = ? ,"
                            + " qtyreceived = ? "
                            + " where id = ? ",
                            new SerializerWriteBasicExt(new Datas[]{Datas.TIMESTAMP, Datas.DOUBLE, Datas.DOUBLE, Datas.DOUBLE, Datas.DOUBLE, Datas.STRING},
                            new int[]{0, 1, 2, 3, 4, 5})).exec(values[1], ol.getReceivedPrice(), (ol.getOrderBalance() != 0) ? ol.getOrderBalance() - ol.getQtyReceived() : 0.00,
                            ol.getReceivedPrice(), ol.getQtyReceived(), ol.getId());

                    new PreparedSentence(session, "insert into receiptedorderlines ("
                            + " id,"
                            + " lineno,"
                            + " stockcode,"
                            + " orderid,"
                            + " productname,"
                            + " uomdescription,"
                            + " qty, "
                            + " orderbalance, "
                            + " receivedcost,"
                            + " taxrate, "
                            + " invoiceno, "
                            + " receiptdate, "
                            + " qtyreceived, "
                            + " fullorder, "
                            + " deliverycost "
                            + " ) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ",
                            new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.INT, Datas.STRING, Datas.STRING, Datas.STRING,
                        Datas.STRING, Datas.DOUBLE, Datas.DOUBLE, Datas.DOUBLE, Datas.DOUBLE, Datas.STRING,
                        Datas.TIMESTAMP, Datas.DOUBLE, Datas.BOOLEAN, Datas.DOUBLE},
                            new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14})).exec(ol.getId(), ol.getLineno(), ol.getStockcode(), ol.getOrderid(), ol.getProductName(),
                            ol.getUomdescription(), ol.getQty(), (ol.getOrderBalance() != 0) ? ol.getOrderBalance() - ol.getQtyReceived() : 0.00, ol.getReceivedPrice(),
                            ol.getTaxrate(), values[0], values[1], ol.getQtyReceived(), fullReceipt, (Double) values[7]);

                    Boolean managedStock = (Boolean) new PreparedSentence(session, "select managestock from products where id = ?  and siteguid =?",
                            new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING},
                            new int[]{0, 1}), SerializerReadBoolean.INSTANCE).find(ol.getProductid(), ol.getSiteGuid());

                    Double locationStock = (Double) new PreparedSentence(session, "select units from stockcurrent where product = ? and siteguid = ? and location = ? ",
                            new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING, Datas.STRING},
                            new int[]{0, 1, 2}), SerializerReadDouble.INSTANCE).find(ol.getProductid(), ol.getSiteGuid(), (String) values[5]);

                    if (locationStock == null || locationStock < 0) {
                        locationStock = 0.0;
                    }

                    Double totalStock = (Double) new PreparedSentence(session, "select sum(units) from stockcurrent where product = ? and siteguid =?",
                            new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING},
                            new int[]{0, 1}), SerializerReadDouble.INSTANCE).find(ol.getProductid(), ol.getSiteGuid());

                    Double average = (Double) new PreparedSentence(session, "select averagecost from products where id = ?  and siteguid =?",
                            new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING},
                            new int[]{0, 1}), SerializerReadDouble.INSTANCE).find(ol.getProductid(), ol.getSiteGuid());

                    Double newAverage;
                    if (average <= 0.00 || !managedStock) {
                        newAverage = (ol.getReceivedPrice() * ol.getQtyReceived()) / (ol.getQtyReceived() * ol.getUomfactor());
                    } else {
                        if (totalStock > 0) {
                            newAverage = ((average * totalStock) + (ol.getQtyReceived() * ol.getReceivedPrice()))
                                    / (totalStock + (ol.getQtyReceived() * ol.getUomfactor()));
                        } else {
                            newAverage = ((ol.getQtyReceived() * ol.getReceivedPrice())) / ((ol.getQtyReceived() * ol.getUomfactor()));
                        }
                    }

//                    System.out.printf("Average        : %5.3f%n", average);
//                    System.out.printf("Stock          : %5.3f%n", totalStock);
//                    System.out.printf("Received price : %5.3f%n", ol.getReceivedPrice());
//                    System.out.printf("Received       : %5.3f%n", ol.getQtyReceived());
//                    System.out.printf("UOM            : %5.3f%n", ol.getUomfactor());
//                    System.out.printf("New Average    : %5.3f%n", newAverage);
                    if (ol.getQtyReceived() > 0.00) {
                        new StaticSentence(session, "update products set averagecost = ?, pricebuy = ?  where id = ? and siteguid =? ",
                                new SerializerWriteBasic(new Datas[]{Datas.DOUBLE, Datas.DOUBLE, Datas.STRING, Datas.STRING}))
                                .exec(newAverage, (ol.getQtyReceived() * ol.getReceivedPrice()) / (ol.getQtyReceived() * ol.getUomfactor()),
                                        ol.getProductid(), ol.getSiteGuid());

                        if (managedStock) {
                            new PreparedSentence(session,
                                    "replace into stockcurrent (location, product, units, siteguid) values (?, ?, ?, ?) ",
                                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING, Datas.DOUBLE, Datas.STRING},
                                    new int[]{0, 1, 2, 3})
                            ).exec((String) values[5], ol.getProductid(), locationStock + (ol.getQtyReceived() * ol.getUomfactor()), ol.getSiteGuid());
                        }

                        new PreparedSentence(session,
                                " insert into stockdiary (datenew, reason, location, product, supplier, orderid, units, cost, price, appuser, siteguid)"
                                + " values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                                new SerializerWriteBasicExt(new Datas[]{
                            Datas.TIMESTAMP,
                            Datas.INT,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.DOUBLE,
                            Datas.DOUBLE,
                            Datas.DOUBLE,
                            Datas.STRING,
                            Datas.STRING}, new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10})).exec(values[1], 9, values[5], ol.getProductid(),
                                values[6], values[3], (ol.getQtyReceived() * ol.getUomfactor()), ol.getLineCost() / (ol.getQtyReceived() * ol.getUomfactor()), 0.00, Start.getActiveUserId(), ol.getSiteGuid());

                    }
                }
                return i;
            }
        };
    }

    public final SentenceExec supplierOrderInsert() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into supplierorders ("
                        + " id,"
                        + " supplierid,"
                        + " ponumber,"
                        + " user,"
                        + " name,"
                        + " addressline1,"
                        + " addressline2,"
                        + " addressline3,"
                        + " postcode,"
                        + " phone,"
                        + " shipping,"
                        + " comments,"
                        + " status "
                        + " ) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING, Datas.STRING, Datas.STRING, Datas.STRING,
                    Datas.STRING, Datas.STRING, Datas.STRING, Datas.STRING, Datas.STRING, Datas.DOUBLE, Datas.BYTES, Datas.STRING},
                        new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12})).exec(params);

                List<OrderLineInfo> orderLines = (List<OrderLineInfo>) values[13];

                for (OrderLineInfo ol : orderLines) {
                    new PreparedSentence(session, "insert into supplierorderlines ("
                            + " id,"
                            + " lineno,"
                            + " stockcode,"
                            + " orderid,"
                            + " productid,"
                            + " productname,"
                            + " uomfactor,"
                            + " uomdescription,"
                            + " qty, "
                            + " orderbalance, "
                            + " packcost,"
                            + " taxrate "
                            + " ) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ",
                            new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.INT, Datas.STRING, Datas.STRING, Datas.STRING,
                        Datas.STRING, Datas.DOUBLE, Datas.STRING, Datas.DOUBLE, Datas.DOUBLE, Datas.DOUBLE, Datas.DOUBLE},
                            new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11})).exec(ol.getId(), ol.getLineno(), ol.getStockcode(), ol.getOrderid(), ol.getProductid(),
                            ol.getProductName(), ol.getUomfactor(), ol.getUomdescription(), ol.getQty(), ol.getQty(), ol.getPackCost(), ol.getTaxrate());
                }
                return i;
            }
        };
    }

    public Boolean uniquePONumber(String ponumber) throws BasicException {
        Integer i = (Integer) uniqueOrder.find(ponumber);
        return (i == 0);
    }

    public void updateProductTablePrice(String id, Double packcost) throws BasicException {
        Object[] values = new Object[]{id, packcost};
        new PreparedSentence(session, "update productsuppliers"
                + " set packcost = ? "
                + " where id = ? and packcost != ?",
                new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.DOUBLE, Datas.DOUBLE}, new int[]{1, 0, 1})).exec(values);
    }

    public SupplierPOInfo getSupplierOrderById(String orderId) {
        try {
            return (SupplierPOInfo) new PreparedSentence(session,
                    "select "
                    + " s.id,"
                    + " s.supplierid,"
                    + " s.ponumber,"
                    + " s.orderdate,"
                    + " s.user, "
                    + " s.status,"
                    + " s.receiptdate,"
                    + " s.invoiceno,"
                    + " s.shipping,"
                    + " sum((ol.qty * ol.packcost)+ ((ol.qty * ol.packcost)*ol.taxrate))  as total,"
                    + " su.suppliername, "
                    + " sum((ol.qty * ol.packcost)+ ((ol.qty * ol.packcost)*ol.taxrate))  as invoicetotal "
                    + " from supplierorders as s"
                    + " join supplierorderlines as ol on s.id = ol.orderid"
                    + " join suppliers as su on s.supplierid = su.id"
                    + " where s.id = ? "
                    + " group by s.ponumber ",
                    SerializerWriteString.INSTANCE,
                    SupplierPOInfo.getSerializerRead()).find(orderId);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get order list error");
        }
        return null;
    }

    public List<OrderLineInfo> getOrderLines(String orderId) {
        try {
            return new PreparedSentence(session,
                    "select "
                    + " id,"
                    + " lineno,"
                    + " stockcode,"
                    + " orderid,"
                    + " productid,"
                    + " productname,"
                    + " uomfactor,"
                    + " uomdescription,"
                    + " qty,"
                    + " orderbalance,"
                    + " orderdate,"
                    + " packcost,"
                    + " taxrate,"
                    + " receiptdate,"
                    + " siteguid"
                    + " from supplierorderlines"
                    + " where orderid = ? "
                    + " order by lineno ",
                    SerializerWriteString.INSTANCE,
                    OrderLineInfo.getSerializerRead()).list(orderId);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get order list error");
        }
        return null;
    }

    public final Integer getNextPoNumber() throws BasicException {
        return (Integer) session.DB.getSequenceSentence(session, "ponumber").find();
    }

    public void setPoNumber(Integer poNumber) throws BasicException {
        new PreparedSentence(session, "update ponumber set id = " + poNumber, null).exec();

    }

}
