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


package uk.chromis.administration.systeminfo;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;
import uk.chromis.database.DatabaseConnection;
import uk.chromis.globals.SystemProperty;
import uk.chromis.pos.forms.AppConfig;
import uk.chromis.pos.util.AltEncrypter;

/**
 *
 * @author John
 */
public class SystemInfo {

    private Locale currentLocale;

    public static void GetSystemInfo() throws IOException {
        int mb = 1024 * 1024;
        Runtime runtime = Runtime.getRuntime();

        String sDBPassword = AppConfig.getString("database.password");
        String password = "";
        String databaseUser = AppConfig.getString("database.user");
        if (databaseUser != null && sDBPassword != null && sDBPassword.startsWith("crypt:")) {
            AltEncrypter cypher = new AltEncrypter("cypherkey" + databaseUser);
           password= cypher.decrypt(sDBPassword.substring(6));
        }

        DatabaseConnection testDb = new DatabaseConnection(AppConfig.getString("database.server"), AppConfig.getString("database.port"), databaseUser, password);

        //create a system info file in root folder
        String currentPath = System.getProperty("user.dir");
        File systemInfo = new File(currentPath + "/SystemInfo.txt");

        BufferedWriter writer = new BufferedWriter(new FileWriter(systemInfo));
        writer.write("Chromis System Info          \n");
        writer.write("-----------------------------------------------------\n");
        writer.write("Chromis Version      : " + AppConfig.getVersion() + "\n\n");
        writer.write("Operating System    : " + System.getProperty("os.name") + "\n\n");
        writer.write("Database                 : " + testDb.getDatabase() + "\n");
        writer.write("Database Version    : " + testDb.getDatabaseVersion() + "\n\n");
        writer.write("Java Vendor           : " + System.getProperty("java.vendor") + "\n");
        writer.write("Java Specification  : " + System.getProperty("java.specification.version") + "\n");
        writer.write("Java Version           : " + System.getProperty("java.version") + "\n\n");
        writer.write("\nFrom System properties       \n");
        writer.write("-----------------------------------------------------\n");
        writer.write("System Locale           : " + Locale.getDefault().toString() + "\n");
        writer.write("Tax Inclusive               : " + SystemProperty.TAXINCLUDED + "\n");
        writer.write("Integer                       : " + SystemProperty.INTEGER + "\n");
        writer.write("Double                       : " + SystemProperty.DOUBLE + "\n");
        writer.write("Currency                    : " + SystemProperty.CURRENCY + "\n");
        writer.write("Percent                      : " + SystemProperty.PERCENT + "\n");
        writer.write("Date                           : " + SystemProperty.DATE + "\n");
        writer.write("Time                          : " + SystemProperty.TIME + "\n");
        writer.write("Date-Time                 : " + SystemProperty.DATETIME + "\n");

        writer.close();

    }

}
