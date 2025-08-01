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


package uk.chromis.administration.suppliers;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.value.ObservableValue;
import javafx.fxml.Initializable;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import uk.chromis.administration.base.BaseLocaleInfo;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.format.Formats;
import uk.chromis.globals.Company;
import uk.chromis.globals.SystemProperty;
import uk.chromis.pos.forms.LocalResource;

public class SupplierOrderController extends BaseLocaleInfo implements Initializable {

    public AnchorPane apAnchor;
    public TextField txtPONumber;
    public TextField txtCompanyName;
    public TextField txtInvoiceAddressLine1;
    public TextField txtInvoiceAddressLine2;
    public TextField txtInvoiceAddressLine3;
    public TextField txtInvoicePostcode;
    public TextField txtInvoicePhone;

    public TextField txtDeliveryName;
    public TextField txtDeliveryAddress1;
    public TextField txtDeliveryAddress2;
    public TextField txtDeliveryAddress3;
    public TextField txtDeliveryPostcode;
    public TextArea txtDeliveryComments;
    public TextField txtDeliveryPhone;
    public TextField txtShipping;

    private Integer poNum;
    private int result = -1;

    private SupplierDataLogic supplierDataLogic = new SupplierDataLogic();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        txtCompanyName.setText(Company.NAME);
        txtInvoiceAddressLine1.setText(Company.ADDRESSLINE1);
        txtInvoiceAddressLine2.setText(Company.ADDRESSLINE2);
        txtInvoiceAddressLine3.setText(Company.ADDRESSLINE3);
        txtInvoicePostcode.setText(Company.POSTCODE);
        txtInvoicePhone.setText(Company.PHONENUMBER);

        txtPONumber.setText("");
        txtDeliveryName.setText("");
        txtDeliveryAddress1.setText("");
        txtDeliveryAddress2.setText("");
        txtDeliveryAddress3.setText("");
        txtDeliveryPostcode.setText("");
        txtDeliveryComments.setText("");
        txtDeliveryPhone.setText("");
        enableNumericWithDecimal(txtShipping);
        txtShipping.setText(localeString(0.0));

        
        try {
            poNum = supplierDataLogic.getNextPoNumber();
            String poNumber = Integer.toString(poNum);
            while (poNumber.length() < 6) {
                poNumber = "0" + poNumber;
            }
            txtPONumber.setText(SystemProperty.POPREFIX + poNumber);
        } catch (BasicException ex) {
            Logger.getLogger(SupplierOrderController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void enableNumericWithDecimal(TextField txtField) {
        txtField.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                txtField.setText(oldValue);
            }
        });

        txtField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                txtField.setText(localeString(
                        (txtField.getText().equals(".") || txtField.getText().equals(",") || txtField.getText().isEmpty()) ? 0.00 : parseLocaleString(txtField.getText())));
            }
        });
    }

    public void cancel() {
        result = -1;
        Stage current = (Stage) apAnchor.getScene().getWindow();
        current.close();
    }

    public int getResult() {
        return result;
    }

    public Object[] getPurchaseOrder() {
        Object comments;
        try {
            comments = Formats.BYTEA.parseValue(txtDeliveryComments.getText());
        } catch (BasicException ex) {
            comments = null;
        }

        if (txtDeliveryAddress1.getText().isBlank()) {
            return new Object[]{txtPONumber.getText(), Company.NAME, Company.ADDRESSLINE1, Company.ADDRESSLINE2,
                 Company.ADDRESSLINE3, Company.POSTCODE, Company.PHONENUMBER, Double.valueOf(parseLocaleString(txtShipping.getText())), comments, poNum};
        } else {
            return new Object[]{txtPONumber.getText(), txtDeliveryName.getText(), txtDeliveryAddress1.getText(), txtDeliveryAddress2.getText(),
                txtDeliveryAddress3.getText(), txtDeliveryPostcode.getText(), txtDeliveryPhone.getText(), Double.valueOf(parseLocaleString(txtShipping.getText())), comments, poNum};
        }
    }

    public void createOrder() {
        if (txtPONumber.getText().isBlank()) {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.orderNumberMissing"), (Stage) apAnchor.getScene().getWindow(), true);
            return;
        }

        try {
            if (!supplierDataLogic.uniquePONumber(txtPONumber.getText())) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.orderNotUnique"), (Stage) apAnchor.getScene().getWindow(), true);
                return;
            }

            result = 0;
            Stage current = (Stage) apAnchor.getScene().getWindow();
            current.close();
        } catch (BasicException ex) {
            Logger.getLogger(SupplierOrderController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

}
