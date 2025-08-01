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
package uk.chromis.administration.products;

import uk.chromis.administration.recipes.RecipeLineInfo;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.*;
import static java.util.Arrays.asList;
import java.util.List;
import java.util.logging.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.beans.value.*;
import javafx.collections.*;
import javafx.event.*;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import java.util.stream.Collectors;
import javafx.application.Platform;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.embed.swing.SwingNode;
import javafx.stage.Stage;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import org.apache.commons.lang.StringUtils;
import uk.chromis.administration.DatabaseLogic;
import uk.chromis.administration.base.FieldChecks;
import uk.chromis.administration.base.BasePanelController;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.suppliers.SupplierDataLogic;
import uk.chromis.administration.tax.TaxDataLogic;
import uk.chromis.basic.BasicException;
import uk.chromis.custom.controls.ExtendedComboBox;
import uk.chromis.custom.controls.ImageEditor;
import uk.chromis.administration.KeyedData;
import uk.chromis.administration.main.Start;
import uk.chromis.custom.toggleswitch.ToggleSwitch;
import uk.chromis.format.Formats;
import uk.chromis.globals.IconFactory;
import uk.chromis.globals.SystemProperty;
import uk.chromis.pos.forms.LocalResource;
import uk.chromis.pos.util.BarcodeValidator;
import uk.chromis.pos.util.ThumbNailBuilder;

public class ProductController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;

    public Tab openingTab;
    public Tab tabStockLevels;
    public FlowPane btnFlow;
    public TabPane tpDataPane;

    public Button btnAddPLU, btnAddSupplier, btnAddStockLevel;
    public Button btnClear1, btnClear2, btnClear3, btnClear4, btnClear5;

    public ExtendedComboBox cmbAttributes, cmbBuyUOM, cmbStockUOM, cmbSupplierUOM;
    public ExtendedComboBox cmbSuppliers;
    public ExtendedComboBox cmbUnitsOfMeasure, cmbRecipeItem;
    public ExtendedComboBox cmbRemotePrinter;
    public ExtendedComboBox cmbLocations;
    public ExtendedComboBox cmbSellingUOM;
    public ExtendedComboBox cmbTaxCategory;
    public ExtendedComboBox cmbCategory;
    public ExtendedComboBox cmbBuyTaxCategory;

    public Label lblAge, lblButton, lblCatalog, lblMax, lblPanelName, lblPercent, lblSeletedTitle, buyUOMValue;

    public ToggleSwitch tswtAgeWarning, tswtIngredient, tswtAlwaysAvailable, tswtAuxiliary, tswtBoldL1, tswtBoldL2;
    public ToggleSwitch tswtButtonImage, tswtCanDiscount, tswtInCatalog, tswtIsScale, tswtIsServiceItem, tswtItalicL1;
    public ToggleSwitch tswtItalicL2, tswtManageStockLevel, tswtMandatoryAttributes, tswtVariablePrice;
    public ToggleSwitch tswtWarrantyReceipt;
    public ToggleSwitch tswtRetireProduct;
    public ToggleSwitch tswtPrinter;
    public ToggleSwitch tswtScreen;
    public ToggleSwitch tswtCanHaveAuxiliary;

    public Pane paneButtons, paneCollectX, paneEarnX, paneImageBox, paneLoyalty;

    public Spinner discountSpinner;
    public Spinner spinRemoteScreen;

    public RadioButton rbLine1L1, rbLine1L2, rbLine1N, rbLine1S1, rbLine1S2;
    public RadioButton rbLine2L1, rbLine2L2, rbLine2N, rbLine2S1, rbLine2S2;

    public TableView barcodeTable, supplierTable, recipeTable;
    public TableView<ProductTableInfo> mainTable = new TableView<>();
    public TableView<StockLevelInfo> stockLevelTable = new TableView<>();

    public TextArea txtProperties;

    //
    public TextField txtSellPriceInc, txtSellPrice, txtBuyPrice, txtGrossMargin, txtGrossProfit, txtCommission;

    public TextField txtAddBarcode, txtAge, txtBarcode, txtCatalogOrder, txtBurnValue, txtDescription;
    public TextField txtDisplayLine1, txtDisplayLine2, txtEarnValue, txtLoyaltyMultiplier;
    public TextField txtReference, txtShortName, txtSupplierStockCode;
    public TextField txtTierDiscount1, txtTierDiscount2, txtTierDiscount3, txtTierDiscount4, txtTierDiscount5, txtSellingQty;
    public TextField txtTierPrice1, txtTierPrice2, txtTierPrice3, txtTierPrice4, txtTierPrice5;
    public TextField txtTierPriceInc1, txtTierPriceInc2, txtTierPriceInc3, txtTierPriceInc4, txtTierPriceInc5;
    public TextField txtTierQty1, txtTierQty2, txtTierQty3, txtTierQty4, txtTierQty5;
    public TextField txtMinimum, txtMaximum, txtKitchenDescription, txtPackCost;

    public TableColumn reference, barcodeProdTable, name, category, sellIncTax, sellPrice, buyPrice, isIngredient, isAuxiliary;
    public TableColumn supplierName, supplierCode, uomfactor, uomdescription, packcost;
    public TableColumn barcode, sellQty, uomdescriptionBcTable;
    public TableColumn location, current, minimum, maximum;

    private ProductTableInfo productInfo;
    private Properties props;

    private List<BarcodeInfo> barcodes;
    private List<ProductSupplierInfo> productSuppliers;
    private List<StockLevelInfo> stocking;
    private List<RecipeLineInfo> recipeLines;

    private final ProductDataLogic productDataLogic = new ProductDataLogic();
    private final TaxDataLogic taxDataLogic = new TaxDataLogic();
    private final SupplierDataLogic supplierDataLogic = new SupplierDataLogic();

    private ProductInfo selectedProduct = null;

    private Boolean systemobject = false;
    private Boolean showImage = false;
    private Boolean APIcall = false;

    private LinkedHashMap<String, Integer> displayMap;
    private ToggleGroup line1Font, line2Font;

    private List<TierPricing> prices;

    private HashMap<String, String> entries;
    private List<FieldChecks> fields;

    private ObservableList<ProductTableInfo> productData = FXCollections.observableArrayList();
    private ObservableList<BarcodeInfo> barcodeData = FXCollections.observableArrayList();
    private ObservableList<ProductSupplierInfo> supplierData = FXCollections.observableArrayList();
    private ObservableList<StockLevelInfo> stockLevelsData = FXCollections.observableArrayList();

    private ObservableList<ProductTableInfo> search = FXCollections.observableArrayList();
    private FilteredList<ProductTableInfo> filteredList;
    private SortedList<ProductTableInfo> sortedData;

    @Override
    public void reloadData() {
        productData = FXCollections.observableArrayList(new ArrayList(productDataLogic.getProductsForTableView(localGuid)));
        loadComboValues();
        dirty.set(false);
        clearSearchResults();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        //lock width & height to internal anchor
        apAnchor.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
        apAnchor.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(25));

        apAnchor.getChildren().add(actionButtons);
        actionButtons.addButtonListener(mainTable, this);

        //Add image panel
        imageEd.setLayoutX(655.0);
        imageEd.setLayoutY(3.0);
        imageEd.setMaxHeight(275);
        imageEd.setMaxWidth(262);
        paneImageBox.getChildren().add(imageEd);

        ImageEditor.dirty.addListener((ChangeListener<Boolean>) (observable, oldValue, newValue) -> {
            if (ImageEditor.dirty.getValue()) {
                dirty.setValue(true);
                ImageEditor.dirty.setValue(false);
            }
        });

        txtMinimum.setText(localeString(0.00));
        txtMaximum.setText(localeString(0.00));
        buyUOMValue.setText(localeString(1.00));
        txtPackCost.setText(localeString(1.00));
        txtSellingQty.setText(localeString(1.00));
        lblPanelName.setText("");

        //Create entries for duplicate checks
        entries = new HashMap<>();
        entries.put("reference", "Reference already exists \n");
        entries.put("code", "Barcode already exists \n");
        entries.put("name", "Description already exists \n");

        //Create fields for compulsory fields
        fields = new ArrayList<>();
        fields.add(new FieldChecks(txtReference, "No 'Reference' data entered. \n"));
        fields.add(new FieldChecks(txtBarcode, "No 'Barcode' data entered. \n"));
        fields.add(new FieldChecks(txtDescription, "No 'Ticket Description' data entered. \n"));
        fields.add(new FieldChecks(cmbCategory, "No 'Category' selected. \n"));
        fields.add(new FieldChecks(cmbTaxCategory, "No 'Tax Class' selected. \n"));
        fields.add(new FieldChecks(txtSellPrice, "No 'Selling price' entered. \n"));
        fields.add(new FieldChecks(txtBuyPrice, "No 'Buy Price' entered. \n"));

        //Populate the combobox lists
        loadComboValues();

        cmbUnitsOfMeasure.setSelectedItem("000-each");
        cmbStockUOM.setSelectedItem("000-each");
        cmbSellingUOM.setSelectedItem("000-each");
        cmbBuyUOM.setSelectedItem("000-each");
        cmbSupplierUOM.setSelectedItem("000-each");

        //Set up loyalty pane
        paneLoyalty.setVisible(SystemProperty.LOYALTYENABLED);
        if (SystemProperty.LOYALTYTYPE.equals("earnx")) {
            paneCollectX.setVisible(true);
            paneCollectX.setLayoutX(0.00);
            paneCollectX.setLayoutY(25.00);
            paneEarnX.setVisible(false);
        } else {
            paneCollectX.setVisible(false);
            paneEarnX.setVisible(true);
        }

        //Add combobox listeners
        // setComboListener(cmbCategory);
        setComboListener(cmbAttributes);
        setComboListener(cmbStockUOM);
        setComboListener(cmbSellingUOM);
        setComboListener(cmbRemotePrinter);
        setComboListener(cmbBuyTaxCategory);

        cmbBuyUOM.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            buyUOMValue.setText(String.valueOf(productDataLogic.getSuppliedUOMQty(cmbBuyUOM.getSelectedKey(), localGuid)));
            dirty.setValue(true);
        });

        cmbCategory.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            setPriceState();
            dirty.setValue(true);
        });

        //Add toggle switch listeners
        setToggleListener(tswtIsServiceItem);
        setToggleListener(tswtAlwaysAvailable);
        setToggleListener(tswtAuxiliary);
        setToggleListener(tswtCanHaveAuxiliary);
        setToggleListener(tswtIsScale);
        setToggleListener(tswtVariablePrice);
        setToggleListener(tswtRetireProduct);
        setToggleListener(tswtWarrantyReceipt);
        setToggleListener(tswtInCatalog);
        setToggleListener(tswtAgeWarning);
        setToggleListener(tswtIngredient);
        setToggleListener(tswtPrinter);
        setToggleListener(tswtScreen);

        tabStockLevels.disableProperty().bind(tswtManageStockLevel.selectedProperty().not());
        btnAddStockLevel.disableProperty().bind(tswtManageStockLevel.selectedProperty().not());

        tswtManageStockLevel.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            stockLevelsData.clear();
            dirty.set(true);
        });

        //Lock any numeric input fields to numeric only
        enableNumericOnly(txtCatalogOrder);
        // enableNumericWithDecimal(txtDiscount);
        enableNumericOnly(txtAge);
        enableNumericWithDecimal(txtCommission);
        enableNumericOnly(txtEarnValue);
        enableNumericOnly(txtBurnValue);
        enableNumericWithDecimal(txtLoyaltyMultiplier);
        enableNumericWithDecimalNoListener(txtPackCost);
        enableNumericWithDecimalNoListener(txtMinimum);
        enableNumericWithDecimalNoListener(txtMaximum);
        enableNumericWithDecimalNoListener(txtSellingQty);

        //Add textfield listeners
        setTextTrimListener(txtReference);
        setTextTrimListener(txtBarcode);
        setTextTrimListener(txtDescription);
        setTextListener(txtShortName);
        setTextListener(txtCatalogOrder);
        setTextListener(txtKitchenDescription);

        txtCatalogOrder.disableProperty().bind(tswtInCatalog.selectedProperty().not());
        lblCatalog.disableProperty().bind(tswtInCatalog.selectedProperty().not());
        discountSpinner.disableProperty().bind(tswtCanDiscount.selectedProperty().not());
        lblMax.disableProperty().bind(tswtCanDiscount.selectedProperty().not());
        lblPercent.disableProperty().bind(tswtCanDiscount.selectedProperty().not());
        tswtAgeWarning.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (newValue) {
                if (txtAge.equals("")) {
                    txtAge.setText("18");
                }
                txtAge.setDisable(false);
                lblAge.setDisable(false);
            } else {
                if (txtAge.equals("")) {
                    txtAge.setText("18");
                }
                txtAge.setDisable(true);
                lblAge.setDisable(true);
            }
            dirty.set(true);
        }
        );

        SpinnerValueFactory<Double> valueFactoryPickup = new SpinnerValueFactory.DoubleSpinnerValueFactory(0, 99, 10, 0.5);
        discountSpinner.setValueFactory(valueFactoryPickup);

        tswtCanDiscount.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (newValue) {
                discountSpinner.getEditor().setText(localeString("10"));
            } else {
                discountSpinner.getEditor().setText("");
            }
            dirty.set(true);
        });

        discountSpinner.valueProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue == null) {
                discountSpinner.getValueFactory().setValue(parseLocaleString("10.0"));
            }

            dirty.setValue(true);
        });

        //setup the listeners for changes in the price of the product
        createPriceListeners();

        //setup the pricing level listeners
        createTierListeners(txtTierQty1, txtTierPrice1, txtTierPriceInc1, txtTierDiscount1);
        createTierListeners(txtTierQty2, txtTierPrice2, txtTierPriceInc2, txtTierDiscount2);
        createTierListeners(txtTierQty3, txtTierPrice3, txtTierPriceInc3, txtTierDiscount3);
        createTierListeners(txtTierQty4, txtTierPrice4, txtTierPriceInc4, txtTierDiscount4);
        createTierListeners(txtTierQty5, txtTierPrice5, txtTierPriceInc5, txtTierDiscount5);

        //Set up the ToggleGroups for the radio buttons used by button tab
        //Line 1
        line1Font = new ToggleGroup();
        rbLine1S2.setToggleGroup(line1Font);
        rbLine1S1.setToggleGroup(line1Font);
        rbLine1N.setToggleGroup(line1Font);
        rbLine1L1.setToggleGroup(line1Font);
        rbLine1L2.setToggleGroup(line1Font);
        rbLine1N.setSelected(true);
        //line 2
        line2Font = new ToggleGroup();
        rbLine2S2.setToggleGroup(line2Font);
        rbLine2S1.setToggleGroup(line2Font);
        rbLine2N.setToggleGroup(line2Font);
        rbLine2L1.setToggleGroup(line2Font);
        rbLine2L2.setToggleGroup(line2Font);
        rbLine2N.setSelected(true);

        //Set up the spinner values
        SpinnerValueFactory.IntegerSpinnerValueFactory screenFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 0);
        spinRemoteScreen.setValueFactory(screenFactory);
        spinRemoteScreen.valueProperty().addListener((obs, oldValue, newValue) -> {
            dirty.setValue(true);
        });

        spinRemoteScreen.disableProperty().bind(tswtScreen.selectedProperty().not());
        cmbRemotePrinter.disableProperty().bind(tswtPrinter.selectedProperty().not());

        //Build & Populate the tables with the default data and signal that dirty is clean
        buildProductTable();
        buildBarcodeTable();
        buildSupplierTable();
        createSwingButton();
        updateButton();
        buildStockLevelsTable();

        populateProductTable();
        addDirtyListener();
        dirty.setValue(false);

    }

    private void setPriceState() {
        Boolean disable = false;
        if (cmbCategory.getSelectedKey() != null) {
            disable = cmbCategory.getSelectedKey().equalsIgnoreCase("giftcards");
        }
        txtSellPriceInc.setDisable(disable);
        txtSellPrice.setDisable(disable);
        txtBuyPrice.setDisable(disable);
        txtGrossMargin.setDisable(disable);
        txtGrossProfit.setDisable(disable);
        txtCommission.setDisable(disable);
        tswtCanDiscount.setDisable(disable);
        tswtIngredient.setDisable(disable);
        tswtVariablePrice.setDisable(disable);
        tswtAuxiliary.setDisable(disable);
        tswtIsServiceItem.setDisable(disable);
        tswtIsScale.setDisable(disable);
        tswtAlwaysAvailable.setDisable(disable);
        tswtManageStockLevel.setDisable(disable);
        tswtCanHaveAuxiliary.setDisable(disable);
        tswtWarrantyReceipt.setDisable(disable);
    }

    private Double calculateGrossProfit() {
        return ((txtSellPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(txtSellPrice.getText()))
                - ((txtBuyPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(txtBuyPrice.getText()));
    }

    public void actionClearPricing(ActionEvent evt) {
        switch (((Button) evt.getSource()).getId()) {
            case "btnClear1":
                resetPricingPanel(5);
                break;
            case "btnClear2":
                resetPricingPanel(4);
                break;
            case "btnClear3":
                resetPricingPanel(3);
                break;
            case "btnClear4":
                resetPricingPanel(2);
                break;
            case "btnClear5":
                resetPricingPanel(1);
                break;
        }
    }

    public void addBarcodeTableRow() {
        Boolean barcodeInUse = (txtAddBarcode.getText().equals(txtBarcode.getText()));
        ObservableList<BarcodeInfo> barcodeData = barcodeTable.getItems();
        for (BarcodeInfo b : barcodeData) {
            if (b.getBarcode().equals(txtAddBarcode.getText())) {
                barcodeInUse = true;
            }
        }
        if (txtAddBarcode.getText().isBlank()) {
            return;
        }

        try {
            if (productDataLogic.barcodeInUse(txtAddBarcode.getText())) {
                barcodeInUse = true;
            }
        } catch (BasicException ex) {
            Logger.getLogger(ProductController.class.getName()).log(Level.SEVERE, null, ex);
        }

        if (barcodeInUse) {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.barcodeFailedContext"), (Stage) apAnchor.getScene().getWindow(), true);
            cmbUnitsOfMeasure.getSelectionModel().selectFirst();
            txtSellingQty.setText(localeString(1.00));
            txtAddBarcode.setText("");
        } else {

            barcodeData.add(new BarcodeInfo(UUID.randomUUID().toString(), productInfo.getId(), txtAddBarcode.getText(),
                    parseLocaleString(txtSellingQty.getText()), cmbUnitsOfMeasure.getSelectedKey(),
                    productDataLogic.getUomFactor(cmbUnitsOfMeasure.getSelectedKey()), productDataLogic.getUOMDescription(cmbUnitsOfMeasure.getSelectedKey())));
            cmbUnitsOfMeasure.getSelectionModel().clearSelection();
            cmbUnitsOfMeasure.setSelectedItem("000-each");
            txtSellingQty.setText(localeString(1.00));
            txtAddBarcode.setText("");
            dirty.setValue(true);
        }
    }

    public void addProductTableRow(ProductInfo p) {
        productData.add(new ProductTableInfo(p.getId(), p.getReference(), p.getCode(), p.getName(), p.getAlias(),
                cmbCategory.getDescription(p.getCategory()), localeString(p.getPriceSell()), String.format(currentLocale, "%.3f", p.getPriceBuy()),
                localeString(p.getPriceSellInc()), p.isIngredient(), p.isCom()));
        lblSeletedTitle.setText(LocalResource.getString("lbl.productsTitle") + " :- " + mainTable.getItems().size() + " records");
    }

    public void addSupplierTableRow() {
        supplierData.add(new ProductSupplierInfo(UUID.randomUUID().toString(), productInfo.getId(), cmbSuppliers.getSelectedKey(), cmbSuppliers.getItem(),
                txtSupplierStockCode.getText(), cmbSupplierUOM.getSelectedKey(), productDataLogic.getUomFactor(cmbSupplierUOM.getSelectedKey()),
                productDataLogic.getUOMDescription(cmbSupplierUOM.getSelectedKey()), parseLocaleString(txtPackCost.getText()), taxDataLogic.getTaxRate(cmbTaxCategory.getSelectedKey())));
        cmbSuppliers.getSelectionModel().clearSelection();
        cmbSupplierUOM.setSelectedItem("000-each");
        txtSupplierStockCode.setText("");
        txtPackCost.setText(localeString(1.00));
        dirty.setValue(true);
    }

    public void addStockLevelRow() {
        if ((cmbLocations.getSelectedKey() == null) || (parseLocaleString(txtMinimum.getText()) == 0.00 && parseLocaleString(txtMaximum.getText()) == 0.00)) {
            return;
        }

        List<KeyedData> locations = new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from locations order by name"));
        stockLevelTable.getItems().forEach(l -> {
            locations.remove(new KeyedData(l.getLocationId(), l.getLocationName()));
        });

        stockLevelsData.add(new StockLevelInfo(UUID.randomUUID().toString(), cmbLocations.getSelectedKey(), cmbLocations.getItem(), selectedProduct.getId(),
                0.00, parseLocaleString(txtMinimum.getText()), parseLocaleString(txtMaximum.getText()), localGuid));

        locations.remove(new KeyedData(cmbLocations.getSelectedKey(), cmbLocations.getItem()));
        cmbLocations.setItemList(locations);
        cmbLocations.getSelectionModel().clearSelection();
        txtMinimum.setText(localeString(0.0));
        txtMaximum.setText(localeString(0.0));
        dirty.setValue(true);
    }

    private void buildBarcodeTable() {
        barcode.setCellValueFactory(new PropertyValueFactory<>("barcode"));
        sellQty.setCellValueFactory(new PropertyValueFactory<>("sellQty"));
        uomdescriptionBcTable.setCellValueFactory(new PropertyValueFactory<>("uomdescription"));

        barcodeTable.setItems(barcodeData);
        barcodeTable.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent t) {
                if (t.getButton() == MouseButton.SECONDARY) {
                    if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.removeBarcode"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
                        barcodeTable.getItems().removeAll(barcodeTable.getSelectionModel().getSelectedItems());
                        dirty.setValue(true);
                    }
                }
            }
        });
    }

    private String buildDisplayString() {
        //build the display string
        StringBuilder displayStr = new StringBuilder();

        if (!txtDisplayLine1.getText().trim().equals("")) {
            displayStr.append("<html>");

            if (rbLine1S1.isSelected()) {
                displayStr.append("<font size=-1>");
            } else if (rbLine1S2.isSelected()) {
                displayStr.append("<font size=-2>");
            } else if (rbLine1L1.isSelected()) {
                displayStr.append("<font size=+1>");
            } else if (rbLine1L2.isSelected()) {
                displayStr.append("<font size=+2>");
            }

            if (tswtItalicL1.isSelected()) {
                displayStr.append("<i>");
            }

            if (tswtBoldL1.isSelected()) {
                displayStr.append("<b>");
            }

            displayStr.append(txtDisplayLine1.getText());

            if (tswtBoldL1.isSelected()) {
                displayStr.append("</b>");
            }

            if (tswtItalicL1.isSelected()) {
                displayStr.append("</i>");
            }

            if (rbLine1S1.isSelected()) {
                displayStr.append("</font size=-1>");
            } else if (rbLine1S2.isSelected()) {
                displayStr.append("</font size=-2>");
            } else if (rbLine1L1.isSelected()) {
                displayStr.append("</font size=+1>");
            } else if (rbLine1L2.isSelected()) {
                displayStr.append("</font size=+2>");
            }
        }

        if (!txtDisplayLine2.getText().trim().equals("")) {
            displayStr.append("<br>");

            displayStr.append("<center>");

            if (rbLine2S1.isSelected()) {
                displayStr.append("<font size=-1>");
            } else if (rbLine2S2.isSelected()) {
                displayStr.append("<font size=-2>");
            } else if (rbLine2L1.isSelected()) {
                displayStr.append("<font size=+1>");
            } else if (rbLine2L2.isSelected()) {
                displayStr.append("<font size=+2>");
            }

            if (tswtItalicL2.isSelected()) {
                displayStr.append("<i>");
            }

            if (tswtBoldL2.isSelected()) {
                displayStr.append("<b>");
            }

            displayStr.append(txtDisplayLine2.getText());

            if (tswtBoldL2.isSelected()) {
                displayStr.append("</b>");
            }
            if (tswtItalicL2.isSelected()) {
                displayStr.append("</i>");
            }

            if (rbLine2S1.isSelected()) {
                displayStr.append("</font size=-1>");
            } else if (rbLine2S2.isSelected()) {
                displayStr.append("</font size=-2>");
            } else if (rbLine2L1.isSelected()) {
                displayStr.append("</font size=+1>");
            } else if (rbLine2L2.isSelected()) {
                displayStr.append("</font size=+2>");
            }

            displayStr.append("</center>");
        }

        return displayStr.toString();
    }

    private void buildProductTable() {
        reference.setCellValueFactory(new PropertyValueFactory<>("reference"));
        barcodeProdTable.setCellValueFactory(new PropertyValueFactory<>("barcode"));
        name.setCellValueFactory(new PropertyValueFactory<>("name"));
        category.setCellValueFactory(new PropertyValueFactory<>("category"));

        sellIncTax.setCellFactory((tableColumn) -> {
            return new TableCell<ProductTableInfo, String>() {
                @Override
                protected void updateItem(String text, boolean empty) {
                    if (!empty) {
                        setText(localeString(getTableView().getItems().get(indexProperty().getValue()).getSellPriceInc()));
                    } else {
                        setText("");
                    }
                }
            };
        });

        sellPrice.setCellFactory((tableColumn) -> {
            return new TableCell<ProductTableInfo, String>() {
                @Override
                protected void updateItem(String text, boolean empty) {
                    if (!empty) {
                        setText(localeString(getTableView().getItems().get(indexProperty().getValue()).getSellPrice()));
                    } else {
                        setText("");
                    }
                }
            };
        });

        buyPrice.setCellFactory((tableColumn) -> {
            return new TableCell<ProductTableInfo, String>() {
                @Override
                protected void updateItem(String text, boolean empty) {
                    if (!empty) {
                        setText(localeString(getTableView().getItems().get(indexProperty().getValue()).getBuyPrice()));
                    } else {
                        setText("");
                    }
                }
            };
        });

        isIngredient.setCellValueFactory(new PropertyValueFactory<>("ingredientImage"));
        isAuxiliary.setCellValueFactory(new PropertyValueFactory<>("auxiliariesImage"));

        mainTable.setItems(filteredList);
        mainTableListener();
    }

    private void buildSupplierTable() {
        supplierName.setCellValueFactory(new PropertyValueFactory<>("supplierName"));
        supplierCode.setCellValueFactory(new PropertyValueFactory<>("supplierCode"));
        uomfactor.setCellValueFactory(new PropertyValueFactory<>("uomfactor"));
        uomdescription.setCellValueFactory(new PropertyValueFactory<>("uomdescription"));
        packcost.setCellValueFactory(new PropertyValueFactory<>("cost"));

        supplierTable.setItems(supplierData);

        supplierTable.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent t) {
                if (t.getButton() == MouseButton.SECONDARY) {
                    if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.removeSupplier"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
                        supplierTable.getItems().removeAll(supplierTable.getSelectionModel().getSelectedItems());
                        dirty.setValue(true);
                    }
                }
            }
        });
    }

    private void buildStockLevelsTable() {
        location.setCellValueFactory(new PropertyValueFactory<>("locationName"));
        minimum.setCellValueFactory(new PropertyValueFactory<>("minimumLevel"));
        maximum.setCellValueFactory(new PropertyValueFactory<>("maximumLevel"));

        current.setCellFactory((tableColumn) -> {
            return new TableCell<StockLevelInfo, String>() {
                @Override
                protected void updateItem(String text, boolean empty) {
                    if (!empty) {
                        setText(localeString(getTableView().getItems().get(indexProperty().getValue()).getCurrent()));
                    } else {
                        setText("");
                    }
                }
            };
        });

        stockLevelTable.setItems(stockLevelsData);

        stockLevelTable.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent t) {
                if (t.getButton() == MouseButton.SECONDARY) {
                    if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.removeManagedLevels"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
                        stockLevelTable.getItems().removeAll(stockLevelTable.getSelectionModel().getSelectedItems());
                        dirty.setValue(true);
                    }
                }
            }
        });
    }

    private Double calculateGrossMargin() {
        Double sell = (txtSellPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(txtSellPrice.getText());
        Double buy = (txtBuyPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(txtBuyPrice.getText());
        return (sell == 0.00 || buy == 0.00) ? 0.00 : ((sell - buy) / sell) * 100;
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

    private Double calculateSellPriceFromMargin() {
        Double margin = (txtGrossMargin.getText().isEmpty()) ? 0.00 : parseLocaleString(txtGrossMargin.getText());
        return parseLocaleString(txtBuyPrice.getText()) / (1.0 - (margin / 100));
    }

    private Double calculateSellPriceInc() {
        Double sell = (txtSellPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(txtSellPrice.getText());
        return (cmbTaxCategory.getSelectedKey() == null) ? 0.00 : sell + (sell * taxDataLogic.getTaxRate(cmbTaxCategory.getSelectedKey()));
    }

    private String calculateUnitDiscount(Double discountedRetailInc) {
        return (discountedRetailInc == 0.00) ? "0.00" : String.valueOf((1 - (discountedRetailInc / parseLocaleString(txtSellPriceInc.getText()))) * 100);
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
        Double sell = (txtSellPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(txtSellPriceInc.getText());
        return sell - (sell * (discount / 100));
    }

    private void createPriceListeners() {
        txtSellPrice.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!APIcall) {
                if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                    txtSellPrice.setText(oldValue);
                } else {
                    APIcall = true;
                    if (!newValue.equals(".") && !newValue.equals(",")) {
                        txtSellPriceInc.setText(localeString(calculateSellPriceInc()));
                        txtGrossMargin.setText(localeString(calculateGrossMargin()));
                        txtGrossProfit.setText(localeString(calculateGrossProfit()));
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
                        txtGrossMargin.setText(localeString(calculateGrossMargin()));
                        txtGrossProfit.setText(localeString(calculateGrossProfit()));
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
                        txtGrossMargin.setText(localeString(calculateGrossMargin()));
                        txtGrossProfit.setText(localeString(calculateGrossProfit()));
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
                        (txtSellPriceInc.getText().equals(".") || txtSellPriceInc.getText().equals(",") || txtSellPriceInc.getText().isEmpty()) ? 0.00 : parseLocaleString(txtSellPriceInc.getText())));
            }
        });

        txtGrossMargin.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!APIcall) {
                if (!newValue.matches("^(?:\\d{0,6}(?:[\\.\\,]\\d{0,2})?)?$")) {
                    txtGrossMargin.setText(oldValue);
                } else {
                    APIcall = true;
                    if (!newValue.equals(".")) {
                        txtSellPrice.setText(localeString(calculateSellPriceFromMargin()));
                        txtSellPriceInc.setText(localeString(calculateSellPriceInc()));
                        txtGrossProfit.setText(localeString(calculateGrossProfit()));
                        calculatePricingTiers();
                    }
                    APIcall = false;
                }
            }
            dirty.setValue(true);
        });

        txtGrossMargin.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                txtGrossMargin.setText(localeString(
                        (txtGrossMargin.getText().equals(".") || txtGrossMargin.getText().equals(",") || txtGrossMargin.getText().isEmpty()) ? 0.00 : parseLocaleString(txtGrossMargin.getText())));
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
                        unitDiscount.setText(localeString(calculateUnitDiscount(parseLocaleString(unitPriceInc.getText()))));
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
                        unitDiscount.setText(localeString(calculateUnitDiscount(parseLocaleString(unitPriceInc.getText()))));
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
                        unitPriceInc.setText(localeString(calculateUnitPriceFromDiscount(unitDiscount)));
                        unitPrice.setText(localeString(calculateUnitPrice(unitPriceInc)));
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

    private void createSwingButton() {
        String displayStr;
        try {
            displayStr = selectedProduct.getDisplay();
        } catch (Exception e) {
            displayStr = "";
        }

        tswtButtonImage.setSelected(false);
        showImage = false;
        tswtButtonImage.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            showImage = newValue;
            updateButton();
        });

        //add the button page listeners
        setButtonToggleListener(tswtItalicL1);
        setButtonToggleListener(tswtItalicL2);
        setButtonToggleListener(tswtBoldL1);
        setButtonToggleListener(tswtBoldL2);
        setToggleGroupListener(line1Font);
        setToggleGroupListener(line2Font);
        setButtonTextListener(txtDisplayLine1);
        setButtonTextListener(txtDisplayLine2);

        if (displayStr != null) {
            populateScreenButton(displayStr);
        }
    }

    public void loadComboValues() {
        cmbCategory.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from categories order by name")));
        cmbUnitsOfMeasure.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, uomdescription from uom order by uomdescription")));
        cmbAttributes.setItemListWithNull(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from attributeset order by name")));
        cmbTaxCategory.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from taxcategories order by name")));
        cmbBuyTaxCategory.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from taxcategories order by name")));
        cmbStockUOM.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, uomdescription from uom where uomfactor = 1.00 order by uomdescription")));
        cmbSellingUOM.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, uomdescription from uom where uomfactor = 1.00 order by uomdescription")));
        cmbBuyUOM.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, uomdescription from uom order by uomdescription")));
        cmbSupplierUOM.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, uomdescription from uom order by uomdescription")));
        cmbSuppliers.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, suppliername from suppliers where accountactive = true order by suppliername")));

        List<KeyedData> printers = new ArrayList<>();
        printers.add(new KeyedData("printer1", LocalResource.getString("lbl.printer1")));
        printers.add(new KeyedData("printer2", LocalResource.getString("lbl.printer2")));
        printers.add(new KeyedData("printer3", LocalResource.getString("lbl.printer3")));
        printers.add(new KeyedData("printer4", LocalResource.getString("lbl.printer4")));
        printers.add(new KeyedData("printer5", LocalResource.getString("lbl.printer5")));
        printers.add(new KeyedData("printer6", LocalResource.getString("lbl.printer6")));
        printers.add(new KeyedData("printer7", LocalResource.getString("lbl.printer7")));
        printers.add(new KeyedData("printer8", LocalResource.getString("lbl.printer8")));
        printers.add(new KeyedData("printer9", LocalResource.getString("lbl.printer9")));
        printers.add(new KeyedData("printer10", LocalResource.getString("lbl.printer10")));

        cmbRemotePrinter.setItemListWithNull(printers);
    }

    private String mapString(StringBuilder passedSB) {
        displayMap.put("<font size=-2>", passedSB.indexOf("<font size=-2>"));
        displayMap.put("</font size=-2>", passedSB.indexOf("</font size=-2>", passedSB.indexOf("<font size=-2>") + 14));
        if (passedSB.indexOf("<font size=-2>") >= 0) {
            passedSB.replace(passedSB.indexOf("<font size=-2>"), passedSB.indexOf("<font size=-2>") + 14, "");
        }
        if (passedSB.indexOf("</font size=-2>") >= 0) {
            passedSB.replace(passedSB.indexOf("</font size=-2>"), passedSB.indexOf("</font size=-2>") + 15, "");
        }

        displayMap.put("<font size=-1>", passedSB.indexOf("<font size=-1>"));
        displayMap.put("</font size=-1>", passedSB.indexOf("</font size=-1>", passedSB.indexOf("<font size=-1>") + 14));
        if (passedSB.indexOf("<font size=-1>") >= 0) {
            passedSB.replace(passedSB.indexOf("<font size=-1>"), passedSB.indexOf("<font size=-1>") + 14, "");
        }
        if (passedSB.indexOf("</font size=-1>") >= 0) {
            passedSB.replace(passedSB.indexOf("</font size=-1>"), passedSB.indexOf("</font size=-1>") + 15, "");
        }

        displayMap.put("<font size=+1>", passedSB.indexOf("<font size=+1>"));
        displayMap.put("</font size=+1>", passedSB.indexOf("</font size=+1>", passedSB.indexOf("<font size=+1>") + 14));
        if (passedSB.indexOf("<font size=+1>") >= 0) {
            passedSB.replace(passedSB.indexOf("<font size=+1>"), passedSB.indexOf("<font size=+1>") + 14, "");
        }
        if (passedSB.indexOf("</font size=+1>") >= 0) {
            passedSB.replace(passedSB.indexOf("</font size=+1>"), passedSB.indexOf("</font size=+1>") + 15, "");
        }

        displayMap.put("<font size=+2>", passedSB.indexOf("<font size=+2>"));
        displayMap.put("</font size=+2>", passedSB.indexOf("</font size=+2>", passedSB.indexOf("<font size=+2>") + 14));
        if (passedSB.indexOf("<font size=+2>") >= 0) {
            passedSB.replace(passedSB.indexOf("<font size=+2>"), passedSB.indexOf("<font size=+2>") + 14, "");
        }
        if (passedSB.indexOf("</font size=+2>") >= 0) {
            passedSB.replace(passedSB.indexOf("</font size=+2>"), passedSB.indexOf("</font size=+2>") + 15, "");
        }

        displayMap.put("<i>", passedSB.indexOf("<i>", passedSB.indexOf("<i>")));
        displayMap.put("</i>", passedSB.indexOf("</i>", passedSB.indexOf("<1>") + 3));
        if (passedSB.indexOf("<i>") >= 0) {
            passedSB.replace(passedSB.indexOf("<i>"), passedSB.indexOf("<i>") + 3, "");
        }
        if (passedSB.indexOf("</i>") >= 0) {
            passedSB.replace(passedSB.indexOf("</i>"), passedSB.indexOf("</i>") + 4, "");
        }

        displayMap.put("<b>", passedSB.indexOf("<b>", passedSB.indexOf("<b>")));
        displayMap.put("</b>", passedSB.indexOf("</b>", passedSB.indexOf("<b>") + 3));
        if (passedSB.indexOf("<b>") >= 0) {
            passedSB.replace(passedSB.indexOf("<b>"), passedSB.indexOf("<b>") + 3, "");
        }
        if (passedSB.indexOf("</b>") >= 0) {
            passedSB.replace(passedSB.indexOf("</b>"), passedSB.indexOf("</b>") + 4, "");
        }

        displayMap.put("<center>", passedSB.indexOf("<center>", passedSB.indexOf("<center>")));
        displayMap.put("</center>", passedSB.indexOf("</center>", passedSB.indexOf("<center>") + 8));
        if (passedSB.indexOf("<center>") >= 0) {
            passedSB.replace(passedSB.indexOf("<center>"), passedSB.indexOf("<center>") + 8, "");
        }
        if (passedSB.indexOf("</center>") >= 0) {
            passedSB.replace(passedSB.indexOf("</center>"), passedSB.indexOf("</center>") + 9, "");
        }

        return passedSB.toString();
    }

    private void populateBarcodesTable() {
        barcodeTable.getItems().clear();
        if (barcodes == null) {
            return;
        }
        barcodes.forEach((b) -> {
            barcodeData.add(new BarcodeInfo(b.getId(), b.getProductid(), b.getBarcode(), b.getSellQty(), b.getUomid(),
                    b.getUomfactor(), b.getUomdescription()));
        });
    }

    private void populatePricing() {
        APIcall = true;
        resetPricingPanel(5);
        if (prices != null) {
            APIcall = true;
            txtTierQty1.setText(String.valueOf(prices.get(0).getTierQty()));
            txtTierPrice1.setText(localeString(prices.get(0).getTierPrice()));
            txtTierPriceInc1.setText(localeString(prices.get(0).getTierPriceInc()));
            txtTierDiscount1.setText(localeString(calculateUnitDiscount(parseLocaleString(txtTierPriceInc1.getText()))));

            txtTierQty2.setText(String.valueOf(prices.get(1).getTierQty()));
            txtTierPrice2.setText(localeString(prices.get(1).getTierPrice()));
            txtTierPriceInc2.setText(localeString(prices.get(1).getTierPriceInc()));
            txtTierDiscount2.setText(localeString(calculateUnitDiscount(parseLocaleString(txtTierPriceInc2.getText()))));

            txtTierQty3.setText(String.valueOf(prices.get(2).getTierQty()));
            txtTierPrice3.setText(localeString(prices.get(2).getTierPrice()));
            txtTierPriceInc3.setText(localeString(prices.get(2).getTierPriceInc()));
            txtTierDiscount3.setText(localeString(calculateUnitDiscount(parseLocaleString(txtTierPriceInc3.getText()))));

            txtTierQty4.setText(String.valueOf(prices.get(3).getTierQty()));
            txtTierPrice4.setText(localeString(prices.get(3).getTierPrice()));
            txtTierPriceInc4.setText(localeString(prices.get(3).getTierPriceInc()));
            txtTierDiscount4.setText(localeString(calculateUnitDiscount(parseLocaleString(txtTierPriceInc4.getText()))));

            txtTierQty5.setText(String.valueOf(prices.get(4).getTierQty()));
            txtTierPrice5.setText(localeString(prices.get(4).getTierPrice()));
            txtTierPriceInc5.setText(localeString(prices.get(4).getTierPriceInc()));
            txtTierDiscount5.setText(localeString(calculateUnitDiscount(parseLocaleString(txtTierPriceInc5.getText()))));
            dirty.setValue(false);
            APIcall = false;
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
        txtReference.setDisable(selectedProduct.isSystemObject());
        txtBarcode.setText(selectedProduct.getCode());
        txtDescription.setText(selectedProduct.getName());
        txtShortName.setText(selectedProduct.getAlias());
        cmbCategory.setSelectedItem(selectedProduct.getCategory());
        cmbCategory.setDisable(selectedProduct.isSystemObject());
        cmbTaxCategory.setSelectedItem(selectedProduct.getTaxcat());

        if (selectedProduct.getBuytax() == null) {
            cmbBuyTaxCategory.setSelectedItem(DatabaseLogic.getInstance().getString("select id from taxcategories where systemobject = true limit 1"));
        } else {
            cmbBuyTaxCategory.setSelectedItem(selectedProduct.getBuytax());
        }
        cmbBuyTaxCategory.setDisable(selectedProduct.isSystemObject());

        txtKitchenDescription.setText(selectedProduct.getKitchenDescription());

        cmbAttributes.setSelectedItem(selectedProduct.getAttributeset_id());
        tswtMandatoryAttributes.setSelected(selectedProduct.isVerpatrib());
        txtSellPrice.setText(localeString(selectedProduct.getPriceSell()));
        txtBuyPrice.setText(localeString(selectedProduct.getPriceBuy()));
        txtSellPriceInc.setText(localeString(selectedProduct.getPriceSellInc()));
        txtGrossMargin.setText(localeString(calculateGrossMargin()));
        txtGrossProfit.setText(localeString(calculateGrossProfit()));
        txtCommission.setText(localeString(selectedProduct.getCommission()));
        imageEd.setImage(selectedProduct.getImage());

        txtEarnValue.setText(String.valueOf(selectedProduct.getEarnValue()));
        txtBurnValue.setText(String.valueOf(selectedProduct.getBurnValue()));
        txtLoyaltyMultiplier.setText(localeString(selectedProduct.getLoyaltyMultiplier()));

        tswtInCatalog.setSelected(selectedProduct.isCatalog());
        txtCatalogOrder.setText(String.valueOf(selectedProduct.getCatorder()));

        tswtWarrantyReceipt.setSelected(selectedProduct.getWarranty());
        tswtVariablePrice.setSelected(selectedProduct.isVprice());
        tswtAuxiliary.setSelected(selectedProduct.isCom());
        tswtCanHaveAuxiliary.setSelected(selectedProduct.getAuxiliaryPermitted());

        tswtIsServiceItem.setSelected(selectedProduct.isService());
        tswtIsScale.setSelected(selectedProduct.isScale());
        tswtAlwaysAvailable.setSelected(selectedProduct.isAlwaysAvailable());
        tswtCanDiscount.setSelected(selectedProduct.canDiscount());
        //txtDiscount.setText((selectedProduct.canDiscount()) ? localeString(selectedProduct.getDiscount()) : "");

        discountSpinner.getEditor().setText((selectedProduct.canDiscount()) ? String.valueOf(selectedProduct.getDiscount()) : "");

        tswtManageStockLevel.setSelected(selectedProduct.manageStock());
        tswtAgeWarning.setSelected(selectedProduct.isAgeRestricted());
        if (selectedProduct.isAgeRestricted()) {
            txtAge.setDisable(false);
            lblAge.setDisable(false);
            txtAge.setText(String.valueOf(selectedProduct.getRestrictionAge()));
            tswtIngredient.setSelected(true);
        } else {
            txtAge.setText("18");
            txtAge.setDisable(true);
            lblAge.setDisable(true);
        }

        tswtIngredient.setSelected(selectedProduct.isIngredient());

        //Remote Options tab
        tswtPrinter.setSelected(selectedProduct.isKitchen());
        tswtScreen.setSelected(selectedProduct.getRemoteDisplay());//
        spinRemoteScreen.getValueFactory().setValue(selectedProduct.getDisplayid());
        cmbRemotePrinter.setSelectedItem(selectedProduct.getRemotePrinter());

        //Screen button & Properties
        populateScreenButton(selectedProduct.getDisplay());
        txtProperties.setText(Formats.BYTEA.formatValue(selectedProduct.getAttributes()));

        TierPricing tiers = new TierPricing();
        prices = new ArrayList<>();
        prices = tiers.getPricing(selectedProduct.getId(), selectedProduct.getSiteGuid());

        systemobject = (selectedProduct.isSystemObject());

        cmbBuyUOM.setSelectedItem(selectedProduct.getBuyUnit());
        cmbSellingUOM.setSelectedItem(selectedProduct.getSellUnit());
        cmbStockUOM.setSelectedItem(selectedProduct.getstockUnit());

        cmbBuyUOM.setDisable(systemobject);
        cmbStockUOM.setDisable(systemobject);
        cmbSellingUOM.setDisable(systemobject);

        cmbUnitsOfMeasure.setDisable(systemobject);
        cmbSupplierUOM.setDisable(systemobject);

        txtAddBarcode.setDisable(systemobject);
        txtSellingQty.setDisable(systemobject);
        btnAddPLU.setDisable(systemobject);
        cmbSuppliers.setDisable(systemobject);

        cmbSuppliers.getSelectionModel().clearSelection();
        cmbSupplierUOM.setSelectedItem("000-each");
        txtSupplierStockCode.setText("");
        txtPackCost.setText(localeString("1.00"));
        txtSupplierStockCode.setDisable(systemobject);

        cmbLocations.getSelectionModel().clearSelection();
        txtMinimum.setText(localeString(0.0));
        txtMaximum.setText(localeString(0.0));

        txtAddBarcode.setText("");
        txtSellingQty.setText(localeString("1.00"));
        cmbUnitsOfMeasure.getSelectionModel().clearSelection();

        btnAddSupplier.setDisable(systemobject);

        tswtRetireProduct.setDisable(systemobject);
        tswtRetireProduct.setSelected(false);

        //Reset the pricing tiers
        txtTierQty1.setDisable(systemobject);
        txtTierQty2.setDisable(systemobject);
        txtTierQty3.setDisable(systemobject);
        txtTierQty4.setDisable(systemobject);
        txtTierQty5.setDisable(systemobject);

        txtTierPriceInc1.disableProperty().bind(txtTierQty1.disabledProperty());
        txtTierPriceInc2.disableProperty().bind(txtTierQty2.disabledProperty());
        txtTierPriceInc3.disableProperty().bind(txtTierQty3.disabledProperty());
        txtTierPriceInc4.disableProperty().bind(txtTierQty4.disabledProperty());
        txtTierPriceInc5.disableProperty().bind(txtTierQty5.disabledProperty());

        txtTierPrice1.disableProperty().bind(txtTierQty1.disabledProperty());
        txtTierPrice2.disableProperty().bind(txtTierQty2.disabledProperty());
        txtTierPrice3.disableProperty().bind(txtTierQty3.disabledProperty());
        txtTierPrice4.disableProperty().bind(txtTierQty4.disabledProperty());
        txtTierPrice5.disableProperty().bind(txtTierQty5.disabledProperty());

        txtTierDiscount1.disableProperty().bind(txtTierQty1.disabledProperty());
        txtTierDiscount2.disableProperty().bind(txtTierQty2.disabledProperty());
        txtTierDiscount3.disableProperty().bind(txtTierQty3.disabledProperty());
        txtTierDiscount4.disableProperty().bind(txtTierQty4.disabledProperty());
        txtTierDiscount5.disableProperty().bind(txtTierQty5.disabledProperty());

        btnClear1.disableProperty().bind(txtTierQty1.disabledProperty());
        btnClear2.disableProperty().bind(txtTierQty2.disabledProperty());
        btnClear3.disableProperty().bind(txtTierQty3.disabledProperty());
        btnClear4.disableProperty().bind(txtTierQty4.disabledProperty());
        btnClear5.disableProperty().bind(txtTierQty5.disabledProperty());

        productSuppliers = productDataLogic.getProductSuppliers(selectedProduct.getId());
        barcodes = productDataLogic.getProductBarcodes(selectedProduct.getId());

        populatePricing();
        populateBarcodesTable();
        populateSuppliersTable();
        populateStockLevelsTable();

        updateButton();

        tswtVariablePrice.setDisable(productInfo.getId().contains("giftcard") || productInfo.getId().contains("loyalty"));

        APIcall = false;
        dirty.setValue(false);
        actionButtons.enableAfterNewRecord(mainTable);
    }

    public void populateProductTable() {
        productData = FXCollections.observableArrayList(new ArrayList(productDataLogic.getProductsForTableView(localGuid)));
        filteredList = new FilteredList<>(productData, t -> true);
        updateTable(0);
        nextRow();
    }

    private void populateScreenButton(String display) {

        //lblButton.setPrefSize(0, 0);
        lblButton.setPrefSize(SystemProperty.PRODUCTBUTTONWIDTH, SystemProperty.PRODUCTBUTTONHEIGHT);
        lblButton.setMaxSize(SystemProperty.PRODUCTBUTTONWIDTH, SystemProperty.PRODUCTBUTTONHEIGHT);
        lblButton.setMinSize(SystemProperty.PRODUCTBUTTONWIDTH, SystemProperty.PRODUCTBUTTONHEIGHT);

        //set up all the default tags
        rbLine1N.setSelected(true);
        rbLine2N.setSelected(true);
        tswtItalicL1.setSelected(false);
        tswtItalicL2.setSelected(false);
        tswtBoldL1.setSelected(false);
        tswtBoldL2.setSelected(false);
        txtDisplayLine1.setText("");
        txtDisplayLine2.setText("");

        if (display == null) {
            return;
        }
        //create the stringBuilder object required
        StringBuilder tmpSB = new StringBuilder(display);
        StringBuilder tmpLine1 = new StringBuilder();
        StringBuilder tmpLine2 = new StringBuilder();
        displayMap = new LinkedHashMap<>();

        //Check if the string starts with <html>, if not then treat as a standard string
        if (tmpSB.indexOf("<html>") == -1) {
            txtDisplayLine1.setText(display);
            return;
        }

        //Remove the <html> tag from the string
        tmpSB.delete(tmpSB.indexOf("<html>"), tmpSB.indexOf("<html>") + 6);

        //Check if the string is multi line looking for <br>
        //we have a sungle line string
        if (tmpSB.indexOf("<br>") == -1) {
            //Decode the line
            txtDisplayLine1.setText(mapString(tmpSB).trim());
            //set the tag parameters
            Iterator it = displayMap.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry pair = (Map.Entry) it.next();
                if (pair.getKey().toString().equals("<font size=-2>") && (Integer) pair.getValue() >= 0) {
                    rbLine1S2.setSelected(true);
                }
                if (pair.getKey().toString().equals("<font size=-1>") && (Integer) pair.getValue() >= 0) {
                    rbLine1S1.setSelected(true);
                }
                if (pair.getKey().toString().equals("<font size=+1>") && (Integer) pair.getValue() >= 0) {
                    rbLine1L1.setSelected(true);
                }
                if (pair.getKey().toString().equals("<font size=+2>") && (Integer) pair.getValue() >= 0) {
                    rbLine1L2.setSelected(true);
                }
                if (pair.getKey().toString().equals("<i>") && (Integer) pair.getValue() >= 0) {
                    tswtItalicL1.setSelected(true);
                }
                if (pair.getKey().toString().equals("<b>") && (Integer) pair.getValue() >= 0) {
                    tswtBoldL1.setSelected(true);
                }
                it.remove();
            }
            return;
        }

        //We are now at 2 lines of text for the button
        //Get and process line 1 of the code
        tmpLine1.append(tmpSB, 0, tmpSB.indexOf("<br>"));
        txtDisplayLine1.setText(mapString(tmpLine1).trim());
        Iterator it = displayMap.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry pair = (Map.Entry) it.next();
            if (pair.getKey().toString().equals("<font size=-2>") && (Integer) pair.getValue() != -1) {
                rbLine1S2.setSelected(true);
                rbLine2S2.setSelected(true);
            }
            if (pair.getKey().toString().equals("<font size=-1>") && (Integer) pair.getValue() != -1) {
                rbLine1S1.setSelected(true);
                rbLine2S1.setSelected(true);
            }
            if (pair.getKey().toString().equals("<font size=+1>") && (Integer) pair.getValue() != -1) {
                rbLine1L1.setSelected(true);
                rbLine2L1.setSelected(true);
            }
            if (pair.getKey().toString().equals("<font size=+2>") && (Integer) pair.getValue() != -1) {
                rbLine1L2.setSelected(true);
                rbLine2L2.setSelected(true);
            }
            if (pair.getKey().toString().equals("</font size=-2>") && (Integer) pair.getValue() != -1) {
                rbLine1S2.setSelected(true);
                rbLine2N.setSelected(true);
            }
            if (pair.getKey().toString().equals("</font size=-1>") && (Integer) pair.getValue() != -1) {
                rbLine1S1.setSelected(true);
                rbLine2N.setSelected(true);
            }
            if (pair.getKey().toString().equals("</font size=+1>") && (Integer) pair.getValue() != -1) {
                rbLine1L1.setSelected(true);
                rbLine2N.setSelected(true);
            }
            if (pair.getKey().toString().equals("</font size=+2>") && (Integer) pair.getValue() != -1) {
                rbLine1L2.setSelected(true);
                rbLine2N.setSelected(true);
            }
            if (pair.getKey().toString().equals("<i>") && (Integer) pair.getValue() != -1) {
                tswtItalicL1.setSelected(true);
                tswtItalicL2.setSelected(true);
            }
            if (pair.getKey().toString().equals("</i>") && (Integer) pair.getValue() != -1) {
                tswtItalicL2.setSelected(false);
            }
            if (pair.getKey().toString().equals("<b>") && (Integer) pair.getValue() != -1) {
                tswtBoldL1.setSelected(true);
                tswtBoldL2.setSelected(true);
            }
            if (pair.getKey().toString().equals("</b>") && (Integer) pair.getValue() != -1) {
                tswtBoldL2.setSelected(false);
            }
            it.remove();
        }

        tmpLine2.append(tmpSB, tmpSB.indexOf("<br>") + 4, tmpSB.length());
        txtDisplayLine2.setText(mapString(tmpLine2).trim());
        it = displayMap.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry pair = (Map.Entry) it.next();
            if (pair.getKey().toString().equals("<font size=-2>") && (Integer) pair.getValue() >= 0) {
                rbLine2S2.setSelected(true);
            }
            if (pair.getKey().toString().equals("<font size=-1>") && (Integer) pair.getValue() >= 0) {
                rbLine2S1.setSelected(true);
            }
            if (pair.getKey().toString().equals("<font size=+1>") && (Integer) pair.getValue() >= 0) {
                rbLine2L1.setSelected(true);
            }
            if (pair.getKey().toString().equals("<font size=+2>") && (Integer) pair.getValue() >= 0) {
                rbLine2L2.setSelected(true);
            }
            if (pair.getKey().toString().equals("<i>") && (Integer) pair.getValue() >= 0) {
                tswtItalicL2.setSelected(true);
            }
            if (pair.getKey().toString().equals("<b>") && (Integer) pair.getValue() >= 0) {
                tswtBoldL2.setSelected(true);
            }

            it.remove();
        }
    }

    private void populateSuppliersTable() {
        supplierTable.getItems().clear();
        if (productSuppliers == null) {
            return;
        }
        productSuppliers.forEach((supplier) -> {
            supplierData.add(new ProductSupplierInfo(supplier.getId(), supplier.getProductId(), supplier.getSupplierId(), supplier.getSupplierName(),
                    supplier.getSupplierCode(), supplier.getUomId(), supplier.getUomFactor(), supplier.getUomDescription(), supplier.getPackCost(), supplier.getTaxRate()));
        });
    }

    private void populateStockLevelsTable() {
        stockLevelTable.getItems().clear();
        stocking = productDataLogic.getProductLevelsList(selectedProduct.getId(), localGuid);

        List<KeyedData> locations = new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from locations order by name"));
        stocking.forEach((level) -> {
            stockLevelsData.add(new StockLevelInfo(level.getId(), level.getLocationId(), level.getLocationName(), level.getProduct(), level.getCurrent(), level.getMinimum(),
                    level.getMaximum(), level.getSiteguid()));
            locations.remove(new KeyedData(level.getLocationId(), level.getLocationName()));
        });
        cmbLocations.setItemList(locations);
    }

    private void resetPricingPanel(int count) {
        APIcall = true;
        if (count >= 1) {
            txtTierQty5.setText("0");
            txtTierDiscount5.setText(localeString(0.00));
            txtTierPrice5.setText(localeString(0.00));
            txtTierPriceInc5.setText(localeString(0.00));
        }
        if (count >= 2) {
            txtTierQty4.setText("0");
            txtTierDiscount4.setText(localeString(0.00));
            txtTierPrice4.setText(localeString(0.00));
            txtTierPriceInc4.setText(localeString(0.00));;
        }
        if (count >= 3) {
            txtTierQty3.setText("0");
            txtTierDiscount3.setText(localeString(0.00));
            txtTierPrice3.setText(localeString(0.00));
            txtTierPriceInc3.setText(localeString(0.00));
        }
        if (count >= 4) {
            txtTierQty2.setText("0");
            txtTierDiscount2.setText(localeString(0.00));
            txtTierPrice2.setText(localeString(0.00));
            txtTierPriceInc2.setText(localeString(0.00));
        }
        if (count >= 5) {
            txtTierQty1.setText("0");
            txtTierDiscount1.setText(localeString(0.00));
            txtTierPrice1.setText(localeString(0.00));
            txtTierPriceInc1.setText(localeString(0.00));
        }
        APIcall = false;
    }

    private BufferedImage resizeImage(BufferedImage img, int m_maxsizewith, int m_maxsizeheight) {
        int myheight = img.getHeight();
        int mywidth = img.getWidth();

        if (myheight > m_maxsizeheight) {
            mywidth = (int) (mywidth * m_maxsizeheight / myheight);
            myheight = m_maxsizeheight;
        }
        if (mywidth > m_maxsizewith) {
            myheight = (int) (myheight * m_maxsizewith / mywidth);
            mywidth = m_maxsizewith;
        }

        BufferedImage thumb = new BufferedImage(mywidth, myheight, BufferedImage.TYPE_4BYTE_ABGR);

        double scalex = (double) mywidth / (double) img.getWidth(null);
        double scaley = (double) myheight / (double) img.getHeight(null);

        Graphics2D g2d = thumb.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        g2d.fillRect(0, 0, mywidth, myheight);
        if (scalex < scaley) {
            g2d.drawImage(img, 0, (int) ((myheight - img.getHeight(null) * scalex) / 2.0), mywidth, (int) (img.getHeight(null) * scalex), null);
        } else {
            g2d.drawImage(img, (int) ((mywidth - img.getWidth(null) * scaley) / 2.0), 0, (int) (img.getWidth(null) * scaley), myheight, null);
        }
        g2d.dispose();
        return thumb;
    }

    private void setButtonTextListener(TextField txtField) {
        txtField.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            updateButton();
            dirty.set(true);
        });
    }

    private void setButtonToggleListener(ToggleSwitch toggle) {
        toggle.selectedProperty().addListener(new ChangeListener<Boolean>() {
            @Override
            public void changed(ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) {
                updateButton();
                dirty.set(true);
            }
        });
    }

    private void setToggleGroupListener(ToggleGroup toggleGroup) {
        toggleGroup.selectedToggleProperty().addListener((ObservableValue<? extends Toggle> ov, Toggle old_toggle, Toggle new_toggle) -> {
            if (toggleGroup.getSelectedToggle() != null) {
                updateButton();
                dirty.set(true);
            }
        });
    }

    private void updateButton() {
        String displayStr = buildDisplayString();

        BufferedImage img = null;
        if (showImage) {
            if (imageEd.getImage() == null) {
                img = IconFactory.getBufferedImage("no-picture80.png");
            } else {
                img = imageEd.getImage();
            }
        } else {
            img = IconFactory.getBufferedImage("package.png");
        }

        Text line1 = new Text(txtDisplayLine1.getText());
        StackPane pane = new StackPane();

        SwingNode swingNode = new SwingNode();
        pane.getChildren().clear();
        pane.getChildren().add(swingNode);

        ThumbNailBuilder tnbbutton;
        tnbbutton = new ThumbNailBuilder(SystemProperty.PRODUCTBUTTONWIDTH, SystemProperty.PRODUCTBUTTONHEIGHT, img);
        JButton btn = new JButton(new ImageIcon(tnbbutton.getThumbNailText(img, displayStr)));

        btn.setPreferredSize(new Dimension(SystemProperty.PRODUCTBUTTONWIDTH, SystemProperty.PRODUCTBUTTONHEIGHT));
        btn.setMaximumSize(new Dimension(SystemProperty.PRODUCTBUTTONWIDTH, SystemProperty.PRODUCTBUTTONHEIGHT));
        btn.setMinimumSize(new Dimension(SystemProperty.PRODUCTBUTTONWIDTH, SystemProperty.PRODUCTBUTTONHEIGHT));

        swingNode.setContent(btn);

        pane.setMaxSize(SystemProperty.PRODUCTBUTTONWIDTH, SystemProperty.PRODUCTBUTTONHEIGHT);
        btnFlow.getChildren().clear();
        btnFlow.getChildren().add(pane);
    }

    @Override
    public void addTableRow(Object o) {
        ProductInfo p = (ProductInfo) o;
        productData.add(new ProductTableInfo(p.getId(), p.getReference(), p.getCode(), p.getName(), p.getAlias(),
                cmbCategory.getDescription(p.getCategory()), localeString(p.getPriceSell()), String.format(currentLocale, "%.3f", p.getPriceBuy()),
                localeString(p.getPriceSellInc()), p.isIngredient(), p.isCom()));
        lblSeletedTitle.setText(LocalResource.getString("lbl.productsTitle") + " :- " + mainTable.getItems().size() + " records");
        lblPanelName.setText(p.getName());
        filteredList = new FilteredList<>(productData, t -> true);

        updateTable(0);
    }

    @Override
    public void deleteRecord() {
        ProductTableInfo product = (ProductTableInfo) mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
        selectedProduct = productDataLogic.getProductInfo(product.getId());

        if (selectedProduct.isSystemObject()) {
            Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.deleteFailedContextSystem"),
                    (Stage) apAnchor.getScene().getWindow(), selectedProduct.getName(), true);
        } else {
            if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionDelete"),
                    (Stage) apAnchor.getScene().getWindow(), selectedProduct.getName(), true) == 0) {
                try {
                    productDataLogic.removeStockCurrentIfNoStock(selectedProduct.getId(), selectedProduct.getSiteGuid());
                    productDataLogic.removeProduct(selectedProduct.getId(), selectedProduct.getSiteGuid());
                    productDataLogic.removeProductBarcodes(selectedProduct.getId(), selectedProduct.getSiteGuid());
                    productDataLogic.removeProductSuppliers(selectedProduct.getId(), selectedProduct.getSiteGuid());
                    productDataLogic.removeTierPricing(selectedProduct.getId(), selectedProduct.getSiteGuid());
                    resetFields();
                    populateProductTable();
                } catch (BasicException e) {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.deleteFailedContext"), (Stage) apAnchor.getScene().getWindow(), true);
                }
            }
        }
    }

    @Override
    public void mainTableListener() {
        mainTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                mainTable.requestFocus();
                mainTable.getFocusModel().focus(mainTable.getSelectionModel().getSelectedIndex());
                populateProductFields();
                selectedRow = mainTable.getSelectionModel().getSelectedIndex();
            } else {
                lblPanelName.setText("");
            }
        });
    }

    @Override
    public void newRecord() {
        resetFields();
        lblPanelName.setText(LocalResource.getString("lbl.newProduct"));
        selectedProduct = new ProductInfo();
        tpDataPane.getSelectionModel().selectFirst();
        actionButtons.disableForNewRecord(mainTable);
        updateButton();
        dirty.setValue(true);
    }

    @Override
    public void nextRow() {
        mainTable.getSelectionModel().selectBelowCell();

    }

    @Override
    public void previousRow() {
        mainTable.getSelectionModel().selectAboveCell();
    }

    @Override
    public void refreshRecords() {
        productData = FXCollections.observableArrayList(new ArrayList(productDataLogic.getProductsForTableView(localGuid)));
        filteredList = new FilteredList<>(productData, t -> true);
        mainTable.getSortOrder().clear();
        mainTable.getSelectionModel().selectFirst();
        updateTable(0);
        tswtRetireProduct.setSelected(false);
        actionButtons.enableAfterNewRecord(mainTable);
        dirty.setValue(false);
    }

    @Override
    public void resetFields() {
        APIcall = true;
        txtReference.setText("");
        txtReference.setDisable(false);
        txtBarcode.setText("");
        txtDescription.setText("");
        txtShortName.setText("");
        cmbCategory.getSelectionModel().clearSelection();
        cmbCategory.setDisable(false);
        cmbAttributes.getSelectionModel().clearSelection();
        tswtMandatoryAttributes.setSelected(false);
        cmbTaxCategory.getSelectionModel().selectFirst();
        cmbBuyTaxCategory.setSelectedItem(DatabaseLogic.getInstance().getString("select id from taxcategories where systemobject = true limit 1"));
        txtSellPrice.setText(localeString(0.00));
        txtSellPriceInc.setText(localeString(0.00));
        txtBuyPrice.setText(localeString(0.00));
        txtGrossMargin.setText(localeString(0.00));
        txtGrossProfit.setText(localeString(0.00));
        txtCommission.setText(localeString(0.0));
        imageEd.setImage(null);

        txtEarnValue.setText("0");
        txtBurnValue.setText("0");
        txtLoyaltyMultiplier.setText(localeString(1.00));

        tswtInCatalog.setSelected(true);
        txtCatalogOrder.setText("");
        tswtWarrantyReceipt.setSelected(false);
        tswtVariablePrice.setSelected(false);
        tswtAuxiliary.setSelected(false);

        tswtCanHaveAuxiliary.setSelected(false);
        tswtIsServiceItem.setSelected(false);
        tswtIsScale.setSelected(false);
        tswtAlwaysAvailable.setSelected(false);
        tswtCanDiscount.setSelected(false);
        tswtAgeWarning.setSelected(false);
        txtAge.setText("18");
        tswtManageStockLevel.setSelected(true);
        txtKitchenDescription.setText("");

        tswtPrinter.setSelected(false);
        tswtScreen.setSelected(false);
        spinRemoteScreen.getValueFactory().setValue(1);
        cmbRemotePrinter.getSelectionModel().clearSelection();

        txtDisplayLine1.setText("");
        txtDisplayLine2.setText("");
        rbLine1N.setSelected(true);
        rbLine2N.setSelected(true);
        tswtItalicL1.setSelected(false);
        tswtItalicL2.setSelected(false);
        tswtBoldL1.setSelected(false);
        tswtBoldL2.setSelected(false);
        tswtButtonImage.setSelected(false);
        tswtIngredient.setSelected(false);

        cmbUnitsOfMeasure.setSelectedItem("000-each");
        cmbStockUOM.setSelectedItem("000-each");
        cmbSellingUOM.setSelectedItem("000-each");
        cmbBuyUOM.setSelectedItem("000-each");
        cmbSupplierUOM.setSelectedItem("000-each");

        barcodeTable.getItems().clear();
        supplierTable.getItems().clear();
        stockLevelTable.getItems().clear();

        resetPricingPanel(5);

        txtProperties.setText("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"no\"?>\n<!DOCTYPE properties SYSTEM \"http://java.sun.com/dtd/properties.dtd\">");
        systemobject = false;

        txtAddBarcode.setDisable(systemobject);
        cmbUnitsOfMeasure.setDisable(systemobject);
        txtSellingQty.setDisable(systemobject);
        btnAddPLU.setDisable(systemobject);

        cmbSuppliers.setDisable(systemobject);
        cmbSuppliers.getSelectionModel().clearSelection();
        txtSupplierStockCode.setText("");
        txtPackCost.setText(localeString("1.00"));
        txtSupplierStockCode.setDisable(systemobject);
        cmbSupplierUOM.setDisable(systemobject);
        btnAddSupplier.setDisable(systemobject);

        txtTierQty1.setDisable(systemobject);
        txtTierQty2.setDisable(systemobject);
        txtTierQty3.setDisable(systemobject);
        txtTierQty4.setDisable(systemobject);
        txtTierQty5.setDisable(systemobject);

        tswtRetireProduct.setSelected(false);

        APIcall = false;
        dirty.setValue(false);
    }

    @Override
    public Boolean saveRecord() {
        if (!checkCompulsoryFields(fields, (Stage) apAnchor.getScene().getWindow())) {
            return false;
        }

        if (selectedProduct.getId() == null) {
            if (txtDisplayLine1.getText().isEmpty()) {
                txtDisplayLine1.setText(txtDescription.getText());
            }
        }

        //Load details from the user interface into a new object array
        Object[] record = new Object[ProductData.FIELD_COUNT];

        record[ProductData.INDEX_REFERENCE] = txtReference.getText();
        record[ProductData.INDEX_CODE] = txtBarcode.getText();
        record[ProductData.INDEX_CODETYPE] = BarcodeValidator.BarcodeValidate(txtBarcode.getText());
        record[ProductData.INDEX_NAME] = txtDescription.getText();
        record[ProductData.INDEX_PRICEBUY] = parseLocaleString(txtBuyPrice.getText());
        record[ProductData.INDEX_PRICESELL] = parseLocaleString(txtSellPrice.getText());
        record[ProductData.INDEX_PRICESELLINC] = parseLocaleString(txtSellPriceInc.getText());
        record[ProductData.INDEX_CATEGORY] = cmbCategory.getSelectedKey();
        record[ProductData.INDEX_TAXCAT] = cmbTaxCategory.getSelectedKey();
        record[ProductData.INDEX_ATTRIBUTESET_ID] = cmbAttributes.getSelectedKey();
        record[ProductData.INDEX_ISCOM] = tswtAuxiliary.isSelected();
        record[ProductData.INDEX_ISSCALE] = tswtIsScale.isSelected();
        record[ProductData.INDEX_ISKITCHEN] = tswtPrinter.isSelected();
        record[ProductData.INDEX_KITCHENDESCRIPTION] = txtKitchenDescription.getText();
        record[ProductData.INDEX_ISSERVICE] = tswtIsServiceItem.isSelected();
        record[ProductData.INDEX_DISPLAY] = buildDisplayString();
        try {
            record[ProductData.INDEX_ATTRIBUTES] = Formats.BYTEA.parseValue(txtProperties.getText());
        } catch (BasicException e) {
            record[ProductData.INDEX_ATTRIBUTES] = null;
        }
        record[ProductData.INDEX_ISVPRICE] = tswtVariablePrice.isSelected();
        record[ProductData.INDEX_ISVERPATRIB] = tswtMandatoryAttributes.isSelected();
        record[ProductData.INDEX_WARRANTY] = tswtWarrantyReceipt.isSelected();
        record[ProductData.INDEX_IMAGE] = imageEd.getImage();
        record[ProductData.INDEX_ALIAS] = txtShortName.getText();
        record[ProductData.INDEX_ALWAYSAVAILABLE] = tswtAlwaysAvailable.isSelected();
        //record[ProductData.INDEX_CANDISCOUNT] = (tswtCanDiscount.isSelected()) ? (parseLocaleString(txtDiscount.getText()) == 0) ? -1.00 : parseLocaleString(txtDiscount.getText()) : -1.00;
        record[ProductData.INDEX_CANDISCOUNT] = (tswtCanDiscount.isSelected()) ? discountSpinner.getValue() : -1.00;
        record[ProductData.INDEX_ISCATALOG] = tswtInCatalog.isSelected();
        record[ProductData.INDEX_CATORDER] = (txtCatalogOrder.getText().isEmpty()) ? 0 : Integer.valueOf(txtCatalogOrder.getText());
        record[ProductData.INDEX_MANAGESTOCK] = tswtManageStockLevel.isSelected();
        record[ProductData.INDEX_COMMISSION] = parseLocaleString(txtCommission.getText());
        record[ProductData.INDEX_REMOTEDISPLAY] = tswtScreen.isSelected();
        record[ProductData.INDEX_BURNVALUE] = Integer.valueOf(txtBurnValue.getText());
        record[ProductData.INDEX_EARNVALUE] = Integer.valueOf(txtEarnValue.getText());
        record[ProductData.INDEX_LOYALTYMULTIPLIER] = parseLocaleString(txtLoyaltyMultiplier.getText());
        record[ProductData.INDEX_SELLUNIT] = cmbSellingUOM.getSelectedKey();
        record[ProductData.INDEX_STOCKUNIT] = cmbStockUOM.getSelectedKey();
        record[ProductData.INDEX_BUYUNIT] = cmbBuyUOM.getSelectedKey();
        record[ProductData.INDEX_AGERESTRICTED] = (tswtAgeWarning.isSelected()) ? (Integer.valueOf(txtAge.getText()) == 0) ? -1 : Integer.valueOf(txtAge.getText()) : -1;
        record[ProductData.INDEX_ISRECIPE] = false;
        record[ProductData.INDEX_ISINGREDIENT] = tswtIngredient.isSelected();
        record[ProductData.INDEX_RETIRED] = tswtRetireProduct.isSelected();
        record[ProductData.INDEX_AUXILIARYPERMITTED] = tswtCanHaveAuxiliary.isSelected();
        record[ProductData.INDEX_SYSTEMOBJECT] = false;

        record[ProductData.INDEX_REMOTEPRINTER] = cmbRemotePrinter.getSelectedKey();
        record[ProductData.INDEX_DISPLAYID] = spinRemoteScreen.getValue();
        record[ProductData.INDEX_BUYTAX] = cmbBuyTaxCategory.getSelectedKey();

        //pass in the table view
        record[ProductData.INDEX_TABLEVIEWBARCODES] = barcodeTable;
        record[ProductData.INDEX_TABLEVIEWSUPPLIERS] = supplierTable;
        record[ProductData.INDEX_STOCKLEVELS] = stockLevelTable;

        prices = new ArrayList();

        prices.add(new TierPricing(Integer.valueOf(txtTierQty1.getText()),
                (Integer.valueOf(txtTierQty1.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPriceInc1.getText()),
                (Integer.valueOf(txtTierQty1.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPrice1.getText())
        ));

        prices.add(new TierPricing(Integer.valueOf(txtTierQty2.getText()),
                (Integer.valueOf(txtTierQty2.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPriceInc2.getText()),
                (Integer.valueOf(txtTierQty2.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPrice2.getText())
        ));

        prices.add(new TierPricing(Integer.valueOf(txtTierQty3.getText()),
                (Integer.valueOf(txtTierQty3.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPriceInc3.getText()),
                (Integer.valueOf(txtTierQty3.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPrice3.getText())
        ));

        prices.add(new TierPricing(Integer.valueOf(txtTierQty4.getText()),
                (Integer.valueOf(txtTierQty4.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPriceInc4.getText()),
                (Integer.valueOf(txtTierQty4.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPrice4.getText())
        ));

        prices.add(new TierPricing(Integer.valueOf(txtTierQty5.getText()),
                (Integer.valueOf(txtTierQty5.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPriceInc5.getText()),
                (Integer.valueOf(txtTierQty5.getText()) == 0) ? 0.00 : parseLocaleString(txtTierPrice5.getText())
        ));

        List<TierPricing> filtered = prices.stream()
                .filter(b -> b.getTierQty() == 0)
                .collect(Collectors.toList());
        prices.removeAll(filtered);

        Collections.sort(prices, new Comparator<TierPricing>() {
            public int compare(TierPricing qty1, TierPricing qty2) {
                return qty1.getTierQty().compareTo(qty2.getTierQty());
            }
        });

        for (int i = prices.size(); i < 5; i++) {
            prices.add(new TierPricing(0, 0.00, 0.00));
        }

        record[ProductData.INDEX_PRICING] = prices;

        if (selectedProduct.getId() == null) {
            String id = UUID.randomUUID().toString();
            record[ProductData.INDEX_ID] = id;
            record[ProductData.INDEX_SITEGUID] = DatabaseLogic.getInstance().getSiteGUID();
            record[ProductData.INDEX_AVERAGECOST] = parseLocaleString(txtBuyPrice.getText());
            List<KeyedData> results = productDataLogic.getProductFieldChecks(txtReference.getText(), txtBarcode.getText(), txtDescription.getText(), (String) record[ProductData.INDEX_ID]);
            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }

            if (txtDisplayLine1.getText().isEmpty()) {
                txtDisplayLine1.setText(txtDescription.getText());
            }

            try {
                productDataLogic.productInsert().exec(record);
                dirty.setValue(false);
                if (!tswtRetireProduct.isSelected()) {
                    addTableRow(productDataLogic.getProduct(id));
                } else {
                    tswtRetireProduct.setSelected(false);
                }
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Save Error");
                return false;
            }
        } else {
            record[ProductData.INDEX_ID] = selectedProduct.getId();
            record[ProductData.INDEX_SITEGUID] = selectedProduct.getSiteGuid();
            List<KeyedData> results = productDataLogic.getProductFieldChecks(txtReference.getText(), txtBarcode.getText(), txtDescription.getText(), selectedProduct.getId());
            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }
            try {
                productDataLogic.productUpdate().exec(record);
                dirty.setValue(false);
                if (tswtRetireProduct.isSelected()) {
                    resetFields();
                    populateProductTable();
                } else {
                    updateRow(mainTable.getSelectionModel().getSelectedIndex(), productDataLogic.getProduct(selectedProduct.getId()));
                }
                selectedRow = mainTable.getSelectionModel().getSelectedIndex();
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Save Error");
                return false;
            }
        }
        dirty.setValue(false);
        return true;
    }

    @Override
    public void searchRecords() {
        td = createTextDialog(actionButtons, "txtDialog.searchProducts", 400.0);
        Optional<String> result = td.showAndWait();
        if (result.isPresent()) {
            searchStr = result.get();
            if (searchStr.isBlank()) {
                return;
            }
        } else {
            return;
        }

        if (searchStr.startsWith("!") && searchStr.length() > 1) {
            resetFields();
            if (productDataLogic.getProductsByValueSearch(searchStr.substring(1), localGuid) != null) {
                search = productDataLogic.getProductsByValueSearch(searchStr.substring(1), localGuid);
                filteredList = new FilteredList<>(search, t -> true);
            } else {
                filteredList = new FilteredList<>(search, t -> false);
            }
            updateTable(0);
            return;
        }

        if (searchStr.startsWith("$") && searchStr.length() > 1) {
            resetFields();
            if (productDataLogic.getProductsFreeSearch(searchStr.substring(1)) != null) {
                search = productDataLogic.getProductsFreeSearch(searchStr.substring(1));
                filteredList = new FilteredList<>(search, t -> true);
            } else {
                filteredList = new FilteredList<>(search, t -> false);
            }
            updateTable(0);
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
        optionsMap.put("profit", "(pricesell - pricebuy)");
        optionsMap.put("margin", "(((pricesell - pricebuy) / pricesell) * 100)");

        List<String> operators = new ArrayList(asList(">=", "<=", "<>", "!=", ">", "=", "<"));

        String option = null;
        String operator = null;
        StringBuilder sb = new StringBuilder(searchStr);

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
                resetFields();
                search = productDataLogic.getProductsByValueSearch(optionsMap.get(option) + operator + sb.toString().trim(), localGuid);
                filteredList = new FilteredList<>(search, t -> true);
                updateTable(0);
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
                resetFields();
                ObservableList<ProductTableInfo> search = mainTable.getItems();
                filteredList = new FilteredList<>(search,
                        t -> StringUtils.containsIgnoreCase(t.getName(), searchStr)
                        || StringUtils.containsIgnoreCase(t.getId(), searchStr)
                        || StringUtils.containsIgnoreCase(t.getReference(), searchStr)
                        || StringUtils.containsIgnoreCase(t.getBarcode(), searchStr)
                        || StringUtils.containsIgnoreCase(t.getCategory(), searchStr)
                        || (t.getShortName() != null && StringUtils.containsIgnoreCase(t.getShortName(), searchStr))
                );
                updateTable(0);
            }
        } else {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.searchParserError"), (Stage) apAnchor.getScene().getWindow(), true);
        }
    }

    @Override
    public void updateRow(Integer row, Object o) {
        ProductInfo p = (ProductInfo) o;
        ObservableList<ProductTableInfo> tempList = FXCollections.observableArrayList();
        filteredList.forEach(f -> {
            if (f.getId().equals(p.getId())) {
                tempList.add(new ProductTableInfo(p.getId(), p.getReference(), p.getCode(), p.getName(), p.getAlias(),
                        cmbCategory.getDescription(p.getCategory()), localeString(p.getPriceSell()), String.format(currentLocale, "%.3f", p.getPriceBuy()),
                        localeString(p.getPriceSellInc()), p.isIngredient(), p.isCom()));
            } else {
                tempList.add(f);
            }
        });
        filteredList = new FilteredList<>(tempList, t -> true);
        updateTable(row);
    }

    @Override
    public void topRow() {
        mainTable.getSelectionModel().selectFirst();
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                mainTable.requestFocus();
                mainTable.scrollTo(0);
            }
        });

    }

    @Override
    public void bottomRow() {
        mainTable.getSelectionModel().selectLast();
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                mainTable.requestFocus();
                mainTable.scrollTo(mainTable.getItems().size() - 1);
            }
        });
    }

    @Override
    public void resetFilterLists() {
        filteredList = new FilteredList<>(productData, t -> true);
        sortedData = new SortedList<>(filteredList);
        sortedData.comparatorProperty().bind(mainTable.comparatorProperty());
        mainTable.setItems(sortedData);
        lblSeletedTitle.setText(LocalResource.getString("lbl.productsTitle") + " :- " + mainTable.getItems().size() + " records");
        mainTable.requestFocus();
        mainTable.getSelectionModel().select(0);
        mainTable.getFocusModel().focus(0);
    }

    @Override
    public void clearSearchResults() {
        filteredList = new FilteredList<>(productData, t -> true);
        updateTable(0);
    }

    @Override
    public void updateTable(Integer row) {
        sortedData = new SortedList<>(filteredList);
        sortedData.comparatorProperty().bind(mainTable.comparatorProperty());
        mainTable.setItems(sortedData);
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                mainTable.requestFocus();
                mainTable.getSelectionModel().select(row);
                mainTable.getFocusModel().focus(row);
            }
        });
        lblSeletedTitle.setText(LocalResource.getString("lbl.productsTitle") + " :- " + mainTable.getItems().size() + " records");
    }

    @Override
    public void cancelEdit() {
        resetFields();
        dirty.setValue(false);
        updateTable(mainTable.getSelectionModel().getSelectedIndex());
    }

    @Override
    public void enableTableView() {
        if (mainTable != null) {
            mainTable.setDisable(dirty.getValue());
        }
    }

}
