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

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.awt.*;
import uk.chromis.pos.forms.LocalResource;

public class About {


    private AboutController aboutControl;
    private Stage connectStage;
    private Parent connectRoot;
    private FXMLLoader loader;
    private Dimension screenSize;
    private int centreX;
    private int centreY;

    public void About() {
    }

    public void showAbout() throws Exception {
        screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        centreX = screenSize.width / 2;
        centreY = screenSize.height / 2;

        Stage childStage = new Stage();
        loader = new FXMLLoader(getClass().getResource("/uk/chromis/administration/about/About.fxml"),LocalResource.resources);
        Parent childRoot = loader.load();
        aboutControl = loader.getController();
        childStage.setX(centreX - 168);
        childStage.setY(centreY - 170);
        childStage.setScene(new Scene(childRoot, 450, 400));
        childStage.initStyle(StageStyle.UNDECORATED);
        childStage.initModality(Modality.APPLICATION_MODAL);
        childStage.showAndWait();
    }

}
