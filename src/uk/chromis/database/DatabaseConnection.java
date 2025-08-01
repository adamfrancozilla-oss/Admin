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


package uk.chromis.database;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import org.tinylog.Logger;

import java.sql.*;
import uk.chromis.pos.forms.DriverWrapper;

public class DatabaseConnection {

    private Connection connection;
    private String userName = null;
    private String password = null;
    private String mariaDbURL = null;
    private String mySqlURL = null;
    private String database;
    private String dbVersion;

    //makes an assumption that mysql jdbc is used
    public DatabaseConnection(String server, String port, String userName, String password) {
        mariaDbURL = "jdbc:mariadb://" + server + ":" + port + "/";
        mySqlURL = "jdbc:mysql://" + server + ":" + port + "/";
        connection = getConnection(mySqlURL, "com.mysql.cj.jdbc.Driver", userName, password);
        this.userName = userName;
        this.password = password;
    }

    public Boolean isGoodVersion() {
        if (connection == null) {
            return false;
        }

        //try for mariadb first using mariadb jdbc connector
        try {
            DatabaseMetaData metaMySQL = connection.getMetaData();
            if (metaMySQL.getDatabaseProductVersion().contains("MariaDB")) {
                Connection mariaDB = getConnection(mariaDbURL, "org.mariadb.jdbc.Driver", userName, password);
                if (mariaDB != null) {
                    try {
                        DatabaseMetaData metaMariaDB = mariaDB.getMetaData();
                        dbVersion = metaMariaDB.getDatabaseProductVersion();
                        database = "MariaDB";
                        if (metaMariaDB.getDatabaseMajorVersion() >= 10) {
                            return true;
                        }
                    } catch (SQLException e) {
                        return false;
                    }
                }
            }
            database = "MySQL";
            dbVersion = metaMySQL.getDatabaseProductVersion();
            if (metaMySQL.getDatabaseMajorVersion() >= 8) {
                return true;
            }
        } catch (SQLException ignored) {
        }

        Connection mySQL = getConnection(mySqlURL, "com.mysql.cj.jdbc.Driver", userName, password);
        // check the MySql version
        try {
            DatabaseMetaData meta = mySQL.getMetaData();
            if (meta.getDatabaseMajorVersion() >= 8) {
                return true;
            }
        } catch (SQLException ignored) {
        }
        return false;
    }

    public String getDatabase(){
        return database;
    }
    
    public String getDatabaseVersion(){
        return dbVersion;
    }
    
    private Connection getConnection(String url, String dbClass, String userName, String password) {
        Logger.info("get database connection");
        try {
            ClassLoader cloader = new URLClassLoader(new URL[]{new File(dbClass).toURI().toURL()});
            DriverManager.registerDriver(new DriverWrapper((Driver) Class.forName(dbClass, true, cloader).getDeclaredConstructor().newInstance()));
            connection = (Connection) DriverManager.getConnection(url, userName, password);
            DriverManager.setLoginTimeout(1);
        } catch (SQLException ex) {
            System.out.println("In error");
        } catch (MalformedURLException | ClassNotFoundException | NoSuchMethodException | SecurityException | InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException ex) {

        }
        return connection;
    }
}
