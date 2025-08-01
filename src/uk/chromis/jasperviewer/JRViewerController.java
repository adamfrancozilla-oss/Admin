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


package uk.chromis.jasperviewer;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javafx.fxml.Initializable;
import java.net.URL;
import java.text.MessageFormat;
import java.util.*;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Stage;
import javax.imageio.ImageIO;
import net.sf.jasperreports.engine.JRDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.export.JRXlsExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimplePdfExporterConfiguration;
import net.sf.jasperreports.export.SimpleXlsReportConfiguration;
import uk.chromis.globals.IconFactory;
import uk.chromis.pos.forms.LocalResource;

public class JRViewerController implements Initializable {

    public AnchorPane apAnchor;
    public Button btnPrint;
    public Button btnSave;
    public Button btnExit;
    public Pane headerPane;
    public Pane footerPane;
    public ScrollPane scrollPane;
    public Label footerLabel;
    public ImageView imageView;
    public Spinner pageSpinner;

    public Slider zoomLevel;

    private JRViewerFxMode printMode;
    private String reportFilename;
    private JRDataSource reportDataset;
    private Map reportParameters;
    private ChangeListener<Number> zoomListener;
    private JasperPrint jasperPrint;

    private Double zoomFactor;
    private double imageHeight;
    private double imageWidth;
    private List<Integer> pages;
    private Font tooltipFont;

    public void initialize(URL location, ResourceBundle resources) {

        btnPrint.setGraphic(IconFactory.getIconImage("printer32.png"));
        btnPrint.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnPrint.setTooltip(new Tooltip(LocalResource.getString("tooltip.printOrder")));
        Tooltip tt = btnPrint.getTooltip();
        tooltipFont = new Font(tt.getFont().getName(), 14);
        btnPrint.getTooltip().setFont(tooltipFont);

        btnSave.setGraphic(IconFactory.getIconImage("save32.png"));
        btnSave.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnSave.setTooltip(new Tooltip(LocalResource.getString("tooltip.saveOrder")));
        btnSave.getTooltip().setFont(tooltipFont);

        btnExit.setGraphic(IconFactory.getIconImage("exit32.png"));
        btnExit.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnExit.setTooltip(new Tooltip(LocalResource.getString("tooltip.exitOrder")));
        btnExit.getTooltip().setFont(tooltipFont);

        scrollPane.prefWidthProperty().bind(apAnchor.widthProperty().subtract(10));
        scrollPane.prefHeightProperty().bind(apAnchor.heightProperty().subtract(90));

        headerPane.prefWidthProperty().bind(apAnchor.widthProperty().subtract(8));
        footerPane.prefWidthProperty().bind(apAnchor.widthProperty().subtract(6));

        footerLabel.layoutXProperty().bind(apAnchor.widthProperty().subtract(200).divide(2));

        apAnchor.heightProperty().addListener(observable -> footerPane.setLayoutY(apAnchor.getHeight() - 35.00));

    }

    public void show() {
        if (reportParameters == null) {
            reportParameters = new HashMap();
        }
        if (printMode == null || printMode == JRViewerFxMode.REPORT_VIEW) {
            zoomFactor = 1.0d;
            zoomLevel.setValue(100d);
            imageView.setX(0);
            imageView.setY(0);
            imageHeight = jasperPrint.getPageHeight() * 1.2;
            imageWidth = jasperPrint.getPageWidth() * 1.2;
            if (zoomListener != null) {
                zoomLevel.valueProperty().removeListener(zoomListener);
            }
            zoomListener = new ChangeListener<Number>() {

                public void changed(ObservableValue<? extends Number> observable,
                        Number oldValue, Number newValue) {
                    zoomFactor = newValue.doubleValue() / 100;
                    imageView.setFitHeight(imageHeight * zoomFactor);
                    imageView.setFitWidth(imageWidth * zoomFactor);
                }
            };

            zoomLevel.valueProperty().addListener(zoomListener);
            if (jasperPrint.getPages().size() > 0) {
                viewPage(0);
                pages = new ArrayList<Integer>();
                for (int i = 0; i < jasperPrint.getPages().size(); i++) {
                    pages.add(i + 1);
                }
            }

            int totalPages = (int) FXCollections.observableArrayList(pages).size();
            SpinnerValueFactory.IntegerSpinnerValueFactory pageFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, totalPages, 1);
            pageSpinner.setValueFactory(pageFactory);
            pageFactory.valueProperty().addListener((obs, oldValue, newValue)
                    -> {
                viewPage((int) pageSpinner.getValueFactory().getValue() - 1);
                footerLabel.setText(MessageFormat.format(LocalResource.getString("lbl.pageNumber"), (int) pageSpinner.getValueFactory().getValue(), totalPages));
            }
            );
            footerLabel.setText(MessageFormat.format(LocalResource.getString("lbl.pageNumber"), 1, totalPages));
        } else if (printMode == JRViewerFxMode.REPORT_PRINT) {
            print();
        }
    }

    private void viewPage(int pageNumber) {
        imageView.setFitHeight(imageHeight * zoomFactor);
        imageView.setFitWidth(imageWidth * zoomFactor);
        imageView.setImage(getImage(pageNumber));
    }

    private WritableImage getImage(int pageNumber) {
        BufferedImage image = null;
        try {
            image = (BufferedImage) JasperPrintManager.printPageToImage(jasperPrint, pageNumber, 2);
        } catch (JRException e) {
            e.printStackTrace();
        }
        WritableImage fxImage = new WritableImage(jasperPrint.getPageWidth(), jasperPrint.getPageHeight());
        return SwingFXUtils.toFXImage(image, fxImage);
    }

    public void setJasperPrint(JasperPrint jasperPrint) {
        this.jasperPrint = jasperPrint;
    }

    public JasperPrint getJasperPrint() {
        return jasperPrint;
    }

    public void exit() {
        Stage current = (Stage) apAnchor.getScene().getWindow();
        current.close();
    }

    public void print() {
        try {
            JasperPrintManager.printReport(jasperPrint, true);
        } catch (JRException e) {
            e.printStackTrace();
        }
    }

    public boolean save() {
        Stage current = (Stage) apAnchor.getScene().getWindow();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save File");
        fileChooser.getExtensionFilters().add(new ExtensionFilter("PDF Document", Arrays.asList("*.pdf", "*.PDF")));
     //   fileChooser.getExtensionFilters().add(new ExtensionFilter("PNG image", Arrays.asList("*.png", "*.PNG")));
     //   fileChooser.getExtensionFilters().add(new ExtensionFilter("DOCX Document", Arrays.asList("*.docx", "*.DOCX")));
     //   fileChooser.getExtensionFilters().add(new ExtensionFilter("XLSX Document", Arrays.asList("*.xlsx", "*.XLSX")));
     //   fileChooser.getExtensionFilters().add(new ExtensionFilter("HTML Document", Arrays.asList("*.html", "*.HTML")));
        File file = fileChooser.showSaveDialog(current);
        if (fileChooser.getSelectedExtensionFilter() != null && fileChooser.getSelectedExtensionFilter().getExtensions() != null) {
            List<String> selectedExtension = fileChooser.getSelectedExtensionFilter().getExtensions();
            if (selectedExtension.contains("*.pdf")) {
                try {
                    JasperExportManager.exportReportToPdfFile(jasperPrint, file.getAbsolutePath());
                } catch (JRException e) {
                    e.printStackTrace();
                }
            } else if (selectedExtension.contains("*.png")) {
                for (int i = 0; i < jasperPrint.getPages().size(); i++) {
                    String fileNumber = "0000" + Integer.toString(i + 1);
                    fileNumber = fileNumber.substring(fileNumber.length() - 4, fileNumber.length());
                    WritableImage image = getImage(i);
                    String[] fileTokens = file.getAbsolutePath().split("/.");
                    String filename = "";

                    //add number to filename
                    if (fileTokens.length > 0) {
                        for (int i2 = 0; i2 < fileTokens.length - 1; i2++) {
                            filename = filename + fileTokens[i2] + ((i2 < fileTokens.length - 2) ? "." : "");
                        }
                        filename = filename + fileNumber + "." + fileTokens[fileTokens.length - 1];
                    } else {
                        filename = file.getAbsolutePath() + fileNumber;
                    }
                    File imageFile = new File(filename);
                    try {
                        ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", imageFile);

                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                }

            } else if (selectedExtension.contains("*.html")) {
                try {
                    JasperExportManager.exportReportToHtmlFile(jasperPrint, file.getAbsolutePath());
                } catch (JRException e) {
                    e.printStackTrace();
                }
            } else if (selectedExtension.contains("*.docx")) {
                JRPdfExporter exporter = new JRPdfExporter();

                exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(file.getAbsolutePath()));
                SimplePdfExporterConfiguration configuration = new SimplePdfExporterConfiguration();
                exporter.setConfiguration(configuration);

                try {
                    exporter.exportReport();
                } catch (JRException e) {
                    e.printStackTrace();
                }
            } else if (selectedExtension.contains("*.xlsx")) {
                JRXlsExporter exporter = new JRXlsExporter();
                exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(file.getAbsolutePath()));
                SimpleXlsReportConfiguration configuration = new SimpleXlsReportConfiguration();
                configuration.setOnePagePerSheet(true);
                configuration.setDetectCellType(true);
                configuration.setCollapseRowSpan(false);
                exporter.setConfiguration(configuration);

                try {
                    exporter.exportReport();
                } catch (JRException e) {
                    e.printStackTrace();
                }
            }
        }
        return false;

        /*            
            JasperDesign design = JRXmlLoader.load(jrxPath);
            JasperReport report = JasperCompileManager.compileReport(design);
            JasperPrint print = JasperFillManager.fillReport(report, getParametros());
            
            String exportPath = projectPath + "reports/saida/" + "reportName.pdf";
            JasperExportManager.exportReportToPdfFile(print, exportPath);
            
            
            String realPath = getServletContext().getRealPath("/");
            
            File file = new File(realPath+"/reports/saida/output/");
            file.mkdirs();
            
            JasperExportManager.exportReportToPdfFile(print, file.getAbsolutePath +"reportName.pdf");            
         */
    }

    public void pageListSelected() {

    }

}
