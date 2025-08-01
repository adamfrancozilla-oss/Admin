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
package uk.chromis.administration.reporting;

import javafx.fxml.Initializable;

import javafx.stage.Stage;

import java.net.URL;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.AnchorPane;
import uk.chromis.administration.KeyedData;
import uk.chromis.commons.dialogs.JAlertPane;
import uk.chromis.custom.controls.ExtendedComboBox;
import uk.chromis.custom.toggleswitch.ToggleSwitch;
import uk.chromis.globals.SystemProperty;
import uk.chromis.pos.forms.LocalResource;

public class ReportConfigController implements Initializable {

    public AnchorPane apAnchor;

    public Label currencySymbol;

    public ToggleGroup ShowNegs;
    public RadioButton minus;
    public RadioButton redMinus;
    public RadioButton brackets;
    public RadioButton redBrackets;

    public ToggleSwitch tswtChange;
    public ExtendedComboBox cmbSymbol;

    private List<KeyedData> symbols;

    public void initialize(URL location, ResourceBundle resources) {
        Currency currency = Currency.getInstance(new Locale(SystemProperty.USERLANGUAGE, SystemProperty.USERCOUNTRY));
        String symbol = currency.getSymbol(new Locale(SystemProperty.USERLANGUAGE, SystemProperty.USERCOUNTRY));
        currencySymbol.setText(symbol);

        cmbSymbol.disableProperty().bind(tswtChange.selectedProperty().not());

        cmbSymbol.setStyle("-fx-font: 18px \"Liberation serif\";");

//        cmbSymbol.getItems().addAll("(remove symbol)", "\u20b8", "£", "€", "$");
        symbols = new ArrayList<>();
        symbols.add(new KeyedData("empty", "(No Symbol)"));
        symbols.add(new KeyedData("0024", "\u0024"));
        symbols.add(new KeyedData("00A2", "\u00A2"));
        symbols.add(new KeyedData("00A3", "\u00A3"));
        symbols.add(new KeyedData("00A4", "\u00A4"));
        symbols.add(new KeyedData("00A5", "\u00A5"));
        symbols.add(new KeyedData("058F", "\u058F"));
        symbols.add(new KeyedData("060B", "\u060B"));
        symbols.add(new KeyedData("07FE", "\u07FE"));
        symbols.add(new KeyedData("07FF", "\u07FF"));
        symbols.add(new KeyedData("09F2", "\u09F2"));
        symbols.add(new KeyedData("09F3", "\u09F3"));
        symbols.add(new KeyedData("09FB", "\u09FB"));
        symbols.add(new KeyedData("0AF1", "\u0AF1"));
        symbols.add(new KeyedData("0BF9", "\u0BF9"));
        symbols.add(new KeyedData("0E3F", "\u0E3F"));
        symbols.add(new KeyedData("17DB", "\u17DB"));
        symbols.add(new KeyedData("20A0", "\u20A0"));
        symbols.add(new KeyedData("20A1", "\u20A1"));
        symbols.add(new KeyedData("20A2", "\u20A2"));
        symbols.add(new KeyedData("20A3", "\u20A3"));
        symbols.add(new KeyedData("20A4", "\u20A4"));
        symbols.add(new KeyedData("20A5", "\u20A5"));
        symbols.add(new KeyedData("20A6", "\u20A6"));
        symbols.add(new KeyedData("20A7", "\u20A7"));
        symbols.add(new KeyedData("20A8", "\u20A8"));
        symbols.add(new KeyedData("20A9", "\u20A9"));
        symbols.add(new KeyedData("20AA", "\u20AA"));
        symbols.add(new KeyedData("20AB", "\u20AB"));
        symbols.add(new KeyedData("20AC", "\u20AC"));
        symbols.add(new KeyedData("20AD", "\u20AD"));
        symbols.add(new KeyedData("20AE", "\u20AE"));
        symbols.add(new KeyedData("20AF", "\u20AF"));
        symbols.add(new KeyedData("20B0", "\u20B0"));
        symbols.add(new KeyedData("20B1", "\u20B1"));
        symbols.add(new KeyedData("20B2", "\u20B2"));
        symbols.add(new KeyedData("20B3", "\u20B3"));
        symbols.add(new KeyedData("20B4", "\u20B4"));
        symbols.add(new KeyedData("20B5", "\u20B5"));
        symbols.add(new KeyedData("20B6", "\u20B6"));
        symbols.add(new KeyedData("20B7", "\u20B7"));
        symbols.add(new KeyedData("20B8", "\u20B8"));
        symbols.add(new KeyedData("20B9", "\u20B9"));
        symbols.add(new KeyedData("20BA", "\u20BA"));
        symbols.add(new KeyedData("20BB", "\u20BB"));
        symbols.add(new KeyedData("20BC", "\u20BC"));
        symbols.add(new KeyedData("20BD", "\u20BD"));
        symbols.add(new KeyedData("20BE", "\u20BE"));
        symbols.add(new KeyedData("20BF", "\u20BF"));
        symbols.add(new KeyedData("A838", "\uA838"));
        symbols.add(new KeyedData("FDFC", "\uFDFC"));
        symbols.add(new KeyedData("FE69", "\uFEC9"));
        symbols.add(new KeyedData("FF04", "\uFF04"));
        symbols.add(new KeyedData("FFE0", "\uFFE0"));
        symbols.add(new KeyedData("FFE1", "\uFFE1"));
        symbols.add(new KeyedData("FFE5", "\uFFE5"));
        symbols.add(new KeyedData("FFE6", "\uFFE6"));

        cmbSymbol.setItemList(symbols);
        cmbSymbol.getSelectionModel().selectFirst();

        load();
    }

    private void load() {
        tswtChange.setSelected(SystemProperty.REPORTCHANGESYMBOL);
        int index = 0;
        for (KeyedData k : symbols) {
            if (k.getName().equals(SystemProperty.REPORTSYMBOL)) {
                cmbSymbol.getSelectionModel().select(index);
            }
            index++;
        }
    }

    public void exit() {
        Stage stage = (Stage) apAnchor.getScene().getWindow();
        stage.close();
    }

    public void save() {
        if (minus.isSelected()) {
            SystemProperty.updatePropertyValueByConstant("REPORTNEGATIVE", 0);
        } else if (redMinus.isSelected()) {
            SystemProperty.updatePropertyValueByConstant("REPORTNEGATIVE", 1);
        } else if (brackets.isSelected()) {
            SystemProperty.updatePropertyValueByConstant("REPORTNEGATIVE", 2);
        } else {
            SystemProperty.updatePropertyValueByConstant("REPORTNEGATIVE", 3);
        }

        if (tswtChange.isSelected()) {
            SystemProperty.updatePropertyValueByConstant("REPORTCHANGESYMBOL", true);
            if (cmbSymbol.getItem().contentEquals("(No Symbol)")) {
                SystemProperty.updatePropertyValueByConstant("REPORTSYMBOL", "");
            } else {
                SystemProperty.updatePropertyValueByConstant("REPORTSYMBOL", cmbSymbol.getItem());
            }
        } else {
            SystemProperty.updatePropertyValueByConstant("REPORTCHANGESYMBOL", false);
            SystemProperty.updatePropertyValueByConstant("REPORTSYMBOL", "");
        }
         JAlertPane.showAlertDialog(JAlertPane.INFORMATION,
                null,
                LocalResource.getString("alert.savedConfig"),
                LocalResource.getString("alert.restart"),
                JAlertPane.OK_OPTION, true);
        
        Stage stage = (Stage) apAnchor.getScene().getWindow();
        stage.close();
    }
}
