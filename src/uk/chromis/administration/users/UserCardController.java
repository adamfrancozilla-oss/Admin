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



package uk.chromis.administration.users;

import java.net.URL;
import java.util.*;
import javafx.fxml.Initializable;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import uk.chromis.pos.util.StringUtils;

/**
 *
 * @author John
 */
public class UserCardController implements Initializable {

    public AnchorPane apAnchor;
    public TextField cardNumber;

    private String card;

    public void initialize(URL url, ResourceBundle rb) {

    }

    public void createCard() {
        cardNumber.setText("c" + StringUtils.getCardNumber());
    }

    public void cancel() {
        card = "";
        Stage current = (Stage) apAnchor.getScene().getWindow();
        current.close();
    }

    public void exit() {
        card =(cardNumber.getText().isBlank()? "": cardNumber.getText());
        Stage current = (Stage) apAnchor.getScene().getWindow();
        current.close();
    }

    
    public String getCard(){
        return card;
    }
    
    public void setCard(String cardNumber){
        this.cardNumber.setText(cardNumber);
    }
    
  
}
