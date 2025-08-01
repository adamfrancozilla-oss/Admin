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

import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import net.miginfocom.swing.MigLayout;
import org.tinylog.Logger;
import java.sql.DatabaseMetaData;
import java.sql.Connection;
import java.sql.SQLException;

import uk.chromis.pos.forms.LocalResource;

/**
 *
 * @author John
 */
public class DatabaseManager {

    //  private final SplashLogo splash = new SplashLogo();
    private DbUser dbUser;
    public static CountDownLatch waitForUpdate;
    public static CountDownLatch waitForConnection;
    private Object[] result;

    public DatabaseManager() {

    }

    public Boolean isConnected() {
        return result[2] != null;
    }

    public void checkDatabase() throws SQLException {
        waitForUpdate = new CountDownLatch(1);

        dbUser = new DbUser();
        dbUser.getUserDetails();

        //Test for a connection and wait for result in Object array
        waitForConnection = new CountDownLatch(1);
        result = DbUtils.connectionTest(dbUser, true);

        try {
            waitForConnection.await();
        } catch (InterruptedException ex) {
        }

        Logger.info("Database connected            : {}", result[0]);
        Logger.info("Error message                 : {}", result[1]);
        Logger.info("DB Connection available       : {}", (result[2] != null));
        Logger.info("Found empty database          : {}", result[3]);
        Logger.info("Chromis Version if found      : {}", result[4]);
        Logger.info("Chromis Ver code if found     : {}", result[5]);
        Logger.info("Application table ID column   : {}", result[6]);
        Logger.info("Application table Name column : {}", result[7]);
        Logger.info("Application table rows found  : {}", result[8]);
        Logger.info("jdbc URL                      : {}", dbUser.getURL());
        Logger.info("jdbc Class                    : {}", dbUser.getClass());

        if (result[2] != null) {
            DatabaseMetaData meta = ((Connection) result[2]).getMetaData();
            Logger.info("jdbc Driver minor version     : {}", meta.getDriverVersion());

            Logger.info("Database Product              : {}", meta.getDatabaseProductName());
            Logger.info("Database Version              : {}", meta.getDatabaseProductVersion());

            try {
                Logger.info("Database Major Version        : {}", meta.getDatabaseMajorVersion());
            } catch (Exception e) {
                Logger.info("Database Major Version        : {}", "unsupported feature");
            }

            try {
                Logger.info("Database Minor Version        : {}", meta.getDatabaseMinorVersion());
            } catch (Exception e) {
                Logger.info("Database Minor Version        : {}", "unsupported feature");
            }
        }

        if (((!(Boolean) result[0]) || ((Boolean) result[3] && result[1].equals(""))
                || (result[4].equals("") || (int) result[8] != 1 || !result[6].equals("chromispos") || !result[7].equals("chromis pos")))) {
            AlertDialog alert = new AlertDialog(
                    LocalResource.getString("alert.invalidDatabase"),
                    LocalResource.getString("alert.runConfig"));
            alert.setLocationRelativeTo(null);
            alert.setVisible(true);
            System.exit(0);
        }
        //  Start.splash.deleteSplashLogo();
    }

    public class AlertDialog extends JDialog {

        private Image img;

        protected AlertDialog(String strHeaderText, String strContextText) {
            super(new JFrame());
            JButton btn = new JButton("OK");
            btn.addActionListener((ActionEvent e) -> {
                dispose();
            });

            try {
                img = ImageIO.read(AlertDialog.class.getResource("information.png"));
            } catch (IOException ex) {
                img = null;
            }

            addWindowListener(new WindowAdapter() {
                public void windowClosing(WindowEvent evt) {
                    dispose();
                }
            }
            );

            JPanel panel = new JPanel(new MigLayout("insets 10 4 5 2", "[][]", "[]0[][]"));
            JTextArea headerTextArea = new JTextArea(1, 1);
            setTextAreaParameters(headerTextArea);
            panel.add(headerTextArea, "left,  pushx, growx, split 2");
            JLabel iconLabel = new JLabel(new ImageIcon(img));
            panel.add(iconLabel, "wrap, width :45:, align right");
            panel.add(new JSeparator(), "span, center, gapy 10, growx, wrap");

            JTextArea contextArea = new JTextArea(1, 1);
            setTextAreaParameters(contextArea);
            panel.add(contextArea, "left, span, width 350:350:, pushx, growx, split 2, wrap");
            headerTextArea.setText(strHeaderText);
            contextArea.setText(strContextText);

            panel.add(btn, "span, gapy 5, height 32:32:32, right");

            setAlwaysOnTop(true);
            setResizable(false);
            setModal(true);

            panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createRaisedBevelBorder(), BorderFactory.createLoweredBevelBorder()));
            setUndecorated(true);
            getContentPane().add(panel);
            pack();
        }

        private void setTextAreaParameters(JTextArea textArea) {
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            textArea.setEditable(false);
            textArea.setDisabledTextColor(new java.awt.Color(0, 0, 0));
            textArea.setEnabled(false);
            textArea.setFocusable(false);
            textArea.setOpaque(false);
            textArea.setRequestFocusEnabled(false);
        }
    }
}
