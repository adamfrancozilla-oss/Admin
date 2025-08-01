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

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;


import java.net.URL;
import java.util.ResourceBundle;
import uk.chromis.pos.forms.LocalResource;

public class SearchPromptController implements Initializable {

    @FXML
    private Label lblFind;

    @FXML
    private TextField searchStr;

    @FXML
    private Button btnSearch;

    @FXML
    private Button btnCancel;

    private Boolean search = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        lblFind.setText(LocalResource.getString("label.lblFind"));
        btnSearch.setText(LocalResource.getString("button.btnSearch"));
        btnCancel.setText(LocalResource.getString("button.btnCancel"));
        btnSearch.setDefaultButton(true);
    }

    public void actionBtnSearch() {
        search = true;
        Stage stage = (Stage) btnSearch.getScene().getWindow();
        stage.close();
    }

    public void actionBtnCancel() {
        search = false;
        Stage stage = (Stage) btnSearch.getScene().getWindow();
        stage.close();
    }

    public Boolean getActionSelected() {
        return search;
    }

    public String getSearchStr() {
        return searchStr.getText();
    }

}
