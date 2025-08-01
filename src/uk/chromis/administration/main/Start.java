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
package uk.chromis.administration.main;

import java.awt.Font;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import uk.chromis.administration.menu.CreateMenu;
import java.net.ServerSocket;
import java.sql.SQLException;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Locale;
import java.util.Properties;
import java.util.logging.Level;
import javafx.event.EventHandler;
import uk.chromis.dbmanager.panels.WarningLogo;
import uk.chromis.pos.forms.AppConfig;
import uk.chromis.pos.forms.LocalResource;
import javafx.scene.image.ImageView;
import javafx.stage.StageStyle;
import javafx.stage.WindowEvent;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;
import org.tinylog.Logger;
import uk.chromis.administration.menu.CheckedItems;
import uk.chromis.commons.dbmanager.DatabaseManager;
import uk.chromis.commons.dbmanager.DatabaseValidator;
import uk.chromis.commons.dbmanager.DbUtils;
import uk.chromis.commons.dialogs.JAlertPane;
import uk.chromis.commons.utils.TerminalInfo;
import uk.chromis.dbmanager.panels.RepairTriggersPanel;
import uk.chromis.dbmanager.panels.SplashLogo;
import uk.chromis.dbmanager.panels.UpdatePanel;
import uk.chromis.format.Formats;
import uk.chromis.globals.Company;
import uk.chromis.globals.IconFactory;
import uk.chromis.globals.SystemProperty;
import uk.chromis.pos.forms.ChromisFonts;

public class Start extends Application {

    public static AnchorPane INTERNALANCHOR;
    private static ServerSocket serverSocket;
    private static LogonController loginController;
    private static CreateMenu newmenu;
    public static Stage BASESTAGE;
    private final ImageView logo = new ImageView(getClass().getResource("/uk/chromis/administration/images/chromislogo-large.png").toString());
    private static SplashLogo splash;
    public static Locale defaultLocale = Locale.getDefault();

    public static void main(String[] args) {

        ChromisFonts.setFont("Liberation Serif");
        setUIFont(new FontUIResource(ChromisFonts.DEFAULTSWINGFONT));

        System.setProperty("tinylog.configuration", "adminlog.properties");
        Logger.info("Starting Administartion ..");
        Logger.info("Java Specification {}", System.getProperty("java.specification.version"));
        Logger.info("Java Version {} ", System.getProperty("java.version"));

        //check for config file
        String javaV = System.getProperty("java.version");
        if (Integer.parseInt(javaV.substring(0, javaV.indexOf("."))) < 11) {
            JAlertPane.showAlertDialog(JAlertPane.WARNING,
                    null,
                    //  null,
                    "Incorrect Java Version Found !!",
                    "Chromis and its associated application require Java 11 as a minimum.",
                    JAlertPane.OK_OPTION, true);
            System.exit(0);
        }

        splash = new SplashLogo();

        DatabaseValidator dbValidate = new DatabaseValidator();
        dbValidate.validate("chromisposconfig.properties");

        if (!registerApp()) {
            WarningLogo warning = new WarningLogo();
        }

        IconFactory.cacheIconsFromZip("/configuration/buttons.zip");
        IconFactory.cacheIconsFromFolder("configuration");

        AppConfig.getConfig();
        DatabaseManager dbMan = new DatabaseManager();
        try {
            dbMan.checkDatabase();
        } catch (SQLException ex) {
            java.util.logging.Logger.getLogger(Start.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        
//        DatabaseLogic.getInstance().runSimpleSQL("delete from databasechangelog where id like 'populate resources Table entry id =%'");
//        DatabaseLogic.getInstance().runSimpleSQL("delete from databasechangelog where id like 'populate resources Table entry id =%'");
//        DatabaseLogic.getInstance().runSimpleSQL("delete from databasechangelog where id like 'populate resources Table entry id =%'");
        
//        if (SystemProperty.USERCOUNTRY != null) {
//            Locale.setDefault(new Locale(SystemProperty.USERLANGUAGE, SystemProperty.USERCOUNTRY, SystemProperty.USERVARIANT));
//        }
        // Set the format patterns
        Formats.setIntegerPattern(SystemProperty.INTEGER);
        Formats.setDoublePattern(SystemProperty.DOUBLE);
        Formats.setCurrencyPattern(SystemProperty.CURRENCY);
        Formats.setPercentPattern(SystemProperty.PERCENT);
        Formats.setDatePattern(SystemProperty.DATE);
        Formats.setTimePattern(SystemProperty.TIME);
        Formats.setDateTimePattern(SystemProperty.DATETIME);

//        Locale currentLocale = new Locale(SystemProperty.USERCOUNTRY, SystemProperty.USERLANGUAGE);
//        String pattern = null;
//        if (SystemProperty.CURRENCY == null || SystemProperty.CURRENCY.isEmpty()) {
//            NumberFormat format = NumberFormat.getCurrencyInstance(currentLocale);
//            DecimalFormatSymbols dfs = new DecimalFormatSymbols(currentLocale);
//            pattern = ((DecimalFormat) format).toLocalizedPattern();
//            Formats.setCurrencyPattern("'" + dfs.getCurrencySymbol() + "'" + pattern.substring(1));
//        }
        //this test indicates that the admin is greater than the database version
        //running, updates the database using liquibase update scripts
        if (AppConfig.getVersionInt() < LocalResource.APP_VERSIONINT) {
            splash.deleteSplashLogo();
            UpdatePanel update = new UpdatePanel();
            System.exit(0);
        }

        if (AppConfig.getVersionInt() != LocalResource.APP_VERSIONINT) {
            JAlertPane.showAlertDialog(JAlertPane.WARNING,
                    null,
                    " Versions do not match !!",
                    "\n The Chromis database and this application versions do not match. ",
                    JAlertPane.OK_OPTION, true);
            System.exit(0);
        }

        if (DbUtils.getTriggerCount() < 35) {
            splash.deleteSplashLogo();
            RepairTriggersPanel repair = new RepairTriggersPanel(false);
            System.exit(0);
        }

        if (DbUtils.getViewCount() != 1) {
            splash.deleteSplashLogo();
            RepairTriggersPanel repair = new RepairTriggersPanel(false);
            System.exit(0);
        }

        //Build company resource bundle
        Properties companyMap = new Properties();
        companyMap.put("company.name", Company.NAME);
        companyMap.put("company.addressline1", Company.ADDRESSLINE1);
        companyMap.put("company.addressline2", Company.ADDRESSLINE2);
        companyMap.put("company.addressline3", Company.ADDRESSLINE3);
        companyMap.put("company.postcode", Company.POSTCODE);
        companyMap.put("company.taxnumber", Company.TAXNUMBER);
        companyMap.put("company.phone", Company.PHONENUMBER);
        companyMap.put("company.email", Company.EMAILADDR);
        companyMap.put("company.website", Company.WEBSITE);
        companyMap.put("company.registartionnumber", Company.REGISTRATIONNUMBER);

        try (FileOutputStream fos = new FileOutputStream(System.getProperty("user.dir") + "/locales/company.properties")) {
            companyMap.store(fos, null);
        } catch (Exception e) {
            System.out.println("Error saving resource bundle to file: " + e.getMessage());
        }

        //this tests if the application needs to be updated
//        if (AppConfig.getVersionInt() > LocalResource.APP_VERSIONINT) {
//            AppConfig.putInt("application.versionint", AppConfig.getVersionInt());
//            AppConfig.put("application.version", AppConfig.getVersion());
//            JAlertPane.showAlertDialog(JAlertPane.WARNING,
//                    null,
//                    "\n  Database and Application version do not match.\n\n  Chromis Administration needs to be updated.\n",
//                    "  Please run 'Chromis Installer' to update the files.",
//                    JAlertPane.OK_OPTION, true);
//            System.exit(0);
//
//            //this ready for automatic updater
////            try {
////                String fileName = "chromisupdater.exe";
////                Runtime.getRuntime().exec("cmd /c start \"cmd\"  /b  /d " + "\"" + currentDir + "\" " + fileName);
////            } catch (IOException ex) {
////                Logger.getLogger(Start.class.getName()).log(Level.SEVERE, null, ex);
////            }
//
//        }
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {

//        try {
//            Stage test = new Stage();
//            test = null;
//        } catch (ExceptionInInitializerError ex) {
//            JAlertPane.showAlertDialog(JAlertPane.WARNING,
//                    null,
//                    " JavaFX missing !!",
//                    "\n Chromis and its associated application require JavaFX to be present, this appears to be missing.",
//                    JAlertPane.OK_OPTION, true);
//            System.exit(0);
//        }
        setUIFont(new FontUIResource(new Font("Liberation Serif", Font.PLAIN, 16)));

        CheckedItems.getInstance().setOption("webcam", TerminalInfo.isWebCamActive());

        BASESTAGE = primaryStage;

        LocalResource.addResource("dbpermissions");
        LocalResource.addResource("chromis_resource");
        LocalResource.addResource("tooltips");
        LocalResource.addResource("report_labels");

        //Hand over control to the main application code
        splash.deleteSplashLogo();
        Stage logonStage = new Stage();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/uk/chromis/administration/main/startup.fxml"), LocalResource.resources);
        Parent root = loader.load();
        loginController = loader.getController();
        logonStage.setTitle(LocalResource.getString("title.adminApplication") + " v" + LocalResource.APP_VERSION);

        int defaultWidth = 475;
        int defaultHeight = 300;

        Scene scene = new Scene(root, defaultWidth, defaultHeight);
        scene.getStylesheets().add(LocalResource.cssResource);
        logonStage.setScene(scene);
        logonStage.setX(AppConfig.getScreenSize().width / 2 - (defaultWidth / 2));
        logonStage.setY(AppConfig.getScreenSize().height / 2 - (defaultHeight / 2));
        logonStage.initStyle(StageStyle.UNDECORATED);
        logonStage.alwaysOnTopProperty();
        logonStage.showAndWait();

        loader = new FXMLLoader(getClass().getResource("/uk/chromis/administration/main/root.fxml"), LocalResource.resources);
        root = loader.load();
        StartController rootController = loader.getController();
        primaryStage.setTitle(LocalResource.getString("title.adminApplication") + " v" + LocalResource.APP_VERSION);

        defaultWidth = 1200;
        defaultHeight = 993;

        if (AppConfig.getScreenSize().width == 1024){
            defaultWidth = 1024;
        }
        
        if (AppConfig.getInt("width") > 1023 && (AppConfig.getInt("width") < AppConfig.getScreenSize().width + 1)) {
            defaultWidth = AppConfig.getInt("width");
        }

        if (AppConfig.getInt("height") > 767 && (AppConfig.getInt("height") < AppConfig.getScreenSize().height + 1)) {
            defaultHeight = AppConfig.getInt("height");
        }

        //check screen res and ware if small
        if (defaultWidth == 1024) {
            JAlertPane.showAlertDialog(JAlertPane.WARNING,
                    null,
                    LocalResource.getString("msg.resolution"),
                    LocalResource.getString("msg.resolutionwarning"),
                    JAlertPane.OK_OPTION, true);
        }

        scene = new Scene(root, defaultWidth, defaultHeight);
        scene.getStylesheets().add(LocalResource.cssResource);
        primaryStage.setScene(scene);
        primaryStage.setX(AppConfig.getScreenSize().width / 2 - (defaultWidth / 2));
        primaryStage.setY(AppConfig.getScreenSize().height / 2 - (defaultHeight / 2));
        primaryStage.setMinWidth(1024);
        primaryStage.setMinHeight(768);
        primaryStage.setHeight(defaultHeight);
        primaryStage.setWidth(defaultWidth);

        primaryStage.getIcons().add(IconFactory.getImage(("logo.png")));

        primaryStage.setOnCloseRequest(new EventHandler<WindowEvent>() {
            @Override
            public void handle(WindowEvent event) {
//                AppConfig.putDouble("StageWidth", primaryStage.widthProperty().getValue());
//                AppConfig.putDouble("StageHeight", primaryStage.heightProperty().getValue());
                System.exit(0);
//                Alert alert = new Alert(Alert.AlertType.WARNING);
//                alert.setTitle(null);
//                alert.setHeaderText(LocalResource.getString("alert.closeEvent"));
//                alert.setX(primaryStage.getX() + (primaryStage.getWidth() / 2) - 120);
//                alert.setY(primaryStage.getY() + (primaryStage.getHeight() / 2) - 200);
//                alert.initStyle(StageStyle.UNDECORATED);
//                alert.initModality(Modality.APPLICATION_MODAL);
//                DialogPane dialogPane = alert.getDialogPane();
//                dialogPane.getStylesheets().add(LocalResource.cssResource);
//                dialogPane.getStyleClass().add("myDialog");
//                alert.setContentText(LocalResource.getString("alert.closeNotice") + "\n\n");
//                alert.showAndWait();
//                event.consume();
            }
        });
        primaryStage.show();

        INTERNALANCHOR = rootController.getInternalAnchor();
        newmenu = new CreateMenu(rootController.getMenuBar());
        newmenu.populateLogoutMenu();
        newmenu.setPermission(loginController.getPermissions(), loginController.getUserRightsLevel());
        newmenu.populateLogoutMenu();
    }

    public static String getActiveUser() {
        return loginController.getActiveUser();
    }

    public static String getActiveUserId() {
        return loginController.getUserId();
    }

    public static Integer getUserRightsLevel() {
        return (loginController.getUserRightsLevel() == 9) ? 10 : loginController.getUserRightsLevel();
    }

    public static HashSet<String> getPermissions() {
        return loginController.getPermissions();
    }

    public static String getRole() {
        return loginController.getRole();
    }

    public static boolean registerApp() {
        //prevent multiple instances running on same machine, Socket is never used in app
        try {
            serverSocket = new ServerSocket(65327, 1, InetAddress.getLocalHost());
        } catch (IOException ex) {
            return false;
        }
        return true;
    }

    public static Boolean hasPermission(String rights) {
        return loginController.getPermissions().contains(rights);
    }

    private static void setUIFont(FontUIResource f) {
        Enumeration keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource) {
                UIManager.put(key, f);
            }
        }
    }

}
