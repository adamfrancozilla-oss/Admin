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
package uk.chromis.administration.roles;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import uk.chromis.data.loader.*;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.users.UserData;
import uk.chromis.basic.BasicException;
import uk.chromis.administration.KeyedData;

public class RolesDataLogic {

    protected Session session;
    protected SentenceList m_sectionList;
    protected SerializerRead singleRead;
    protected SentenceFind m_roleID;
    protected SentenceFind m_roleName;
    protected StaticSentence roleFieldChecks;
    protected StaticSentence dbPermissionsFieldChecks;

    public RolesDataLogic() {
        this.session = SessionFactory.getInstance().getSession();

        m_sectionList = new StaticSentence(session, "select distinct section from dbpermissions order by section",
                SerializerWriteString.INSTANCE, SerializerReadString.INSTANCE);

        m_roleID = new StaticSentence(session, "select id from roles where name = ? ",
                SerializerWriteString.INSTANCE,
                SerializerReadString.INSTANCE);

        m_roleName = new StaticSentence(session, "select name from roles where id = ? ",
                SerializerWriteString.INSTANCE,
                SerializerReadString.INSTANCE);

        singleRead = new SerializerRead() {
            @Override
            public String readValues(DataRead dr) throws BasicException {
                return (dr.getString(1));
            }
        };

        roleFieldChecks = new StaticSentence(session, "select "
                + " 'name', cast(count(*) as char(5)) "
                + " from roles "
                + " where name = ? "
                + " and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,}), KeyedData.getSerializerRead());

        dbPermissionsFieldChecks = new StaticSentence(session, "select "
                + " 'classname', cast(count(*) as char(5)) "
                + " from dbpermissions "
                + " where classname = ? "
                + " and siteguid = ? "
                + " union all "
                + " select "
                + " 'displayname', cast(count(*) as char(5)) "
                + " from dbpermissions "
                + " where displayname = ? "
                + " and siteguid = ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING}), KeyedData.getSerializerRead());

    }

    public List<RoleInfo> getRolesList() {
        try {
            return new StaticSentence(session, "select "
                    + "id, name, rightslevel, siteguid "
                    + " from roles "
                    + " order by name ",
                    null, RoleInfo.getSerializerRead()).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get CategoryList error");
        }
        return null;
    }

    public List<RoleInfo> getRolesList(Integer rightsLevel) {
        try {
            return new StaticSentence(session, "select "
                    + "id, name, rightslevel, siteguid "
                    + " from roles "
                    + " where rightslevel < ? "
                    + " order by name ",
                    SerializerWriteInteger.INSTANCE, RoleInfo.getSerializerRead()).list(rightsLevel);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get CategoryList error");
        }
        return null;
    }

    public List<KeyedData> getDbPermissionsFieldChecks(String name, String displayname, String id) {//throws BasicException {
        try {
            return dbPermissionsFieldChecks.list(name, id, displayname, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get dbPermissionsFieldChecks Data error");
        }
        return null;

    }

    public final List<DBPermissionsInfo> getCustomdbPermissions() throws BasicException {
        return new PreparedSentence(session, "select "
                + "classname, "
                + "section, "
                + "displayname, "
                + "description, "
                + "siteguid "
                + // "from dbpermissions where siteguid = ? " +
                "from dbpermissions "
                + "where userdefined = true "
                + "order by displayname",
                //SerializerWriteString.INSTANCE, DBPermissionsInfo.getSerializerRead()).list(siteGuid);
                null, DBPermissionsInfo.getSerializerRead()).list();
    }

    public final List<DBPermissionsInfo> getDbPermissions(Integer rightslevel) throws BasicException {
        return new PreparedSentence(session, "select "
                + "classname, "
                + "section, "
                + "displayname, "
                + "description, "
                + "siteguid "
                + // "from dbpermissions where siteguid = ? " +
                "from dbpermissions "
                + "where rightslevel <= ? "
                + "and classname != 'access.productheld' "
                + "and classname != 'button.taxexemption' "
                + "order by displayname",
                SerializerWriteInteger.INSTANCE, DBPermissionsInfo.getSerializerRead()).list(rightslevel);
    }

    public final List<DBPermissionsInfo> getAlldbPermissions() throws BasicException {
        return new PreparedSentence(session, "select "
                + "classname, "
                + "section, "
                + "displayname, "
                + "description, "
                + "siteguid "
                + // "from dbpermissions where siteguid = ? " +
                "from dbpermissions "
                + "where classname != 'access.productheld' "
                + "and classname != 'button.taxexemption' "
                + "order by displayname",
                //SerializerWriteString.INSTANCE, DBPermissionsInfo.getSerializerRead()).list(siteGuid);
                null, DBPermissionsInfo.getSerializerRead()).list();
    }

    public final List<String> getSectionsList() throws BasicException {
        return m_sectionList.list();
    }

    public final SentenceExec insertUser() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into people ("
                        + UserData.fieldList()
                        + ") values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        new SerializerWriteBasicExt(UserData.getRecordRow().getDatas(), new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10})).exec(params);
                return i;
            }
        };
    }

    public final SentenceExec updateUser() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "update people "
                        + "set name = ?, apppassword = ?, card = ?, role = ?,  visible = ?, image = ? where id = ? and siteguid = ? ",
                        new SerializerWriteBasicExt(UserData.getRecordRow().getDatas(), new int[]{1, 2, 3, 4, 5, 6, 0, 7})).exec(params);
                return i;
            }
        };
    }

    public final RoleInfo getRoleInfo(String id) {
        try {
            return (RoleInfo) new StaticSentence(session, "select "
                    + "id, name, rightslevel, siteguid "
                    + " from roles where id = ? ",
                    SerializerWriteString.INSTANCE,
                    RoleInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get UserRoleInfo error");
        }
        return null;
    }

    public List<KeyedData> getRoleFieldChecks(String name, String id) {//throws BasicException {
        try {
            return roleFieldChecks.list(name, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get roleFieldChecks Data error");
        }
        return null;

    }

    public final SentenceExec insertRole() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into roles ("
                        + RoleData.fieldList()
                        + ") values (?, ?, ?, ?, ?, ?)",
                        new SerializerWriteBasicExt(RoleData.getRecordRow().getDatas(), new int[]{0, 1, 2, 3, 4, 5})).exec(params);
                return i;
            }
        };
    }

    public final SentenceExec updateRole() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "update roles "
                        + "set name = ?, permissions = ?,  reports = ?, rightslevel = ? where id = ? and siteguid = ? ",
                        new SerializerWriteBasicExt(RoleData.getRecordRow().getDatas(), new int[]{1, 2, 3, 4, 0, 5})).exec(params);
                return i;
            }
        };
    }

    public final SentenceExec insertDbPermission() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into dbpermissions ("
                        + DbPermissionsData.fieldList()
                        + ") values (?, ?, ?, ?, ?, ?)",
                        new SerializerWriteBasicExt(DbPermissionsData.getRecordRow().getDatas(), new int[]{0, 1, 2, 3, 4, 5})).exec(params);
                return i;
            }
        };
    }

    public final HashSet<String> getNewPermissions(String id) throws BasicException, IOException, ClassNotFoundException, SQLException {
        HashSet set = new HashSet();
        PreparedStatement pstmt = ConnectionFactory.getInstance().getConnection().prepareStatement("select * from roles where id = ? ");
        pstmt.setString(1, id);
        ResultSet rs = pstmt.executeQuery();
        while (rs.next()) {
            ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(rs.getBytes("permissions")));
            ArrayList<Object> list = (ArrayList<Object>) ois.readObject();
            for (Object o : list) {
                set.add((String) o);
            }
        }
        return set;
    }

    public final HashSet<String> getReportPermissions(String id) throws BasicException, IOException, ClassNotFoundException, SQLException {
        HashSet set = new HashSet();
        PreparedStatement pstmt = ConnectionFactory.getInstance().getConnection().prepareStatement("select * from roles where id = ? ");
        pstmt.setString(1, id);
        ResultSet rs = pstmt.executeQuery();
        while (rs.next()) {
            if (rs.getBytes("reports") != null) {
                ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(rs.getBytes("reports")));
                ArrayList<Object> list = (ArrayList<Object>) ois.readObject();
                for (Object o : list) {
                    set.add((String) o);
                }
            }
        }
        return set;
    }

    public final String getRoleID(String roleName) throws BasicException {
        return m_roleID.find(roleName).toString();
    }

    public final String getRoleName(String id) throws BasicException {
        return m_roleName.find(id).toString();
    }

    public void removeRecord(String sqlQuery, Object[] params) throws BasicException {
        new PreparedSentence(session,
                sqlQuery,
                new SerializerWriteBasicExt(new Datas[]{
            Datas.STRING,
            Datas.STRING}, new int[]{0, 1})).exec(params);
    }

    public void removeCustomRecord(String sqlQuery, Object[] params) throws BasicException {
        new PreparedSentence(session,
                sqlQuery,
                new SerializerWriteBasicExt(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING}, new int[]{0, 1, 2})).exec(params);
    }

    public List<RoleInfo> searchRoles(String searchStr) {
        try {
            return new PreparedSentence(session, "select "
                    + " id,"
                    + " name,"
                    + " rightslevel, "
                    + " siteguid "
                    + " from roles "
                    + " where name like ? ",
                    SerializerWriteString.INSTANCE,
                    RoleInfo.getSerializerRead()).list(searchStr);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get search Roles error");
        }
        return null;
    }

}
