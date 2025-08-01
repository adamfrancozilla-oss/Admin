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
package uk.chromis.administration.resources;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import javafx.concurrent.Task;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import uk.chromis.administration.base.BasePanelController;
import org.fxmisc.flowless.VirtualizedScrollPane;
import org.fxmisc.richtext.CodeArea;
import org.fxmisc.richtext.LineNumberFactory;
import org.fxmisc.richtext.model.StyleSpans;
import org.fxmisc.richtext.model.StyleSpansBuilder;
import org.reactfx.Subscription;
import java.util.regex.Pattern;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import java.util.List;
import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Pos;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javax.imageio.ImageIO;
import org.fxmisc.wellbehaved.event.EventPattern;
import org.fxmisc.wellbehaved.event.InputMap;
import org.fxmisc.wellbehaved.event.Nodes;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.administration.base.FieldChecks;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.main.Start;
import uk.chromis.basic.BasicException;
import uk.chromis.administration.KeyedData;
import uk.chromis.data.loader.ImageUtils;
import uk.chromis.format.Formats;
import uk.chromis.globals.IconFactory;
import uk.chromis.pos.forms.LocalResource;
import uk.chromis.pos.util.Base64Encoder;

public class ResourceController extends BasePanelController implements Initializable {

    public AnchorPane apAnchor;
    public Pane resourcePane;
    public VBox resourceVBox;
    public TableView<ResourceInfoTable> mainTable = new TableView();
    public TableColumn resourceName;
    public TableColumn resourceType;
    public TextField resName;
    public ToolBar imageBar;
    public ToolBar recoveryBar;
    public Label lblSize;

    private StackPane codeStack;
    private CodeArea codeArea;
    private ExecutorService executor;

    private Alert alert;

    private Integer type = -1;

    private static final Integer TEXT = 0;
    private static final Integer IMAGE = 1;
    private static final Integer BINARY = 2;

    private static final String[] KEYWORDS = new String[]{
        "abstract", "assert", "boolean", "break", "byte",
        "case", "catch", "char", "class", "const",
        "continue", "default", "do", "double", "else",
        "enum", "extends", "final", "finally", "float",
        "for", "goto", "if", "implements", "import",
        "instanceof", "int", "interface", "long", "native",
        "new", "package", "private", "protected", "public",
        "return", "short", "static", "strictfp", "super",
        "switch", "synchronized", "this", "throw", "throws",
        "transient", "try", "void", "volatile", "while"
    };

    private static final String KEYWORD_PATTERN = "\\b(" + String.join("|", KEYWORDS) + ")\\b";
    private static final String PAREN_PATTERN = "\\(|\\)";
    private static final String BRACE_PATTERN = "\\{|\\}";
    private static final String BRACKET_PATTERN = "\\[|\\]";
    private static final String SEMICOLON_PATTERN = "\\;";
    private static final String STRING_PATTERN = "\"([^\"\\\\]|\\\\.)*\"";
    private static final String COMMENT_PATTERN = "//[^\n]*" + "|" + "/\\*(.|\\R)*?\\*/";
    private static final String HELP_PATTERN = "\\(!!)";

    private static final Pattern PATTERN = Pattern.compile(
            "(?<KEYWORD>" + KEYWORD_PATTERN + ")"
            + "|(?<PAREN>" + PAREN_PATTERN + ")"
            + "|(?<BRACE>" + BRACE_PATTERN + ")"
            + "|(?<BRACKET>" + BRACKET_PATTERN + ")"
            + "|(?<SEMICOLON>" + SEMICOLON_PATTERN + ")"
            + "|(?<STRING>" + STRING_PATTERN + ")"
            + "|(?<COMMENT>" + COMMENT_PATTERN + ")"
    );

    private ObservableList<ResourceInfoTable> resourceData = FXCollections.observableArrayList();
    private ResourceDataLogic resourceDataLogic = new ResourceDataLogic();
    private List<ResourceInfo> resources;
    private ResourceInfoTable resourceInfo;
    private ResourceInfo selectedResource = null;
    private StackPane codePane;
    private Label imageLabel = new Label();
    private ImageView imageView = new ImageView();

    private Button btnLoadImage = new Button();
    private Button btnDeleteImage = new Button();
    private Button btnRestoreBase = new Button();
    private Button btnRestoreBackup = new Button();
    private Button btnCreatedoc;
    private Button btnAddImage;
    private Button btnBinary;
    private javafx.scene.text.Font tooltipFont;

    private HashMap<String, String> entries;
    private List<FieldChecks> fields;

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
        actionButtons.removeButton(actionButtons.btnAddNew);
        actionButtons.removeButton(actionButtons.btnSearch);
        actionButtons.removeButton(actionButtons.btnDelete);
        actionButtons.removeButton(actionButtons.btnResetSearch);

        btnCreatedoc = new Button("", IconFactory.getIconImage("notes.png"));
        btnAddImage = new Button("", IconFactory.getIconImage("picture.png"));
        btnBinary = new Button("", IconFactory.getIconImage("binary.png"));
        actionButtons.addNewButton(btnCreatedoc, "tooltip.createText");
        // actionButtons.addNewButton(btnBinary, "tooltip.createBinary");
        actionButtons.addNewButton(btnAddImage, "tooltip.createImageResource");
        actionButtons.addNewButton(actionButtons.btnDelete);
        resourceVBox.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty().subtract(410));

        btnCreatedoc.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                type = TEXT;
                selectedResource = null;
                lblSize.setVisible(false);
                imageBar.setVisible(false);
                recoveryBar.setLayoutX(684);
                resName.setText("");
                resourceVBox.getChildren().clear();
                codeArea.clear();
                resourceVBox.getChildren().add(codePane);
                dirty.setValue(false);
            }
        });

        btnBinary.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                type = BINARY;
                selectedResource = null;
                lblSize.setVisible(false);
                imageBar.setVisible(false);
                recoveryBar.setLayoutX(684);
                resName.setText("");
                resourceVBox.getChildren().clear();
                codeArea.clear();
                resourceVBox.getChildren().add(codePane);
                dirty.setValue(false);
            }
        });

        btnAddImage.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                type = IMAGE;
                selectedResource = null;
                lblSize.setVisible(true);
                lblSize.setText("");
                imageBar.setVisible(true);
                recoveryBar.setLayoutX(930);
                resName.setText("");
                resourceVBox.getChildren().clear();
                imageView.setImage(null);
                resourceVBox.setAlignment(Pos.CENTER);
                resourceVBox.getChildren().add(imageLabel);
            }
        });

        btnLoadImage.setGraphic(IconFactory.getIconImage("file32.png"));
        btnDeleteImage.setGraphic(IconFactory.getIconImage("remove32.png"));
        btnRestoreBase.setGraphic(IconFactory.getIconImage("sync32.png"));
        btnRestoreBackup.setGraphic(IconFactory.getIconImage("resetfields24.png"));
        btnLoadImage.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnDeleteImage.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnRestoreBase.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnRestoreBackup.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");

        btnLoadImage.setTooltip(new Tooltip(LocalResource.getString("tooltip.selectImage")));
        Tooltip tt = btnLoadImage.getTooltip();
        tooltipFont = new javafx.scene.text.Font(tt.getFont().getName(), 14);
        btnLoadImage.getTooltip().setFont(tooltipFont);

        btnDeleteImage.setTooltip(new Tooltip(LocalResource.getString("tooltip.removeImage")));
        btnDeleteImage.getTooltip().setFont(tooltipFont);

        btnRestoreBase.setTooltip(new Tooltip(LocalResource.getString("tooltip.restoreBase")));
        btnRestoreBase.getTooltip().setFont(tooltipFont);

        btnRestoreBackup.setTooltip(new Tooltip(LocalResource.getString("tooltip.recoverBackup")));
        btnRestoreBackup.getTooltip().setFont(tooltipFont);

        imageBar.setStyle("-fx-background-color: transparent;");

        imageBar.getItems().addAll(btnLoadImage, btnDeleteImage);
        lblSize.setText("");

        recoveryBar.getItems().addAll(btnRestoreBackup, btnRestoreBase);
        recoveryBar.setStyle("-fx-background-color: transparent;");

        btnLoadImage.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                loadImage();
            }
        });

        btnDeleteImage.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                dirty.setValue(true);
                imageView.setImage(null);
            }
        });

        btnRestoreBase.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                resourceDataLogic.restoreFromBase(selectedResource.getId());
                refreshRecords();
            }
        });

        btnRestoreBackup.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                resourceDataLogic.restoreFromBackup(selectedResource.getId());
                refreshRecords();

            }
        });

        recoveryBar.setVisible(Start.hasPermission("access.resourcerecovery"));

        //Create entries for duplicate checks
        entries = new HashMap<>();
        entries.put("name", "Resource name already exists \n");

        //Create fields for compulsory fields
        fields = new ArrayList<>();
        fields.add(new FieldChecks(resName, "No 'Resource Name' data entered. \n"));

        buildMainTable();
        populateMainTable(new ArrayList(resourceDataLogic.getResourceList(localGuid)));

        createCodeArea();
        createImageArea();

        codeArea.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            dirty.setValue(true);
        });

        setTextListener(resName);

        addDirtyListener();
        dirty.setValue(false);

    }

    private void loadImage() {
        FileChooser fileChooser = new FileChooser();
        Stage current = (Stage) actionButtons.getScene().getWindow();
        String currentPath = Paths.get(".").toAbsolutePath().normalize().toString();
        fileChooser.setInitialDirectory(new File(currentPath));
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("All Files", "*.*"),
                new FileChooser.ExtensionFilter("PNG", "*.png"),
                new FileChooser.ExtensionFilter("GIF", "*.gif"),
                new FileChooser.ExtensionFilter("JPG", "*.jpg"),
                new FileChooser.ExtensionFilter("JPEG", "*.jpeg"),
                new FileChooser.ExtensionFilter("Bitmap Files", "*.bmp"));

        File imageFile = fileChooser.showOpenDialog(current);
        if (imageFile != null) {
            try {
                Image image = SwingFXUtils.toFXImage(ImageIO.read(imageFile), null);
                if (image != null) {
                    lblSize.setText("Size = " + String.format("%.0f", image.getWidth()) + " x " + String.format("%.0f", image.getHeight()));
                    if (image.getHeight() <= 840) {
                        imageView.setFitHeight(image.getHeight());
                    } else {
                        imageView.setFitHeight(840);
                    }

                    if (image.getWidth() <= 700) {
                        imageView.setFitWidth(image.getWidth());
                    } else {
                        imageView.setFitWidth(700);
                    }

                    imageView.setImage(image);
                    dirty.setValue(true);
                }
            } catch (IOException eIO) {
            }
        }
    }

    private void createCodeArea() {
        executor = Executors.newSingleThreadExecutor();
        codeArea = new CodeArea();
        codeArea.setParagraphGraphicFactory(LineNumberFactory.get(codeArea));
        Subscription cleanupWhenDone = codeArea.multiPlainChanges()
                .successionEnds(Duration.ofMillis(500))
                .supplyTask(this::computeHighlightingAsync)
                .awaitLatest(codeArea.multiPlainChanges())
                .filterMap(t -> {
                    if (t.isSuccess()) {
                        return Optional.of(t.get());
                    } else {
                        t.getFailure().printStackTrace();
                        return Optional.empty();
                    }
                })
                .subscribe(this::applyHighlighting);
        codePane = new StackPane(new VirtualizedScrollPane<>(codeArea));
        codePane.getStylesheets().add(ResourceController.class.getResource("java-keywords.css").toExternalForm());
        codePane.setPrefHeight(868);

        InputMap<KeyEvent> im = InputMap.consume(
                EventPattern.keyPressed(KeyCode.TAB),
                e -> codeArea.replaceSelection("    ")
        );
        Nodes.addInputMap(codeArea, im);
    }

    public void createImageArea() {
        imageLabel.setPrefSize(710, 848);
        imageLabel.setAlignment(Pos.CENTER);
        imageView.setPreserveRatio(true);
        imageLabel.setGraphic(imageView);
    }

    private Task<StyleSpans<Collection<String>>> computeHighlightingAsync() {
        String text = codeArea.getText();
        Task<StyleSpans<Collection<String>>> task = new Task<StyleSpans<Collection<String>>>() {
            @Override
            protected StyleSpans<Collection<String>> call() throws Exception {
                return computeHighlighting(text);
            }
        };
        executor.execute(task);
        return task;
    }

    private void applyHighlighting(StyleSpans<Collection<String>> highlighting) {
        codeArea.setStyleSpans(0, highlighting);
    }

    private static StyleSpans<Collection<String>> computeHighlighting(String text) {
        Matcher matcher = PATTERN.matcher(text);
        int lastKwEnd = 0;
        StyleSpansBuilder<Collection<String>> spansBuilder
                = new StyleSpansBuilder<>();
        while (matcher.find()) {
            String styleClass
                    = matcher.group("KEYWORD") != null ? "keyword"
                    : matcher.group("PAREN") != null ? "paren"
                    : matcher.group("BRACE") != null ? "brace"
                    : matcher.group("BRACKET") != null ? "bracket"
                    : matcher.group("SEMICOLON") != null ? "semicolon"
                    : matcher.group("STRING") != null ? "string"
                    : matcher.group("COMMENT") != null ? "comment"
                    : null;
            /* never happens */ assert styleClass != null;
            spansBuilder.add(Collections.emptyList(), matcher.start() - lastKwEnd);
            spansBuilder.add(Collections.singleton(styleClass), matcher.end() - matcher.start());
            lastKwEnd = matcher.end();
        }
        spansBuilder.add(Collections.emptyList(), text.length() - lastKwEnd);
        return spansBuilder.create();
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
        resourceName.getStyleClass().add("left");
        resourceName.setCellValueFactory(new PropertyValueFactory<>("name"));

        resourceType.getStyleClass().add("left");
        resourceType.setCellValueFactory(new PropertyValueFactory<>("resource"));
        mainTable.setItems(resourceData);

        mainTableListener();
    }

    public void populateMainTable(ArrayList list) {
        resources = list;

        resources.forEach((r) -> {
            resourceData.add(new ResourceInfoTable(r.getId(), r.getName(), r.getResType(), r.getSiteguid()));
        });

        Platform.runLater(new Runnable() {
            @Override
            public void run() {
                mainTable.requestFocus();
                mainTable.getSelectionModel().select(0);
                mainTable.getFocusModel().focus(0);
            }
        });
    }

    public void populateForm() {
        resourceInfo = mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
        resourceDataLogic.resetResourcesCache();
        selectedResource = resourceDataLogic.getResourceDetails(resourceInfo.getId());
        resName.setText(selectedResource.getName());

        resourceDataLogic.resetResourcesCache();

        switch (selectedResource.getResType()) {
            case 0:
                type = TEXT;
                imageBar.setVisible(false);
                recoveryBar.setLayoutX(684);
                lblSize.setVisible(false);
                resourceVBox.getChildren().clear();
                resourceVBox.getChildren().add(codePane);
                codeArea.replaceText(resourceDataLogic.getResourceAsText(selectedResource.getName()));
                //codeArea.setPrefWidth(200);
                //codeArea.setMaxWidth(200);
                dirty.setValue(false);
                break;
            case 1:
                type = IMAGE;
                imageBar.setVisible(true);
                recoveryBar.setLayoutX(930);
                lblSize.setVisible(true);
                resourceVBox.getChildren().clear();
                Image image = resourceDataLogic.getResourceAsImage(selectedResource.getName());
                lblSize.setText("");
                if (image != null) {
                    if (image.getHeight() <= 840) {
                        imageView.setFitHeight(image.getHeight());
                    } else {
                        imageView.setFitHeight(840);
                    }

                    if (image.getWidth() <= 700) {
                        imageView.setFitWidth(image.getWidth());
                    } else {
                        imageView.setFitWidth(700);
                    }

                    if (image.getWidth() <= 32 || image.getHeight() <= 32) {
                        imageView.setFitWidth(image.getWidth() * 3);
                        imageView.setFitHeight(image.getHeight() * 3);

                    }
                    lblSize.setText("Size = " + String.format("%.0f", image.getWidth()) + " x " + String.format("%.0f", image.getHeight()));
                }
                imageView.setImage(image);
                resourceVBox.setAlignment(Pos.CENTER);
                resourceVBox.getChildren().add(imageLabel);
                break;
            case 2:
                type = BINARY;
                lblSize.setVisible(false);
                imageBar.setVisible(false);
                recoveryBar.setLayoutX(684);
                resourceVBox.getChildren().clear();
                resourceVBox.getChildren().add(codePane);
                codeArea.replaceText(Base64Encoder.encodeChunked(resourceDataLogic.getResourceAsBinary(selectedResource.getName())));
                dirty.setValue(false);
                break;
        }

        btnRestoreBase.setDisable(resourceDataLogic.isBase(selectedResource.getId()));

        actionButtons.enableAfterNewRecord(mainTable);
        dirty.setValue(false);
    }

    @Override
    public void mainTableListener() {
        mainTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                mainTable.requestFocus();
                mainTable.getFocusModel().focus(mainTable.getSelectionModel().getSelectedIndex());
                populateForm();
                selectedRow = mainTable.getSelectionModel().getSelectedIndex();
            }
        });
    }

    @Override
    public void newRecord() {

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
        mainTable.getItems().clear();
        populateMainTable(new ArrayList(resourceDataLogic.getResourceList(localGuid)));
        actionButtons.enableAfterNewRecord(mainTable);
        dirty.setValue(false);
    }

    @Override
    public void resetFields() {
        dirty.setValue(false);
    }

    @Override
    public Boolean saveRecord() {
        if (!checkCompulsoryFields(fields, (Stage) apAnchor.getScene().getWindow())) {
            return false;
        }

        if (type == 1 && imageView.getImage() == null) {
            Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.noImage"), (Stage) apAnchor.getScene().getWindow(), selectedResource.getName(), true);
            return false;
        }

        Object[] record = new Object[5];
        record[1] = resName.getText();
        record[2] = type;

        switch (type) {
            case 0:
                try {
                    record[3] = Formats.BYTEA.parseValue(codeArea.getText());
                } catch (BasicException ex) {
                    record[3] = null;
                }
                break;
            case 1:
                if (imageView.getImage() == null) {
                    record[3] = null;
                } else {
                    record[3] = ImageUtils.writeImage(SwingFXUtils.fromFXImage(imageView.getImage(), null));
                }
                break;
            case 2:
                record[3] = Base64Encoder.decode(codeArea.getText());
                break;
            default:
                record[3] = null;
        }

        record[4] = (selectedResource == null) ? localGuid : selectedResource.getSiteguid();

        if (selectedResource == null || selectedResource.getId() == null) {
            String id = UUID.randomUUID().toString();
            record[0] = id;

            List<KeyedData> results = resourceDataLogic.getResourceFieldChecks(resName.getText(), (String) record[0]);
            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }
            try {
                resourceDataLogic.resourceInsert().exec(record);
                dirty.setValue(false);
                addTableRow(resourceDataLogic.getResourceDetails(id));
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Save Error");
                return false;
            }
        } else {
            record[0] = selectedResource.getId();
            List<KeyedData> results = resourceDataLogic.getResourceFieldChecks(resName.getText(), (String) record[0]);
            if (!checkForDuplicateEntries(results, entries)) {
                return false;
            }

            try {
                resourceDataLogic.resourceUpdate().exec(record);
                dirty.setValue(false);
                updateRow(selectedRow, resourceDataLogic.getResourceDetails(selectedResource.getId()));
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
    }

    @Override
    public void updateRow(Integer oldRow, Object o) {
        ResourceInfo p = (ResourceInfo) o;
        Integer row = mainTable.getSelectionModel().getSelectedIndex();
        mainTable.getItems().set(oldRow, new ResourceInfoTable(p.getId(), p.getName(), p.getResType(), p.getSiteguid()));
        mainTable.getSelectionModel().select(row);

    }

    public Boolean isDirty() {
        return dirty.getValue();
    }

    @Override
    public void addTableRow(Object o) {
        ResourceInfo resource = (ResourceInfo) o;
        resourceData.add(new ResourceInfoTable(resource.getId(), resource.getName(), resource.getResType(), resource.getSiteguid()));
        mainTable.getSelectionModel().select(mainTable.getItems().size() - 1);
        mainTable.scrollTo(mainTable.getItems().size() - 1);
    }

    @Override
    public void deleteRecord() {
        ResourceInfoTable customer = (ResourceInfoTable) mainTable.getItems().get(mainTable.getSelectionModel().getSelectedIndex());
        selectedResource = resourceDataLogic.getResourceDetails(resourceInfo.getId());
        if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.questionDelete"),
                (Stage) apAnchor.getScene().getWindow(), selectedResource.getName(), true) == 0) {
            try {
                resourceDataLogic.removeResource(selectedResource.getId(), selectedResource.getSiteguid());
                mainTable.getItems().removeAll(mainTable.getSelectionModel().getSelectedItems());
            } catch (BasicException e) {
                Dialogs.showDialog(Dialogs.WARNING, LocalResource.getString("dialog.deleteFailedContext"), (Stage) apAnchor.getScene().getWindow(), true);
            }
        }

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

    }

    @Override
    public void clearSearchResults() {

    }

    @Override
    public void updateTable(Integer newRow) {

    }

    @Override
    public void cancelEdit() {
        resetFields();

        updateTable(mainTable.getSelectionModel().getSelectedIndex());
        populateForm();
        dirty.setValue(false);

    }

    @Override
    public void enableTableView() {

    }

}
