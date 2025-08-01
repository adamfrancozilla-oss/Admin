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


package uk.chromis.administration.utilities;

import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.*;
import java.util.List;
import javafx.scene.control.TableView;
import uk.chromis.administration.KeyedData;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ImportDataLogic {

    protected Session session;
    private Integer i = 1;

    private SentenceFind m_getProductAllFields;
    private SentenceFind m_getProductRefAndCode;
    private SentenceFind m_getProductRefAndName;
    private SentenceFind m_getProductCodeAndName;
    private SentenceFind m_getProductByReference;
    private SentenceFind m_getProductByCode;
    private SentenceFind m_getProductByName;
    protected SerializerRead productIdRead;

    public ImportDataLogic() {
        session = SessionFactory.getInstance().getSession();

        productIdRead = new SerializerRead() {
            @Override
            public String readValues(DataRead dr) throws BasicException {
                return (dr.getString(1));
            }
        };

        m_getProductAllFields = new PreparedSentence(session, "select id from products where reference=? and code=? and name=? and siteguid=?", new SerializerWriteBasic(new Datas[]{Datas.STRING, Datas.STRING, Datas.STRING, Datas.STRING}), productIdRead);

        m_getProductRefAndCode = new PreparedSentence(session, "select id from products where reference=? and code=? and siteguid=?", new SerializerWriteBasic(new Datas[]{Datas.STRING, Datas.STRING, Datas.STRING}), productIdRead);

        m_getProductRefAndName = new PreparedSentence(session, "select id from products where reference=? and name=? and siteguid=?", new SerializerWriteBasic(new Datas[]{Datas.STRING, Datas.STRING, Datas.STRING}), productIdRead);

        m_getProductCodeAndName = new PreparedSentence(session, "select id from products where code=? and name=? and siteguid=?", new SerializerWriteBasic(new Datas[]{Datas.STRING, Datas.STRING, Datas.STRING}), productIdRead);

        m_getProductByReference = new PreparedSentence(session, "select id from products where reference=? and siteguid=?", new SerializerWriteBasic(new Datas[]{Datas.STRING, Datas.STRING}), productIdRead);

        m_getProductByCode = new PreparedSentence(session, "select id from products where code=? and siteguid=?", new SerializerWriteBasic(new Datas[]{Datas.STRING, Datas.STRING}), productIdRead);

        m_getProductByName = new PreparedSentence(session, "select id from products where name=? and siteguid=?", new SerializerWriteBasic(new Datas[]{Datas.STRING, Datas.STRING}), productIdRead);

    }

    public void importRow(String sql, List<KeyedData> importColumns, Object[] params) {
        Connection con = ConnectionFactory.getInstance().getConnection();
        PreparedStatement pstmt;
        try {
            pstmt = con.prepareStatement(sql);
            i = 1;
            importColumns.forEach(c -> {
                final int j = i;
                try {
                    KeyedData tmp = (KeyedData) c;
                    switch (tmp.getName()) {
                        case "String":
                            pstmt.setString(j, (String) params[j - 1]);
                            break;
                        case "Double":
                            pstmt.setDouble(j, (Double) params[j - 1]);
                            break;
                        case "Boolean":
                            pstmt.setBoolean(j, (Boolean) params[j - 1]);
                            break;
                        case "Integer":
                            pstmt.setInt(j, (Integer) params[j - 1]);
                            break;
                    }
                    i++;
                } catch (SQLException ex) {
                    Logger.getLogger(ImportDataLogic.class.getName()).log(Level.SEVERE, null, ex);
                }

            });
            pstmt.executeUpdate();
            //add barcode into tables
        } catch (SQLException ex) {
            Logger.getLogger(ImportDataLogic.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public String getSiteGUID() {
        try {
            return new StaticSentence(session,
                    "select guid from  siteguid ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadString.INSTANCE).find().toString();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get siteGUID error");
        }
        return null;
    }

    public List<String> getProfileList(String table) {
        try {
            return new PreparedSentence(session, "select "
                    + " distinct(profilename) "
                    + " from importprofiles "
                    + " where targettable = ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadString.INSTANCE).list(table);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get import field list Error");
        }
        return null;
    }

    public List<ImportMappingInfo> getProfileMappingDetails(String profile) {
        try {
            return new PreparedSentence(session, "select "
                    + " targettable, "
                    + " source, "
                    + " target, "
                    + " commonname, "
                    + " datatype, "
                    + " columnindex "
                    + " from importprofiles "
                    + " where profilename = ? ",
                    SerializerWriteString.INSTANCE,
                    ImportMappingInfo.getSerializerRead()).list(profile);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get import field list Error");
        }
        return null;
    }

    public final SentenceExec saveImportProfiles() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                TableView mappings = (TableView) values[1];
                int i = 0;
                mappings.getItems().forEach(m -> {
                    try {
                        ImportMappingInfo mapped = (ImportMappingInfo) m;
                        new PreparedSentence(session, "insert into"
                                + " importprofiles ("
                                + " profilename, "
                                + " targettable, "
                                + " source, "
                                + " target, "
                                + " commonname, "
                                + " datatype, "
                                + " columnindex )"
                                + " values (?, ?, ?, ?, ?, ?, ?)  ",
                                new SerializerWriteBasic(new Datas[]{
                            Datas.STRING,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.INT
                        })).exec(values[0], mapped.getTableName(), mapped.getSource(), mapped.getTarget(), mapped.getCommonname(), mapped.getDatatype(), mapped.getColumnIndex());
                    } catch (BasicException ex) {

                    }
                });
                return i;
            }
        };
    }

    public void removeProfile(String profilename) throws BasicException {
        new PreparedSentence(session, " delete from importprofiles where profilename = ? ",
                SerializerWriteString.INSTANCE).exec(profilename);
    }

    public List<TableMappingInfo> getTableMappingDetails(String table) {
        try {
            return new PreparedSentence(session, "select "
                    + " targettable, "
                    + " target, "
                    + " commonname, "
                    + " datatype, "
                    + " columnindex "
                    + " from importmappings "
                    + " where targettable = ? "
                    + " order by commonname ",
                    SerializerWriteString.INSTANCE,
                    TableMappingInfo.getSerializerRead()).list(table);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get import field list Error");
        }
        return null;
    }

    public List<KeyedData> getKeyedData(String sql) {
        try {
            return new StaticSentence(session, sql,
                    null,
                    KeyedData.getSerializerRead()).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Keyed Data error");
        }
        return null;
    }

    public final String getProductRecordType(Object[] myProduct) throws BasicException {
        //check any of these fields are blank, return if that is the case
        if (myProduct[0].toString().isBlank()) {
            return "Reference Data Error, no data supplied";
        }
        if (myProduct[1].toString().isBlank()) {
            return "Barcode Data Error, no data supplied";
        }
        if (myProduct[2].toString().isBlank()) {
            return "Product Name Error, no name supplied";
        }
        // check if the product exist with all the details, if so return product ID
        if (m_getProductAllFields.find(myProduct) != null) {
            return m_getProductAllFields.find(myProduct).toString();
        }
        // check if the product exists with matching reference and code, but a different name
        if (m_getProductRefAndCode.find(myProduct[0], myProduct[1], myProduct[3]) != null) {
            return "Product Name Error, name does not match code and reference";
        }

        if (m_getProductRefAndName.find(myProduct[0], myProduct[2], myProduct[3]) != null) {
            return "Product Barcode Error";
        }

        if (m_getProductCodeAndName.find(myProduct[1], myProduct[2], myProduct[3]) != null) {
            return "Product Reference Error";
        }

        if (m_getProductByReference.find(myProduct[0], myProduct[3]) != null) {
            return "Duplicate Reference found Error.";
        }

        if (m_getProductByCode.find(myProduct[1], myProduct[3]) != null) {
            return "Duplicate Barcode found Error.";
        }

        if (m_getProductByName.find(myProduct[2], myProduct[3]) != null) {
            return "Duplicate Description found Error.";
        }

        return "new";
    }

}
