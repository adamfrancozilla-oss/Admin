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
package uk.chromis.dbmanager.panels;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.exception.DatabaseException;
import liquibase.exception.LiquibaseException;
import liquibase.resource.ClassLoaderResourceAccessor;
import net.miginfocom.swing.MigLayout;
import uk.chromis.administration.DatabaseLogic;
import uk.chromis.administration.menu.UserDefinedActions;
import uk.chromis.commons.dialogs.JAlertPane;
import uk.chromis.data.loader.ConnectionFactory;
import uk.chromis.globals.SystemProperty;
import uk.chromis.pos.forms.AppConfig;
import uk.chromis.pos.forms.LocalResource;

public class UpdatePanel extends JDialog {

    private final JPanel updatePanel = new JPanel(new MigLayout("insets 3 0 3 0", "[][][]", "[]0[50:20:25]5[25][25]"));
    private final Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
    private final int centreX = screenSize.width / 2;
    private final int centreY = screenSize.height / 2;
    private JButton btnUpdate;
    private JLabel textLabel;
    private JFrame frame = new JFrame();
    private JButton btnBackup = new JButton("Backup");

    public UpdatePanel() {
        super((Window) null);
        setModal(true);
        createPage();
        setLocation(centreX - 280, centreY - 165);
        setSize(560, 330);
        setUndecorated(true);
        add(updatePanel);
        setVisible(true);

    }

    private void createPage() {
        String currentPath = System.getProperty("user.dir");
        JLabel imageLabel = new JLabel();
        textLabel = new JLabel();
        btnUpdate = new JButton("Update");

        JButton btnExit = new JButton("Exit");
        JLabel version = new JLabel();
        JLabel dbVersion = new JLabel();
        imageLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/uk/chromis/administration/images/verchromislogo.png")));
        textLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/uk/chromis/administration/images/updaterequired.png")));

        version.setText("Current Version    : " + LocalResource.APP_VERSION + "       ");
        version.setForeground(new Color(29, 15, 191));
        version.setPreferredSize(new Dimension(300, 25));
        dbVersion.setText("Database Version : " + AppConfig.getVersion() + "         ");
        dbVersion.setForeground(new Color(29, 15, 191));
        dbVersion.setPreferredSize(new Dimension(300, 25));

        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        try (InputStream stream = loader.getResourceAsStream("./uk/chromis/fonts/Courgette-Regular.ttf")) {
            Font font = Font.createFont(Font.TRUETYPE_FONT, stream);
            font = font.deriveFont(Font.BOLD, 16);
            version.setFont(font);
            dbVersion.setFont(font);
            btnBackup.setFont(font);
            btnUpdate.setFont(font);
            btnExit.setFont(font);
        } catch (FontFormatException | IOException ex) {
            version.setFont(new Font("Serif", 3, 16));
            dbVersion.setFont(new Font("Serif", 3, 16));
            btnBackup.setFont(new Font("Serif", 3, 16));
            btnUpdate.setFont(new Font("Serif", 3, 16));
            btnExit.setFont(new Font("Serif", 3, 16));
        }

        updatePanel.add(imageLabel, "height ::157, span, wrap");
        updatePanel.add(version, "height ::20, width ::300, span, wrap, align right");
        updatePanel.add(dbVersion, "height ::20, width ::300,  span, wrap, align right");
        updatePanel.add(textLabel, "width ::480 , span, wrap, height :35:");

        updatePanel.add(btnBackup, "skip, span 2, width 200:200: ");
        updatePanel.add(btnExit, "width :200:,  align right ");
        updatePanel.add(btnUpdate, "skip, span 2, width 200:200: ");
        updatePanel.add(btnExit, "width :200:,  align right ");

        updatePanel.setBackground(Color.white);
        updatePanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createRaisedBevelBorder(), BorderFactory.createLoweredBevelBorder()));
        btnExit.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                System.exit(0);
            }
        });

        btnUpdate.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                btnUpdate.setVisible(false);
                textLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/uk/chromis/administration/images/updating.png")));
                worker.execute();
            }
        });

        btnBackup.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {

                worker2.execute();

                if (btnBackup.isEnabled()) {
                    JPanel pBackup = new JPanel();
                    JLabel lblBackup = new JLabel("Backing up database");
                    lblBackup.setFont(new Font("Arial", Font.BOLD, 30));
                    pBackup.add(lblBackup);
                    pBackup.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createRaisedBevelBorder(), BorderFactory.createLoweredBevelBorder()));
                    frame.add(pBackup);
                    frame.setAlwaysOnTop(true);
                    frame.setSize(450, 65);
                    frame.setLocationRelativeTo(null);
                    frame.setUndecorated(true);
                    frame.setVisible(true);
                }
                btnBackup.setEnabled(false);
            }
        });

    }

    public void deleteUpdateLogo() {
        this.setVisible(false);
        this.dispose();
    }

    SwingWorker<Void, Void> worker2 = new SwingWorker<Void, Void>() {
        @Override
        protected Void doInBackground() throws Exception {
            String currentPath = System.getProperty("user.dir");
            DateFormat df = new SimpleDateFormat(SystemProperty.DATE);
            String backupName = AppConfig.getDatabaseName() + "_Pre-update_" + df.format(new java.util.Date()) + ".sql";
            String dirname = System.getProperty("user.dir") == null ? "./" : System.getProperty("user.dir");

            String linuxCmd = (AppConfig.getOS().equalsIgnoreCase("windows")) ? "" : "--column-statistics=0";
            String db = "mysqldump "
                    + " --host " + AppConfig.getDatabaseServer()
                    + " -P " + AppConfig.getDatabasePort()
                    + " -u " + AppConfig.getDatabaseUser()
                    + " -p" + AppConfig.getClearDatabasePassword()
                    + " --events --databases --routines --triggers --add-drop-database --add-drop-trigger --add-drop-table --hex-blob --add-locks "
                    + linuxCmd
                    + " " + AppConfig.getDatabaseName()
                    + " > \"" + currentPath + "/" + backupName
                    + "\"";

            String cmdarray;
            if (AppConfig.getOS().equalsIgnoreCase("windows")) {
                cmdarray = "cmd.exe /c " + db;
            } else {
                cmdarray = System.getProperty("user.dir") + "/backup.sh";
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(cmdarray))) {
                    writer.write("#!/bin/sh");
                    writer.write("\n");
                    writer.write("\n");
                    writer.write(db);
                    writer.write("\n");
                    writer.close();
                }
            }

            try {
                Process exec = Runtime.getRuntime().exec(cmdarray);
                try {
                    if (exec.waitFor() == 0) {
                        frame.dispose();
                        JAlertPane.messageBox(JAlertPane.INFORMATION, "Backup Completed \n\n" + currentPath + "\\" + backupName, 16, new Dimension(125, 50), JAlertPane.OK_OPTION);
                    } else {
                        frame.dispose();
                        InputStream errorStream = exec.getErrorStream();
                        byte[] buffer = new byte[errorStream.available()];
                        errorStream.read(buffer);
                        System.out.println(buffer.toString());
                        JAlertPane.messageBox(JAlertPane.WARNING, "Database Backup Failed", 16, new Dimension(125, 50), JAlertPane.OK_OPTION);
                    }
                } catch (InterruptedException ex) {
                    frame.dispose();
                    JAlertPane.messageBox(JAlertPane.WARNING, "Database Backup Failed", 16, new Dimension(125, 50), JAlertPane.OK_OPTION);
                    Logger.getLogger(UserDefinedActions.class.getName()).log(Level.SEVERE, null, ex);
                }
            } catch (IOException ex) {
                frame.dispose();
                JAlertPane.messageBox(JAlertPane.WARNING, "Database Backup Failed", 16, new Dimension(125, 50), JAlertPane.OK_OPTION);
                Logger.getLogger(UpdatePanel.class.getName()).log(Level.SEVERE, null, ex);
            }
            frame.dispose();
            return null;
        }
    };

    SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
        @Override
        protected Void doInBackground() throws Exception {
            String currentDir = System.getProperty("user.dir");
            Connection connection = ConnectionFactory.getInstance().getConnection();
            try {

                String changelog = "uk/chromis/pos/liquibase/update/updatedb.xml";

                Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery("select count(*) from databasechangelog where id = 'Schema End Marker 1.48'");
                while (rs.next()) {
                    if (rs.getInt(1) == 1) {
                        changelog = "uk/chromis/pos/liquibase/update/updatedb_V2.xml";
                    }
                }

                Database database = DatabaseFactory.getInstance().findCorrectDatabaseImplementation(new JdbcConnection(connection));
                database.setDatabaseChangeLogTableName("databasechangelog");
                database.setDatabaseChangeLogLockTableName("databasechangeloglock");
                Liquibase liquibase = new Liquibase("uk/chromis/pos/liquibase/update/processresources.xml", new ClassLoaderResourceAccessor(), database);
                liquibase.update("implement");

                String sql = "delete from databasechangelog where id like 'populate resources Table entry id =%'";
                stmt = connection.createStatement();
                stmt.execute(sql);
                connection.commit();

                sql = "delete from databasechangelog where id like 'update resources Table entry id =%'";
                stmt = connection.createStatement();
                stmt.execute(sql);
                connection.commit();

                sql = "delete from databasechangelog where id like 'Copy basecontent where content is empty'";
                stmt = connection.createStatement();
                stmt.execute(sql);
                connection.commit();

                database = DatabaseFactory.getInstance().findCorrectDatabaseImplementation(new JdbcConnection(connection));
                database.setDatabaseChangeLogTableName("databasechangelog");
                database.setDatabaseChangeLogLockTableName("databasechangeloglock");
                liquibase = new Liquibase(changelog, new ClassLoaderResourceAccessor(), database);
                liquibase.update("implement");

//
//                Class.forName("com.mysql.cj.jdbc.Driver");
//                Connection con = DriverManager.getConnection(
//                        "jdbc:mysql://" + AppConfig.getDatabaseServer() + ":" + AppConfig.getDatabasePort() + "/chromisupdates",
//                        AppConfig.getDatabaseUser(), AppConfig.getClearDatabasePassword());
//
//                //Save the update file in the database for the pos devices
//                String querySetLimit = "SET GLOBAL max_allowed_packet=200000000;";
//                Statement stSetLimit = con.createStatement();
//                stSetLimit.execute(querySetLimit);
//                con.close();
//
//                con = DriverManager.getConnection(
//                        "jdbc:mysql://" + AppConfig.getDatabaseServer() + ":" + AppConfig.getDatabasePort() + "/chromisupdates",
//                        AppConfig.getDatabaseUser(), AppConfig.getClearDatabasePassword());
//
//                //clean the systemupdate table
//                PreparedStatement pstmt;
//                pstmt = con.prepareStatement("delete from systemupdate");
//                pstmt.executeUpdate();
//
//                //create entry for chromis administration
//                String filePath = currentDir + "/updates/ChromisAdministration.exe";
//                String zipFilePath = currentDir + "/updates/admin.zip";
//                String removeFilePath = currentDir + "/updates/adminremove.txt";
//
//                File file = new File(filePath);
//                File zipFile = new File(zipFilePath);
//                File removeFile = new File(removeFilePath);
//                if (file.exists() && !file.isDirectory()) {
//                    InputStream inputStream = new FileInputStream(file);
//                    String md5 = org.apache.commons.codec.digest.DigestUtils.md5Hex(inputStream);
//                    inputStream.close();
//
//                    inputStream = new FileInputStream(file);
//                    InputStream zipInputStream = null;
//                    if (zipFile.exists() && !zipFile.isDirectory()) {
//                        zipInputStream = new FileInputStream(zipFile);
//                    }
//
//                    InputStream removeInputStream = null;
//                    if (removeFile.exists() && !removeFile.isDirectory()) {
//                        removeInputStream = new FileInputStream(removeFile);
//                    }
//
//                    String sql = "insert into systemupdate (application, filehash, additionalfiles, updatefile, removeditems ) values (? ,? ,? ,?, ?)";
//                    pstmt = con.prepareStatement(sql);
//                    pstmt.setString(1, "ChromisAdministration");
//                    pstmt.setString(2, md5);
//                    pstmt.setBlob(3, zipInputStream);
//                    pstmt.setBlob(4, inputStream);
//                    pstmt.setBlob(5, removeInputStream);
//                    pstmt.executeUpdate();
//                }
//
//                //create entry for chromis pos
//                filePath = currentDir + "/updates/ChromisPos.exe";
//                zipFilePath = currentDir + "/updates/pos.zip";
//                removeFilePath = currentDir + "/updates/posremove.txt";
//
//                file = new File(filePath);
//                zipFile = new File(zipFilePath);
//                removeFile = new File(removeFilePath);
//                if (file.exists() && !file.isDirectory()) {
//                    InputStream inputStream = new FileInputStream(file);
//                    String md5 = org.apache.commons.codec.digest.DigestUtils.md5Hex(inputStream);
//                    inputStream.close();
//
//                    inputStream = new FileInputStream(file);
//                    InputStream zipInputStream = null;
//                    if (zipFile.exists() && !zipFile.isDirectory()) {
//                        zipInputStream = new FileInputStream(zipFile);
//                    }
//
//                    InputStream removeInputStream = null;
//                    if (removeFile.exists() && !removeFile.isDirectory()) {
//                        removeInputStream = new FileInputStream(removeFile);
//                    }
//
//                    String sql = "insert into systemupdate (application, filehash, additionalfiles, updatefile, removeditems ) values (? ,? ,? ,?, ?)";
//                    pstmt = con.prepareStatement(sql);
//                    pstmt.setString(1, "Chromispos");
//                    pstmt.setString(2, md5);
//                    pstmt.setBlob(3, zipInputStream);
//                    pstmt.setBlob(4, inputStream);
//                    pstmt.setBlob(5, removeInputStream);
//                    pstmt.executeUpdate();
//                }
//                con.close();
            } catch (DatabaseException ex) {
                Logger.getLogger(UpdatePanel.class.getName()).log(Level.SEVERE, null, ex);
                textLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/uk/chromis/administration/images/updatefailed.png")));
                return null;
            } catch (LiquibaseException ex) {
                Logger.getLogger(UpdatePanel.class.getName()).log(Level.SEVERE, null, ex);
                textLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/uk/chromis/administration/images/updatefailed.png")));
                return null;
            }
            textLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/uk/chromis/administration/images/updatecomplete.png")));
            return null;
        }
    };

}
