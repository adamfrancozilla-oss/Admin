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
package uk.chromis.administration.roles;

import java.io.File;
import java.io.IOException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import java.net.URL;
import java.sql.SQLException;
import java.util.*;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.ListChangeListener;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.apache.commons.lang.StringUtils;
import uk.chromis.administration.DatabaseLogic;
import uk.chromis.administration.base.BasePanelController;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.base.FieldChecks;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.main.Start;
import uk.chromis.administration.reporting.ReportDataLogic;
import uk.chromis.administration.reporting.ReportDefinitionInfo;
import uk.chromis.basic.BasicException;
import uk.chromis.administration.KeyedData;
import uk.chromis.custom.checktreeview.CheckTreeView;
import uk.chromis.globals.IconFactory;
import uk.chromis.globals.SystemProperty;
import uk.chromis.pos.forms.LocalResource;

public class RolesController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public HBox treeBox;
    public Label lblPanelName, lblSeletedTitle;
    public Label lblDescription;
    public Pane treePane;
    public Separator separator;
    public Spinner spinRightsLevel;
    public Tab tabCustomPermissions;
    public Tab tabRoles;
    public Tab tabPermissionRights;
    public Tab tabReports;
    public TabPane tpDataPane;
    public TableView<CustomInfoTable> customTable = new TableView<>();
    public TableView<RolesInfoTable> mainTable = new TableView<>();
    public TextArea txtCPDescription;
    public TextField txtCPClassName;
    public TextField txtCPName;
    public TextField txtCPSection;
    public TextField txtName;
    public TextField txtReportRoleName;
    public TableColumn roleName;
    public TableColumn permLevel;
    public TableColumn displayName;
    public TableColumn className;
    public ImageView reportImage;
    public BorderPane imagePane;

    private CheckBoxTreeItem sectionBranch;
    private CheckBoxTreeItem reportSectionBranch;
    private CustomInfoTable customInfo;
    private List<DBPermissionsInfo> dbPermissions;
    private List<DBPermissionsInfo> perms;
    private List<RoleInfo> roles;
    private List<String> branches;
    private RoleInfo selectedRole = null;
    private RolesInfoTable roleInfo;

    private List<String> reportSections;
    private ObservableList<ReportDefinitionInfo> reportDefinitions;

    private HashMap<String, String> descriptionMap;
    private HashMap<String, String> classMap;
    private HashSet<String> rolePermissions = null;

    private CheckTreeView permissionsTreeView;
    private CheckBoxTreeItem<String> permissionsRoot;

    private HashMap<String, String> reportDescriptionMap;
    private HashMap<String, String> reportImageMap;
    private HashMap<String, String> reportMap;
    private HashSet<String> reportPermissions = null;

    private CheckTreeView reportTreeView;
    private CheckBoxTreeItem<String> reportRoot;

    public ObservableList<RolesInfoTable> rolesData = FXCollections.observableArrayList();
    public ObservableList<CustomInfoTable> customData = FXCollections.observableArrayList();

    private final RolesDataLogic rolesDataLogic = new RolesDataLogic();
    private final ReportDataLogic reportDataLogic = new ReportDataLogic();

    private HashMap<String, String> entries;
    private List<FieldChecks> fields;

    private HashMap<String, String> customEntries;
    private List<FieldChecks> customFields;
    private Integer maxPermission;

    @Override
    public void reloadData() {

    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        //lock width & height to internal anchor
        apAnchor.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
        apAnchor.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(25));

        apAnchor.getChildren().add(actionButtons);
        actionButtons.addButtonListener(mainTable, this);
        actionButtons.removeButton(actionButtons.btnSearch);
        actionButtons.removeButton(actionButtons.btnBottom);
        actionButtons.removeButton(actionButtons.btnTop);
        actionButtons.removeButton(actionButtons.btnResetSearch);

        lblPanelName.setText("");

        txtReportRoleName.textProperty().bind(txtName.textProperty());

        lblDescription.setWrapText(true);

        reportImage.setPreserveRatio(true);
        reportImage.setFitWidth(100);
        imagePane.getChildren().clear();
        reportImage.setImage(IconFactory.getImage("no-picture.png"));
        imagePane.setCenter(reportImage);

        //get the user roles level
        maxPermission = (Start.getUserRightsLevel() != 9) ? Start.getUserRightsLevel() - 1 : 9;
        if (maxPermission != 9) {
            tpDataPane.getTabs().remove(tabPermissionRights);
            tpDataPane.getTabs().remove(tabCustomPermissions);
        }

        //Create entries for duplicate checks
        entries = new HashMap<>();
        entries.put("name", "Role name code already exists \n");

        customEntries = new HashMap<>();
        customEntries.put("classname", "Classname entry already exists \n");
        customEntries.put("displayname", "Display name entry already exists \n");

        //Create fields for compulsory fields
        fields = new ArrayList<>();
        fields.add(new FieldChecks(txtName, "No 'Role name' data entered. \n"));

        customFields = new ArrayList<>();
        customFields.add(new FieldChecks(txtCPSection, "No 'Entry Section' data entered. \n"));
        customFields.add(new FieldChecks(txtCPName, "No 'Displayed Name' data entered. \n"));
        customFields.add(new FieldChecks(txtCPClassName, "No 'Classname' data entered. \n"));

        SpinnerValueFactory.IntegerSpinnerValueFactory levelFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, maxPermission, 3);
        spinRightsLevel.setValueFactory(levelFactory);
        spinRightsLevel.valueProperty().addListener((obs, oldValue, newValue) -> dirty.setValue(true));

        buildMainTable();
        populateMainTable(new ArrayList(rolesDataLogic.getRolesList(maxPermission + 1)));
        try {
            populateCustomTable(new ArrayList(rolesDataLogic.getCustomdbPermissions()));
        } catch (BasicException e) {
        }
        buildCustomTable();

        setTextListener(txtName);
        setTextListener(txtCPName);
        setTextListener(txtCPClassName);
        setTextListener(txtCPSection);
        setTextAreaListener(txtCPDescription);

        tpDataPane.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Tab>() {
            @Override
            public void changed(ObservableValue<? extends Tab> ov, Tab t, Tab t1) {
                System.out.println(t1.getId());
                if (t1.getId().equals("tabRoles")) {
                    actionButtons.setDisableStatus(actionButtons.btnAddNew, false);
                    roleInfo = mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
                    selectedRole = rolesDataLogic.getRoleInfo(roleInfo.getId());
                    lblPanelName.setText(selectedRole.getName());
                    buildPermissionsTree(selectedRole.getName());
                } else if (t1.getId().equals("tabReports")) {
                    actionButtons.setDisableStatus(actionButtons.btnAddNew, true);
                    roleInfo = mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
                    selectedRole = rolesDataLogic.getRoleInfo(roleInfo.getId());
                    lblPanelName.setText(selectedRole.getName());
                    buildReportsTree(selectedRole.getName());
                    treePane.getChildren().add(reportTreeView);
                } else {
                    actionButtons.setDisableStatus(actionButtons.btnAddNew, false);
                    lblPanelName.setText(LocalResource.getString("lbl.customPermissions"));
                    treePane.getChildren().clear();
                    Label image = new Label();
                    image.setLayoutX(160);
                    ImageView view = new ImageView(new Image("/uk/chromis/administration/images/noaccess.png"));
                    view.setFitHeight(250);
                    view.setPreserveRatio(true);
                    image.setGraphic(view);
                    image.setLayoutY(150);
                    image.setOpacity(0.2);
                    treePane.getChildren().add(image);
                    //             populateCustomFields();
                    //  
                    Platform.runLater(new Runnable() {
                        @Override
                        public void run() {
                            if (customTable.getItems().size() != 0) {
                                customTable.requestFocus();
                                customTable.getSelectionModel().selectFirst();
                                customTable.getFocusModel().focus(0);
                            }
                        }
                    });
                }
            }
        }
        );

        addDirtyListener();
        dirty.setValue(false);
    }

    public void buildMainTable() {
        roleName.getStyleClass().add("left");
        roleName.setCellValueFactory(new PropertyValueFactory<RolesInfoTable, String>("name"));

        permLevel.getStyleClass().add("center");
        permLevel.setCellValueFactory(new PropertyValueFactory<RolesInfoTable, String>("permLevel"));

        mainTable.setItems(rolesData);
        mainTableListener();

        ContextMenu contextRolesMenu = new ContextMenu();
        MenuItem copyRole = new MenuItem(LocalResource.getString("contextMenu.copyRole", 32));
        contextRolesMenu.getItems().add(copyRole);
        copyRole.setGraphic(IconFactory.getIconImage("clone24.png", 23, 23));
        copyRole.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
        copyRole.setOnAction(new EventHandler() {
            public void handle(Event t) {
                RolesInfoTable roleInfo = mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
                resetFields();
                lblPanelName.setText(LocalResource.getString("lbl.newRole"));
                selectedRole = new RoleInfo(null, roleInfo.getName(), roleInfo.getPermLevel(), roleInfo.getSiteGuid());
                txtName.setText(selectedRole.getName() + " - Copy");
                spinRightsLevel.getValueFactory().setValue(selectedRole.getRightslevel());
                buildPermissionsTree(selectedRole.getName());
                buildReportsTree(txtName.getText().trim());
                dirty.setValue(true);
            }
        });

        MenuItem deleteUserRole = new MenuItem(LocalResource.getString("contextMenu.deleteRole", 24));
        deleteUserRole.setGraphic(IconFactory.getIconImage("delete24.png", 23, 23));
        deleteUserRole.setAccelerator(new KeyCodeCombination(KeyCode.DELETE));
        contextRolesMenu.getItems().add(deleteUserRole);
        deleteUserRole.setOnAction(new EventHandler() {
            public void handle(Event t) {
                deleteRecord();
            }
        });
        mainTable.setContextMenu(contextRolesMenu);
    }

    public void populateMainTable(ArrayList list) {
        roles = list;
        roles.forEach(r -> {
            rolesData.add(new RolesInfoTable(r.getId(), r.getName(), r.getRightslevel(), r.getSiteguid()));
        });

        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                mainTable.requestFocus();
                mainTable.getSelectionModel().select(0);
                mainTable.getFocusModel().focus(0);
            }
        });
        lblSeletedTitle.setText(LocalResource.getString("lbl.roleTitle") + " :- " + mainTable.getItems().size() + " records");
    }

    public void populateRoleFields() {
        roleInfo = mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
        selectedRole = rolesDataLogic.getRoleInfo(roleInfo.getId());
        lblPanelName.setText(selectedRole.getName());
        txtName.setText(selectedRole.getName());
        spinRightsLevel.getValueFactory().setValue(selectedRole.getRightslevel());
        actionButtons.enableAfterNewRecord(mainTable);
        dirty.setValue(false);
    }

    public void buildCustomTable() {
        displayName.getStyleClass().add("left");
        displayName.setCellValueFactory(new PropertyValueFactory<CustomInfoTable, String>("displayName"));

        className.getStyleClass().add("left");
        className.setCellValueFactory(new PropertyValueFactory<CustomInfoTable, String>("className"));

        customTable.setItems(customData);

        ContextMenu contextCustomMenu = new ContextMenu();

        MenuItem deleteCustomPermission = new MenuItem(LocalResource.getString("contextMenu.deleteCustomPermission"));
        deleteCustomPermission.setGraphic(IconFactory.getIconImage("delete24.png", 23, 23));
        deleteCustomPermission.setAccelerator(new KeyCodeCombination(KeyCode.DELETE));
        contextCustomMenu.getItems().add(deleteCustomPermission);
        deleteCustomPermission.setOnAction(new EventHandler() {
            public void handle(Event t) {
                deleteRecord();
            }
        });

        customTable.setContextMenu(contextCustomMenu);
        //Add a listener to the table for new row selection
        customTable.getSelectionModel().selectedIndexProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                checkDirty();
                customTable.requestFocus();
                customTable.getFocusModel().focus(customTable.getSelectionModel().getSelectedIndex());
                populateCustomFields();
            }
        });

    }

    public void populateCustomFields() {
        if (customTable.getItems().size() > 0) {
            customInfo = customTable.getItems().get(customTable.getSelectionModel().getSelectedIndex());
            txtCPSection.setText(customInfo.getSection());
            txtCPName.setText(customInfo.getDisplayName());
            txtCPClassName.setText(customInfo.getClassName());
            txtCPDescription.setText(customInfo.getDescription());
        }
        txtCPSection.setEditable(false);
        txtCPClassName.setEditable(false);
        txtCPDescription.setEditable(false);
        txtCPName.setEditable(false);
        dirty.setValue(false);
    }

    public void populateCustomTable(ArrayList list) {
        perms = list;
        for (DBPermissionsInfo d : perms) {
            customData.add(new CustomInfoTable(d.getClassName(), d.getSection(), d.getDisplayName(), d.getDescription(), d.getSiteGUID()));
        }

        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                if (customTable.getItems().size() != 0) {
                    customTable.requestFocus();
                    customTable.getSelectionModel().select(0);
                    customTable.getFocusModel().focus(0);
                }
            }
        });
    }

    @Override
    public void updateTable(Integer row) {
        populateRoleFields();
        //buildPermissionsTree(selectedRole.getName());

        System.out.println("Tab : "+tpDataPane.getSelectionModel().getSelectedItem().getId());
        
        //     tpDataPane.getSelectionModel().selectedItemProperty().getName()
        if (tpDataPane.getSelectionModel().getSelectedItem().getId().equals("tabRoles")) {
            actionButtons.setDisableStatus(actionButtons.btnAddNew, false);
            roleInfo = mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
            selectedRole = rolesDataLogic.getRoleInfo(roleInfo.getId());
            lblPanelName.setText(selectedRole.getName());
            buildPermissionsTree(selectedRole.getName());
        } else if (tpDataPane.getSelectionModel().getSelectedItem().getId().equals("tabReports")) {
            actionButtons.setDisableStatus(actionButtons.btnAddNew, true);
            roleInfo = mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
            selectedRole = rolesDataLogic.getRoleInfo(roleInfo.getId());
            lblPanelName.setText(selectedRole.getName());
            buildReportsTree(selectedRole.getName());
            treePane.getChildren().add(reportTreeView);
        } else {
            actionButtons.setDisableStatus(actionButtons.btnAddNew, false);
            lblPanelName.setText(LocalResource.getString("lbl.customPermissions"));
            treePane.getChildren().clear();
            Label image = new Label();
            image.setLayoutX(160);
            ImageView view = new ImageView(new Image("/uk/chromis/administration/images/noaccess.png"));
            view.setFitHeight(250);
            view.setPreserveRatio(true);
            image.setGraphic(view);
            image.setLayoutY(150);
            image.setOpacity(0.2);
            treePane.getChildren().add(image);
        }
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                mainTable.requestFocus();
                mainTable.getSelectionModel().select(row);
                mainTable.getFocusModel().focus(row);
            }
        });
        lblSeletedTitle.setText(LocalResource.getString("lbl.roleTitle") + " :- " + mainTable.getItems().size() + " records");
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

    public class SortIgnoreCase implements Comparator<Object> {

        public int compare(Object o1, Object o2) {
            String s1 = (String) o1;
            String s2 = (String) o2;
            return s1.toLowerCase().compareTo(s2.toLowerCase());
        }
    }

    private void buildPermissionsTree(String role) {
        lblDescription.setText("");
        permissionsRoot = new CheckBoxTreeItem<String>("All Permissions");
        permissionsRoot.setExpanded(true);

        // Create the CheckTreeView with the data
        permissionsTreeView = new CheckTreeView<String>(permissionsRoot);
        permissionsTreeView.setPrefWidth(530);
        permissionsTreeView.prefHeightProperty().bind(treeBox.heightProperty());

        try {
            dbPermissions = (List) rolesDataLogic.getDbPermissions(maxPermission + 1);
            if (SystemProperty.TAXEXEMPTION) {
                dbPermissions.add(new DBPermissionsInfo("button.taxexemption",
                        LocalResource.getString("lbl.administration"),
                        LocalResource.getString("lbl.displayname86"),
                        LocalResource.getString("lbl.description86"),
                        ""));
            }
            branches = rolesDataLogic.getSectionsList();
        } catch (BasicException ex) {

        }

        // Replace branches reference with entry from permissions properties
        for (int i = 0; i < branches.size(); i++) {
            branches.set(i, ((StringUtils.substring(branches.get(i), 0, 2)).equals("##")) ? LocalResource.getString(StringUtils.right(branches.get(i), branches.get(i).length() - 2)) : branches.get(i));
        }

        List<String> treeBranches = new ArrayList<>(new HashSet<>(branches));

        // Sort the dbpermission and branch arrays alphabetically ignoring case
        Collections.sort(dbPermissions, new SortByDisplayName());
        Collections.sort(treeBranches, new SortIgnoreCase());

        // Get the user settings to populate the tree
        rolePermissions = new HashSet<>();
        if (!role.trim().isEmpty()) {
            try {
                String m_roles = rolesDataLogic.getRoleID(role);
                rolePermissions = rolesDataLogic.getNewPermissions(m_roles);
            } catch (IOException | ClassNotFoundException | SQLException ex) {
            } catch (BasicException e) {
                e.printStackTrace();
            }
        }

        classMap = new HashMap();
        descriptionMap = new HashMap();
        // Create the main branches in the tree
        for (Object branch : treeBranches) {
            sectionBranch = new CheckBoxTreeItem<String>(branch.toString());
            sectionBranch.setExpanded(true);
            permissionsRoot.getChildren().addAll(sectionBranch);
            for (DBPermissionsInfo perm : dbPermissions) {
                if (perm.getSection().equalsIgnoreCase(branch.toString())) {
                    CheckBoxTreeItem item = new CheckBoxTreeItem<>(perm.getDisplayName());
                    sectionBranch.getChildren().addAll(item);
                    item.setSelected(rolePermissions.contains(perm.getClassName()));
                    item.selectedProperty().addListener((obs, oldValue, newValue) -> {
                        lblDescription.setText(perm.getDescription());
                    });
                    classMap.put((perm.getSection() + perm.getDisplayName()).replaceAll("\\s+", ""), perm.getClassName());
                    descriptionMap.put(perm.getDisplayName(), perm.getDescription());
                    item.setExpanded(true);
                }
            }
            if (sectionBranch.getChildren().size() == 0) {
                permissionsRoot.getChildren().remove(sectionBranch);
            }
        }
        treePane.getChildren().add(permissionsTreeView);
        permissionsTreeView.getCheckModel().getCheckedItems().addListener(new ListChangeListener<TreeItem<String>>() {
            public void onChanged(ListChangeListener.Change<? extends TreeItem<String>> c) {
                dirty.setValue(true);
            }
        });

        permissionsTreeView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            TreeItem tt = (TreeItem) newValue;
            lblDescription.setText(descriptionMap.get(tt.getValue().toString()));
        });

        //  dirty.setValue(false);
    }

    private void buildReportsTree(String role) {
        lblDescription.setText("");
        reportRoot = new CheckBoxTreeItem<String>("All Reports");
        reportRoot.setExpanded(true);

        // Create the CheckTreeView with the data
        reportTreeView = new CheckTreeView<String>(reportRoot);
        reportTreeView.setPrefWidth(530);
        reportTreeView.prefHeightProperty().bind(treeBox.heightProperty());

        reportDefinitions = (ObservableList) reportDataLogic.getAllReports();
        reportSections = reportDataLogic.getSubReports();

        Collections.sort(reportDefinitions, new SortByReportName());
        Collections.sort(reportSections, new SortIgnoreCase());

        // Get the user reports to populate the tree
        reportPermissions = new HashSet<>();
        if (!role.trim().isEmpty()) {
            try {
                String m_roles = rolesDataLogic.getRoleID(role);
                reportPermissions = rolesDataLogic.getReportPermissions(m_roles);
            } catch (IOException | ClassNotFoundException | SQLException ex) {
            } catch (BasicException e) {
                e.printStackTrace();
            }
        }

        reportMap = new HashMap();
        reportDescriptionMap = new HashMap();
        reportImageMap = new HashMap();

        // Create the main branches in the tree
        for (Object report : reportSections) {
            reportSectionBranch = new CheckBoxTreeItem<String>(report.toString());
            reportSectionBranch.setExpanded(true);
            reportRoot.getChildren().addAll(reportSectionBranch);
            for (ReportDefinitionInfo perm : reportDefinitions) {
                if (perm.getReportSection().equalsIgnoreCase(report.toString())) {
                    CheckBoxTreeItem item = new CheckBoxTreeItem<>(perm.getReportName());
                    reportSectionBranch.getChildren().addAll(item);
                    item.setSelected(reportPermissions.contains(perm.getId()));

                    item.selectedProperty().addListener((obs, oldValue, newValue) -> {
                        lblDescription.setText(perm.getDescription());
                    });

                    reportMap.put(perm.getReportName(), perm.getId());
                    reportDescriptionMap.put(perm.getReportName(), perm.getDescription());
                    reportImageMap.put(perm.getReportName(), System.getProperty("user.dir") + "/reports/images/" + perm.getId() + ".png");

                    item.setExpanded(true);
                }
            }
            if (reportSectionBranch.getChildren().size() == 0) {
                reportRoot.getChildren().remove(reportSectionBranch);
            }
        }

        reportTreeView.getCheckModel().getCheckedItems().addListener(new ListChangeListener<TreeItem<String>>() {
            public void onChanged(ListChangeListener.Change<? extends TreeItem<String>> c) {
                dirty.setValue(true);
            }
        }
        );

        reportTreeView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            TreeItem tt = (TreeItem) newValue;
            lblDescription.setText(reportDescriptionMap.get(tt.getValue().toString()));

            Image display;
            try {
                File imageFile = new File(reportImageMap.get(tt.getValue().toString()));
                display = new Image(imageFile.toURI().toString());
                reportImage.setFitWidth(399);
            } catch (Exception e) {
                display = IconFactory.getImage("no-picture.png");
                reportImage.setFitWidth(100);
            }
            imagePane.getChildren().clear();
            reportImage.setImage(display);
            imagePane.setCenter(reportImage);

        });
    }

    private List<String> buildReportsStr() {
        HashSet<String> set = new HashSet<>();

        for (Object item : reportTreeView.getCheckModel().getCheckedItems()) {
            CheckBoxTreeItem castItem = (CheckBoxTreeItem) item;
            if (castItem.isLeaf()) {
                set.add(reportMap.get(castItem.getValue().toString()));
            }
        }

        List<String> tmpArray = new ArrayList<>();
        tmpArray.addAll(set);
        return tmpArray;
    }

    private List<String> buildPermissionsStr() {
        HashSet<String> set = new HashSet<>();
        set.add("uk.chromis.pos.forms.JPanelMenu");
        set.add("Menu.Exit");

        for (Object item : permissionsTreeView.getCheckModel().getCheckedItems()) {
            CheckBoxTreeItem castItem = (CheckBoxTreeItem) item;
            if (castItem.isLeaf()) {
                set.add(classMap.get((castItem.getParent().getValue() + castItem.getValue().toString()).replaceAll("\\s+", "")));
            }
        }

        List<String> tmpArray = new ArrayList<>();
        tmpArray.addAll(set);
        return tmpArray;

    }

    class SortByDisplayName implements Comparator<DBPermissionsInfo> {

        public int compare(DBPermissionsInfo a, DBPermissionsInfo b) {
            return a.getDisplayName().compareTo(b.getDisplayName());
        }
    }

    class SortByReportName implements Comparator<ReportDefinitionInfo> {

        public int compare(ReportDefinitionInfo a, ReportDefinitionInfo b) {
            return a.getReportName().compareTo(b.getReportName());
        }
    }

//    @Override
//    public void checkDirty() {
//        if (isDirty()) {
//            if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.unsavedRecord"), (Stage) apAnchor.getScene().getWindow(), true) == 0) {
//                saveRecord();
//            }
//        }
//        dirty.setValue(false);
//    }
    @Override
    public void addTableRow(Object o) {
        if (tpDataPane.getSelectionModel().getSelectedItem().getId().equalsIgnoreCase("tabroles")) {
            RoleInfo u = (RoleInfo) o;
            rolesData.add(new RolesInfoTable(u.getId(), u.getName(), u.getRightslevel(), u.getSiteguid()));
            lblSeletedTitle.setText(LocalResource.getString("lbl.roleTitle") + " :- " + mainTable.getItems().size() + " records");
            lblPanelName.setText(u.getName());
            mainTable.getSelectionModel().select(mainTable.getItems().size() - 1);
            mainTable.scrollTo(mainTable.getItems().size() - 1);
        } else {
            Object[] db = (Object[]) o;
            customData.add(new CustomInfoTable((String) db[0], (String) db[1], (String) db[2], (String) db[3], (String) db[4]));
            customTable.getSelectionModel().select(customTable.getItems().size() - 1);
            customTable.scrollTo(customTable.getItems().size() - 1);
        }
    }

    @Override
    public void deleteRecord() {
        RolesInfoTable role = (RolesInfoTable) mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
        selectedRole = rolesDataLogic.getRoleInfo(role.getId());

        if (tpDataPane.getSelectionModel().getSelectedItem().getId().equalsIgnoreCase("tabroles")) {
            if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionDelete"),
                    (Stage) apAnchor.getScene().getWindow(), selectedRole.getName(), true) == 0) {
                try {
                    rolesDataLogic.removeRecord(RoleData.deleteRow(), new Object[]{selectedRole.getId(), selectedRole.getSiteguid()});
                    mainTable.getItems().removeAll(mainTable.getSelectionModel().getSelectedItems());
                    lblSeletedTitle.setText(LocalResource.getString("label.lblUserTitle") + " :- " + mainTable.getItems().size() + " records");
                    dirty.setValue(false);
                } catch (BasicException e) {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.deleteFailedPermissions"), (Stage) apAnchor.getScene().getWindow(), true);
                }
            }
        } else {
            CustomInfoTable custom = (CustomInfoTable) customTable.getItems().get(customTable.getSelectionModel().getSelectedIndex());
            if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionDelete"),
                    (Stage) apAnchor.getScene().getWindow(), custom.getDisplayName(), true) == 0) {
                try {
                    rolesDataLogic.removeCustomRecord(DbPermissionsData.deleteCustomRow(), new Object[]{custom.getDisplayName(), custom.getClassName(), custom.getSiteGuid()});
                    customTable.getItems().removeAll(customTable.getSelectionModel().getSelectedItems());
                    resetFields();
                    buildPermissionsTree(txtName.getText().trim());
                    buildReportsTree(txtName.getText().trim());
                } catch (BasicException e) {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.deleteFailedPermissions"), (Stage) apAnchor.getScene().getWindow(), true);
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
                populateRoleFields();
                selectedRow = mainTable.getSelectionModel().getSelectedIndex();
                buildPermissionsTree(txtName.getText().trim());
                buildReportsTree(txtName.getText().trim());
            } else {
                lblPanelName.setText("");
            }
        });
    }

    @Override
    public void newRecord() {
        if (tpDataPane.getSelectionModel().getSelectedItem().getId().equalsIgnoreCase("tabroles")) {
            resetFields();
            lblPanelName.setText(LocalResource.getString("lbl.newRole"));
            selectedRole = new RoleInfo();
            dirty.setValue(false);
            lblDescription.setText("");
            actionButtons.disableForNewRecord(mainTable);
        } else {
            lblPanelName.setText(LocalResource.getString("lbl.newPermission"));
            txtCPSection.setText("");
            txtCPSection.setEditable(true);
            txtCPClassName.setText("");
            txtCPClassName.setEditable(true);
            txtCPDescription.setText("");
            txtCPDescription.setEditable(true);
            txtCPName.setText("");
            txtCPName.setEditable(true);
            dirty.setValue(false);
            lblDescription.setText("");
            actionButtons.disableForNewRecord(customTable);
        }
    }

    @Override
    public void nextRow() {
        if (tpDataPane.getSelectionModel().getSelectedItem().getId().equalsIgnoreCase("tabroles")) {
            mainTable.getSelectionModel().selectBelowCell();
        } else {
            customTable.getSelectionModel().selectBelowCell();
        }
        ;
    }

    @Override
    public void previousRow() {
        if (tpDataPane.getSelectionModel().getSelectedItem().getId().equalsIgnoreCase("tabroles")) {
            mainTable.getSelectionModel().selectAboveCell();
        } else {
            customTable.getSelectionModel().selectAboveCell();
        }
    }

    @Override
    public void refreshRecords() {
        if (tpDataPane.getSelectionModel().getSelectedItem().getId().equalsIgnoreCase("tabroles")) {
            mainTable.getItems().clear();
            populateMainTable(new ArrayList(rolesDataLogic.getRolesList(maxPermission + 1)));
            mainTable.getSelectionModel().selectFirst();
            actionButtons.enableAfterNewRecord(mainTable);
            lblDescription.setText("");
            dirty.setValue(false);
        } else {
            customTable.getItems().clear();
            try {
                populateCustomTable(new ArrayList(rolesDataLogic.getCustomdbPermissions()));
            } catch (BasicException e) {
            }
            customTable.getSelectionModel().selectFirst();
            lblDescription.setText("");
            actionButtons.enableAfterNewRecord(customTable);
            dirty.setValue(false);
        }
    }

    @Override
    public void resetFields() {
        txtName.setText("");
        spinRightsLevel.getValueFactory().setValue(3);
        permissionsTreeView.getCheckModel().clearChecks();
        reportTreeView.getCheckModel().clearChecks();
        txtCPSection.setText("");
        txtCPSection.setEditable(false);
        txtCPClassName.setText("");
        txtCPClassName.setEditable(false);
        txtCPDescription.setText("");
        txtCPDescription.setEditable(false);
        txtCPName.setText("");
        txtCPName.setEditable(false);
        dirty.setValue(false);
    }

    @Override
    public Boolean saveRecord() {
        if (tpDataPane.getSelectionModel().getSelectedItem().getId().equalsIgnoreCase("tabRoles")
                || tpDataPane.getSelectionModel().getSelectedItem().getId().equalsIgnoreCase("tabReports")) {
            if (!checkCompulsoryFields(fields, (Stage) apAnchor.getScene().getWindow())) {
                return false;
            }

            //Build the new record object
            Object[] record = new Object[6];
            record[1] = txtName.getText();
            record[2] = buildPermissionsStr();
            record[3] = buildReportsStr();
            record[4] = spinRightsLevel.getValueFactory().getValue();
            record[5] = DatabaseLogic.getInstance().getSiteGUID();

            if (selectedRole.getId() == null) {
                //this is a new role
                String id = UUID.randomUUID().toString();
                record[0] = id;
                selectedRole.setId(id);

                List<KeyedData> results = rolesDataLogic.getRoleFieldChecks(txtName.getText(), (String) record[0]);
                if (!checkForDuplicateEntries(results, entries)) {
                    return false;
                }

                try {
                    tpDataPane.getSelectionModel().select(tabRoles);
                    rolesDataLogic.insertRole().exec(record);
                    dirty.setValue(false);
                    addTableRow(rolesDataLogic.getRoleInfo(id));
                } catch (BasicException e) {
                    Dialogs.errorAlert(e, "Role Save Error");
                    return false;
                }
                dirty.setValue(false);
            } else {
                //this is an update populate with existing data from selected record
                record[0] = selectedRole.getId();

                List<KeyedData> results = rolesDataLogic.getRoleFieldChecks(txtName.getText(), (String) record[0]);
                if (!checkForDuplicateEntries(results, customEntries)) {
                    return false;
                }

                try {
                    tpDataPane.getSelectionModel().select(tabRoles);
                    rolesDataLogic.updateRole().exec(record);
                    dirty.setValue(false);
                    updateRow(selectedRow, rolesDataLogic.getRoleInfo(selectedRole.getId()));
                    selectedRow = mainTable.getSelectionModel().getSelectedIndex();
                } catch (BasicException e) {
                    Dialogs.errorAlert(e, "Role update Error");
                    return false;
                }
            }
            actionButtons.enableAfterNewRecord(mainTable);
            dirty.setValue(false);
            return true;

        } else {
            if (!checkCompulsoryFields(customFields, (Stage) apAnchor.getScene().getWindow())) {
                return false;
            }

            //Build the new record object
            Object[] record = new Object[6];
            record[0] = txtCPClassName.getText();
            record[1] = txtCPSection.getText();
            record[2] = txtCPName.getText();
            record[3] = txtCPDescription.getText();
            record[4] = DatabaseLogic.getInstance().getSiteGUID();
            record[5] = true;
            List<KeyedData> results = rolesDataLogic.getDbPermissionsFieldChecks((String) record[0], (String) record[2], (String) record[4]);
            if (!checkForDuplicateEntries(results, customEntries)) {
                return false;
            }

            try {
                rolesDataLogic.insertDbPermission().exec(record);
                dirty.setValue(false);
                addTableRow(record);
                buildPermissionsTree(txtName.getText().trim());
                buildReportsTree(txtName.getText().trim());
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Custom permission Save Error");
                return false;
            }
            dirty.setValue(false);
            actionButtons.enableAfterNewRecord(customTable);
            return true;
        }
    }

    @Override
    public void searchRecords() {
    }

    @Override
    public void updateRow(Integer oldRow, Object o) {
        RoleInfo u = (RoleInfo) o;
        Integer row = mainTable.getSelectionModel().getSelectedIndex();
        mainTable.getItems().set(oldRow, new RolesInfoTable(u.getId(), u.getName(), u.getRightslevel(), u.getSiteguid()));
        mainTable.getSelectionModel().select(row);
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

}
