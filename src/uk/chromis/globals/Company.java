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


package uk.chromis.globals;

import java.awt.Image;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.Datas;
import uk.chromis.data.loader.PreparedSentence;
import uk.chromis.data.loader.SerializerReadString;
import uk.chromis.data.loader.SerializerWriteBasic;
import uk.chromis.data.loader.SerializerWriteString;
import uk.chromis.data.loader.Session;
import uk.chromis.data.loader.SessionFactory;
import uk.chromis.data.loader.StaticSentence;

/**
 *
 * @author John
 */
public class Company {

    private static Object m_result;
    private static Image m_image;
    private static Session session;

    public static String NAME;
    public static String ADDRESSLINE1;
    public static String ADDRESSLINE2;
    public static String ADDRESSLINE3;
    public static String POSTCODE;
    public static String PHONENUMBER;
    public static String TAXNUMBER;
    public static String EMAILADDR;
    public static String WEBSITE;
    public static String REGISTRATIONNUMBER;

    static {

        session = SessionFactory.getInstance().getSession();

        NAME = getString("NAME");
        ADDRESSLINE1 = getString("ADDRESSLINE1");
        ADDRESSLINE2 = getString("ADDRESSLINE2");
        ADDRESSLINE3 = getString("ADDRESSLINE3");
        POSTCODE = getString("POSTCODE");
        PHONENUMBER = getString("PHONENUMBER");
        TAXNUMBER = getString("TAXNUMBER");
        EMAILADDR = getString("EMAILADDR");
        WEBSITE = getString("WEBSITE");
        REGISTRATIONNUMBER = getString("REGISTRATIONNUMBER");

    }

    public static void reload() {
        NAME = getString("NAME");
        ADDRESSLINE1 = getString("ADDRESSLINE1");
        ADDRESSLINE2 = getString("ADDRESSLINE2");
        ADDRESSLINE3 = getString("ADDRESSLINE3");
        POSTCODE = getString("POSTCODE");
        PHONENUMBER = getString("PHONENUMBER");
        TAXNUMBER = getString("TAXNUMBER");
        EMAILADDR = getString("EMAILADDR");
        WEBSITE = getString("WEBSITE");
        REGISTRATIONNUMBER = getString("REGISTRATIONNUMBER");
    }

    private static String getString(String constant) {
        try {
            m_result = new PreparedSentence(session,
                    "select uservalue from companydetails where constant = ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadString.INSTANCE).find(constant);
        } catch (BasicException e) {
            System.out.println("Error in Constant read string!! ");
        }
        return (m_result == null ? "" : (String) m_result);
    }

    public static void updateCompanyDetail(String constant, String value) {
        try {
            new StaticSentence(session, "update companydetails set uservalue = ? where constant = ? ", new SerializerWriteBasic(new Datas[]{
                Datas.STRING,
                Datas.STRING
            })).exec(value, constant);
        } catch (BasicException ex) {
            System.out.println("Update error !!");
        }
    }

}
