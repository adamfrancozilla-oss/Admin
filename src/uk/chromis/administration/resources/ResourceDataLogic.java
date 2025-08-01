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


package uk.chromis.administration.resources;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import javafx.scene.image.Image;
import javax.imageio.ImageIO;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.administration.KeyedData;
import uk.chromis.data.loader.*;
import uk.chromis.data.model.Field;
import uk.chromis.data.model.Row;
import uk.chromis.format.Formats;

public class ResourceDataLogic {

    protected Session session;

    private SentenceFind m_resourcebytes;
    private SentenceFind m_isBaseResource;
    private SentenceExec m_resourcebytesinsert;
    private SentenceExec m_resourcebytesupdate;
    protected Row resourceRow;
    private Map<String, byte[]> resourcescache;
    protected StaticSentence resourceFieldChecks;

    public ResourceDataLogic() {
        session = SessionFactory.getInstance().getSession();

        resourceRow = new Row(
                new Field("id", Datas.STRING, Formats.STRING),
                new Field("name", Datas.STRING, Formats.STRING),
                new Field("restype", Datas.INT, Formats.INT),
                new Field("content", Datas.BYTES, Formats.BYTEA),
                new Field("siteguid", Datas.STRING, Formats.STRING)
        );

        resourceFieldChecks = new StaticSentence(session, "select "
                + " 'name', CAST(count(*) as CHAR(5)) "
                + " from resources "
                + " where name = ? "
                + " and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING
        }), KeyedData.getSerializerRead());

        m_resourcebytes = new PreparedSentence(session, "select content from resources r join siteguid s on r.siteguid = s.guid  where name = ? and s.guid = r.siteguid ", SerializerWriteString.INSTANCE, SerializerReadBytes.INSTANCE);
        Datas[] resourcedata = new Datas[]{Datas.STRING, Datas.STRING, Datas.INT, Datas.BYTES};
        m_resourcebytesinsert = new PreparedSentence(session, "insert into resources(id, name, restype, content) values (?, ?, ?, ?)", new SerializerWriteBasic(resourcedata));
        m_resourcebytesupdate = new PreparedSentence(session, "update resources set name = ?, restype = ?, content = ? where name = ?", new SerializerWriteBasicExt(resourcedata, new int[]{1, 2, 3, 1}));
        m_isBaseResource = new PreparedSentence(session, "select (basecontent IS NULL) from resources where id = ? ", SerializerWriteString.INSTANCE, SerializerReadBoolean.INSTANCE);

        resetResourcesCache();
    }

    public List<ResourceInfo> getResourceList(String siteguid) {
        try {
            return new StaticSentence(session, "select "
                    + " id, name, restype, siteguid "
                    + " from resources "
                    + " where siteguid = ?  "
                    + " order by lower (name) ",
                    SerializerWriteString.INSTANCE,
                    //null,
                    ResourceInfo.getSerializerRead()).list(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get resource list Error");
        }
        return null;
    }

    public final ResourceInfo getResourceDetails(String id) {
        try {
            return (ResourceInfo) new StaticSentence(session, "select "
                    + " id, name, restype, siteguid "
                    + " from resources "
                    + " where id = ?  ",
                    SerializerWriteString.INSTANCE,
                    ResourceInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Category error");
        }
        return null;
    }

    public final SentenceExec resourceInsert() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session,
                        "insert into resources (id, name, restype, content, siteguid) values (?, ?, ?, ?, ?)",
                        new SerializerWriteBasicExt(resourceRow.getDatas(), new int[]{0, 1, 2, 3, 4})).exec(params);

                return i;
            }
        };
    }

    public final SentenceExec resourceUpdate() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session,
                        "update resources set name = ?, restype = ?, content = ? where id = ? and siteguid = ? ",
                        new SerializerWriteBasicExt(resourceRow.getDatas(), new int[]{1, 2, 3, 0, 4})).exec(params);
                return i;
            }
        };
    }

    public final void restoreFromBase(String id) {
        try {
            new StaticSentence(session, "update resources "
                    + " set content = basecontent "
                    + " where id = ?  ",
                    SerializerWriteString.INSTANCE).exec(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "restore error");
        }
    }

    public final void restoreFromBackup(String id) {
        try {
            new StaticSentence(session, "update resources "
                    + " set content = backupcontent "
                    + " where id = ?  ",
                    SerializerWriteString.INSTANCE).exec(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "recover error");
        }
    }

    public final Boolean isBase(String id) {
        try {           
            return (Boolean) m_isBaseResource.find(id);
        } catch (BasicException ex) {
            return false;
        }
    }

    public List<KeyedData> getResourceFieldChecks(String name, String id) {
        try {
            return resourceFieldChecks.list(name, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get resourceFieldChecks Data error");
        }
        return null;
    }

    public final void resetResourcesCache() {
        resourcescache = new HashMap<>();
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

    public final void setResource(String name, int type, byte[] data) {
        Object[] value = new Object[]{UUID.randomUUID().toString(), name, type, data};
        try {
            if (m_resourcebytesupdate.exec(value) == 0) {
                m_resourcebytesinsert.exec(value);
            }
            resourcescache.put(name, data);
        } catch (BasicException e) {
        }
    }

    public final void setResourceAsBinary(String sName, byte[] data) {
        setResource(sName, 2, data);
    }

    public final byte[] getResourceAsBinary(String sName) {
        return getResource(sName);
    }

    public final String getResourceAsText(String sName) {
        return Formats.BYTEA.formatValue(getResource(sName));
    }

    public final String getResourceAsXML(String sName) {
        return Formats.BYTEA.formatValue(getResource(sName));
    }

    public final BufferedImage getResourceAsBufferedImage(String sName) {
        try {
            byte[] img = getResource(sName);
            return img == null ? null : ImageIO.read(new ByteArrayInputStream(img));
        } catch (IOException e) {
            return null;
        }
    }

    public final Image getResourceAsImage(String sName) {
        byte[] img = getResource(sName);
        return img == null ? null : new Image(new ByteArrayInputStream(img));
    }

    public final void setResourceAsProperties(String sName, Properties p) {
        if (p == null) {
            setResource(sName, 0, null);
        } else {
            try {
                ByteArrayOutputStream o = new ByteArrayOutputStream();
                p.storeToXML(o, "Chromis Pos", "UTF8");
                setResource(sName, 0, o.toByteArray());
            } catch (IOException e) {
            }
        }
    }

    public final Properties getResourceAsProperties(String sName) {
        Properties p = new Properties();
        try {
            byte[] img = getResourceAsBinary(sName);
            if (img != null) {
                p.loadFromXML(new ByteArrayInputStream(img));
            }
        } catch (IOException e) {
        }
        return p;
    }

    public void removeResource(String id, String siteGUID) throws BasicException {
        new PreparedSentence(session, "delete from resources where id ='"
                + id + "'  and siteguid ='" + siteGUID + "'", null).exec();
    }

}
