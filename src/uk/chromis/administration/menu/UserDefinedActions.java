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
package uk.chromis.administration.menu;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.concurrent.Task;
import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.Pane;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import uk.chromis.administration.DatabaseLogic;
import uk.chromis.administration.dialogs.Dialogs;
import static uk.chromis.administration.main.Start.INTERNALANCHOR;
import uk.chromis.dbmanager.panels.RepairTriggersPanel;
import uk.chromis.globals.SystemProperty;
import uk.chromis.pos.forms.AppConfig;
import uk.chromis.pos.forms.LocalResource;

public class UserDefinedActions {

    //   DatabaseLogic databaseLogic = new DatabaseLogic();
    private Task backupDB;
    private final Stage spinnerStage = new Stage();
    private Boolean errored;

    public void resetPickupID() {
        if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.resetPickupID"),
                (Stage) INTERNALANCHOR.getScene().getWindow(), true) == 0) {
            if (DatabaseLogic.getInstance().resetPickupID()) {
                Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.pickupIdReset"),
                        (Stage) INTERNALANCHOR.getScene().getWindow(), true);
            } else {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.pickupIdResetFailed"),
                        (Stage) INTERNALANCHOR.getScene().getWindow(), true);
            }
        }
    }

    public void databaseBackup() throws IOException {
        String lastBackupFolder = AppConfig.getString("database.backupFolder");
        if (lastBackupFolder == null) {
            lastBackupFolder = System.getProperty("user.dir");
        }
        File userDirectory = new File(lastBackupFolder);

        if (!userDirectory.exists()) {
            userDirectory = new File(System.getProperty("user.dir") == null ? "./" : System.getProperty("user.dir"));
        }

        DateFormat df = new SimpleDateFormat(SystemProperty.DATE);
        String backupName = AppConfig.getDatabaseName() + "_" + df.format(new Date()) + ".sql";
        String dirname = System.getProperty("user.dir") == null ? "./" : System.getProperty("user.dir");

        Stage current = (Stage) INTERNALANCHOR.getScene().getWindow();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setInitialDirectory(userDirectory);
        fileChooser.setInitialFileName(backupName);
        fileChooser.setTitle("Database Backup File");
        File file = fileChooser.showSaveDialog(current);
        if (fileChooser.getSelectedExtensionFilter() != null && fileChooser.getSelectedExtensionFilter().getExtensions() != null) {
            List<String> selectedExtension = fileChooser.getSelectedExtensionFilter().getExtensions();
        }

        if (file != null) {
            Pane spinnerPane = new Pane();
            spinnerPane.setPrefWidth(210);
            spinnerPane.setPrefHeight(210);
            spinnerPane.setMaxWidth(210);
            spinnerPane.setMaxHeight(210);
            spinnerPane.setStyle("-fx-border-color: black; -fx-border-width: 2;");
            ProgressIndicator progressIndicator = new ProgressIndicator();
            progressIndicator.setProgress(ProgressIndicator.INDETERMINATE_PROGRESS);
            progressIndicator.setPrefWidth(125);
            progressIndicator.setPrefHeight(125);
            progressIndicator.setMaxWidth(125);
            progressIndicator.setMaxHeight(125);
            progressIndicator.setLayoutX(45);
            progressIndicator.setLayoutY(45);
            Label message = new Label("Backing Up. Please Wait");
            message.setStyle(" -fx-alignment: CENTER; -fx-pref-height: 25; -fx-pref-width: 200; -fx-font-size: 16px; -fx-font-weight: bold;-fx-font-family: OpenSans; -fx-text-fill:  #000000;");

            spinnerPane.getChildren().addAll(progressIndicator, message);
            Scene scene = new Scene(spinnerPane);
            spinnerStage.setScene(scene);
            spinnerStage.initStyle(StageStyle.UNDECORATED);
            spinnerStage.setResizable(false);

            double centreX = current.getX() + (current.getWidth() / 2) - 105;
            double centreY = current.getY() + (current.getHeight() / 2) - 100;
            spinnerStage.setX(centreX);
            spinnerStage.setY(centreY);
            spinnerStage.initOwner(current);
            spinnerStage.initModality(Modality.APPLICATION_MODAL);
            spinnerStage.show();
            errored = true;

            // String db = "\"" + dirname + "\\mariadb-dump.exe\""
            String linuxCmd = (AppConfig.getOS().equalsIgnoreCase("windows")) ? "" : "--column-statistics=0";
            String db = "mysqldump "
                    + " --host " + AppConfig.getDatabaseServer()
                    + " -P " + AppConfig.getDatabasePort()
                    + " -u " + AppConfig.getDatabaseUser()
                    + " -p" + AppConfig.getClearDatabasePassword()
                    + " --events --databases --routines --triggers --add-drop-database --add-drop-trigger --add-drop-table --hex-blob --add-locks "
                    + linuxCmd
                    + " " + AppConfig.getDatabaseName()
                    + " > \"" + file.getCanonicalPath()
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


                Process exec = Runtime.getRuntime().exec("chmod 777 " + cmdarray);
                try {
                    if (exec.waitFor() == 0) {
                        errored = false;
                    } else {
                        InputStream errorStream = exec.getErrorStream();
                        byte[] buffer = new byte[errorStream.available()];
                        errorStream.read(buffer);
                        String str = new String(buffer);
                        System.out.println(str);
                    }
                } catch (InterruptedException ex) {
                    Logger.getLogger(UserDefinedActions.class.getName()).log(Level.SEVERE, null, ex);
                }

            }

            String str = null;

            System.out.println(db);

            backupDB = new Task() {
                @Override
                protected Object call() throws Exception {
                    Process exec = Runtime.getRuntime().exec(cmdarray);
                    try {
                        if (exec.waitFor() == 0) {
                            errored = false;
                        } else {
                            InputStream errorStream = exec.getErrorStream();
                            byte[] buffer = new byte[errorStream.available()];
                            errorStream.read(buffer);
                            String str = new String(buffer);
                        }
                    } catch (InterruptedException ex) {
                        Logger.getLogger(UserDefinedActions.class.getName()).log(Level.SEVERE, null, ex);
                    }
                    backupDB.cancel(true);
                    return null;
                }
            };
            new Thread(backupDB).start();
            backupDB.setOnCancelled((Event e) -> {
                spinnerStage.close();
                if (errored) {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.dbbackupFailed"),
                            (Stage) INTERNALANCHOR.getScene().getWindow(), true);
                } else {
                    Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.dbbackupSucessful"),
                            (Stage) INTERNALANCHOR.getScene().getWindow(), true);
                    AppConfig.put("database.backupFolder", file.getParent());
                    AppConfig.put("database.backupName", file.getName());
                }
            });
        }
    }

    public void repairTriggers() {
        RepairTriggersPanel repair = new RepairTriggersPanel(true);
    }

}
