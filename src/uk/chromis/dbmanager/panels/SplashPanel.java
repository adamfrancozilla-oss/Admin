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

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.pos.forms.LocalResource;

/**
 *
 * @author John
 */
public class SplashPanel {

    Stage showStage;
    SplashController splashControl = null;

    public SplashPanel() {
        try {
            showStage = new Stage();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uk/chromis/dbmanager/panels/splash.fxml"), LocalResource.resources);
            splashControl = new SplashController();
            loader.setController(splashControl);
            Scene scene = new Scene(loader.load(), 560, 270);
            scene.getStylesheets().add(LocalResource.cssResource);

            showStage.setScene(scene);
//                    showStage.setX(current.getX() + (current.getWidth() / 2) - 170);
//                    showStage.setY(current.getY() + (current.getHeight() / 2) - 200);
            showStage.initStyle(StageStyle.UNDECORATED);
            showStage.initModality(Modality.APPLICATION_MODAL);
            showStage.setAlwaysOnTop(true);
 //                   showStage.show();
        } catch (Exception e) {
            Dialogs.errorAlert(e, "AttributeList Panel ");
        }
    }

    public void showPanel() {
        showStage.showAndWait();
    }
}
