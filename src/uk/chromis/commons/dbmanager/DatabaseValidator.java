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


package uk.chromis.commons.dbmanager;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import org.apache.commons.configuration.ConfigurationException;
import org.apache.commons.configuration.PropertiesConfiguration;
import uk.chromis.commons.dialogs.JAlertPane;

/**
 *
 * @author John
 */
public class DatabaseValidator {

    private final String currentDir = System.getProperty("user.dir");
    private static PropertiesConfiguration config;

    public DatabaseValidator() {

    }

    public void validate(String propertiesFile) {
        //Check if the properties file exists
        File configFile = new File(currentDir + "/" + propertiesFile);
        if (!configFile.exists() || configFile.isDirectory()) {
            JAlertPane.showAlertDialog(JAlertPane.ERROR,
                    null,
                    "\n  Unable to find  'chromisconfig.properties'  file !\n",
                    "  Please run 'TerminalConfig' or 'ChromisCreateDatabase'\n to create file.",
                    JAlertPane.OK_OPTION, true);
            System.exit(0);
        }

        //Check if properties file has database properties
        try {
            config = new PropertiesConfiguration(configFile);
        } catch (ConfigurationException e) {
            JAlertPane.showAlertDialog(JAlertPane.WARNING,
                    null,
                    "\nRead Error !\n",
                    " Unable to read '" + propertiesFile + "' !\n",
                    JAlertPane.OK_OPTION, true);
            System.exit(0);
        }

        if (config.isEmpty()) {
            JAlertPane.showAlertDialog(JAlertPane.WARNING,
                    null,
                    "\nEmpty Configuration File !\n",
                    " Unable to read '" + propertiesFile + "' !. File is empty.\n",
                    JAlertPane.OK_OPTION, true);
            System.exit(0);
        }

        Boolean configGood = true;
        for (String s : new ArrayList<>(Arrays.asList("database.user", "database.password", "database.server", "database.port",
                "database.name", "database.library", "database.class"))) {
            if (config.containsKey(s)) {
                if (config.getString(s, null) == null || config.getString(s).trim().isBlank()) {
                    configGood = false;
                }
            } else {
                configGood = false;
            }
        }

        if (!configGood) {
            JAlertPane.showAlertDialog(JAlertPane.WARNING,
                    null,
                    "\nConfiguration File Issue !\n",
                    " '" + propertiesFile + "' is missing a database setting or the setting is empty.\n",
                    JAlertPane.OK_OPTION, true);
            // splash.deleteSplashLogo();
            System.exit(0);
        }

    }

}
