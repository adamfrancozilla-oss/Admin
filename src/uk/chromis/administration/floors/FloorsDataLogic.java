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
package uk.chromis.administration.floors;

import java.util.List;
import java.util.UUID;
import javafx.collections.ObservableList;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.*;
import uk.chromis.data.model.Field;
import uk.chromis.data.model.Row;
import uk.chromis.format.Formats;
import uk.chromis.administration.KeyedData;

public class FloorsDataLogic {

    protected Session session;
    protected Row row;
    protected Row place;
    protected StaticSentence floorFieldChecks;
    protected SentenceFind uniqueOrder;

    public FloorsDataLogic() {
        session = SessionFactory.getInstance().getSession();

        row = new Row(
                new Field("id", Datas.STRING, Formats.STRING),
                new Field("name", Datas.STRING, Formats.STRING),
                new Field("image", Datas.IMAGE, Formats.BYTEA),
                new Field("siteguid", Datas.STRING, Formats.STRING)
        );

        place = new Row(
                new Field("id", Datas.STRING, Formats.STRING),
                new Field("name", Datas.STRING, Formats.STRING),
                new Field("covers", Datas.INT, Formats.INT),
                new Field("x", Datas.INT, Formats.INT),
                new Field("y", Datas.INT, Formats.INT),
                new Field("width", Datas.INT, Formats.INT),
                new Field("height", Datas.INT, Formats.INT),
                new Field("floor ", Datas.STRING, Formats.STRING),
                new Field("siteguid", Datas.STRING, Formats.STRING)
        );

        floorFieldChecks = new StaticSentence(session, "select "
                + " 'name', CAST(count(*) as CHAR(5)) "
                + " from floors "
                + " where name = ? "
                + " and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING
        }), KeyedData.getSerializerRead());
    }

    public List<FloorsInfo> searchFloors(String searchStr) {
        try {
            return new PreparedSentence(SessionFactory.getInstance().getSession(), "select "
                    + "id, "
                    + "name, "
                    + "image, "
                    + "siteguid "
                    + " from floors "
                    + " where name LIKE ? ",
                    SerializerWriteString.INSTANCE,
                    FloorsInfo.getSerializerRead()).list(searchStr);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get search Floors error");
        }
        return null;
    }

    public void removeFloor(String id, String siteGUID) throws BasicException {
        try {
            new PreparedSentence(session, "delete "
                    + " from floors "
                    + " where id = ? and siteguid =? ",
                    new SerializerWriteBasic(new Datas[]{
                Datas.STRING,
                Datas.STRING})).exec(id, siteGUID);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "delete floors error");
        }
    }

    public void removeAllPlaces(String floor, String siteGUID) throws BasicException {
        try {
            new PreparedSentence(session, "delete "
                    + " from places "
                    + " where floor = ? and siteguid =? ",
                    new SerializerWriteBasic(new Datas[]{
                Datas.STRING,
                Datas.STRING})).exec(floor, siteGUID);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "delete all places error");
        }
    }

    public List<KeyedData> getFloorFieldChecks(String name, String id) {//throws BasicException {
        try {
            return floorFieldChecks.list(name, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get floorFieldChecks Data error");
        }
        return null;

    }

    public List<FloorsInfo> getFloors(String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " id,"
                    + " name,"
                    + " image,"
                    + " siteguid "
                    + " from floors "
                    + " where siteguid =? "
                    + " order by name ",
                    SerializerWriteString.INSTANCE,
                    FloorsInfo.getSerializerRead()).list(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get floors error");
        }
        return null;
    }

    public List<FloorsInfo> searchByValue(String searchStr) {
        try {
            return new PreparedSentence(SessionFactory.getInstance().getSession(), "select "
                    + " id,"
                    + " name,"
                    + " image,"
                    + " siteguid "
                    + " from floors "
                    + " where  "
                    + searchStr,
                    null,
                    FloorsInfo.getSerializerRead()).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get search floors error");
        }
        return null;
    }

    public final FloorsInfo getFloor(String id, String siteguid) {
        try {
            return (FloorsInfo) new PreparedSentence(session, "select "
                    + " id,"
                    + " name,"
                    + " image,"
                    + " siteguid "
                    + " from floors "
                    + " where id = ? and siteguid =? ",
                    new SerializerWriteBasic(new Datas[]{
                Datas.STRING,
                Datas.STRING}),
                    FloorsInfo.getSerializerRead()).find(id, siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get floors error");
        }
        return null;
    }

    public final void deleteTable(String id) {
        try {
            int i = new PreparedSentence(session, "delete  "
                    + " from places "
                    + " where id = ?  ",
                    SerializerWriteString.INSTANCE).exec(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get floors error");
        }

    }

    public List<TableObjectInfo> getTables(String floor, String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " id,"
                    + " name,"
                    + " covers, "
                    + " x,"
                    + " y, "
                    + " width,"
                    + " height, "
                    + " floor, "
                    + " siteguid "
                    + " from places "
                    + " where floor = ? and siteguid =? "
                    + " order by name ",
                    new SerializerWriteBasic(new Datas[]{
                Datas.STRING,
                Datas.STRING}),
                    TableObjectInfo.getSerializerRead()).list(floor, siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get floors error");
        }
        return null;
    }

    public final SentenceExec insertFloor() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into floors ("
                        + "id, "
                        + "name, "
                        + "image, "
                        + "siteguid "
                        + ") values (?, ?, ?, ?)",
                        new SerializerWriteBasicExt(row.getDatas(), new int[]{0, 1, 2, 3})).exec(params);

                List<String> deletedPlaces = (List) values[4];

                deletedPlaces.forEach((dt) -> {
                    deleteTable(dt);
                });

                ObservableList<TableObjectInfo> placeData = (ObservableList) values[5];

                Object[] placeRecord = new Object[9];
                placeData.forEach((table) -> {
                    TableObjectInfo td = (TableObjectInfo) table;
                    placeRecord[1] = td.getTablename();
                    placeRecord[2] = td.getCoversValue();
                    placeRecord[3] = td.getXPos();
                    placeRecord[4] = td.getYPos();
                    placeRecord[5] = td.getWidth();
                    placeRecord[6] = td.getHeight();
                    placeRecord[7] = (String) values[0];
                    placeRecord[8] = (String) values[3];

                    if (td.getId() == null) {
                        String id = UUID.randomUUID().toString();
                        placeRecord[0] = id;
                    } else {
                        placeRecord[0] = td.getId();
                    }

                    try {
                        replacePlace().exec(placeRecord);
                    } catch (BasicException e) {
                        Dialogs.errorAlert(e, "Save Error Places");
                    }
                });
                return i;
            }

        };

    }

    public final SentenceExec updateFloor() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "update floors "
                        + " set name = ?,"
                        + " image = ? "
                        + " where id = ? and siteguid = ? ",
                        new SerializerWriteBasicExt(row.getDatas(), new int[]{1, 2, 0, 3})).exec(params);

                List<String> deletedPlaces = (List) values[4];

                deletedPlaces.forEach((dt) -> {
                    deleteTable(dt);
                });

                ObservableList<TableObjectInfo> placeData = (ObservableList) values[5];

                Object[] placeRecord = new Object[9];
                placeData.forEach((table) -> {
                    TableObjectInfo td = (TableObjectInfo) table;
                    placeRecord[1] = td.getTablename();
                    placeRecord[2] = td.getCoversValue();
                    placeRecord[3] = td.getXPos();
                    placeRecord[4] = td.getYPos();
                    placeRecord[5] = td.getWidth();
                    placeRecord[6] = td.getHeight();
                    placeRecord[7] = td.getFloor();
                    placeRecord[8] = td.getSiteguid();

                    if (td.getId() == null) {
                        String id = UUID.randomUUID().toString();
                        placeRecord[0] = id;
                    } else {
                        placeRecord[0] = td.getId();
                    }

                    try {
                        replacePlace().exec(placeRecord);
                    } catch (BasicException e) {
                        Dialogs.errorAlert(e, "Save Error Places");
                    }
                });
                return i;
            }

        };
    }

    public final SentenceExec insertPlace() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into places ("
                        + " id, "
                        + " name, "
                        + " covers, "
                        + " x, "
                        + " y, "
                        + " width, "
                        + " height, "
                        + " floor, "
                        + "siteguid "
                        + ") values (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        new SerializerWriteBasicExt(place.getDatas(), new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8})).exec(values);

                return i;
            }
        };
    }

    public final SentenceExec updatePlace() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "update places "
                        + " set name = ?, "
                        + " covers = ?, "
                        + " x = ?, "
                        + " y = ?, "
                        + " width = ?, "
                        + " height = ?, "
                        + " floor = ? "
                        + " where id = ? and siteguid = ? ",
                        new SerializerWriteBasicExt(place.getDatas(), new int[]{1, 2, 3, 4, 5, 6, 7, 0, 8})).exec(values);
                return i;
            }
        };
    }

    public final SentenceExec replacePlace() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "replace into places set "
                        + " id = ?, "
                        + " name = ?, "
                        + " covers = ?, "
                        + " x = ?, "
                        + " y = ?, "
                        + " width = ?, "
                        + " height = ?, "
                        + " floor = ?, "
                        + " siteguid = ? ",
                        new SerializerWriteBasicExt(place.getDatas(), new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8})).exec(values);
                return i;
            }
        };
    }

    public final SentenceExec replaceFloor() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "replace into floors set "
                        + " id = ?, "
                        + " name = ?, "
                        + " image = ?, "
                        + " siteguid = ? ",
                        new SerializerWriteBasicExt(row.getDatas(), new int[]{0, 1, 2, 3})).exec(values);
                return i;
            }
        };
    }

}
