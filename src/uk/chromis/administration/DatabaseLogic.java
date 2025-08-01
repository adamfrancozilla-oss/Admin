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


package uk.chromis.administration;

import java.util.HashMap;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.*;
import java.util.List;
import java.util.Map;
import uk.chromis.format.Formats;

public class DatabaseLogic {

    protected Session session;
    private final SentenceFind m_resourcebytes;
    private final Map<String, byte[]> resourcescache;
    private Object m_result;
    private static DatabaseLogic INSTANCE = new DatabaseLogic();

    private DatabaseLogic() {
        session = SessionFactory.getInstance().getSession();

        m_resourcebytes = new PreparedSentence(session, "select content from resources r join siteguid s on r.siteguid = s.guid  where name = ? and s.guid = r.siteguid ",
                SerializerWriteString.INSTANCE,
                SerializerReadBytes.INSTANCE);

        Datas[] resourcedata = new Datas[]{Datas.STRING, Datas.STRING, Datas.INT, Datas.BYTES};
        resourcescache = new HashMap<>();
    }

    public static DatabaseLogic getInstance() {
        if (INSTANCE == null) {
            synchronized (DatabaseLogic.class) {
                if (INSTANCE == null) {
                    INSTANCE = new DatabaseLogic();
                }
            }
        }
        return INSTANCE;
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

    public String getUsername(String userId) {
        try {
            return new StaticSentence(session,
                    "select name from people where id = ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadString.INSTANCE).find(userId).toString();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get username error");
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

    public List<KeyedData> getKeyedData(String sql, String search) {
        try {
            return new StaticSentence(session, sql,
                    SerializerWriteString.INSTANCE,
                    KeyedData.getSerializerRead()).list(search);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Keyed Data with param error");
        }
        return null;
    }

    private byte[] getResource(String name) {
        byte[] resource;

        resource = resourcescache.get(name);
        if (resource == null) {
            try {
                resource = (byte[]) m_resourcebytes.find(name);
                resourcescache.put(name, resource);
            } catch (BasicException e) {
                resource = null;
            }
        }
        return resource;
    }

    public final String getResourceAsXML(String sName) {
        return Formats.BYTEA.formatValue(getResource(sName));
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

    public Boolean checkExists(String table, String column, String value, String siteguid) {
        try {
            m_result = new StaticSentence(session,
                    "select count(*) from  "
                    + table
                    + " where "
                    + column
                    + " = ? and siteguid = ? ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING}, new int[]{0, 1}),
                    SerializerReadInteger.INSTANCE).find(value, siteguid);
            return ((Integer) m_result != 0);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get check Exists error");
        }
        return false;
    }

    public Boolean resetPickupID() {
        try {
            new StaticSentence(session,
                    "update pickup_number set id=0",
                    null,
                    null).exec();
        } catch (BasicException e) {
            System.out.println(e);
            return false;
        }
        return true;
    }

    public Boolean getExists(String sql) {
        try {
            m_result = new StaticSentence(session,
                    sql, null,
                    SerializerReadInteger.INSTANCE
            ).find();
            return (Integer) m_result != 0;
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "get Boolean check from SQL failed");
        }
        return false;
    }

    public Object getResult(String sql) {
        try {
            m_result = new StaticSentence(session,
                    sql, null,
                    SerializerReadDate.INSTANCE
            ).find();
            return m_result;
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "get object check from SQL failed");
        }
        return null;
    }

    public void runSimpleSQL(String sql) {
        try {
            new StaticSentence(session,
                    sql).exec();
        } catch (BasicException e) {

        }
    }

    public Integer getInteger(String sql) {
        try {
            m_result = new StaticSentence(session,
                    sql, null,
                    SerializerReadInteger.INSTANCE
            ).find();
            return (Integer) m_result;
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "get object check from SQL failed");
        }
        return 0;
    }

    public Double getDouble(String sql) {
        try {
            m_result = new StaticSentence(session,
                    sql, null,
                    SerializerReadDouble.INSTANCE
            ).find();
            return (Double) m_result;
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "get object check from SQL failed");
        }
        return 0.00;
    }    
    
    
    public String getString(String sql) {
        try {
            m_result = new StaticSentence(session,
                    sql, null,
                    SerializerReadString.INSTANCE
            ).find();
            return (String) m_result;
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "get object check from SQL failed");
        }
        return "";
    }

    public Boolean schedulerEnabled() {
        String sql = "select variable_value from information_schema.global_variables where variable_name = 'event_scheduler'";
        try {
            m_result = new StaticSentence(session,
                    sql, null,
                    SerializerReadString.INSTANCE
            ).find();
            return ((String) m_result).equalsIgnoreCase("on");
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "get Boolean check from SQL failed");
        }
        return false;
    }

    public void enabledScheduler() {
        String sql = "SET GLOBAL event_scheduler = ON";
        try {
            new StaticSentence(session, sql).exec();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "get Boolean check from SQL failed");
        }

    }

}
