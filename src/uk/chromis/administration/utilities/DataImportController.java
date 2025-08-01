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

import com.opencsv.CSVReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.util.*;
import java.util.List;
import javafx.collections.*;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.concurrent.Service;
import javafx.concurrent.Task;
import javafx.concurrent.WorkerStateEvent;
import javafx.event.EventHandler;
import javafx.scene.control.TableColumn.CellDataFeatures;
import javafx.scene.control.TableColumn.CellEditEvent;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Callback;
import org.apache.commons.validator.GenericValidator;
import uk.chromis.custom.toggleswitch.ToggleSwitch;
import uk.chromis.administration.DatabaseLogic;
import uk.chromis.administration.base.BasePanelController;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.categories.CategoryDataLogic;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.locations.LocationDataLogic;
import uk.chromis.administration.main.Start;
import uk.chromis.administration.products.ProductData;
import uk.chromis.administration.products.ProductDataLogic;
import uk.chromis.administration.products.ProductInfo;
import uk.chromis.administration.tax.TaxDataLogic;
import uk.chromis.basic.BasicException;
import uk.chromis.custom.controls.ExtendedComboBox;
import uk.chromis.administration.KeyedData;
import uk.chromis.administration.products.TierPricing;
import uk.chromis.globals.IconFactory;
import uk.chromis.pos.forms.AppConfig;
import uk.chromis.pos.forms.LocalResource;

public class DataImportController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;

    public Pane paneButtons;

    public TabPane tpDataPane;
    public Tab importProduct;

    public TableView mainTable = new TableView();
    public TableView<ImportMappingInfo> mappingTable = new TableView();

    public Button btnImport, btnDeleteProfile;
    public TextField txtSelectedFile;
    public TextArea fieldDetails;
    public ToggleSwitch headerRow, taxInclusive, tswtcreateNewCategory, tswtUpdateCategory, tswtUpdateTax;
    public ToggleSwitch inCatalog;
    public ExtendedComboBox tableName;
    public ComboBox sourceName, cmbProfile;
    public ExtendedComboBox cmbCategory, cmbTaxCat, cmbLocation, targetName;

    public Label lblRecordCount;

    public TableColumn source, target, dataType;
    public ProgressIndicator progressIndicator;
    public Pane progressPane;

    public Pane detailspane;
    public Pane mappingpane;
    public Pane productpane;

    public TableColumn errorMessage = new TableColumn("");

    private final ObservableList<ObservableList> csvData = FXCollections.observableArrayList();
    private final ObservableList<ObservableList> csvBadData = FXCollections.observableArrayList();
    private final ArrayList<TableColumn> columns = new ArrayList<>();
    private final ArrayList<KeyedData> importColumns = new ArrayList<>();
    private final ObservableList<ImportMappingInfo> mappingData = FXCollections.observableArrayList();
    private List<TableMappingInfo> targetFields = new ArrayList<>();
    private List<String> profileList = new ArrayList<>();

    private final ImportDataLogic importDataLogic = new ImportDataLogic();
    private final ProductDataLogic productDataLogic = new ProductDataLogic();
    private final CategoryDataLogic categoryDataLogic = new CategoryDataLogic();
    private final TaxDataLogic taxDataLogic = new TaxDataLogic();
    private final LocationDataLogic locationsDataLogic = new LocationDataLogic();

    private Button btnOpenFile, btnReset, btnUpload;

    private String lastFolder, category, taxCat, location, result, fileName;

    private HashMap<String, Integer> colMappings = new HashMap();

    private LinkedHashSet compulsoryFields;

    private File selectedFile;
    private Boolean doSave = true;
    private final ProgressService progress = new ProgressService();

    @Override
    public void reloadData() {
        cmbCategory.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from categories order by name")));
        cmbTaxCat.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from taxcategories order by name")));
        cmbCategory.getSelectionModel().selectFirst();
        cmbTaxCat.getSelectionModel().selectFirst();

        List<KeyedData> locations = new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from locations order by name"));
        cmbLocation.setItemList(locations);

        resetFields();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        //lock width & height to internal anchor
        apAnchor.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
        apAnchor.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(25));

        apAnchor.getChildren().add(actionButtons);
        actionButtons.addButtonListener(mainTable, this);
        actionButtons.removeAllButtons();

        btnOpenFile = new Button("", IconFactory.getIconImage("file.png"));
        actionButtons.addNewButton(btnOpenFile, "tooltip.selectImportFile");
        actionButtons.addNewButton(actionButtons.btnRefresh, "tooltip.reloadFile");
        btnReset = new Button("", IconFactory.getIconImage("sync.png"));
        actionButtons.addNewButton(btnReset, "tooltip.clearFileDetails");
        btnUpload = new Button("", IconFactory.getIconImage("upload.png"));
        actionButtons.addNewButton(btnUpload, "tooltip.processImport");

        actionButtons.addNewButton(actionButtons.btnSave, "tooltip.saveProfile");

        tableName.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select distinct targettable, targetdescription from importmappings order by targettable")));

        cmbCategory.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from categories order by name")));
        cmbTaxCat.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from taxcategories order by name")));
        cmbCategory.getSelectionModel().selectFirst();
        cmbTaxCat.getSelectionModel().selectFirst();
        category = cmbCategory.getSelectedKey();
        taxCat = cmbTaxCat.getSelectedKey();

        List<KeyedData> locations = new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from locations order by name"));
        cmbLocation.setItemList(locations);
        cmbLocation.getSelectionModel().selectFirst();

        btnImport.setDisable(true);
        btnDeleteProfile.setDisable(true);
        buildMappingTable();
        mainTableListener();
        addNewButtonListeners();
        tableName.getSelectionModel().selectFirst();

        lastFolder = AppConfig.getString("import.lastfolder");

        //progress indicator visible only when the service is running
        progressPane.visibleProperty().bind(progress.runningProperty());
        progress.setOnSucceeded(new EventHandler<WorkerStateEvent>() {
            @Override
            public void handle(WorkerStateEvent workerStateEvent) {
                String result = progress.getValue();
                lblRecordCount.setText("Records : " + mainTable.getItems().size());
            }
        });

        progress.setOnFailed(new EventHandler<WorkerStateEvent>() {
            @Override
            public void handle(WorkerStateEvent workerStateEvent) {
                lblRecordCount.setText("Records : " + mainTable.getItems().size());
            }
        });

        fieldDetails.setText("");
        fieldDetails.setWrapText(true);

        targetName.setItemListWithNull(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select fielddetails, commonname from importmappings order by commonname")));

        targetName.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {

            if (targetName.getSelectedKey() == null) {
                fieldDetails.setText("");
            } else {
                fieldDetails.setText(LocalResource.getString(targetName.getSelectedKey()));
            }

        });
        lblRecordCount.setText("");
        
        headerRow.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
           populateMainTable();
        });
        
    }

    private void processImport() {
        switch (tableName.getSelectedKey()) {
            case "products":
                productImport();
                lblRecordCount.setText("Records : " + mainTable.getItems().size());
                break;

        }
    }

    public void startImport() {
        progress.restart();
    }

    private Object[] newProduct() {
        Object[] record = new Object[ProductData.FIELD_COUNT];
        record[ProductData.INDEX_REFERENCE] = null;
        record[ProductData.INDEX_CODE] = null;
        record[ProductData.INDEX_NAME] = null;
        record[ProductData.INDEX_PRICEBUY] = 0.00;
        record[ProductData.INDEX_PRICESELL] = 0.00;
        record[ProductData.INDEX_PRICESELLINC] = 0.00;
        record[ProductData.INDEX_CATEGORY] = "";
        record[ProductData.INDEX_TAXCAT] = "";
        record[ProductData.INDEX_ATTRIBUTESET_ID] = null;
        record[ProductData.INDEX_ISCOM] = false;
        record[ProductData.INDEX_ISSCALE] = false;
        record[ProductData.INDEX_ISKITCHEN] = false;
        record[ProductData.INDEX_ISSERVICE] = false;
        record[ProductData.INDEX_DISPLAY] = null;
        record[ProductData.INDEX_ATTRIBUTES] = null;
        record[ProductData.INDEX_ISVPRICE] = false;
        record[ProductData.INDEX_ISVERPATRIB] = false;
        record[ProductData.INDEX_WARRANTY] = false;
        record[ProductData.INDEX_IMAGE] = null;
        record[ProductData.INDEX_ALIAS] = null;
        record[ProductData.INDEX_ALWAYSAVAILABLE] = false;
        record[ProductData.INDEX_CANDISCOUNT] = -1.00;
        record[ProductData.INDEX_CATORDER] = null;
        record[ProductData.INDEX_MANAGESTOCK] = true;
        record[ProductData.INDEX_COMMISSION] = 0.00;
        record[ProductData.INDEX_REMOTEDISPLAY] = false;
        record[ProductData.INDEX_BURNVALUE] = 0;
        record[ProductData.INDEX_EARNVALUE] = 0;
        record[ProductData.INDEX_LOYALTYMULTIPLIER] = 1.00;
        record[ProductData.INDEX_SELLUNIT] = "000-each";
        record[ProductData.INDEX_STOCKUNIT] = "000-each";
        record[ProductData.INDEX_BUYUNIT] = "000-each";
        record[ProductData.INDEX_AGERESTRICTED] = -1;
        record[ProductData.INDEX_ISRECIPE] = false;
        record[ProductData.INDEX_ISINGREDIENT] = false;
        record[ProductData.INDEX_RETIRED] = false;
        record[ProductData.INDEX_AUXILIARYPERMITTED] = false;
        record[ProductData.INDEX_SYSTEMOBJECT] = false;
        record[ProductData.INDEX_SITEGUID] = localGuid;
        record[ProductData.INDEX_ISCATALOG] = inCatalog.isSelected();
        record[ProductData.INDEX_AVERAGECOST] = 0.0;
        record[ProductData.INDEX_DISPLAYID] = 1;
        record[ProductData.INDEX_KITCHENDESCRIPTION] = null;
        return record;
    }

    private void productImport() {
        List<Object> tmpList = new ArrayList();
        Object[] stockCurrent = new Object[3];

        csvBadData.clear();
        mainTable.getItems().forEach(r -> {
            Object[] record = newProduct();
            int row = 0;
            for (Object name : (ObservableList) r) {
                tmpList.add((Object) name);
            }

            location = "";
            result = "";
            doSave = true;
            mappingTable.getItems().forEach(t -> {
                switch (t.getDatatype()) {
                    case "String":
                        if (t.getColumnIndex() == -1) {
                            location = ((String) tmpList.get(colMappings.get(t.getSource()))).trim();
                        } else {
                            record[t.getColumnIndex()] = ((String) tmpList.get(colMappings.get(t.getSource()))).trim();
                        }
                        break;
                    case "Double":
                        Double doubleValue = getDoubleValue((String) tmpList.get(colMappings.get(t.getSource())));
                        if (doubleValue == null) {
                            result = "Double Number Error";
                        } else {
                            record[t.getColumnIndex()] = doubleValue;
                        }
                        break;
                    case "Boolean":
                        Boolean booleanValue = getBooleanValue((String) tmpList.get(colMappings.get(t.getSource())));
                        if (booleanValue == null) {
                            result = "Boolean Error";
                        } else {
                            record[t.getColumnIndex()] = booleanValue;
                        }
                        break;
                    case "Integer":
                        Integer intValue = getIntegerValue((String) tmpList.get(colMappings.get(t.getSource())));
                        if (intValue == null) {
                            result = "Integer Numeric Error";
                        } else {
                            record[t.getColumnIndex()] = intValue;
                        }
                        break;
                }
            });

            if (result.contains("Error")) {
                ((ObservableList) r).set(((ObservableList) r).size() - 1, result);
                csvBadData.add((ObservableList) r);
                doSave = false;
            }

            String reference = (String) record[ProductData.INDEX_REFERENCE];
            String code = (String) record[ProductData.INDEX_CODE];
            String name = (String) record[ProductData.INDEX_NAME];

            result = getProductRecord(reference, code, name);
            if (result.contains("Error")) {
                ((ObservableList) r).set(((ObservableList) r).size() - 1, result);
                csvBadData.add((ObservableList) r);
                doSave = false;
            }

            if (DatabaseLogic.getInstance().checkExists("categories", "name", record[ProductData.INDEX_CATEGORY].toString(), localGuid)) {
                record[ProductData.INDEX_CATEGORY] = categoryDataLogic.getCategoryID(record[ProductData.INDEX_CATEGORY].toString(), localGuid);
            } else if (tswtcreateNewCategory.isSelected() && !record[ProductData.INDEX_CATEGORY].toString().isBlank()) {
                Object[] category = new Object[5];
                category[0] = UUID.randomUUID().toString();
                category[1] = record[ProductData.INDEX_CATEGORY].toString();
                category[2] = record[ProductData.INDEX_CATEGORY].toString();
                category[3] = true;
                category[4] = localGuid;
                try {
                    categoryDataLogic.insertImportCategory().exec(category);
                    record[ProductData.INDEX_CATEGORY] = (String) category[0];
                } catch (BasicException ex) {
                    ((ObservableList) r).set(((ObservableList) r).size() - 1, "Product Save failed, unable to create new Category");
                    doSave = false;
                    csvBadData.add((ObservableList) r);
                }
            } else {
                record[ProductData.INDEX_CATEGORY] = cmbCategory.getSelectedKey();
            }

            if (DatabaseLogic.getInstance().checkExists("taxes", "name", record[ProductData.INDEX_TAXCAT].toString(), localGuid)) {
                record[ProductData.INDEX_TAXCAT] = taxDataLogic.getTaxID(record[ProductData.INDEX_TAXCAT].toString(), localGuid);
            } else {
                record[ProductData.INDEX_TAXCAT] = cmbTaxCat.getSelectedKey();
            }

            if (doSave) {
                if ((Double) record[ProductData.INDEX_PRICESELLINC] != 0.00) {
                    record[ProductData.INDEX_PRICESELL] = ((Double) record[ProductData.INDEX_PRICESELLINC] / (1.0 + taxDataLogic.getTaxRate((String) record[ProductData.INDEX_TAXCAT])));
                } else {
                    record[ProductData.INDEX_PRICESELLINC] = (Double) record[ProductData.INDEX_PRICESELL] + ((Double) record[ProductData.INDEX_PRICESELL] * taxDataLogic.getTaxRate((String) record[ProductData.INDEX_TAXCAT]));
                }

                if (getProductRecord(reference, code, name).equalsIgnoreCase("new")) {
                    record[0] = UUID.randomUUID().toString();

                    List<TierPricing> prices = new ArrayList();

                    for (int i = prices.size(); i < 5; i++) {
                        prices.add(new TierPricing(0, 0.00, 0.00));
                    }

                    record[ProductData.INDEX_PRICING] = prices;

                    try {
                        if (record[ProductData.INDEX_DISPLAY] == null) {
                            record[ProductData.INDEX_DISPLAY] = "<html>" + record[ProductData.INDEX_NAME];
                        }
                        productDataLogic.productImportInsert(record);
                        if ((Boolean) record[ProductData.INDEX_MANAGESTOCK]) {
                            stockCurrent[1] = record[0];
                            stockCurrent[2] = localGuid;
                            if (DatabaseLogic.getInstance().checkExists("locations", "name", location, localGuid)) {
                                stockCurrent[0] = locationsDataLogic.getLocationID(location, localGuid);
                            } else {
                                stockCurrent[0] = cmbLocation.getSelectedKey();
                            };
                        }
                        productDataLogic.createStockRecord().exec(stockCurrent);
                    } catch (BasicException ex) {
                        ((ObservableList) r).set(((ObservableList) r).size() - 1, "Product Save failed");
                        csvBadData.add((ObservableList) r);
                    }
                } else {
                    record[0] = getProductRecord(reference, code, name);
                    ProductInfo prod = productDataLogic.getProduct(record[0].toString());
                    if (!tswtUpdateCategory.isSelected()) {
                        record[ProductData.INDEX_CATEGORY] = prod.getCategory();
                    }
                    if (!tswtUpdateTax.isSelected()) {
                        record[ProductData.INDEX_TAXCAT] = prod.getTaxcat();
                    }
                    try {
                        productDataLogic.productImportUpdate().exec(record);
                    } catch (BasicException ex) {
                        ((ObservableList) r).set(((ObservableList) r).size() - 1, "Product Update - Save failed");
                        csvBadData.add((ObservableList) r);
                    }
                }
            }
            tmpList.clear();
        });

        //Rebuild with any items that failed
        csvData.clear();
        csvBadData.forEach(l -> {
            csvData.add((ObservableList) l);
        });
        progress.cancel();
        lblRecordCount.setText("Records : " + mainTable.getItems().size());
    }

    public void deleteProfile() {
        if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.removeProfile"), (Stage) apAnchor.getScene().getWindow(), cmbProfile.getSelectionModel().getSelectedItem().toString(), true) == 0) {
            try {
                importDataLogic.removeProfile(cmbProfile.getSelectionModel().getSelectedItem().toString());
                cmbProfile.getItems().clear();
                profileList = importDataLogic.getProfileList(tableName.getSelectedKey());
                profileList.forEach(t -> {
                    cmbProfile.getItems().add(t.toString());
                });
                mappingData.clear();
            } catch (BasicException ex) {
                Logger.getLogger(DataImportController.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

    private Boolean getBooleanValue(String value) {
        if (value != null && (value.equalsIgnoreCase("true") || value.equals("1"))) {
            return true;
        } else if (value != null && (value.equalsIgnoreCase("false") || value.equals("0"))) {
            return false;
        }
        return false;
    }

    private Double getDoubleValue(String value) {
        if (!GenericValidator.isDouble(value)) {
            return null;
        };
        return Double.valueOf(value);
    }

    private Integer getIntegerValue(String value) {
        if (!GenericValidator.isInt(value)) {
            return null;
        };
        return Integer.valueOf(value);
    }

    private String getProductRecord(String reference, String code, String name) {
        Object[] myprod = new Object[4];
        myprod[0] = reference;
        myprod[1] = code;
        myprod[2] = name;
        myprod[3] = localGuid;
        try {
            return (importDataLogic.getProductRecordType(myprod));
        } catch (BasicException ex) {

        }
        return "Exception";
    }

    private void buildMappingTable() {
        source.setCellValueFactory(new PropertyValueFactory<>("source"));
        target.setCellValueFactory(new PropertyValueFactory<>("commonname"));
        dataType.setCellValueFactory(new PropertyValueFactory<>("datatype"));

        mappingTable.setItems(mappingData);

        mappingTable.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent t) {
                if (t.getButton() == MouseButton.SECONDARY) {
                    if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.removeMapping"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
                        mappingTable.getItems().removeAll(mappingTable.getSelectionModel().getSelectedItems());
                        targetName.setItemListWithNull(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select fielddetails, commonname from importmappings order by commonname")));
                        mappingTable.getItems().forEach(a -> {
                            for (int j = 0; j < targetName.getItems().size(); j++) {
                                KeyedData key = (KeyedData) targetName.getItems().get(j);
                                if (key.getName().equalsIgnoreCase(a.getCommonname())) {
                                    targetName.getItems().remove(new KeyedData(key.getId(), key.getName()));
                                    break;
                                }
                            }
                        });
                    }
                }
            }
        }
        );
    }

    public void importProfile() {
        if (cmbProfile.getSelectionModel().getSelectedItem() != null) {
            List<ImportMappingInfo> profileData = new ArrayList<>();
            profileData = importDataLogic.getProfileMappingDetails(cmbProfile.getSelectionModel().getSelectedItem().toString());
            mappingTable.getItems().clear();
            targetName.getItems().clear();
            targetName.setItemListWithNull(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select fielddetails, commonname from importmappings order by commonname")));

            profileData.forEach(t -> {
                mappingData.add(new ImportMappingInfo(t.getTableName(), t.getSource(), t.getTarget(), t.getCommonname(), t.getDatatype(), t.getColumnIndex()));
                for (int j = 0; j < targetName.getItems().size(); j++) {
                    KeyedData key = (KeyedData) targetName.getItems().get(j);
                    if (key.getName().equalsIgnoreCase(t.getCommonname())) {
                        targetName.getItems().remove(new KeyedData(key.getId(), key.getName()));
                        break;
                    }
                }
            });
        }
    }

    public void addMappingEntry() {
        targetFields.forEach(t -> {
            if (targetName.getSelectionModel().getSelectedItem() != null && t.getCommonname().equals(targetName.getItem())) {
                mappingData.add(new ImportMappingInfo(tableName.getSelectedKey(), sourceName.getSelectionModel().getSelectedItem().toString(),
                        t.getTarget(), t.getCommonname(), t.getDatatype(), t.getColumnIndex()));
                targetName.getItems().remove(new KeyedData(targetName.getSelectedKey(), t.getCommonname()));
                targetName.getSelectionModel().clearSelection();
            }
        });
    }

    private void addNewButtonListeners() {
        btnReset.setOnAction(e -> {
            resetFields();
        });

        btnUpload.setOnAction(e -> {
            startImport();
        });

        btnOpenFile.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            File selectedFile;
            File userDirectory = new File(lastFolder == null ? "C:/" : lastFolder);
            fileChooser.setInitialDirectory(userDirectory);
            fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Comma delimited", "*.csv"), new FileChooser.ExtensionFilter("All Files", "*.*"));
            try {
                selectedFile = fileChooser.showOpenDialog(Start.BASESTAGE);
            } catch (Exception ex) {
                userDirectory = new File("C:/");
                fileChooser.setInitialDirectory(userDirectory);
                fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Comma delimited", "*.csv"), new FileChooser.ExtensionFilter("All Files", "*.*"));
                selectedFile = fileChooser.showOpenDialog(Start.BASESTAGE);
            }
            if (selectedFile != null) {
                txtSelectedFile.setText(selectedFile.getName());
                fileName = selectedFile.getPath().trim();
                populateMainTable();
                AppConfig.put("import.lastfolder", selectedFile.getParent());
            } else {
                resetFields();
                txtSelectedFile.setText("");
            }
        });

        tableName.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            targetName.getItems().clear();
            targetFields = importDataLogic.getTableMappingDetails(tableName.getSelectedKey());
            targetFields.forEach(t -> {
                targetName.getItems().add(t.getCommonname());
            });

            cmbProfile.getItems().clear();
            profileList = importDataLogic.getProfileList(tableName.getSelectedKey());
            profileList.forEach(t -> {
                cmbProfile.getItems().add(t.toString());
            });

        });

        cmbProfile.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            btnImport.setDisable(cmbProfile.getSelectionModel().isEmpty());
            btnDeleteProfile.setDisable(cmbProfile.getSelectionModel().isEmpty());
        });

        cmbCategory.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            category = cmbCategory.getSelectedKey();
        });

        cmbTaxCat.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            taxCat = cmbTaxCat.getSelectedKey();
        });
    }

    private void populateMainTable() {
        if (fileName == null || fileName.isBlank()) {
            return;
        }
        colMappings = new HashMap();
        sourceName.getItems().clear();;
        csvData.clear();
        mainTable.getColumns().clear();
        columns.clear();
        List<List<String>> records = new ArrayList<List<String>>();
        CSVReader csvReader;
        try {
            csvReader = new CSVReader(new FileReader(fileName));
            String[] values = null;
            while ((values = csvReader.readNext()) != null) {
                String[] newArray = Arrays.copyOf(values, values.length + 1);
                records.add(Arrays.asList(newArray));
            }
        } catch (FileNotFoundException ex) {
            Logger.getLogger(DataImportController.class
                    .getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            Logger.getLogger(DataImportController.class
                    .getName()).log(Level.SEVERE, null, ex);
        }

        records.stream().map(dataList -> {
            ObservableList<String> row = FXCollections.observableArrayList();
            dataList.forEach(rowData -> {
                row.add(rowData);
            });
            return row;
        }).forEachOrdered(row -> {
            csvData.add(row);
        });

        List<String> cols = records.get(0);
        TableColumn cl = null;
        for (int i = 0; i < cols.size() - 1; i++) {
            if (headerRow.isSelected()) {
                cl = new TableColumn(cols.get(i));
                sourceName.getItems().add(cols.get(i));
                colMappings.put(cols.get(i), i);
            } else {
                cl = new TableColumn("Column" + i);
                sourceName.getItems().add("Column" + i);
                colMappings.put("Column" + i, i);
            }

            final int j = i;

            cl.setCellFactory(TextFieldTableCell.<String>forTableColumn());
            cl.getStyleClass().add("left");
            cl.setCellValueFactory(new Callback<CellDataFeatures<ObservableList, String>, ObservableValue<String>>() {
                public ObservableValue<String> call(CellDataFeatures<ObservableList, String> param) {
                    return new SimpleStringProperty(param.getValue().get(j).toString());
                }
            });

            cl.setOnEditCommit(new EventHandler<CellEditEvent<ObservableList, String>>() {
                @Override
                public void handle(CellEditEvent<ObservableList, String> t) {
                    ((ObservableList) t.getTableView().getItems().get(t.getTablePosition().getRow())).set(j, t.getNewValue());
                }
            }
            );
            columns.add(cl);
        }

        errorMessage.setEditable(false);
        errorMessage.setMinWidth(400);
        errorMessage.setCellFactory(TextFieldTableCell.<String>forTableColumn());
        errorMessage.getStyleClass().add("left");
        errorMessage.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        errorMessage.setCellValueFactory(new Callback<CellDataFeatures<ObservableList, String>, ObservableValue<String>>() {
            public ObservableValue<String> call(CellDataFeatures<ObservableList, String> param) {
                if (param.getValue().get(cols.size() - 1) == null) {
                    return new SimpleStringProperty("");
                } else {
                    return new SimpleStringProperty(param.getValue().get(cols.size() - 1).toString());
                }
            }
        });

        columns.add(errorMessage);
        mainTable.getColumns().addAll(columns);
        if (headerRow.isSelected()) {
            csvData.remove(0);
        }
        mainTable.setItems(csvData);
        lblRecordCount.setText("Records : " + mainTable.getItems().size());

        sourceName.getSelectionModel().selectFirst();
    }

    @Override
    public void addTableRow(Object o) {
    }

    @Override
    public void deleteRecord() {

    }

    @Override
    public void mainTableListener() {
        mainTable.addEventHandler(MouseEvent.MOUSE_CLICKED, new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent t) {
                if (t.getButton() == MouseButton.SECONDARY) {
                    if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.removeRow"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
                        mainTable.getItems().removeAll(mainTable.getSelectionModel().getSelectedItems());
                    }
                }
                lblRecordCount.setText("Records : " + mainTable.getItems().size());
            }
        });
    }

    @Override
    public void newRecord() {
        mainTable.getItems().forEach(r -> {
            List<String> tmpLst = new ArrayList();
            for (Object name : (ObservableList) r) {
                tmpLst.add((String) name);
            }
        });
    }

    @Override
    public void nextRow() {

    }

    @Override
    public void previousRow() {
    }

    @Override
    public void refreshRecords() {
        populateMainTable();
        lblRecordCount.setText("Records : " + mainTable.getItems().size());
    }

    @Override
    public void resetFields() {
        targetName.setItemListWithNull(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select fielddetails, commonname from importmappings order by commonname")));
        cmbCategory.getSelectionModel().selectFirst();
        cmbTaxCat.getSelectionModel().selectFirst();
        cmbLocation.getSelectionModel().selectFirst();
        tableName.getSelectionModel().selectFirst();

        colMappings = new HashMap();
        sourceName.getItems().clear();;
        csvData.clear();
        columns.clear();
        fileName = null;
        selectedFile = null;
        sourceName.getItems().clear();
        txtSelectedFile.setText("");
        headerRow.setSelected(false);
        mainTable.getColumns().clear();
        cmbProfile.getSelectionModel().clearSelection();
        mappingData.clear();
        tswtUpdateCategory.setSelected(false);
        tswtUpdateTax.setSelected(false);
        tswtcreateNewCategory.setSelected(false);
        inCatalog.setSelected(true);
        lblRecordCount.setText("Records : 0");

    }

    @Override
    public Boolean saveRecord() {
        String searchStr = null;
        if (cmbProfile.getSelectionModel().getSelectedItem() != null) {
            td = createTextDialog(actionButtons, "lbl.profileName", cmbProfile.getSelectionModel().getSelectedItem().toString());
        } else {
            td = createTextDialog(actionButtons, "lbl.profileName");
        }
        Optional<String> result = td.showAndWait();
        if (result.isPresent()) {
            searchStr = result.get();
            if (searchStr.isBlank()) {
                Dialogs.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.entryProfileName"), (Stage) apAnchor.getScene().getWindow(), true);
                return false;
            }
        } else {
            return false;
        }

        try {
            importDataLogic.removeProfile(searchStr);
            importDataLogic.saveImportProfiles().exec(new Object[]{searchStr, mappingTable});
            cmbProfile.getItems().clear();
            profileList = importDataLogic.getProfileList(tableName.getSelectedKey());
            profileList.forEach(t -> {
                cmbProfile.getItems().add(t.toString());
            });
            mappingData.clear();
        } catch (BasicException ex) {
            Logger.getLogger(DataImportController.class
                    .getName()).log(Level.SEVERE, null, ex);
        }
        return false;
    }

    @Override
    public void searchRecords() {

    }

    @Override
    public void updateRow(Integer oldRow, Object o) {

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

    public class ProgressService extends Service<String> {

        @Override
        protected Task<String> createTask() {
            return new Task<String>() {
                @Override
                protected String call() throws Exception {
                    processImport();
                    String res = "alldone";
                    Thread.sleep(1000);
                    return res;
                }
            };
        }
    }
}
