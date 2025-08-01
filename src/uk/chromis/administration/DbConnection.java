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

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import uk.chromis.commons.dbmanager.DbUser;
import uk.chromis.pos.forms.DriverWrapper;

public class DbConnection {

    private static final StringBuilder newUrl = new StringBuilder();
    private static Connection conn = null;
    private static final String DRIVERCLASS = "com.mysql.cj.jdbc.Driver";
    private static final String DRIVER = "/lib/mysql-connector-java-8.0.23.jar";

    public static Connection getConnection(String server, String port, String dbName, String userName, String password) {
        newUrl.append("jdbc:mysql://");
        newUrl.append(server);
        newUrl.append(":");
        newUrl.append(port);
        newUrl.append("/");
        newUrl.append(dbName);
        newUrl.append("?zeroDateTimeBehavior=convert_To_NULL");

        try {
            ClassLoader cloader = new URLClassLoader(new URL[]{new File(DRIVER).toURI().toURL()});
            DriverManager.registerDriver(new DriverWrapper((Driver) Class.forName(DRIVERCLASS, true, cloader).getDeclaredConstructor().newInstance()));
            establishConnection(newUrl.toString(), userName, password);
        } catch (ClassNotFoundException | NoSuchMethodException | SecurityException | MalformedURLException | InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException | SQLException ex) {
            Logger.getLogger(DbConnection.class.getName()).log(Level.SEVERE, null, ex);
        }
        return conn;
    }

    public static Connection getConnection(DbUser dbUser) {
        conn = null;
        try {
            ClassLoader cloader = new URLClassLoader(new URL[]{new File(dbUser.getDbLibrary()).toURI().toURL()});
            DriverWrapper driverWrapper = new DriverWrapper((Driver) Class.forName(dbUser.getDbClass(), true, cloader).getDeclaredConstructor().newInstance());
            DriverManager.registerDriver(driverWrapper);
            establishConnection(dbUser.getURL(), dbUser.getUserName(), dbUser.getUserPassword());
        } catch (ClassNotFoundException | NoSuchMethodException | SecurityException | MalformedURLException | InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException | SQLException ex) {
            conn = null;
        }
        return conn;
    }

    private static void establishConnection(String url, String userName, String password) {
        try {
            conn = DriverManager.getConnection(url, userName, password);
        } catch (SQLException ex) {
            System.out.println("SQLException: " + ex.getMessage());
            System.out.println("SQLState: " + ex.getSQLState());
            System.out.println("VendorError: " + ex.getErrorCode());
        }
    }
}
