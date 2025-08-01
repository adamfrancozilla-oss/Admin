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

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import uk.chromis.jasperviewer.JRViewerController;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import static java.util.Arrays.asList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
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
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Callback;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.design.JRDesignQuery;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import org.apache.commons.lang.StringUtils;
import uk.chromis.custom.toggleswitch.ToggleSwitch;
import uk.chromis.administration.DatabaseLogic;
import uk.chromis.administration.base.BasePanelController;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.base.FieldChecks;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.main.Start;
import uk.chromis.administration.products.ProductDataLogic;
import uk.chromis.basic.BasicException;
import uk.chromis.administration.KeyedData;
import uk.chromis.data.loader.ConnectionFactory;
import uk.chromis.data.loader.SentenceExec;
import uk.chromis.format.Formats;
import uk.chromis.globals.SystemProperty;
import uk.chromis.pos.forms.LocalResource;

public class SupplierController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public Button btnCreateOrder;
    public Label lblPanelName, lblSeletedTitle;
    public ToggleSwitch tswtActive;
    public TabPane tpDataPane;
    public HBox mainBox;

    public ComboBox orderStatus;

    public Tab supplierMain, supplierDetails, supplierProducts, supplierOrders;

    public TableView<SuppliedProductInfo> productsTable = new TableView<>();
    public TableView<SupplierInfoTable> mainTable = new TableView<>();
    public TableView<SupplierPOInfo> ordersTable = new TableView<>();
    public TextArea txtComments;
    public TextField txtAccountNo, txtAddressLine1, txtAddressLine2, txtCity, txtContactName, txtCreditLimit, txtCreditTerms, txtEmail;
    public TextField txtFax, txtMobile, txtPostcode, txtSupplierName, txtTelephone, txtWebsite;

    public TableColumn suppliername, accountnumber, address1, city, postcode, creditlimit, phone, contactname;
    public TableColumn productName, supplierCode, uomfactor, uomdescription, order, orderQty, packcost;
    public TableColumn ponumber, orderdate, user, status, receiveddate, invoiceno, total, shipping;

    public HBox hbox;
    public StackPane spane;

    protected SentenceExec updateRecord;
    protected SentenceExec insertRecord;
    protected SentenceExec insertOrder;

    private List<SupplierInfo> suppliers;
    private SupplierInfo selectedSupplier = null;
    private SupplierInfoTable supplierInfo;

    private final SupplierDataLogic supplierDataLogic = new SupplierDataLogic();
    private final ProductDataLogic productDataLogic = new ProductDataLogic();

    private ObservableList<SuppliedProductInfo> suppliedProductsData = FXCollections.observableArrayList();
    private ObservableList<SupplierInfoTable> supplierData = FXCollections.observableArrayList();
    private ObservableList<SupplierPOInfo> orderData = FXCollections.observableArrayList();

    private List<SuppliedProductInfo> products;

    private HashMap<String, String> entries;
    private List<FieldChecks> fields;
    private Button btnReset;

    private ObservableList<SupplierInfoTable> searchSupplier = FXCollections.observableArrayList();
    private FilteredList<SupplierInfoTable> filteredListSupplier;
    private SortedList<SupplierInfoTable> sortedDataSupplier;

    private ObservableList<SuppliedProductInfo> searchProducts = FXCollections.observableArrayList();
    private FilteredList<SuppliedProductInfo> filteredListProducts;
    private SortedList<SuppliedProductInfo> sortedDataProducts;

    private ObservableList<SupplierPOInfo> searchOrders = FXCollections.observableArrayList();
    private FilteredList<SupplierPOInfo> filteredListOrders;
    private SortedList<SupplierPOInfo> sortedDataOrders;

    @Override
    public void reloadData() {
        orderStatus.setValue("All");
        suppliedProductsData = supplierDataLogic.getAllSuppliedProducts(localGuid);
        filteredListProducts = new FilteredList<>(suppliedProductsData, t -> t.getSupplierId().equals(selectedSupplier.getId()));
        sortedDataProducts = new SortedList<>(filteredListProducts);
        sortedDataProducts.comparatorProperty().bind(productsTable.comparatorProperty());
        productsTable.setItems(sortedDataProducts);
        clearSearchResults();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        //lock width & height to internal anchor
        apAnchor.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
        apAnchor.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(25));

        hbox.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(400));
        spane.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(435));
        ordersTable.prefHeightProperty().bind(hbox.heightProperty().subtract(10));
        productsTable.prefHeightProperty().bind(hbox.heightProperty().subtract(10));
        mainTable.prefHeightProperty().bind(hbox.heightProperty().subtract(10));

        apAnchor.getChildren().add(actionButtons);
        actionButtons.addButtonListener(mainTable, this);
        actionButtons.addButtonListener(productsTable, this);
        actionButtons.addButtonListener(ordersTable, this);

        lblPanelName.setText("");

        //Create entries for duplicate checks
        entries = new HashMap<>();
        entries.put("suppliername", "Supplier name already exists \n");

        //Create fields for compulsory fields
        fields = new ArrayList<>();
        fields.add(new FieldChecks(txtSupplierName, "No 'Supplier Name' data entered.  \n"));
        fields.add(new FieldChecks(txtAccountNo, "No 'Supplier Account' data entered.  \n"));

        buildSupplierTable();
        buildProductsTable();
        buildOrdersTable();
        spane.getChildren().clear();
        spane.getChildren().add(mainTable);
        ordersTable.setVisible(false);
        productsTable.setVisible(false);

        setTextListener(txtSupplierName);
        setTextListener(txtAddressLine1);
        setTextListener(txtAddressLine2);
        setTextListener(txtCity);
        setTextListener(txtPostcode);
        setTextListener(txtAccountNo);
        setToggleListener(tswtActive);
        setTextListener(txtCreditTerms);
        setTextListener(txtContactName);
        setTextListener(txtEmail);
        setTextListener(txtWebsite);

        enableNumericWithDecimal(txtCreditLimit);

        enableTelephoneNumber(txtTelephone);
        enableTelephoneNumber(txtMobile);
        enableTelephoneNumber(txtFax);

//        productsSupplier.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, suppliername from suppliers order by suppliername")));
//        ordersSupplier.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, suppliername from suppliers order by suppliername")));
//        productsSupplier.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
//            suppliedProductsData.forEach(t -> {
//                t.restoreStockLevel();
//                t.setSelected(false);
//            });
//            populateProductTable();
//        });
        suppliedProductsData = supplierDataLogic.getAllSuppliedProducts(localGuid);

        txtComments.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            dirty.setValue(true);
        }
        );

        tpDataPane.getSelectionModel().selectedItemProperty().addListener((ov, oldTab, newTab) -> {
            switch (newTab.getId()) {
                case "supplierProducts":
                    hbox.setLayoutY(215);
                    spane.getChildren().clear();
                    spane.getChildren().add(productsTable);
                    ordersTable.setVisible(false);
                    productsTable.setVisible(true);
                    hbox.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(225));
                    spane.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(250));
                    populateProductTable();
                    actionButtons.disableBtn(actionButtons.btnRefresh);
                    break;
                case "supplierOrders":
                    hbox.setLayoutY(215);
                    spane.getChildren().clear();
                    spane.getChildren().add(ordersTable);
                    ordersTable.setVisible(true);
                    productsTable.setVisible(false);
                    hbox.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(225));
                    spane.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(250));
                    actionButtons.disableBtn(actionButtons.btnRefresh);
                    if (selectedSupplier != null) {
                        orderData = supplierDataLogic.getSupplierOrders(selectedSupplier.getId());
                    }
                    populateOrderRows();
                    break;
                case "supplierDetails":
                case "supplierMain":
                    hbox.setLayoutY(400);
                    spane.getChildren().clear();
                    spane.getChildren().add(mainTable);
                    ordersTable.setVisible(false);
                    productsTable.setVisible(false);
                    hbox.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(400));
                    spane.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(435));
                    actionButtons.enableBtn(actionButtons.btnRefresh);
                    break;
            }
        });

        orderStatus.valueProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue ov, String t, String t1) {
                populateOrderRows();
            }
        });

        addDirtyListener();

        populateSupplierTable();

        orderStatus.getItems().add("All");
        orderStatus.getItems().add("Cancelled");
        orderStatus.getItems().add("Pending");
        orderStatus.getItems().add("Received");
        orderStatus.getItems().add("Received-Part order");
        orderStatus.setValue("All");

        dirty.setValue(false);

    }

    private void buildOrdersTable() {
        ponumber.setCellValueFactory(new PropertyValueFactory<>("ponumber"));
        orderdate.setCellValueFactory(new PropertyValueFactory<>("orderdate"));
        user.setCellValueFactory(new PropertyValueFactory<>("user"));
        status.setCellValueFactory(new PropertyValueFactory<>("status"));
        receiveddate.setCellValueFactory(new PropertyValueFactory<>("receiveddate"));
        invoiceno.setCellValueFactory(new PropertyValueFactory<>("invoiceno"));

        total.setCellFactory((tableColumn) -> {
            return new TableCell<SupplierPOInfo, String>() {
                @Override
                protected void updateItem(String text, boolean empty) {
                    if (!empty) {
                        setText(localeString(getTableView().getItems().get(indexProperty().getValue()).getTotal()));
                    } else {
                        setText("");
                    }
                }
            };
        });

        shipping.setCellFactory((tableColumn) -> {
            return new TableCell<SupplierPOInfo, String>() {
                @Override
                protected void updateItem(String text, boolean empty) {
                    if (!empty) {
                        setText(localeString(getTableView().getItems().get(indexProperty().getValue()).getShipping()));
                    } else {
                        setText("");
                    }
                }
            };
        });

        ordersTable.setItems(orderData);

        ordersTable.setRowFactory(
                new Callback<TableView<SupplierPOInfo>, TableRow<SupplierPOInfo>>() {
            @Override
            public TableRow<SupplierPOInfo> call(TableView<SupplierPOInfo> tableView) {
                final TableRow<SupplierPOInfo> row = new TableRow<SupplierPOInfo>();
                row.setOnMouseClicked(new EventHandler<MouseEvent>() {
                    @Override
                    public void handle(MouseEvent event) {
                        if (event.getClickCount() == 2 && (!row.isEmpty())) {
                            buildPOReport(ordersTable.getItems().get(ordersTable.getSelectionModel().getSelectedIndex()).getId());
                        }
                    }
                });
                return row;
            }
        });
    }

    private void buildPOReport(String orderId) {
        ResourceBundle bundle = LocalResource.getResource("report_labels");
        if (bundle == null) {
            return;
        }
        HashMap params = new HashMap();
        params.put("REPORT_RESOURCE_BUNDLE", bundle);
        params.put("DATEFORMAT", SystemProperty.DATE);
        params.put("REPORT_LOCALE", new Locale(SystemProperty.USERLANGUAGE, SystemProperty.USERCOUNTRY));
        String reportsFileLocation = System.getProperty("user.dir") + "/reports/mysql/";

        try {
            InputStream receiptReportStream = new FileInputStream(new File(reportsFileLocation + "purchaseorder.jrxml"));
            JasperDesign jd = JRXmlLoader.load(receiptReportStream);
            JRDesignQuery query = new JRDesignQuery();
            query.setText("select s.orderdate, s.ponumber, s.name as deliveryname, s.addressline1,"
                    + " s.addressline2, s.addressline3, s.postcode, s.user, s.phone, s.shipping,s.comments,"
                    + " (select uservalue from companydetails where constant ='name') as companyname,"
                    + " (select uservalue from companydetails where constant ='addressline1') as companyaddrline1,"
                    + " (select uservalue from companydetails where constant ='addressline2') as companyaddrline2,"
                    + " (select uservalue from companydetails where constant ='addressline3') as companyaddrline3,"
                    + " (select uservalue from companydetails where constant ='postcode') as companypostcode,"
                    + " (select uservalue from companydetails where constant ='phonenumber') as companyphone,"
                    + " (select suppliername from suppliers where id = s.supplierid) as suppliername,"
                    + " (select address1 from suppliers where id = s.supplierid) as supplieraddrline1,"
                    + " (select address2 from suppliers where id = s.supplierid) as supplieraddrline2,"
                    + " (select city from suppliers where id = s.supplierid) as supplieraddrline3,"
                    + " (select postcode from suppliers where id = s.supplierid) as supplierpostcode,"
                    + " l.qty, l.stockcode, l.uomdescription, l.productname, l.packcost, l.taxrate, s.status"
                    + " from supplierorders as s "
                    + " join supplierorderlines as l on s.id = l.orderid "
                    + " where s.id = '"
                    + orderId
                    + "' order by lineno ");

            jd.setQuery(query);
            JasperReport jr = JasperCompileManager.compileReport(jd);
            JasperPrint jp = JasperFillManager.fillReport(jr, params, ConnectionFactory.getInstance().getConnection());

            JRViewerController jasperControl = null;

            try {
                Stage showStage = new Stage();
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/uk/chromis/jasperviewer/JasperViewer.fxml"), LocalResource.resources);

                jasperControl = new JRViewerController();
                loader.setController(jasperControl);
                Scene scene = new Scene(loader.load(), 900, 800);
                scene.getStylesheets().add(LocalResource.cssResource);
                showStage.setScene(scene);
                showStage.initStyle(StageStyle.UNDECORATED);
                showStage.initModality(Modality.APPLICATION_MODAL);
                Stage current = (Stage) apAnchor.getScene().getWindow();
                showStage.setX(current.getX() + (current.getWidth() / 2) - 450);
                showStage.setY(current.getY() + (current.getHeight() / 2) - 400);
                showStage.setMinWidth(816);

                jasperControl.setJasperPrint(jp);
                jasperControl.show();
                showStage.showAndWait();
            } catch (Exception ex) {
                ex.printStackTrace();
            }

        } catch (JRException ex) {
            Logger.getLogger(SupplierController.class.getName()).log(Level.SEVERE, null, ex);
        } catch (FileNotFoundException ex) {
            Logger.getLogger(SupplierController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void buildProductsTable() {
        productName.setCellValueFactory(new PropertyValueFactory<>("productName"));
        supplierCode.setCellValueFactory(new PropertyValueFactory<>("supplierCode"));
        uomdescription.setCellValueFactory(new PropertyValueFactory<>("uomdescription"));
        order.setCellValueFactory(new PropertyValueFactory<>("order"));
        orderQty.setCellValueFactory(new PropertyValueFactory<>("orderQty"));
        packcost.setCellValueFactory(new PropertyValueFactory<>("packCost"));

        uomfactor.setCellFactory((tableColumn) -> {
            return new TableCell<SuppliedProductInfo, String>() {
                @Override
                protected void updateItem(String text, boolean empty) {
                    if (!empty) {
                        setText(localeString(getTableView().getItems().get(indexProperty().getValue()).getUomFactor()));
                    } else {
                        setText("");
                    }
                }
            };
        });

        productsTable.setItems(suppliedProductsData);
    }

    private void buildSupplierTable() {
        suppliername.setCellValueFactory(new PropertyValueFactory<>("suppliername"));
        accountnumber.setCellValueFactory(new PropertyValueFactory<>("accountnumber"));
        address1.setCellValueFactory(new PropertyValueFactory<>("address1"));
        city.setCellValueFactory(new PropertyValueFactory<>("city"));
        postcode.setCellValueFactory(new PropertyValueFactory<>("postcode"));
        phone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        contactname.setCellValueFactory(new PropertyValueFactory<>("contactname"));
        creditlimit.setCellValueFactory(new PropertyValueFactory<>("creditlimit"));
        creditlimit.setCellFactory(tc -> new TableCell<SupplierInfoTable, Double>() {
            @Override
            protected void updateItem(Double creditlimit, boolean empty) {
                super.updateItem(creditlimit, empty);
                if (empty) {
                    setText(null);
                } else {
                    setText(localeString(creditlimit));
                }
            }
        });

        mainTable.setItems(supplierData);

        mainTableListener();

    }

    public void createOrder() {
        Boolean placeOrder = false;
        for (Object b : productsTable.getItems()) {
            SuppliedProductInfo item = (SuppliedProductInfo) b;
            if (item.getOrderProduct()) {
                placeOrder = true;
            }
        }
        if (!placeOrder) {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.orderCreateFailed"), (Stage) apAnchor.getScene().getWindow(), true);
            return;
        }

        SupplierOrderController supplierOrder;
        try {
            Stage showStage = new Stage();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uk/chromis/administration/suppliers/supplierOrder.fxml"), LocalResource.resources);

            supplierOrder = new SupplierOrderController();
            loader.setController(supplierOrder);
            Scene scene = new Scene(loader.load(), 780, 400);
            scene.getStylesheets().add(LocalResource.cssResource);
            showStage.setScene(scene);
            showStage.initStyle(StageStyle.UNDECORATED);
            showStage.initModality(Modality.APPLICATION_MODAL);
            Stage current = (Stage) apAnchor.getScene().getWindow();
            showStage.setX(current.getX() + (current.getWidth() / 2) - 400);
            showStage.setY(current.getY() + (current.getHeight() / 2) - 375);

            showStage.showAndWait();

            List<OrderLineInfo> orderLines = new ArrayList<>();
            String orderId = null;
            if (supplierOrder.getResult() == 0) {
                Object[] po = supplierOrder.getPurchaseOrder();
                try {
                    orderId = UUID.randomUUID().toString();
                    Integer lineno = 1;
                    insertOrder = supplierDataLogic.supplierOrderInsert();
                    for (Object b : productsTable.getItems()) {
                        SuppliedProductInfo item = (SuppliedProductInfo) b;
                        if (item.getOrderProduct()) {
                            orderLines.add(new OrderLineInfo(UUID.randomUUID().toString(), lineno, item.getSupplierCode(), orderId, item.getProductId(),
                                    item.getProductName(), productDataLogic.getUomFactor(item.getUomId()), productDataLogic.getUOMDescription(item.getUomId()),
                                    item.getQty(), item.getCost(), item.getTaxRate(), localGuid));
                            lineno++;
                        }
                    }

                    insertOrder.exec(new Object[]{orderId, selectedSupplier.getId(), po[0], Start.getActiveUserId(), po[1], po[2], po[3], po[4], po[5], po[6], po[7], po[8], "Pending", orderLines});
                    productsTable.getItems().forEach(b -> {
                        SuppliedProductInfo item = (SuppliedProductInfo) b;
                        if (item.getOrderProduct()) {
                            item.resetOrderQty();
                            item.setOrder(false);
                        }
                    });

                    SupplierPOInfo newOrder = supplierDataLogic.getSupplierOrderById(orderId);
                    orderData.add(new SupplierPOInfo(newOrder.getId(), newOrder.getSupplierId(), newOrder.getPoNumber(), newOrder.getOrderDate(), newOrder.getUser(),
                            newOrder.getStatus(), newOrder.getReceivedDate(), newOrder.getInvoiceNo(), newOrder.getShipping(), newOrder.getTotal(), newOrder.getSupplierName()));

                } catch (BasicException ex) {
                    Logger.getLogger(SupplierController.class.getName()).log(Level.SEVERE, null, ex);
                    return;
                }
                buildPOReport(orderId);
            } else {
                Object[] po = supplierOrder.getPurchaseOrder();
                try {
                    supplierDataLogic.setPoNumber(((Integer) po[9]) - 1);
                } catch (BasicException ex) {
                    Logger.getLogger(SupplierController.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }

    }

    private void populateOrderRows() {
        if (orderStatus.getValue().toString().equalsIgnoreCase("All")) {
            filteredListOrders = new FilteredList<>(orderData, t -> true);
        } else {
            filteredListOrders = new FilteredList<>(orderData, t -> t.getStatus().equalsIgnoreCase(orderStatus.getValue().toString()));
        }

        updateOrdersTable();
    }

    private void populateProductTable() {

        if (selectedSupplier == null) {
            return;
        }
        filteredListProducts = new FilteredList<>(suppliedProductsData, t -> t.getSupplierId().equals(selectedSupplier.getId()));

        // filteredListProducts = new FilteredList<>(suppliedProductsData, t -> t.getSupplierId().equals(productsSupplier.getSelectedKey()));
        updateProductsTable();
    }

    public void populateSupplierFields() {
        supplierInfo = mainTable.getItems().get((mainTable.getSelectionModel().getSelectedIndex() == -1) ? 0 : mainTable.getSelectionModel().getSelectedIndex());

        selectedSupplier = supplierDataLogic.getSupplierInfo(supplierInfo.getId());
        lblPanelName.setText(selectedSupplier.getSuppliername());
        txtSupplierName.setText(selectedSupplier.getSuppliername());
        txtAddressLine1.setText(selectedSupplier.getAddress1());
        txtAddressLine2.setText(selectedSupplier.getAddress2());
        txtCity.setText(selectedSupplier.getCity());
        txtPostcode.setText(selectedSupplier.getPostcode());
        txtTelephone.setText(selectedSupplier.getPhone());
        txtMobile.setText(selectedSupplier.getMobile());
        txtFax.setText(selectedSupplier.getFax());
        txtAccountNo.setText(selectedSupplier.getAccountnumber());
        tswtActive.setSelected(selectedSupplier.getAccountactive());
        txtCreditLimit.setText(localeString(selectedSupplier.getCreditlimit()));
        txtCreditTerms.setText(selectedSupplier.getCreditterms());
        txtContactName.setText(selectedSupplier.getContactname());
        txtEmail.setText(selectedSupplier.getEmail());
        txtWebsite.setText(selectedSupplier.getWebsite());
        txtComments.setText(Formats.BYTEA.formatValue(selectedSupplier.getComments()));

//        populateProductTable();
//        populateOrderRows();
        lblPanelName.setText(selectedSupplier.getSuppliername());
        dirty.setValue(false);
        actionButtons.enableAfterNewRecord(mainTable);
    }

    public void populateSupplierTable() {
        supplierData = supplierDataLogic.getSuppliersForTableView(localGuid);
        filteredListSupplier = new FilteredList<>(supplierData, t -> true);
        updateTable(0);
    }

    @Override
    public void addTableRow(Object o) {
        SupplierInfo p = (SupplierInfo) o;
        supplierData.add(new SupplierInfoTable(p.getId(), p.getSuppliername(), p.getAccountnumber(), p.address1, p.getCity(), p.getCity(), p.getPhone(),
                p.getCreditlimit(), p.getContactname()));
        lblSeletedTitle.setText(LocalResource.getString("lbl.uomTitle") + " :- " + mainTable.getItems().size() + " records");
        lblPanelName.setText(p.getSuppliername());
        mainTable.getSelectionModel().select(mainTable.getItems().size() - 1);
        mainTable.scrollTo(mainTable.getItems().size() - 1);
    }

    @Override
    public void deleteRecord() {
        SupplierInfoTable product = (SupplierInfoTable) mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
        selectedSupplier = supplierDataLogic.getSupplierInfo(product.getId());

        if (DatabaseLogic.getInstance().getExists("select count(*) from supplierorders where supplierid = '" + selectedSupplier.getId() + "'")) {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.deleteFailedContext"), (Stage) apAnchor.getScene().getWindow(), true);
        } else {
            if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionDelete"),
                    (Stage) apAnchor.getScene().getWindow(), selectedSupplier.getSuppliername(), true) == 0) {
                try {
                    supplierDataLogic.removeProductSuppliers(selectedSupplier.getId(), selectedSupplier.getSiteGuid());
                    supplierDataLogic.removeSupplier(selectedSupplier.getId(), selectedSupplier.getSiteGuid());
                    resetFields();
                    populateSupplierTable();
                    lblSeletedTitle.setText(LocalResource.getString("lbl.suppliersTitle") + " :- " + mainTable.getItems().size() + " records");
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
                populateSupplierFields();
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
        selectedSupplier = new SupplierInfo();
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
        populateSupplierTable();
        mainTable.getSelectionModel().selectFirst();
        actionButtons.enableAfterNewRecord(mainTable);
        dirty.setValue(false);
    }

    @Override
    public void resetFields() {
        txtSupplierName.setText("");
        txtAddressLine1.setText("");
        txtAddressLine2.setText("");
        txtCity.setText("");
        txtPostcode.setText("");
        txtTelephone.setText("");
        txtMobile.setText("");
        txtFax.setText("");
        txtAccountNo.setText("");
        tswtActive.setSelected(true);
        txtCreditLimit.setText("0.00");
        txtCreditTerms.setText("");
        txtContactName.setText("");
        txtEmail.setText("");
        txtWebsite.setText("");
        txtComments.setText("");
        selectedSupplier = new SupplierInfo();
        dirty.setValue(false);
    }

    @Override
    public Boolean saveRecord() {
        if (!checkCompulsoryFields(fields, (Stage) apAnchor.getScene().getWindow())) {
            return false;
        }

        Object[] record = new Object[SupplierData.FIELD_COUNT];

        record[SupplierData.INDEX_SUPPLIERNAME] = txtSupplierName.getText();
        record[SupplierData.INDEX_ACCOUNTNUMBER] = txtAccountNo.getText();
        record[SupplierData.INDEX_ADDRESS1] = txtAddressLine1.getText();
        record[SupplierData.INDEX_ADDRESS2] = txtAddressLine2.getText();
        record[SupplierData.INDEX_CITY] = txtCity.getText();
        record[SupplierData.INDEX_POSTCODE] = txtPostcode.getText();
        record[SupplierData.INDEX_EMAIL] = txtEmail.getText();
        record[SupplierData.INDEX_PHONE] = txtTelephone.getText();
        record[SupplierData.INDEX_MOBILE] = txtMobile.getText();
        record[SupplierData.INDEX_FAX] = txtFax.getText();
        record[SupplierData.INDEX_CREDITLIMIT] = parseLocaleString(txtCreditLimit.getText());
        record[SupplierData.INDEX_CREDITTERMS] = txtCreditTerms.getText();
        record[SupplierData.INDEX_WEBSITE] = txtWebsite.getText();
        record[SupplierData.INDEX_CONTACTNAME] = txtContactName.getText();
        record[SupplierData.INDEX_ACCOUNTACTIVE] = tswtActive.isSelected();
        try {
            record[SupplierData.INDEX_COMMENTS] = Formats.BYTEA.parseValue(txtComments.getText());
        } catch (BasicException e) {
            record[SupplierData.INDEX_COMMENTS] = null;
        }
        record[SupplierData.INDEX_SITEGUID] = DatabaseLogic.getInstance().getSiteGUID();

        if (selectedSupplier == null || selectedSupplier.getId() == null) {
            String id = UUID.randomUUID().toString();
            record[SupplierData.INDEX_ID] = id;

            insertRecord = supplierDataLogic.supplierInsert();
            List<KeyedData> results = supplierDataLogic.getSupplierFieldChecks(txtSupplierName.getText(), txtAccountNo.getText(), (String) record[SupplierData.INDEX_ID]);
            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }

            try {
                insertRecord.exec(record);
                dirty.setValue(false);
                addTableRow(supplierDataLogic.getSupplierInfo(id));
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Save Error");
                return false;
            }
            //  refreshRecords();
            dirty.setValue(false);
        } else {
            record[SupplierData.INDEX_ID] = selectedSupplier.getId();
            updateRecord = supplierDataLogic.supplierUpdate();
            List<KeyedData> results = supplierDataLogic.getSupplierFieldChecks(txtSupplierName.getText(), txtAccountNo.getText(), (String) record[SupplierData.INDEX_ID]);

            productsTable.getItems().forEach(p -> {
                SuppliedProductInfo item = (SuppliedProductInfo) p;
                try {
                    supplierDataLogic.updateProductTablePrice(item.getId(), item.getCost());
                } catch (BasicException ex) {
                    Logger.getLogger(SupplierController.class.getName()).log(Level.SEVERE, null, ex);
                }
            });

            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }

            try {
                updateRecord.exec(record);
                dirty.setValue(false);
                updateRow(mainTable.getSelectionModel().getSelectedIndex(), supplierDataLogic.getSupplierInfo(selectedSupplier.getId()));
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

        Pattern p;
        Matcher m;

        td = createTextDialog(actionButtons, "lbl.searchSuppliers");

        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "supplierProducts":
                td = createTextDialog(actionButtons, "txtDialog.searchProducts", 400.0);
                break;
            case "supplierOrders":
                td = createTextDialog(actionButtons, "txtDialog.searchOrders", 400.0);
                break;
            case "supplierDetails":
            case "supplierMain":
                td = createTextDialog(actionButtons, "txtDialog.searchSuppliers");
                break;
        }

        Optional<String> result = td.showAndWait();
        if (result.isPresent()) {
            searchStr = result.get();
            if (searchStr.isBlank()) {
                return;
            }
        } else {
            return;
        }

        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "supplierProducts":
                if (searchStr.startsWith("!") && searchStr.length() > 1) {
                    if (supplierDataLogic.getSupplierProductsByValueSearch(searchStr.substring(1), localGuid) != null) {
                        searchProducts = supplierDataLogic.getSupplierProductsByValueSearch(searchStr.substring(1), localGuid);
                        filteredListProducts = new FilteredList<>(searchProducts, t -> true);
                    } else {
                        filteredListProducts = new FilteredList<>(searchProducts, t -> false);
                    }
                    updateProductsTable();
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

                if (option != null & operator != null) {
                    p = Pattern.compile("^[0-9.]++$");
                    m = p.matcher(sb.toString().trim());
                    if (m.matches()) {
                        resetFields();
                        searchProducts = FXCollections.observableArrayList(new ArrayList(supplierDataLogic.getSupplierProductsByValueSearch(optionsMap.get(option) + operator + sb.toString().trim(), localGuid)));
                        filteredListProducts = new FilteredList<>(searchProducts, t -> true);
                        updateProductsTable();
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
                        ObservableList<SuppliedProductInfo> search = productsTable.getItems();
                        filteredListProducts = new FilteredList<>(search,
                                t -> StringUtils.containsIgnoreCase(t.getProductName(), searchStr)
                                || StringUtils.containsIgnoreCase(t.getProductId(), searchStr)
                        );
                        updateProductsTable();
                    }
                } else {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.searchParserError"), (Stage) apAnchor.getScene().getWindow(), true);
                }

                break;
            case "supplierOrders":
                break;
            case "supplierDetails":
            case "supplierMain":
                p = Pattern.compile("^[A-Za-z0-9-_ /&]++$");
                m = p.matcher(searchStr);
                if (m.matches()) {
                    if (searchStr.length() > 0) {
                        resetFields();
                        searchSupplier = mainTable.getItems();
                        filteredListSupplier = new FilteredList<>(searchSupplier,
                                t -> StringUtils.containsIgnoreCase(t.getSuppliername(), searchStr)
                                || StringUtils.containsIgnoreCase(t.getAccountnumber(), searchStr)
                                || StringUtils.containsIgnoreCase(t.getContactname(), searchStr)
                                || StringUtils.containsIgnoreCase(t.getCity(), searchStr)
                        );
                        updateTable(0);
                    }
                } else {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.searchParserError"), (Stage) apAnchor.getScene().getWindow(), true);
                }
                break;
        }

    }

    @Override
    public void updateRow(Integer row, Object o) {
        SupplierInfo p = (SupplierInfo) o;
        ObservableList<SupplierInfoTable> tempList = FXCollections.observableArrayList();
        filteredListSupplier.forEach(f -> {
            if (f.getId().equals(p.getId())) {
                tempList.add(new SupplierInfoTable(p.getId(), p.getSuppliername(), p.getAccountnumber(), p.address1, p.getCity(), p.getCity(), p.getPhone(),
                        p.getCreditlimit(), p.getContactname()));
            } else {
                tempList.add(f);
            }
        });
        filteredListSupplier = new FilteredList<>(tempList, t -> true);
        updateTable(row);
    }

    @Override
    public void topRow() {
        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "supplierProducts":
                productsTable.getSelectionModel().selectFirst();
                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        productsTable.requestFocus();
                        productsTable.scrollTo(productsTable.getItems().size() - 1);
                    }
                });
                break;
            case "supplierOrders":
                ordersTable.getSelectionModel().selectFirst();
                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        ordersTable.requestFocus();
                        ordersTable.scrollTo(mainTable.getItems().size() - 1);
                    }
                });
                break;
            case "supplierDetails":
            case "supplierMain":
                mainTable.getSelectionModel().selectFirst();
                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        mainTable.requestFocus();
                        mainTable.scrollTo(mainTable.getItems().size() - 1);
                    }
                });
                break;
        }
    }

    @Override
    public void bottomRow() {
        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "supplierProducts":
                productsTable.getSelectionModel().selectLast();
                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        productsTable.requestFocus();
                        productsTable.scrollTo(productsTable.getItems().size() - 1);
                    }
                });
                break;
            case "supplierOrders":
                ordersTable.getSelectionModel().selectLast();
                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        ordersTable.requestFocus();
                        ordersTable.scrollTo(mainTable.getItems().size() - 1);
                    }
                });
                break;
            case "supplierDetails":
            case "supplierMain":
                mainTable.getSelectionModel().selectLast();
                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        mainTable.requestFocus();
                        mainTable.scrollTo(mainTable.getItems().size() - 1);
                    }
                });

                break;
        }
    }

    public void updateProductsTable() {
        sortedDataProducts = new SortedList<>(filteredListProducts);
        sortedDataProducts.comparatorProperty().bind(productsTable.comparatorProperty());
        productsTable.setItems(sortedDataProducts);
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                productsTable.requestFocus();
                productsTable.getSelectionModel().select(0);
                productsTable.getFocusModel().focus(0);
            }
        });
        lblSeletedTitle.setText(LocalResource.getString("lbl.productsTitle") + " :- " + mainTable.getItems().size() + " records");
    }

    @Override
    public void resetFilterLists() {

    }

    @Override
    public void clearSearchResults() {
        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "supplierProducts":
                populateProductTable();
                break;
            case "supplierOrders":
                break;
            case "supplierDetails":
            case "supplierMain":
                populateSupplierTable();
                break;
        }
    }

    public void updateOrdersTable() {
        sortedDataOrders = new SortedList<>(filteredListOrders);
        sortedDataOrders.comparatorProperty().bind(ordersTable.comparatorProperty());
        ordersTable.setItems(sortedDataOrders);
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                ordersTable.requestFocus();
                ordersTable.getSelectionModel().select(0);
                ordersTable.getFocusModel().focus(0);
            }
        });
    }

    @Override
    public void updateTable(Integer row) {
        sortedDataSupplier = new SortedList<>(filteredListSupplier);
        sortedDataSupplier.comparatorProperty().bind(mainTable.comparatorProperty());
        mainTable.setItems(sortedDataSupplier);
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
