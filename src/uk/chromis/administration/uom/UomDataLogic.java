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


package uk.chromis.administration.uom;

import java.util.List;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.*;
import uk.chromis.data.model.Field;
import uk.chromis.data.model.Row;
import uk.chromis.format.Formats;
import uk.chromis.administration.KeyedData;

public class UomDataLogic {

    protected Session session;
    protected Row uomRow;
    protected StaticSentence uomFieldChecks;
    protected SentenceFind uniqueOrder;

    public UomDataLogic() {
        session = SessionFactory.getInstance().getSession();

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

    public List<UomInfo> getUomList() {
        try {
            return new PreparedSentence(session, "select "
                    + " id,"
                    + " uomcode,"
                    + " uomdescription,"
                    + " uomfactor, "
                    + " systemobject, "
                    + " siteguid "
                    + " from uom "
                    + " order by uomcode ",
                    null,
                    UomInfo.getSerializerRead()).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get UOM error");
        }
        return null;
    }


    public final UomInfo getUom(String id) {
        try {
            return (UomInfo) new StaticSentence(session, "select "
                    + " id,"
                    + " uomcode,"
                    + " uomdescription,"
                    + " uomfactor, "
                    + " systemobject, "
                    + " siteguid "
                    + " from uom "
                    + " where id = ?",
                    SerializerWriteString.INSTANCE,
                    UomInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get UomInfo error");
        }
        return null;
    }

    public List<KeyedData> getUomFieldChecks(String name, String description, String id) {//throws BasicException {
        try {
            return uomFieldChecks.list(name, id, description, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get supplierFieldChecks Data error");
        }
        return null;
    }

    public void removeUom(String id, String siteGUID) throws BasicException {
        new PreparedSentence(session, "delete from uom where id ='"
                + id + "'  and siteguid ='" + siteGUID + "'", null).exec();
    }

    public List<UomInfo> searchUom(String searchStr) {
        try {
            return new PreparedSentence(session, "select "
                    + " id,"
                    + " uomcode,"
                    + " uomdescription,"
                    + " uomfactor, "
                    + " systemobject, "
                    + " siteguid "
                    + " from uom "
                    + " where CONCAT_WS(uomcode, uomdescription) LIKE ? ",
                    SerializerWriteString.INSTANCE,
                    UomInfo.getSerializerRead()).list(searchStr);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get search UOM error");
        }
        return null;
    }

    public final SentenceExec uomInsert() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into uom ("
                        + " id,"
                        + " uomcode,"
                        + " uomdescription,"
                        + " uomfactor"
                        + ") values (?, ?, ?, ?)",
                        new SerializerWriteBasicExt(uomRow.getDatas(), new int[]{0, 1, 2, 3})).exec(params);
                return i;
            }
        };
    }

    public final SentenceExec uomUpdate() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "update uom set "
                        + " uomcode = ?,"
                        + " uomdescription = ?,"
                        + " uomfactor = ?"
                        + " where id = ? and siteguid = ? ",
                        new SerializerWriteBasicExt(uomRow.getDatas(), new int[]{1, 2, 3, 0, 5})
                ).exec(params);

                return i;
            }
        };
    }

}
