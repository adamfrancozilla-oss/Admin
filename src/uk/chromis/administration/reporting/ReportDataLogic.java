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
package uk.chromis.administration.reporting;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.*;
import javafx.collections.ObservableList;
import uk.chromis.administration.KeyedData;
import uk.chromis.data.model.Field;
import uk.chromis.data.model.Row;
import uk.chromis.format.Formats;

public class ReportDataLogic {

    protected Session session;
    protected Row queryRow;
    protected Row reportRow;
    protected StaticSentence queryFieldChecks;
    protected StaticSentence reportFieldChecks;
    protected SentenceFind uniqueOrder;
    protected Boolean newParam = false;

    public ReportDataLogic() {

        session = SessionFactory.getInstance().getSession();

        queryRow = new Row(
                new Field("id", Datas.STRING, Formats.STRING),
                new Field("section_name", Datas.STRING, Formats.STRING),
                new Field("report_id", Datas.STRING, Formats.STRING),
                new Field("query_name", Datas.STRING, Formats.STRING),
                new Field("report_query", Datas.STRING, Formats.STRING)
        );

        reportRow = new Row(
                new Field("id", Datas.STRING, Formats.STRING),
                new Field("report_section", Datas.STRING, Formats.STRING),
                new Field("report_title", Datas.STRING, Formats.STRING),
                new Field("report_file", Datas.STRING, Formats.STRING),
                new Field("report_search", Datas.BOOLEAN, Formats.BOOLEAN),
                new Field("report_dates", Datas.BOOLEAN, Formats.BOOLEAN),
                new Field("report_category", Datas.BOOLEAN, Formats.BOOLEAN),
                new Field("report_location", Datas.BOOLEAN, Formats.BOOLEAN)
        );

        queryFieldChecks = new StaticSentence(session, "select "
                + " 'query_name', CAST(count(*) as CHAR(5)) "
                + " from custom_report_search "
                + " where query_name = ? "
                + " and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING
        }), KeyedData.getSerializerRead());

        reportFieldChecks = new StaticSentence(session, "select "
                + " 'report_title', CAST(count(*) as CHAR(5)) "
                + " from report_definition "
                + " where report_title = ? "
                + " and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING
        }), KeyedData.getSerializerRead());

    }

    public ObservableList<ReportDefinitionInfo> getAllReports(String section) {
        try {
            return new PreparedSentence(session, "select "
                    + " id,"
                    + " report_section,"
                    + " report_title,"
                    + " report_file, "
                    + " report_search,"
                    + " report_dates,"
                    + " report_category,"
                    + " report_location, "
                    + " report_stocktake "
                    + " from report_definition "
                    + " where report_section = ? "
                    + " and report_active = true "
                    + " order by report_title ",
                    SerializerWriteString.INSTANCE,
                    ReportDefinitionInfo.getSerializerRead()).observablelist(section);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Report list Error");
        }
        return null;
    }

    public ObservableList<ReportDefinitionInfo> getAllReports() {
        try {
            return new PreparedSentence(session, "select "
                    + " id,"
                    + " report_section,"
                    + " report_title,"
                    + " report_file, "
                    + " report_search,"
                    + " report_dates,"
                    + " report_category,"
                    + " report_location, "
                    + " report_stocktake "
                    + " from report_definition "
                    + " where report_active = true "
                    + " order by report_title ",
                    null,
                    ReportDefinitionInfo.getSerializerRead()).observablelist();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Report list Error");
        }
        return null;
    }

    public List<String> getSubReports() {
        try {
            return new PreparedSentence(session, "select "
                    + " distinct "
                    + " report_section "
                    + " from report_definition "
                    + " where report_active = true "
                    + " order by report_section ",
                    null,
                    SerializerReadString.INSTANCE).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Sub Report list Error");
        }
        return null;
    }

    public ObservableList<ReportDefinitionInfo> getCustomAllReports(String section) {
        try {
            return new PreparedSentence(session, "select "
                    + " id,"
                    + " report_section,"
                    + " report_title,"
                    + " report_file, "
                    + " report_search,"
                    + " report_dates,"
                    + " report_category,"
                    + " report_location, "
                    + " report_stocktake "
                    + " from report_definition "
                    + " where report_section = ? "
                    + " and report_active = true "
                    + " and report_search = true "
                    + " order by report_title ",
                    SerializerWriteString.INSTANCE,
                    ReportDefinitionInfo.getSerializerRead()).observablelist(section);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Report list Error");
        }
        return null;
    }

    public List<String> getCustomSubReports() {
        try {
            return new PreparedSentence(session, "select "
                    + " distinct "
                    + " report_section "
                    + " from report_definition "
                    + " where report_active = true "
                    + " and report_search = true "
                    + " order by report_section ",
                    null,
                    SerializerReadString.INSTANCE).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Sub Report list Error");
        }
        return null;
    }

    public HashSet<String> refreshReports(String role) {
        byte[] reports = null;
        try {
            reports = (byte[]) new StaticSentence(session, "select "
                    + " reports "
                    + " from "
                    + " roles where id = ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadBytes.INSTANCE).find(role);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Sub Report list Error");
        }

        if (reports != null) {
            try {
                ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(reports));
                ArrayList<String> list = (ArrayList<String>) ois.readObject();
                HashSet<String> reportList = new HashSet<String>();
                for (Object o : list) {
                    reportList.add((String) o);
                }
                return reportList;
            } catch (IOException | ClassNotFoundException ex) {
                Logger.getLogger(ReportDataLogic.class.getName()).log(Level.SEVERE, null, ex);
            }
        }

        return new HashSet();
    }

    public List<String> getSubReports(HashSet<String> list) {
        StringBuilder inClause = new StringBuilder();
        newParam = false;

        list.forEach(t -> {
            if (newParam) {
                inClause.append(",");
            }
            inClause.append("'");
            inClause.append(t);
            inClause.append("'");
            newParam = true;
        });

        try {
            return new PreparedSentence(session, "select "
                    + " distinct "
                    + " report_section "
                    + " from report_definition "
                    + " where report_active = true "
                    + " and id in ("
                    + inClause.toString()
                    + " ) "
                    + " order by report_section ",
                    null,
                    SerializerReadString.INSTANCE).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Sub Report list Error");
        }
        return null;
    }

    public ObservableList<ReportDefinitionInfo> getAllReports(String section, HashSet<String> list) {
        StringBuilder inClause = new StringBuilder();
        newParam = false;

        list.forEach(t -> {
            if (newParam) {
                inClause.append(",");
            }
            inClause.append("'");
            inClause.append(t);
            inClause.append("'");
            newParam = true;
        });
        try {
            return new PreparedSentence(session, "select "
                    + " id,"
                    + " report_section,"
                    + " report_title,"
                    + " report_file, "
                    + " report_search,"
                    + " report_dates,"
                    + " report_category,"
                    + " report_location, "
                    + " report_stocktake "
                    + " from report_definition "
                    + " where report_section = ? "
                    + " and id in ("
                    + inClause.toString()
                    + " ) "
                    + " and report_active = true "
                    + " order by report_title ",
                    SerializerWriteString.INSTANCE,
                    ReportDefinitionInfo.getSerializerRead()).observablelist(section);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Report list Error");
        }
        return null;
    }

    public final ReportDefinitionInfo getReport(String id) {
        try {
            return (ReportDefinitionInfo) new StaticSentence(session, "select "
                    + " id,"
                    + " report_section, "
                    + " report_title, "
                    + " report_file, "
                    + " report_search,"
                    + " report_dates,"
                    + " report_category,"
                    + " report_location, "
                    + " report_stocktake "
                    + " from report_definition"
                    + " where id = ? ",
                    SerializerWriteString.INSTANCE,
                    ReportDefinitionInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get report error");
        }
        return null;
    }

    public ObservableList<QueryDefinitionInfo> getAllCustomQueries(String section) {
        try {
            return new PreparedSentence(session, "select "
                    + " c.id,"
                    + " section_name, "
                    + " report_id, "
                    + " r.report_title, "
                    + " query_name, "
                    + " report_query "
                    + " from custom_report_search as c "
                    + " join report_definition as r on r.id=c.report_id "
                    + " where section_name = ? "
                    + " order by query_name ",
                    SerializerWriteString.INSTANCE,
                    QueryDefinitionInfo.getSerializerRead()).observablelist(section);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Report Query list Error");
        }
        return null;
    }

    public ObservableList<QueryDefinitionInfo> getAllQueries() {
        try {
            return new PreparedSentence(session, "select "
                    + " c.id,"
                    + " section_name, "
                    + " report_id, "
                    + " r.report_title, "
                    + " query_name, "
                    + " report_query "
                    + " from custom_report_search as c "
                    + " join report_definition as r on r.id=c.report_id "
                    + " order by query_name ",
                    null,
                    QueryDefinitionInfo.getSerializerRead()).observablelist();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Report Query list Error");
        }
        return null;
    }

    public String getCustomQueryString(String reportid) {
        try {
            return new PreparedSentence(session, "select "
                    + " report_query "
                    + " from custom_report_search "
                    + " where id = ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadString.INSTANCE).find(reportid).toString();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get custom query string list Error");
        }
        return null;
    }

    public String getSiteGUID() {
        try {
            return new StaticSentence(session,
                    "select guid from siteguid ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadString.INSTANCE).find().toString();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get siteGUID error");
        }
        return null;
    }

    public final QueryDefinitionInfo getCustomQuery(String id) {
        try {
            return (QueryDefinitionInfo) new StaticSentence(session, "select "
                    + " c.id,"
                    + " section_name,"
                    + " report_id,"
                    + " r.report_title, "
                    + " query_name, "
                    + " report_query "
                    + " from custom_report_search as c "
                    + " join report_definition as r on r.id=c.report_id "
                    + " where c.id = ? ",
                    SerializerWriteString.INSTANCE,
                    QueryDefinitionInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get report error");
        }
        return null;
    }

    public void removeCustomQuery(String id) throws BasicException {
        new PreparedSentence(session, "delete from custom_report_search where id ='"
                + id + "'", null).exec();
    }

    public final SentenceExec customQueryInsert() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into custom_report_search ("
                        + " id,"
                        + " section_name,"
                        + " report_id,"
                        + " query_name,"
                        + " report_query"
                        + ") values (?, ?, ?, ?, ?)",
                        new SerializerWriteBasicExt(queryRow.getDatas(), new int[]{0, 1, 2, 3, 4})).exec(params);
                return i;
            }
        };
    }

    public final SentenceExec customQueryUpdate() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "update custom_report_search set "
                        + " section_name = ?,"
                        + " report_id = ?,"
                        + " query_name = ?,"
                        + " report_query = ?"
                        + " where id = ? ",
                        new SerializerWriteBasicExt(queryRow.getDatas(), new int[]{1, 2, 3, 4, 0})
                ).exec(params);

                return i;
            }
        };
    }

    public final SentenceExec reportInsert() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into report_definition ("
                        + " id,"
                        + " report_section, "
                        + " report_title, "
                        + " report_file, "
                        + " report_search, "
                        + " report_dates, "
                        + " report_category, "
                        + " report_location "
                        + ") values (?, ?, ?, ?, ?, ?, ?, ?)",
                        new SerializerWriteBasicExt(reportRow.getDatas(), new int[]{0, 1, 2, 3, 4, 5, 6, 7})).exec(params);
                return i;
            }
        };
    }

    public final SentenceExec reportUpdate() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "update report_definition "
                        + " report_section = ?, "
                        + " report_title = ?, "
                        + " report_file = ?, "
                        + " report_search = ?, "
                        + " report_dates = ?, "
                        + " report_category = ?, "
                        + " report_location = ? "
                        + " where id = ? ",
                        new SerializerWriteBasicExt(reportRow.getDatas(), new int[]{1, 2, 3, 4, 5, 6, 7, 0})
                ).exec(params);

                return i;
            }
        };
    }

    public List<KeyedData> getQueryFieldChecks(String name, String id) {//throws BasicException {
        try {
            return queryFieldChecks.list(name, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get queryFieldChecks Data error");
        }
        return null;
    }

    public List<KeyedData> getReportFieldChecks(String name, String id) {//throws BasicException {
        try {
            return reportFieldChecks.list(name, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get reportFieldChecks Data error");
        }
        return null;
    }

    public final String getNextCustomReportIndex() throws BasicException {
        Integer id = (Integer) session.DB.getSequenceSentence(session, "custom_report").find();
        return String.format("%03d", id);
    }

    public List<WaiterReportInfo> getWaiterSales(Date startDate, Date endDate) {
        try {
            return new PreparedSentence(session, "select"
                    + " t.id,"
                    + " t.ticketid,"
                    + " r.datenew,"
                    + " p.name,"
                    + " pd.name,"
                    + " tl.units,"
                    + " (tl.soldprice * tl.units) as soldprice ,"
                    + " tl.soldpriceexc,"
                    + " tl.attributes"
                    + " from tickets as t"
                    + " join ticketlines as tl on t.id = tl.ticket"
                    + " join people as p on t.ticketowner=p.id"
                    + " join products as pd on tl.product=pd.id"
                    + " join receipts as r on r.id = t.id"
                    + " where t.tickettype=0 "
                    + " and (r.datenew between ? and ?)",
                    new SerializerWriteBasic(new Datas[]{
                Datas.TIMESTAMP,
                Datas.TIMESTAMP
            }),
                    WaiterReportInfo.getSerializerRead()).list(startDate, endDate);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Sub Report list Error");
        }
        return null;
    }

    public int truncateTable(String table){
        try {
            return new StaticSentence(session,
                    "truncate " + table,
                    null).exec();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "truncate error");
        } 
        return 0;
    }
    
     public final SentenceExec waiterReportInsert() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
               // Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into waiterreport ("
                        + " id,"
                        + " ticketid, "
                        + " transactiondate, "
                        + " waiter, "
                        + " product, "
                        + " units, "
                        + " soldInc, "
                        + " soldExcl, "
                        + " kitchenSent"
                        + ") values (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        new SerializerWriteBasicExt(new Datas[]{
                        Datas.STRING, Datas.INT, Datas.TIMESTAMP,
                        Datas.STRING, Datas.STRING, Datas.DOUBLE,
                        Datas.DOUBLE, Datas.DOUBLE, Datas.BOOLEAN}, new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8})).exec(params);
                return i;
            }
        };
    }   
    
}
