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


package uk.chromis.administration.categories;

import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.*;
import uk.chromis.data.model.Row;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import uk.chromis.administration.KeyedData;
import uk.chromis.data.model.Field;
import uk.chromis.format.Formats;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class CategoryDataLogic {

    protected Session session;
    protected Row CategoryRow;
    private Object m_result;

    protected StaticSentence categoryFieldChecks;

    public CategoryDataLogic() {

        session = SessionFactory.getInstance().getSession();

        CategoryRow = new Row(
                new Field("ID", Datas.STRING, Formats.STRING),
                new Field("NAME", Datas.STRING, Formats.STRING),
                new Field("PARENTID", Datas.STRING, Formats.STRING),
                new Field("IMAGE", Datas.IMAGE, Formats.NULL),
                new Field("CATSHOWNAME", Datas.BOOLEAN, Formats.BOOLEAN),
                new Field("ISAVAILABLE", Datas.BOOLEAN, Formats.BOOLEAN),
                new Field("BUTTONTEXT", Datas.STRING, Formats.STRING),
                new Field("CATORDER", Datas.INT, Formats.INT),
                new Field("AGERESTRICTED", Datas.INT, Formats.INT),
                new Field("SYSTEMOBJECT", Datas.BOOLEAN, Formats.BOOLEAN),
                new Field("SITEGUID", Datas.STRING, Formats.STRING)
        );

        categoryFieldChecks = new StaticSentence(SessionFactory.getInstance().getSession(), "select "
                + " 'name', CAST(count(*) as CHAR(5)) "
                + " from categories "
                + " where name = ? "
                + " and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING
        }), KeyedData.getSerializerRead());

    }

    public ObservableList<CategoryInfoTable> getCategoriesForTableView(String siteGuid) {
        try {
            return new PreparedSentence(session, "select "
                    + " c.id,"
                    + " c.name,"
                    + " p.name, "
                    + " c.catorder,"
                    + " c.agerestricted,"
                    + " c.systemobject,"
                    + " c.siteguid"
                    + " from categories as c"
                    + " left join categories as p on c.parentid=p.id "
                    + " where c.siteguid = ?"
                    + " order by c.name ",
                    SerializerWriteString.INSTANCE,
                    CategoryInfoTable.getSerializerRead()).observablelist(siteGuid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Category list Error");
        }
        return null;
    }

    public ObservableList<CategoryInfoTable> searchByValue(String searchStr, String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " c.id,"
                    + " c.name,"
                    + " p.name, "
                    + " c.catorder,"
                    + " c.agerestricted,"
                    + " c.systemobject,"
                    + " c.siteguid"
                    + " from categories as c"
                    + " left join categories as p on c.parentid=p.id "
                    + " where c.siteguid = ? and "
                    + searchStr,
                    SerializerWriteString.INSTANCE,
                    CategoryInfoTable.getSerializerRead()).observablelist(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get category list Error");
        }
        return null;
    }

    public ObservableList<CategoryInfoTable> getCategoriesForTableView2(String siteguid) {
        ObservableList<CategoryInfoTable> temp = FXCollections.observableArrayList();
        String sql = "select "
                + " c.id,"
                + " c.name,"
                + " p.name, "
                + " c.catorder,"
                + " c.agerestricted,"
                + " c.systemobject,"
                + " c.siteguid"
                + " from categories as c"
                + " left join categories as p on c.parentid=p.id "
                + " where c.siteguid = ?"
                + " order by c.name ";

        try {
            PreparedStatement pstmt = ConnectionFactory.getInstance().getConnection().prepareStatement(sql);
            pstmt.setString(1, siteguid);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                temp.add(new CategoryInfoTable(
                        rs.getString(1), //id
                        rs.getString(2), //name
                        rs.getString(3), //parent name
                        rs.getString(4), //catorder
                        rs.getInt(5), //age
                        rs.getBoolean(6), //systemobject
                        rs.getString(7) //siteguid
                ));
            }
        } catch (SQLException ex) {
            Logger.getLogger(CategoryDataLogic.class.getName()).log(Level.SEVERE, null, ex);
        }
        return temp;
    }

    public final SentenceExec removeCategory() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "delete from categories where id = ? "
                        + " and siteguid = ? ",
                        new SerializerWriteBasicExt(new Datas[]{
                    Datas.STRING, Datas.STRING},
                        new int[]{0, 1})).exec(params);
                return i;
            }
        };
    }

    public List<KeyedData> getAllowedParents(String current, String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " id, "
                    + " name "
                    + " from categories "
                    + " where id != ? and siteguid = ? "
                    + " order by name ",
                    new SerializerWriteBasic(new Datas[]{
                Datas.STRING,
                Datas.STRING}),
                    KeyedData.getSerializerRead()).list(current, siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get categories error");
        }
        return null;
    }

    public List<CategoryInfo> getCategoryList() {
        try {
            return new StaticSentence(session, "select "
                    + "id, "
                    + "name, "
                    + "parentid, "
                    + "image, "
                    + "catshowname, "
                    + "isavailable, "
                    + "buttontext, "
                    + "catorder, "
                    + "agerestricted, "
                    + "systemobject, "
                    + "siteguid "
                    + "from categories "
                    + " order by name", null,
                    CategoryInfo.getSerializerRead()).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get CategoryList error");
        }
        return null;
    }

    public final CategoryInfo getCategory(String id) {
        try {
            return (CategoryInfo) new StaticSentence(session,
                    "select name from categories where id = ? ",
                    SerializerWriteString.INSTANCE,
                    CategoryInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Category error");
        }
        return null;
    }

    public Boolean categoryExists(String catName) {
        try {
            m_result = new StaticSentence(session,
                    "select count(*) from categories "
                    + " where name = ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadInteger.INSTANCE).find(catName);
            return ((Integer) m_result != 0);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get check Exists error");
        }
        return false;
    }

    public final CategoryInfo getCategoryInfo(String id) {
        try {
            return (CategoryInfo) new StaticSentence(SessionFactory.getInstance().getSession(), "select "
                    + "id, "
                    + "name, "
                    + "parentid, "
                    + "image, "
                    + "catshowname, "
                    + "isavailable, "
                    + "buttontext, "
                    + "catorder, "
                    + "agerestricted, "
                    + "systemobject, "
                    + "siteguid "
                    + "from categories where id = ? ",
                    SerializerWriteString.INSTANCE,
                    CategoryInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get CategoryInfo error");
        }
        return null;
    }

    public List<CategoryInfo> searchCategories(String searchStr) {
        try {
            return new PreparedSentence(SessionFactory.getInstance().getSession(), "select "
                    + "id, "
                    + "name, "
                    + "parentid, "
                    + "image, "
                    + "catshowname, "
                    + "isavailable, "
                    + "buttontext, "
                    + "catorder, "
                    + "agerestricted, "
                    + "systemobject, "
                    + "siteguid "
                    + " from categories "
                    + " where name LIKE ? ",
                    SerializerWriteString.INSTANCE,
                    CategoryInfo.getSerializerRead()).list(searchStr);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get search Product error");
        }
        return null;
    }

    public List<KeyedData> getCategoryFieldChecks(String name, String id) {
        try {
            return categoryFieldChecks.list(name, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get catgegoryFieldChecks Data error");
        }
        return null;

    }

    public final Object getCategoryColour(String id, String guid) throws BasicException {
        return new PreparedSentence(session,
                "select colour from categories where id = ? and siteguid = ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING}),
                SerializerReadString.INSTANCE).find(id, guid);
    }

    public final SentenceExec insertCategory() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into categories ("
                        + "id, "
                        + "name, "
                        + "parentid, "
                        + "image, "
                        + "catshowname, "
                        + "isavailable, "
                        + "buttontext, "
                        + "catorder, "
                        + "agerestricted, "
                        + "siteguid "
                        + ") values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        new SerializerWriteBasicExt(CategoryRow.getDatas(), new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 10})).exec(params);
                return i;
            }
        };
    }

    public final SentenceExec insertImportCategory() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into categories ("
                        + "id, "
                        + "name, "
                        + "buttontext, "
                        + "catshowname, "
                        + "siteguid "
                        + ") values (?, ?, ?, ?, ?)",
                        new SerializerWriteBasicExt(new Datas[]{
                    Datas.STRING,
                    Datas.STRING,
                    Datas.STRING,
                    Datas.BOOLEAN,
                    Datas.STRING}, new int[]{0, 1, 2, 3, 4})).exec(params);

                return i;
            }
        };
    }

    public final SentenceExec updateCategory() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "update categories "
                        + "set name = ?, parentid = ?, image = ?, catshowname = ?, isavailable = ?, buttontext = ?, catorder = ?, agerestricted =?, systemobject = ? where id = ? and siteguid = ? ",
                        new SerializerWriteBasicExt(CategoryRow.getDatas(), new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 0, 10})).exec(params);
                return i;
            }
        };
    }

    public String getCategoryID(String name, String siteguid) {
        try {
            return (String) new PreparedSentence(session,
                    " select "
                    + "id "
                    + "from categories "
                    + " where name = ? and siteguid = ? ",
                    new SerializerWriteBasic(new Datas[]{
                Datas.STRING,
                Datas.STRING}),
                    SerializerReadString.INSTANCE).find(name, siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get  Categories error");
        }
        return null;
    }
}
