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


package uk.chromis.custom.controls;

import javafx.embed.swing.SwingFXUtils;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToolBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Tooltip;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.main.Start;
import uk.chromis.commons.utils.TerminalInfo;
import uk.chromis.pos.forms.LocalResource;
import javafx.scene.text.Font;
import uk.chromis.globals.IconFactory;

public class ImageEditor extends Pane {

    private Boolean imageSupplied = false;
    private Button btnTakePhoto = new Button();
    private Button btnLoadImage = new Button();
    private Button btnDelete = new Button();
    private Label lblSize;
    private Label lblImageSize = new Label();

    private ToolBar imageBar;
    private static File currentDirectory = null;
    private BufferedImage buffered_Img = null;
    private Dimension m_maxsize = new Dimension(255, 240);
    private Label imageLabel = new Label();
    private Boolean cameraAvailable = false;
    private Font tooltipFont;

    public static BooleanProperty dirty = new SimpleBooleanProperty();

    public ImageEditor() {

        dirty.setValue(false);

        if (TerminalInfo.isWebCamActive()) {
            if (WebCamera.getInstance().getWebcam() != null) {
                cameraAvailable = WebCamera.getInstance().isCameraOpen();
                WebCamera.getInstance().getWebcam().getDiscoveryService().setEnabled(false);
                WebCamera.getInstance().getWebcam().getDiscoveryService().stop();
            }
        }

        imageLabel.setPrefSize(260, 243);
        lblImageSize.setLayoutX(2.0);
        lblImageSize.setLayoutY(2.0);
        imageLabel.setGraphic(IconFactory.getIconImage("no-picture80.png"));
        imageLabel.setAlignment(Pos.CENTER);

        //Create the toolbar to be added to the object
        lblSize = new Label();
        lblSize.setPrefSize(48.0, 40.0);

        lblImageSize = new Label("");
        lblImageSize.setPrefSize(265.0, 20.0);
        lblImageSize.setLayoutX(0.0);
        lblImageSize.setLayoutY(255.0);
        lblImageSize.setAlignment(Pos.CENTER);

        imageBar = new ToolBar();
        imageBar.setOrientation(Orientation.VERTICAL);
        imageBar.setPrefSize(57.0, 278.0);
        imageBar.setLayoutY(1.0);
        imageBar.setLayoutX(265.0);

        btnTakePhoto.setGraphic(IconFactory.getIconImage("camera.png"));
        btnLoadImage.setGraphic(IconFactory.getIconImage("file.png"));
        btnDelete.setGraphic(IconFactory.getIconImage("delete.png"));

        btnTakePhoto.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnLoadImage.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnDelete.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");

        btnTakePhoto.setTooltip(new Tooltip(LocalResource.getString("tooltip.takePhoto")));
        Tooltip tt = btnTakePhoto.getTooltip();
        tooltipFont = new Font(tt.getFont().getName(), 14);
        btnTakePhoto.getTooltip().setFont(tooltipFont);

        btnLoadImage.setTooltip(new Tooltip(LocalResource.getString("tooltip.selectImage")));
        btnLoadImage.getTooltip().setFont(tooltipFont);

        btnDelete.setTooltip(new Tooltip(LocalResource.getString("tooltip.removeImage")));
        btnDelete.getTooltip().setFont(tooltipFont);

        imageBar.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(0.00))));
        imageBar.getItems().addAll(btnTakePhoto, btnLoadImage, btnDelete, lblSize);

        this.getChildren().clear();
        this.getChildren().addAll(imageLabel, lblImageSize, imageBar);

        setPrefSize(325.0, 280.0);
        setBorder(new Border(new BorderStroke(Color.valueOf("#d1d4d6"), BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(1.00))));
        createActionListners();

        btnTakePhoto.setDisable(!cameraAvailable);

        //Setup drag and drop functionality
        imageLabel.setOnDragOver(new EventHandler<DragEvent>() {
            public void handle(DragEvent event) {
                if (event.getDragboard().hasFiles()) {
                    event.acceptTransferModes(TransferMode.ANY);
                }
                event.consume();
            }
        });

        imageLabel.setOnDragDropped(new EventHandler<DragEvent>() {
            public void handle(DragEvent event) {
                final Dragboard db = event.getDragboard();
                final boolean isAccepted = db.getFiles().size() == 1 && (db.getFiles().get(0).getName().toLowerCase().endsWith(".png")
                        || db.getFiles().get(0).getName().toLowerCase().endsWith(".jpeg")
                        || db.getFiles().get(0).getName().toLowerCase().endsWith(".jpg")
                        || db.getFiles().get(0).getName().toLowerCase().endsWith(".bmp")
                        || db.getFiles().get(0).getName().toLowerCase().endsWith(".gif"));
                if (isAccepted) {
                    //if the dropped file is good the display it
                    File imageFile = new File(db.getFiles().get(0).getAbsolutePath());
                    try {
                        BufferedImage img = ImageIO.read(imageFile);
                        if (m_maxsize != null && (img.getHeight() > m_maxsize.height || img.getWidth() > m_maxsize.width)) {
                            if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.resizeImage"), Start.BASESTAGE, true) == 0) {
                                img = resizeImage(img);
                            }
                        }
                        NumberFormat nformat = new DecimalFormat("####0");
                        lblImageSize.setText("Size = " + nformat.format(img.getWidth()) + " x " + nformat.format(img.getHeight()));
                        setImage(resizeImage(img));
                        dirty.setValue(true);
                    } catch (IOException e) {
                        e.printStackTrace();
                        event.consume();
                    }
                } else {
                    event.consume();
                }
                event.consume();
            }
        });
    }

    public void setImageBarX(Double x) {
        imageBar.setLayoutX(x);
    }

    public void setImageBoxSize(Double x, Double y) {
        imageLabel.setPrefSize(x, y);
        lblImageSize.setLayoutY(y + 7);
        imageBar.setPrefSize(53.0, 860.0);
    }

    public void setNewSizeLimit(Integer x, Integer y) {
        m_maxsize = new Dimension(x, y);
    }

    public BufferedImage getImage() {
        return buffered_Img;
    }

    public Boolean isDirty() {
        return dirty.getValue();
    }

    private void createActionListners() {

        btnTakePhoto.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                CameraController cameraControl = null;
                try {
                    Stage showStage = new Stage();
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/uk/chromis/custom/controls/camerapanel.fxml"));
                    cameraControl = new CameraController();
                    loader.setController(cameraControl);
                    Parent childRoot = loader.load();
                    Scene scene = new Scene(childRoot, 395, 260);
                    scene.getStylesheets().add(LocalResource.cssResource);
                    showStage.setScene(scene);
                    showStage.initStyle(StageStyle.UNDECORATED);
                    showStage.initModality(Modality.APPLICATION_MODAL);
                    Stage current = Start.BASESTAGE;
                    showStage.setX(current.getX() + (current.getWidth() / 2) - 210);
                    showStage.setY(current.getY() + (current.getHeight() / 2) - 122);
                    showStage.showAndWait();
                } catch (Exception e) {
                    Dialogs.errorAlert(e, "Camera Panel ");
                }
                if (cameraControl.getCapturedImage() != null) {
                    BufferedImage img = cameraControl.getCapturedImage();
                    if (m_maxsize != null && (img.getHeight() > m_maxsize.height || img.getWidth() > m_maxsize.width)) {
                        if (m_maxsize != null && (img.getHeight() > m_maxsize.height || img.getWidth() > m_maxsize.width)) {
                            if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.resizeImage"), Start.BASESTAGE, true) == 0) {
                                img = resizeImage(img);
                            }
                        }
                    }
                    imageSupplied = true;
                    NumberFormat nformat = new DecimalFormat("####0");
                    lblImageSize.setText("Size = " + nformat.format(img.getWidth()) + " x " + nformat.format(img.getHeight()));
                    setImage(resizeImage(img));
                    closeCamera();
                    dirty.setValue(true);
                }
            }
        });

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
    }

    public void closeCamera() {
        btnTakePhoto.setDisable(!cameraAvailable);
        btnLoadImage.setDisable(false);
        btnDelete.setDisable(false);
        imageLabel.setVisible(true);
    }

    public void disableCamera(Boolean isDisabled) {
        cameraAvailable = !isDisabled;
        btnTakePhoto.setDisable(isDisabled);
    }

    private void loadImage() {
        FileChooser fileChooser = new FileChooser();
        // Stage stage = new Stage();
        String currentPath = Paths.get(".").toAbsolutePath().normalize().toString();
        fileChooser.setInitialDirectory(new File(currentPath));
        fileChooser.getExtensionFilters().clear();
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("PNG", "*.png"),
                new FileChooser.ExtensionFilter("GIF", "*.gif"),
                new FileChooser.ExtensionFilter("JPG", "*.jpg"),
                new FileChooser.ExtensionFilter("JPEG", "*.jpeg"),
                new FileChooser.ExtensionFilter("Bitmap Files", "*.bmp"));

        File imageFile = fileChooser.showOpenDialog(Start.BASESTAGE);
        if (imageFile != null) {
            try {
                BufferedImage img = ImageIO.read(imageFile);
                if (img != null) {
                    if (m_maxsize != null && (img.getHeight() > m_maxsize.height || img.getWidth() > m_maxsize.width)) {
                        if (m_maxsize != null && (img.getHeight() > m_maxsize.height || img.getWidth() > m_maxsize.width)) {
                            if (Dialogs.showDialog(Dialogs.CONFIRMATION, LocalResource.getString("dialog.resizeImage"), Start.BASESTAGE, true) == 0) {
                                img = resizeImage(img);
                                imageSupplied = true;
                                NumberFormat nformat = new DecimalFormat("####0");
                                lblImageSize.setText("Size = " + nformat.format(img.getWidth()) + " x " + nformat.format(img.getHeight()));
                                setImage(img);
                                dirty.setValue(true);
                            } else {
                                imageSupplied = true;
                                NumberFormat nformat = new DecimalFormat("####0");
                                lblImageSize.setText("Size = " + nformat.format(img.getWidth()) + " x " + nformat.format(img.getHeight()));
                                setImage(img);
                                dirty.setValue(true);
                            }
                        }
                    }
                    imageSupplied = true;
                    NumberFormat nformat = new DecimalFormat("####0");
                    lblImageSize.setText("Size = " + nformat.format(img.getWidth()) + " x " + nformat.format(img.getHeight()));
                    setImage(img);
                    dirty.setValue(true);
                }
            } catch (IOException eIO) {
            }
        }
    }

    public void setMaxSize(Double width, Double height) {
        m_maxsize.setSize(width, height);
    }

    public void setImage(BufferedImage img) {
        BufferedImage oldimg = buffered_Img;
        buffered_Img = img;
        if (buffered_Img == null) {
            imageSupplied = false;
            imageLabel.setGraphic(IconFactory.getIconImage("no-picture80.png"));
            lblImageSize.setText("");
        } else {
            imageSupplied = true;
            Image image = SwingFXUtils.toFXImage(img, null);
            imageLabel.setGraphic(new ImageView(image));
            NumberFormat nformat = new DecimalFormat("####0");
            lblImageSize.setText("Size = " + nformat.format(img.getWidth()) + " x " + nformat.format(img.getHeight()));
        }
    }

    private BufferedImage getScaledImage(BufferedImage src, int w, int h) {
        int finalw = w;
        int finalh = h;
        double factor = 1.0d;
        if (src.getWidth() > src.getHeight()) {
            factor = ((double) src.getHeight() / (double) src.getWidth());
            finalh = (int) (finalw * factor);
        } else {
            factor = ((double) src.getWidth() / (double) src.getHeight());
            finalw = (int) (finalh * factor);
        }

        BufferedImage resizedImg = new BufferedImage(finalw, finalh, BufferedImage.TRANSLUCENT);
        Graphics2D g2 = resizedImg.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(src, 0, 0, finalw, finalh, null);
        g2.dispose();
        return resizedImg;
    }

    private BufferedImage resizeImage(BufferedImage img) {
        int myheight = img.getHeight();
        int mywidth = img.getWidth();

        if (myheight > m_maxsize.height) {
            mywidth = (int) (mywidth * m_maxsize.height / myheight);
            myheight = m_maxsize.height;
        }
        if (mywidth > m_maxsize.width) {
            myheight = (int) (myheight * m_maxsize.width / mywidth);
            mywidth = m_maxsize.width;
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

}
