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
package uk.chromis.administration.recipes;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.*;
import static java.util.Arrays.asList;
import java.util.List;
import java.util.regex.*;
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
import uk.chromis.administration.base.FieldChecks;
import uk.chromis.administration.base.BasePanelController;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.products.ProductData;
import uk.chromis.administration.products.ProductDataLogic;
import uk.chromis.administration.products.ProductInfo;
import uk.chromis.administration.products.ProductTableInfo;
import uk.chromis.administration.products.TierPricing;
import uk.chromis.administration.tax.TaxDataLogic;
import uk.chromis.basic.BasicException;
import uk.chromis.custom.controls.ExtendedComboBox;
import uk.chromis.custom.controls.ImageEditor;
import uk.chromis.administration.KeyedData;
import uk.chromis.format.Formats;
import uk.chromis.globals.SystemProperty;
import uk.chromis.pos.forms.LocalResource;
import uk.chromis.pos.util.BarcodeValidator;
import javafx.stage.Stage;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import org.apache.commons.lang.StringUtils;
import uk.chromis.administration.DatabaseLogic;
import uk.chromis.administration.main.Start;
import uk.chromis.custom.toggleswitch.ToggleSwitch;
import uk.chromis.globals.IconFactory;
import uk.chromis.pos.util.ThumbNailBuilder;

public class RecipeController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public Button btnClear1, btnClear2, btnClear3, btnClear4, btnClear5;
    public ExtendedComboBox cmbAttributes, cmbBuyUOM, cmbCategory, cmbSellingUOM, cmbStockUOM, cmbTaxCategory;
    public ExtendedComboBox cmbRecipeCategory;
    public ExtendedComboBox cmbRecipeItem;

    public FlowPane btnFlow;
    public Label lblAge, lblButton, lblCatalog, lblMax, lblPanelName, lblPercent, lblSeletedTitle;
    public ToggleSwitch tswtAgeWarning, tswtIngredient, tswtBoldL1, tswtBoldL2, tswtButtonImage, tswtCanDiscount, tswtInCatalog;
    public ToggleSwitch tswtItalicL1, tswtItalicL2, tswtMandatoryAttributes, tswtRetireProduct;
    public Pane paneButtons, paneCollectX, paneEarnX, paneImageBox, paneLoyalty;
    public RadioButton rbLine1L1, rbLine1L2, rbLine1N, rbLine1S1, rbLine1S2;
    public RadioButton rbLine2L1, rbLine2L2, rbLine2N, rbLine2S1, rbLine2S2;
    public ToggleSwitch tswtCanHaveAuxiliary;

    public Tab openingTab;
    public TabPane tpDataPane;
    public TableView barcodeTable;
    public TableView<IngredientsTableInfo> ingredientsTable = new TableView<>();
    public TableView<ProductTableInfo> mainTable = new TableView<>();
    public TextArea txtProperties;

    public TextField txtAge, txtBarcode, txtBurnValue, txtBuyPrice, txtCatalogOrder, txtCommission, txtDescription;
    public TextField txtDisplayLine1, txtDisplayLine2, txtEarnValue, txtLoyaltyMultiplier, txtGrossMargin, txtGrossProfit;
    public TextField txtReference, txtSellPrice, txtSellPriceInc, txtShortName, txtStockunits, txtTextTip;
    public TextField txtTierDiscount1, txtTierDiscount2, txtTierDiscount3, txtTierDiscount4, txtTierDiscount5;
    public TextField txtTierPrice1, txtTierPrice2, txtTierPrice3, txtTierPrice4, txtTierPrice5;
    public TextField txtTierPriceInc1, txtTierPriceInc2, txtTierPriceInc3, txtTierPriceInc4, txtTierPriceInc5;
    public TextField txtTierQty1, txtTierQty2, txtTierQty3, txtTierQty4, txtTierQty5;
    public TextField txtRecipeQty;

    public ToggleSwitch tswtPrinter;
    public ToggleSwitch tswtScreen;
    public Spinner discountSpinner;
    public Spinner spinRemoteScreen;
    public ExtendedComboBox cmbRemotePrinter;

    public TableColumn reference, barcodeProdTable, name, category, sellIncTax, sellPrice, isIngredient;
    public TableColumn ingredientReference, ingredientDescription, ingredientUnitCost, ingredientQty, ingredientsCost;

    private ObservableList<ProductTableInfo> productData = FXCollections.observableArrayList();
    private ObservableList<IngredientsTableInfo> ingredientsData = FXCollections.observableArrayList();
    private ObservableList<KeyedData> ingredientsCombo = FXCollections.observableArrayList();

    private ProductTableInfo productInfo;

    private final ImageEditor imageEd = new ImageEditor();

    private List<RecipeLineInfo> recipeLines;

    private final ProductDataLogic productDataLogic = new ProductDataLogic();
    private final TaxDataLogic taxDataLogic = new TaxDataLogic();

    private List<ProductInfo> products;
    private ProductInfo selectedProduct = new ProductInfo();

    private Boolean systemobject = false;
    private Boolean showImage = false;
    private LinkedHashMap<String, Integer> displayMap;
    private ToggleGroup line1Font;
    private ToggleGroup line2Font;

    private List<TierPricing> prices;
    private Boolean APIcall = false;

    private HashMap<String, String> entries;
    private List<FieldChecks> fields;

    private ObservableList<ProductTableInfo> search = FXCollections.observableArrayList();
    private FilteredList<ProductTableInfo> filteredList;
    private SortedList<ProductTableInfo> sortedData;

    @Override
    public void reloadData() {
        productData = productDataLogic.getProductRecipeList(localGuid);
        loadComboValues();
        ingredientsCombo = FXCollections.observableList(productDataLogic.getIngredients(selectedProduct.getId()));
        cmbRecipeItem.setItemListWithNull(ingredientsCombo);
        cmbRecipeItem.setVisibleRowCount(8);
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

        txtRecipeQty.setText(localeString(1.00));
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

        //Populate the combobox lists
        loadComboValues();

        cmbStockUOM.setSelectedItem("000-each");
        cmbSellingUOM.setSelectedItem("000-each");
        cmbBuyUOM.setSelectedItem("000-each");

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
        setComboListener(cmbCategory);
        setComboListener(cmbAttributes);
        setComboListener(cmbStockUOM);
        setComboListener(cmbSellingUOM);
        setComboListener(cmbBuyUOM);
        setComboListener(cmbRemotePrinter);

        //Add toggle switch listeners        
        setToggleListener(tswtRetireProduct);
        setToggleListener(tswtInCatalog);
        setToggleListener(tswtAgeWarning);
        setToggleListener(tswtPrinter);
        setToggleListener(tswtScreen);
        setToggleListener(tswtCanHaveAuxiliary);
        setToggleListener(tswtIngredient);
        

        //Lock any numeric input fields to numeric only
        enableNumericOnly(txtCatalogOrder);
        enableNumericOnly(txtAge);
        enableNumericWithDecimal(txtCommission);
        enableNumericOnly(txtEarnValue);
        enableNumericOnly(txtBurnValue);
        enableNumericWithDecimal(txtLoyaltyMultiplier);
        enableNumericWithDecimalNoListener(txtRecipeQty);

        //Add textfield listeners
        setTextListener(txtReference);
        setTextListener(txtBarcode);
        setTextListener(txtDescription);
        setTextListener(txtShortName);
        setTextListener(txtTextTip);
        setTextListener(txtCatalogOrder);

        txtCatalogOrder.disableProperty().bind(tswtInCatalog.selectedProperty().not());
        lblCatalog.disableProperty().bind(tswtInCatalog.selectedProperty().not());
        discountSpinner.disableProperty().bind(tswtCanDiscount.selectedProperty().not());
        lblMax.disableProperty().bind(tswtCanDiscount.selectedProperty().not());
        lblPercent.disableProperty().bind(tswtCanDiscount.selectedProperty().not());
        tswtAgeWarning.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (newValue) {
                txtAge.setDisable(false);
                lblAge.setDisable(false);
            } else {
                txtAge.setText("");
                txtAge.setDisable(true);
                lblAge.setDisable(true);
            }
            dirty.set(true);
        });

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

        //Set up the spinner values
        SpinnerValueFactory.IntegerSpinnerValueFactory screenFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 0);
        spinRemoteScreen.setValueFactory(screenFactory);
        spinRemoteScreen.valueProperty().addListener((obs, oldValue, newValue) -> {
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

        //Build & Populate the tables with the default data and signal that dirty is clean
        buildProductTable();
        buildIngredientsTable();
        createSwingButton();
        updateButton();

        //Populate the tableView with the default data from the database tables and set dirty to false
        populateProductTable();//new ArrayList(productDataLogic.getProductRecipeList(localGuid)));

        ingredientsCombo = FXCollections.observableList(productDataLogic.getAllIngredients(localGuid));
        cmbRecipeItem.setItemListWithNull(ingredientsCombo);
        cmbRecipeItem.setVisibleRowCount(8);

        cmbRemotePrinter.disableProperty().bind(tswtPrinter.selectedProperty().not());
        spinRemoteScreen.disableProperty().bind(tswtScreen.selectedProperty().not());

        dirty.setValue(false);

        resetFields();
        addDirtyListener();

    }

    private void activateFields(Boolean active) {
        txtReference.setDisable(!active);
        txtBarcode.setDisable(!active);

    }

    private void populateIngredientsTable() {
        ingredientsTable.getItems().clear();
        if (recipeLines == null) {
            return;
        }

        cmbRecipeItem.setItemListWithNull(new ArrayList<>(productDataLogic.getIngredients(selectedProduct.getId())));
        cmbRecipeItem.getSelectionModel().selectFirst();
        recipeLines.forEach((r) -> {
            ProductInfo product = productDataLogic.getProductInfo(r.getIngredient());
            ingredientsData.add(new IngredientsTableInfo(r.getId(), product.getReference(), product.getName(), product.getPriceBuy(),
                    parseLocaleString(r.getQty()), r.getIngredient(), selectedProduct.getId(), r.getSiteguid()));
        });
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

    public void addProductTableRow(ProductInfo p) {
        productData.add(new ProductTableInfo(p.getId(), p.getReference(), p.getCode(), p.getName(), p.getAlias(),
                cmbCategory.getDescription(p.getCategory()), localeString(p.getPriceSell()), String.format(currentLocale, "%.3f", p.getPriceBuy()),
                localeString(p.getPriceSellInc()), p.isIngredient(), p.isCom()));
        lblSeletedTitle.setText(LocalResource.getString("lbl.productsTitle") + " :- " + mainTable.getItems().size() + " records");
    }

    public void addIngredientTableRow() {
        if (cmbRecipeItem.getSelectedKey() != null && parseLocaleString(txtRecipeQty.getText()) > 0.00) {
            ProductInfo recipeProduct = productDataLogic.getProductInfo(cmbRecipeItem.getSelectedKey());

            ingredientsData.add(new IngredientsTableInfo(UUID.randomUUID().toString(), recipeProduct.getReference(), recipeProduct.getName(),
                    recipeProduct.getPriceBuy(), parseLocaleString(txtRecipeQty.getText()), cmbRecipeItem.getSelectedKey(), selectedProduct.getId(), localGuid));

            int index = cmbRecipeItem.getIndex(cmbRecipeItem.getSelectedKey());
            ingredientsCombo.remove(index - 1);
            cmbRecipeItem.setItemListWithNull(ingredientsCombo);
            txtRecipeQty.setText(localeString(1.00));
            dirty.setValue(true);
        }
    }

    private void buildIngredientsTable() {
        ingredientReference.setCellValueFactory(new PropertyValueFactory<>("reference"));
        ingredientDescription.setCellValueFactory(new PropertyValueFactory<>("name"));
        ingredientQty.setCellValueFactory(new PropertyValueFactory<>("orderQty"));
        ingredientUnitCost.setCellValueFactory(new PropertyValueFactory<>("buyprice"));
        ingredientsCost.setCellValueFactory(new PropertyValueFactory<>("cost"));

        ingredientsTable.setItems(ingredientsData);

        ingredientsTable.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent t) {
                if (t.getButton() == MouseButton.SECONDARY) {
                    if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.ingredientRemove"), getParentStage(), true) == 1) {
                        return;
                    }
                    IngredientsTableInfo deleted = ingredientsTable.getItems().get(ingredientsTable.getSelectionModel().getSelectedIndex());
                    ingredientsCombo.add(productDataLogic.getIngredient(deleted.getIngredient()));
                    cmbRecipeItem.setItemListWithNull(ingredientsCombo);
                    ingredientsTable.getItems().removeAll(deleted);
                    dirty.setValue(true);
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

    public void buildProductTable() {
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

        isIngredient.setCellValueFactory(new PropertyValueFactory<>("ingredientImage"));

        mainTable.setItems(productData);
        mainTableListener();
    }

    private Double calculateGrossMargin() {
        Double sell = (txtSellPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(txtSellPrice.getText());
        Double buy = (txtBuyPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(txtBuyPrice.getText());
        return (sell == 0.00 || buy == 0.00) ? 0.00 : ((sell - buy) / sell) * 100;
    }

    private Double calculateGrossProfit() {
        Double sell = (txtSellPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(txtSellPrice.getText());
        Double buy = (txtBuyPrice.getText().isEmpty()) ? 0.00 : parseLocaleString(txtBuyPrice.getText());
        return (sell - buy);
    }

    private void calculatePricingTiers() {
        txtTierPrice1.setText((txtTierDiscount1.getText().equals("0.00")) ? "0.0" : localeString(calculateUnitPriceFromDiscount(txtTierDiscount1)));
        txtTierPriceInc1.setText(localeString(calculateUnitPriceInc(txtTierPrice1)));
        txtTierPrice2.setText((txtTierDiscount2.getText().equals("0.00")) ? "0.0" : localeString(calculateUnitPriceFromDiscount(txtTierDiscount2)));
        txtTierPriceInc2.setText(localeString(calculateUnitPriceInc(txtTierPrice2)));
        txtTierPrice3.setText((txtTierDiscount3.getText().equals("0.00")) ? "0.0" : localeString(calculateUnitPriceFromDiscount(txtTierDiscount3)));
        txtTierPriceInc3.setText(localeString(calculateUnitPriceInc(txtTierPrice3)));
        txtTierPrice4.setText((txtTierDiscount4.getText().equals("0.00")) ? "0.0" : localeString(calculateUnitPriceFromDiscount(txtTierDiscount4)));
        txtTierPriceInc4.setText(localeString(calculateUnitPriceInc(txtTierPrice4)));
        txtTierPrice5.setText((txtTierDiscount5.getText().equals("0.00")) ? "0.0" : localeString(calculateUnitPriceFromDiscount(txtTierDiscount5)));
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
        cmbAttributes.setItemListWithNull(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from attributeset order by name")));
        cmbTaxCategory.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from taxcategories order by name")));
        cmbStockUOM.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, uomdescription from uom where uomfactor = 1.00 order by uomdescription")));
        cmbSellingUOM.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, uomdescription from uom where uomfactor = 1.00 order by uomdescription")));
        cmbBuyUOM.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, uomdescription from uom order by uomdescription")));

        List<KeyedData> printers = new ArrayList<>();
        printers.add(new KeyedData("kitchenprinter", "Kitchen Printer"));
        printers.add(new KeyedData("kitchenprinter2", "Kitchen Printer 2"));
        printers.add(new KeyedData("barprinter", "Bar Printer"));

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
        // if (sortedData.size() != 0) {
        // productInfo = mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
        // } else {
        productInfo = mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());

        selectedProduct = productDataLogic.getProductInfo(productInfo.getId());
        lblPanelName.setText((selectedProduct == null) ? "" : selectedProduct.getName());

        //Populate the general tab
        txtReference.setText(selectedProduct.getReference());
        txtBarcode.setText(selectedProduct.getCode());
        txtDescription.setText(selectedProduct.getName());
        txtShortName.setText(selectedProduct.getAlias());
        txtTextTip.setText(selectedProduct.getTexttip());
        cmbCategory.setSelectedItem(selectedProduct.getCategory());
        cmbAttributes.setSelectedItem(selectedProduct.getAttributeset_id());
        cmbTaxCategory.setSelectedItem(selectedProduct.getTaxcat());
        tswtMandatoryAttributes.setSelected(selectedProduct.isVerpatrib());
        txtSellPrice.setText(localeString(selectedProduct.getPriceSell()));
        txtBuyPrice.setText(localeString(selectedProduct.getPriceBuy()));
        txtSellPriceInc.setText(localeString(selectedProduct.getPriceSellInc()));
        txtGrossMargin.setText(localeString(calculateGrossMargin()));
        txtGrossProfit.setText(localeString(calculateGrossProfit()));
        txtCommission.setText(String.format(currentLocale, "%.0f", selectedProduct.getCommission()));
        imageEd.setImage(selectedProduct.getImage());

        tswtCanHaveAuxiliary.setSelected(selectedProduct.getAuxiliaryPermitted());

        txtEarnValue.setText(String.valueOf(selectedProduct.getEarnValue()));
        txtBurnValue.setText(String.valueOf(selectedProduct.getBurnValue()));
        txtLoyaltyMultiplier.setText(localeString(selectedProduct.getLoyaltyMultiplier()));

        tswtInCatalog.setSelected(selectedProduct.isCatalog());
        txtCatalogOrder.setText(String.valueOf(selectedProduct.getCatorder()));

        tswtCanDiscount.setSelected(selectedProduct.canDiscount());
        tswtAgeWarning.setSelected(selectedProduct.isAgeRestricted());
        if (selectedProduct.isAgeRestricted()) {
            txtAge.setDisable(false);
            lblAge.setDisable(false);
            txtAge.setText(String.valueOf(selectedProduct.getRestrictionAge()));
            tswtIngredient.setSelected(true);
        } else {
            txtAge.setText("");
            txtAge.setDisable(true);
            lblAge.setDisable(true);
        }

        tswtIngredient.setSelected(selectedProduct.isIngredient());

        //Remote Options tab
        tswtPrinter.setSelected(selectedProduct.isKitchen());
        tswtScreen.setSelected(selectedProduct.getRemoteDisplay());//
        //  spinRemoteScreen.getValueFactory().setValue(selectedProduct.getDisplayid());
        cmbRemotePrinter.setSelectedItem(selectedProduct.getRemotePrinter());

        //Screen button & Properties
        populateScreenButton(selectedProduct.getDisplay());
        txtProperties.setText(Formats.BYTEA.formatValue(selectedProduct.getAttributes()));

        TierPricing tiers = new TierPricing();
        prices = new ArrayList<>();
        prices = tiers.getPricing(selectedProduct.getId(), selectedProduct.getSiteGuid());

        systemobject = (selectedProduct.isSystemObject());

        discountSpinner.getEditor().setText((selectedProduct.canDiscount()) ? String.valueOf(selectedProduct.getDiscount()) : "");

        tswtRetireProduct.setDisable(systemobject);
        tswtRetireProduct.setSelected(false);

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

        recipeLines = productDataLogic.getrecipeLines(selectedProduct.getId(), localGuid);

        tswtPrinter.setSelected(selectedProduct.isKitchen());
        tswtScreen.setSelected(selectedProduct.getRemoteDisplay());//

        populatePricing();
        populateIngredientsTable();

        updateButton();

        ingredientsCombo = FXCollections.observableList(productDataLogic.getIngredients(selectedProduct.getId()));
        cmbRecipeItem.setItemListWithNull(ingredientsCombo);
        cmbRecipeItem.setVisibleRowCount(8);
        //  }

        APIcall = false;
        dirty.setValue(false);
        actionButtons.enableAfterNewRecord(mainTable);
    }

    public void populateProductTable() {
        productData = productDataLogic.getProductRecipeList(localGuid);
        filteredList = new FilteredList<>(productData, t -> true);
        updateTable(0);
    }

    private void populateScreenButton(String display) {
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

    private void resetPricingPanel(int count) {
        APIcall = true;
        if (count >= 1) {
            txtTierQty5.setText("0");
            txtTierDiscount5.setText("0.00");
            txtTierPrice5.setText("0.00");
            txtTierPriceInc5.setText("0.00");
        }
        if (count >= 2) {
            txtTierQty4.setText("0");
            txtTierDiscount4.setText("0.00");
            txtTierPrice4.setText("0.00");
            txtTierPriceInc4.setText("0.00");
        }
        if (count >= 3) {
            txtTierQty3.setText("0");
            txtTierDiscount3.setText("0.00");
            txtTierPrice3.setText("0.00");
            txtTierPriceInc3.setText("0.00");
        }
        if (count >= 4) {
            txtTierQty2.setText("0");
            txtTierDiscount2.setText("0.00");
            txtTierPrice2.setText("0.00");
            txtTierPriceInc2.setText("0.00");
        }
        if (count >= 5) {
            txtTierQty1.setText("0");
            txtTierDiscount1.setText("0.00");
            txtTierPrice1.setText("0.00");
            txtTierPriceInc1.setText("0.00");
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
        lblSeletedTitle.setText(LocalResource.getString("lbl.recipeTitle") + " :- " + mainTable.getItems().size() + " records");
        lblPanelName.setText(p.getName());
        mainTable.getSelectionModel().select(mainTable.getItems().size() - 1);
        mainTable.scrollTo(mainTable.getItems().size() - 1);
    }

    @Override
    public void deleteRecord() {
        ProductTableInfo product = (ProductTableInfo) mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
        selectedProduct = productDataLogic.getProductInfo(product.getId());

        if (selectedProduct.isSystemObject()) {
            if (Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.deleteFailedContextSystem"), getParentStage(), true) == 1) {
                return;
            }
        }
        if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionDelete"),
                getParentStage(), selectedProduct.getName(), true) == 0) {
            try {
                productDataLogic.removeStockCurrentIfNoStock(selectedProduct.getId(), selectedProduct.getSiteGuid());
                productDataLogic.removeRecipeIngredients(selectedProduct.getId(), selectedProduct.getSiteGuid());
                productDataLogic.removeProduct(selectedProduct.getId(), selectedProduct.getSiteGuid());
                productDataLogic.removeProductBarcodes(selectedProduct.getId(), selectedProduct.getSiteGuid());
                productDataLogic.removeProductSuppliers(selectedProduct.getId(), selectedProduct.getSiteGuid());
                resetFields();
                populateProductTable();
                ingredientsData.clear();
            } catch (BasicException e) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.deleteFailedContext"),
                        getParentStage(), true);;
            }
        }
    }

    @Override
    public void mainTableListener() {
        mainTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
               // if (checkDirty(getParentStage())) {
                    mainTable.requestFocus();
                    mainTable.getFocusModel().focus(mainTable.getSelectionModel().getSelectedIndex());
                    populateProductFields();
                    selectedRow = mainTable.getSelectionModel().getSelectedIndex();
               // }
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
        ingredientsData.clear();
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
        productData = productDataLogic.getProductRecipeList(localGuid);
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
        txtBarcode.setText("");
        txtDescription.setText("");
        txtShortName.setText("");
        txtTextTip.setText("");
        cmbCategory.getSelectionModel().clearSelection();
        cmbAttributes.getSelectionModel().clearSelection();
        tswtMandatoryAttributes.setSelected(false);
        cmbTaxCategory.getSelectionModel().selectFirst();
        txtSellPrice.setText(localeString("0.00"));
        txtSellPriceInc.setText(localeString("0.00"));
        txtBuyPrice.setText(localeString("0.00"));
        txtGrossMargin.setText(localeString("0.00"));
        txtGrossProfit.setText(localeString("0.00"));
        txtCommission.setText(localeString("0.00"));
        imageEd.setImage(null);

        tswtCanHaveAuxiliary.setSelected(false);

        txtEarnValue.setText("0");
        txtBurnValue.setText("0");
        txtLoyaltyMultiplier.setText(localeString(1.00));

        tswtInCatalog.setSelected(true);
        txtCatalogOrder.setText("");
        tswtCanDiscount.setSelected(false);
        tswtAgeWarning.setSelected(false);
        txtAge.setText("");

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

        cmbStockUOM.setSelectedItem("000-each");
        cmbSellingUOM.setSelectedItem("000-each");
        cmbBuyUOM.setSelectedItem("000-each");

        resetPricingPanel(5);

        txtProperties.setText("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"no\"?>\n<!DOCTYPE properties SYSTEM \"http://java.sun.com/dtd/properties.dtd\">");
        systemobject = false;

        txtTierQty1.setDisable(systemobject);
        txtTierQty2.setDisable(systemobject);
        txtTierQty3.setDisable(systemobject);
        txtTierQty4.setDisable(systemobject);
        txtTierQty5.setDisable(systemobject);

        tswtRetireProduct.setSelected(false);
        ingredientsCombo = FXCollections.observableList(productDataLogic.getAllIngredients(localGuid));
        cmbRecipeItem.setItemListWithNull(ingredientsCombo);
        cmbRecipeItem.setVisibleRowCount(8);
        tswtIngredient.setSelected(false);

        selectedProduct = new ProductInfo();
        APIcall = false;
        dirty.setValue(false);
    }

    @Override
    public Boolean saveRecord() {
        if (!checkCompulsoryFields(fields, getParentStage())) {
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
        record[ProductData.INDEX_ISCOM] = false;
        record[ProductData.INDEX_ISSCALE] = false;
        record[ProductData.INDEX_ISKITCHEN] = tswtPrinter.isSelected();
        record[ProductData.INDEX_ISSERVICE] = false;
        record[ProductData.INDEX_DISPLAY] = buildDisplayString();
        try {
            record[ProductData.INDEX_ATTRIBUTES] = Formats.BYTEA.parseValue(txtProperties.getText());
        } catch (BasicException e) {
            record[ProductData.INDEX_ATTRIBUTES] = null;
        }
        record[ProductData.INDEX_ISVPRICE] = false;
        record[ProductData.INDEX_ISVERPATRIB] = tswtMandatoryAttributes.isSelected();
        record[ProductData.INDEX_WARRANTY] = false;
        record[ProductData.INDEX_IMAGE] = imageEd.getImage();
        record[ProductData.INDEX_ALIAS] = txtShortName.getText();
        record[ProductData.INDEX_ALWAYSAVAILABLE] = false;
        record[ProductData.INDEX_CANDISCOUNT] = (tswtCanDiscount.isSelected()) ? discountSpinner.getValue() : -1.00;
        record[ProductData.INDEX_ISCATALOG] = tswtInCatalog.isSelected();
        record[ProductData.INDEX_CATORDER] = (txtCatalogOrder.getText().isEmpty()) ? 0 : Integer.valueOf(txtCatalogOrder.getText());
        record[ProductData.INDEX_MANAGESTOCK] = false;
        record[ProductData.INDEX_COMMISSION] = parseLocaleString(txtCommission.getText());
        record[ProductData.INDEX_REMOTEDISPLAY] = tswtScreen.isSelected();
        record[ProductData.INDEX_BURNVALUE] = Integer.valueOf(txtBurnValue.getText());
        record[ProductData.INDEX_EARNVALUE] = Integer.valueOf(txtEarnValue.getText());
        record[ProductData.INDEX_LOYALTYMULTIPLIER] = parseLocaleString(txtLoyaltyMultiplier.getText());
        record[ProductData.INDEX_SELLUNIT] = cmbSellingUOM.getSelectedKey();
        record[ProductData.INDEX_STOCKUNIT] = cmbStockUOM.getSelectedKey();
        record[ProductData.INDEX_BUYUNIT] = cmbBuyUOM.getSelectedKey();
        record[ProductData.INDEX_AGERESTRICTED] = (tswtAgeWarning.isSelected()) ? (Integer.valueOf(txtAge.getText()) == 0) ? -1 : Integer.valueOf(txtAge.getText()) : -1;
        record[ProductData.INDEX_ISRECIPE] = true;
        record[ProductData.INDEX_ISINGREDIENT] = tswtIngredient.isSelected();
        record[ProductData.INDEX_RETIRED] = tswtRetireProduct.isSelected();
        record[ProductData.INDEX_AUXILIARYPERMITTED] = tswtCanHaveAuxiliary.isSelected();

        //isrecipe flag here
        record[ProductData.INDEX_SYSTEMOBJECT] = false;

        record[ProductData.INDEX_REMOTEPRINTER] = cmbRemotePrinter.getSelectedKey();
        record[ProductData.INDEX_DISPLAYID] = spinRemoteScreen.getValue();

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

        //  List<IngredientsTableInfo> ingredients = new ArrayList<>();
        //ingredientsTable
        record[ProductData.INDEX_INGREDIENTS] = ingredientsTable;

        //new product
        if (selectedProduct.getId() == null) {
            String id = UUID.randomUUID().toString();
            record[ProductData.INDEX_ID] = id;
            record[ProductData.INDEX_SITEGUID] = DatabaseLogic.getInstance().getSiteGUID();
            record[ProductData.INDEX_AVERAGECOST] = parseLocaleString(txtBuyPrice.getText());
            List<KeyedData> results = productDataLogic.getProductFieldChecks(txtReference.getText(), txtBarcode.getText(), txtDescription.getText(), (String) record[ProductData.INDEX_ID]);
            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }

            try {
                productDataLogic.recipeInsert().exec(record);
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
            //Update tp product
            record[ProductData.INDEX_ID] = selectedProduct.getId();
            record[ProductData.INDEX_SITEGUID] = selectedProduct.getSiteGuid();
            List<KeyedData> results = productDataLogic.getProductFieldChecks(txtReference.getText(), txtBarcode.getText(), txtDescription.getText(), selectedProduct.getId());
            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }

            try {
                productDataLogic.recipeUpdate().exec(record);
                dirty.setValue(false);
                if (tswtRetireProduct.isSelected()) {
                    resetFields();
                    populateProductTable();
                } else {
                    updateRow(mainTable.getSelectionModel().getSelectedIndex(), productDataLogic.getProduct(selectedProduct.getId()));
                    selectedRow = mainTable.getSelectionModel().getSelectedIndex();
                }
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
                search = FXCollections.observableArrayList(new ArrayList(productDataLogic.getProductsByValueSearch(searchStr.substring(1), localGuid)));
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
                search = FXCollections.observableArrayList(new ArrayList(productDataLogic.getProductsFreeSearch(searchStr.substring(1))));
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
                search = FXCollections.observableArrayList(new ArrayList(productDataLogic.getProductsByValueSearch(optionsMap.get(option) + operator + sb.toString().trim(), localGuid)));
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

    public Boolean isDirty() {
        return dirty.getValue();
    }

    private Stage getParentStage() {
        return (Stage) apAnchor.getScene().getWindow();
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
        if (productData.size() != 0) {
            filteredList = new FilteredList<>(productData, t -> true);
            sortedData = new SortedList<>(filteredList);
            sortedData.comparatorProperty().bind(mainTable.comparatorProperty());
            mainTable.setItems(sortedData);
            lblSeletedTitle.setText(LocalResource.getString("lbl.productsTitle") + " :- " + mainTable.getItems().size() + " records");
            mainTable.requestFocus();
            mainTable.getSelectionModel().select(0);
            mainTable.getFocusModel().focus(0);
        }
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
        lblSeletedTitle.setText(LocalResource.getString("lbl.recipeTitle") + " :- " + mainTable.getItems().size() + " records");
    }

    @Override
    public void cancelEdit() {
      // resetFields();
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
