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
package uk.chromis.administration.logic;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.PreparedSentence;
import uk.chromis.data.loader.SerializerReadBytes;
import uk.chromis.data.loader.SerializerReadString;
import uk.chromis.data.loader.SerializerWriteInteger;
import uk.chromis.data.loader.Session;
import uk.chromis.data.loader.StaticSentence;

/**
 *
 * @author John
 */
public class DataLogicAdministration {

    private Session session;
    private PreparedSentence m_siteGuid;

    public DataLogicAdministration() {

    }

    // @Override
    public void init(Session session) {
        this.session = session;

        m_siteGuid = new PreparedSentence(session, "select guid from siteguid ", null, SerializerReadString.INSTANCE);

    }

    public final String getSiteGuid() {
        try {
            return (String) m_siteGuid.list().get(0);
        } catch (BasicException ex) {
            return "";
        }
    }

    public final Properties getTicketLineProperties(Integer id) {
        try {
            byte[] properties = (byte[]) new StaticSentence(session, "select attributes "
                    + " from ticketlines where sequenceid = ?  ",
                    SerializerWriteInteger.INSTANCE,
                    SerializerReadBytes.INSTANCE).find(id);
            Properties attributes = new Properties();
            if (properties != null) {
                attributes.loadFromXML(new ByteArrayInputStream(properties));
            }
            return attributes;
        } catch (BasicException e) {

        } catch (IOException ex) {
            Logger.getLogger(DataLogicAdministration.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }


}
