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
package uk.chromis.administration.base;

import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.HashMap;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import java.util.logging.Level;
import java.util.logging.Logger;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.control.DialogPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import uk.chromis.administration.DatabaseLogic;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.main.Start;
import uk.chromis.custom.controls.ButtonPanel;
import uk.chromis.custom.controls.ExtendedComboBox;
import uk.chromis.custom.controls.ImageEditor;
import uk.chromis.administration.KeyedData;
import uk.chromis.custom.toggleswitch.ToggleSwitch;
import uk.chromis.globals.SystemProperty;
import uk.chromis.pos.forms.LocalResource;

public abstract class BasePanelController {

    public final static Locale currentLocale = new Locale(SystemProperty.USERLANGUAGE, SystemProperty.USERCOUNTRY);
    public final static NumberFormat nf = NumberFormat.getInstance(currentLocale);
    public final static DecimalFormatSymbols dfs = new DecimalFormatSymbols(new Locale(SystemProperty.USERCOUNTRY));

    public StringProperty jobClass = new SimpleStringProperty();
    public static BooleanProperty dirty = new SimpleBooleanProperty();
    public ButtonPanel actionButtons = new ButtonPanel();

    public TextInputDialog td;
    public Integer selectedRow;
    public Integer previousRow;

    public final String localGuid = DatabaseLogic.getInstance().getSiteGUID();

    public String searchStr;

    public final ImageEditor imageEd = new ImageEditor();

    public abstract void addTableRow(Object o);

    public abstract void clearSearchResults();

    public abstract void deleteRecord();

    public abstract void mainTableListener();

    public abstract void newRecord();

    public abstract void nextRow();

    public abstract void previousRow();

    public abstract void topRow();

    public abstract void bottomRow();

    public abstract void refreshRecords();

    public abstract void resetFields();

    public abstract void cancelEdit();
    
    public abstract void enableTableView();

    public abstract void resetFilterLists();

    public abstract Boolean saveRecord();

    public abstract void searchRecords();

    public abstract void updateRow(Integer oldRow, Object o);

    public abstract void updateTable(Integer row);

    public abstract void reloadData();

    public Double parseLocaleString(String value) {
        try {
            return nf.parse(value).doubleValue();
        } catch (ParseException ex) {
            Logger.getLogger(BasePanelController.class.getName()).log(Level.SEVERE, null, ex);
        }
        return 0.0;
    }

    public String localeString(Double value) {
        return String.format(currentLocale, "%.2f", value);
    }

    public String localeString(String value) {
        return String.format(currentLocale, "%.2f", parseLocaleString(value));
    }

    public void addDirtyListener() {
        dirty.addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            actionButtons.setDirty(newValue);
            actionButtons.enableEdit(newValue);
            enableTableView();
        });
    }

  
    
    public Boolean checkCompulsoryFields(List<FieldChecks> tstFields, Stage stage) {
        StringBuilder message = new StringBuilder();
        for (FieldChecks tmp : tstFields) {
            if (tmp.getNumberType() == null) {
                if (tmp.getFieldName() instanceof TextField) {
                    if (!tmp.checkFieldMinimumSize()) {
                        message.append(tmp.getMessage());
                    }
                } else if (tmp.getFieldName() instanceof ExtendedComboBox) {
                    if (((ExtendedComboBox) tmp.getFieldName()).getSelectedKey() == null) {
                        message.append(tmp.getMessage());
                    }
                } else if (tmp.getFieldName() instanceof TextArea) {
                    if (!tmp.checkTextAreaFieldMinimumSize()) {
                        message.append(tmp.getMessage());
                    }
                }
            } else {
                String value = ((TextField) tmp.getFieldName()).getText();
                Pattern regEx = Pattern.compile("^[+-]?\\d*[\\.\\,?]\\d*$");
                Matcher matcher = regEx.matcher(value);
                if (!matcher.matches()) {
                    message.append("Field contains invalid characters.");
                } else {
                    if (tmp.evaluateFieldCheck()) {
                        message.append(tmp.getMessage());
                    }
                }
            }
        }

        switch (message.length()) {
            case 0:
                return true;
            default:
                Dialogs.showDialog(400, 200, Dialogs.INFORMATION, LocalResource.getString("dialog.missingDataHeader"), stage, message.toString(), true);
                return false;
        }
    }

    public Boolean checkDirty(Stage stage) {
        if (!isDirty()) {
            return true;
        }
        if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString(""
                + ""), stage, true) == 0) {
            dirty.setValue(false);
            return saveRecord();
        }

        dirty.setValue(false);
        return true;
    }

    public void checkDirty() {
        if (dirty.getValue()) {
            if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.unsavedRecord"), Start.BASESTAGE, true) == 0) {
                saveRecord();
            }
        }
        dirty.setValue(false);
    }

    public Boolean checkDirty(ButtonPanel buttons) {
        if (!isDirty()) {
            return true;
        }
        if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.unsavedRecord"), (Stage) buttons.getScene().getWindow(), true) == 0) {
            dirty.setValue(false);
            return saveRecord();
        }
        dirty.setValue(false);
        return true;
    }

    public Boolean checkForDuplicateEntries(List<KeyedData> results, HashMap duplicateFields) {
        StringBuilder message = new StringBuilder();
        if (results.size() != 0) {
            for (KeyedData k : results) {
                String field = k.idProperty().getValue();
                if (k.getInt() >= 1) {
                    message.append(duplicateFields.get(field));
                }
            }
        }

        switch (message.length()) {
            case 0:
                return true;
            default:
                Dialogs.showDialog(360, 200, Dialogs.INFORMATION, LocalResource.getString("dialog.duplicateDataHeader"), (Stage) actionButtons.getScene().getWindow(), message.toString(), true);
                return false;
        }
    }

    public <T> TableColumn<T, String> createEditableColumn(String title, String style, Function<T, StringProperty> property) {
        TableColumn<T, String> newColumn = new TableColumn<>(title);
        newColumn.setCellValueFactory(cellData -> property.apply(cellData.getValue()));
        newColumn.setCellFactory(column -> EditableCellFocus.createStringEditCell());
        newColumn.getStyleClass().add(style);
        return newColumn;
    }

    public void enableNumericOnly(TextField txtField) {
        txtField.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("\\d*?")) {
                txtField.setText(oldValue);
            }
            dirty.setValue(true);
        });

        txtField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                txtField.setText((txtField.getText().isEmpty()) ? "0" : txtField.getText());
            }
        });
    }

    public void enableNumericWithDecimal(TextField txtField) {
        enableNumericWithDecimal(txtField, 6);
    }

    public void enableNumericWithDecimal(TextField txtField, int size) {
        txtField.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            String matchString = "^(?:\\d{0," + size + "}(?:[\\.\\,]\\d{0,2})?)?$";
            //String matchString = "^(?:\\d{0," + size + "}(?:[\\" + dfs.getDecimalSeparator() + "]\\d{0,2})?)?$";
            if (!newValue.matches(matchString)) {
                txtField.setText(oldValue);
            }
            dirty.setValue(true);
        });

        txtField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                txtField.setText(String.format(currentLocale, "%.2f",
                        (txtField.getText().equals(".") || txtField.getText().equals(",") || txtField.getText().isEmpty()) ? 0.00 : parseLocaleString(txtField.getText())));
            }
        });
    }

    public void enableNumericWithDecimalNoListener(TextField txtField) {
        enableNumericWithDecimalNoListener(txtField, 6);
    }

    public void enableNumericWithDecimalNoListener(TextField txtField, int size) {
        txtField.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            String matchString = "^(?:\\d{0," + size + "}(?:[\\.\\,]\\d{0,2})?)?$";
            //String matchString = "^(?:\\d{0," + size + "}(?:[\\" + dfs.getDecimalSeparator() + "]\\d{0,2})?)?$";

            if (!newValue.matches(matchString)) {
                txtField.setText(oldValue);
            }
        });

        txtField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                txtField.setText(String.format(currentLocale, "%.2f",
                        (txtField.getText().equals(".") || txtField.getText().equals(",") || txtField.getText().isEmpty()) ? 0.00 : parseLocaleString(txtField.getText())));
            }
        });
    }

    public void enableTelephoneNumber(TextField txtField) {
        txtField.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (newValue == null) {
                txtField.setText("");
                return;
            }
            if (!newValue.matches("^[0-9 -]*$")) {
                txtField.setText(oldValue);
            }
            dirty.setValue(true);
        });
    }

    public Boolean isDirty() {
        return dirty.getValue();
    }

    public void setComboListener(ComboBox combo) {
        combo.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            dirty.setValue(true);
        });
    }

    public void setDirty(Boolean value) {
        dirty.setValue(value);
    }

    public void setTextTrimListener(TextField txtField) {
        setTextListener(txtField);
        setTextTrimmer(txtField);
    }

    public void setTextListener(TextField txtField) {
        txtField.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            dirty.setValue(true);
        });
    }

    public void setTextTrimmer(TextField txtField) {
//        txtField.focusedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
//            if (!newValue) {
//                txtField.setText(txtField.getText().strip());
//                dirty.setValue(true);
//            }
//        }
//        );
    }

    public void setTextAreaListener(TextArea txtField) {
        txtField.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            dirty.setValue(true);
        });
    }

    public void setToggleListener(ToggleSwitch toggle) {
        toggle.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            dirty.set(true);
        });
    }

    public TextInputDialog createTextDialog(ButtonPanel buttons, String headerText) {
        Stage current = (Stage) buttons.getScene().getWindow();
        TextInputDialog td = new TextInputDialog();
        td.getDialogPane().setMinWidth(300);
        td.setHeaderText(LocalResource.getString(headerText));
        td.setX(current.getX() + (current.getWidth() / 2) - 150);
        td.setY(current.getY() + (current.getHeight() / 2) - 200);
        td.initModality(Modality.APPLICATION_MODAL);
        td.initStyle(StageStyle.UNDECORATED);
        DialogPane tdPane = td.getDialogPane();
        tdPane.getStylesheets().add(LocalResource.cssResource);
        tdPane.getStyleClass().add("myDialog");
        return td;
    }

    public TextInputDialog createTextDialog(ButtonPanel buttons, String headerText, Double width) {
        Stage current = (Stage) buttons.getScene().getWindow();
        TextInputDialog td = new TextInputDialog();
        td.getDialogPane().setMinWidth(width);
        td.setHeaderText(LocalResource.getString(headerText));
        td.setX(current.getX() + (current.getWidth() / 2) - (width / 2));
        td.setY(current.getY() + (current.getHeight() / 2) - 200);
        td.initModality(Modality.APPLICATION_MODAL);
        td.initStyle(StageStyle.UNDECORATED);
        DialogPane tdPane = td.getDialogPane();
        tdPane.getStylesheets().add(LocalResource.cssResource);
        tdPane.getStyleClass().add("myDialog");
        return td;
    }

    public TextInputDialog createTextDialog(ButtonPanel buttons, String headerText, String defaultText) {
        Stage current = (Stage) buttons.getScene().getWindow();
        TextInputDialog td = new TextInputDialog(defaultText);
        td.setHeaderText(LocalResource.getString(headerText));
        td.setX(current.getX() + (current.getWidth() / 2) - 100);
        td.setY(current.getY() + (current.getHeight() / 2) - 200);
        td.initModality(Modality.APPLICATION_MODAL);
        td.initStyle(StageStyle.UNDECORATED);
        DialogPane tdPane = td.getDialogPane();
        tdPane.getStylesheets().add(LocalResource.cssResource);
        tdPane.getStyleClass().add("myDialog");
        return td;
    }

    public TextInputDialog createTextDialog(ButtonPanel buttons, String headerText, String defaultText, Double width) {
        Stage current = (Stage) buttons.getScene().getWindow();
        TextInputDialog td = new TextInputDialog(defaultText);
        td.setHeaderText(LocalResource.getString(headerText));
        td.getDialogPane().setMinWidth(width);
        td.setX(current.getX() + (current.getWidth() / 2) - (width / 2));
        td.setY(current.getY() + (current.getHeight() / 2) - 200);
        td.initModality(Modality.APPLICATION_MODAL);
        td.initStyle(StageStyle.UNDECORATED);
        DialogPane tdPane = td.getDialogPane();
        tdPane.getStylesheets().add(LocalResource.cssResource);
        tdPane.getStyleClass().add("myDialog");
        return td;
    }

    public static boolean isNumeric(String strNum) {
        if (strNum == null) {
            return false;
        }
        try {
            double d = Double.parseDouble(strNum);
        } catch (NumberFormatException nfe) {
            return false;
        }
        return true;
    }

}
