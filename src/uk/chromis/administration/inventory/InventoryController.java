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
package uk.chromis.administration.inventory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.net.URL;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import org.apache.commons.lang.StringUtils;
import uk.chromis.administration.KeyedData;
import uk.chromis.administration.base.BasePanelController;
import uk.chromis.administration.base.FieldChecks;
import uk.chromis.custom.controls.ExtendedComboBox;
import uk.chromis.pos.forms.LocalResource;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Tab;
import javafx.stage.Modality;
import javafx.stage.StageStyle;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.design.JRDesignQuery;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.view.JasperViewer;
import uk.chromis.administration.DatabaseLogic;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.main.Start;
import uk.chromis.administration.orders.OrdersController;
import uk.chromis.administration.suppliers.SupplierController;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.ConnectionFactory;
import uk.chromis.globals.SystemProperty;
import uk.chromis.jasperviewer.JRViewerController;

public class InventoryController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public Label lblSeletedTitle;
    public TabPane tpDataPane;
    public TextField txtUomCode, txtUomFactor, txtUomDescription;
    public ExtendedComboBox cmbLocations;
    public ExtendedComboBox cmbCategories;

    public Tab mainTab;

    public TableView<ProductInventoryTableInfo> mainTable = new TableView<>();

    public TableColumn reference;
    public TableColumn barcode;
    public TableColumn name;
    public TableColumn category;
    public TableColumn location;
    public TableColumn units;
    public TableColumn countdate;
    public TableColumn calculated;

    public Button btnFinalized;
    public Button btnShowReport;

    private final InventoryDataLogic inventoryDataLogic = new InventoryDataLogic();
    private InventoryInfo selectedUom = null;

    private ObservableList<ProductInventoryTableInfo> inventoryData = FXCollections.observableArrayList();

    private HashMap<String, String> entries;
    private List<FieldChecks> fields;
    private ObservableList<ProductInventoryTableInfo> search = FXCollections.observableArrayList();
    private FilteredList<ProductInventoryTableInfo> filteredList;
    private SortedList<ProductInventoryTableInfo> sortedData;
    private final List<KeyedData> locations = new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from locations order by name"));
    private final List<KeyedData> categories = new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from categories order by name"));
    private SimpleDateFormat dateFormat = new SimpleDateFormat(SystemProperty.DATE);

    @Override
    public void reloadData() {
        if (!inventoryDataLogic.isManaged()) {
            Dialogs.showDialog(400, 150, Dialogs.INFORMATION, LocalResource.getString("dialog.stockTakingNotActivated"),
                    Start.BASESTAGE, true);
            btnFinalized.setDisable(true);
            btnShowReport.setDisable(true);
            btnFinalized.setDisable(true);
            return;
        } else {
            btnShowReport.setDisable(false);
            btnFinalized.setDisable(false);
        }

        inventoryDataLogic.populateStockCount(localGuid);
        inventoryData = FXCollections.observableArrayList(new ArrayList(inventoryDataLogic.getStockLevels(localGuid)));
        filteredList = new FilteredList<>(inventoryData, t -> true);
        clearSearchResults();
        if (DatabaseLogic.getInstance().getExists("select count(*) from accountperiod ")) {
            mainTab.setText(LocalResource.getString("lbl.periodStartDate",
                    new Object[]{dateFormat.format(((Date) DatabaseLogic.getInstance().getResult("select max(startdate) from accountperiod")).getTime())}));
        } else {
            mainTab.setText("Period date not set");
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        //lock width & height to internal anchor
        apAnchor.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
        apAnchor.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(25));

        apAnchor.getChildren().add(actionButtons);
        actionButtons.addButtonListener(mainTable, this);
        actionButtons.removeButton(actionButtons.btnDelete);
        actionButtons.removeButton(actionButtons.btnAddNew);
        actionButtons.removeButton(actionButtons.btnRefresh);

        buildMainTable();

        ObservableList<KeyedData> obsList = FXCollections.observableArrayList();
        obsList.add(new KeyedData("**all**", "All"));
        obsList.addAll(locations);
        cmbLocations.setItemList(obsList);
        cmbLocations.getSelectionModel().selectFirst();

        reloadData();

        cmbLocations.getSelectionModel().selectedItemProperty().addListener((o, oldValue, newValue) -> {
            getList();
            updateTable(0);
        });

        ObservableList<KeyedData> catList = FXCollections.observableArrayList();
        catList.add(new KeyedData("**all**", "All"));
        catList.addAll(categories);
        cmbCategories.setItemList(catList);
        cmbCategories.getSelectionModel().selectFirst();

        cmbCategories.getSelectionModel().selectedItemProperty().addListener((o, oldValue, newValue) -> {
            getList();
            updateTable(0);
        });

        dirty.addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            actionButtons.setDirty(newValue);
        });

        dirty.setValue(false);

        if (!SystemProperty.DATE.isBlank()) {
            dateFormat = new SimpleDateFormat(SystemProperty.DATE);
        }

        if (DatabaseLogic.getInstance().getExists("select count(*) from accountperiod ")) {
            mainTab.setText(LocalResource.getString("lbl.periodStartDate",
                    new Object[]{dateFormat.format(((Date) DatabaseLogic.getInstance().getResult("select max(startdate) from accountperiod")).getTime())}));
        } else {
            mainTab.setText("Period date not set");
        }
    }

    private void getList() {
        if (cmbLocations.getSelectedKey().equalsIgnoreCase("**all**") && cmbCategories.getSelectedKey().equalsIgnoreCase("**all**")) {
            filteredList = new FilteredList<>(inventoryData, t -> true);
            return;
        }
        if (cmbLocations.getSelectedKey().equalsIgnoreCase("**all**")) {
            filteredList = new FilteredList<>(inventoryData,
                    t -> StringUtils.containsIgnoreCase(t.getCategory(), cmbCategories.getItem()));
            return;
        }
        if (cmbCategories.getSelectedKey().equalsIgnoreCase("**all**")) {
            filteredList = new FilteredList<>(inventoryData,
                    t -> StringUtils.containsIgnoreCase(t.getLocation(), cmbLocations.getItem()));
            return;
        }

        filteredList = new FilteredList<>(inventoryData,
                t -> StringUtils.containsIgnoreCase(t.getLocation(), cmbLocations.getItem()) && StringUtils.containsIgnoreCase(t.getCategory(), cmbCategories.getItem())
        );
    }

    private void buildMainTable() {
        reference.setCellValueFactory(new PropertyValueFactory<>("reference"));
        barcode.setCellValueFactory(new PropertyValueFactory<>("barcode"));
        name.setCellValueFactory(new PropertyValueFactory<>("name"));
        category.setCellValueFactory(new PropertyValueFactory<>("category"));
        location.setCellValueFactory(new PropertyValueFactory<>("location"));
        units.setCellValueFactory(new PropertyValueFactory<>("stockQty"));
        calculated.setCellValueFactory(new PropertyValueFactory<>("calculatedQty"));

        mainTable.setItems(inventoryData);
        mainTableListener();
    }

    public void closePeriod() {
        if (Dialogs.showDialog(550, 200, Dialogs.CONFIRMATION, LocalResource.getString("dialog.confirmFinalizePeriod")
                + LocalResource.getString("dialog.confirmManagePeriodLine2"),
                (Stage) apAnchor.getScene().getWindow(), true) == 0) {
            saveRecord();
            Date startDate = (Date) DatabaseLogic.getInstance().getResult("select startdate from accountperiod order by sequenceid desc limit 1");
            Date endDate = (Date) DatabaseLogic.getInstance().getResult("select enddate from accountperiod order by sequenceid desc limit 1");
            buildStockReport(startDate, endDate);
            inventoryDataLogic.managePeriodRecord();
            try {
                inventoryDataLogic.closeAccountPeriod(DatabaseLogic.getInstance().getInteger("select sequenceid from accountperiod order by sequenceid desc limit 1"));
            } catch (BasicException ex) {
                Logger.getLogger(InventoryController.class.getName()).log(Level.SEVERE, null, ex);
            }
            reloadData();
        };

    }

    public void showReport() {
        buildStockReport(null, null);
    }

    public void buildStockReport(Date startDate, Date endDate) {
        saveRecord();
        //periodid, sequencestart, sequencend
        Integer accountingPeriod = DatabaseLogic.getInstance().getInteger("select sequenceid from accountperiod order by sequenceid desc limit 1");
        Integer stocksequencestart = DatabaseLogic.getInstance().getInteger("select stocksequencestart from accountperiod order by sequenceid desc limit 1");
        Integer stocksequenceend = DatabaseLogic.getInstance().getInteger("select stocksequenceend from accountperiod order by sequenceid desc limit 1");
        if (stocksequenceend == 0) {
            stocksequenceend = DatabaseLogic.getInstance().getInteger("select sequenceid from stockdiary order by sequenceid desc limit 1");
        };

        inventoryDataLogic.populateStockPeriodData(accountingPeriod, stocksequencestart, stocksequenceend);

        ResourceBundle bundle = LocalResource.getResource("report_labels");
        if (bundle == null) {
            return;
        }

        HashMap params = new HashMap();
        params.put("REPORT_RESOURCE_BUNDLE", bundle);
        params.put("DATEFORMAT", SystemProperty.DATE);
        params.put("REPORT_LOCALE", new Locale(SystemProperty.USERLANGUAGE, SystemProperty.USERCOUNTRY));

        if (startDate != null) {
            params.put("FROMDATE", startDate);
            params.put("TODATE", endDate);
        }

        String reportsFileLocation = System.getProperty("user.dir") + "/reports/mysql/";

        try {
            InputStream receiptReportStream = new FileInputStream(new File(reportsFileLocation + "stock_stocktaking.jrxml"));
            JasperDesign jd = JRXmlLoader.load(receiptReportStream);
            JRDesignQuery query = new JRDesignQuery();
            query.setText("select "
                    + " categoryname, "
                    + " openingvalue, "
                    + " deliveriesvalue, "
                    + " wastagevalue, "
                    + " breakagevalue, "
                    + " purchaseinvalue, "
                    + " transfersinvalue, "
                    + " transfersoutvalue, "
                    + " supplierreturnsvalue, "
                    + " refundsvalue, "
                    + " businessusevalue, "
                    + " actualsalescostvalue, "
                    + " actualsalesretailvalue, "
                    + " physicalstockvalue, "
                    + " salesincvalue "
                    + " from stockperiod "
                    + " order by categoryname ");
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
                Scene scene = new Scene(loader.load(), 1100, 750);
                scene.getStylesheets().add(LocalResource.cssResource);
                showStage.setScene(scene);
                showStage.initStyle(StageStyle.UNDECORATED);
                showStage.initModality(Modality.APPLICATION_MODAL);
                Stage current = (Stage) apAnchor.getScene().getWindow();
                showStage.setX(current.getX() + (current.getWidth() / 2) - 550);
                showStage.setY(current.getY() + (current.getHeight() / 2) - 375);
                showStage.setMinWidth(1100);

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
        mainTable.getSelectionModel().selectBelowCell();
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                mainTable.requestFocus();
            }
        });
    }

    @Override
    public void previousRow() {
        mainTable.getSelectionModel().selectAboveCell();
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                mainTable.requestFocus();
            }
        });
    }

    @Override
    public void refreshRecords() {

    }

    @Override
    public void resetFields() {
    }

    @Override
    public Boolean saveRecord() {
        DateFormat df = new SimpleDateFormat("MM-dd-yyyy");
        FilteredList<ProductInventoryTableInfo> saveList = new FilteredList<>(inventoryData, t -> t.getQty() >= 0);
        saveList.forEach(v -> {
            inventoryDataLogic.updateStockCount(v.getQty(), (v.getQty() == 0.00) ? null : v.getCountedDate(), v.getStockDiarySequence(), v.getId(), v.getLocationID());
        });
        reloadData();
        updateTable(0);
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

        Pattern p;
        Matcher m;

        p = Pattern.compile("^[A-Za-z0-9-_ /&]++$");
        m = p.matcher(searchStr);
        if (m.matches()) {
            if (searchStr.length() > 0) {
                resetFields();
                ObservableList<ProductInventoryTableInfo> search = mainTable.getItems();
                filteredList = new FilteredList<>(search,
                        t -> StringUtils.containsIgnoreCase(t.getName(), searchStr)
                        || StringUtils.containsIgnoreCase(t.getId(), searchStr)
                        || StringUtils.containsIgnoreCase(t.getReference(), searchStr)
                        || StringUtils.containsIgnoreCase(t.getBarcode(), searchStr)
                        || StringUtils.containsIgnoreCase(t.getCategory(), searchStr)
                        || StringUtils.containsIgnoreCase(t.getLocation(), searchStr)
                );
                updateTable(0);
            }
        } else {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.searchParserError"), (Stage) apAnchor.getScene().getWindow(), true);
        }
    }

    @Override
    public void updateRow(Integer oldRow, Object o) {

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
        filteredList = new FilteredList<>(inventoryData, t -> true);
        sortedData = new SortedList<>(filteredList);
        sortedData.comparatorProperty().bind(mainTable.comparatorProperty());
        mainTable.setItems(sortedData);
        mainTable.requestFocus();
        mainTable.getSelectionModel().select(0);
        mainTable.getFocusModel().focus(0);
    }

    @Override
    public void clearSearchResults() {
        filteredList = new FilteredList<>(inventoryData, t -> true);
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
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    @Override
    public void enableTableView() {
        
    }

}
