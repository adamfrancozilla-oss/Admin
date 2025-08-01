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


package uk.chromis.administration.customers;

import javafx.fxml.Initializable;
import javafx.scene.layout.AnchorPane;
import java.net.URL;
import java.util.*;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import uk.chromis.pos.util.StringUtils;

public class CardNumberController implements Initializable {

    public AnchorPane apAnchor;
    public TextField txtCardNumber;

    private String cardNumber;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        txtCardNumber.setText(cardNumber);
    }

    public void btnCancel() {
        Stage stage = (Stage) apAnchor.getScene().getWindow();
        cardNumber = null;
        stage.close();
    }

    public void btnOK() {
        Stage stage = (Stage) apAnchor.getScene().getWindow();
        cardNumber = txtCardNumber.getText();
        stage.close();
    }

    public void btnAutoCreate() {
        txtCardNumber.setText("C" + StringUtils.getCardNumber());
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getCardNumber() {
        cardNumber = txtCardNumber.getText();
        return cardNumber.toUpperCase();
    }

}
