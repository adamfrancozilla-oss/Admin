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


package uk.chromis.pos.forms;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Paths;
import java.text.MessageFormat;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import javafx.scene.control.Alert;
import uk.chromis.administration.main.Start;
import uk.chromis.commons.dialogs.JAlertPane;
import uk.chromis.globals.SystemProperty;

/**
 *
 * @author John
 */
public class LocalResource implements Versions {

    public static final String APP_NAME = "Chromis Admin";
    public static final String APP_ID = "chromisadmin";

    private static final List<ResourceBundle> localResources = new LinkedList<>();
    public static ResourceBundle resources;
    public static String cssResource = null;
    private static String cLocale = "";
    private static String localePath = System.getProperty("user.dir") + "/locales/";
    public static String locale = Start.defaultLocale.toString();
    private static String rLocale = "";

    static {

        cLocale = "";
        try {
            cLocale = ((SystemProperty.USERLANGUAGE == null || SystemProperty.USERLANGUAGE.isEmpty()) ? "" : SystemProperty.USERLANGUAGE)
                    + (((SystemProperty.USERLANGUAGE != null && !SystemProperty.USERLANGUAGE.isEmpty())
                    && (SystemProperty.USERCOUNTRY != null && !SystemProperty.USERCOUNTRY.isEmpty())) ? "_" : "")
                    + ((SystemProperty.USERCOUNTRY == null) ? "" : SystemProperty.USERCOUNTRY);
            cLocale = (cLocale == null || cLocale.isEmpty()) ? "_" + Locale.getDefault().toString() : "_" + cLocale;
        } catch (ExceptionInInitializerError ex) {

        }

        rLocale = cLocale;
        File f = new File(localePath + "chromisadmin" + rLocale + ".properties");
        if (!f.exists() || f.isDirectory()) {
            rLocale = "";
        }

        try {
            resources = buildResources(localePath + "chromisadmin" + rLocale + ".properties");
        } catch (ExceptionInInitializerError | MissingResourceException ex) {
        }
        localResources.add(resources);

        try {
            cssResource = Paths.get(System.getProperty("user.dir") + "/cssStyles/chromisadmin.css").toUri().toURL().toExternalForm();
        } catch (MalformedURLException ex) {
            cssResource = "";
        }
    }

    private static ResourceBundle buildResources(String propertiesFileLocation) {
        try {
            InputStream propStrStream = new FileInputStream(new File(propertiesFileLocation));

            return (ResourceBundle) new PropertyResourceBundle(propStrStream);
        } catch (FileNotFoundException ex) {
            missingAlert();
        } catch (IOException ex) {
            missingAlert();
        }
        return null;
    }

    private static void missingAlert() {
        JAlertPane.showAlertDialog(JAlertPane.WARNING,
                null,
                "\n  Unable to find default locale file \n",
                "\n 'chromispos.properties' cannot be found, please try reinstalling the application.",
                JAlertPane.OK_OPTION, true);
        System.exit(0);
    }

    public static ResourceBundle getResource(String resource) {
        //check if file exists first, if not set to default
        rLocale = cLocale;
        File f = new File(System.getProperty("user.dir") + "/locales/" + resource + rLocale + ".properties");
        if (!f.exists() && !f.isDirectory()) {
            rLocale = "";
        }

        try {
            return (ResourceBundle) new PropertyResourceBundle(new FileInputStream(localePath + resource + rLocale + ".properties"));
        } catch (FileNotFoundException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Missing Properties File");
            alert.setHeaderText("\nUnable to locate resource file\n\n");
            alert.setContentText(localePath + resource + rLocale + ".properties");
            alert.showAndWait();
        } catch (IOException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Missing Properties File");
            alert.setHeaderText("\nUnable to locate resource file\n\n");
            alert.setContentText(localePath + resource + rLocale + ".properties");
            alert.showAndWait();
        }

        return null;
    }

    private static void missingPropertiesFile(String resource) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Missing Properties File");
        alert.setHeaderText("\nUnable to locate file\n\n");
        alert.setContentText(resource);
        alert.showAndWait();
        System.exit(0);
    }

    public static void addResource(String resource) {
        rLocale = cLocale;
        File f = new File(localePath + resource + rLocale + ".properties");
        if (!f.exists() || f.isDirectory()) {
            rLocale = "";
        }

        try {
            ResourceBundle rb = buildResources(localePath + resource + rLocale + ".properties");
            localResources.add(rb);
        } catch (ExceptionInInitializerError | MissingResourceException ex) {
        }

    }

    public static String getString(String sKey) {
        if (sKey == null) {
            return null;
        } else {
            for (ResourceBundle r : localResources) {
                try {
                    return r.getString(sKey);
                } catch (MissingResourceException e) {
                }
            }
        }
        return "!! " + sKey + " !!";
    }

    public static String getString(String sKey, Integer length) {
        if (sKey == null) {
            return null;
        } else {
            for (ResourceBundle r : localResources) {
                try {
                    return String.format("%1$-" + length + "s", r.getString(sKey));
                } catch (MissingResourceException e) {
                }
            }
        }
        return "!! " + sKey + " !!";
    }

    public static String getString(Integer length, String sKey) {
        if (sKey == null) {
            return null;
        } else {
            for (ResourceBundle r : localResources) {
                try {
                    return String.format("%1$" + length + "s", r.getString(sKey));
                } catch (MissingResourceException e) {
                }
            }
        }
        return "!! " + sKey + " !!";
    }

    public static String getString(String sKey, Object... sValues) {

        if (sKey == null) {
            return null;
        } else {
            for (ResourceBundle r : localResources) {
                try {
                    return MessageFormat.format(r.getString(sKey), sValues);
                } catch (MissingResourceException e) {
                }
            }
            return "!! " + sKey + " !!";
        }
    }

}
