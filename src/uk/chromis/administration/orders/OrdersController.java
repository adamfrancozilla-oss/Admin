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
package uk.chromis.administration.orders;

import java.io.*;
import java.net.URL;
import java.util.*;
import java.util.logging.*;
import java.util.regex.*;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.*;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.*;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Callback;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.design.*;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.view.JasperViewer;
import org.apache.commons.lang.StringUtils;
import uk.chromis.administration.DatabaseLogic;
import uk.chromis.administration.base.BasePanelController;
import static uk.chromis.administration.base.BasePanelController.*;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.main.Start;
import uk.chromis.administration.products.ProductDataLogic;
import uk.chromis.administration.suppliers.*;
import uk.chromis.basic.BasicException;
import uk.chromis.custom.controls.*;
import uk.chromis.data.loader.*;
import uk.chromis.globals.IconFactory;
import uk.chromis.globals.SystemProperty;
import uk.chromis.jasperviewer.JRViewerController;
import uk.chromis.pos.forms.LocalResource;

public class OrdersController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public Label lblPanelName;
    public Label lblSeletedTitle;
    public TabPane tpDataPane;
    public Tab tabOrdersPane;
    public Tab tabProductsPane;
    public Tab tabReceiptsPane;
    public Button btnReceipt;

    public ExtendedComboBox cmbSuppliers;
    public ExtendedComboBox cmbOrderSuppliers;
    public ComboBox orderStatus;
    public ExtendedComboBox cmbReceiptSuppliers;
    public ComboBox receiptStatus;

    public TableColumn productName;
    public TableColumn supplierCode;
    public TableColumn uomfactor;
    public TableColumn uomdescription;
    public TableColumn order;
    public TableColumn orderQty;
    public TableColumn packcost;

    public TableColumn ponumberOT;
    public TableColumn supplierOT;
    public TableColumn orderdateOT;
    public TableColumn userOT;
    public TableColumn statusOT;
    public TableColumn receiveddateOT;
    public TableColumn totalOT;
    public TableColumn orderShipping;

    public TableColumn ponumberRT;
    public TableColumn supplierRT;
    public TableColumn orderdateRT;
    public TableColumn userRT;
    public TableColumn statusRT;
    public TableColumn receiveddateRT;
    public TableColumn invoicenoRT;
    public TableColumn invoiceTotalRT;

    public TableView<SupplierPOInfo> ordersTable = new TableView<>();
    public TableView<SuppliedProductInfo> productsTable = new TableView<>();
    public TableView<SupplierReceiptInfo> receiptsTable = new TableView<>();

    private final SupplierDataLogic supplierDataLogic = new SupplierDataLogic();
    private final ProductDataLogic productDataLogic = new ProductDataLogic();

    private ObservableList<SuppliedProductInfo> productData = FXCollections.observableArrayList();
    private ObservableList<SupplierPOInfo> orderData = FXCollections.observableArrayList();
    private ObservableList<OrderLineInfo> orderlinesData = FXCollections.observableArrayList();
    private ObservableList<SupplierReceiptInfo> receiptData = FXCollections.observableArrayList();

    private List<SuppliedProductInfo> products;
    private List<OrderLineInfo> orderLines;
    private SupplierInfo selectedSupplier = null;

    private SupplierPOInfo supplierPOInfo = null;
    private SupplierReceiptInfo supplierReceiptInfo = null;
    private Button btnCancelOrder;
    private Button btnReceiptOrder;
    private Button btnViewOrder;

    private ObservableList<SuppliedProductInfo> searchProducts = FXCollections.observableArrayList();
    private FilteredList<SuppliedProductInfo> filteredListProducts;
    private SortedList<SuppliedProductInfo> sortedDataProducts;

    private ObservableList<SupplierPOInfo> searchOrders = FXCollections.observableArrayList();
    private FilteredList<SupplierPOInfo> filteredListOrders;
    private SortedList<SupplierPOInfo> sortedDataOrders;

    private ObservableList<SupplierReceiptInfo> searchReceipts = FXCollections.observableArrayList();
    private FilteredList<SupplierReceiptInfo> filteredListReceipts;
    private SortedList<SupplierReceiptInfo> sortedDataReceipts;

    @Override
    public void reloadData() {
        productData = supplierDataLogic.getAllSuppliedProducts(localGuid);
        cmbSuppliers.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, suppliername from suppliers where accountactive = true order by suppliername")));
        dirty.setValue(false);
        clearSearchResults();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        //lock width & height to internal anchor
        apAnchor.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
        apAnchor.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(25));

        // orderStatus.
        orderStatus.getItems().add("All");
        orderStatus.getItems().add("Cancelled");
        orderStatus.getItems().add("Pending");
        orderStatus.getItems().add("Received");
        orderStatus.getItems().add("Received-Part order");
        orderStatus.setValue("All");

        // receiptStatus.
        receiptStatus.getItems().add("All");;
        receiptStatus.getItems().add("Received");
        receiptStatus.getItems().add("Received-Part order");
        receiptStatus.setValue("All");

        apAnchor.getChildren().add(actionButtons);
        actionButtons.addButtonListener(productsTable, this);
        actionButtons.addButtonListener(ordersTable, this);

        btnCancelOrder = new Button("", IconFactory.getIconImage("remove.png"));
        actionButtons.addNewButton(btnCancelOrder, "tooltip.cancelOrder");
        actionButtons.setDisableStatus(btnCancelOrder, true);

        btnReceiptOrder = new Button("", IconFactory.getIconImage("ok.png"));
        actionButtons.addNewButton(btnReceiptOrder, "tooltip.receiptOrder");
        actionButtons.setDisableStatus(btnReceiptOrder, true);

        btnViewOrder = new Button("", IconFactory.getIconImage("invoice.png"));
        actionButtons.addNewButton(btnViewOrder, "tooltip.viewOrder");
        actionButtons.setDisableStatus(btnViewOrder, true);

        actionButtons.removeButton(actionButtons.btnSave);
        actionButtons.removeButton(actionButtons.btnDelete);
        actionButtons.removeButton(actionButtons.btnAddNew);
        actionButtons.removeButton(actionButtons.btnRefresh);
         actionButtons.removeButton(actionButtons.btnCancel);
        

        cmbSuppliers.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, suppliername from suppliers where accountactive = true order by suppliername")));
        cmbSuppliers.getSelectionModel().selectFirst();
        cmbSuppliers.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            populateProductsTable();
        });

        cmbOrderSuppliers.setItemListWithAll(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select distinct(o.supplierid), s.suppliername from supplierorders as o join suppliers as s on s.id=o.supplierid order by s.suppliername")));
        cmbOrderSuppliers.getSelectionModel().selectFirst();
        cmbOrderSuppliers.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            populateOrdersTable();
        });

        cmbReceiptSuppliers.setItemListWithAll(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select distinct(o.supplierid), s.suppliername from supplierorders as o join suppliers as s on s.id=o.supplierid order by s.suppliername")));
        cmbReceiptSuppliers.getSelectionModel().selectFirst();
        cmbReceiptSuppliers.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            populateReceiptsTable();
        });

        tpDataPane.getSelectionModel().selectedItemProperty().addListener((ov, oldTab, newTab) -> {
            switch (newTab.getId()) {
                case "tabProductsPane":
                    ordersTable.setVisible(false);
                    productsTable.setVisible(true);
                    receiptsTable.setVisible(false);
                    break;
                case "tabOrdersPane":
                    ordersTable.setVisible(true);
                    productsTable.setVisible(false);
                    receiptsTable.setVisible(false);
                    break;
                case "tabReceiptsPane":
                    ordersTable.setVisible(false);
                    productsTable.setVisible(false);
                    receiptsTable.setVisible(true);
                    break;
            }
        });

        addNewListeners();

        buildProductsTable();
        productData = supplierDataLogic.getAllSuppliedProducts(localGuid);
        populateProductsTable();

        buildOrdersTable();
        orderData = supplierDataLogic.getAllSupplierOrders(localGuid);
        populateOrdersTable();

        buildReceiptsTable();
        receiptData = supplierDataLogic.getAllReceipts(localGuid);
        populateReceiptsTable();

    }

    private void clearAnySelections() {
        productData.forEach(t -> {
            t.restoreStockLevel();
            t.setSelected(false);
        });
    }

    private void addNewListeners() {
        orderStatus.valueProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue ov, String t, String t1) {
                populateOrdersTable();
            }
        });

        receiptStatus.valueProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue ov, String t, String t1) {
                populateReceiptsTable();
            }
        });

        btnViewOrder.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                if (tpDataPane.getSelectionModel().getSelectedItem().getId().equalsIgnoreCase("tabOrdersPane")) {
                    if (supplierPOInfo.getStatus().equalsIgnoreCase("balance cancelled")) {
                        buildPOCancellation();
                    } else {
                        buildPOReport(supplierPOInfo.getId());
                    }
                } else {
                    buildPOReceipt();
                }
            }
        });

        btnCancelOrder.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                cancelOrder();
            }
        });

        btnReceiptOrder.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                ReceiptController receiptOrder;
                try {
                    Stage showStage = new Stage();
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/uk/chromis/administration/orders/receiptorder.fxml"), LocalResource.resources);
                    receiptOrder = new ReceiptController();
                    loader.setController(receiptOrder);
                    receiptOrder.setSupplierInfo(supplierPOInfo);
                    Scene scene = new Scene(loader.load(), 892, 870);
                    scene.getStylesheets().add(LocalResource.cssResource);
                    showStage.setScene(scene);
                    showStage.initStyle(StageStyle.UNDECORATED);
                    showStage.initModality(Modality.APPLICATION_MODAL);
                    Stage current = (Stage) apAnchor.getScene().getWindow();
                    showStage.setX(current.getX() + (current.getWidth() / 2) - 446);
                    showStage.setY(current.getY() + (current.getHeight() / 2) - 435);
                    showStage.showAndWait();
                    orderData = supplierDataLogic.getAllSupplierOrders(localGuid);
                    receiptData = supplierDataLogic.getAllReceipts(localGuid);
                    populateOrdersTable();
                    populateReceiptsTable();
                } catch (IOException ex) {
                    System.out.println(ex);
                }

            }
        });

        tpDataPane.getSelectionModel().selectedItemProperty().addListener((ov, oldTab, newTab) -> {
            switch (newTab.getId()) {
                case "tabProductsPane":
                    actionButtons.setDisableStatus(btnCancelOrder, true);
                    actionButtons.setDisableStatus(btnReceiptOrder, true);
                    actionButtons.setDisableStatus(btnViewOrder, true);
                    populateProductsTable();
                    break;
                case "tabOrdersPane":
                    ordersTable.getFocusModel().focus(ordersTable.getSelectionModel().getSelectedIndex());
                    if (ordersTable.getSelectionModel().getSelectedIndex() != -1) {
                        supplierPOInfo = ordersTable.getItems().get(ordersTable.getSelectionModel().getSelectedIndex());
                        actionButtons.setDisableStatus(btnViewOrder, false);
                        actionButtons.setDisableStatus(btnCancelOrder, supplierPOInfo.getStatus().equalsIgnoreCase("Cancelled"));
                    }
                    populateOrdersTable();
                    break;
                case "tabReceiptsPane":
                    actionButtons.setDisableStatus(btnCancelOrder, true);
                    actionButtons.setDisableStatus(btnReceiptOrder, true);
                    receiptsTable.getFocusModel().focus(receiptsTable.getSelectionModel().getSelectedIndex());
                    if (receiptsTable.getSelectionModel().getSelectedIndex() != -1) {
                        supplierReceiptInfo = receiptsTable.getItems().get(receiptsTable.getSelectionModel().getSelectedIndex());
                        actionButtons.setDisableStatus(btnViewOrder, false);
                    }
                    populateReceiptsTable();
                    break;
            }
        });
    }

    private void cancelOrder() {
        String poNumber = ordersTable.getItems().get(ordersTable.getSelectionModel().getSelectedIndex()).getPoNumber();
        String supplierName = ordersTable.getItems().get(ordersTable.getSelectionModel().getSelectedIndex()).getSupplierName();

        if (supplierPOInfo.getStatus().equalsIgnoreCase("pending")) {
            if (Dialogs.showDialog(400, 200, Dialogs.CONFIRMATION, LocalResource.getString("dialog.cancelOrder"), (Stage) apAnchor.getScene().getWindow(),
                    new Object[]{poNumber, supplierName}, true) == 0) {
                try {
                    String orderId = ordersTable.getItems().get(ordersTable.getSelectionModel().getSelectedIndex()).getId();
                    supplierDataLogic.cancelOrder(orderId);
                    orderData = supplierDataLogic.getAllSupplierOrders(localGuid);
                    populateOrdersTable();
                } catch (BasicException ex) {
                    Logger.getLogger(OrdersController.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
            return;
        }
        if (Dialogs.showDialog(400, 200, Dialogs.CONFIRMATION, LocalResource.getString("dialog.cancelOrderBalance"), (Stage) apAnchor.getScene().getWindow(),
                new Object[]{poNumber, supplierName}, true) == 0) {
            try {
                String orderId = ordersTable.getItems().get(ordersTable.getSelectionModel().getSelectedIndex()).getId();
                supplierDataLogic.cancelOrderBalance(orderId);
                orderData = supplierDataLogic.getAllSupplierOrders(localGuid);
                populateOrdersTable();
            } catch (BasicException ex) {
                Logger.getLogger(OrdersController.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    private void buildOrdersTable() {
        ponumberOT.setCellValueFactory(new PropertyValueFactory<>("ponumber"));
        supplierOT.setCellValueFactory(new PropertyValueFactory<>("suppliername"));
        orderdateOT.setCellValueFactory(new PropertyValueFactory<>("orderdate"));
        userOT.setCellValueFactory(new PropertyValueFactory<>("user"));
        statusOT.setCellValueFactory(new PropertyValueFactory<>("status"));

        totalOT.setCellFactory((tableColumn) -> {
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

        orderShipping.setCellFactory((tableColumn) -> {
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

        ordersTable.setRowFactory(new Callback<TableView<SupplierPOInfo>, TableRow<SupplierPOInfo>>() {
            @Override
            public TableRow<SupplierPOInfo> call(TableView<SupplierPOInfo> tableView) {
                final TableRow<SupplierPOInfo> row = new TableRow<SupplierPOInfo>();
                row.setOnMouseClicked(new EventHandler<MouseEvent>() {
                    @Override
                    public void handle(MouseEvent event) {
                        if (event.getClickCount() == 2 && (!row.isEmpty())) {
                            if (supplierPOInfo.getStatus().equalsIgnoreCase("balance cancelled")) {
                                buildPOCancellation();
                            } else {
                                buildPOReport(supplierPOInfo.getId());
                            }
                        }
                    }
                });
                return row;
            }
        });
        orderTableListener();
    }

    private void buildReceiptsTable() {
        ponumberRT.setCellValueFactory(new PropertyValueFactory<>("ponumber"));
        supplierRT.setCellValueFactory(new PropertyValueFactory<>("suppliername"));
        orderdateRT.setCellValueFactory(new PropertyValueFactory<>("orderdate"));
        userRT.setCellValueFactory(new PropertyValueFactory<>("user"));
        statusRT.setCellValueFactory(new PropertyValueFactory<>("status"));
        receiveddateRT.setCellValueFactory(new PropertyValueFactory<>("receiveddate"));
        invoicenoRT.setCellValueFactory(new PropertyValueFactory<>("invoiceno"));
        //   invoiceTotalRT.setCellValueFactory(new PropertyValueFactory<>("invoiceTotal"));

        invoiceTotalRT.setCellFactory((tableColumn) -> {
            return new TableCell<SupplierReceiptInfo, String>() {
                @Override
                protected void updateItem(String text, boolean empty) {
                    if (!empty) {
                        setText(localeString(getTableView().getItems().get(indexProperty().getValue()).getOrderTotal()));
                    } else {
                        setText("");
                    }
                }
            };
        });

        receiptsTable.setItems(receiptData);

        receiptsTable.setRowFactory(new Callback<TableView<SupplierReceiptInfo>, TableRow<SupplierReceiptInfo>>() {
            @Override
            public TableRow<SupplierReceiptInfo> call(TableView<SupplierReceiptInfo> tableView) {
                final TableRow<SupplierReceiptInfo> row = new TableRow<SupplierReceiptInfo>();
                row.setOnMouseClicked(new EventHandler<MouseEvent>() {
                    @Override
                    public void handle(MouseEvent event) {
                        if (event.getClickCount() == 2 && (!row.isEmpty())) {
                            buildPOReceipt();
                        }
                    }
                });
                return row;
            }
        });
        receiptTableListener();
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

        productsTable.setItems(productData);
    }

    private void populateProductsTable() {
        clearAnySelections();
        filteredListProducts = new FilteredList<>(productData, t -> t.getSupplierId().equals(cmbSuppliers.getSelectedKey()));
        updateTable(0);
    }

    private void populateOrdersTable() {
        if (cmbOrderSuppliers.getSelectedKey() == null || cmbOrderSuppliers.getSelectedKey().equals("**all**")) {
            if (orderStatus.getValue().toString().equalsIgnoreCase("All")) {
                filteredListOrders = new FilteredList<>(orderData, t -> true);
            } else {
                filteredListOrders = new FilteredList<>(orderData, t -> t.getStatus().equalsIgnoreCase(orderStatus.getValue().toString()));
            }
        } else {
            if (orderStatus.getValue().toString().equalsIgnoreCase("All")) {
                filteredListOrders = new FilteredList<>(orderData, t -> t.getSupplierId().equals(cmbOrderSuppliers.getSelectedKey()));
            } else {
                filteredListOrders = new FilteredList<>(orderData, t -> t.getSupplierId().equals(cmbOrderSuppliers.getSelectedKey())
                        && t.getStatus().equalsIgnoreCase(orderStatus.getValue().toString()));
            }
        }
        updateOrdersTable();
    }

    private void populateReceiptsTable() {
        if (cmbReceiptSuppliers.getSelectedKey() == null || cmbReceiptSuppliers.getSelectedKey().equals("**all**")) {
            if (receiptStatus.getValue().toString().equalsIgnoreCase("All")) {
                filteredListReceipts = new FilteredList<>(receiptData, t -> true);
            } else {
                filteredListReceipts = new FilteredList<>(receiptData, t -> t.getStatus().equalsIgnoreCase(receiptStatus.getValue().toString()));
            }
        } else {
            if (receiptStatus.getValue().toString().equalsIgnoreCase("All")) {
                filteredListReceipts = new FilteredList<>(receiptData, t -> t.getSupplierId().equals(cmbReceiptSuppliers.getSelectedKey()));
            } else {
                filteredListReceipts = new FilteredList<>(receiptData, t -> t.getSupplierId().equals(cmbReceiptSuppliers.getSelectedKey())
                        && t.getStatus().equalsIgnoreCase(receiptStatus.getValue().toString()));
            }
        }
        updateReceiptsTable();
    }

    private void buildPOCancellation() {
        createReport("select s.orderdate, s.ponumber, s.name as deliveryname, s.addressline1,"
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
                + " l.qty, l.orderbalance, l.stockcode, l.uomdescription, l.productname, l.packcost, l.taxrate,"
                + " s.status "
                + " from supplierorders as s "
                + " join supplierorderlines as l on s.id = l.orderid "
                + " where s.id = '"
                + supplierPOInfo.getId()
                + "' order by lineno ", "partialcancellation.jrxml");
    }

    private void buildPOReport(String supplierId) {
        createReport("select s.orderdate, s.ponumber, s.name as deliveryname, s.addressline1,"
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
                + " l.qty, l.stockcode, l.uomdescription, l.productname, l.packcost, l.taxrate,"
                + " s.status "
                + " from supplierorders as s "
                + " join supplierorderlines as l on s.id = l.orderid "
                + " where s.id = '"
                + supplierId
                + "' order by lineno ",
                "purchaseorder.jrxml");
    }

    private void buildPOReceipt() {
        createReport("select l.receiptdate, s.orderdate, s.ponumber, s.name as deliveryname, s.addressline1,"
                + " s.addressline2, s.addressline3, s.postcode, s.user, s.phone, l.deliverycost, s.comments,"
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
                + " l.qty, l.qtyreceived, l.stockcode, l.uomdescription, l.productname, l.receivedcost , l.taxrate,"
                + " s.status, l.invoiceno "
                + " from supplierorders as s "
                + " join receiptedorderlines as l on s.id = l.orderid "
                + " where s.id = '"
                + supplierReceiptInfo.getId()
                + "' and l.invoiceno = '"
                + supplierReceiptInfo.getInvoiceNo()
                + "' order by lineno ",
                "orderreceipt.jrxml");
    }

    private void createReport(String sqlQuery, String report) {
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
            InputStream receiptReportStream = new FileInputStream(new File(reportsFileLocation + report));
            JasperDesign jd = JRXmlLoader.load(receiptReportStream);
            JRDesignQuery query = new JRDesignQuery();
            query.setText(sqlQuery);
            jd.setQuery(query);
            JasperReport jr = JasperCompileManager.compileReport(jd);
            JasperPrint jp = JasperFillManager.fillReport(jr, params, ConnectionFactory.getInstance().getConnection());

            JasperViewer jasperViewer = new JasperViewer(jp, false);

            JRViewerController jasperControl = null;
            try {
                Stage showStage = new Stage();
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/uk/chromis/jasperviewer/JasperViewer.fxml"), LocalResource.resources);

                jasperControl = new JRViewerController();
                loader.setController(jasperControl);
                Scene scene = new Scene(loader.load(), 900, 750);
                scene.getStylesheets().add(LocalResource.cssResource);
                showStage.setScene(scene);
                showStage.initStyle(StageStyle.UNDECORATED);
                showStage.initModality(Modality.APPLICATION_MODAL);
                Stage current = (Stage) apAnchor.getScene().getWindow();
                showStage.setX(current.getX() + (current.getWidth() / 2) - 450);
                showStage.setY(current.getY() + (current.getHeight() / 2) - 375);
                showStage.setMinWidth(900);

                jasperControl.setJasperPrint(jp);
                jasperControl.show();
                showStage.showAndWait();
            } catch (Exception ex) {
                ex.printStackTrace();
            }

        } catch (JRException ex) {
            Logger.getLogger(SupplierController.class.getName()).log(Level.SEVERE, null, ex);
        } catch (FileNotFoundException ex) {
            Logger.getLogger(OrdersController.class.getName()).log(Level.SEVERE, null, ex);
        }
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
            Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.orderCreateFailed"), (Stage) apAnchor.getScene().getWindow(), true);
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

                    for (Object b : productsTable.getItems()) {
                        SuppliedProductInfo item = (SuppliedProductInfo) b;
                        if (item.getOrderProduct()) {
                            orderLines.add(new OrderLineInfo(UUID.randomUUID().toString(), lineno, item.getSupplierCode(), orderId, item.getProductId(),
                                    item.getProductName(), productDataLogic.getUomFactor(item.getUomId()), productDataLogic.getUOMDescription(item.getUomId()),
                                    item.getQty(), item.getCost(), item.getTaxRate(), localGuid));
                            lineno++;
                        }
                    }

                    selectedSupplier = supplierDataLogic.getSupplierInfo(cmbSuppliers.getSelectedKey());
                    supplierDataLogic.supplierOrderInsert().exec(new Object[]{orderId, selectedSupplier.getId(), po[0], Start.getActiveUserId(), po[1], po[2], po[3], po[4], po[5], po[6], po[7], po[8], "Pending", orderLines});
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
        }
        cmbOrderSuppliers.setItemListWithAll(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select distinct(o.supplierid), s.suppliername from supplierorders as o join suppliers as s on s.id=o.supplierid order by s.suppliername")));
        cmbReceiptSuppliers.setItemListWithAll(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select distinct(o.supplierid), s.suppliername from supplierorders as o join suppliers as s on s.id=o.supplierid order by s.suppliername")));
        orderData = supplierDataLogic.getAllSupplierOrders(localGuid);
    }

    private void orderTableListener() {
        ordersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                ordersTable.requestFocus();
                ordersTable.getFocusModel().focus(ordersTable.getSelectionModel().getSelectedIndex());
                supplierPOInfo = ordersTable.getItems().get(ordersTable.getSelectionModel().getSelectedIndex());
                actionButtons.setDisableStatus(btnViewOrder, false);
                actionButtons.setDisableStatus(btnCancelOrder,
                        (supplierPOInfo.getStatus().equalsIgnoreCase("Cancelled") | supplierPOInfo.getStatus().equalsIgnoreCase("Received")
                        | supplierPOInfo.getStatus().equalsIgnoreCase("balance cancelled")));
                btnReceiptOrder.setDisable(!supplierPOInfo.getStatus().equalsIgnoreCase("Pending") && !supplierPOInfo.getStatus().equalsIgnoreCase("Received-Part order"));
            }
        });
    }

    private void receiptTableListener() {
        receiptsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                receiptsTable.requestFocus();
                receiptsTable.getFocusModel().focus(receiptsTable.getSelectionModel().getSelectedIndex());
                supplierReceiptInfo = receiptsTable.getItems().get(receiptsTable.getSelectionModel().getSelectedIndex());
                actionButtons.setDisableStatus(btnViewOrder, false);
                // actionButtons.setDisableStatus(btnCancelOrder,
                //         (supplierReceiptInfo.getStatus().equalsIgnoreCase("Cancelled") | supplierReceiptInfo.getStatus().equalsIgnoreCase("Received")));
                // btnReceiptOrder.setDisable(!supplierReceiptInfo.getStatus().equalsIgnoreCase("Pending") && !supplierReceiptInfo.getStatus().equalsIgnoreCase("Received-Part order"));
            }
        });
    }

    @Override
    public void mainTableListener() {

    }

    @Override
    public void newRecord() {

    }

    @Override
    public void nextRow() {
        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "tabProductsPane":
                productsTable.getSelectionModel().selectBelowCell();
                break;
            case "tabOrdersPane":
                ordersTable.getSelectionModel().selectBelowCell();
                break;
            case "tabReceiptsPane":
                receiptsTable.getSelectionModel().selectBelowCell();
                break;
        }
    }

    @Override
    public void previousRow() {
        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "tabProductsPane":
                productsTable.getSelectionModel().selectAboveCell();
                break;
            case "tabOrdersPane":
                ordersTable.getSelectionModel().selectAboveCell();
                break;
            case "tabReceiptsPane":
                receiptsTable.getSelectionModel().selectAboveCell();
                break;
        }
    }

    @Override
    public void refreshRecords() {
        productData = supplierDataLogic.getAllSuppliedProducts(localGuid);
        populateProductsTable();
        orderData = supplierDataLogic.getAllSupplierOrders(localGuid);
        populateOrdersTable();
    }

    @Override
    public void resetFields() {

        dirty.setValue(false);
    }

    @Override
    public Boolean saveRecord() {
        return true;
    }

    @Override
    public void searchRecords() {

        Pattern p;
        Matcher m;

        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "tabOrdersPane":
                td = createTextDialog(actionButtons, "txtDialog.searchOrders");
                break;
            case "tabReceiptsPane":
                td = createTextDialog(actionButtons, "txtDialog.searchReceipts");

                break;
            case "tabProductsPane":
                td = createTextDialog(actionButtons, "txtDialog.searchProducts");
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

        p = Pattern.compile("^[A-Za-z0-9-_ /&]++$");
        m = p.matcher(searchStr);

        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "tabOrdersPane":
                if (m.matches()) {
                    if (searchStr.length() > 0) {
                        ObservableList<SupplierPOInfo> searchOrders = ordersTable.getItems();
                        filteredListOrders = new FilteredList<>(searchOrders,
                                t -> StringUtils.containsIgnoreCase(t.getInvoiceNo(), searchStr)
                                || StringUtils.containsIgnoreCase(t.getPoNumber(), searchStr)
                                || StringUtils.containsIgnoreCase(t.getUser(), searchStr)
                        );
                        updateOrdersTable();
                    }
                }
                break;
            case "tabProductsPane":
                if (m.matches()) {
                    if (searchStr.length() > 0) {
                        ObservableList<SuppliedProductInfo> searchProducts = productsTable.getItems();
                        filteredListProducts = new FilteredList<>(searchProducts,
                                t -> StringUtils.containsIgnoreCase(t.getProductName(), searchStr)
                                || StringUtils.containsIgnoreCase(t.getProductId(), searchStr)
                        );
                        updateTable(0);
                    }
                }
                break;
            case "tabReceiptsPane":
                if (m.matches()) {
                    if (searchStr.length() > 0) {
                        ObservableList<SupplierReceiptInfo> searchReceipts = receiptsTable.getItems();
                        filteredListReceipts = new FilteredList<>(searchReceipts,
                                t -> StringUtils.containsIgnoreCase(t.getInvoiceNo(), searchStr)
                                || StringUtils.containsIgnoreCase(t.getPoNumber(), searchStr)
                                || StringUtils.containsIgnoreCase(t.getUser(), searchStr)
                        );
                        updateReceiptsTable();
                    }
                }
                break;
        }
    }

    @Override
    public void updateRow(Integer oldRow, Object o) {

    }

    @Override
    public void addTableRow(Object o
    ) {

    }

    @Override
    public void deleteRecord() {

    }

    @Override
    public void topRow() {
        checkDirty();
        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "tabProductsPane":
                productsTable.getSelectionModel().selectFirst();
                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        productsTable.requestFocus();
                        productsTable.scrollTo(0);
                    }
                });
                break;
            case "tabOrdersPane":
                ordersTable.getSelectionModel().selectFirst();
                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        ordersTable.requestFocus();
                        ordersTable.scrollTo(0);
                    }
                });
                break;
            case "tabReceiptsPane":
                receiptsTable.getSelectionModel().selectFirst();
                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        receiptsTable.requestFocus();
                        receiptsTable.scrollTo(0);
                    }
                });
                break;
        }
    }

    @Override
    public void bottomRow() {
        checkDirty();
        switch (tpDataPane.getSelectionModel().getSelectedItem().getId()) {
            case "tabProductsPane":
                productsTable.getSelectionModel().selectLast();
                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        productsTable.requestFocus();
                        productsTable.scrollTo(productsTable.getItems().size() - 1);
                    }
                });
                break;
            case "tabOrdersPane":
                ordersTable.getSelectionModel().selectLast();
                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        ordersTable.requestFocus();
                        ordersTable.scrollTo(ordersTable.getItems().size() - 1);
                    }
                });
                break;
            case "tabReceiptsPane":
                receiptsTable.getSelectionModel().selectLast();
                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        receiptsTable.requestFocus();
                        receiptsTable.scrollTo(ordersTable.getItems().size() - 1);
                    }
                });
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

    public void updateReceiptsTable() {
        sortedDataReceipts = new SortedList<>(filteredListReceipts);
        sortedDataReceipts.comparatorProperty().bind(receiptsTable.comparatorProperty());
        receiptsTable.setItems(sortedDataReceipts);
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                receiptsTable.requestFocus();
                receiptsTable.getSelectionModel().select(0);
                receiptsTable.getFocusModel().focus(0);
            }
        });
    }

    @Override
    public void resetFilterLists() {
        filteredListProducts = new FilteredList<>(productData, t -> true);
        sortedDataProducts = new SortedList<>(filteredListProducts);
        sortedDataProducts.comparatorProperty().bind(productsTable.comparatorProperty());
        productsTable.setItems(sortedDataProducts);
        cmbSuppliers.getSelectionModel().selectFirst();
        cmbOrderSuppliers.getSelectionModel().selectFirst();
        cmbReceiptSuppliers.getSelectionModel().selectFirst();
        populateProductsTable();
    }

    @Override
    public void clearSearchResults() {
        filteredListProducts = new FilteredList<>(productData, t -> true);
        sortedDataProducts = new SortedList<>(filteredListProducts);
        sortedDataProducts.comparatorProperty().bind(productsTable.comparatorProperty());
        productsTable.setItems(sortedDataProducts);
        clearAnySelections();
        filteredListOrders = new FilteredList<>(orderData, t -> true);
        sortedDataOrders = new SortedList<>(filteredListOrders);
        sortedDataOrders.comparatorProperty().bind(ordersTable.comparatorProperty());
        ordersTable.setItems(sortedDataOrders);
        filteredListReceipts = new FilteredList<>(receiptData, t -> true);
        sortedDataReceipts = new SortedList<>(filteredListReceipts);
        sortedDataReceipts.comparatorProperty().bind(receiptsTable.comparatorProperty());
        receiptsTable.setItems(sortedDataReceipts);
    }

    @Override
    public void updateTable(Integer row) {
        sortedDataProducts = new SortedList<>(filteredListProducts);
        sortedDataProducts.comparatorProperty().bind(productsTable.comparatorProperty());
        productsTable.setItems(sortedDataProducts);
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                productsTable.requestFocus();
                productsTable.getSelectionModel().select(row);
                productsTable.getFocusModel().focus(row);
            }
        });
    }

    @Override
    public void cancelEdit() {
      
    }

    @Override
    public void enableTableView() {
        
    }
}
