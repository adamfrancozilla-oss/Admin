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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.*;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.*;
import static java.util.Arrays.asList;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Callback;
import org.apache.commons.lang.StringUtils;
import uk.chromis.administration.base.BasePanelController;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.base.FieldChecks;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.custom.controls.ButtonPanel;
import uk.chromis.custom.controls.ImageEditor;
import uk.chromis.administration.KeyedData;
import uk.chromis.administration.main.Start;
import uk.chromis.format.Formats;
import uk.chromis.globals.SystemProperty;
import uk.chromis.pos.barcodes.Barcode;
import uk.chromis.pos.forms.LocalResource;
import uk.chromis.pos.cards.CardDataLogic;
import uk.chromis.administration.tax.TaxDataLogic;
import uk.chromis.custom.toggleswitch.ToggleSwitch;

public class CustomerController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public HBox tableHBox;
    public TabPane tpDataPane;

    public Label lblPanelName, lblSeletedTitle, txtEnableLoyalty, txtTransactionCount, txtLoayaltyCount, lblTaxExempt, lblTaxReview;

    public ToggleSwitch tswtAccountActive, tswtMarketing, tswtEnableLoyalty, tswtTaxExempt;

    public Pane paneAccount, paneImageBox, paneLoyalty, paneMarketing, paneStatistics, paneRadio, paneName, paneTax;

    public RadioButton btnAccount, btnLoyalty;

    public DatePicker reviewDate;
    public Tab tabTransactions, tabLoyalty;

    public TableColumn accountname, accountnumber, active, marketable, loyaltycol, account, email, receiptNumber, receiptType;
    public TableColumn receiptDate, receiptTotal, cardbalance, activityDate, activity, receiptNumberloyalty, activitypoints;
    public TableColumn exempt, reviewdate;

    public TableView<CustomerInfoTable> mainTable = new TableView<>();
    public TableView<CustomerTransactionsTable> transactionTable = new TableView<>();
    public TableView<CustomerLoyaltyTransactions> loyaltyTable = new TableView<>();

    public TextArea txtComments, exemptMessage;
    public TextField txtAccountName, txtAccountNo, txtAddressLine1, txtAddressLine2, txtCardNumber, txtCity, txtCreditLimit, txtCurrentCredit;
    public TextField txtDiscount, txtEmail, txtFax, txtLastDate, txtLoyaltyCardNumber, txtMobile, txtPostcode, txtTelephone, txtFirstName, txtSurname;

    public DatePicker dob, dpTransactions, dpLoyalty;

    public Button btnAssign, btnClear, btnLoyaltyAssign;

    private final ImageEditor imageEd = new ImageEditor();

    private ToggleGroup accountType;
    private List<CustomerInfo> customers;
    private List<CustomerTransactionsTable> transactions;
    private List<CustomerLoyaltyTransactions> loyalty;
    public ObservableList<CustomerInfoTable> customerData = FXCollections.observableArrayList();
    public ObservableList<CustomerTransactionsTable> transactionData = FXCollections.observableArrayList();
    public ObservableList<CustomerLoyaltyTransactions> loyaltyData = FXCollections.observableArrayList();
    private final CustomerDataLogic customerDataLogic = new CustomerDataLogic();
    private final CardDataLogic loyaltyDataLogic = new CardDataLogic();
    private final TaxDataLogic taxDataLogic = new TaxDataLogic();

    private CustomerInfo selectedCustomer = null;
    private CustomerInfoTable customerInfo;

    private String lastCardNumber;
    private String lastLoyaltyCard;

    private String loyaltyCardid;
    private HashMap<String, String> entries;
    private List<FieldChecks> fields;
    private final ZoneId defaultZoneId = ZoneId.systemDefault();

    private ObservableList<CustomerInfoTable> search = FXCollections.observableArrayList();
    private FilteredList<CustomerInfoTable> filteredList;
    private SortedList<CustomerInfoTable> sortedData;

    private Boolean APIcall = false;
    private LocalDate dateFrom;
    private Timestamp defaultDate;

    @Override
    public void reloadData() {
        customerData = customerDataLogic.getCustomersForTableView(localGuid);
        clearSearchResults();
    }

    @Override
    @SuppressWarnings("null")
    public void initialize(URL location, ResourceBundle resources) {
        //lock width & height to internal anchor
        apAnchor.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
        apAnchor.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(25));

        //Create the button panel used for the default actions
        actionButtons = new ButtonPanel();

        apAnchor.getChildren().add(actionButtons);
        actionButtons.addButtonListener(mainTable, this);

        //Add image panel
        imageEd.setLayoutX(660.0);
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

        paneTax.setVisible(SystemProperty.TAXEXEMPTION);

        lblPanelName.setText("");

        txtDiscount.setText(localeString("0.00"));
        txtCreditLimit.setText(localeString("0.00"));
        txtCurrentCredit.setText(localeString("0.00"));

        if (!SystemProperty.LOYALTYENABLED) {
            tpDataPane.getTabs().remove(tabLoyalty);
        }

        tswtEnableLoyalty.setVisible(SystemProperty.LOYALTYONACCOUNTENABLED);
        txtEnableLoyalty.setVisible(SystemProperty.LOYALTYONACCOUNTENABLED);

        //Create entries for duplicate checks
        entries = new HashMap<>();
        entries.put("name", "Name already exists in customers. \n");

        accountType = new ToggleGroup();
        btnAccount.setToggleGroup(accountType);
        btnLoyalty.setToggleGroup(accountType);

        paneRadio.setVisible(SystemProperty.LOYALTYENABLED);
        paneAccount.setVisible(true);
        paneLoyalty.setVisible(false);

        accountType.selectedToggleProperty().addListener((ObservableValue<? extends Toggle> ov, Toggle t, Toggle t1) -> {
            paneAccount.setVisible(btnAccount.isSelected());
            paneLoyalty.setVisible(!btnAccount.isSelected());
            setTaxExemptVisability();
            setLayout();
            txtAccountNo.setText("");
            dirty.setValue(true);
        });

        paneStatistics.visibleProperty().bind(btnAccount.selectedProperty());
        paneStatistics.layoutYProperty().bind(paneAccount.layoutYProperty());

        txtComments.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> dirty.setValue(true));

        dob.valueProperty().addListener((observable, oldValue, newValue) -> dirty.setValue(true));
        reviewDate.valueProperty().addListener((observable, oldValue, newValue) -> dirty.setValue(true));

        dateFrom = LocalDate.now().minusMonths(1);

        reviewDate.setValue(LocalDate.now());

        dpTransactions.valueProperty().addListener(new ChangeListener<LocalDate>() {
            @Override
            public void changed(ObservableValue<? extends LocalDate> observable, LocalDate oldDate, LocalDate newDate) {
                populateTransactionTables();
            }
        });

        dpLoyalty.valueProperty().addListener(new ChangeListener<LocalDate>() {
            @Override
            public void changed(ObservableValue<? extends LocalDate> observable, LocalDate oldDate, LocalDate newDate) {
                populateTransactionTables();
            }
        });

        tpDataPane.getSelectionModel().selectedItemProperty().addListener((ov, oldTab, newTab) -> {
            switch (newTab.getId()) {
                case "tabTransactions":
                    populateTransactionTables();
                    break;
                case "tabLoyalty":
                    populateTransactionTables();
                    break;
            }
        });

        txtCardNumber.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            newValue = (newValue == null) ? "" : newValue;
            if (newValue == null || newValue.isEmpty()) {
                tswtEnableLoyalty.setDisable(true);
                tswtEnableLoyalty.setSelected(false);
            } else {
                tswtEnableLoyalty.setDisable(false);
            }
            btnAssign.setText((txtCardNumber.getText() == null || txtCardNumber.getText().isBlank()) ? LocalResource.getString("btn.assignCard") : LocalResource.getString("btn.replaceCard"));

            dirty.setValue(true);
        });

        txtLoyaltyCardNumber.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            btnLoyaltyAssign.setText((txtLoyaltyCardNumber.getText().isEmpty()) ? LocalResource.getString("btn.assignCard") : LocalResource.getString("btn.replaceCard"));
            dirty.setValue(true);
        });

        tswtEnableLoyalty.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            //If the card is presnt on the system
            if (txtCardNumber.getText() != null && !txtCardNumber.getText().isBlank()) {
                if (newValue) {
                    if (!CardDataLogic.isCardPresent(txtCardNumber.getText())) {
                        if (Dialogs.showDialog(380, 150, Dialogs.CONFIRMATION, LocalResource.getString("dialog.loyaltyCardNotAvailable"), (Stage) apAnchor.getScene().getWindow(),
                                txtCardNumber.getText(), true) == 1) {
                            tswtEnableLoyalty.setSelected(false);
                            return;
                        }
                    }
                }
            }
            dirty.set(true);
        });

        tswtAccountActive.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (!APIcall) {
                tswtEnableLoyalty.setDisable(!tswtAccountActive.isSelected());
                btnClear.setDisable(!newValue);
                btnAssign.setDisable(!newValue);
                btnLoyaltyAssign.setDisable(!newValue);

                if (SystemProperty.LOYALTYENABLED) {
                    StringBuilder cardNumber = new StringBuilder((btnLoyalty.isSelected()) ? txtLoyaltyCardNumber.getText() : txtCardNumber.getText());
                    if (!newValue && tswtEnableLoyalty.isSelected()) {
                        Dialogs.showDialog(400, 150, Dialogs.INFORMATION, LocalResource.getString("dialog.deactivateCard"), (Stage) mainTable.getScene().getWindow(), cardNumber.toString(), true);
                        tswtEnableLoyalty.setSelected(false);
                    }

                    if (newValue && txtLoyaltyCardNumber.getText().length() > 0) {
                        if (Dialogs.showDialog(400, 150, Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionReactivateCard"),
                                (Stage) apAnchor.getScene().getWindow(), selectedCustomer.getName(), true) == 0) {
                            tswtEnableLoyalty.setSelected(true);
                        }
                    }
                }
            }
            dirty.set(true);
        });

        tswtTaxExempt.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            reviewDate.setDisable(!newValue || !Start.hasPermission("button.taxexemption"));
            dirty.set(true);
        });

        setToggleListener(tswtMarketing);
        setTextListener(txtAccountName);
        setTextListener(txtAccountNo);
        setTextListener(txtAddressLine1);
        setTextListener(txtAddressLine2);
        setTextListener(txtCity);
        setTextListener(txtEmail);

        setTextListener(txtPostcode);
        setTextListener(txtFirstName);
        setTextListener(txtSurname);

        enableTelephoneNumber(txtFax);
        enableTelephoneNumber(txtMobile);
        enableTelephoneNumber(txtTelephone);

        enableNumericWithDecimal(txtCreditLimit, 10);
        enableNumericWithDecimal(txtDiscount);

        setLayout();

        buildMainTable();
        buildTransactionTable();
        buildLoyaltyTransactionTable();

        populateMainTable();

        if (SystemProperty.LOYALTYENABLED) {
            if (!SystemProperty.ACCOUNTLOYALTY) {
                tswtEnableLoyalty.setSelected(false);
                tswtEnableLoyalty.setVisible(false);
                txtEnableLoyalty.setVisible(false);
            }
        } else {
            tswtEnableLoyalty.setSelected(false);
            tswtEnableLoyalty.setVisible(false);
            txtEnableLoyalty.setVisible(false);
        }

        setTaxExemptVisability();

        addDirtyListener();
        dirty.setValue(false);
    }

    private void setTaxExemptVisability() {
        //  paneTax.setVisible(btnAccount.isSelected());
        exemptMessage.setVisible(btnAccount.isSelected());
        lblTaxReview.setVisible(btnAccount.isSelected());
        tswtTaxExempt.setVisible(btnAccount.isSelected());
        lblTaxExempt.setVisible(btnAccount.isSelected());
        reviewDate.setVisible(btnAccount.isSelected());
        if (!btnAccount.isSelected()) {
            tswtTaxExempt.setSelected(false);
        }
        tswtTaxExempt.setDisable(!Start.hasPermission("button.taxexemption"));
    }

    private void setLayout() {
        paneName.setLayoutY(paneRadio.isVisible() ? 40 : 10);
        paneAccount.setLayoutY(10);
        paneLoyalty.setLayoutY(paneRadio.isVisible() ? 10 : 40);

    }

    private void buildMainTable() {
        accountname.setCellValueFactory(new PropertyValueFactory<>("accountname"));
        accountnumber.setCellValueFactory(new PropertyValueFactory<>("accountnumber"));
        active.setCellValueFactory(new PropertyValueFactory<>("activeImage"));
        exempt.setCellValueFactory(new PropertyValueFactory<>("exemptImage"));
        exempt.setVisible(SystemProperty.TAXEXEMPTION);

        reviewdate.setCellValueFactory(new PropertyValueFactory<>("reviewDate"));
        marketable.setCellValueFactory(new PropertyValueFactory<>("marketableImage"));
        loyaltycol.setCellValueFactory(new PropertyValueFactory<>("loyaltyImage"));
        account.setCellValueFactory(new PropertyValueFactory<>("accountImage"));
        email.getStyleClass().add("left");
        email.setCellValueFactory(new PropertyValueFactory<>("email"));

        mainTable.setItems(customerData);
        mainTableListener();
    }

    private void buildTransactionTable() {
        receiptNumber.setCellValueFactory(new PropertyValueFactory<>("receiptNumber"));
        receiptType.setCellValueFactory(new PropertyValueFactory<>("ticketType"));
        receiptDate.setCellFactory(new Callback<TableColumn<CustomerTransactionsTable, String>, TableCell<CustomerTransactionsTable, String>>() {
            @Override
            public TableCell<CustomerTransactionsTable, String> call(TableColumn<CustomerTransactionsTable, String> param) {
                return new TableCell<CustomerTransactionsTable, String>() {
                    @Override
                    protected void updateItem(String total, boolean empty) {
                        if (!empty) {
                            DateFormat df = new SimpleDateFormat(SystemProperty.DATE);
                            int currentIndex = indexProperty().getValue() < 0 ? 0 : indexProperty().getValue();
                            setText(df.format(param.getTableView().getItems().get(currentIndex).getTransactionDate()));
                        } else {
                            setText("");
                        }
                    }
                };
            }
        });
        receiptTotal.setCellFactory(new Callback<TableColumn<CustomerTransactionsTable, String>, TableCell<CustomerTransactionsTable, String>>() {
            @Override
            public TableCell<CustomerTransactionsTable, String> call(TableColumn<CustomerTransactionsTable, String> param) {
                return new TableCell<CustomerTransactionsTable, String>() {
                    @Override
                    protected void updateItem(String total, boolean empty) {
                        if (!empty) {
                            int currentIndex = indexProperty().getValue() < 0 ? 0 : indexProperty().getValue();
                            Double amount = param.getTableView().getItems().get(currentIndex).getTotal();
                            setText(localeString(amount));
                        } else {
                            setText("");
                        }
                    }
                };
            }
        });

        transactionTable.setItems(transactionData);

        transactionTable.setRowFactory(tv -> {
            TableRow<CustomerTransactionsTable> row = new TableRow<>();
            row.setOnMouseClicked(new EventHandler<MouseEvent>() {
                @Override
                public void handle(MouseEvent event) {
                    if (event.getClickCount() == 2 && (!row.isEmpty())) {
                        String ticketid = row.getItem().getTicketId();
                        try {
                            Stage showStage = new Stage();
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uk/chromis/administration/customers/receipt.fxml"), LocalResource.resources);
                            ReceiptController receiptControl = new ReceiptController();
                            loader.setController(receiptControl);
                            receiptControl.setReceipt(ticketid);
                            Parent root = loader.load();
                            Scene scene = new Scene(root, 364, 807);
                            scene.getStylesheets().add(LocalResource.cssResource);
                            showStage.setScene(scene);
                            showStage.initStyle(StageStyle.UNDECORATED);
                            showStage.initModality(Modality.APPLICATION_MODAL);
                            Stage current = (Stage) apAnchor.getScene().getWindow();
                            showStage.setX(current.getX() + (current.getWidth() / 2) - 182);
                            showStage.setY(current.getY() + (current.getHeight() / 2) - 405);
                            showStage.setMinWidth(364);
                            showStage.setMaxWidth(364);
                            showStage.showAndWait();
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                }
            }
            );
            return row;
        });

    }

    private void buildLoyaltyTransactionTable() {
        activityDate.setCellFactory(new Callback<TableColumn<CustomerLoyaltyTransactions, String>, TableCell<CustomerLoyaltyTransactions, String>>() {
            @Override
            public TableCell<CustomerLoyaltyTransactions, String> call(TableColumn<CustomerLoyaltyTransactions, String> param) {
                return new TableCell<CustomerLoyaltyTransactions, String>() {
                    @Override
                    protected void updateItem(String total, boolean empty) {
                        if (!empty) {
                            DateFormat df = new SimpleDateFormat(SystemProperty.DATE);
                            int currentIndex = indexProperty().getValue() < 0 ? 0 : indexProperty().getValue();
                            setText(df.format(param.getTableView().getItems().get(currentIndex).getactivityDate()));
                        } else {
                            setText("");
                        }
                    }
                };

            }
        });
        activity.setCellValueFactory(new PropertyValueFactory<>("activity"));
        activitypoints.setCellValueFactory(new PropertyValueFactory<>("activityPoints"));
        cardbalance.setCellValueFactory(new PropertyValueFactory<>("cardBalance"));
        receiptNumberloyalty.setCellValueFactory(new PropertyValueFactory<>("receiptNumber"));

        loyaltyTable.setItems(loyaltyData);

        loyaltyTable.setRowFactory(tv -> {
            TableRow<CustomerLoyaltyTransactions> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    String ticketid = row.getItem().getTicketId();
                    if (ticketid != null) {
                        try {
                            Stage showStage = new Stage();
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uk/chromis/administration/customers/receipt.fxml"), LocalResource.resources);
                            ReceiptController receiptControl = new ReceiptController();
                            loader.setController(receiptControl);
                            receiptControl.setReceipt(ticketid);
                            Parent root = loader.load();
                            Scene scene = new Scene(root, 362, 807);
                            scene.getStylesheets().add(LocalResource.cssResource);
                            showStage.setScene(scene);
                            showStage.initStyle(StageStyle.UNDECORATED);
                            showStage.initModality(Modality.APPLICATION_MODAL);
                            Stage current = (Stage) apAnchor.getScene().getWindow();
                            showStage.setX(current.getX() + (current.getWidth() / 2) - 180);
                            showStage.setY(current.getY() + (current.getHeight() / 2) - 405);
                            showStage.setMinWidth(816);
                            showStage.showAndWait();
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
                    }
                }
            });
            return row;
        });
    }

    private void populateMainTable() {
        customerData = customerDataLogic.getCustomersForTableView(localGuid);
        filteredList = new FilteredList<>(customerData, t -> true);
        updateTable(0);
    }

    private void populateTransactionTables() {
        if (selectedCustomer == null) {
            return;
        }
        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "tabTransactions":
                transactionTable.getItems().clear();
                txtTransactionCount.setText(String.valueOf(customerDataLogic.getTransactionRecordCount(selectedCustomer.getId())));
                defaultDate = Timestamp.valueOf(LocalDateTime.of(dpTransactions.getValue().minusDays(1),
                        LocalTime.now()).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                transactionData = customerDataLogic.getCustomersTransactionList(selectedCustomer.getId(), defaultDate);
                transactionTable.setItems(transactionData);

                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        if (transactionTable.getItems().size() != 0) {
                            transactionTable.requestFocus();
                            transactionTable.getSelectionModel().select(0);
                            transactionTable.getFocusModel().focus(0);
                        }
                    }
                });
                break;
            case "tabLoyalty":
                loyaltyTable.getItems().clear();
                txtLoayaltyCount.setText(String.valueOf(customerDataLogic.getLoyaltyRecordCount(selectedCustomer.getId())));
                defaultDate = Timestamp.valueOf(LocalDateTime.of(dpLoyalty.getValue().minusDays(1),
                        LocalTime.now()).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                loyaltyData = customerDataLogic.getCustomersLoyaltyTransactionList(selectedCustomer.getId(), defaultDate);
                loyaltyTable.setItems(loyaltyData);

                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        if (loyaltyTable.getItems().size() != 0) {
                            loyaltyTable.requestFocus();
                            loyaltyTable.getSelectionModel().select(0);
                            loyaltyTable.getFocusModel().focus(0);
                        }
                    }
                });
                break;
        }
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

    public void btnClearCustomerCard() {
        if (!txtCardNumber.getText().trim().isEmpty()) {
            if (Dialogs.showDialog(400, 200, Dialogs.CONFIRMATION, LocalResource.getString((tswtEnableLoyalty.isSelected()) ? "dialog.clearCard"
                    : "dialog.changeCustomerCard"),
                    (Stage) apAnchor.getScene().getWindow(), true) == 1) {
                lastCardNumber = "";
                lastLoyaltyCard = "";
                return;
            }
            txtCardNumber.setText("");
        }
    }

    public void btnLoyaltyCardNumber() {
        if (!txtLoyaltyCardNumber.getText().trim().isEmpty()) {
            if (Dialogs.showDialog(400, 200, Dialogs.CONFIRMATION, LocalResource.getString("dialog.changeCard"),
                    (Stage) apAnchor.getScene().getWindow(), true) == 1) {
                return;
            }
        }

        String newCard;
        td = createTextDialog(actionButtons, "txtDialog.customerCard");
        Optional<String> tdResult = td.showAndWait();
        if (tdResult.isPresent()) {
            newCard = tdResult.get().trim();
            if (newCard.isBlank()) {
                return;
            }
        } else {
            return;
        }

        Barcode bar = new Barcode(newCard);
        String cardCode = bar.getBarCode();

        if (txtLoyaltyCardNumber.getText().trim().equalsIgnoreCase(newCard)) {
            Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.cardNumbersSame"),
                    (Stage) apAnchor.getScene().getWindow(), true);
            return;
        }

        //Check if the card number is in retired cards table
        if (CardDataLogic.isCardRetired(cardCode)) {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.cardRetired"), (Stage) apAnchor.getScene().getWindow(), cardCode, true);
            return;
        }

        // If the card is already active and no customer ask if it should be assigned to this customer  
        if (CardDataLogic.cardHasCustomerAssigned(cardCode)) {
            if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.loyaltyAssignCustomer"),
                    (Stage) apAnchor.getScene().getWindow(), cardCode, true) == 1) {
                return;
            }
        }

        //If the card is already assigned to another customer show warning
        if (CardDataLogic.isCardAssignedToAnotherCustomer(cardCode)) {
            Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.loyaltyCardAssigned"), (Stage) apAnchor.getScene().getWindow(), newCard, true);
            return;
        }

        //Check length of cardcode 
        if (cardCode.length() <= SystemProperty.LOYALTYSTART.length() + 1) {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.loyaltyCardToShort"), (Stage) apAnchor.getScene().getWindow(), true);
            return;
        }

        if (!cardCode.matches("^[a-zA-Z0-9]+$")) {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.loyaltyCardInvalidChars"), (Stage) apAnchor.getScene().getWindow(), true);
            return;
        }

        //If the card is present on the system
        if (!CardDataLogic.isCardPresent(cardCode)) {
            if (Dialogs.showDialog(null, 160, Dialogs.CONFIRMATION, LocalResource.getString("dialog.loyaltyCardNotAvailable"), (Stage) apAnchor.getScene().getWindow(),
                    cardCode, true) == 1) {
                return;
            }

//            alert = createAlertHeaderValue(AlertType.WARNING, actionButtons, "alert.loyaltyCardNotAvailable", cardCode, "alert.loyaltyAddNewCard");
//            alert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
//            alert.setX(alert.getX() - 100);
//            result = alert.showAndWait();
//            if (result.get() == ButtonType.NO) {
//                return;
//            }
        }

        txtLoyaltyCardNumber.setText(cardCode);
        dirty.setValue(true);
    }

    public void btnCustomerCardNumber() {
        if (!txtCardNumber.getText().trim().isEmpty()) {
            if (Dialogs.showDialog(400, 200, Dialogs.CONFIRMATION, LocalResource.getString((tswtEnableLoyalty.isSelected()) ? "dialog.changeCard"
                    : "dialog.changeCustomerCard"), (Stage) apAnchor.getScene().getWindow(),
                    true) == 1) {
                return;
            }
        }

        String card = null;

        try {
            Stage showStage = new Stage();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uk/chromis/administration/customers/cardnumber.fxml"), LocalResource.resources);
            CardNumberController cardControl = new CardNumberController();
            loader.setController(cardControl);
            cardControl.setCardNumber(txtCardNumber.getText());
            Parent root = loader.load();
            Scene scene = new Scene(root, 475, 120);
            scene.getStylesheets().add(LocalResource.cssResource);
            showStage.setScene(scene);
            showStage.initStyle(StageStyle.UNDECORATED);
            showStage.initModality(Modality.APPLICATION_MODAL);
            Stage current = (Stage) apAnchor.getScene().getWindow();
            showStage.setX(current.getX() + (current.getWidth() / 2) - 240);
            showStage.setY(current.getY() + (current.getHeight() / 2) - 120);
            showStage.setMinWidth(475);
            showStage.showAndWait();
            card = cardControl.getCardNumber();
        } catch (IOException ex) {
        }

        if (card != null) {
            if (card.equals(txtCardNumber.getText())) {
                return;
            }
            Barcode bar = new Barcode(card);
            String cardCode = bar.getBarCode();

            //Check if the card number is in retired cards table
            if (CardDataLogic.isCardRetired(cardCode)) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.cardRetired"), (Stage) apAnchor.getScene().getWindow(), cardCode, true);
                return;
            }

            //Check if the card number is used anywhere in customers or loyalty cards
            if (customerDataLogic.customerExists(cardCode) || CardDataLogic.isCardPresent(cardCode)) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.cardInuse"), (Stage) apAnchor.getScene().getWindow(), cardCode, true);
                return;
            }

            //test if the card is from the cardblock            
            if (cardCode.startsWith(SystemProperty.LOYALTYSTART) || cardCode.startsWith(SystemProperty.GIFTCARDSTART)) {
                String block = cardCode.startsWith(SystemProperty.LOYALTYSTART) ? "Loyalty" : "Gift";
                Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.loyaltyCardInvalidNumber"), (Stage) apAnchor.getScene().getWindow(), block, true);
                return;
            }
            //Check length of customer number 
            if (cardCode.length() < 5) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.loyaltyCardToShort"), (Stage) apAnchor.getScene().getWindow(), true);
                return;
            }
            //Ensure that card number is only alpha numeric
            if (!cardCode.matches("^[a-zA-Z0-9]+$")) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.loyaltyCardInvalidChars"), (Stage) apAnchor.getScene().getWindow(), true);
                return;
            }
            txtCardNumber.setText(cardCode);
            dirty.setValue(true);
        }
    }

    private void populateCustomerFields() {
        APIcall = true;
        customerInfo = mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
        paneRadio.setVisible(false);
        selectedCustomer = customerDataLogic.getCustomerById(customerInfo.getId());

        accountType.selectToggle((selectedCustomer.getCustomerType().equalsIgnoreCase("account")) ? btnAccount : btnLoyalty);

        setLayout();

        //get customer type
        txtAccountName.setText(selectedCustomer.getName());
        txtAccountNo.setText(selectedCustomer.getAccountNumber());
        txtCardNumber.setText(selectedCustomer.getCustomerCard());
        txtDiscount.setText(localeString(selectedCustomer.getCustomerDiscount() * 100));
        tswtAccountActive.setSelected(selectedCustomer.isActiveCustomer());
        btnClear.setDisable(!selectedCustomer.isActiveCustomer());
        btnAssign.setDisable(!selectedCustomer.isActiveCustomer());
        btnLoyaltyAssign.setDisable(!selectedCustomer.isActiveCustomer());
        tswtMarketing.setSelected(selectedCustomer.isMarketable());
        txtCreditLimit.setText(localeString(selectedCustomer.getCreditLimit()));
        txtCurrentCredit.setText(localeString(selectedCustomer.getCurrentDebt()));
        txtLastDate.setText(Formats.DATE.formatValue(selectedCustomer.getCurDate()));
        imageEd.setImage(selectedCustomer.getImage());
        tswtEnableLoyalty.setSelected(selectedCustomer.isLoyaltyenabled());
        txtAddressLine1.setText(selectedCustomer.getAddress());
        txtAddressLine2.setText(selectedCustomer.getAddress2());
        txtCity.setText(selectedCustomer.getCity());
        txtPostcode.setText(selectedCustomer.getPostal());
        txtTelephone.setText(selectedCustomer.getPhone());
        txtMobile.setText(selectedCustomer.getMobile());
        txtFax.setText(selectedCustomer.getFax());
        txtEmail.setText(selectedCustomer.getEmail());

        if (selectedCustomer.getDob() == null) {
            dob.setValue(null);
        } else {
            dob.setValue(selectedCustomer.getDob().toInstant().atZone(defaultZoneId).toLocalDate());
        }

        txtComments.setText(selectedCustomer.getNotes());
        txtFirstName.setText(selectedCustomer.getFirstName());
        txtSurname.setText(selectedCustomer.getLastName());
        txtLoyaltyCardNumber.setText((selectedCustomer.getLoyaltyCardNumber()) == null ? "" : selectedCustomer.getLoyaltyCardNumber());
        loyaltyCardid = selectedCustomer.getLoyaltyCardId();

        lblPanelName.setText(selectedCustomer.getName() + "  (" + ((RadioButton) accountType.getSelectedToggle()).getText() + ")");
        // populateTransactionTable(new ArrayList(customerDataLogic.getCustomersTransactionList(selectedCustomer.getId())));

        dpTransactions.setValue(LocalDate.of(dateFrom.getYear(), dateFrom.getMonth(), dateFrom.getDayOfMonth()));
        dpLoyalty.setValue(LocalDate.of(dateFrom.getYear(), dateFrom.getMonth(), dateFrom.getDayOfMonth()));
        populateTransactionTables();
        // populateLoyaltyTransactions(new ArrayList(customerDataLogic.getCustomersLoyaltyTransactionList(selectedCustomer.getId())));
        //populateLoyaltyTransactions();

        tswtTaxExempt.setSelected(selectedCustomer.isTaxExempt());
        if (selectedCustomer.getReviewDate() != null) {
            reviewDate.setValue(selectedCustomer.getReviewDate().toInstant().atZone(defaultZoneId).toLocalDate());
        } else {
            reviewDate.setValue(LocalDate.now());
        }
        setTaxExemptVisability();

        dirty.setValue(false);
        APIcall = false;
    }

    @Override
    public void addTableRow(Object o) {
        CustomerInfo c = (CustomerInfo) o;
        customerData.add(new CustomerInfoTable(c.getId(), c.getName(), c.getAccountNumber(), c.isTaxExempt(), c.getReviewDate(), c.isActiveCustomer(),
                c.isMarketable(), c.getEmail(), c.isLoyaltyenabled(), c.isAccount(), c.getSearchStr()));
        lblSeletedTitle.setText(LocalResource.getString("lbl.customers") + " :- " + mainTable.getItems().size() + " records");
        lblPanelName.setText(c.getName());
        mainTable.getSelectionModel().select(mainTable.getItems().size() - 1);
        mainTable.scrollTo(mainTable.getItems().size() - 1);
    }

    @Override
    public void deleteRecord() {
        CustomerInfoTable customer = (CustomerInfoTable) mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
        selectedCustomer = customerDataLogic.getCustomerById(customer.getId());
        if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionDelete"),
                (Stage) apAnchor.getScene().getWindow(), selectedCustomer.getName(), true) == 0) {
            try {
                customerDataLogic.removeCustomer(selectedCustomer.getId(), selectedCustomer.getSiteguid());
                resetFields();
                populateMainTable();
            } catch (BasicException e) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.deleteFailedContext"), (Stage) apAnchor.getScene().getWindow(), true);
            }
        }
    }

    @Override
    public void mainTableListener() {
        mainTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                mainTable.requestFocus();
                mainTable.getFocusModel().focus(mainTable.getSelectionModel().getSelectedIndex());
                populateCustomerFields();
                selectedRow = mainTable.getSelectionModel().getSelectedIndex();
            } else {
                lblPanelName.setText("");
            }
        });
    }

    @Override
    public void newRecord() {
        resetFields();
        lblPanelName.setText(LocalResource.getString("lbl.newRecord"));
        selectedCustomer = new CustomerInfo();
        tpDataPane.getSelectionModel().selectFirst();
        dirty.setValue(false);
        actionButtons.disableForNewRecord(mainTable);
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
        customerData = customerDataLogic.getCustomersForTableView(localGuid);
        filteredList = new FilteredList<>(customerData, t -> true);
        mainTable.getSortOrder().clear();
        mainTable.getSelectionModel().selectFirst();
        updateTable(0);
        actionButtons.enableAfterNewRecord(mainTable);
        dirty.setValue(false);
    }

    @Override
    public void resetFields() {
        btnAccount.setSelected(true);
        paneRadio.setVisible(SystemProperty.LOYALTYENABLED);

        setLayout();
        txtAccountName.setText("");
        txtAccountNo.setText("");
        txtCardNumber.setText("");
        txtDiscount.setText(localeString("0.00"));
        tswtAccountActive.setSelected(true);
        tswtMarketing.setSelected(false);
        txtCreditLimit.setText(localeString("0.00"));
        txtCurrentCredit.setText(localeString("0.00"));
        txtLastDate.setText("");
        imageEd.setImage(null);
        tswtEnableLoyalty.setSelected(false);
        txtAddressLine1.setText("");
        txtAddressLine2.setText("");
        txtCity.setText("");
        txtPostcode.setText("");
        txtTelephone.setText("");
        txtMobile.setText("");
        txtFax.setText("");
        txtEmail.setText("");
        dob.setValue(null);
        txtComments.setText("");
        txtFirstName.setText("");
        txtSurname.setText("");
        txtLoyaltyCardNumber.setText("");
        loyaltyCardid = null;
        tswtEnableLoyalty.setDisable(true);
        selectedCustomer = new CustomerInfo();
        tswtTaxExempt.setSelected(false);
        reviewDate.setValue(LocalDate.now());

        dirty.setValue(false);
    }

    @Override
    public Boolean saveRecord() {
        customerDataLogic.setStage(actionButtons);

        //Create fields for compulsory fields
        fields = new ArrayList<>();
        fields.add(new FieldChecks(txtAccountName, "No 'Name' data entered. \n", 2, "'Name' is too short (min 2 chars). \n"));
        if (btnLoyalty.isSelected()) {
            fields.add(new FieldChecks(txtLoyaltyCardNumber, "No 'Loyalty Card Number' data entered. \n", 8, "'Loyalty Card Number' is too short (min 8 chars). \n"));
        } else {
            fields.add(new FieldChecks(txtAccountNo, "No 'Account Number' data entered. \n", 3, "'Account Number' is too short (min 3 chars). \n"));
            entries.put("taxid", "Account number is already in use. \n");
        }

        if (!checkCompulsoryFields(fields, (Stage) apAnchor.getScene().getWindow())) {
            return false;
        }

        List<KeyedData> results = null;
        Object[] customer = new Object[30];
        try {
            if (txtAccountName.getText().length() < 3) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.nameLength"), (Stage) apAnchor.getScene().getWindow(), true);
                return null;
            }

            if (btnAccount.isSelected()) {
                customer[1] = "account";
                customer[25] = tswtEnableLoyalty.isSelected();
                customer[3] = txtAccountNo.getText().isEmpty() ? null : txtAccountNo.getText();
            } else {
                customer[1] = "loyalty";
                customer[25] = true;
                customer[3] = txtAccountNo.getText().isEmpty() ? txtLoyaltyCardNumber.getText() : txtAccountNo.getText();
            }

            customer[2] = txtAccountName.getText();
            customer[4] = txtCardNumber.getText();
            customer[5] = parseLocaleString(txtCreditLimit.getText());
            customer[6] = txtAddressLine1.getText();
            customer[7] = txtAddressLine2.getText();
            customer[8] = txtPostcode.getText();
            customer[9] = txtCity.getText();
            customer[10] = txtFirstName.getText();
            customer[11] = txtSurname.getText();
            customer[12] = txtEmail.getText();
            customer[13] = txtTelephone.getText();
            customer[14] = txtMobile.getText();
            customer[15] = txtFax.getText();
            customer[16] = txtComments.getText();
            customer[17] = tswtAccountActive.isSelected();
            customer[18] = Formats.TIMESTAMP.parseValue(txtLastDate.getText());
            customer[19] = parseLocaleString(txtCurrentCredit.getText());
            customer[20] = imageEd.getImage();
            customer[21] = parseLocaleString(txtDiscount.getText()) / 100;
            if (dob.getValue() != null) {
                customer[22] = java.sql.Date.valueOf(dob.getValue());
            }
            customer[23] = loyaltyCardid;
            customer[24] = txtLoyaltyCardNumber.getText();
            customer[26] = tswtMarketing.isSelected();
            customer[27] = tswtTaxExempt.isSelected();
            if (tswtTaxExempt.isSelected()) {
                customer[28] = java.sql.Date.valueOf(reviewDate.getValue());
            } else {
                customer[28] = null;
            }

            customer[29] = localGuid;

        } catch (BasicException ex) {
            System.out.println("error");
        }

        if (selectedCustomer == null || selectedCustomer.getId() == null) {
            //Create new customer record
            String id = UUID.randomUUID().toString();
            customer[0] = id;

            if (btnLoyalty.isSelected()) {
                results = customerDataLogic.getCustomerLoyaltyFieldChecks(txtAccountName.getText(), txtLoyaltyCardNumber.getText(), (String) customer[0]);
            } else {
                results = customerDataLogic.getCustomerFieldChecks(txtAccountName.getText(), txtAccountNo.getText(), (String) customer[0]);
            }
//            if (!checkForDuplicateEntries(results, entries)) {
//                return false;
//            }

            try {
                customerDataLogic.customerInsert(customer);
                dirty.setValue(false);
                addTableRow(customerDataLogic.getCustomerById(id));
            } catch (BasicException e) {
                Dialogs.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.saveFailed"), (Stage) apAnchor.getScene().getWindow(), true);
                return false;
            }
            refreshRecords();
            dirty.setValue(false);
        } else {
            //Update customer record
            customer[0] = selectedCustomer.getId();
            results = customerDataLogic.getCustomerFieldChecks(txtAccountName.getText(), txtAccountNo.getText(), (String) customer[0]);
            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }

            try {
                customerDataLogic.customerUpdate(customer);
            } catch (BasicException ex) {
                Logger.getLogger(CustomerController.class.getName()).log(Level.SEVERE, null, ex);
            }
            dirty.setValue(false);
            updateRow(mainTable.getSelectionModel().getSelectedIndex(), customerDataLogic.getCustomerById(selectedCustomer.getId()));
            selectedRow = mainTable.getSelectionModel().getSelectedIndex();
        }
        return false;
    }

    @Override
    public void searchRecords() {

        td = createTextDialog(actionButtons, "txtDialog.searchCustomers");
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
            if (customerDataLogic.getCustomersByValueSearch(searchStr.substring(1), localGuid) != null) {
                search = customerDataLogic.getCustomersByValueSearch(searchStr.substring(1), localGuid);
                filteredList = new FilteredList<>(search, t -> true);
            } else {
                filteredList = new FilteredList<>(search, t -> false);
            }
            updateTable(0);
            return;
        }

        Map<String, String> optionsMap = new LinkedHashMap<>();
        optionsMap.put("maxdebt", "maxdebt");
        optionsMap.put("credit", "maxdebt");
        optionsMap.put("balance", "curdebt");
        optionsMap.put("limit", "maxdebt");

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
                search = customerDataLogic.getCustomersByValueSearch(optionsMap.get(option) + operator + sb.toString().trim(), localGuid);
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
                ObservableList<CustomerInfoTable> search = mainTable.getItems();
                filteredList = new FilteredList<>(search,
                        t -> StringUtils.containsIgnoreCase(t.getSearchStr(), searchStr)
                );
                updateTable(0);
            }
        } else {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.searchParserError"), (Stage) apAnchor.getScene().getWindow(), true);
        }
    }

    @Override
    public void updateRow(Integer newRow, Object o) {
        CustomerInfo c = (CustomerInfo) o;
        ObservableList<CustomerInfoTable> tempList = FXCollections.observableArrayList();
        filteredList.forEach(f -> {
            if (f.getId().equals(c.getId())) {
                tempList.add(new CustomerInfoTable(c.getId(), c.getName(), c.getAccountNumber(), c.isTaxExempt(), c.getReviewDate(), c.isActiveCustomer(),
                        c.isMarketable(), c.getEmail(), c.isLoyaltyenabled(), c.isAccount(), c.getSearchStr()));
            } else {
                tempList.add(f);
            }
        });
        filteredList = new FilteredList<>(tempList, t -> true);
        updateTable(newRow);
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
        filteredList = new FilteredList<>(customerData, t -> true);
        sortedData = new SortedList<>(filteredList);
        sortedData.comparatorProperty().bind(mainTable.comparatorProperty());
        mainTable.setItems(sortedData);
        lblSeletedTitle.setText(LocalResource.getString("lbl.customers") + " :- " + mainTable.getItems().size() + " records");
        mainTable.requestFocus();
        mainTable.getSelectionModel().select(0);
        mainTable.getFocusModel().focus(0);
    }

    @Override
    public void clearSearchResults() {
        filteredList = new FilteredList<>(customerData, t -> true);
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
        lblSeletedTitle.setText(LocalResource.getString("lbl.customers") + " :- " + mainTable.getItems().size() + " records");
    }

    @Override
    public void cancelEdit() {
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
