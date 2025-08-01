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
package uk.chromis.administration.about;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Locale;
import java.util.ResourceBundle;
import uk.chromis.globals.SystemProperty;
import uk.chromis.pos.forms.AppConfig;

public class AboutController implements Initializable {

    public Pane chromisLogo;
    private Dimension screenSize;
    public TableColumn details;
    public TableColumn values;

    // public TableView table;
    public TableView<AboutValues> table = new TableView<>();
    public ObservableList<AboutValues> data = FXCollections.observableArrayList();

    public void initialize(URL location, ResourceBundle resources) {
        chromisLogo.getChildren().addAll(new ImageView(getClass().getResource("/uk/chromis/administration/images/chromis-logo2.png").toString()));
        screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        table.setPrefWidth(400.0);
        table.getColumns().clear();
        details.setCellValueFactory(new PropertyValueFactory<AboutValues, String>("detail"));
        values.setCellValueFactory(new PropertyValueFactory<AboutValues, String>("value"));
        details.setPrefWidth(180.0);
        values.setPrefWidth(220.0);
        table.setItems(data);
        table.getColumns().addAll(details, values);

        addData();
    }

    public void addData() {
        String currentPath = null;

        if (OSValidator.isMac()) {
            try {
                currentPath = new File(About.class.getProtectionDomain().getCodeSource().getLocation().toURI().getPath()).toString();
            } catch (URISyntaxException ex) {
            }
        } else {
            currentPath = System.getProperty("user.dir") + "/chromispos.jar";
        }

        String cLocale = ((SystemProperty.USERLANGUAGE == null || SystemProperty.USERLANGUAGE.isEmpty()) ? "" : SystemProperty.USERLANGUAGE)
                + (((SystemProperty.USERLANGUAGE != null && !SystemProperty.USERLANGUAGE.isEmpty())
                && (SystemProperty.USERCOUNTRY != null && !SystemProperty.USERCOUNTRY.isEmpty())) ? "_" : "")
                + ((SystemProperty.USERCOUNTRY == null) ? "" : SystemProperty.USERCOUNTRY);
        cLocale = (cLocale == null || cLocale.isEmpty()) ? Locale.getDefault().toString() : cLocale;

        String md5 = null;
        try {
            FileInputStream fis = new FileInputStream(new File(currentPath));
            md5 = org.apache.commons.codec.digest.DigestUtils.md5Hex(fis);
            fis.close();

        } catch (FileNotFoundException ex) {
        } catch (IOException ex) {
        }

        int mb = 1024 * 1024;
        //Getting the runtime reference from system
        Runtime runtime = Runtime.getRuntime();
        // data.add(new AboutValues());
        data.add(new AboutValues("Database Server", AppConfig.getDatabaseServer()));
        data.add(new AboutValues("Database Name", AppConfig.getDatabaseName()));
        data.add(new AboutValues("Java Version", System.getProperty("java.version")));
        data.add(new AboutValues("Java Vendor", System.getProperty("java.vendor")));
        data.add(new AboutValues("Locale Settings", cLocale));
        //data.add(new AboutValues("Jar MD5", md5));
        data.add(new AboutValues("Operating System", System.getProperty("os.name")));
        data.add(new AboutValues("Memory Used", ((runtime.totalMemory() - runtime.freeMemory()) / mb) + " MB"));
        data.add(new AboutValues("Total Memory Allocated", (runtime.totalMemory() / mb) + " MB"));
        data.add(new AboutValues("Max. Memory Available", (runtime.maxMemory() / mb) + " MB"));
        data.add(new AboutValues("Thread Count", Integer.toString(java.lang.management.ManagementFactory.getThreadMXBean().getThreadCount())));
        data.add(new AboutValues("Available Processors", Integer.toString(runtime.availableProcessors())));

    }

    public void exit() {
        Stage stage = (Stage) chromisLogo.getScene().getWindow();
        stage.close();
    }

}
