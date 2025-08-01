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
package uk.chromis.administration.users;

import uk.chromis.administration.KeyedData;
import uk.chromis.administration.base.BasePanelController;
import uk.chromis.administration.base.FieldChecks;
import java.io.IOException;
import java.net.URL;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.collections.*;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.apache.commons.lang.StringUtils;
import uk.chromis.administration.DatabaseLogic;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.changepassword.ChangePasswordController;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.main.Start;
import uk.chromis.basic.BasicException;
import uk.chromis.custom.controls.*;
import uk.chromis.custom.toggleswitch.ToggleSwitch;
import uk.chromis.pos.forms.LocalResource;

/**
 *
 * @author John
 */
public class UserController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public ExtendedComboBox cmbUserRole;
    public Button passwordBtn;
    public HBox tableHBox;
    public Label lblPanelName, lblSeletedTitle;
    public Pane paneImageBox;
    public Separator separator;
    public TabPane tpDataPane;
    public TableView<UserInfo> mainTable = new TableView<>();
    public TextField txtCardNumber, txtName, txtFirstname, txtSurname;
    public ToggleSwitch tswtUserActive, tswtIsWaiter;

    public TableColumn name, firstname, surname, card, role, active, waiter;

    private final ImageEditor imageEd = new ImageEditor();

    public ObservableList<UserInfo> userData = FXCollections.observableArrayList();
    private final UserDataLogic userDataLogic = new UserDataLogic();

    private UserInfo selectedUser = null;
    private UserInfo userInfo;
    private String appPassword = null;

    private HashMap<String, String> entries;
    private List<FieldChecks> fields;

    private ChangePasswordController passwordControl;

    private ObservableList<UserInfo> search = FXCollections.observableArrayList();
    private FilteredList<UserInfo> filteredList;
    private SortedList<UserInfo> sortedData;

    @Override
    public void reloadData() {
        cmbUserRole.setItemList(DatabaseLogic.getInstance().getKeyedData(UserData.getKeyedDataString(Start.getUserRightsLevel())));
        userData = userDataLogic.getUsersForTableView(Start.getUserRightsLevel(), localGuid);
        dirty.setValue(false);
        clearSearchResults();
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        //lock width & height to internal anchor
        apAnchor.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
        apAnchor.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(25));

        apAnchor.getChildren().add(actionButtons);
        actionButtons.addButtonListener(mainTable, this);

        //Add image panel
        imageEd.setLayoutX(655.0);
        imageEd.setLayoutY(3.0);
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
        entries.put("name", "User already exists \n");
        entries.put("card", "Card number is already in use. \n");

        //Create fields for compulsory fields
        fields = new ArrayList<>();
        fields.add(new FieldChecks(txtName, "No 'User Name' data entered. \n", 2, "'User Name' is too short (min 2 chars). \n"));
        fields.add(new FieldChecks(txtFirstname, "No 'First name' data entered. \n", 2, "'First name' is too short (min 2 chars). \n"));
        fields.add(new FieldChecks(txtSurname, "No 'Surname' data entered. \n", 2, "'Surname' is too short (min 2 chars). \n"));
        fields.add(new FieldChecks(cmbUserRole, "No 'Role' data entered. \n"));

        setTextListener(txtName);
        setTextListener(txtFirstname);
        setTextListener(txtSurname);
        setTextListener(txtCardNumber);
        setComboListener(cmbUserRole);
        setToggleListener(tswtUserActive);
        setToggleListener(tswtIsWaiter);

        txtName.setStyle("-fx-border-color: black ; -fx-border-image-width: 1px ;");
        cmbUserRole.setStyle("-fx-border-color: red ; -fx-border-image-width: 2px ;");

        buildMainTable();

        populateMainTable();

        dirty.setValue(false);
        addDirtyListener();

    }

    public void populateMainTable() {
        cmbUserRole.setItemList(DatabaseLogic.getInstance().getKeyedData(UserData.getKeyedDataString(Start.getUserRightsLevel())));
        userData = userDataLogic.getUsersForTableView(Start.getUserRightsLevel(), localGuid);

        filteredList = new FilteredList<>(userData, t -> true);
        updateTable(0);
    }

    public void buildMainTable() {
        name.setCellValueFactory(new PropertyValueFactory<>("userName"));
        firstname.setCellValueFactory(new PropertyValueFactory<>("userFirstName"));
        surname.setCellValueFactory(new PropertyValueFactory<>("userSurname"));
        card.setCellValueFactory(new PropertyValueFactory<>("userCard"));
        role.setCellValueFactory(new PropertyValueFactory<>("userRole"));
        active.setCellValueFactory(new PropertyValueFactory<>("activeImage"));
        waiter.setCellValueFactory(new PropertyValueFactory<>("waiterImage"));
        mainTable.setItems(filteredList);
        mainTableListener();
    }

    public void clearCard() {
        txtCardNumber.setText(null);
    }

    public void createCard() {
        try {
            Stage showStage = new Stage();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/uk/chromis/administration/users/usercard.fxml"), LocalResource.resources);
            UserCardController userCardControl = new UserCardController();
            loader.setController(userCardControl);
            Scene scene = new Scene(loader.load(), 385, 166);
            scene.getStylesheets().add(LocalResource.cssResource);
            showStage.setScene(scene);
            userCardControl.setCard(userInfo.userCardProperty().getValue());
            Stage current = (Stage) apAnchor.getScene().getWindow();
            showStage.setX(current.getX() + (current.getWidth() / 2) - 160);
            showStage.setY(current.getY() + (current.getHeight() / 2) - 166);
            showStage.initStyle(StageStyle.UNDECORATED);
            showStage.initModality(Modality.APPLICATION_MODAL);
            showStage.showAndWait();
            txtCardNumber.setText((userCardControl.getCard().isBlank() ? "" : userCardControl.getCard()));
        } catch (IOException e) {
            Dialogs.errorAlert(e, "Create Card Panel ");
        }
    }

    public void setPassword() {
        try {
            Stage childStage = new Stage();
            Stage current = (Stage) apAnchor.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(this.getClass().getResource("/uk/chromis/administration/changepassword/changeuserpassword.fxml"), LocalResource.resources);
            Parent childRoot = loader.load();
            passwordControl = loader.getController();
            if (selectedUser.getUserId() == null) {
                passwordControl.setNewUser("");
            } else {
                passwordControl.setUser(selectedUser.userNameProperty().getValue());
            }
            childStage.setX(current.getX() + (current.getWidth() / 2) - 168);
            childStage.setY(current.getY() + (current.getHeight() / 2) - 170);
            Scene child = new Scene(childRoot, 420, 220);
            childStage.setScene(child);
            child.getStylesheets().add(LocalResource.cssResource);
            childStage.initStyle(StageStyle.UNDECORATED);
            childStage.initModality(Modality.APPLICATION_MODAL);
            childStage.showAndWait();
            if (selectedUser.getUserId() == null) {
                appPassword = passwordControl.getAppPassword();
            } else {
                reloadData();
            }
        } catch (IOException ex) {
            Logger.getLogger(UserController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void populateUserFields() {
        if (mainTable.getSelectionModel().getSelectedIndex() == -1) {
            userInfo = mainTable.getItems().get(0);
        } else {
            userInfo = mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
            txtName.setStyle("-fx-border-color: black ; -fx-border-image-width: 1px ;");
        }
        selectedUser = userDataLogic.getUserInfo(userInfo.userIdProperty().getValue());
        lblPanelName.setText(selectedUser.userNameProperty().getValue());
        txtName.setText(selectedUser.userNameProperty().getValue());
        txtFirstname.setText(selectedUser.userFirstNameProperty().getValue());
        txtSurname.setText(selectedUser.userSurnameProperty().getValue());
        txtCardNumber.setText(selectedUser.userCardProperty().getValue());
        cmbUserRole.setSelectedItem(selectedUser.userRoleProperty().getValue());
        imageEd.setImage(selectedUser.getUserImage());
        tswtUserActive.setSelected(selectedUser.isActive());
        tswtIsWaiter.setSelected(selectedUser.isWaiter());
        appPassword = selectedUser.getUserAppPassword();
        actionButtons.enableAfterNewRecord(mainTable);
        txtName.setEditable(false);
        passwordBtn.setText(LocalResource.getString("btn.resetPassword"));
        dirty.setValue(false);
    }

    @Override
    public void addTableRow(Object o) {
        UserInfo u = (UserInfo) o;
        userData.add(new UserInfo(u.getUserId(), u.getUserName(), u.getUserFirstName(), u.getUserSurname(), u.getUserAppPassword(), u.getUserCard(), cmbUserRole.getDescription(u.getUserRole()), u.isActive(), u.isWaiter(),u.getUserImage(), u.getSiteGuid()));
        lblSeletedTitle.setText(LocalResource.getString("lbl.userTitle") + " :- " + mainTable.getItems().size() + " records");
        lblPanelName.setText(u.getUserName());
        filteredList = new FilteredList<>(userData, t -> true);
        updateTable(0);
    }

    @Override
    public void deleteRecord() {
        UserInfo user = (UserInfo) mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
        selectedUser = userDataLogic.getUserInfo(user.userIdProperty().getValue());
        if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionDelete"),
                (Stage) apAnchor.getScene().getWindow(), selectedUser.getUserName(), true) == 0) {
            try {
                userDataLogic.removeRecord(new Object[]{selectedUser.getUserId(), selectedUser.getSiteGuid()});
                ObservableList<UserInfo> tempList = FXCollections.observableArrayList();
                filteredList.forEach(f -> {
                    if (!f.userIdProperty().getValue().equals(selectedUser.getUserId())) {
                        tempList.add(f);
                    }
                });
                filteredList = new FilteredList<>(tempList, t -> true);
                userData = userDataLogic.getUsersForTableView(Start.getUserRightsLevel(), localGuid);
                updateTable(0);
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
                populateUserFields();
                selectedRow = mainTable.getSelectionModel().getSelectedIndex();
            } else {
                lblPanelName.setText("");
            }
            dirty.setValue(false);
        });
    }

    @Override
    public void newRecord() {
        resetFields();
        lblPanelName.setText(LocalResource.getString("lbl.newUser"));
        txtSurname.setText("");
        txtFirstname.setText("");
        selectedUser = new UserInfo();
        tpDataPane.getSelectionModel().selectFirst();
        txtName.setEditable(true);
        dirty.setValue(false);
        actionButtons.disableForNewRecord(mainTable);
        txtName.setStyle("-fx-border-color: red ; -fx-border-image-width: 2px ;");
        passwordBtn.setText(LocalResource.getString("btn.setPassword"));
        tswtIsWaiter.setSelected(false);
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
        cmbUserRole.setItemList(DatabaseLogic.getInstance().getKeyedData(UserData.getKeyedDataString(Start.getUserRightsLevel())));
        userData = userDataLogic.getUsersForTableView(Start.getUserRightsLevel(), localGuid);
        filteredList = new FilteredList<>(userData, t -> true);
        mainTable.getSortOrder().clear();
        mainTable.getSelectionModel().selectFirst();
        updateTable(0);
        actionButtons.enableAfterNewRecord(mainTable);
        dirty.setValue(false);
    }

    @Override
    public void resetFields() {
        txtName.setText("");
        txtCardNumber.setText("");
        appPassword = null;
        cmbUserRole.getSelectionModel().clearSelection();
        imageEd.setImage(null);
        tswtUserActive.setSelected(true);
        tswtIsWaiter.setSelected(false);
    }

    @Override
    public Boolean saveRecord() {
        if (!checkCompulsoryFields(fields, (Stage) apAnchor.getScene().getWindow())) {
            return false;
        }

        Object[] record = new Object[11];

        record[1] = txtName.getText().strip();
        record[2] = txtFirstname.getText().strip();
        record[3] = txtSurname.getText().strip();
        record[4] = appPassword;
        if (txtCardNumber.getText() == null || txtCardNumber.getText().isEmpty()) {
            record[5] = null;
        } else {
            record[5] = txtCardNumber.getText();
        }
        record[6] = cmbUserRole.getSelectedKey();
        record[7] = tswtUserActive.isSelected();
        record[8] = tswtIsWaiter.isSelected();
        record[9] = imageEd.getImage();
        record[10] = localGuid;

        if (selectedUser.getUserId() == null) {
            String id = UUID.randomUUID().toString();
            record[0] = id;
            selectedUser.setUserId(id);
            List<KeyedData> results = userDataLogic.getUserFieldChecks(txtName.getText(), (String) record[0]);

            if (!checkForDuplicateEntries(results, entries)) {
                selectedUser.setUserId(null);
               return false;
            }

            try {
                userDataLogic.insertUser().exec(record);
                dirty.setValue(false);
                addTableRow(userDataLogic.getUserInfo(id));
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Save Error");
                dirty.setValue(false);
            }
        } else {
            record[0] = selectedUser.getUserId();
            List<KeyedData> results = userDataLogic.getUserFieldChecks(txtName.getText(), (String) record[0]);
            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }
            try {
                userDataLogic.updateUser().exec(record);
                dirty.setValue(false);
                updateRow(mainTable.getSelectionModel().getSelectedIndex(), userDataLogic.getUserInfo(selectedUser.getUserId()));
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
        td = createTextDialog(actionButtons, "lbl.searchUser");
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
            if (userDataLogic.getUsersByValueSearch(searchStr.substring(1), localGuid) != null) {
                search = FXCollections.observableArrayList(new ArrayList(userDataLogic.getUsersByValueSearch(searchStr.substring(1), localGuid)));
                filteredList = new FilteredList<>(search, t -> true);
            } else {
                filteredList = new FilteredList<>(search, t -> false);
            }
            updateTable(0);
            return;
        }

        Pattern p;
        Matcher m;

       // resetFields();

        p = Pattern.compile("^[A-Za-z0-9-_ /&]++$");
        m = p.matcher(searchStr);
        if (m.matches()) {
            resetFields();
            if (searchStr.length() > 0) {
                ObservableList<UserInfo> searchInfo = mainTable.getItems();
                filteredList = new FilteredList<>(searchInfo,
                        t -> StringUtils.containsIgnoreCase(t.userNameProperty().getValue(), searchStr)
                        || StringUtils.containsIgnoreCase(t.userFirstNameProperty().getValue(), searchStr)
                        || StringUtils.containsIgnoreCase(t.userSurnameProperty().getValue(), searchStr)
                        || StringUtils.containsIgnoreCase(t.userRoleProperty().getValue(), searchStr)
                        || StringUtils.containsIgnoreCase(t.userCardProperty().getValue(), searchStr)
                );
                updateTable(0);
            }
        } else {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.searchParserError"), (Stage) apAnchor.getScene().getWindow(), true);
        }
    }

    @Override
    public void updateRow(Integer newRow, Object o) {
        UserInfo u = (UserInfo) o;
        ObservableList<UserInfo> tempList = FXCollections.observableArrayList();
        filteredList.forEach(f -> {
            if (f.userIdProperty().getValue().equals(u.getUserId())) {
                tempList.add(new UserInfo(u.getUserId(), u.getUserName(), u.getUserFirstName(), u.getUserSurname(), u.getUserAppPassword(), u.getUserCard(), cmbUserRole.getDescription(u.getUserRole()), u.isActive(), u.isWaiter(), u.getUserImage(), u.getSiteGuid()));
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
        Platform.runLater(() -> {
            mainTable.requestFocus();
            mainTable.scrollTo(0);
        });
    }

    @Override
    public void bottomRow() {
        mainTable.getSelectionModel().selectLast();
        Platform.runLater(() -> {
            mainTable.requestFocus();
            mainTable.scrollTo(mainTable.getItems().size() - 1);
        });
    }

    @Override
    public void updateTable(Integer row) {
        sortedData = new SortedList<>(filteredList);
        sortedData.comparatorProperty().bind(mainTable.comparatorProperty());
        mainTable.setItems(sortedData);
        Platform.runLater(() -> {
            mainTable.requestFocus();
            mainTable.getSelectionModel().select(row);
            mainTable.getFocusModel().focus(row);
        });
        lblSeletedTitle.setText(LocalResource.getString("lbl.userTitle") + " :- " + mainTable.getItems().size() + " records");
    }

    @Override
    public void resetFilterLists() {
        filteredList = new FilteredList<>(userData, t -> true);
        sortedData = new SortedList<>(filteredList);
        sortedData.comparatorProperty().bind(mainTable.comparatorProperty());
        mainTable.setItems(sortedData);
        lblSeletedTitle.setText(LocalResource.getString("lbl.userTitle") + " :- " + mainTable.getItems().size() + " records");
        mainTable.requestFocus();
        mainTable.getSelectionModel().select(0);
        mainTable.getFocusModel().focus(0);
        dirty.setValue(false);
    }

    @Override
    public void clearSearchResults() {
        filteredList = new FilteredList<>(userData, t -> true);
        populateMainTable();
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
