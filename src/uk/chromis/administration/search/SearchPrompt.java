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


package uk.chromis.administration.search;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;


public class SearchPrompt {

    private SearchPromptController searchControl;
    private FXMLLoader loader;

    public void SearchPrompt() {

    }

    public void showProduct(Double x, Double y) throws Exception {
       // Stage promptStage = new Stage();
       
       
       
        loader = new FXMLLoader(SearchPrompt.this.getClass().getResource("/uk/chromis/administration/search/searchprompt.fxml"));
        Parent root = loader.load();
        searchControl = loader.getController();
        
        
//        promptStage.setScene(new Scene(root, 450, 36));
//        promptStage.setX(x);
//        promptStage.setY(y);
//        promptStage.initStyle(StageStyle.UNDECORATED);
//        promptStage.initModality(Modality.APPLICATION_MODAL);
//        promptStage.showAndWait();
    }

    public Object[] getResponse() {
        Object[] status = new Object[]{searchControl.getActionSelected(), searchControl.getSearchStr()};
        return status;
    }

}
