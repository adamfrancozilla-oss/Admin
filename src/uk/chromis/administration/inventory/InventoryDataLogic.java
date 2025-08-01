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


package uk.chromis.administration.inventory;

import java.util.List;
import javafx.collections.ObservableList;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.*;
import uk.chromis.data.model.Field;
import uk.chromis.data.model.Row;
import uk.chromis.format.Formats;
import uk.chromis.administration.KeyedData;
import java.sql.*;
import uk.chromis.administration.products.ProductDataLogic;

public class InventoryDataLogic {

    protected Session session;
    protected Row uomRow;
    protected Datas[] stockAdjustDatas;
    protected StaticSentence uomFieldChecks;
    protected SentenceFind uniqueOrder;
    protected ProductDataLogic productDataLogic = new ProductDataLogic();

    public InventoryDataLogic() {
        session = SessionFactory.getInstance().getSession();

        stockAdjustDatas = new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.DOUBLE,
            Datas.STRING,
            Datas.DOUBLE,
            Datas.DOUBLE
        };

        uomRow = new Row(
                new Field("id", Datas.STRING, Formats.STRING),
                new Field("uomcode", Datas.STRING, Formats.STRING),
                new Field("uomdescription", Datas.STRING, Formats.STRING),
                new Field("uomfactor", Datas.DOUBLE, Formats.DOUBLE),
                new Field("systemobject", Datas.BOOLEAN, null),
                new Field("siteguid", Datas.STRING, Formats.STRING)
        );

        uomFieldChecks = new StaticSentence(session, "select "
                + " 'uomcode', CAST(count(*) as CHAR(5)) "
                + " from uom "
                + " where uomcode = ? "
                + " and id <> ? "
                //Next field
                + " union all "
                + " select "
                + " 'uomdescription', CAST(count(*) as CHAR(5)) "
                + " from uom "
                + " where uomdescription = ? "
                + " and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING
        }), KeyedData.getSerializerRead());
    }

    public Boolean stockCountIsEmpty() {
        try {
            Object count = new StaticSentence(session,
                    "select count(*) from stockcount", null,
                    SerializerReadInteger.INSTANCE
            ).find();
            return (Integer) count == 0;
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get stock level list Error");
        }
        return false;
    }

    public Integer getStockDiarySequence() {
        try {
            Object count = new StaticSentence(session,
                    "select max(sequenceid) from stockdiary", null,
                    SerializerReadInteger.INSTANCE
            ).find();
            return (count == null) ? 0 : (Integer) count;
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get stock sequence  Error");
        }
        return 0;
    }

    public Double getStockVariance(String product, String location, Integer sequence, Integer reason) {
        try {
            Object count = new PreparedSentence(session,
                    "select "
                    + " abs(sum(units)) "
                    + " from stockcount as s "
                    + " join stockdiary as d on d.product=s.id "
                    + " where s.id = ? "
                    + " and s.location = ? "
                    + " and d.sequenceid > ? "
                    + " and reason = ? ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING, Datas.INT, Datas.INT}, new int[]{0, 1, 2, 3}),
                    SerializerReadDouble.INSTANCE
            ).find(product, location, sequence, reason);
            return (count != null) ? (Double) count : 0.00;
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get stock variance Error");
        }
        return 0.0;
    }

    public void populateStockCount(String siteguid) {
        try {
            new PreparedSentence(session,
                    "insert ignore into stockcount (id, reference, code, name, category, location) "
                    + " select "
                    + " p.id, p.reference, p.code, p.name, c.id, l.id "
                    + " from products as p "
                    + " join stockcurrent as s on s.product=p.id "
                    + " join locations as l on l.id=s.location "
                    + " join categories as c on c.id=p.category "
                    + " where p.systemobject = false "
                    + " and managestock = true and p.siteguid = ? ",
                    SerializerWriteString.INSTANCE,
                    null).exec(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get stock level list Error");
        }
    }

    public ObservableList<ProductInventoryTableInfo> getStockLevels(String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " p.id, p.reference, p.code, p.name, c.name as category,"
                    + " l.name, l.id, p.siteguid, p.count, p.countdate, p.stocksequence, s.units "
                    + " from stockcount as p"
                    + " join locations as l on l.id=p.location "
                    + " join stockcurrent as s on p.id=s.product and s.location=p.location "
                    + " join categories as c on c.id=p.category "
                    + " where p.siteguid = ? "
                    + " group by p.name, l.id ",
                    SerializerWriteString.INSTANCE,
                    ProductInventoryTableInfo.getSerializerRead()).observablelist(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get stock level list Error");
        }
        return null;
    }

    public void updateStockCount(Double count, Timestamp countdate, Integer sequence, String product, String location) {
        try {
            new PreparedSentence(session,
                    " update stockcount set count = ?, countdate = ?, stocksequence = ? "
                    + " where id = ? and  location = ? ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.DOUBLE, Datas.TIMESTAMP, Datas.INT, Datas.STRING, Datas.STRING}, new int[]{0, 1, 2, 3, 4})
            ).exec(count, countdate, sequence, product, location);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "update stock count Error");
        }

    }

    public List<StockDiaryInfo> getStockDiaryEntries(String siteGuid, Timestamp fromDate) {
        try {
            return new PreparedSentence(session, "select "
                    + " s.sequenceid, "
                    + " CAST(s.datenew AS date), "
                    + " s.reason,"
                    + " l.name,"
                    + " p.name,"
                    + " s.units,"
                    + " s.cost,"
                    + " su.suppliername,"
                    + " o.ponumber,"
                    //+ " s.appuser"
                    + " u.name"
                    + " from stockdiary as s"
                    + " join locations as l on s.location=l.id"
                    + " join products as p on s.product=p.id"
                    
                    + " join people as u on u.id = s.appuser"
                    
                    + " left outer join suppliers as su on su.id = s.supplier"
                    + " left outer join supplierorders as o on s.orderid=o.id"                    
                    + " where  s.siteguid = ? "
                    + " and s.datenew >= ? "
                 //   + " and s.reason not in (-11, -99, -1, 2) "
                  //  + " and s.reason not in (-11) "
                    + " order by s.sequenceid desc ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.TIMESTAMP}, new int[]{0, 1}),
                    StockDiaryInfo.getSerializerRead()).list(siteGuid, fromDate);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get stockdiary list Error");
        }
        return null;
    }
           
    public ObservableList<ProductStockTableInfo> getStockDiaryProducts(String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " p.id, p.reference, p.code, p.name, p.alias, c.name, p.pricesell, "
                    + " p.pricebuy,  p.pricesellinc, s.units, p.siteguid, l.name,  "
                    + " u.uomfactor "
                    + " from products as p "
                    + " join stockcurrent as s on p.id = s.product "
                    + " join locations as l on l.id = s.location "
                    + " join categories as c on p.category = c.id "
                    + " join uom as u on p.buyunit = u.id "
                    + " where  (p.isrecipe = false "
                    + " and p.systemobject = false)  and p.retired = false "
                    //+ " and p.managestock = true and p.siteguid = ?"
                    + " and p.siteguid = ?"
                    + " order by reference",
                    SerializerWriteString.INSTANCE,
                    ProductStockTableInfo.getSerializerRead()).observablelist(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public ObservableList<ProductStockTableInfo> getStockDiaryProducts(String searchStr, String location, String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " p.id, p.reference, p.code, p.name, p.alias, c.name, p.pricesell, "
                    + " p.pricebuy,  p.pricesellinc, s.units, p.siteguid, l.name, "
                    + " u.uomfactor "
                    + " from products as p "
                    + " join stockcurrent as s on p.id = s.product "
                    + " join locations as l on l.id = s.location "
                    + " join categories as c on p.category = c.id "
                    + " join uom as u on p.buyunit = u.id "
                    + " where  p.name like '"
                    + searchStr
                    + "' and (p.isrecipe = false "
                    + " and p.systemobject = false)  and p.retired = false "
                    + " and location = ? and p.siteguid = ? "
                    + " order by reference",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING}, new int[]{0, 1}),
                    ProductStockTableInfo.getSerializerRead()).observablelist(location, siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public ObservableList<ProductStockTableInfo> getStockDiaryProductsByValueSearch(String searchStr, String location, String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " p.id, p.reference, p.code, p.name, p.alias, c.name, p.pricesell, "
                    + " p.pricebuy,  p.pricesellinc, s.units, p.siteguid, l.name, "
                    + " u.uomfactor "
                    + " from products as p "
                    + " join stockcurrent as s on p.id = s.product "
                    + " join locations as l on l.id = s.location "
                    + " join categories as c on p.category = c.id "
                    + " join uom as u on p.buyunit = u.id "
                    + " where (p.isrecipe = false "
                    + " and p.systemobject = false)  and p.retired = false "
                    + " and "
                    + searchStr
                    + " and p.siteguid = ? and "
                    + " l.id = ? "
                    + " order by reference",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING}, new int[]{0, 1}),
                    ProductStockTableInfo.getSerializerRead()).observablelist(siteguid, location);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public void populateStockPeriodData(Integer periodid, Integer startId, Integer endId) {
        //clean the current data from the table
        try {
            new PreparedSentence(session, "delete from stockperiod ").exec();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get stockperiod delete Error");
        }

        //populate categories
        try {
            new PreparedSentence(session,
                    "insert into stockperiod (accountperiodid, categoryid, categoryname) ( "
                    + " select "
                    + " ?, "
                    + " c.id, c.name "
                    + " from categories as c "
                    + " join products as p on c.id=p.category "
                    + " where p.managestock = true "
                    + " group by c.id) ",
                    SerializerWriteInteger.INSTANCE
            ).exec(periodid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "populate stockperiod categories error");
        }

        //add opening stock details
        try {
            new PreparedSentence(session,
                    "update stockperiod as s "
                    + " join (with cte as ( "
                    + " select "
                    + " c.id as id, "
                    + " sum(openingvalue) as openvalue, "
                    + " sum(openingcount) as opencount "
                    + " from stockcurrent as s "
                    + " join products as p on p.id=s.product "
                    + " join categories as c on c.id=p.category "
                    + " group by p.category )"
                    + " select * from cte) subquery on s.categoryid = subquery.ID "
                    + " set s.openingvalue = subquery.openvalue "
            ).exec();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "populate stockperiod opening stock error");
        }

        // add deliveries  
        try {
            new PreparedSentence(session,
                    " update stockperiod as s "
                    + " join (with cte as ("
                    + " select "
                    + " c.id as id, "
                    + " sum(units * cost ) as unitcost, "
                    + " sum(units) as units "
                    + " from stockdiary as s "
                    + " join products as p on p.id=s.product "
                    + " join categories as c on c.id=p.category "
                    + " where reason = 9 "
                    + " and s.sequenceid > ? "
                    + " and s.sequenceid <= ? "
                    + " group by p.category) "
                    + " select * from cte) subquery on s.categoryid = subquery.id "
                    + " set s.deliveriesvalue = subquery.unitcost ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.INT, Datas.INT}, new int[]{0, 1})
            ).exec(startId, endId);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "populate stockperiod breakage stock error");
        }

        //add wastage
        try {
            new PreparedSentence(session,
                    " update stockperiod as s "
                    + " join (with cte as ("
                    + " select "
                    + " c.id as id, "
                    + " sum(units * cost ) as unitcost, "
                    + " sum(units) as units "
                    + " from stockdiary as s "
                    + " join products as p on p.id=s.product "
                    + " join categories as c on c.id=p.category "
                    + " where reason = -9 "
                    + " and s.sequenceid > ? "
                    + " and s.sequenceid <= ? "
                    + " group by p.category) "
                    + " select * from cte) subquery on s.categoryid = subquery.id "
                    + " set s.wastagevalue = subquery.unitcost ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.INT, Datas.INT}, new int[]{0, 1})
            ).exec(startId, endId);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "populate stockperiod wastage stock error");
        }

        // add breakage  
        try {
            new PreparedSentence(session,
                    " update stockperiod as s "
                    + " join (with cte as ("
                    + " select "
                    + " c.id as id, "
                    + " sum(units * cost ) as unitcost, "
                    + " sum(units) as units "
                    + " from stockdiary as s "
                    + " join products as p on p.id=s.product "
                    + " join categories as c on c.id=p.category "
                    + " where reason = -3 "
                    + " and s.sequenceid > ? "
                    + " and s.sequenceid <= ? "
                    + " group by p.category) "
                    + " select * from cte) subquery on s.categoryid = subquery.id "
                    + " set s.breakagevalue = subquery.unitcost ",
                    //   + " s.breakagecount = subquery.units",
                    new SerializerWriteBasicExt(new Datas[]{Datas.INT, Datas.INT}, new int[]{0, 1})
            ).exec(startId, endId);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "populate stockperiod breakage stock error");
        }

        // add purchase  
        try {
            new PreparedSentence(session,
                    " update stockperiod as s "
                    + " join (with cte as ("
                    + " select "
                    + " c.id as id, "
                    + " sum(units * cost ) as unitcost, "
                    + " sum(units) as units "
                    + " from stockdiary as s "
                    + " join products as p on p.id=s.product "
                    + " join categories as c on c.id=p.category "
                    + " where reason = 1 "
                    + " and s.sequenceid > ? "
                    + " and s.sequenceid <= ? "
                    + " group by p.category) "
                    + " select * from cte) subquery on s.categoryid = subquery.id "
                    + " set s.purchaseinvalue = subquery.unitcost ",
                    //  + " s.purchaseincount = subquery.units ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.INT, Datas.INT}, new int[]{0, 1})
            ).exec(startId, endId);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "populate stockperiod purchase stock error");
        }

        // add transfer in  
        try {
            new PreparedSentence(session,
                    " update stockperiod as s "
                    + " join (with cte as ("
                    + " select "
                    + " c.id as id, "
                    + " sum(units * cost ) as unitcost, "
                    + " sum(units) as units "
                    + " from stockdiary as s "
                    + " join products as p on p.id=s.product "
                    + " join categories as c on c.id=p.category "
                    + " where reason = 1000 "
                    + " and s.sequenceid > ? "
                    + " and s.sequenceid <= ? "
                    + " group by p.category) "
                    + " select * from cte) subquery on s.categoryid = subquery.id "
                    + " set s.transfersinvalue = subquery.unitcost  ",
                    //  + " s.transfersincount = subquery.units ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.INT, Datas.INT}, new int[]{0, 1})
            ).exec(startId, endId);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "populate stockperiod purchase stock error");
        }

        // add transfer out  
        try {
            new PreparedSentence(session,
                    " update stockperiod as s "
                    + " join (with cte as ("
                    + " select "
                    + " c.id as id, "
                    + " sum(units * cost ) as unitcost, "
                    + " sum(units) as units "
                    + " from stockdiary as s "
                    + " join products as p on p.id=s.product "
                    + " join categories as c on c.id=p.category "
                    + " where reason = -1000 "
                    + " and s.sequenceid > ? "
                    + " and s.sequenceid <= ? "
                    + " group by p.category) "
                    + " select * from cte) subquery on s.categoryid = subquery.id "
                    + " set s.transfersoutvalue = subquery.unitcost  ",
                    //  + " s.transfersoutcount = subquery.units ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.INT, Datas.INT}, new int[]{0, 1})
            ).exec(startId, endId);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "populate stockperiod purchase stock error");
        }

        // add  supplier returns
        try {
            new PreparedSentence(session,
                    " update stockperiod as s "
                    + " join (with cte as ("
                    + " select "
                    + " c.id as id, "
                    + " sum(units * cost ) as unitcost, "
                    + " sum(units) as units "
                    + " from stockdiary as s "
                    + " join products as p on p.id=s.product "
                    + " join categories as c on c.id=p.category "
                    + " where reason = -10 "
                    + " and s.sequenceid > ? "
                    + " and s.sequenceid <= ? "
                    + " group by p.category) "
                    + " select * from cte) subquery on s.categoryid = subquery.id "
                    + " set s.supplierreturnsvalue = subquery.unitcost  ",
                    //  + " s.supplierreturnscount = subquery.units ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.INT, Datas.INT}, new int[]{0, 1})
            ).exec(startId, endId);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "populate stockperiod supplier returns stock error");
        }

        // add refunds
        try {
            new PreparedSentence(session,
                    " update stockperiod as s "
                    + " join (with cte as ("
                    + " select "
                    + " c.id as id, "
                    + " sum(units * cost ) as unitcost, "
                    + " sum(units) as units "
                    + " from stockdiary as s "
                    + " join products as p on p.id=s.product "
                    + " join categories as c on c.id=p.category "
                    + " where (reason = 2 or reason = 11) "
                    + " and s.sequenceid > ? "
                    + " and s.sequenceid <= ? "
                    + " group by p.category) "
                    + " select * from cte) subquery on s.categoryid = subquery.id "
                    + " set s.refundsvalue = subquery.unitcost  ",
                    //  + " s.refundscount = subquery.units ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.INT, Datas.INT}, new int[]{0, 1})
            ).exec(startId, endId);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "populate stockperiod supplier returns stock error");
        }

        // add business use cost
        try {
            new PreparedSentence(session,
                    " update stockperiod as s "
                    + " join (with cte as ("
                    + " select "
                    + " c.id as id, "
                    + " sum(units * cost ) as unitcost, "
                    + " sum(units) as units "
                    + " from stockdiary as s "
                    + " join products as p on p.id=s.product "
                    + " join categories as c on c.id=p.category "
                    + " where reason = -12 "
                    + " and s.sequenceid > ? "
                    + " and s.sequenceid <= ? "
                    + " group by p.category) "
                    + " select * from cte) subquery on s.categoryid = subquery.id "
                    + " set s.businessusevalue = subquery.unitcost  ",
                    //  + " s.refundscount = subquery.units ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.INT, Datas.INT}, new int[]{0, 1})
            ).exec(startId, endId);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "populate stockperiod supplier returns stock error");
        }

        // add actual sales cost
        try {
            new PreparedSentence(session,
                    " update stockperiod as s "
                    + " join (with cte as ("
                    + " select "
                    + " c.id as id, "
                    + " sum(units * cost ) as unitcost, "
                    + " sum(units) as units "
                    + " from stockdiary as s "
                    + " join products as p on p.id=s.product "
                    + " join categories as c on c.id=p.category "
                    + " where reason = -1 or reason = -99 "
                    + " and s.sequenceid > ? "
                    + " and s.sequenceid <= ? "
                    + " group by p.category) "
                    + " select * from cte) subquery on s.categoryid = subquery.id "
                    + " set s.actualsalescostvalue = abs(subquery.unitcost)  ",
                    //+ " s.actualsalescostcount = abs(subquery.units) ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.INT, Datas.INT}, new int[]{0, 1})
            ).exec(startId, endId);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "populate stockperiod supplier returns stock error");
        }

        // add actual sales retail
        try {
            new PreparedSentence(session,
                    " update stockperiod as s "
                    + " join (with cte as ("
                    + " select "
                    + " c.id as id, "
                    + " sum(units * price ) as unitretail "
                    + " from stockdiary as s "
                    + " join products as p on p.id=s.product "
                    + " join categories as c on c.id=p.category "
                    + " where (reason = -1 or reason = -11) "
                    + " and s.sequenceid > ? "
                    + " and s.sequenceid <= ? "
                    + " group by p.category) "
                    + " select * from cte) subquery on s.categoryid = subquery.id "
                    + " set s.actualsalesretailvalue = abs(subquery.unitretail)  ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.INT, Datas.INT}, new int[]{0, 1})
            ).exec(startId, endId);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "populate stockperiod supplier returns stock error");
        }

        // add stock count data
        try {
            new PreparedSentence(session,
                    " update stockperiod as s "
                    + " join (with cte as ("
                    + " select "
                    + " sc.category as id, "
                    + " sum(sc.count) as count, "
                    + " sum(count * p.averagecost ) as stockvalue "
                    + " from stockcount as sc "
                    + " join products as p on p.id=sc.id "
                    + " join categories as c on c.id=p.category "
                    + " group by sc.category) "
                    + " select * from cte) subquery on s.categoryid = subquery.id "
                    + " set s.physicalstockvalue = abs(subquery.stockvalue)  "
            //  + " s.physicalstockcount = abs(subquery.count) "

            ).exec(startId, endId);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "populate stockperiod supplier returns stock error");
        }

        // add actual sales retailinc tax
        try {
            new PreparedSentence(session,
                    " update stockperiod as s "
                    + " join (with cte as ("
                    + " select "
                    + " c.id as id, "
                    + " sum(units * priceinc ) as unitretail "
                    + " from stockdiary as s "
                    + " join products as p on p.id=s.product "
                    + " join categories as c on c.id=p.category "
                    + " where (reason = -1 or reason = -11) "
                    + " and s.sequenceid > ? "
                    + " and s.sequenceid <= ? "
                    + " group by p.category) "
                    + " select * from cte) subquery on s.categoryid = subquery.id "
                    + " set s.salesincvalue = abs(subquery.unitretail)  ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.INT, Datas.INT}, new int[]{0, 1})
            ).exec(startId, endId);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "populate stockperiod supplier returns stock error");
        }

    }

    public void managePeriodRecord() {
        try {
            new PreparedSentence(session,
                    " update accountperiod set stocksequenceend = "
                    + " (select sequenceid from stockdiary order by sequenceid desc limit 1 ), "
                    + " enddate=(select datenew from stockdiary order by sequenceid desc limit 1) where "
                    + " (select stocksequenceend from stockdiary order by sequenceid desc limit 1 ) = 0"
            ).exec();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "populate acountperiod manage record error");
        }
    }

    public Boolean isManaged() {
        try {
            Object count = new StaticSentence(session,
                    "select count(*) from accountperiod ",
                    null,
                    SerializerReadInteger.INSTANCE
            ).find();
            return (Integer) count != 0;
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get managed period status");
        }
        return false;
    }

    public final void closeAccountPeriod(Integer sequence) throws BasicException {
        Transaction t;
        t = new Transaction(session) {
            @Override
            public Object transact() throws BasicException {
                new PreparedSentence(session,
                        " update stockcurrent as sc "
                        + " join (with cte as ("
                        + " select "
                        + " p.id as id,"
                        + " s.location as location,"
                        + " s.count as count, "
                        + " (s.count * p.averagecost ) as stock"
                        + " from stockcount as s "
                        + " join products as p on p.id=s.id "
                        + " ) select * from cte) "
                        + " subquery on sc.product = subquery.id"
                        + " set sc.units = subquery.count, "
                        + " sc.openingcount = subquery.count, "
                        + " sc.openingvalue = subquery.stock "
                        + " where sc.location = subquery.location  "
                ).exec();

                new PreparedSentence(session,
                        "insert into stock_take_record ("
                        + " accountperiodid, categoryid, categoryname, openingvalue ,"
                        + " deliveriesvalue, wastagevalue, breakagevalue, purchaseinvalue,"
                        + " transfersinvalue, transfersoutvalue, supplierreturnsvalue, refundsvalue, businessusevalue, "
                        + " actualsalescostvalue, actualsalesretailvalue, physicalstockvalue, salesincvalue) "
                        + " select accountperiodid, categoryid, categoryname, openingvalue , "
                        + " deliveriesvalue, wastagevalue, breakagevalue, purchaseinvalue, "
                        + " transfersinvalue, transfersoutvalue, supplierreturnsvalue, refundsvalue, businessusevalue, "
                        + " actualsalescostvalue, actualsalesretailvalue, physicalstockvalue, salesincvalue "
                        + " from stockperiod ").exec();

                new PreparedSentence(session,
                        "call openPeriodRecord()"
                ).exec();

                new PreparedSentence(session,
                        "update accountperiod set closed = true where "
                        + " sequenceid = ? ",
                        SerializerWriteInteger.INSTANCE
                ).exec(sequence);

                new PreparedSentence(session, "delete from stockcount ").exec();

                return null;
            }
        };
        t.execute();
    }

}
