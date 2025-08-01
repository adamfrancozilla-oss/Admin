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


package uk.chromis.administration.locations;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.*;
import uk.chromis.data.model.Row;
import uk.chromis.administration.KeyedData;
import uk.chromis.data.model.Field;
import uk.chromis.format.Formats;

public class LocationDataLogic {

    protected Session session;
    protected Connection connection;
    protected Row warehouseRow;
    protected StaticSentence warehouseFieldChecks;
    protected SentenceFind uniqueOrder;

    public LocationDataLogic() {
        session = SessionFactory.getInstance().getSession();
        connection = ConnectionFactory.getInstance().getConnection();

        warehouseRow = new Row(
                new Field("id", Datas.STRING, Formats.STRING),
                new Field("name", Datas.STRING, Formats.STRING),
                new Field("description", Datas.STRING, Formats.STRING),
                new Field("address", Datas.STRING, Formats.STRING),
                new Field("defaultlocation", Datas.BOOLEAN, Formats.BOOLEAN),
                new Field("siteguid", Datas.STRING, Formats.STRING)
        );

        warehouseFieldChecks = new StaticSentence(session, "select "
                + " 'name', CAST(count(*) as CHAR(5)) "
                + " from locations "
                + " where name = ? "
                + " and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING
        }), KeyedData.getSerializerRead());
    }

    public Integer getWarehouseCount(String localguid) {
        return getWarehouseList(localguid).size();
    }

    public String getLocationID(String name, String siteguid) {
        try {
            return (String) new PreparedSentence(session,
                    " select "
                    + "id "
                    + "from locations "
                    + " where name = ? and siteguid = ? ",
                    new SerializerWriteBasic(new Datas[]{
                Datas.STRING,
                Datas.STRING}),
                    SerializerReadString.INSTANCE).find(name, siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Locations error");
        }
        return null;
    }

    public ObservableList<LocationInfo> getWarehouseList(String siteguid) {
        ObservableList<LocationInfo> temp = FXCollections.observableArrayList();
        String sql = "select "
                + " id,"
                + " name,"
                + " description,"
                + " address, "
                + " defaultlocation, "
                + " systemobject, "
                + " siteguid "
                + " from locations "
                + " where siteguid = ? "
                + " order by name ";
        try {
            PreparedStatement pstmt = connection.prepareStatement(sql);
            pstmt.setString(1, siteguid);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                temp.add(new LocationInfo(
                        rs.getString(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getBoolean(5),
                        rs.getBoolean(6),
                        rs.getString(7)
                ));
            }
        } catch (SQLException ex) {
            return null;
        }
        return temp;
    }

    public ObservableList<LocationInfo> searchWarehouses(String searchStr) {
        ObservableList<LocationInfo> temp = FXCollections.observableArrayList();
        String sql = "select "
                + " id,"
                + " name,"
                + " description,"
                + " address, "
                + " defaultlocation, "
                + " systemobject, "
                + " siteguid "
                + " from locations "
                + " where siteguid = ? "
                + " and "
                + searchStr
                + " order by name ";
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                temp.add(new LocationInfo(
                        rs.getString(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getBoolean(5),
                        rs.getBoolean(6),
                        rs.getString(7)
                ));
            }
        } catch (SQLException ex) {
            return null;
        }
        return temp;
    }

    public final LocationInfo getWarehouse(String id) {
        try {
            return (LocationInfo) new StaticSentence(session, "select "
                    + " id,"
                    + " name,"
                    + " description,"
                    + " address, "
                    + " defaultlocation, "
                    + " systemobject, "
                    + " siteguid "
                    + " from locations "
                    + " where id = ?",
                    SerializerWriteString.INSTANCE,
                    LocationInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get LocationsInfo error");
        }
        return null;
    }

    public List<KeyedData> getWarehouseFieldChecks(String name, String id) {
        try {
            return warehouseFieldChecks.list(name, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get WarehouseFieldChecks Data error");
        }
        return null;
    }

    public void removeWarehouse(String id, Boolean defaultLocation,String siteGUID) throws BasicException {
        if (defaultLocation){
                    new PreparedSentence(session, "update locations set defaultlocation = true where systemobject = true and siteguid ='" + siteGUID + "'", null).exec();
        }
        
        new PreparedSentence(session, "delete from locations where id ='"
                + id + "'  and siteguid ='" + siteGUID + "'", null).exec();
    }

//    public List<LocationInfo> searchWarehouses(String searchStr) {
//        try {
//            return new PreparedSentence(session, "select "
//                    + " id,"
//                    + " name,"
//                    + " description,"
//                    + " address, "
//                    + " systemobject, "
//                    + " siteguid "
//                    + " from locations "
//                    + " where name like ? ",
//                    SerializerWriteString.INSTANCE,
//                    LocationInfo.getSerializerRead()).list(searchStr);
//        } catch (BasicException e) {
//            Dialogs.errorAlert(e, "Get search Locations error");
//        }
//        return null;
//    }
    public final SentenceExec warehouseInsert() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                if ((Boolean) values[4]) {
                    new PreparedSentence(session, "update locations set defaultlocation = false ",
                            null, null).exec(params);
                }

                //  Object[] values = (Object[]) params;
                new PreparedSentence(session, "insert into locations ("
                        + " id,"
                        + " name,"
                        + " description,"
                        + " address,"
                        + " defaultlocation "
                        + ") values (?, ?, ?, ?, ?)",
                        new SerializerWriteBasicExt(warehouseRow.getDatas(), new int[]{0, 1, 2, 3, 4})).exec(params);
                return 0;
            }
        };
    }

    public final SentenceExec warehouseUpdate() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;        
                if ((Boolean) values[4]) {
                    new PreparedSentence(session, "update locations set defaultlocation = false ",
                            null, null).exec(params);
                }

                new PreparedSentence(session, "update locations set "
                        + " name = ?, "
                        + " description = ?, "
                        + " address = ?, "
                        + " defaultlocation = ? "
                        + " where id = ? and siteguid = ? ",
                        new SerializerWriteBasicExt(warehouseRow.getDatas(), new int[]{1, 2, 3, 4, 0, 5})
                ).exec(params);

                return 0;
            }
        };
    }

}
