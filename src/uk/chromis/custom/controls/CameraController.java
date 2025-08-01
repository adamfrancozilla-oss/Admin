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

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamPanel;
import java.awt.Graphics2D;
import javafx.fxml.Initializable;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.AnchorPane;

import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.embed.swing.SwingFXUtils;
import javafx.embed.swing.SwingNode;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Bounds;
import javafx.geometry.Orientation;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.ImageView;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.stage.Stage;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import static uk.chromis.custom.controls.ImageEditor.dirty;
import uk.chromis.globals.IconFactory;

public class CameraController implements Initializable {

    public StackPane imagePane;
    private Button btnTakePhoto = new Button();
    private Button btnCancel = new Button();
    public ToolBar cameraButtons;
    public AnchorPane anchorPane;
    public ImageView photoView;

    private Webcam webcam;
    private WebcamPanel webPanel;
    private BufferedImage img = null;
    private CaptureSelectionArea captureSelection;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        webcam = WebCamera.getInstance().getWebcam();
        if (webcam == null) {
            System.exit(-1);
        }

        cameraButtons.setOrientation(Orientation.VERTICAL);
        cameraButtons.setPrefSize(58.0, 253.0);
        cameraButtons.setLayoutY(3.0);
        cameraButtons.setLayoutX(335.0);

        btnTakePhoto.setGraphic(IconFactory.getIconImage("camera.png"));
        btnCancel.setGraphic(IconFactory.getIconImage("remove.png"));

        btnTakePhoto.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnCancel.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");

        cameraButtons.setBorder(new Border(new BorderStroke(Color.BLACK, BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(0.00))));
        cameraButtons.getItems().addAll(btnTakePhoto, btnCancel);

        btnCancel.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                dirty.setValue(true);
                img = null;
                Stage stage = (Stage) anchorPane.getScene().getWindow();
                stage.close();
            }
        });

        btnTakePhoto.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                Bounds selectionBounds = captureSelection.getBounds();

                if (selectionBounds == null) {
                    img = webcam.getImage();
                } else {
                    crop(selectionBounds);
                }
                Stage stage = (Stage) anchorPane.getScene().getWindow();
                stage.close();
            }
        });

        Group imageLayer = new Group();

        imageLayer.getChildren().add(photoView);

        photoView.setOpacity(0);
        SwingNode swingNode = new SwingNode();
        createSwingContent(swingNode);
        imagePane.getChildren().add(swingNode);
        imagePane.getChildren().add(imageLayer);

        captureSelection = new CaptureSelectionArea(imageLayer);
    }

    public BufferedImage getImage() {
        return img;
    }

    private void crop(Bounds bounds) {
        int width = (int) bounds.getWidth();
        int height = (int) bounds.getHeight();

        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        parameters.setViewport(new Rectangle2D(bounds.getMinX(), bounds.getMinY(), width, height));

        WritableImage wi = new WritableImage(width, height);

        ImageView imageView = new ImageView(SwingFXUtils.toFXImage(webcam.getImage(), null));
        imageView.snapshot(parameters, wi);

        BufferedImage bufImageARGB = SwingFXUtils.fromFXImage(wi, null);
        BufferedImage bufImageRGB = new BufferedImage(bufImageARGB.getWidth(), bufImageARGB.getHeight(), BufferedImage.OPAQUE);

        Graphics2D graphics = bufImageRGB.createGraphics();
        graphics.drawImage(bufImageARGB, 0, 0, null);

        img = bufImageRGB;
        graphics.dispose();

    }

    private void createSwingContent(final SwingNode swingNode) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                JPanel cameraPanel = new JPanel();
                cameraPanel.setPreferredSize(new java.awt.Dimension(325, 265));
                webPanel = WebCamera.getInstance().getWebcamPanel();
                cameraPanel.add(webPanel);
                swingNode.setContent(cameraPanel);
            }
        });
    }

    public BufferedImage getCapturedImage() {
        return img;
    }

    public static class CaptureSelectionArea {

        final DragContext dragContext = new DragContext();
        Rectangle rect = new Rectangle();
        Double startX;
        Double startY;

        Group group;

        public Bounds getBounds() {
            if ((rect.getHeight() * rect.getWidth()) == 0) {
                return null;
            }
            return rect.getBoundsInParent();
        }

        public CaptureSelectionArea(Group group) {

            this.group = group;

            rect = new Rectangle(0, 0, 0, 0);
            rect.setStroke(Color.BLUE);
            rect.setStrokeWidth(1);
            rect.setStrokeLineCap(StrokeLineCap.ROUND);
            rect.setFill(Color.LIGHTBLUE.deriveColor(0, 1.2, 1, 0.6));

            group.addEventHandler(MouseEvent.MOUSE_PRESSED, onMousePressedEventHandler);
            group.addEventHandler(MouseEvent.MOUSE_DRAGGED, onMouseDraggedEventHandler);

        }

        EventHandler<MouseEvent> onMousePressedEventHandler = new EventHandler<MouseEvent>() {

            @Override
            public void handle(MouseEvent event) {

                if (event.isSecondaryButtonDown()) {
                    return;
                }
                // remove old rect
                rect.setX(0);
                rect.setY(0);
                rect.setWidth(0);
                rect.setHeight(0);

                group.getChildren().remove(rect);

                // prepare new drag operation
                dragContext.mouseAnchorX = event.getX();
                dragContext.mouseAnchorY = event.getY();

                rect.setX(dragContext.mouseAnchorX);
                rect.setY(dragContext.mouseAnchorY);
                rect.setWidth(0);
                rect.setHeight(0);

                startX = rect.getX();
                startY = rect.getY();
                group.getChildren().add(rect);

            }
        };

        EventHandler<MouseEvent> onMouseDraggedEventHandler = new EventHandler<MouseEvent>() {

            @Override
            public void handle(MouseEvent event) {

                if (event.isSecondaryButtonDown()) {
                    return;
                }

                double offsetX = event.getX() - dragContext.mouseAnchorX;
                double offsetY = event.getY() - dragContext.mouseAnchorY;

                if (offsetX > 0) {
                    if ((startX + offsetX) >= 324.0) {
                        offsetX = 324.0 - startX;
                    }
                    rect.setWidth(offsetX);
                } else {
                    if ((startX + offsetX) <= 0.0) {
                        offsetX = 0 - startX;
                        rect.setX(1);
                    } else {
                        rect.setX(event.getX());
                    }
                    rect.setWidth(dragContext.mouseAnchorX - rect.getX());
                }

                if (offsetY > 0) {
                    if ((startY + offsetY) >= 244.0) {
                        offsetY = 245.0 - startY;
                    }
                    rect.setHeight(offsetY);
                } else {
                    if ((startY + offsetY) <= 0) {
                        offsetY = 0 - startY;
                        rect.setY(3);
                    } else {
                        rect.setY(event.getY());
                    }
                    rect.setHeight(dragContext.mouseAnchorY - rect.getY());
                }
            }
        };

        private static final class DragContext {

            public double mouseAnchorX;
            public double mouseAnchorY;
        }
    }

}
