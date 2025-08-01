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

import javafx.fxml.Initializable;
import java.net.URL;
import java.util.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class SplashController implements Initializable {

    public ImageView logo;

    public void initialize(URL location, ResourceBundle resources) {
        logo.setImage(new Image(getClass().getResourceAsStream("/uk/chromis/dbmanager/panels/verchromislogo.png")));
    }

    public void showStage(){
        
    }
//    public void exit() {
//        selected = null;
//        Stage current = (Stage) btnAction.getScene().getWindow();
//        current.close();
//    }
}
