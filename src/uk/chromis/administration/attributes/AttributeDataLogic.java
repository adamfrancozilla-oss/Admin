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


package uk.chromis.administration.attributes;

import java.util.List;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.*;

public class AttributeDataLogic {

    protected Session session;
    private Object m_result;

    private final SentenceExec newAttributeSet;
    private final SentenceExec updateAttributeSet;
    private final SentenceExec newAttributeValue;
    private final SentenceExec updateAttributeValue;
    private final SentenceExec newAttributeUse;
    private final SentenceExec updateAttributeUse;
    private final SentenceExec newAttribute;
    private final SentenceExec updateAttribute;

    public AttributeDataLogic() {
        session = SessionFactory.getInstance().getSession();

        newAttributeSet = new StaticSentence(session, "insert into attributeset (id, name, siteguid) values(?, ?, ?)  ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING
        }));

        updateAttributeSet = new StaticSentence(session, "update attributeset set name = ? where id = ? and siteguid = ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING
        }));

        newAttributeValue = new StaticSentence(session, "insert into attributevalue (id, value, siteguid, attribute_id) values(?, ?, ?, ?)  ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING
        }));

        updateAttributeValue = new StaticSentence(session, "update attributevalue set value = ? where id = ? and siteguid = ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING
        }));

        newAttributeUse = new StaticSentence(session, "insert into attributeuse (id, attributeset_id, attribute_id, lineno, siteguid) values(?, ?, ?, ?, ?)  ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.INT,
            Datas.STRING
        }));

        updateAttributeUse = new StaticSentence(session, "update attributeuse set attributeset_id = ? , attribute_id = ?, lineno = ? where id = ? and siteguid = ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.INT,
            Datas.STRING,
            Datas.STRING
        }));

        newAttribute = new StaticSentence(session, "insert into attribute (id, name, siteguid) values(?, ?, ?)  ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING
        }));

        updateAttribute = new StaticSentence(session, "update attribute set name = ? where id = ? and siteguid = ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING
        }));

    }

    public List<AttributeSetInfo> getAttributeSetsList() {
        try {
            return new StaticSentence(session, "select "
                    + "id, name, siteguid "
                    + " from attributeset "
                    + " order by name ",
                    null, AttributeSetInfo.getSerializerRead()).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get AttributeSetList error");
        }
        return null;
    }

    public List<AttributeValueInfo> getProductsByAtrributeSet(String attributeSet_id) {
        try {
            return new PreparedSentence(session, "select "
                    + " id, name, siteguid "
                    + " from products "
                    + " where attributeset_id = ?"
                    + " order by name ",
                    SerializerWriteString.INSTANCE,
                    AttributeValueInfo.getSerializerRead()).list(attributeSet_id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get product by Atrribute Set error");
        }
        return null;
    }

    public List<AttributeValueInfo> getAtrributeSetByAttribute(String attribute) {
        try {
            return new PreparedSentence(session, "select "
                    + " au.id, a.name, a.siteguid "
                    + " from attributeuse as au "
                    + " join attributeset as a on a.id=au.attributeset_id"
                    + " where au.attribute_id = ?"
                    + " order by name ",
                    SerializerWriteString.INSTANCE,
                    AttributeValueInfo.getSerializerRead()).list(attribute);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Atrribute Set by Atrribute error");
        }
        return null;
    }

    public Integer countRecords(String table, String column, String value) {
        try {
            m_result = new StaticSentence(session,
                    "select count(*) from  "
                    + table
                    + " where "
                    + column
                    + "= ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadInteger.INSTANCE).find(value);
            return ((Integer) m_result);
        } catch (Exception e) {
            Dialogs.errorAlert(e, "Get check Exists error");
        }
        return 0;
    }

    public void runSQLQuery(String sqlQuery) {
        try {
            new PreparedSentence(session,
                    sqlQuery).exec();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "runSQLQuery error : " + sqlQuery);
        }
    }

    public final void attributeSetSave(Object[] params) {
        try {
            if (checkExists("attributeset", "id", (String) params[0])) {
                updateAttributeSet.exec(new Object[]{params[1], params[0], params[2]});
            } else {
                newAttributeSet.exec(params);
            }
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get attributeset save error");
        }
    }

    public final void attributeValueSave(Object[] params) {
        try {
            if (checkExists("attributevalue", "id", (String) params[0])) {
                updateAttributeValue.exec(new Object[]{params[1], params[0], params[2]});
            } else {
                newAttributeValue.exec(params);
            }
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get attribute value save error");
        }
    }

    public final void attributeUseSave(Object[] params) {
        try {
            if (!checkExists("attributeuse", "id", (String) params[0])) {
                newAttributeUse.exec(params);
            } else {
                updateAttributeUse.exec(new Object[]{params[1], params[2], params[3], params[0], params[4]});
            }
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "attributeuse save error");
        }
    }

    public final void attributeSave(Object[] params) {
        try {
            if (checkExists("attribute", "id", (String) params[0])) {
                updateAttribute.exec(new Object[]{params[1], params[0], params[2]});
            } else {
                newAttribute.exec(params);
            }
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get attribute save error");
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

    public List<AttributeCountInfo> getAttribueCount() {
        try {
            return new PreparedSentence(session, "select "
                    + " a.id, a.name, SUM(IF(attribute_id IS NULL, 0, 1)) as inUse "
                    + " FROM attribute as a "
                    + " LEFT JOIN attributeuse as au ON au.attribute_id = a.id "
                    + " group by a.name",
                    null,
                    AttributeCountInfo.getSerializerRead()).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get AttributeCount error");
        }
        return null;
    }

    public List<AttributeValueInfo> getAttributes() {
        try {
            return new PreparedSentence(session, "select "
                    + " id, name, siteguid "
                    + " from attribute  ",
                    null,
                    AttributeValueInfo.getSerializerRead()).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Attribute List error");
        }
        return null;
    }

    public List<AttributeValueInfo> getAttributeValueByUse(String id) {
        try {
            return new PreparedSentence(session, "select "
                    + "av.id, av.value, av.siteguid "
                    + " from attribute as a join attributevalue as av on a.id = av.attribute_id where av.attribute_id = ? ",
                    SerializerWriteString.INSTANCE,
                    AttributeValueInfo.getSerializerRead()).list(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get AttributeValue error");
        }
        return null;
    }

    public final AttributeValueInfo getAttributeValueInfo(String id) {
        try {
            return (AttributeValueInfo) new StaticSentence(session, "select "
                    + "av.id, av.value "
                    + " from attribute as a join attributevalue as av on a.id = av.attribute_id where a.id = ? ",
                    SerializerWriteString.INSTANCE,
                    AttributeValueInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get AttribueUseInfo error");
        }
        return null;
    }

    public final AttributeInfo getAttributeInfoById(String id) {
        try {
            return (AttributeInfo) new StaticSentence(session, "select "
                    + " id, name, siteguid"
                    + " from attribute"
                    + " where id = ? order by name",
                    SerializerWriteString.INSTANCE,
                    AttributeInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get AttribueInfo error");
        }
        return null;
    }

    public List<AttributeWithSetsInfo> getAttributesInSet(String id) {
        try {
            return new PreparedSentence(session, "select "
                    + "au.id, au.attributeset_id, au.attribute_id, au.lineno, au.siteguid, a.name "
                    + " from attributeuse as au join attribute as a on a.id=au.attribute_id  where au.attributeset_id = ? order by lineno",
                    SerializerWriteString.INSTANCE,
                    AttributeWithSetsInfo.getSerializerRead()).list(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get AttributeUse error");
        }
        return null;
    }

}
