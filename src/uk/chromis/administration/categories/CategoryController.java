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
package uk.chromis.administration.categories;

import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.List;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.stage.Stage;
import org.apache.commons.lang.StringUtils;
import uk.chromis.administration.DatabaseLogic;
import uk.chromis.administration.base.BasePanelController;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.base.FieldChecks;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.custom.controls.ExtendedComboBox;
import uk.chromis.custom.controls.ImageEditor;
import uk.chromis.administration.KeyedData;
import uk.chromis.administration.main.Start;
import uk.chromis.custom.toggleswitch.ToggleSwitch;
import uk.chromis.pos.forms.LocalResource;

public class CategoryController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public ExtendedComboBox cmbParent;
    public HBox tableHBox;
    public Label lblPanelName;
    public Label lblSeletedTitle;
    public Pane paneImageBox;
    public TabPane tpDataPane;
    public TextField txtDisplayOrder, txtName, txtButtonText;
    public ToggleSwitch tswtDisplayButton, tswtAgeWarning, tswtShowText;
    public Label lblAge;
    public Spinner ageSpinner;

    public TableView<CategoryInfoTable> mainTable = new TableView<>();

    public TableColumn name, category, catOrder, age;

    private final CategoryDataLogic categoryDataLogic = new CategoryDataLogic();

    public ObservableList<CategoryInfoTable> categoryData = FXCollections.observableArrayList();

    private CategoryInfo selectedCategory = null;
    private CategoryInfoTable categoryInfo;

    private HashMap<String, String> entries;
    private List<FieldChecks> fields;

    //List for mainTable filtered lists
    private ObservableList<CategoryInfoTable> search = FXCollections.observableArrayList();
    private FilteredList<CategoryInfoTable> filteredList;
    private SortedList<CategoryInfoTable> sortedData;

    @Override
    public void reloadData() {
        categoryData = categoryDataLogic.getCategoriesForTableView(localGuid);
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

        lblPanelName.setText("");

        //Create entries for duplicate checks
        entries = new HashMap<>();
        entries.put("name", "Name already exists  \n");

        //Create fields for compulsory fields
        fields = new ArrayList<>();
        fields.add(new FieldChecks(txtName, "No 'Category Name' data entered. \n"));

        enableNumericOnly(txtDisplayOrder);

        setTextListener(txtName);
        setTextListener(txtDisplayOrder);

        txtButtonText.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(final ObservableValue<? extends String> ov, final String oldValue, final String newValue) {
                if (txtButtonText.getText().length() > 20) {
                    String s = txtButtonText.getText().substring(0, 20);
                    txtButtonText.setText(s);
                }
                dirty.setValue(true);
            }
        });

        tswtAgeWarning.selectedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (newValue) {
                ageSpinner.setDisable(false);
                lblAge.setDisable(false);
            } else {
                ageSpinner.setDisable(true);
                lblAge.setDisable(true);
            }
            dirty.set(true);
        });

        SpinnerValueFactory<Integer> valueFactoryPickup = new SpinnerValueFactory.IntegerSpinnerValueFactory(5, 75, 18);
        ageSpinner.setValueFactory(valueFactoryPickup);
        ageSpinner.valueProperty().addListener((obs, oldValue, newValue)
                -> dirty.setValue(true)
        );

        setComboListener(cmbParent);
        setToggleListener(tswtDisplayButton);
        setToggleListener(tswtShowText);

        cmbParent.setItemListWithNull(DatabaseLogic.getInstance().getKeyedData("select id, name from categories order by name"));

        buildMainTable();
        populateMainTable();

        addDirtyListener();
        dirty.setValue(false);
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

    public void buildMainTable() {
        name.setCellValueFactory(new PropertyValueFactory<>("name"));
        category.setCellValueFactory(new PropertyValueFactory<>("category"));
        catOrder.setCellValueFactory(new PropertyValueFactory<>("catOrder"));
        age.setCellValueFactory(new PropertyValueFactory<>("restrictedAge"));
        mainTable.setItems(categoryData);
        mainTableListener();
    }

    public void populateMainTable() {
        categoryData = categoryDataLogic.getCategoriesForTableView(localGuid);
        filteredList = new FilteredList<>(categoryData, t -> true);
        updateTable(0);
    }

    public void populateCategoryFields() {
        categoryInfo = mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
        selectedCategory = categoryDataLogic.getCategoryInfo(categoryInfo.getId());
        lblPanelName.setText(selectedCategory.getName());

        txtName.setText(selectedCategory.getName());
        cmbParent.setItemListWithNull(categoryDataLogic.getAllowedParents(selectedCategory.getID(), localGuid));
        cmbParent.setSelectedItem(selectedCategory.getParentID());
        cmbParent.setDisable(selectedCategory.isSystemObject());
        txtDisplayOrder.setText(selectedCategory.getCatOrderString());
        tswtDisplayButton.setSelected(selectedCategory.isAvailable());
        tswtShowText.setSelected(selectedCategory.getCatShowName());
        txtButtonText.setText(selectedCategory.getButtonText());
        imageEd.setImage(selectedCategory.getImage());
        tswtAgeWarning.setSelected(selectedCategory.isAgeRestricted());
        ageSpinner.setDisable(!selectedCategory.isAgeRestricted());
        ageSpinner.getEditor().setText((selectedCategory.isAgeRestricted()) ? String.valueOf(selectedCategory.getRestrictionAge()) : "18");
        actionButtons.enableAfterNewRecord(mainTable);
        dirty.setValue(false);
    }

    @Override
    public void addTableRow(Object o) {
        CategoryInfo c = (CategoryInfo) o;
        categoryData.add(new CategoryInfoTable(c.getID(), c.getName(), cmbParent.getDescription(c.getParentID()), c.getCatOrderString(), c.getRestrictionAge(), c.isSystemObject(), c.getSiteguid()));
        lblSeletedTitle.setText(LocalResource.getString("lbl.categories") + " :- " + mainTable.getItems().size() + " records");
        mainTable.getSelectionModel().select(mainTable.getItems().size() - 1);
        mainTable.scrollTo(mainTable.getItems().size() - 1);
    }

    @Override
    public void deleteRecord() {
        CategoryInfoTable category = (CategoryInfoTable) mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
        selectedCategory = categoryDataLogic.getCategoryInfo(category.getId());
        if (selectedCategory.isSystemObject()) {
            Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.deleteFailedContextSystem"),
                    (Stage) apAnchor.getScene().getWindow(), selectedCategory.getName(), true);
            return;
        }
        if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionDelete"),
                (Stage) apAnchor.getScene().getWindow(), selectedCategory.getName(), true) == 0) {
            try {
                categoryDataLogic.removeCategory().exec(new Object[]{selectedCategory.getID(), selectedCategory.getSiteguid()});
                resetFields();
                populateMainTable();
            } catch (BasicException e) {
                Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.deleteFailedContext"),
                        (Stage) apAnchor.getScene().getWindow(), selectedCategory.getName(), true);
            }
        }
    }

    @Override
    public void mainTableListener() {
        mainTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                mainTable.requestFocus();
                mainTable.getFocusModel().focus(mainTable.getSelectionModel().getSelectedIndex());
                populateCategoryFields();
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
        selectedCategory = new CategoryInfo();
        tpDataPane.getSelectionModel().selectFirst();
        ageSpinner.setDisable(true);
        ageSpinner.getEditor().setText("18");
        actionButtons.disableForNewRecord(mainTable);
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
        categoryData = categoryDataLogic.getCategoriesForTableView(localGuid);
        filteredList = new FilteredList<>(categoryData, t -> true);
        mainTable.getSortOrder().clear();
        mainTable.getSelectionModel().selectFirst();
        updateTable(0);
        actionButtons.enableAfterNewRecord(mainTable);
        dirty.setValue(false);
    }

    @Override
    public void resetFields() {
        txtName.setText("");
        cmbParent.getSelectionModel().clearSelection();
        txtDisplayOrder.setText("");
        imageEd.setImage(null);
        tswtDisplayButton.setSelected(true);
        tswtShowText.setSelected(true);
        tswtAgeWarning.setSelected(false);
        ageSpinner.getEditor().setText("18");
        txtButtonText.setText("");
        selectedCategory = new CategoryInfo();
        dirty.setValue(false);
    }

    @Override
    public Boolean saveRecord() {
        if (!checkCompulsoryFields(fields, (Stage) apAnchor.getScene().getWindow())) {
            return false;
        }

        Object[] record = new Object[11];
        record[1] = txtName.getText();
        record[2] = cmbParent.getSelectedKey();
        record[3] = imageEd.getImage();
        record[4] = tswtShowText.isSelected();
        record[5] = tswtDisplayButton.isSelected();
        record[6] = txtButtonText.getText();
        if (txtDisplayOrder.getText().isEmpty()) {
            record[7] = null;
        } else {
            record[7] = Integer.valueOf(txtDisplayOrder.getText());
        }
        record[8] = (tswtAgeWarning.isSelected()) ? ((Integer) ageSpinner.getValue() == 0) ? -1 : ageSpinner.getValue() : -1;
        record[9] = false;
        record[10] = localGuid;

        //Load details from the user interface into a new object array
        if (selectedCategory.getID() == null) {
            String id = UUID.randomUUID().toString();
            record[0] = id;
            selectedCategory.setID(id);
            List<KeyedData> results = categoryDataLogic.getCategoryFieldChecks(txtName.getText(), (String) record[0]);
            if (!checkForDuplicateEntries(results, entries)) {
                selectedCategory.setID(null);
                return false;
            }

            try {
                categoryDataLogic.insertCategory().exec(record);
                dirty.setValue(false);
                addTableRow(categoryDataLogic.getCategoryInfo(id));
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Save Error");
                return false;
            }
        } else {
            //this is an update
            record[0] = selectedCategory.getID();
            record[9] = selectedCategory.isSystemObject();
            List<KeyedData> results = categoryDataLogic.getCategoryFieldChecks(txtName.getText(), (String) record[0]);
            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }
            try {
                categoryDataLogic.updateCategory().exec(record);
                dirty.setValue(false);
                updateRow(mainTable.getSelectionModel().getSelectedIndex(), categoryDataLogic.getCategoryInfo(selectedCategory.getID()));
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
        td = createTextDialog(actionButtons, "txtDialog.searchCategory");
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

            if (categoryDataLogic.searchByValue(searchStr.substring(1), localGuid) != null) {
                search = categoryDataLogic.searchByValue(searchStr.substring(1), localGuid);
                filteredList = new FilteredList<>(search, t -> true);
            } else {
                filteredList = new FilteredList<>(search, t -> false);
            }
            updateTable(0);
            return;
        }

        Pattern p;
        Matcher m;

        p = Pattern.compile("^[A-Za-z0-9-_ /&]++$");
        m = p.matcher(searchStr);
        if (m.matches()) {
            if (searchStr.length() > 0) {
                resetFields();
                ObservableList<CategoryInfoTable> search = mainTable.getItems();
                filteredList = new FilteredList<>(search,
                        t -> StringUtils.containsIgnoreCase(t.getName(), searchStr)
                        || StringUtils.containsIgnoreCase(t.getId(), searchStr)
                        || StringUtils.containsIgnoreCase(t.getCategory(), searchStr)
                );
                updateTable(0);
            }
        } else {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.searchParserError"), (Stage) apAnchor.getScene().getWindow(), true);
        }
    }

    @Override
    public void updateRow(Integer newRow, Object o) {
        CategoryInfo c = (CategoryInfo) o;
        ObservableList<CategoryInfoTable> tempList = FXCollections.observableArrayList();
        filteredList.forEach(f -> {
            if (f.getId().equals(c.getID())) {
                tempList.add(new CategoryInfoTable(c.getID(), c.getName(), cmbParent.getDescription(c.getParentID()), c.getCatOrderString(), c.getRestrictionAge(), c.isSystemObject(), c.getSiteguid()));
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
        filteredList = new FilteredList<>(categoryData, t -> true);
        sortedData = new SortedList<>(filteredList);
        sortedData.comparatorProperty().bind(mainTable.comparatorProperty());
        mainTable.setItems(sortedData);
        lblSeletedTitle.setText(LocalResource.getString("lbl.categories") + " :- " + mainTable.getItems().size() + " records");
        mainTable.requestFocus();
        mainTable.getSelectionModel().select(0);
        mainTable.getFocusModel().focus(0);
    }

    @Override
    public void clearSearchResults() {
        filteredList = new FilteredList<>(categoryData, t -> true);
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
        lblSeletedTitle.setText(LocalResource.getString("lbl.categories") + " :- " + mainTable.getItems().size() + " records");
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
