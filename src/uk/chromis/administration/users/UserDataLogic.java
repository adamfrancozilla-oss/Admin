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


package uk.chromis.administration.users;

import java.util.List;
import javafx.collections.ObservableList;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.*;
import uk.chromis.administration.KeyedData;

public class UserDataLogic {

    protected Session session;

    protected StaticSentence userFieldChecks;
    protected StaticSentence checkCardNumber;

    public UserDataLogic() {
        session = SessionFactory.getInstance().getSession();

        checkCardNumber = new StaticSentence(session,
                "select sum(total) from ("
                + " select count(*) as total"
                + " from people where card = ? and siteguid = ?"
                + " union all"
                + " select count(*)  as total"
                + " from giftcards where cardnumber = ? and siteguid = ?"
                + " union  all"
                + " select count(*)  as total"
                + " from customers where card = ? and siteguid = ?"
                + " union all"
                + " select count(*) as total"
                + " from customers where loyaltycardnumber = ? and siteguid = ?"
                + " ) as checks",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING}), SerializerReadInteger.INSTANCE);

        userFieldChecks = new StaticSentence(session, "select "
                + " 'name', cast(count(*) as char(5)) "
                + " from people "
                + " where name = ? "
                + "and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,}), KeyedData.getSerializerRead());

    }

    public ObservableList<UserInfo> getUsers() {
        try {
            return new PreparedSentence(session, "select "
                    + " p.id, "
                    + " p.name, "
                    + " p.firstname, "
                    + " p.surname, "
                    + " p.apppassword, "
                    + " p.card, "
                    + " r.name, "
                    + " p.visible, "
                    + " p.iswaiter, "
                    + " p.siteguid "
                    + " from people as p "
                    + " join roles as r on p.role = r.id"
                    + " where p.id <> '99' "
                    + " and p.siteguid  = (select guid from siteguid) "
                    + " order by p.name ",
                    SerializerWriteString.INSTANCE,
                    UserInfo.getSerializerRead()).observablelist();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Users list Error");
        }
        return null;
    }

    public ObservableList<UserInfo> getUsersForTableView(String siteGuid) {
        try {
            return new PreparedSentence(session, "select "
                    + " p.id, "
                    + " p.name, "
                    + " p.firstname, "
                    + " p.surname, "                    
                    + " p.apppassword, "
                    + " p.card, "
                    + " r.name, "
                    + " p.visible, "
                    + " p.iswaiter, "
                    + " p.image, "
                    + " p.siteguid "
                    + " from people as p "
                    + " join roles as r on p.role = r.id"
                    + " where p.id <> '99' "
                    + " and p.siteguid  = ? "
                    + " order by p.name ",
                    SerializerWriteString.INSTANCE,
                    UserInfo.getSerializerRead()).observablelist(siteGuid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Users list Error");
        }
        return null;
    }

    public ObservableList<UserInfo> getUsersForTableView(Integer level, String siteGuid) {
        try {
            return new PreparedSentence(session, "select "
                    + " p.id, "
                    + " p.name, "
                    + " p.firstname, "
                    + " p.surname, "                    
                    + " p.apppassword, "
                    + " p.card, "
                    + " r.name, "
                    + " p.visible, "
                    + " p.iswaiter, "
                    + " p.image, "
                    + " p. siteguid "
                    + " from people as p "
                    + " join roles as r on p.role=r.id"
                    + " where p.id <> '99' and r.rightslevel < ? "
                    + " and p.siteguid  = ? "
                    + " order by p.name ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.INT, Datas.STRING}, new int[]{0, 1}),
                    UserInfo.getSerializerRead()).observablelist(level, siteGuid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Users list Error");
        }
        return null;
    }

    public ObservableList<UserInfo> getUsersByValueSearch(String searchStr, String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " p.id, "
                    + " p.name, "
                    + " p.firstname, "
                    + " p.surname, "                    
                    + " p.apppassword, "
                    + " p.card, "
                    + " r.name, "
                    + " p.visible, "
                    + " p.iswaiter, "
                    + " p.image, "
                    + " p. siteguid "
                    + " from people as p "
                    + " join roles as r on p.role = r.id "
                    + " where siteguid = ? and "
                    + searchStr,
                    SerializerWriteString.INSTANCE,
                    UserInfo.getSerializerRead()).observablelist(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public Integer checkCardNumber(String number, String id) {//throws BasicException {
        try {
            return (Integer) checkCardNumber.find(number, id, number, id, number, id, number, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get check duplicate numbers Data error");
        }
        return 0;
    }

    public List<UserInfo> searchUsers(String searchStr) {
        try {
            return new PreparedSentence(session,
                    "select "
                    + " p.id, p.name, p.firstname, p.surname, p.apppassword, card, p.role, p.visible, p.image, p.siteguid "
                    + " from people as p "
                    + " join roles as r on p.role = r.id "
                    + " where CONCAT_WS(p.name, r.name, card) like ? ",
                    SerializerWriteString.INSTANCE,
                    UserInfo.getSerializerRead()).list(searchStr);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get search Category error");
        }
        return null;
    }

    public void updateUserPassword(Object[] params) throws BasicException {
        new PreparedSentence(session, "update people "
                + " set apppassword =  ? "
                + " where id = ? ",
                new SerializerWriteBasicExt(new Datas[]{
            Datas.STRING,
            Datas.STRING}, new int[]{0, 1})).exec(params);

    }

    public List<KeyedData> getUserFieldChecks(String name, String id) {
        try {
            return userFieldChecks.list(name, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get userFieldChecks Data error");
        }
        return null;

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
                        + "set name = ?, firstname= ?, surname = ?,  apppassword = ?, card = ?, role = ?,  visible = ?, iswaiter = ? , image = ? where id = ? and siteguid = ? ",
                        new SerializerWriteBasicExt(UserData.getRecordRow().getDatas(), new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 0, 10})).exec(params);
                
                return i;
            }
        };
    }

    public final UserInfo getUserInfo(String id) {
        try {
            return (UserInfo) new StaticSentence(session, "select "
                    + "id, name, firstname, surname, apppassword, card, role, visible, iswaiter, image, siteguid "
                    + " from people where id = ? ",
                    SerializerWriteString.INSTANCE,
                    UserInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get UserInfo error");
        }
        return null;
    }

    public void removeRecord(Object[] params) throws BasicException {
        new PreparedSentence(session, " delete from people where id = ? and siteguid = ? ",
                new SerializerWriteBasicExt(new Datas[]{
            Datas.STRING,
            Datas.STRING}, new int[]{0, 1})).exec(params);
    }

}
