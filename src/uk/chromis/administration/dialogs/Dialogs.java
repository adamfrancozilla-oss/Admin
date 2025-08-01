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


package uk.chromis.administration.dialogs;

import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.MessageFormat;
import java.util.Optional;
import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import uk.chromis.pos.forms.LocalResource;

public class Dialogs {

    public static final int NONE = 0;
    public static final int ERROR = 4;
    public static final int INFORMATION = 1;
    public static final int CONFIRMATION = 7;
    public static final int WARNING = 8;

    private static Integer result = -1;

    private static final Button btnOK = new Button("OK");
    private static final Button btnYes = new Button("Yes");
    private static final Button btnNo = new Button("No");
    private static Double width = 360.0;
    private static Double height = 140.0;
    private static AnchorPane apPane = new AnchorPane();
    private static Stage stage = new Stage();
    private static Stage parent = new Stage();
    private static ButtonBar btnBar = new ButtonBar();
    private static Label message = new Label();
    private static Label iconLabel = new Label();
    private static Image img;

    public void Dialogs() {
    }

    public static Results inputDialog(Stage stage) {
        //public static Results inputDialog() {
        
        Dialog<Results> dialog = new Dialog<>();
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Label newTable = new Label("New Table Details");
        newTable.getStyleClass().add("header");
        newTable.setLayoutX(14);
        newTable.setLayoutY(15);

        Separator sp = new Separator();
        sp.setLayoutX(4);
        sp.setLayoutY(50);

        Label name = new Label("Table Name");
        name.setLayoutX(5);
        name.setLayoutY(65);

        TextField tableName = new TextField();
        tableName.setLayoutX(110);
        tableName.setLayoutY(65);
        tableName.setPrefSize(200, 25);

        Label lblcovers = new Label("Covers");
        lblcovers.setLayoutX(5);
        lblcovers.setLayoutY(100);

        TextField covers = new TextField("0");
        covers.setLayoutX(110);
        covers.setLayoutY(100);
        covers.setPrefSize(50, 25);

        covers.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("\\d*?")) {
                covers.setText(oldValue);
            }
        });

        covers.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                covers.setText((covers.getText().isEmpty()) ? "0" : covers.getText());
            }
        });

        dialogPane.setPrefSize(350, 175);
        dialogPane.setContent(new Pane(newTable, sp, name, tableName, lblcovers, covers));

        Platform.runLater(tableName::requestFocus);
        dialog.setResultConverter((ButtonType button) -> {
            if (button == ButtonType.OK) {
                return new Results(tableName.getText(), covers.getText()
                );
            }
            return null;
        });

        
        dialog.setX(stage.getX() + (stage.getWidth() / 2) - 175);
        dialog.setY(stage.getY() + (stage.getHeight() / 2) - 85);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initStyle(StageStyle.UNDECORATED);
        dialogPane.getStylesheets().add(LocalResource.cssResource);
        dialogPane.getStyleClass().add("fullDialog");

        Optional<Results> optionalResult = dialog.showAndWait();

        if (optionalResult.isPresent()) {
            return new Results(tableName.getText(), covers.getText());
        };

        return null;
    }

    public static Integer showDialog(Integer newWidth, Integer newHeight, int dialogType, String txtMessage, Stage parent) {
        width = (newWidth != null) ? Double.valueOf(newWidth) : 360.0;
        height = (newHeight != null) ? Double.valueOf(newHeight) : 140.0;
        createDialog(dialogType, txtMessage, parent, null, false);
        return result;
    }

    public static Integer showDialog(Integer newWidth, Integer newHeight, int dialogType, String txtMessage, Stage parent, Boolean undecorated) {
        width = (newWidth != null) ? Double.valueOf(newWidth) : 360.0;
        height = (newHeight != null) ? Double.valueOf(newHeight) : 140.0;
        height = Double.valueOf(newHeight);
        createDialog(dialogType, txtMessage, parent, null, undecorated);
        return result;
    }

    public static Integer showDialog(Integer newWidth, Integer newHeight, int dialogType, String txtMessage, Stage parent, String params, Boolean undecorated) {
        width = (newWidth != null) ? Double.valueOf(newWidth) : 360.0;
        height = (newHeight != null) ? Double.valueOf(newHeight) : 140.0;
        createDialog(dialogType, txtMessage, parent, new Object[]{params}, undecorated);
        return result;
    }

    public static Integer showDialog(Integer newWidth, Integer newHeight, int dialogType, String txtMessage, Stage parent, Object[] args, Boolean undecorated) {
        width = (newWidth != null) ? Double.valueOf(newWidth) : 360.0;
        height = (newHeight != null) ? Double.valueOf(newHeight) : 140.0;
        createDialog(dialogType, txtMessage, parent, args, undecorated);
        return result;
    }

    public static Integer showDialog(int dialogType, String txtMessage, Stage parent) {
        width = 360.0;
        height = 140.0;
        createDialog(dialogType, txtMessage, parent, null, false);
        return result;
    }

    public static Integer showDialog(int dialogType, String txtMessage, Stage parent, Boolean undecorated) {
        width = 360.0;
        height = 140.0;
        createDialog(dialogType, txtMessage, parent, null, undecorated);
        return result;
    }

    public static Integer showDialog(int dialogType, String txtMessage, Stage parent, String params, Boolean undecorated) {
        width = 360.0;
        height = 140.0;
        createDialog(dialogType, txtMessage, parent, new Object[]{params}, undecorated);
        return result;
    }

    public static Integer showDialog(int dialogType, String txtMessage, Stage parent, Object[] args, Boolean undecorated) {
        width = 360.0;
        height = 140.0;
        createDialog(dialogType, txtMessage, parent, args, undecorated);
        return result;
    }

    private static void createDialog(int dialogType, String txtMessage, Stage newParent, Object[] args, Boolean undecorated) {
        parent = newParent;
        btnBar = new ButtonBar();
        message = new Label();
        apPane = new AnchorPane();
        stage = new Stage();

        iconLabel = new Label();
        iconLabel.setPrefSize(48.0, 48.0);

        btnOK.setOnAction(e -> {
            result = 0;
            stage.close();
        });
        btnYes.setOnAction(event -> {
            result = 0;
            stage.close();
        });
        btnNo.setOnAction(event -> {
            result = 1;
            stage.close();
        });

        btnBar.getButtons().clear();
        switch (dialogType) {
            case 1:
                img = new Image("uk/chromis/administration/dialogs/information.png");
                iconLabel.setGraphic(new ImageView(img));
                btnBar.getButtons().addAll(btnOK);
                break;
            case 4:
                img = new Image("uk/chromis/administration/dialogs/error.png");
                iconLabel.setGraphic(new ImageView(img));
                btnBar.getButtons().addAll(btnOK);
                break;
            case 7:
                img = new Image("uk/chromis/administration/dialogs/confirmation.png");
                iconLabel.setGraphic(new ImageView(img));
                btnBar.getButtons().addAll(btnYes, btnNo);
                break;
            case 8:
                img = new Image("uk/chromis/administration/dialogs/warning.png");
                iconLabel.setGraphic(new ImageView(img));
                btnBar.getButtons().addAll(btnOK);
                break;
            default:
                btnBar.getButtons().addAll(btnOK);
                iconLabel = new Label();
        }

        iconLabel.setLayoutX(8.0);
        iconLabel.setLayoutY(10.0);

        message.setWrapText(true);
        message.setText(MessageFormat.format(txtMessage, args));
        message.setAlignment(Pos.TOP_LEFT);
        message.setFont(new Font(13.0));
        message.setLayoutX(72.0);
        message.getStyleClass().add("dialogMessage");
        message.setLayoutY(20.0);
        message.setPrefSize(width - 90.0, height - 70.0);

        btnBar.setLayoutX(0.0);
        btnBar.setPrefSize(width - 25.0, 40);
        btnBar.setLayoutY(height - 45.0);

        apPane.setPrefSize(width, height);
        apPane.getStylesheets().add(LocalResource.cssResource);
        apPane.getStyleClass().add("anchorBorder");
        apPane.getChildren().addAll(iconLabel, message, btnBar);

        if (undecorated) {
            stage.initStyle(StageStyle.UNDECORATED);
        }
        stage.setX(parent.getX() + (parent.getWidth() / 2) - (width / 2));
        stage.setY(parent.getY() + (parent.getHeight() / 2) - (height / 2));
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setScene(new Scene(apPane));

        stage.showAndWait();

    }

    public static void errorAlert(Exception ex, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Exception");
        alert.setHeaderText("Exception Dialog");
        alert.setContentText(message);

        // Create expandable Exception.
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        ex.printStackTrace(pw);
        String exceptionText = sw.toString();

        Label label = new Label("Exception stacktrace :");

        TextArea textArea = new TextArea(exceptionText);
        textArea.setEditable(false);
        textArea.setWrapText(true);

        textArea.setMaxWidth(Double.MAX_VALUE);
        textArea.setMaxHeight(Double.MAX_VALUE);
        GridPane.setVgrow(textArea, Priority.ALWAYS);
        GridPane.setHgrow(textArea, Priority.ALWAYS);

        GridPane expContent = new GridPane();
        expContent.setMaxWidth(Double.MAX_VALUE);
        expContent.add(label, 0, 0);
        expContent.add(textArea, 0, 1);

// Set expandable Exception into the dialog pane.
        alert.getDialogPane().setExpandableContent(expContent);
        alert.showAndWait();
    }

    public static class Results {

        String tableName;
        String covers;

        public Results(String name, String covers) {
            this.tableName = name;
            this.covers = covers;
        }

        public String getTableName() {
            return tableName;
        }

        public String getCovers() {
            return covers;
        }
    }

}
