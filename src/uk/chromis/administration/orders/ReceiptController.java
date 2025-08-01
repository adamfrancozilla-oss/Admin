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

import java.net.URL;
import java.time.LocalDate;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.logging.*;
import javafx.beans.value.ObservableValue;
import javafx.collections.*;
import javafx.event.*;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import uk.chromis.administration.DatabaseLogic;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.suppliers.*;
import uk.chromis.basic.BasicException;
import uk.chromis.custom.controls.*;
import uk.chromis.pos.forms.LocalResource;

public class ReceiptController implements Initializable {

    public AnchorPane apAnchor;
    public Button btnReceipt;

    public ExtendedComboBox cmbDeliveryLocation;
    public TextField txtSupplier;
    public TextField txtPoNumber;
    public TextField txtOrderDate;
    public TextField txtOrderedBy;
    public TextField txtShipping;
    public DatePicker dpReceived;
    public TextField txtInvoiceNo;

    public TableColumn productName;
    public TableColumn supplierCode;
    public TableColumn uomfactor;
    public TableColumn uomdescription;
    public TableColumn orderQty;
    public TableColumn balanceQty;
    public TableColumn orderReceived;
    public TableColumn packcost;

    public TableView<OrderLineInfo> productsReceiptsTable = new TableView<>();

    private final SupplierDataLogic supplierDataLogic = new SupplierDataLogic();

    private ObservableList<OrderLineInfo> orderlinesData = FXCollections.observableArrayList();

    public final String localGuid = DatabaseLogic.getInstance().getSiteGUID();
    private List<OrderLineInfo> orderLines;

    private SupplierPOInfo supplierPOInfo = null;
    private Button btnReceiptOrder;
    private Alert alert;

    public void setSupplierInfo(SupplierPOInfo supplierPOInfo) {
        this.supplierPOInfo = supplierPOInfo;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cmbDeliveryLocation.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from locations order by name")));
        cmbDeliveryLocation.getSelectionModel().selectFirst();

        populateReceiptsTable(supplierPOInfo.getId());
        txtSupplier.setText(supplierPOInfo.getSupplierName());
        txtPoNumber.setText(supplierPOInfo.getPoNumber());
        txtOrderDate.setText(supplierPOInfo.getOrderDate());
        txtOrderedBy.setText(supplierPOInfo.getUser());
        txtShipping.setText(String.format("%.2f", supplierPOInfo.getShipping()));
        txtInvoiceNo.setText("");
        dpReceived.setValue(LocalDate.now());
        dpReceived.focusedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (!newValue) {
                dpReceived.getEditor().setText(dpReceived.getConverter().toString(dpReceived.getValue()));
            }
        }
        );

        buildReceiptsTable();
        populateReceiptsTable(supplierPOInfo.getId());
    }

    private void buildReceiptsTable() {
        productName.getStyleClass().add("left");
        productName.setCellValueFactory(new PropertyValueFactory<>("productName"));

        supplierCode.getStyleClass().add("left");
        supplierCode.setCellValueFactory(new PropertyValueFactory<>("stockcode"));

        uomfactor.setCellValueFactory(new PropertyValueFactory<>("uomfactor"));

        uomdescription.setCellValueFactory(new PropertyValueFactory<>("uomdescription"));
        uomdescription.getStyleClass().add("center");

        orderQty.getStyleClass().add("center");
        orderQty.setCellValueFactory(new PropertyValueFactory<>("qty"));

        balanceQty.getStyleClass().add("center");
        balanceQty.setCellValueFactory(new PropertyValueFactory<>("orderBalance"));

        orderReceived.getStyleClass().add("center");
        orderReceived.setCellValueFactory(new PropertyValueFactory<>("receivedQty"));

        packcost.getStyleClass().add("right");
        packcost.setCellValueFactory(new PropertyValueFactory<>("packCostStr"));

        productsReceiptsTable.setItems(orderlinesData);
    }

    private void populateReceiptsTable(String orderId) {
        productsReceiptsTable.getItems().clear();
        orderLines = supplierDataLogic.getOrderLines(orderId);
        orderLines.forEach((line) -> {
            orderlinesData.add(new OrderLineInfo(line.getId(), line.getLineno(), line.getStockcode(), line.getOrderid(), line.getProductid(), line.getProductName(),
                    line.getUomfactor(), line.getUomdescription(), line.getQty(), line.getOrderBalance(), line.getPackCost(), line.getTaxrate(), 0.00, 0.00, localGuid));
        });
    }

    public void exit() {
        Stage current = (Stage) txtSupplier.getScene().getWindow();
        current.close();
    }

    private void addNewListeners() {
        btnReceiptOrder.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                receiptOrder();
            }
        });

        dpReceived.valueProperty().addListener((observable, oldDate, newDate) -> {
            if (newDate == null) {
                dpReceived.setValue(LocalDate.now());
            }
        });
    }

    public void receiptOrder() {
        if (txtInvoiceNo.getText() == null || txtInvoiceNo.getText().length() == 0) {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.noInvoiceDeliveryNote"), (Stage) txtInvoiceNo.getScene().getWindow(), true);
            return;
        }
        List<OrderLineInfo> orderLines = new ArrayList<>();
        orderLines = productsReceiptsTable.getItems();
        Double qty = 0.00;
        for (OrderLineInfo ol : orderLines) {
            if ((ol.getOrderBalance() - ol.getQtyReceived() < ol.getOrderBalance()) && (ol.getOrderBalance() - ol.getQtyReceived() >= 0.00)) {
                qty = qty + ol.getQtyReceived();
            }
        }

        if (qty == 0.00) {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.orderReceiptEmpty"), (Stage) txtSupplier.getScene().getWindow(), "", true);
            Stage current = (Stage) txtSupplier.getScene().getWindow();
            return;
        }

        String orderId = supplierDataLogic.getOrderId(txtPoNumber.getText());

        try {
            supplierDataLogic.receiptOrder().exec(new Object[]{txtInvoiceNo.getText(),
                Timestamp.valueOf(LocalDateTime.of(dpReceived.getValue(),
                LocalTime.now()).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))),
                "Received",
                orderId,
                orderLines,
                cmbDeliveryLocation.getSelectedKey(),
                supplierPOInfo.getSupplierId(),
                Double.valueOf(txtShipping.getText())
            });
            Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.orderReceiptComplete"), (Stage) txtSupplier.getScene().getWindow(), txtPoNumber.getText(), true);
            Stage current = (Stage) txtSupplier.getScene().getWindow();
            current.close();
            return;
        } catch (BasicException ex) {
            Logger.getLogger(OrdersController.class.getName()).log(Level.SEVERE, null, ex);
        }
        Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.orderReceiptFailed"), (Stage) txtSupplier.getScene().getWindow(), txtPoNumber.getText(), true);
//        Stage current = (Stage) txtSupplier.getScene().getWindow();
//        current.close();
    }
}
