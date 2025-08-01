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

import javafx.beans.property.*;
import javafx.fxml.Initializable;
import javafx.scene.control.MenuBar;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import uk.chromis.commons.utils.TerminalInfo;
import uk.chromis.custom.controls.WebCamera;

public class StartController implements Initializable {

    public MenuBar menuBar;
    public Pane root;
    public AnchorPane rootAnchor;
    public AnchorPane internalAnchor;
    public ImageView chromisImage;

    //Lets Bind some variables
    public static BooleanProperty dirty = new SimpleBooleanProperty(false);
    public static StringProperty jobClass = new SimpleStringProperty();
    public static Object callingController;

    public void initialize(URL location, ResourceBundle resources) {
        //position logo in relation to the anchor pane
        rootAnchor.widthProperty().addListener(observable -> chromisImage.setFitWidth(rootAnchor.getWidth()));
        rootAnchor.widthProperty().addListener(observable -> chromisImage.setLayoutX(rootAnchor.getWidth() / 2 - 405));
        rootAnchor.heightProperty().addListener(observable -> chromisImage.setLayoutY(rootAnchor.getHeight() / 2 - 105));

        chromisImage.setImage(new Image(getClass().getResourceAsStream("/uk/chromis/administration/images/chromislogo-large.png")));

        if (TerminalInfo.isWebCamActive()) {
            if (WebCamera.getInstance().isCameraAvailable()) {
                WebCamera.getInstance().getWebcam();
            }
        }
    }

    public static Object getController() {
        return callingController;
    }

    public static void setController(Object cont) {
        callingController = cont;
    }

    public MenuBar getMenuBar() {
        return menuBar;
    }

    public AnchorPane getInternalAnchor() {
        return internalAnchor;
    }

    }
