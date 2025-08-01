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
package uk.chromis.administration.employees;

import java.util.List;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.administration.KeyedData;
import uk.chromis.data.loader.Datas;
import uk.chromis.data.loader.PreparedSentence;
import uk.chromis.data.loader.SentenceExec;
import uk.chromis.data.loader.SentenceExecTransaction;
import uk.chromis.data.loader.SentenceFind;
import uk.chromis.data.loader.SerializerReadBoolean;
import uk.chromis.data.loader.SerializerReadInteger;
import uk.chromis.data.loader.SerializerWriteBasic;
import uk.chromis.data.loader.SerializerWriteBasicExt;
import uk.chromis.data.loader.SerializerWriteString;
import uk.chromis.data.loader.Session;
import uk.chromis.data.loader.SessionFactory;
import uk.chromis.data.loader.StaticSentence;

public class AbsenceDataLogic {

    protected Session session;

    protected SentenceFind reasonUsed;
    protected SentenceFind breakUsed;
    protected StaticSentence breaksFieldChecks;
    protected StaticSentence reasonFieldChecks;

    /**
     *
     */
    public AbsenceDataLogic() {
        session = SessionFactory.getInstance().getSession();

        reasonUsed = new PreparedSentence(session, "select count(*) from leaves where reason = ? ", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);
        breakUsed = new PreparedSentence(session, "select count(*) from shift_breaks where breakid = ? ", SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE);

        breaksFieldChecks = new StaticSentence(session, "select "
                + " 'name', CAST(count(*) as CHAR(5)) "
                + " from breaks "
                + " where name = ? "
                + " and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING
        }), KeyedData.getSerializerRead());

        reasonFieldChecks = new StaticSentence(session, "select "
                + " 'reason', CAST(count(*) as CHAR(5)) "
                + " from absence_reasons "
                + " where reason = ? "
                + " and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING
        }), KeyedData.getSerializerRead());
    }

    public List<KeyedData> getBreaksFieldChecks(String name, String id) {//throws BasicException {
        try {
            return breaksFieldChecks.list(name, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get reasonFieldChecks Data error");
        }
        return null;
    }

    public List<KeyedData> getReasonFieldChecks(String name, String id) {//throws BasicException {
        try {
            return reasonFieldChecks.list(name, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get reasonFieldChecks Data error");
        }
        return null;
    }

    public Boolean reasonInUse(String reason) throws BasicException {
        Integer i = (Integer) reasonUsed.find(reason);
        return (i > 0);
    }

    public Boolean breakInUse(String breaks) throws BasicException {
        Integer i = (Integer) breakUsed.find(breaks);
        return (i > 0);
    }

    public void removeReason(String id, String siteguid) throws BasicException {
        new PreparedSentence(session, "delete "
                + " from absence_reasons "
                + " where id =? "
                + " and siteguid =? ",
                new SerializerWriteBasicExt(
                        new Datas[]{Datas.STRING, Datas.STRING},
                        new int[]{0, 1})).exec(id, siteguid);
    }

    public void removeLeave(String id, String siteguid) throws BasicException {
        new PreparedSentence(session, "delete "
                + " from leaves "
                + " where id =? "
                + " and siteguid =? ",
                new SerializerWriteBasicExt(
                        new Datas[]{Datas.STRING, Datas.STRING},
                        new int[]{0, 1})).exec(id, siteguid);
    }

    public List<ReasonsTableInfo> getAbsenceReasons() {
        try {
            return new PreparedSentence(session, "select "
                    + " id, "
                    + " reason, "
                    + " payable, "
                    + " siteguid "
                    + " from absence_reasons "
                    + " order by reason ",
                    null,
                    ReasonsTableInfo.getSerializerRead()).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Absence Reasons error");
        }
        return null;
    }

    public List<BreaksTableInfo> getBreaks() {
        try {
            return new PreparedSentence(session, "select "
                    + " id, "
                    + " name, "
                    + " duration, "
                    + " visible, "
                    + " notes, "
                    + " siteguid "
                    + " from breaks "
                    + " order by name ",
                    null,
                    BreaksTableInfo.getSerializerRead()).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get breaks error");
        }
        return null;
    }

    public void removeBreak(String id, String siteguid) throws BasicException {
        new PreparedSentence(session, "delete "
                + " from breaks  "
                + " where id =? "
                + " and siteguid =? ",
                new SerializerWriteBasicExt(
                        new Datas[]{Datas.STRING, Datas.STRING},
                        new int[]{0, 1})).exec(id, siteguid);
    }

    public final SentenceExec insertReasonRecord() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "replace into absence_reasons ("
                        + " id, "
                        + " reason, "
                        + " payable, "
                        + " siteguid "
                        + ") values (?, ?, ?, ?)",
                        new SerializerWriteBasicExt(
                                new Datas[]{Datas.STRING, Datas.STRING, Datas.BOOLEAN, Datas.STRING},
                                new int[]{0, 1, 2, 3})).exec(params);
                return i;
            }
        };
    }

    public final SentenceExec insertBreakRecord() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "replace into breaks ("
                        + " id, "
                        + " name, "
                        + " duration, "
                        + " visible, "
                        + " notes, "
                        + " siteguid "
                        + ") values (?, ?, ?, ?, ?, ?)",
                        new SerializerWriteBasicExt(
                                new Datas[]{Datas.STRING, Datas.STRING, Datas.INT, Datas.BOOLEAN, Datas.STRING, Datas.STRING},
                                new int[]{0, 1, 2, 3, 4, 5})).exec(params);
                return i;
            }
        };
    }

    public List<AbsencesTableInfo> getEmployeeLeavesList() {
        try {
            return new PreparedSentence(session, "select "
                    + " l.id, "
                    + " name, "
                    + " pplid, "
                    + " r.reason, "
                    + " l.reason, "
                    + " startdate, "
                    + " enddate, "
                    + " paid, "
                    + " notes, "
                    + " l.siteguid "
                    + " from leaves as l "
                    + " join absence_reasons as r on l.reason=r.id "
                    + " order by startdate ",
                    null,
                    AbsencesTableInfo.getSerializerRead()).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Absences error");
        }
        return null;
    }

    public final AbsencesTableInfo getAbsence(String id) {
        try {
            return (AbsencesTableInfo) new StaticSentence(session, "select "
                    + " l.id, "
                    + " name, "
                    + " pplid, "
                    + " r.reason, "
                    + " l.reason, "
                    + " startdate, "
                    + " enddate, "
                    + " paid, "
                    + " notes, "
                    + " l.siteguid "
                    + " from leaves as l "
                    + " join absence_reasons as r on l.reason=r.id "
                    + " where l.id = ? ",
                    SerializerWriteString.INSTANCE,
                    AbsencesTableInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get LocationsInfo error");
        }
        return null;
    }

    public final BreaksTableInfo getBreak(String id) {
        try {
            return (BreaksTableInfo) new StaticSentence(session, "select "
                    + " id, "
                    + " name, "
                    + " duration, "
                    + " visible, "
                    + " notes, "
                    + " siteguid "
                    + " from breaks "
                    + " where id = ? ",
                    SerializerWriteString.INSTANCE,
                    BreaksTableInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get breaks error");
        }
        return null;
    }

    public final ReasonsTableInfo getReason(String id) {
        try {
            return (ReasonsTableInfo) new StaticSentence(session, "select "
                    + " id, "
                    + " reason, "
                    + " payable, "
                    + " siteguid "
                    + " from absence_reasons "
                    + " where id = ? ",
                    SerializerWriteString.INSTANCE,
                    ReasonsTableInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get LocationsInfo error");
        }
        return null;
    }

    public List<AbsencesTableInfo> searchAbsences(String searchStr) {
        try {
            return new PreparedSentence(session, "select "
                    + " l.id, "
                    + " name, "
                    + " pplid, "
                    + " r.reason, "
                    + " l.reason, "
                    + " startdate, "
                    + " enddate, "
                    + " paid, "
                    + " notes, "
                    + " l.siteguid "
                    + " from leaves as l "
                    + " join absence_reasons as r on l.reason=r.id "
                    + " where name like ? ",
                    SerializerWriteString.INSTANCE,
                    AbsencesTableInfo.getSerializerRead()).list(searchStr);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get search Absences error");
        }
        return null;
    }

    public final SentenceExec insertRecord() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;

                Boolean payable = (Boolean) new PreparedSentence(session, "select payable from absence_reasons where id = ? ",
                        SerializerWriteString.INSTANCE, SerializerReadBoolean.INSTANCE).find((String) values[3]);

                values[8] = payable;

                int i = new PreparedSentence(session, "insert into leaves ("
                        + " id,"
                        + " pplid,"
                        + " name,"
                        + " reason,"
                        + " startdate,"
                        + " enddate,"
                        + " days, "
                        + " notes,"
                        + " paid,"
                        + " siteguid"
                        + ") values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        new SerializerWriteBasicExt(
                                new Datas[]{Datas.STRING, Datas.STRING, Datas.STRING, Datas.STRING, Datas.TIMESTAMP, Datas.TIMESTAMP, Datas.INT, Datas.STRING, Datas.BOOLEAN, Datas.STRING},
                                new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9})).exec(values);
                return i;
            }
        };
    }

    public final SentenceExec updateRecord() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "update leaves set "
                        + " pplid = ?,"
                        + " name = ?,"
                        + " reason = ?,"
                        + " startdate = ?,"
                        + " enddate = ?,"
                        + " days = ?, "
                        + " notes = ?,"
                        + " paid = ? "
                        + " where id = ? and siteguid = ? ",
                        new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING, Datas.STRING, Datas.STRING, Datas.TIMESTAMP, Datas.TIMESTAMP, Datas.INT, Datas.STRING, Datas.BOOLEAN, Datas.STRING},
                        new int[]{1, 2, 3, 4, 5, 6, 7, 8, 0, 9})).exec(params);
                return i;
            }
        };
    }

}
