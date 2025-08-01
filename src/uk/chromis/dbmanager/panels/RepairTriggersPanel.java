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
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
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
import uk.chromis.data.loader.ConnectionFactory;
import uk.chromis.pos.forms.ChromisFonts;

public class RepairTriggersPanel extends JDialog {

    private final JPanel updatePanel = new JPanel(new MigLayout("insets 3 0 3 0", "[][][]", "[]0[50:260:260]5[200][25]"));
    private final Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
    private final int centreX = screenSize.width / 2;
    private final int centreY = screenSize.height / 2;
    private JButton btnRepair;
    private JLabel textLabel;
    private Boolean adminRepair;

    public RepairTriggersPanel(Boolean adminRepair) {
        super((Window) null);
        this.adminRepair = adminRepair;
        DatabaseLogic.getInstance().runSimpleSQL("delete from databasechangelog where author = 'TriggerRepair'");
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
        btnRepair = new JButton("Repair");
        JButton btnExit = new JButton("Exit");
        JLabel version = new JLabel();
        JLabel dbVersion = new JLabel();
        imageLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/uk/chromis/administration/images/verchromislogo.png")));

        if (adminRepair) {
            textLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/uk/chromis/administration/images/repairtriggers.png")));
        } else {
            textLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/uk/chromis/administration/images/missingtriggers.png")));
        }

        btnRepair.setFont(ChromisFonts.DEFAULTSWINGFONT.deriveFont(Font.BOLD, 16));
        btnExit.setFont(ChromisFonts.DEFAULTSWINGFONT.deriveFont(Font.BOLD, 16));

        updatePanel.add(imageLabel, "height ::157, span, wrap");
        updatePanel.add(textLabel, "width ::500 , span, height :260:260 , wrap");

        updatePanel.add(btnRepair, "skip, span 2, width 200:200: ");
        updatePanel.add(btnExit, "width :200:,  align right ");

        updatePanel.setBackground(Color.white);
        updatePanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createRaisedBevelBorder(), BorderFactory.createLoweredBevelBorder()));
        btnExit.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                DatabaseLogic.getInstance().runSimpleSQL("delete from databasechangelog where author = 'TriggerRepair'");
                System.exit(0);
            }
        });

        btnRepair.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                btnRepair.setVisible(false);
                // textLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/uk/chromis/administration/images/updating.png")));
                worker.execute();
            }
        });
    }

    public void deleteUpdateLogo() {
        this.setVisible(false);
        this.dispose();
    }

    SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
        @Override
        protected Void doInBackground() throws Exception {
            String currentDir = System.getProperty("user.dir");
            Connection connection = ConnectionFactory.getInstance().getConnection();
            try {
                String changelog = "uk/chromis/pos/liquibase/triggers/triggers.xml";
                Database database = DatabaseFactory.getInstance().findCorrectDatabaseImplementation(new JdbcConnection(connection));
                database.setDatabaseChangeLogTableName("databasechangelog");
                database.setDatabaseChangeLogLockTableName("databasechangeloglock");
                Liquibase liquibase = new Liquibase(changelog, new ClassLoaderResourceAccessor(), database);
                liquibase.update("implement");
                //   connection.close();
            } catch (DatabaseException ex) {
                Logger.getLogger(RepairTriggersPanel.class.getName()).log(Level.SEVERE, null, ex);
                textLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/uk/chromis/administration/images/repairfailed.png")));
                return null;
            } catch (LiquibaseException ex) {
                Logger.getLogger(RepairTriggersPanel.class.getName()).log(Level.SEVERE, null, ex);
                textLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/uk/chromis/administration/images/repairfailed.png")));
                return null;
            }
            textLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/uk/chromis/administration/images/repaircomplete.png")));
            return null;
        }
    };

}
