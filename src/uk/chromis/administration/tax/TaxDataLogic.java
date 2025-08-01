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


package uk.chromis.administration.tax;

import java.util.List;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.*;
import uk.chromis.administration.KeyedData;
import uk.chromis.data.model.Field;
import uk.chromis.data.model.Row;
import uk.chromis.format.Formats;
import uk.chromis.pos.ticket.LineTaxRates;
import uk.chromis.pos.ticket.TaxInfo;

public class TaxDataLogic {

    protected Session session;
    protected Row taxRow;
    protected Row categoryRow;
    protected StaticSentence categoryFieldChecks;
    protected StaticSentence taxFieldChecks;
    protected StaticSentence categoryInsert;
    protected StaticSentence categoryUpdate;

    private Object m_result;
    private Double taxrate;

    public TaxDataLogic() {
        this.session = SessionFactory.getInstance().getSession();

        taxRow = new Row(
                new Field("id", Datas.STRING, Formats.STRING),
                new Field("name", Datas.STRING, Formats.STRING),
                new Field("category", Datas.STRING, Formats.STRING),
                new Field("parentid", Datas.STRING, Formats.STRING),
                new Field("rate", Datas.DOUBLE, Formats.DOUBLE),
                new Field("siteguid", Datas.STRING, Formats.STRING)
        );

        categoryRow = new Row(
                new Field("id", Datas.STRING, Formats.STRING),
                new Field("name", Datas.STRING, Formats.STRING),
                new Field("inuse", Datas.INT, Formats.INT),
                new Field("siteguid", Datas.STRING, Formats.STRING)
        );

        categoryInsert = new StaticSentence(session, "insert into taxcategories (id, name, siteguid) values(?, ?, ?)  ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING
        }));

        categoryUpdate = new StaticSentence(session, "update taxcategories set name= ? where id = ? and siteguid = ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING
        }));

        categoryFieldChecks = new StaticSentence(session, "select "
                + " 'name', CAST(count(*) as CHAR(5)) "
                + " from taxes "
                + " where name = ? "
                + " and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING
        }), KeyedData.getSerializerRead()
        );

        taxFieldChecks = new StaticSentence(session, "select "
                + " 'name', CAST(count(*) as CHAR(5)) "
                + " from taxes "
                + " where name = ? "
                + " and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING
        }), KeyedData.getSerializerRead());
    }

    public List<KeyedData> getTaxFieldChecks(String name, String id) {
        try {
            return categoryFieldChecks.list(name, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get supplierFieldChecks Data error");
        }
        return null;
    }

    public void runSQLQuery(String sqlQuery) {
        try {
            new PreparedSentence(session,
                    sqlQuery).exec();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "runSQLQuery error : " + sqlQuery);
        }
    }

    public Boolean checkExists(String table, String column, String value) {
        try {
            m_result = new StaticSentence(session,
                    "select count(*) from  "
                    + table
                    + " where "
                    + column
                    + " = ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadInteger.INSTANCE).find(value);
            return ((Integer) m_result != 0);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get check Exists error");
        }
        return false;
    }

    public final Double getTaxRate(String taxCategory) {
        try {
            return (Double) new PreparedSentence(session, "select rate from taxes where category = ? ",
                    SerializerWriteString.INSTANCE, SerializerReadDouble.INSTANCE).find(taxCategory);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Tax Rate error");
        }
        return 0.00;
    }

    public List<TaxTableInfo> getTaxes() {
        try {
            return new PreparedSentence(session, "select "
                    + "t.id, "
                    + "t.name, "
                    + "t.category, "
                    + "t.parentid, "
                    + "t.rate, "
                    + "(select name from taxcategories where id = t.category) as categoryname, "
                    + "(select name from taxes where id = t.parentid) as parentname, "
                    + "(select count(*)>0 from taxes as d join taxes as s on d.parentid=s.id where s.id = t.id) as parent, "
                    + "systemobject, "
                    + "t.siteguid "
                    + "from taxes as t ",
                    null,
                    TaxTableInfo.getSerializerRead()).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Taxes error");
        }
        return null;
    }


    /*   Get list of tax records for combobox
    *    Return records with no parentid
    *    This prevents a child becoming a parent
     */
    public List<KeyedData> getAllowedParents(String siteguid) {
        try {
            return new StaticSentence(session, "select "
                    + " id, "
                    + " name "
                    + " from taxes "
                    + " where siteguid = ? "
                    + " and parentid is null ",
                    SerializerWriteString.INSTANCE,
                    KeyedData.getSerializerRead()).list(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Taxes error");
        }
        return null;
    }

    public List<KeyedData> getParents(String current, String siteguid) {
        try {
            return new StaticSentence(session, "select "
                    + " id, "
                    + " name "
                    + " from taxes "
                    + " where name != ? and siteguid = ? "
                    + " and parentid is null ",
                    new SerializerWriteBasic(new Datas[]{
                Datas.STRING,
                Datas.STRING}),
                    KeyedData.getSerializerRead()).list(current, siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Taxes error");
        }
        return null;
    }

    public final List<TaxInfo> getTaxChildrenList(String parent) throws BasicException {
        return new PreparedSentence(session, "select "
                + "id, "
                + "name, "
                + "category, "
                + "custcategory, "
                + "parentid, "
                + "rate, "
                + "ratecascade, "
                + "rateorder, "
                + "if ((select count(a.id) from taxes as a "
                + "join taxes as b on a.id=b.parentid where a.id = t.id)>0, true ,false ) as haschildren, "
                //                + "systemobject, "
                + "siteguid "
                + "from taxes as t "
                + "where parentid = ? ",
                SerializerWriteString.INSTANCE, TaxInfo.getSerializerRead()).list(parent);
    }

    public Boolean hasChildren(String parent) {
        try {
            m_result = new StaticSentence(session,
                    " select count(*) from  "
                    + " taxes "
                    + " where parentid = ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadInteger.INSTANCE).find(parent);
            return ((Integer) m_result != 0);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get check Exists error");
        }
        return false;
    }

    public Boolean isCategoryInUse(String category) {
        try {
            m_result = new StaticSentence(session,
                    " select count(*) "
                    + " from  products "
                    + " where taxcat = ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadInteger.INSTANCE).find(category);
            return ((Integer) m_result != 0);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get check Exists error");
        }
        return false;
    }

    public Boolean isParentCategoryInUse(String category) {
        try {
            m_result = new StaticSentence(session,
                    " select count(*) "
                    + " from  products "
                    + " where taxcat = "
                    + " (select category from taxes where id = ?)",
                    SerializerWriteString.INSTANCE,
                    SerializerReadInteger.INSTANCE).find(category);
            return ((Integer) m_result != 0);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get check Exists error");
        }
        return false;
    }

    public Double getTaxRateForParent(String parentid) {
        try {
            m_result = new StaticSentence(session,
                    " select sum(rate) "
                    + " from  taxes "
                    + " where parentid = ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadDouble.INSTANCE).find(parentid);
            return ((Double) m_result);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get check Exists error");
        }
        return 0.0;

    }

    public TaxTableInfo getTax(String id) {
        try {
            return (TaxTableInfo) new StaticSentence(session, "select "
                    + "t.id, "
                    + "t.name, "
                    + "t.category, "
                    + "t.parentid, "
                    + "t.rate, "
                    + "(select name from taxcategories where id = t.category) as categoryname, "
                    + "(select name from taxes where id = t.parentid) as parentname, "
                    + "(select count(*)>0 from taxes as d join taxes as s on d.parentid=s.id where s.id = t.id) as parent, "
                    + "systemobject, "
                    + "t.siteguid "
                    + "from taxes as t "
                    + "where t.id = ? ",
                    SerializerWriteString.INSTANCE,
                    TaxTableInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Taxes error");
        }
        return null;
    }

    public String getTaxID(String name, String siteguid) {
        try {
            return (String) new PreparedSentence(session,
                    " select "
                    + "category "
                    + "from taxes "
                    + " where name = ? and siteguid = ? ",
                    new SerializerWriteBasic(new Datas[]{
                Datas.STRING,
                Datas.STRING}),
                    SerializerReadString.INSTANCE).find(name, siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Tax Categories error");
        }
        return null;
    }

    public List<TaxCategoryInfo> getTaxCategories() {
        try {
            return new PreparedSentence(session, "select "
                    + "id, "
                    + "name, "
                    + "(select count(*) from products where taxcat = t.id) as inuse, "
                    + "systemobject, "
                    + "siteguid "
                    + "from taxcategories as t ",
                    null,
                    TaxCategoryInfo.getSerializerRead()).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Tax Categories error");
        }
        return null;
    }

    public TaxTableInfo getParentTax(String id, String siteguid) {
        try {
            return (TaxTableInfo) new StaticSentence(session, "select "
                    + "t.id, "
                    + "t.name, "
                    + "t.category, "
                    + "t.parentid, "
                    + "t.rate, "
                    + "(select name from taxcategories where id = t.category) as categoryname, "
                    + "(select name from taxes where id = t.parentid) as parentname, "
                    + "(select count(*)>0 from taxes as d join taxes as s on d.parentid=s.id where s.id = t.id) as parent, "
                    + "systemobject, "
                    + "t.siteguid "
                    + "from taxes as t "
                    + "where t.category = ? and siteguid = ? ",
                    new SerializerWriteBasic(new Datas[]{
                Datas.STRING,
                Datas.STRING}),
                    TaxTableInfo.getSerializerRead()).find(id, siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Taxes error");
        }
        return null;
    }

//    public List<KeyedData> getParents(String siteguid) {
//        try {
//            return new StaticSentence(session, "select "
//                    + " id, "
//                    + " name "
//                    + " from taxes "
//                    + " where siteguid = ? "
//                    + " and parentid is null ",
//                    new SerializerWriteBasic(new Datas[]{
//                Datas.STRING}),
//                    KeyedData.getSerializerRead()).list(siteguid);
//        } catch (BasicException e) {
//            Dialogs.errorAlert(e, "Get Taxes error");
//        }
//        return null;
//    }
    public List<TaxTableInfo> getChildren(String id, String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + "t.id, "
                    + "t.name, "
                    + "t.category, "
                    + "t.parentid, "
                    + "t.rate, "
                    + "(select name from taxcategories where id = t.category) as categoryname, "
                    + "(select name from taxes where id = t.parentid) as parentname, "
                    + "(select count(*)>0 from taxes as d join taxes as s on d.parentid=s.id where s.id = t.id) as parent, "
                    + "systemobject, "
                    + "t.siteguid "
                    + "from taxes as t "
                    + " where t.parentid = ? and siteguid = ?",
                    new SerializerWriteBasic(new Datas[]{
                Datas.STRING,
                Datas.STRING}),
                    TaxTableInfo.getSerializerRead()).list(id, siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Taxes error");
        }
        return null;
    }

    public final SentenceExec taxInsert() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into taxes ("
                        + " id,"
                        + " name,"
                        + " category,"
                        + " parentid,"
                        + " rate,"
                        + " siteguid"
                        + ") values (?, ?, ?, ?, ?, ?)",
                        new SerializerWriteBasicExt(taxRow.getDatas(), new int[]{0, 1, 2, 3, 4, 5})).exec(params);

                Double newRate = (Double) new PreparedSentence(session,
                        " select sum(rate) "
                        + " from  taxes "
                        + " where parentid = ? and siteguid = ? ",
                        new SerializerWriteBasic(new Datas[]{Datas.STRING, Datas.STRING}),
                        SerializerReadDouble.INSTANCE).find((String) values[3], (String) values[5]);

                i = new PreparedSentence(session, "update taxes set "
                        + " rate = ? "
                        + " where id = ? and siteguid = ? ",
                        new SerializerWriteBasic(new Datas[]{
                    Datas.DOUBLE,
                    Datas.STRING,
                    Datas.STRING
                })
                ).exec(newRate, (String) values[3], (String) values[5]);

                return i;
            }
        };
    }

    public final SentenceExec taxUpdate() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "update taxes set "
                        + " name = ?,"
                        + " category = ?,"
                        + " parentid = ?,"
                        + " rate = ? "
                        + " where id = ? and siteguid = ? ",
                        new SerializerWriteBasicExt(taxRow.getDatas(), new int[]{1, 2, 3, 4, 0, 5})
                ).exec(params);

                Double newRate = (Double) new PreparedSentence(session,
                        " select sum(rate) "
                        + " from  taxes "
                        + " where parentid = ? and siteguid = ? ",
                        new SerializerWriteBasic(new Datas[]{Datas.STRING, Datas.STRING}),
                        SerializerReadDouble.INSTANCE).find((String) values[3], (String) values[5]);

                i = new PreparedSentence(session, "update taxes set "
                        + " rate = ? "
                        + " where id = ? and siteguid = ? ",
                        new SerializerWriteBasic(new Datas[]{
                    Datas.DOUBLE,
                    Datas.STRING,
                    Datas.STRING
                })
                ).exec(newRate, (String) values[3], (String) values[5]);

                return i;
            }
        };
    }

    public final SentenceExec updateTaxRate() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "update taxes set "
                        + " rate = ? "
                        + " where id = ? and siteguid = ? ",
                        new SerializerWriteBasic(new Datas[]{
                    Datas.DOUBLE,
                    Datas.STRING,
                    Datas.STRING
                })
                ).exec(params);

                return i;
            }
        };
    }

    public final void taxCategorySave(Object[] params) {
        try {
            if (checkExists("taxcategories", "id", (String) params[0])) {
                categoryUpdate.exec(new Object[]{params[1], params[0], params[2]});
            } else {
                categoryInsert.exec(params);
            }
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get category save error");
        }
    }

    public List<KeyedData> getNotUsedCategories(String current, String siteguid) {
        try {
            return new StaticSentence(session, "select "
                    + " tc.id, "
                    + " tc.name "
                    + " from taxcategories as tc "
                    + " left join taxes as t on t.category=tc.id "
                    + " where t.category is null and tc.siteguid = ?"
                    + " union "
                    + " select id, name "
                    + " from taxcategories "
                    + " where id = ? and siteguid = ? ",
                    new SerializerWriteBasic(new Datas[]{
                Datas.STRING,
                Datas.STRING,
                Datas.STRING}),
                    KeyedData.getSerializerRead()).list(siteguid, current, siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Tax Categories error");
        }
        return null;
    }

    public void removeTax(String id, String siteguid) {
        try {
            new PreparedSentence(session, " delete "
                    + " from taxes "
                    + " where id = ? "
                    + " and siteguid =? ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING}, new int[]{0, 1})).exec(id, siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Delete taxes error");
        }
    }

    public List<TaxTableInfo> searchTax(String searchStr) {
        try {
            return new PreparedSentence(session, "select "
                    + "t.id, "
                    + "t.name, "
                    + "t.category, "
                    + "t.parentid, "
                    + "t.rate, "
                    + "(select name from taxcategories where id = t.category) as categoryname, "
                    + "(select name from taxes where id = t.parentid) as parentname, "
                    + "(select count(*)>0 from taxes as d join taxes as s on d.parentid=s.id where s.id = t.id) as parent, "
                    + "systemobject, "
                    + "t.siteguid "
                    + "from taxes as t "
                    + " where name like ? ",
                    SerializerWriteString.INSTANCE,
                    TaxTableInfo.getSerializerRead()).list(searchStr);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get search Taxes error");
        }
        return null;
    }

    public final List<LineTaxRates> getLineTaxRates(String ticket, int line) throws BasicException {
        return new PreparedSentence(session, "select "
                + " id, line, basetax, basename, linenett, haschildren, childtax1, childtax2, childtax3, "
                + " childtax4, childtax5, childtax6, childtaxrate1, childtaxrate2, childtaxrate3, childtaxrate4, childtaxrate5, childtaxrate6, "
                + " childtaxname1, childtaxname2, childtaxname3, childtaxname4, childtaxname5, childtaxname6 "
                + "from linetaxrates "
                + "where id = ?  and line = ? ",
                new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.INT}, new int[]{0, 1}),
                LineTaxRates.getSerializerRead()).list(ticket, line);
    }

    public final List<LineTaxRates> getLineTaxRates(String ticket) throws BasicException {
        return new PreparedSentence(session, "select "
                + " id, line, basetax, basename, linenett, haschildren, childtax1,  childtax2, childtax3, "
                + " childtax4, childtax5, childtax6, childtaxrate1, childtaxrate2, childtaxrate3, childtaxrate4, childtaxrate5, childtaxrate6, "
                + " childtaxname1, childtaxname2, childtaxname3, childtaxname4, childtaxname5, childtaxname6 "
                + "from linetaxrates "
                + "where id = ? ",
                SerializerWriteString.INSTANCE,
                LineTaxRates.getSerializerRead()).list(ticket);
    }

    public final List<LineTaxRates> getLineTaxRatesByMoney(String money) throws BasicException {
        return new PreparedSentence(session, "select "
                + " id, line, basetax, basename, linenett, haschildren, childtax1,  childtax2, childtax3, "
                + " childtax4, childtax5, childtax6, childtaxrate1, childtaxrate2, childtaxrate3, childtaxrate4, childtaxrate5, childtaxrate6, "
                + " childtaxname1, childtaxname2, childtaxname3, childtaxname4, childtaxname5, childtaxname6 "
                + "from linetaxrates, receipts "
                + "where receipts.money =  ? and linetaxrates.id = receipts.id",
                SerializerWriteString.INSTANCE,
                LineTaxRates.getSerializerRead()).list(money);
    }

    public void refreshProductTaxes(String taxId, String taxCat) {
        if (taxCat == null) {
            try {
                new PreparedSentence(session,
                        "update products SET pricesellinc = pricesell * (1 + (SELECT rate FROM taxes "
                        + " WHERE id = (SELECT parentid FROM taxes WHERE id = ?))) "
                        + " WHERE taxcat = (SELECT category FROM taxes "
                        + " WHERE id = (SELECT parentid FROM taxes WHERE id = ?));",
                        new SerializerWriteBasic(new Datas[]{
                    Datas.STRING,
                    Datas.STRING})
                ).exec(taxId, taxId);
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Update taxes error  ");
            }
        } else {
            try {
                new PreparedSentence(session,
                        "update products SET pricesellinc = pricesell * (1 + (SELECT rate FROM taxes "
                        + " WHERE id = ? )) "
                        + " WHERE taxcat = (SELECT category FROM taxes WHERE id = ? );",
                        new SerializerWriteBasic(new Datas[]{
                    Datas.STRING,
                    Datas.STRING})
                ).exec(taxId, taxId);
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Update taxes error  ");
            }
        }
    }

    public void refreshProductTaxes(String taxId) {
        String categoryId = getTaxCategory(taxId);
        try {
            new PreparedSentence(session,
                    "update products set pricesellinc = pricesell * (1 + (select rate from taxes "
                    + " where category = ? )) "
                    + " where taxcat =  ? ",
                    new SerializerWriteBasic(new Datas[]{
                Datas.STRING,
                Datas.STRING})
            ).exec(categoryId, categoryId);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Update taxes error  ");
        }
    }

    public Boolean hasTaxes(String category) {
        try {
            m_result = new StaticSentence(session,
                    " select count(*) from  "
                    + " taxes "
                    + " where category = ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadInteger.INSTANCE).find(category);
            return ((Integer) m_result != 0);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get check Exists error");
        }
        return false;
    }

    public String getTaxCategory(String taxID) {
        try {
            return (String) new PreparedSentence(session,
                    " select "
                    + "if (parentid is null,category, (select "
                    + "t.category "
                    + "from taxes as t "
                    + "join taxcategories as tc on tc.id = t.category "
                    + "where t.id = (select parentid from taxes where id = ? ))) "
                    + "from taxes "
                    + "where id = ? ",
                    new SerializerWriteBasic(new Datas[]{
                Datas.STRING,
                Datas.STRING}),
                    SerializerReadString.INSTANCE).find(taxID, taxID);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Tax Categories error");
        }
        return null;
    }

//    public List<TaxInfo> getTaxList() throws BasicException {
//        return new PreparedSentence(session, "select "
//                + "id, "
//                + "name, "
//                + "category, "
//                + "custcategory, "
//                + "parentid, "
//                + "rate, "
//                + "ratecascade, "
//                + "rateorder, "
//                + "if ((select count(a.id) from taxes as a "
//                + "join taxes as b on a.id=b.parentid where a.id = t.id)>0, true ,false ) as haschildren, "
//                + "siteguid "
//                + "from taxes as t "
//                + " order by name", null, new SerializerRead() {
//            @Override
//            public Object readValues(DataRead dr) throws BasicException {
//                return new TaxInfo(
//                        dr.getString(1),
//                        dr.getString(2),
//                        dr.getString(3),
//                        dr.getString(4),
//                        dr.getString(5),
//                        dr.getDouble(6),
//                        dr.getBoolean(7),
//                        dr.getInt(8),
//                        dr.getBoolean(9),
//                        dr.getString(10));
//            }
//        }).list();
//    }
//    public final List<TaxInfo> getTaxChildrenList(String parent) throws BasicException {
//        return new PreparedSentence(session, "select "
//                + "id, "
//                + "name, "
//                + "category, "
//                + "custcategory, "
//                + "parentid, "
//                + "rate, "
//                + "ratecascade, "
//                + "rateorder, "
//                + "if ((select count(a.id) from taxes as a "
//                + "join taxes as b on a.id=b.parentid where a.id = t.id)>0, true ,false ) as haschildren, "
//                + "siteguid "
//                + "from taxes as t "
//                + "where parentid = ? ",
//                SerializerWriteString.INSTANCE, new SerializerRead() {
//            @Override
//            public Object readValues(DataRead dr) throws BasicException {
//                return new TaxInfo(
//                        dr.getString(1),
//                        dr.getString(2),
//                        dr.getString(3),
//                        dr.getString(4),
//                        dr.getString(5),
//                        dr.getDouble(6),
//                        dr.getBoolean(7),
//                        dr.getInt(8),
//                        dr.getBoolean(9),
//                        dr.getString(10));
//            }
//        }).list();
//    }
}
