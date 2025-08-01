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
package uk.chromis.administration.company;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.Initializable;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import uk.chromis.administration.base.BasePanelController;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.globals.Company;

/**
 * FXML Controller class
 *
 * @author John
 */
public class CompanyController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;

    public TextField companyName, addressLine1, addressLine2, addressLine3, postCode;
    public TextField taxNumber, phoneNumber, emailAddr, webSite, registrationNumber;

    @Override
    public void reloadData() {
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        apAnchor.getChildren().add(actionButtons);
        actionButtons.addButtonListener(null, this);
        actionButtons.removeButton(actionButtons.btnUp);
        actionButtons.removeButton(actionButtons.btnDown);
        actionButtons.removeButton(actionButtons.btnAddNew);
        actionButtons.removeButton(actionButtons.btnSearch);
        actionButtons.removeButton(actionButtons.btnDelete);
        actionButtons.removeButton(actionButtons.btnTop);
        actionButtons.removeButton(actionButtons.btnBottom);
        actionButtons.removeButton(actionButtons.btnResetSearch);

        setTextListener(companyName);
        setTextListener(addressLine1);
        setTextListener(addressLine2);
        setTextListener(addressLine3);
        setTextListener(postCode);
        setTextListener(taxNumber);
        setTextListener(phoneNumber);
        setTextListener(registrationNumber);
        setTextListener(emailAddr);
        setTextListener(webSite);
        load();

        addDirtyListener();
        dirty.setValue(false);
        actionButtons.setDirty(false);

    }

    public void load() {
        companyName.setText(Company.NAME);
        addressLine1.setText(Company.ADDRESSLINE1);
        addressLine2.setText(Company.ADDRESSLINE2);
        addressLine3.setText(Company.ADDRESSLINE3);
        postCode.setText(Company.POSTCODE);
        phoneNumber.setText(Company.PHONENUMBER);
        taxNumber.setText(Company.TAXNUMBER);
        emailAddr.setText(Company.EMAILADDR);
        webSite.setText(Company.WEBSITE);
        registrationNumber.setText(Company.REGISTRATIONNUMBER);
        dirty.setValue(false);
    }

    @Override
    public void addTableRow(Object o) {
    }

    @Override
    public void deleteRecord() {
    }

    @Override
    public void mainTableListener() {
    }

    @Override
    public void newRecord() {
    }

    @Override
    public void nextRow() {
    }

    @Override
    public void previousRow() {
    }

    @Override
    public void refreshRecords() {
        load();
    }

    @Override
    public void resetFields() {
        load();
    }

    @Override
    public Boolean saveRecord() {
        Company.updateCompanyDetail("NAME", companyName.getText());
        Company.updateCompanyDetail("ADDRESSLINE1", addressLine1.getText());
        Company.updateCompanyDetail("ADDRESSLINE2", addressLine2.getText());
        Company.updateCompanyDetail("ADDRESSLINE3", addressLine3.getText());
        Company.updateCompanyDetail("POSTCODE", postCode.getText());
        Company.updateCompanyDetail("PHONENUMBER", phoneNumber.getText());
        Company.updateCompanyDetail("TAXNUMBER", taxNumber.getText());
        Company.updateCompanyDetail("EMAILADDR", emailAddr.getText());
        Company.updateCompanyDetail("WEBSITE", webSite.getText());
        Company.updateCompanyDetail("REGISTRATIONNUMBER", registrationNumber.getText());
        Company.reload();
        dirty.setValue(false);
        return true;
    }

    @Override
    public void searchRecords() {
    }

    @Override
    public void updateRow(Integer oldRow, Object o) {
    }

    @Override
    public void topRow() {

    }

    @Override
    public void bottomRow() {

    }

    @Override
    public void resetFilterLists() {

    }

    @Override
    public void clearSearchResults() {

    }

    @Override
    public void updateTable(Integer newRow) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void cancelEdit() {
        dirty.setValue(false);       
    }

    @Override
    public void enableTableView() {

    }

}
