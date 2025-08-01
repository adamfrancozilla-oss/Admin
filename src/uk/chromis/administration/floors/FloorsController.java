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
package uk.chromis.administration.floors;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.Initializable;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToolBar;
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import uk.chromis.administration.base.BasePanelController;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javax.imageio.ImageIO;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.base.FieldChecks;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.dialogs.Dialogs.Results;
import uk.chromis.basic.BasicException;
import uk.chromis.administration.KeyedData;
import uk.chromis.administration.base.NodeResizer;
import uk.chromis.globals.IconFactory;
import uk.chromis.pos.forms.LocalResource;

public class FloorsController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public TextField txtFloorName;

    public TableView<TableObjectInfo> places = new TableView();
    public TableColumn placeName;
    public TableColumn placeX;
    public TableColumn placeY;
    public TableColumn placeWidth;
    public TableColumn placeHeight;
    public TableColumn covers;

    public TableView<FloorsInfo> floors = new TableView();
    public TableColumn floorName;

    public ImageView floorImage;
    public ScrollPane scrollPane;

    public ToolBar imageBar;

    private final FloorsDataLogic floorsDataLogic = new FloorsDataLogic();
    private List<FloorsInfo> allFloors;
    private List<TableObjectInfo> allPlaces;
    private BufferedImage buffered_Img = null;
    private Boolean imageSupplied = false;

    private ObservableList<TableObjectInfo> placeData = FXCollections.observableArrayList();
    private ObservableList<FloorsInfo> floorData = FXCollections.observableArrayList();

    private HashMap<String, String> entries;
    private List<FieldChecks> fields;

    private final ContextMenu contextSetsMenu = new ContextMenu();

    private List<String> deletedPlaces;
    private String newEntry;
    private Pane imagePane;
    private FloorsInfo selectedFloor;
    private Font tooltipFont;
    private Integer row;

    @Override
    public void reloadData() {
        populateFloors(new ArrayList(floorsDataLogic.getFloors(localGuid)));
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        apAnchor.getChildren().add(actionButtons);
        actionButtons.addButtonListener(floors, this);
        actionButtons.removeButton(actionButtons.btnTop);
        actionButtons.removeButton(actionButtons.btnBottom);
        actionButtons.removeButton(actionButtons.btnSearch);
        actionButtons.removeButton(actionButtons.btnResetSearch);

        imageBar.setPrefSize(150, 40.0);
        imageBar.setLayoutY(73.0);
        imageBar.setLayoutX(334.0);

        Button btnLoadImage = new Button();
        Button btnDelete = new Button();
        Button btnNewTable = new Button();

        imageBar.setStyle("-fx-background-color: transparent;");

        imageBar.getItems().addAll(btnLoadImage, btnDelete, btnNewTable);

        btnLoadImage.setGraphic(IconFactory.getIconImage("file32.png", 32, 32));
        btnDelete.setGraphic(IconFactory.getIconImage("remove32.png", 32, 32));
        btnNewTable.setGraphic(IconFactory.getIconImage("add.png", 32, 32));

        btnLoadImage.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnDelete.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnNewTable.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");

        btnLoadImage.setTooltip(new Tooltip(LocalResource.getString("tooltip.selectImage")));
        Tooltip tt = btnLoadImage.getTooltip();
        tooltipFont = new Font(tt.getFont().getName(), 14);
        btnLoadImage.getTooltip().setFont(tooltipFont);

        btnDelete.setTooltip(new Tooltip(LocalResource.getString("tooltip.removeImage")));
        btnDelete.getTooltip().setFont(tooltipFont);

        btnNewTable.setTooltip(new Tooltip(LocalResource.getString("tooltip.newTable")));
        btnNewTable.getTooltip().setFont(tooltipFont);

        btnLoadImage.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                loadImage();
            }
        });

        btnDelete.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                dirty.setValue(true);
                setImage(null);
            }
        });

        btnNewTable.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                Integer covers;
                Results results = Dialogs.inputDialog((Stage) apAnchor.getScene().getWindow());
                if (results != null) {
                    newEntry = results.getTableName();
                    covers = Integer.valueOf(results.getCovers());
                    if (newEntry.isBlank()) {
                        Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.createFailedNoTableName"), (Stage) apAnchor.getScene().getWindow(), true);
                        return;
                    }
                } else {
                    return;
                }

                if (checkTables(newEntry)) {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.createFailedTableExists"), (Stage) apAnchor.getScene().getWindow(), true);
                    return;
                }

                placeData.add(new TableObjectInfo(UUID.randomUUID().toString(), newEntry, covers, 10, 10, 124, 70, selectedFloor.getId(), selectedFloor.getSiteguid()));
                Button btn = new Button(newEntry);
                btn.setPrefSize(124, 70);
                btn.setLayoutX(10);
                btn.setLayoutY(10);
                btn.setStyle("-fx-border-color:black; -fx-border-width:2; -fx-background-color: #a5a5a5; -fx-font-size:15;-fx-font-weight:bold; ");
                dirty.setValue(true);
                imagePane.getChildren().add(btn);
                buttonListener(btn);

            }
        });

        //Create entries for duplicate checks
        entries = new HashMap<>();
        entries.put("name", "Floor name already exists \n");

        //Create fields for compulsory fields
        fields = new ArrayList<>();
        fields.add(new FieldChecks(txtFloorName, "No 'Floor Name' data entered. \n"));

        //create the floors tableview & populate it
        setTextListener(txtFloorName);
        buildFloors();
        populateFloors(new ArrayList(floorsDataLogic.getFloors(localGuid)));

        //create table layout for the floor & populate it
        buildPlaces();
        populatePlaces();
        deletedPlaces = new ArrayList();

        addDirtyListener();
        dirty.setValue(false);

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

    private class CustomContextMenu extends ContextMenu {

        public CustomContextMenu(Button btn) {
            MenuItem renameTable = new MenuItem(LocalResource.getString("contextMenu.renameTable", 32));
            renameTable.setGraphic(IconFactory.getIconImage("rename.png", 23, 23));
            //  renameValue.setAccelerator(new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN));
            getItems().add(renameTable);
            renameTable.setOnAction(event -> {
                td = createTextDialog(actionButtons, "contextMenu.newTableName");
                Optional<String> result = td.showAndWait();
                if (result.isPresent()) {
                    newEntry = result.get();
                    if (newEntry.isBlank()) {
                        Dialogs.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.entryBlank"), (Stage) apAnchor.getScene().getWindow(), true);
                        event.consume();
                        return;
                    }
                } else {
                    event.consume();
                    return;
                }
                if (!checkTables(newEntry)) {

                    row = 0;
                    placeData.forEach(p -> {
                        if (p.getTablename().equalsIgnoreCase(btn.getText())) {
                            p.setTablename(newEntry);
                            places.getItems().set(row, new TableObjectInfo(p.getId(), newEntry, p.getCoversValue(), p.getXPos(), p.getYPos(), p.getWidth(), p.getHeight(), p.getFloor(), p.getSiteguid()));
                        }
                        row++;
                    });
                    btn.setText(newEntry);
                    dirty.setValue(true);
                } else {
                    Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.createFailedTableExists"), (Stage) apAnchor.getScene().getWindow(), true);
                    event.consume();
                    return;
                }

                event.consume();
            });

            MenuItem deleteTable = new MenuItem(LocalResource.getString("contextMenu.deleteTable", 32));
            deleteTable.setGraphic(IconFactory.getIconImage("delete24.png", 23, 23));
            getItems().add(deleteTable);
            deleteTable.setOnAction(event -> {
                if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionDelete"),
                        (Stage) apAnchor.getScene().getWindow(), btn.getText(), true) == 0) {
                    removeTable(btn.getText());
                    imagePane.getChildren().remove(btn);
                    dirty.setValue(true);
                }
                event.consume();
            });

        }
    }

    private void buildFloors() {
        floorName.setCellValueFactory(new PropertyValueFactory<>("floorname"));
        floorName.getStyleClass().add("left");
        floors.setItems(floorData);
        mainTableListener();
    }

    private void populateFloors(ArrayList list) {
        allFloors = list;

        floorData.clear();;
        allFloors.forEach((f) -> {
            floorData.add(new FloorsInfo(f.getId(), f.getFloorname(), f.getImage(), f.getSiteguid()));
        });
        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                floors.requestFocus();
                floors.getSelectionModel().select(0);
                floors.getFocusModel().focus(0);
            }
        });
    }

    private void buildPlaces() {
        places.setEditable(true);
        placeName.setCellValueFactory(new PropertyValueFactory<>("tablename"));
        placeX.setCellValueFactory(new PropertyValueFactory<>("XPos"));
        placeY.setCellValueFactory(new PropertyValueFactory<>("YPos"));
        placeWidth.setCellValueFactory(new PropertyValueFactory<>("width"));
        placeHeight.setCellValueFactory(new PropertyValueFactory<>("height"));

        covers.setCellValueFactory(new PropertyValueFactory<>("covers"));

        places.setItems(placeData);
    }

    private void populatePlaces() {
        if (floors.getItems().isEmpty()) {
            return;
        }

        //get the selected floor from the floors table and display it
        selectedFloor = (floors.getSelectionModel().getSelectedIndex() == -1) ? (FloorsInfo) floors.getItems().get(0)
                : (FloorsInfo) floors.getItems().get(floors.getSelectionModel().getSelectedIndex());

        txtFloorName.setText(selectedFloor.getFloorname());

        Image image;
        if (selectedFloor.getImage() == null) {
            image = null;
        } else {
            image = new Image(new ByteArrayInputStream(selectedFloor.getImage()));
            floorImage.setFitHeight(image.getHeight());
            floorImage.setFitWidth(image.getWidth());
            floorImage.setLayoutX(0);
            floorImage.setLayoutY(0);
        }

        floorImage.setImage(image);
        imagePane = new Pane(floorImage);
        scrollPane.setContent(imagePane);

        //Get the table list and overlay buttons for the selected table
        allPlaces = new ArrayList(floorsDataLogic.getTables(selectedFloor.getId(), localGuid));
        placeData.clear();;
        allPlaces.forEach((f) -> {
            placeData.add(new TableObjectInfo(f.getId(), f.getTablename(), f.getCoversValue(), f.getXPos(), f.getYPos(), f.getWidth(), f.getHeight(), f.getFloor(), f.getSiteguid()));
            Button btn = new Button(f.getTablename());

            btn.setPrefSize(f.getWidth(), f.getHeight());
            btn.setLayoutX(f.getXPos());
            btn.setLayoutY(f.getYPos());
            btn.setStyle("-fx-border-color:black; -fx-border-width:2; -fx-background-color: #a5a5a5; -fx-font-size:15;-fx-font-weight:bold; -fx-padding: 0px;");

            buttonListener(btn);
            imagePane.getChildren().add(btn);
        });

    }

    private void removeTable(String table) {
        List<TableObjectInfo> list = placeData;
        for (int i = 0; i < list.size(); i++) {
            TableObjectInfo item = list.get(i);
            if (item.getTablename().equals(table)) {
                placeData.remove(i);
                deletedPlaces.add(item.getId());
                break;
            }
        }
    }

    private Boolean checkTables(String table) {
        List<TableObjectInfo> list = placeData;
        for (int i = 0; i < list.size(); i++) {
            TableObjectInfo item = list.get(i);
            if (item.getTablename().equalsIgnoreCase(table)) {
                return true;
            }
        }
        return false;
    }

    private void updateTable(String table, Integer xPos, Integer yPos, Integer width, Integer height) {
        List<TableObjectInfo> list = placeData;
        for (int i = 0; i < list.size(); i++) {
            TableObjectInfo item = list.get(i);
            if (item.getTablename().equals(table)) {
                dirty.setValue((item.getXPos() - xPos) != 0.0);
                dirty.setValue((item.getYPos() - yPos) != 0.0);
                item.setXPos(xPos);
                item.setYPos(yPos);
                item.setWidth(width);
                item.setHeight(height);
                updateRow(i, item);
                //dirty.setValue(true);
            }
        }
    }

    private void buttonListener(Button btn) {
        NodeResizer.makeResizable(btn);
        btn.setContextMenu(new CustomContextMenu(btn));
        btn.setOnMouseReleased(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent mouseEvent) {
                btn.setCursor(Cursor.HAND);
                btn.setStyle("-fx-border-color:black; -fx-border-width:2; -fx-background-color: #a5a5a5; -fx-font-size:15; -fx-font-weight:bold; -fx-padding: 0px; ");
                updateTable(btn.getText(), (int) btn.getLayoutX(), (int) btn.getLayoutY(), (int) btn.getWidth(), (int) btn.getHeight());
            }
        });

    }

    private void addFloorRow(FloorsInfo fl) {
        Integer row = floors.getSelectionModel().getSelectedIndex();
        floorData.add((new FloorsInfo(fl.getId(), fl.getFloorname(), fl.getImage(), fl.getSiteguid())));
        actionButtons.enableAfterNewRecord(floors);
        floors.getSelectionModel().selectLast();
        floors.requestFocus();
    }

    @Override
    public void addTableRow(Object o) {
    }

    @Override
    public void deleteRecord() {
        FloorsInfo selectedFloor = (FloorsInfo) floors.getItems().get(floors.getSelectionModel().getSelectedIndex());
        if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionDelete"),
                (Stage) apAnchor.getScene().getWindow(), selectedFloor.getFloorname(), true) == 0) {
            try {
                floorsDataLogic.removeAllPlaces(selectedFloor.getId(), selectedFloor.getSiteguid());
                floorsDataLogic.removeFloor(selectedFloor.getId(), selectedFloor.getSiteguid());
                floors.getItems().removeAll(floors.getSelectionModel().getSelectedItems());
                places.getItems().removeAll(floors.getSelectionModel().getSelectedItems());
                resetFields();
                populatePlaces();
            } catch (BasicException e) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.deleteFailedContext"),
                        (Stage) apAnchor.getScene().getWindow(), true);
            }
        }
    }

    @Override
    public void mainTableListener() {
        floors.getSelectionModel().selectedIndexProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                checkDirty();
                floors.requestFocus();
                floors.getFocusModel().focus(floors.getSelectionModel().getSelectedIndex());
                populatePlaces();
                selectedRow = floors.getSelectionModel().getSelectedIndex();
                dirty.setValue(false);
            }
        }
        );
    }

    @Override
    public void newRecord() {
        resetFields();
        imageSupplied = false;
        placeData.clear();
        deletedPlaces.clear();
        selectedFloor = new FloorsInfo();
        actionButtons.disableForNewRecord(floors);
        dirty.setValue(false);
    }

    @Override
    public void nextRow() {
        floors.getSelectionModel().selectBelowCell();
        selectedFloor = floors.getSelectionModel().getSelectedItem();
    }

    @Override
    public void previousRow() {
        checkDirty();
        floors.getSelectionModel().selectAboveCell();
        selectedFloor = floors.getSelectionModel().getSelectedItem();
    }

    @Override
    public void refreshRecords() {
        checkDirty();
        floors.getItems().clear();
        populateFloors(new ArrayList(floorsDataLogic.getFloors(localGuid)));
        floors.getSelectionModel().selectFirst();
        actionButtons.enableAfterNewRecord(floors);
        dirty.setValue(false);
    }

    @Override
    public void resetFields() {
        txtFloorName.setText("");
        Image image = new Image(getClass().getResourceAsStream("/uk/chromis/administration/images/no-picture 50.png"));
        floorImage.setFitHeight(image.getHeight());
        floorImage.setFitWidth(image.getWidth());
        floorImage.setImage(image);
        floorImage.setLayoutX((scrollPane.getWidth() / 2) - 115);
        floorImage.setLayoutY((scrollPane.getHeight() / 2) - 115);
        imagePane = new Pane(floorImage);
        scrollPane.setContent(imagePane);
        selectedFloor = new FloorsInfo();
        dirty.setValue(false);
    }

    public static byte[] toByteArray(BufferedImage bi, String format) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(bi, format, baos);
        byte[] bytes = baos.toByteArray();
        return bytes;
    }

    @Override
    public Boolean saveRecord() {
        if (!checkCompulsoryFields(fields, (Stage) apAnchor.getScene().getWindow())) {
            return false;
        }

        Boolean insert = true;

        byte[] bytes = null;
        BufferedImage bImage = SwingFXUtils.fromFXImage(floorImage.getImage(), null);
        try {
            bytes = toByteArray(bImage, "png");
        } catch (IOException ex) {
            bImage = null;
        }
        Object[] floorRecord = new Object[6];
        floorRecord[1] = txtFloorName.getText();
        floorRecord[2] = bImage;
        floorRecord[3] = localGuid;
        floorRecord[4] = deletedPlaces;
        floorRecord[5] = placeData;
        if (selectedFloor.getId() == null) {
            String id = UUID.randomUUID().toString();
            floorRecord[0] = id;
            selectedFloor = new FloorsInfo(id, txtFloorName.getText(), bytes, localGuid);
            insert = true;
        } else {
            insert = false;
            floorRecord[0] = selectedFloor.getId();
        }

        List<KeyedData> results = floorsDataLogic.getFloorFieldChecks(txtFloorName.getText(), (String) floorRecord[0]);
        if (!checkForDuplicateEntries(results, entries)) {
            selectedFloor.setId(null);
            return false;
        }
        try {
            if (insert) {
                floorsDataLogic.insertFloor().exec(floorRecord);
                dirty.setValue(false);
                addFloorRow(selectedFloor);
            } else {
                floorsDataLogic.updateFloor().exec(floorRecord);
                dirty.setValue(false);
                updateFloorRow(selectedRow, floorsDataLogic.getFloor(selectedFloor.getId(), selectedFloor.getSiteguid()));
                selectedRow = floors.getSelectionModel().getSelectedIndex();
            }
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Save Error");
            return false;
        }

        deletedPlaces.clear();
        return true;
    }

    @Override
    public void searchRecords() {

        String searchStr = null;
        td = createTextDialog(actionButtons, "lbl.searchFloor");
        Optional<String> result = td.showAndWait();
        if (result.isPresent()) {
            searchStr = result.get();
            if (searchStr.isBlank()) {
                return;
            }
        } else {
            return;
        }

        if (searchStr.startsWith("?")) {
            floors.getItems().clear();
            populateFloors(new ArrayList(floorsDataLogic.searchByValue(searchStr.substring(1))));
            return;
        }

        Pattern p;
        Matcher m;

        p = Pattern.compile("^[A-Za-z0-9-_ /&]++$");
        m = p.matcher(searchStr);
        if (m.matches()) {
            if (searchStr.length() > 0) {
                floors.getItems().clear();
                populateFloors(new ArrayList(floorsDataLogic.searchFloors("%" + searchStr + "%")));
            }
        }
    }

    public void updateFloorRow(Integer oldRow, Object o) {
        FloorsInfo fl = (FloorsInfo) o;
        Integer row = floors.getSelectionModel().getSelectedIndex();
        floors.getItems().set(oldRow, new FloorsInfo(fl.getId(), fl.getFloorname(), fl.getImage(), fl.getSiteguid()));
        floors.getSelectionModel().select(row);
    }

    @Override
    public void updateRow(Integer oldRow, Object o) {
        TableObjectInfo table = (TableObjectInfo) o;
        Integer row = places.getSelectionModel().getSelectedIndex();
        places.getItems().set(oldRow, new TableObjectInfo(table.getId(), table.getTablename(), table.getCoversValue(), table.getXPos(),
                table.getYPos(), table.getWidth(), table.getHeight(), table.getFloor(), table.getSiteguid()));
        places.getSelectionModel().select(row);
    }

    private void loadImage() {
        FileChooser fileChooser = new FileChooser();
        Stage stage = new Stage();
        String currentPath = Paths.get(".").toAbsolutePath().normalize().toString();
        fileChooser.setInitialDirectory(new File(currentPath));
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("PNG", "*.png"),
                new FileChooser.ExtensionFilter("GIF", "*.gif"),
                new FileChooser.ExtensionFilter("JPG", "*.jpg"),
                new FileChooser.ExtensionFilter("JPEG", "*.jpeg"),
                new FileChooser.ExtensionFilter("Bitmap Files", "*.bmp"),
                new FileChooser.ExtensionFilter("All Files", "*.*"));

        File imageFile = fileChooser.showOpenDialog(stage);
        if (imageFile != null) {
            try {
                BufferedImage img = ImageIO.read(imageFile);
                if (img != null) {
                    imageSupplied = true;
                    setImage(img);
                    dirty.setValue(true);
                }
            } catch (IOException eIO) {
            }
        }
    }

    public void setImage(BufferedImage img) {
        BufferedImage oldimg = buffered_Img;
        buffered_Img = img;
        Image image;
        if (buffered_Img == null) {
            imageSupplied = false;
            image = new Image(getClass().getResourceAsStream("/uk/chromis/administration/images/no-picture80.png"));
        } else {
            imageSupplied = true;
            image = SwingFXUtils.toFXImage(img, null);
        }
        floorImage.setFitHeight(image.getHeight());
        floorImage.setFitWidth(image.getWidth());
        floorImage.setLayoutX((imageSupplied) ? 0 : (scrollPane.getWidth() / 2) - 115);
        floorImage.setLayoutY((imageSupplied) ? 0 : (scrollPane.getHeight() / 2) - 115);
        floorImage.setImage(image);
        imagePane = new Pane(floorImage);
        scrollPane.setContent(imagePane);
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
