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


package uk.chromis.administration.utilities;

import uk.chromis.administration.products.*;
import java.net.URL;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.regex.*;
import javafx.beans.value.*;
import javafx.collections.*;
import javafx.event.*;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import static java.util.Arrays.asList;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.apache.commons.validator.GenericValidator;
import uk.chromis.custom.toggleswitch.ToggleSwitch;
import uk.chromis.administration.DatabaseLogic;
import uk.chromis.administration.base.FieldChecks;
import uk.chromis.administration.base.BasePanelController;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.main.Start;
import uk.chromis.administration.tax.TaxDataLogic;
import uk.chromis.basic.BasicException;
import uk.chromis.commons.dialogs.JAlertPane;
import uk.chromis.custom.controls.ExtendedComboBox;
import uk.chromis.pos.forms.LocalResource;

public class ProductPricingController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public Button btnClear1;
    public Button btnClear2;
    public Button btnClear3;
    public Button btnClear4;
    public Button btnClear5;
    public ExtendedComboBox cmbTaxCategory;
    public DatePicker dpChangeDate;
    public ExtendedComboBox cmbOriginalTaxCategory;
    public ExtendedComboBox cmbNewTaxCategory;
    public DatePicker dpChangeDateTax;

    public Label lblPanelName;
    public Label lblSeletedTitle;
    public Pane paneButtons;
    public Tab openingTab;
    public TabPane tpDataPane;
    public TableView<ProductPricingTableInfo> mainTable = new TableView<>();
    public ToggleSwitch tswtEnableSchedule;
    public Button btnProcessTax;

    public TextField txtReference;
    public TextField txtBarcode;
    public TextField txtDescription;
    public TextField txtSellPrice;
    public TextField txtSellPriceInc;
    public TextField txtBuyPrice;

    public TextField txtTierDiscount1;
    public TextField txtTierDiscount2;
    public TextField txtTierDiscount3;
    public TextField txtTierDiscount4;
    public TextField txtTierDiscount5;
    public TextField txtTierPrice1;
    public TextField txtTierPrice2;
    public TextField txtTierPrice3;
    public TextField txtTierPrice4;
    public TextField txtTierPrice5;
    public TextField txtTierPriceInc1;
    public TextField txtTierPriceInc2;
    public TextField txtTierPriceInc3;
    public TextField txtTierPriceInc4;
    public TextField txtTierPriceInc5;
    public TextField txtTierQty1;
    public TextField txtTierQty2;
    public TextField txtTierQty3;
    public TextField txtTierQty4;
    public TextField txtTierQty5;

    public TableColumn reference;
    public TableColumn barcodeProdTable;
    public TableColumn name;
    public TableColumn category;
    public TableColumn sellIncTax;
    public TableColumn sellPrice;
    public TableColumn buyPrice;

    private ObservableList<ProductPricingTableInfo> productPricingData = FXCollections.observableArrayList();

    private ProductPricingTableInfo productInfo;

    private final ProductDataLogic productDataLogic = new ProductDataLogic();
    private final TaxDataLogic taxDataLogic = new TaxDataLogic();

    private List<ProductInfo> products;
    private ProductInfo selectedProduct = null;

    private Boolean systemobject = false;
    private List<TierPricing> prices;
    private Boolean APIcall = false;

    private List<FieldChecks> fields;

    private StringBuilder sqlSB;

    private HashMap<String, String> categories = new HashMap<>();

    Dialogs dialog = new Dialogs();

    @Override
    public void reloadData() {

    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        //lock width & height to internal anchor
        apAnchor.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
        apAnchor.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(25));

        if (!DatabaseLogic.getInstance().schedulerEnabled()) {
            if (JAlertPane.showAlertDialog(JAlertPane.WARNING,
                    null,
                    LocalResource.getString("alert.scheduleroff"),
                    LocalResource.getString("alert.schedulerenable"),
                    JAlertPane.YES_NO_OPTION, true) == 5) {
                DatabaseLogic.getInstance().enabledScheduler();
            };
        }

        apAnchor.getChildren().add(actionButtons);
        actionButtons.addButtonListener(mainTable, this);

        actionButtons.removeButton(actionButtons.btnDelete);
        actionButtons.removeButton(actionButtons.btnAddNew);
        actionButtons.changeTooltp(actionButtons.btnRefresh, "tooltip.reloadRecords");

        //Create fields for compulsory fields
        fields = new ArrayList<>();
        fields.add(new FieldChecks(cmbTaxCategory, "No 'Tax Class' selected. \n"));
        fields.add(new FieldChecks(txtSellPrice, "No 'Selling price' entered. \n"));
        fields.add(new FieldChecks(txtBuyPrice, "No 'Buy Price' entered. \n"));

        cmbTaxCategory.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from taxcategories order by name")));

        DatabaseLogic.getInstance().getKeyedData("select id, name from categories order by name").forEach(c -> {
            categories.put(c.getId(), c.getName());
        });

        createPriceListeners();

        createTierListeners(txtTierQty1, txtTierPrice1, txtTierPriceInc1, txtTierDiscount1);
        createTierListeners(txtTierQty2, txtTierPrice2, txtTierPriceInc2, txtTierDiscount2);
        createTierListeners(txtTierQty3, txtTierPrice3, txtTierPriceInc3, txtTierDiscount3);
        createTierListeners(txtTierQty4, txtTierPrice4, txtTierPriceInc4, txtTierDiscount4);
        createTierListeners(txtTierQty5, txtTierPrice5, txtTierPriceInc5, txtTierDiscount5);

        buildProductTable();

        populateProductTable(new ArrayList(productDataLogic.getNonSystemProductsOnly(localGuid)));

        dpChangeDate.setValue(LocalDate.now().plusDays(1));
        dpChangeDate.focusedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (!newValue) {
                if (!GenericValidator.isDate(dpChangeDate.getEditor().getCharacters().toString(), null)) {
                    dialog.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.inValidDate"),
                            (Stage) apAnchor.getScene().getWindow(), true);
                    return;
                }
                if (dpChangeDate.getValue().isBefore(LocalDate.now().plusDays(1))) {
                    dialog.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.dateInPast"),
                            (Stage) apAnchor.getScene().getWindow(), true);
                }
                dpChangeDate.getEditor().setText(
                        (dpChangeDate.getValue().isBefore(LocalDate.now().plusDays(1)))
                        ? dpChangeDate.getConverter().toString(LocalDate.now().plusDays(1))
                        : dpChangeDate.getConverter().toString(dpChangeDate.getValue()));
            }
        });

        dpChangeDateTax.setValue(LocalDate.now());
        dpChangeDateTax.focusedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (!newValue) {
                if (!GenericValidator.isDate(dpChangeDateTax.getEditor().getCharacters().toString(), null)) {
                    dialog.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.inValidDate"),
                            (Stage) apAnchor.getScene().getWindow(), true);
                    return;
                }
                if (dpChangeDateTax.getValue().isBefore(LocalDate.now())) {
                    dialog.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.dateInPastTax"),
                            (Stage) apAnchor.getScene().getWindow(), true);
                }
                dpChangeDateTax.getEditor().setText(
                        (dpChangeDateTax.getValue().isBefore(LocalDate.now()))
                        ? dpChangeDateTax.getConverter().toString(LocalDate.now())
                        : dpChangeDateTax.getConverter().toString(dpChangeDateTax.getValue()));
            }
        });

        btnProcessTax.setDisable(false);
        dpChangeDateTax.setDisable(true);
        tswtEnableSchedule.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            btnProcessTax.setDisable(newValue);
            dpChangeDateTax.setDisable(!newValue);

        });

        cmbOriginalTaxCategory.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from taxcategories order by name")));
        cmbNewTaxCategory.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from taxcategories order by name")));

        addDirtyListener();
        dirty.setValue(false);
    }

    public void processTaxChange() {
        if (cmbNewTaxCategory.getSelectedKey() == null || cmbOriginalTaxCategory.getSelectedKey() == null) {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.missingJobData"), (Stage) apAnchor.getScene().getWindow(), true);
            return;
        }

        if (cmbNewTaxCategory.getSelectedKey().equals(cmbOriginalTaxCategory.getSelectedKey())) {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.taxDataIdentical"), (Stage) apAnchor.getScene().getWindow(), true);
            return;
        }

        sqlSB = new StringBuilder("update products set pricesellinc = (pricesell * (1 + ");
        sqlSB.append(taxDataLogic.getTaxRate(cmbNewTaxCategory.getSelectedKey()));
        sqlSB.append(")), taxcat = '");
        sqlSB.append(cmbNewTaxCategory.getSelectedKey());
        sqlSB.append("' where taxcat = '");
        sqlSB.append(cmbOriginalTaxCategory.getSelectedKey());
        sqlSB.append("'");

        taxDataLogic.runSQLQuery(sqlSB.toString());
        Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.processingCompleted"), (Stage) apAnchor.getScene().getWindow(), true);

    }

    public void actionClearPricing(ActionEvent evt) {
        switch (((Button) evt.getSource()).getId()) {
            case "btnClear1":
                resetPricingPanel(4);
                break;
            case "btnClear2":
                resetPricingPanel(3);
                break;
            case "btnClear3":
                resetPricingPanel(2);
                break;
            case "btnClear4":
                resetPricingPanel(1);
                break;
        }
    }

    public void addProductTableRow(ProductInfo p) {
        productPricingData.add(new ProductPricingTableInfo(p.getId(), p.getReference(), p.getCode(), p.getName(), p.getAlias(),
                categories.get(p.getCategory()), localeString(p.getPriceSell()), String.format(currentLocale, "%.3f", p.getPriceBuy()),
                localeString(p.getPriceSellInc()), p.getSiteGuid()));
        lblSeletedTitle.setText(LocalResource.getString("lbl.productsTitle") + " :- " + mainTable.getItems().size() + " records");
    }

    public void buildProductTable() {
        reference.setCellValueFactory(new PropertyValueFactory<>("reference"));
        barcodeProdTable.setCellValueFactory(new PropertyValueFactory<>("barcode"));
        name.setCellValueFactory(new PropertyValueFactory<>("name"));
        category.setCellValueFactory(new PropertyValueFactory<>("category"));
        sellIncTax.setCellValueFactory(new PropertyValueFactory<>("sellPriceInc"));
        sellPrice.setCellValueFactory(new PropertyValueFactory<>("sellPrice"));
        buyPrice.setCellValueFactory(new PropertyValueFactory<>("buyPrice"));

        mainTable.setItems(productPricingData);
        mainTableListener();
    }

    private void calculatePricingTiers() {
        txtTierPrice1.setText((txtTierDiscount1.getText().equals("0.00")) ? localeString(0.0) : localeString(calculateUnitPriceFromDiscount(txtTierDiscount1)));
        txtTierPriceInc1.setText(localeString(calculateUnitPriceInc(txtTierPrice1)));
        txtTierPrice2.setText((txtTierDiscount2.getText().equals("0.00")) ? localeString(0.0) : localeString(calculateUnitPriceFromDiscount(txtTierDiscount2)));
        txtTierPriceInc2.setText(localeString(calculateUnitPriceInc(txtTierPrice2)));
        txtTierPrice3.setText((txtTierDiscount3.getText().equals("0.00")) ? localeString(0.0) : localeString(calculateUnitPriceFromDiscount(txtTierDiscount3)));
        txtTierPriceInc3.setText(localeString(calculateUnitPriceInc(txtTierPrice3)));
        txtTierPrice4.setText((txtTierDiscount4.getText().equals("0.00")) ? localeString(0.0) : localeString(calculateUnitPriceFromDiscount(txtTierDiscount4)));
        txtTierPriceInc4.setText(localeString(calculateUnitPriceInc(txtTierPrice4)));
        txtTierPrice5.setText((txtTierDiscount5.getText().equals("0.00")) ? localeString(0.0) : localeString(calculateUnitPriceFromDiscount(txtTierDiscount5)));
        txtTierPriceInc5.setText(localeString(calculateUnitPriceInc(txtTierPrice5)));
    }

    private Double calculateSellPrice() {
        Double sell = (txtSellPriceInc.getText().isEmpty()) ? 0.00 : parseLocaleString(txtSellPriceInc.getText());
        return (cmbTaxCategory.getSelectedKey() == null) ? 0.00 : (sell / (1.0 + taxDataLogic.getTaxRate(cmbTaxCategory.getSelectedKey())));
    }

    private Double calculateSellPriceInc() {
        Double sell = (txtSellPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(txtSellPrice.getText());
        return (cmbTaxCategory.getSelectedKey() == null) ? 0.00 : sell + (sell * taxDataLogic.getTaxRate(cmbTaxCategory.getSelectedKey()));
    }

    private Double calculateUnitDiscount(TextField unitPrice) {
        Double sell = (unitPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(unitPrice.getText());
        Double retail = (txtSellPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(txtSellPrice.getText());
        return (1 - (sell / retail)) * 100;
    }

    private Double calculateUnitPrice() {
        Double sell = (txtSellPriceInc.getText().isEmpty()) ? 0.00 : parseLocaleString(txtSellPriceInc.getText());
        return (cmbTaxCategory.getSelectedKey() == null) ? 0.00 : (sell / (1.0 + taxDataLogic.getTaxRate(cmbTaxCategory.getSelectedKey())));
    }

    private Double calculateUnitPriceInc(TextField unitPriceInc) {
        Double sell = (unitPriceInc.getText().isEmpty()) ? 0.00 : parseLocaleString(unitPriceInc.getText());
        return (cmbTaxCategory.getSelectedKey() == null) ? 0.00 : sell + (sell * taxDataLogic.getTaxRate(cmbTaxCategory.getSelectedKey()));
    }

    private Double calculateUnitPrice(TextField unitPrice) {
        Double sell = (unitPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(unitPrice.getText());
        return (cmbTaxCategory.getSelectedKey() == null) ? 0.00 : (sell / (1.0 + taxDataLogic.getTaxRate(cmbTaxCategory.getSelectedKey())));
    }

    private Double calculateUnitPriceFromDiscount(TextField unitDiscount) {
        Double discount = (unitDiscount.getText().isEmpty()) ? 0.00 : parseLocaleString(unitDiscount.getText());
        Double sell = (txtSellPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(txtSellPrice.getText());
        return sell - (sell * (discount / 100));
    }

    private void createPriceListeners() {
        txtSellPrice.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!APIcall) {
                if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                    txtSellPrice.setText(oldValue);
                } else {
                    APIcall = true;
                    if (!newValue.equals(".")) {
                        txtSellPriceInc.setText(localeString(calculateSellPriceInc()));
                        calculatePricingTiers();
                    }
                    APIcall = false;
                }
            }
            dirty.setValue(true);
        });

        txtSellPrice.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                txtSellPrice.setText(localeString(
                        (txtSellPrice.getText().equals(".") || txtSellPrice.getText().equals(",") || txtSellPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(txtSellPrice.getText())));
            }
        });

        txtBuyPrice.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!APIcall) {
                if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                    txtBuyPrice.setText(oldValue);
                } else {
                    APIcall = true;
                    if (!newValue.equals(".")) {
                    }
                    APIcall = false;
                }
            }
            dirty.setValue(true);
        });

        txtBuyPrice.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                txtBuyPrice.setText(localeString(
                        (txtBuyPrice.getText().equals(".") || txtBuyPrice.getText().equals(",") || txtBuyPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(txtBuyPrice.getText())));
            }
        });

        txtSellPriceInc.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!APIcall) {
                if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                    txtSellPriceInc.setText(oldValue);
                } else {
                    APIcall = true;
                    if (!newValue.equals(".")) {
                        txtSellPrice.setText(localeString(calculateSellPrice()));
                        calculatePricingTiers();
                    }
                    APIcall = false;
                }
            }
            dirty.setValue(true);
        });

        txtSellPriceInc.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                txtSellPriceInc.setText(localeString(
                        (txtSellPriceInc.getText().equals(".") || txtSellPriceInc.getText().isEmpty()) ? 0.00 : parseLocaleString(txtSellPriceInc.getText())));
            }
        });

        cmbTaxCategory.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            APIcall = true;
            txtSellPriceInc.setText(localeString(calculateSellPriceInc()));
            APIcall = false;
            dirty.setValue(true);
        });
    }

    private void createTierListeners(TextField startingQty, TextField unitPrice, TextField unitPriceInc, TextField unitDiscount) {
        startingQty.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!APIcall) {
                if (!newValue.matches("\\d*?")) {
                    startingQty.setText(oldValue);
                }
            }
            dirty.setValue(true);
        });

        unitPrice.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!APIcall) {
                if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                    unitPrice.setText(oldValue);
                } else {
                    APIcall = true;
                    if (!newValue.equals(".")) {
                        unitPriceInc.setText(localeString(calculateUnitPriceInc(unitPrice)));
                        unitDiscount.setText(localeString(calculateUnitDiscount(unitPrice)));
                    }
                    APIcall = false;
                }
            }
            dirty.setValue(true);
        });

        unitPriceInc.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!APIcall) {
                if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                    unitPrice.setText(oldValue);
                } else {
                    APIcall = true;
                    if (!newValue.equals(".")) {
                        unitPrice.setText(localeString(calculateUnitPrice(unitPriceInc)));
                        unitDiscount.setText(localeString(calculateUnitDiscount(unitPrice)));
                    }
                    APIcall = false;
                }
            }
            dirty.setValue(true);
        });

        unitDiscount.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!APIcall) {
                if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                    unitDiscount.setText(oldValue);
                } else {
                    APIcall = true;
                    if (!newValue.equals(".")) {
                        unitPrice.setText(localeString(calculateUnitPriceFromDiscount(unitDiscount)));
                        unitPriceInc.setText(localeString(calculateUnitPriceInc(unitPrice)));
                    }
                    APIcall = false;
                }
            }
            dirty.setValue(true);
        });

        unitPrice.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                unitPrice.setText(localeString(
                        (unitPrice.getText().equals(".") || unitPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(unitPrice.getText())));
            }
        });

        unitPriceInc.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                unitPriceInc.setText(localeString(
                        (unitPriceInc.getText().equals(".") || unitPriceInc.getText().isEmpty()) ? 0.00 : parseLocaleString(unitPriceInc.getText())));
            }
        });

        startingQty.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                startingQty.setText((startingQty.getText().isEmpty()) ? "0" : startingQty.getText());
            }
        });

        unitDiscount.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                unitDiscount.setText(localeString(
                        (unitDiscount.getText().equals(".") || unitDiscount.getText().isEmpty()) ? 0.00 : parseLocaleString(unitDiscount.getText())));
            }
        });
    }

    private void populatePricing() {
        APIcall = true;
        resetPricingPanel(5);
        if (prices != null) {
            txtTierQty1.setText(String.valueOf(prices.get(0).getTierQty()));
            txtTierPrice1.setText(localeString(prices.get(0).getTierPrice()));
            txtTierPriceInc1.setText(localeString(prices.get(0).getTierPriceInc()));
            txtTierQty2.setText(String.valueOf(prices.get(1).getTierQty()));
            txtTierPrice2.setText(localeString(prices.get(1).getTierPrice()));
            txtTierPriceInc2.setText(localeString(prices.get(1).getTierPriceInc()));
            txtTierQty3.setText(String.valueOf(prices.get(2).getTierQty()));
            txtTierPrice3.setText(localeString(prices.get(2).getTierPrice()));
            txtTierPriceInc3.setText(localeString(prices.get(2).getTierPriceInc()));
            txtTierQty4.setText(String.valueOf(prices.get(3).getTierQty()));
            txtTierPrice4.setText(localeString(prices.get(3).getTierPrice()));
            txtTierPriceInc4.setText(localeString(prices.get(3).getTierPriceInc()));
            txtTierQty5.setText(String.valueOf(prices.get(4).getTierQty()));
            txtTierPrice5.setText(localeString(prices.get(4).getTierPrice()));
            txtTierPriceInc5.setText(localeString(prices.get(4).getTierPriceInc()));
            dirty.setValue(false);
        } else {
            resetPricingPanel(4);
        }
        APIcall = false;
    }

    public void populateProductFields() {
        APIcall = true;
        productInfo = mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());

        selectedProduct = productDataLogic.getProductInfo(productInfo.getId());
        lblPanelName.setText(selectedProduct.getName());

        //Populate the general tab
        txtReference.setText(selectedProduct.getReference());
        txtBarcode.setText(selectedProduct.getCode());
        txtDescription.setText(selectedProduct.getName());
        cmbTaxCategory.setSelectedItem(selectedProduct.getTaxcat());
        txtSellPrice.setText(localeString(selectedProduct.getPriceSell()));
        txtBuyPrice.setText(localeString(selectedProduct.getPriceBuy()));
        txtSellPriceInc.setText(localeString(selectedProduct.getPriceSellInc()));

        TierPricing tiers = new TierPricing();
        prices = new ArrayList<>();
        prices = tiers.getPricing(selectedProduct.getId(), selectedProduct.getSiteGuid());

        systemobject = (selectedProduct.isSystemObject());

        txtTierQty1.setDisable(systemobject);
        txtTierQty2.setDisable(systemobject);
        txtTierQty3.setDisable(systemobject);
        txtTierQty4.setDisable(systemobject);
        txtTierQty5.setDisable(systemobject);

        txtTierPriceInc1.disableProperty().bind(txtTierQty1.disabledProperty());
        txtTierPriceInc2.disableProperty().bind(txtTierQty2.disabledProperty());
        txtTierPriceInc3.disableProperty().bind(txtTierQty3.disabledProperty());
        txtTierPriceInc4.disableProperty().bind(txtTierQty4.disabledProperty());
        txtTierPriceInc5.disableProperty().bind(txtTierQty4.disabledProperty());

        txtTierPrice1.disableProperty().bind(txtTierQty1.disabledProperty());
        txtTierPrice2.disableProperty().bind(txtTierQty2.disabledProperty());
        txtTierPrice3.disableProperty().bind(txtTierQty3.disabledProperty());
        txtTierPrice4.disableProperty().bind(txtTierQty4.disabledProperty());
        txtTierPrice5.disableProperty().bind(txtTierQty4.disabledProperty());

        txtTierDiscount1.disableProperty().bind(txtTierQty1.disabledProperty());
        txtTierDiscount2.disableProperty().bind(txtTierQty2.disabledProperty());
        txtTierDiscount3.disableProperty().bind(txtTierQty3.disabledProperty());
        txtTierDiscount4.disableProperty().bind(txtTierQty4.disabledProperty());
        txtTierDiscount5.disableProperty().bind(txtTierQty4.disabledProperty());

        btnClear1.disableProperty().bind(txtTierQty1.disabledProperty());
        btnClear2.disableProperty().bind(txtTierQty2.disabledProperty());
        btnClear3.disableProperty().bind(txtTierQty3.disabledProperty());
        btnClear4.disableProperty().bind(txtTierQty4.disabledProperty());
        btnClear5.disableProperty().bind(txtTierQty4.disabledProperty());

        populatePricing();

        APIcall = false;
        dirty.setValue(false);
        actionButtons.enableAfterNewRecord(mainTable);
    }

    public void populateProductTable(ArrayList list) {
        products = list;

        products.forEach((p) -> {
            productPricingData.add(new ProductPricingTableInfo(p.getId(), p.getReference(), p.getCode(), p.getName(), p.getAlias(),
                    categories.get(p.getCategory()), localeString(p.getPriceSell()), String.format(currentLocale, "%.3f", p.getPriceBuy()),
                    localeString(p.getPriceSellInc()), p.getSiteGuid()));
        });
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                mainTable.requestFocus();
                mainTable.getSelectionModel().select(0);
                mainTable.getFocusModel().focus(0);
            }
        });
        lblSeletedTitle.setText(LocalResource.getString("lbl.productsTitle") + " :- " + mainTable.getItems().size() + " records");
    }

    private void resetPricingPanel(int count) {
        APIcall = true;
        if (count >= 1) {
            txtTierQty5.setText("0");
            txtTierDiscount5.setText(localeString(0.0));
            txtTierPrice5.setText(localeString(0.0));
            txtTierPriceInc5.setText(localeString(0.0));
        }
        if (count >= 2) {
            txtTierQty4.setText("0");
            txtTierDiscount4.setText(localeString(0.0));
            txtTierPrice4.setText(localeString(0.0));
            txtTierPriceInc4.setText(localeString(0.0));
        }
        if (count >= 3) {
            txtTierQty3.setText("0");
            txtTierDiscount3.setText(localeString(0.0));
            txtTierPrice3.setText(localeString(0.0));
            txtTierPriceInc3.setText(localeString(0.0));
        }
        if (count >= 4) {
            txtTierQty2.setText("0");
            txtTierDiscount2.setText(localeString(0.0));
            txtTierPrice2.setText(localeString(0.0));
            txtTierPriceInc2.setText(localeString(0.0));
        }
        if (count >= 5) {
            txtTierQty1.setText("0");
            txtTierDiscount1.setText(localeString(0.0));
            txtTierPrice1.setText(localeString(0.0));
            txtTierPriceInc1.setText(localeString(0.0));
        }
        APIcall = false;
    }

    @Override
    public void addTableRow(Object o) {
        ProductInfo p = (ProductInfo) o;
        productPricingData.add(new ProductPricingTableInfo(p.getId(), p.getReference(), p.getCode(), p.getName(), p.getAlias(),
                categories.get(p.getCategory()), localeString(p.getPriceSell()), String.format(currentLocale, "%.3f", p.getPriceBuy()),
                localeString(p.getPriceSellInc()), p.getSiteGuid()));
        lblSeletedTitle.setText(LocalResource.getString("lbl.productsTitle") + " :- " + mainTable.getItems().size() + " records");
        lblPanelName.setText(p.getName());
        mainTable.getSelectionModel().select(mainTable.getItems().size() - 1);
        mainTable.scrollTo(mainTable.getItems().size() - 1);
    }

    @Override
    public void deleteRecord() {

    }

    @Override
    public void mainTableListener() {
        mainTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                if (checkDirty((Stage) apAnchor.getScene().getWindow())) {
                    mainTable.requestFocus();
                    mainTable.getFocusModel().focus(mainTable.getSelectionModel().getSelectedIndex());
                    populateProductFields();
                    selectedRow = mainTable.getSelectionModel().getSelectedIndex();
                }
            }
        });
    }

    @Override
    public void newRecord() {
    }

    @Override
    public void nextRow() {
        if (checkDirty((Stage) apAnchor.getScene().getWindow())) {
            mainTable.getSelectionModel().selectBelowCell();
        }
    }

    @Override
    public void previousRow() {
        if (checkDirty((Stage) apAnchor.getScene().getWindow())) {
            mainTable.getSelectionModel().selectAboveCell();
        }
    }

    @Override
    public void refreshRecords() {
        if (checkDirty((Stage) apAnchor.getScene().getWindow())) {
            mainTable.getItems().clear();
            populateProductTable(new ArrayList(productDataLogic.getProductsOnly(localGuid)));
            actionButtons.enableAfterNewRecord(mainTable);
            dirty.setValue(false);
        }
    }

    @Override
    public void resetFields() {

    }

    @Override
    public Boolean saveRecord() {
        if (tpDataPane.getSelectionModel().getSelectedItem().getId().equalsIgnoreCase("taxUpdaterTab")) {
            if (!tswtEnableSchedule.isSelected()) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.notscheduledJob"), (Stage) apAnchor.getScene().getWindow(), true);
                return false;
            }
            if (cmbNewTaxCategory.getSelectedKey() == null || cmbOriginalTaxCategory.getSelectedKey() == null) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.missingJobData"), (Stage) apAnchor.getScene().getWindow(), true);
                return false;
            }

            if (cmbNewTaxCategory.getSelectedKey().equals(cmbOriginalTaxCategory.getSelectedKey())) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.taxDataIdentical"), (Stage) apAnchor.getScene().getWindow(), true);
                return false;
            }

            sqlSB = new StringBuilder("update products set pricesellinc = (pricesell * (1 + ");
            sqlSB.append(taxDataLogic.getTaxRate(cmbNewTaxCategory.getSelectedKey()));
            sqlSB.append(")), taxcat = '");
            sqlSB.append(cmbNewTaxCategory.getSelectedKey());
            sqlSB.append("' where taxcat = '");
            sqlSB.append(cmbOriginalTaxCategory.getSelectedKey());
            sqlSB.append("'");

            Object[] record = new Object[3];
            record[0] = UUID.randomUUID().toString();
            record[1] = sqlSB.toString();
            record[2] = java.sql.Date.valueOf(dpChangeDateTax.getValue());

            try {
                productDataLogic.productTaxUpdate().exec(record);
                cmbNewTaxCategory.getSelectionModel().clearSelection();
                cmbOriginalTaxCategory.getSelectionModel().clearSelection();
                dpChangeDateTax.setValue(LocalDate.now());
                Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.jobSaved"), (Stage) apAnchor.getScene().getWindow(), true);
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Save Error");
                return false;
            }
        }

        if (!checkCompulsoryFields(fields, (Stage) apAnchor.getScene().getWindow())) {
            return false;
        }

        Object[] record = new Object[8];
        record[0] = selectedProduct.getId();
        record[1] = parseLocaleString(txtBuyPrice.getText());
        record[2] = parseLocaleString(txtSellPrice.getText());
        record[3] = parseLocaleString(txtSellPriceInc.getText());
        record[4] = cmbTaxCategory.getSelectedKey();
        record[5] = java.sql.Date.valueOf(dpChangeDate.getValue());
        record[6] = selectedProduct.getSiteGuid();

        prices = new ArrayList();
        prices.add(new TierPricing(Integer.valueOf(txtTierQty1.getText()),
                (Integer.valueOf(txtTierQty1.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPrice1.getText()),
                (Integer.valueOf(txtTierQty1.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPriceInc1.getText())
        ));

        prices.add(new TierPricing(Integer.valueOf(txtTierQty2.getText()),
                (Integer.valueOf(txtTierQty2.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPrice2.getText()),
                (Integer.valueOf(txtTierQty2.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPriceInc2.getText())
        ));

        prices.add(new TierPricing(Integer.valueOf(txtTierQty3.getText()),
                (Integer.valueOf(txtTierQty3.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPrice3.getText()),
                (Integer.valueOf(txtTierQty3.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPriceInc3.getText())
        ));

        prices.add(new TierPricing(Integer.valueOf(txtTierQty4.getText()),
                (Integer.valueOf(txtTierQty4.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPrice4.getText()),
                (Integer.valueOf(txtTierQty4.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPriceInc4.getText())
        ));

        prices.add(new TierPricing(Integer.valueOf(txtTierQty5.getText()),
                (Integer.valueOf(txtTierQty5.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPrice5.getText()),
                (Integer.valueOf(txtTierQty5.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPriceInc5.getText())
        ));

        record[7] = prices;
        try {
            productDataLogic.productPricingUpdate().exec(record);
            dirty.setValue(false);
            updateRow(selectedRow, productDataLogic.getProduct(selectedProduct.getId()));
            selectedRow = mainTable.getSelectionModel().getSelectedIndex();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Save Error");
            return false;
        }

        dirty.setValue(false);
        return true;
    }

    @Override
    public void searchRecords() {
        if (checkDirty((Stage) apAnchor.getScene().getWindow())) {

            String searchStr = null;
            td = createTextDialog(actionButtons, "lbl.searchProducts");
            Optional<String> result = td.showAndWait();
            if (result.isPresent()) {
                searchStr = result.get();
                if (searchStr.isBlank()) {
                    return;
                }
            } else {
                return;
            }

            if (searchStr.startsWith("?")) {
                mainTable.getItems().clear();
                populateProductTable(new ArrayList(productDataLogic.searchByValue(searchStr.substring(1))));
                return;
            }

            Map<String, String> optionsMap = new LinkedHashMap<>();
            optionsMap.put("pricebuy", "pricebuy");
            optionsMap.put("buyprice", "pricebuy");
            optionsMap.put("buy", "pricebuy");
            optionsMap.put("sellpriceinc", "sellpriceinc");
            optionsMap.put("pricesellinc", "pricesellinc");
            optionsMap.put("pricesell", "pricesell");
            optionsMap.put("sellprice", "pricesell");
            optionsMap.put("sellinc", "pricesellinc");
            optionsMap.put("sell", "pricesell");

            List<String> operators = new ArrayList(asList(">=", "<=", "<>", "!=", ">", "=", "<"));

            String option = null;
            String operator = null;
            StringBuilder sb = new StringBuilder(searchStr);

            // for (String s : options) {
            for (String s : optionsMap.keySet()) {
                if (sb.toString().toLowerCase().contains(s)) {
                    if (option != null) {
                        Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.searchParserContext"), (Stage) apAnchor.getScene().getWindow(), true);
                        return;
                    }
                    option = s;
                    sb.replace(sb.indexOf(s), sb.indexOf(s) + (s.length()), "");
                }
            }

            sb = new StringBuilder(sb.toString().trim());
            for (String o : operators) {
                if (sb.toString().toLowerCase().contains(o)) {
                    if (sb.indexOf(o) != 0) {
                        Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.searchParserContext"), (Stage) apAnchor.getScene().getWindow(), true);
                        return;
                    }
                    if (operator != null) {
                        Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.searchParserContext"), (Stage) apAnchor.getScene().getWindow(), true);
                        return;
                    }
                    operator = o;
                    sb.replace(sb.indexOf(o), sb.indexOf(o) + (o.length()), "");
                }
            }

            Pattern p;
            Matcher m;
            if (option != null & operator != null) {
                p = Pattern.compile("^[0-9.]++$");
                m = p.matcher(sb.toString().trim());
                if (m.matches()) {
                    mainTable.getItems().clear();
                    populateProductTable(new ArrayList(productDataLogic.searchByValue(optionsMap.get(option) + operator + sb.toString().trim())));
                    return;
                } else {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.searchParserContext"), (Stage) apAnchor.getScene().getWindow(), true);
                    return;
                }
            }

            p = Pattern.compile("^[A-Za-z0-9-_ /&]++$");
            m = p.matcher(searchStr);
            if (m.matches()) {
                if (searchStr.length() > 0) {
                    mainTable.getItems().clear();
                    populateProductTable(new ArrayList(productDataLogic.searchProduct("%" + searchStr + "%")));
                }
            }
        }
    }

    @Override
    public void updateRow(Integer oldRow, Object o) {
        ProductInfo p = (ProductInfo) o;
        Integer row = mainTable.getSelectionModel().getSelectedIndex();
        mainTable.getItems().set(oldRow, new ProductPricingTableInfo(p.getId(), p.getReference(), p.getCode(), p.getName(), p.getAlias(),
                categories.get(p.getCategory()), localeString(p.getPriceSell()), String.format(currentLocale, "%.3f", p.getPriceBuy()),
                localeString(p.getPriceSellInc()), p.getSiteGuid()));
        mainTable.getSelectionModel().select(row);

    }

    public Boolean isDirty() {
        return dirty.getValue();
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

    }

    @Override
    public void cancelEdit() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void enableTableView() {
        
    }

}
