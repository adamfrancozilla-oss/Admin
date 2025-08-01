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
package uk.chromis.administration.reporting;

import java.sql.*;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.embed.swing.SwingFXUtils;
import javafx.event.Event;

import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.converter.IntegerStringConverter;
import javax.imageio.ImageIO;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.design.JRDesignQuery;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.export.JRGraphics2DExporter;
import net.sf.jasperreports.engine.export.ooxml.JRDocxExporter;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.engine.xml.JRXmlLoader;
import net.sf.jasperreports.export.SimpleDocxReportConfiguration;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleGraphics2DExporterOutput;
import net.sf.jasperreports.export.SimpleGraphics2DReportConfiguration;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;
import net.sf.jasperreports.view.JasperViewer;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.validator.GenericValidator;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import uk.chromis.administration.DatabaseLogic;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.administration.main.Start;
import uk.chromis.custom.controls.ExtendedComboBox;
import uk.chromis.administration.KeyedData;
import uk.chromis.basic.BasicException;
import uk.chromis.custom.timespinner.TimeSpinner;
import uk.chromis.data.loader.ConnectionFactory;
import uk.chromis.globals.IconFactory;
import uk.chromis.globals.SystemProperty;
import uk.chromis.jasperviewer.JRViewerFxMode;
import uk.chromis.pos.forms.LocalResource;
import uk.chromis.pos.scripting.ScriptEngine;
import uk.chromis.pos.scripting.ScriptException;
import uk.chromis.pos.scripting.ScriptFactory;

public class ReportController implements Initializable {

    public AnchorPane apAnchor;
    public AnchorPane apAnchor1;
    public Pane datePane;
    public Pane mainPane;
    public Pane productPane;
    public Pane locationPane;
    public Pane buttonPane;
    public Pane stockTakePane;
    public Pane notAvailable;
    public Pane reportButtonPane;

    public HBox hPanel;

    public ScrollPane scrollPane;

    public Label lblLocation;
    public Label lblSearch;
    public Label lblCustomSearch;
    public Label lblCategory;
    public Label lblReportID;
    public Label lblFile;
    public Label lblReport;
    public Label lblReportFor;

    public DatePicker dateFrom;
    public DatePicker dateTo;
    public TimeSpinner timeFrom;
    public TimeSpinner timeTo;

    public TextField txtSearch;

    public Button btnPrint;
    public Button btnSave;
    public Button btnExit;
    public Button btnCreateReport;
    public Button btnMonth;
    public Button btnYear;

    public ExtendedComboBox cmbReport;
    public ExtendedComboBox cmbLocations;
    public ExtendedComboBox cmbCategories;
    public ExtendedComboBox cmbCustomSearch;
    public ExtendedComboBox cmbStockTakePeriod;
    public ComboBox cmbSubReport;

    private final ReportDataLogic reportDataLogic = new ReportDataLogic();
    private ObservableList<ReportDefinitionInfo> reportsData = FXCollections.observableArrayList();

    public Label footerLabel;
    public ImageView imageView;
    public Spinner pageSpinner;

    public Slider zoomLevel;

    private JRViewerFxMode printMode;
    private ChangeListener<Number> zoomListener;
    private JasperPrint jasperPrint;
    private JasperViewer jasperViewer;
    private JasperReport jr;
    private HashMap params;
    private final ResourceBundle bundle = LocalResource.getResource("report_labels");
    private final ResourceBundle companyBundle = LocalResource.getResource("company");
    private InputStream receiptReportStream;
    private JasperDesign jd;
    private JRDesignQuery query;
    private ScriptEngine eng;
    private BufferedImage image;
    private WritableImage fxImage;
    private String searchString;

    private Double zoomFactor;
    private double imageHeight;
    private double imageWidth;
    private List<Integer> pages;

    private ReportDefinitionInfo selectedReport;
    private Font tooltipFont;

    private int result;
    Dialogs dialog = new Dialogs();

    private String m_sSentBeginPart;
    private String m_sSentEndPart;

    private ReportBean bean = null;
    private StringBuilder filter = new StringBuilder();
    private String andStr = "";
    private String orStr = "";
    private File file;

    private Task createReport;
    private Stage spinnerStage = new Stage();
    //   public DateTimePicker newpicker;

    private HashSet<String> reports;

    public void setReports() {
        cmbSubReport.getItems().clear();
        reports = reportDataLogic.refreshReports(Start.getRole());
        if (reports.size() != 0) {
            cmbSubReport.getItems().addAll(new ArrayList<>(reportDataLogic.getSubReports(reports)));
            cmbSubReport.setVisibleRowCount(10);
            cmbSubReport.setVisible(true);
            cmbReport.setVisible(true);
            lblReport.setVisible(true);
            lblReportFor.setVisible(true);
            notAvailable.setVisible(false);
        } else {
            cmbSubReport.setVisible(false);
            cmbReport.setVisible(false);
            lblReport.setVisible(false);
            lblReportFor.setVisible(false);
            notAvailable.setLayoutX((Start.BASESTAGE.getWidth() - 300) / 2);
            notAvailable.setLayoutY(25);
            notAvailable.setVisible(true);
        }
        LocalDate dateNow = LocalDate.now();
        dateFrom.setValue(LocalDate.of(dateNow.getYear(), dateNow.getMonth(), dateNow.getDayOfMonth()));
        dateTo.setValue(LocalDate.of(dateNow.getYear(), dateNow.getMonth(), dateNow.getDayOfMonth()));
        timeFrom.setTime(LocalTime.parse("00:00"));
        timeTo.setTime(LocalTime.parse("23:59"));
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        apAnchor.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
//        apAnchor.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(25));

//        apAnchor1.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
//        
//        scrollPane.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());
//        scrollPane.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(400));
        apAnchor1.prefHeightProperty().bind(Start.INTERNALANCHOR.heightProperty().subtract(190));
        apAnchor1.prefWidthProperty().bind(Start.INTERNALANCHOR.widthProperty());

        scrollPane.prefHeightProperty().bind(apAnchor1.heightProperty().subtract(90));

        reportButtonPane.layoutXProperty().bind(apAnchor1.widthProperty().subtract(200));
        footerLabel.layoutXProperty().bind(apAnchor1.widthProperty().subtract(200).divide(2));

        lblReportID.setText("");
        lblFile.setText("");

        notAvailable.setVisible(false);
        reports = reportDataLogic.refreshReports(Start.getRole());

        datePane.setVisible(false);
        productPane.setVisible(false);
        lblLocation.setVisible(false);
        cmbLocations.setVisible(false);
        lblCategory.setVisible(false);
        cmbCategories.setVisible(false);
        btnCreateReport.setVisible(false);
        stockTakePane.setVisible(false);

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

        btnExit.setGraphic(IconFactory.getIconImage("picture32.png"));
        btnExit.setStyle("-fx-background-color: transparent; -fx-background-radius: 3px; -fx-text-fill: transparent; -fx-padding: 0px;");
        btnExit.setTooltip(new Tooltip(LocalResource.getString("tooltip.exitOrder")));
        btnExit.getTooltip().setFont(tooltipFont);

        btnPrint.setDisable(true);
        btnSave.setDisable(true);
        btnExit.setVisible(false);

        cmbStockTakePeriod.setItemList(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select sequenceid, concat('Accounting period : ', date(startdate),' - ', date(enddate)) from accountperiod where enddate is not null order by sequenceid")));
        cmbStockTakePeriod.getSelectionModel().selectFirst();

        cmbSubReport.getItems().clear();
        if (reports.size() != 0) {
            cmbSubReport.getItems().addAll(new ArrayList<>(reportDataLogic.getSubReports(reports)));
            cmbSubReport.setVisibleRowCount(10);
        }
        ObservableList<KeyedData> comboList = FXCollections.observableArrayList();

        cmbSubReport.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            if (nw != null) {
                reportsData = reportDataLogic.getAllReports(nw.toString(), reports);

                Comparator<ReportDefinitionInfo> comparator = Comparator.comparing(ReportDefinitionInfo::getReportName);
                FXCollections.sort(reportsData, comparator);

                comboList.clear();
                reportsData.forEach(t -> {
                    comboList.add(new KeyedData(t.getId(), t.getReportName()));
                });
                cmbReport.setItemList(comboList);
                cmbReport.getSelectionModel().selectFirst();
            }
        });

        cmbCustomSearch.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            txtSearch.setText("");
        });

        cmbReport.getSelectionModel().selectedItemProperty().addListener((o, ol, nw) -> {
            jasperPrint = null;
            jasperViewer = null;
            imageView.setImage(null);
            btnPrint.setDisable(true);
            btnSave.setDisable(true);
            if (nw != null) {
                selectedReport = reportDataLogic.getReport(((KeyedData) nw).getId());

                lblLocation.setVisible(selectedReport.showLocation());
                cmbLocations.setVisible(selectedReport.showLocation());

                LocalDate dateNow = LocalDate.now();

                if (selectedReport.showDates()) {
                    dateFrom.setShowWeekNumbers(false);
                    dateTo.setShowWeekNumbers(false);
                    setToday();

                }

                datePane.setVisible(selectedReport.showDates());

                if (selectedReport.showDates()) {
                    productPane.setLayoutX(645);
                } else {
                    productPane.setLayoutX(330);
                }

                if (selectedReport.showLocation()) {
                    lblCategory.setLayoutY(96);
                    cmbCategories.setLayoutY(96);
                } else {
                    lblCategory.setLayoutY(65);
                    cmbCategories.setLayoutY(65);
                }

                if (selectedReport.showStockPeriods()) {
                    stockTakePane.setLayoutX(320);
                    stockTakePane.setLayoutY(2);

                }

                stockTakePane.setVisible(selectedReport.showStockPeriods());

                lblCategory.setVisible(selectedReport.showCategory());
                cmbCategories.setVisible(selectedReport.showCategory());

                lblSearch.setVisible(selectedReport.showSearch());
                txtSearch.setVisible(selectedReport.showSearch());
                lblCustomSearch.setVisible(selectedReport.showSearch());
                cmbCustomSearch.setVisible(selectedReport.showSearch());
                txtSearch.setText("");
                cmbLocations.getSelectionModel().selectFirst();
                cmbCategories.getSelectionModel().selectFirst();

                productPane.setVisible(selectedReport.showSearch() || selectedReport.showCategory());

                lblReportID.setVisible(false);
                lblReportID.setText(selectedReport.getId());
//                lblFile.setText(selectedReport.getReportFile());
                cmbCustomSearch.getSelectionModel().clearSelection();

                cmbCustomSearch.setItemListWithNull(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, query_name from custom_report_search where report_id = ? order by query_name", selectedReport.getId())));

                btnCreateReport.setVisible(true);
            } else {
                txtSearch.setText("");
                datePane.setVisible(false);
                productPane.setVisible(false);
                lblLocation.setVisible(false);
                cmbLocations.setVisible(false);
                btnCreateReport.setVisible(false);
            }
        });

        dateFrom.focusedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (!newValue) {
                if (!GenericValidator.isDate(dateFrom.getEditor().getCharacters().toString(), null)) {
                    dialog.showDialog(300, 150, Dialogs.ERROR, LocalResource.getString("dialog.inValidDate"),
                            (Stage) apAnchor.getScene().getWindow(), true);
                    dateFrom.getEditor().setText(dateFrom.getConverter().toString(dateFrom.getValue()));
                    return;
                }
            };
        });

        dateTo.focusedProperty().addListener((ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue) -> {
            if (!newValue) {
                if (!GenericValidator.isDate(dateTo.getEditor().getCharacters().toString(), null)) {
                    dialog.showDialog(300, 150, Dialogs.ERROR, LocalResource.getString("dialog.inValidDate"),
                            (Stage) apAnchor.getScene().getWindow(), true);
                    dateTo.getEditor().setText(dateTo.getConverter().toString(dateTo.getValue()));
                    return;
                }
            };
        });

        dateFrom.valueProperty().addListener(new ChangeListener<LocalDate>() {
            @Override
            public void changed(ObservableValue<? extends LocalDate> observable, LocalDate oldDate, LocalDate newDate) {
                //check if date is before system show warning
                // check if date is after end date show warning
                if (dateFrom.getEditor().isFocused()) {
                    result = checkDateRelationship(dateFrom.getValue(), dateTo.getValue());
                    if (result > 0) {
                        dialog.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.startDateInvalid"), (Stage) apAnchor.getScene().getWindow(), true);
                        result = checkDateRelationship(dateFrom.getValue(), dateTo.getValue());
                    }

                }
            }
        });

        dateTo.valueProperty().addListener(new ChangeListener<LocalDate>() {
            @Override
            public void changed(ObservableValue<? extends LocalDate> observable, LocalDate oldDate, LocalDate newDate) {
                //check if date is before system show warning
                // check if date is after end date show warning
                if (dateTo.getEditor().isFocused()) {
                    result = checkDateRelationship(dateFrom.getValue(), dateTo.getValue());
                    if (result > 0) {
                        dialog.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.endDateInvalid"), (Stage) apAnchor.getScene().getWindow(), true);
                        result = checkDateRelationship(dateFrom.getValue(), dateTo.getValue());
                    }
                }
            }
        });

        cmbLocations.setItemListWithAll(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from locations order by name")));
        cmbLocations.getSelectionModel().selectFirst();
        cmbCategories.setItemListWithAll(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from categories order by name")));
        cmbCategories.getSelectionModel().selectFirst();

        Pane spinnerPane = new Pane();
        spinnerPane.setPrefWidth(75);
        spinnerPane.setPrefHeight(75);
        spinnerPane.setMaxWidth(75);
        spinnerPane.setMaxHeight(75);
        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setProgress(ProgressIndicator.INDETERMINATE_PROGRESS);
        progressIndicator.setPrefWidth(75);
        progressIndicator.setPrefHeight(75);
        progressIndicator.setMaxWidth(75);
        progressIndicator.setMaxHeight(75);
        spinnerPane.getChildren().add(progressIndicator);
        Scene scene = new Scene(spinnerPane);
        spinnerStage.setScene(scene);
        spinnerStage.initStyle(StageStyle.UNDECORATED);
        spinnerStage.setResizable(false);

    }

    private void getResportsSections() {

    }

    private int checkDateRelationship(LocalDate start, LocalDate end) {
        // - start before end
        // + start after end
        // 0 same day
        Period period = Period.between(end, start);
        return period.getDays();
    }

    public void resetReport() {
        selectedReport = null;
        cmbSubReport.getSelectionModel().clearSelection();
        cmbReport.getSelectionModel().clearSelection();
        cmbLocations.setItemListWithAll(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from locations order by name")));
        cmbCategories.setItemListWithAll(new ArrayList<>(DatabaseLogic.getInstance().getKeyedData("select id, name from categories order by name")));
        cmbLocations.getSelectionModel().selectFirst();
        cmbCategories.getSelectionModel().selectFirst();
        jasperPrint = null;
        jasperViewer = null;
        imageView.setImage(null);
    }

    private void QBFBuilder(String sSentence) {
        int iPos = sSentence.indexOf("?(QBF_FILTER)");
        if (iPos < 0) {
            m_sSentBeginPart = sSentence;
            m_sSentEndPart = "";
        } else {
            m_sSentBeginPart = sSentence.substring(0, iPos);
            m_sSentEndPart = sSentence.substring(iPos + 13);
        }
    }

    private String buildSearchString() {
        filter = new StringBuilder("");
        andStr = "";

        if (!bean.getSiteGuid().endsWith("")) {
            filter.append(bean.getSiteGuid());
            filter.append(" = '");
            filter.append(DatabaseLogic.getInstance().getSiteGUID());
            filter.append("' ");
            andStr = "and ";
        }

        if (selectedReport.showCategory() && !cmbCategories.getSelectedKey().equals("**all**")) {
            filter.append(andStr);
            filter.append(bean.getCategory());
            filter.append(" = '");
            filter.append(cmbCategories.getSelectedKey());
            filter.append("' ");
            andStr = "and ";
        }

        if (selectedReport.showLocation() && !cmbLocations.getSelectedKey().equals("**all**")) {
            filter.append(andStr);
            filter.append(bean.getLocation());
            filter.append(" = '");
            filter.append(cmbLocations.getSelectedKey());
            filter.append("' ");
            andStr = "and ";
        }

        if (selectedReport.showDates() && bean.getDateParamaters().size() != 0) {
            filter.append(andStr);
            filter.append("(");
            filter.append(bean.getDateParamaters().get(0));
            filter.append(" >= {ts '");
            filter.append(dateFrom.getValue());
            filter.append(" ");
            filter.append(String.format("%02d", timeFrom.getValue().getHour()));
            filter.append(":");
            filter.append(String.format("%02d", timeFrom.getValue().getMinute()));
            filter.append(":00.000'} and ");
            filter.append(bean.getDateParamaters().get(1));
            filter.append(" < {ts '");
            filter.append(dateTo.getValue());
            filter.append(" ");
            filter.append(String.format("%02d", timeTo.getValue().getHour()));
            filter.append(":");
            filter.append(String.format("%02d", timeTo.getValue().getMinute()));
            filter.append(":00.000'}) ");
            andStr = "and ";
        }

        if (selectedReport.showSearch() && cmbCustomSearch.getSelectedKey() != null) {
            filter.append(andStr);
            filter.append(reportDataLogic.getCustomQueryString(cmbCustomSearch.getSelectedKey()));
        } else if (selectedReport.showSearch() && txtSearch.getText().startsWith("!")) {
            filter.append(andStr);
            filter.append(txtSearch.getText().substring(1));
        } else if (selectedReport.showSearch() && txtSearch.getText().trim().length() != 0 && bean.getSearchFields().size() != 0) {
            orStr = "";
            filter.append(andStr);
            filter.append("(");
            bean.getSearchFields().forEach(p -> {
                filter.append(orStr);
                filter.append(p);
                filter.append(" like '");
                filter.append(txtSearch.getText());
                filter.append("'");
                orStr = " || ";
            });
            filter.append(") ");
        }

        if (bean.isStockTakeReport()) {
            filter.append(andStr);
            filter.append("accountperiodid");
            filter.append(" = ");
            filter.append(cmbStockTakePeriod.getSelectedKey());
            andStr = "and ";
        }

        if (filter.length() == 0) {
            filter.append(" (1=1) ");
        }

        return filter.toString();
    }

    public void setToday() {
        LocalDate dateNow = LocalDate.now();
        if (selectedReport.showDates()) {
            dateFrom.setValue(LocalDate.of(dateNow.getYear(), dateNow.getMonth(), dateNow.getDayOfMonth()));
            dateTo.setValue(LocalDate.of(dateNow.getYear(), dateNow.getMonth(), dateNow.getDayOfMonth()));
            timeFrom.setTime(LocalTime.parse("00:00"));
            timeTo.setTime(LocalTime.parse("23:59"));
        }
    }

    public void setMonth() {
        LocalDate dateNow = LocalDate.now();
        if (selectedReport.showDates()) {
            dateFrom.setValue(LocalDate.of(dateNow.getYear(), dateNow.getMonth(), 1));
            Calendar c = Calendar.getInstance();
            dateTo.setValue(LocalDate.of(dateNow.getYear(), dateNow.getMonth(), c.getActualMaximum(Calendar.DAY_OF_MONTH)));
            timeFrom.setTime(LocalTime.parse("00:00"));
            timeTo.setTime(LocalTime.parse("23:59"));
        }
    }

    public void setYear() {
        LocalDate dateNow = LocalDate.now();
        if (selectedReport.showDates()) {
            dateFrom.setValue(LocalDate.of(dateNow.getYear(), 1, 1));
            dateTo.setValue(LocalDate.of(dateNow.getYear(), 12, 31));
            timeFrom.setTime(LocalTime.parse("00:00"));
            timeTo.setTime(LocalTime.parse("23:59"));
        }
    }

    public void progressReport() {

        if (lblReportID.getText().equalsIgnoreCase("report052")) {
            createWaiterSalesTable();
        }

//        buildReport();
        Stage current = (Stage) apAnchor.getScene().getWindow();
        double centreX = current.getX() + (current.getWidth() / 2) - 37;
        double centreY = current.getY() + (current.getHeight() / 2) - 37;
        spinnerStage.setX(centreX);
        spinnerStage.setY(centreY);
        if (spinnerStage.getOwner() != null) {
            spinnerStage.initOwner(current);
            spinnerStage.initModality(Modality.APPLICATION_MODAL);
        }
        spinnerStage.show();
        createReport = createWorker();
        new Thread(createReport).start();
        createReport.setOnCancelled((Event e) -> {
            spinnerStage.close();
            //    System.out.println("cancelled");
        });
        createReport.setOnFailed((Event e) -> {
            System.out.println(e);
            spinnerStage.close();
            Dialogs.showDialog(Dialogs.ERROR, LocalResource.getString("dialog.jrxmlFailed"),
                    (Stage) apAnchor.getScene().getWindow(), "", true);
        });
        createReport.setOnSucceeded((Event e) -> {
            //    System.out.println("Success");
            spinnerStage.close();
        });
    }

    private Task createWorker() {
        return new Task() {
            @Override
            protected Object call() throws Exception {
                buildReport();
                return null;
            }
        };
    }

    private void buildReport() {
        if (bundle == null) {
            return;
        }

        String currentPath = System.getProperty("user.dir");
        params = new HashMap();
        params.put("REPORT_RESOURCE_BUNDLE", bundle);
        params.put("REPORT_COMPANY_BUNDLE", companyBundle);
        params.put("DATEFORMAT", SystemProperty.DATE);
        params.put("TIMEFORMAT", SystemProperty.TIME);
        params.put("DATETIMEFORMAT", SystemProperty.DATETIME);
        params.put("REPORT_LOCALE", new Locale(SystemProperty.USERLANGUAGE, SystemProperty.USERCOUNTRY));
        params.put("NEGATIVERED", SystemProperty.REPORTNEGATIVE == 1 || SystemProperty.REPORTNEGATIVE == 3);

        //   params.put("REPORT_LOCALE", new Locale("en","GB"));
        try {
            eng = ScriptFactory.getScriptEngine(ScriptFactory.BEANSHELL);
            File bsFile = new File(currentPath + selectedReport.getReportFile() + ".bs");
            bean = (ReportBean) eng.eval(Files.readString(bsFile.toPath(), StandardCharsets.US_ASCII));
            QBFBuilder(bean.getQuery());
            //check for 2nd occurance of ?(QBF_FILTER) required by some reports
            if (StringUtils.countMatches(bean.getQuery(), "?(QBF_FILTER)") > 1) {
                QBFBuilder(m_sSentBeginPart + buildSearchString() + m_sSentEndPart);
            }

        } catch (ScriptException | IOException ex) {
            Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.reportError"),
                            (Stage) apAnchor.getScene().getWindow(), "", true);
                    Logger.getLogger(ReportController.class.getName()).log(Level.SEVERE, null, ex);
                }
            });
            return;
        }

        if (bean.addLogo()) {
            params.put("LOGO", IconFactory.getBufferedImage("company.png"));
        }

        if (bean.addNoImage()) {
            params.put("NOIMAGE", IconFactory.getBufferedImage("no-picture.png"));
        }

        try {
            File jrxmlFile = new File(currentPath + selectedReport.getReportFile() + ".jrxml");
            receiptReportStream = new FileInputStream(jrxmlFile);
            jd = JRXmlLoader.load(receiptReportStream);
            query = new JRDesignQuery();
            query.setText(m_sSentBeginPart + buildSearchString() + m_sSentEndPart);
            System.out.println(query.getText());

            if (selectedReport.showDates()) {
                params.put("FROMDATE", Date.from(dateFrom.getValue().atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()));
                params.put("TODATE", Date.from(dateTo.getValue().atStartOfDay().atZone(ZoneId.systemDefault()).toInstant()));
            }

            if (bean.isStockTakeReport()) {
                params.put("FROMDATE", (Date) DatabaseLogic.getInstance().getResult("select startdate from accountperiod where sequenceid = '" + cmbStockTakePeriod.getSelectedKey() + "'"));
                params.put("TODATE", (Date) DatabaseLogic.getInstance().getResult("select enddate from accountperiod where sequenceid = '" + cmbStockTakePeriod.getSelectedKey() + "'"));
            }

            if (!bean.getDateFormat().isBlank()) {
                params.put("DATEFORMAT", bean.getDateFormat());
            }

            jd.setQuery(query);
            jr = JasperCompileManager.compileReport(jd);
            jasperPrint = JasperFillManager.fillReport(jr, params, ConnectionFactory.getInstance().getConnection());
            if (jasperPrint.getPages().isEmpty()) {
                Platform.runLater(new Runnable() {
                    @Override
                    public void run() {
                        Dialogs.showDialog(Dialogs.INFORMATION, LocalResource.getString("dialog.nopages"),
                                (Stage) apAnchor.getScene().getWindow(), "", true);
                    }
                });
                return;
            }
            jasperViewer = new JasperViewer(jasperPrint, false);

            Platform.runLater(new Runnable() {
                @Override
                public void run() {
                    if (jasperPrint.getPages().size() > 0) {
                        btnPrint.setDisable(false);
                        btnSave.setDisable(false);
                        if (printMode == null || printMode == JRViewerFxMode.REPORT_VIEW) {
                            if (jasperPrint.getOrientationValue().toString().equals("LANDSCAPE")) {
                                zoomFactor = 0.73d;
                                zoomLevel.setValue(73d);
                            } else {
                                zoomFactor = 1.0d;
                                zoomLevel.setValue(100d);
                            }
                            imageView.setX(0);
                            imageView.setY(0);
                            imageHeight = jasperPrint.getPageHeight() * 1.9;
                            imageWidth = jasperPrint.getPageWidth() * 1.9;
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
                            //        if (jasperPrint.getPages().size() > 0) {
                            viewPage(0);
                            pages = new ArrayList<Integer>();
                            for (int i = 0; i < jasperPrint.getPages().size(); i++) {
                                pages.add(i + 1);
                            }
                            int totalPages = (int) FXCollections.observableArrayList(pages).size();

                            SpinnerValueFactory.IntegerSpinnerValueFactory pageFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, totalPages, 1);

                            // Use a NumberStringConverter to convert between String and Integer
                            pageFactory.setConverter(new IntegerStringConverter());

                            TextFormatter<Integer> textFormatter = new TextFormatter<>(change -> {
                                if (change.getControlNewText().matches("\\d*")) {
                                    return change;
                                }
                                return null;
                            });

                            pageSpinner.setValueFactory(pageFactory);
                            pageSpinner.getEditor().setTextFormatter(textFormatter);

                            pageFactory.valueProperty().addListener((obs, oldValue, newValue)
                                    -> {
                                viewPage((int) pageSpinner.getValueFactory().getValue() - 1);
                                footerLabel.setText(MessageFormat.format(LocalResource.getString("lbl.pageNumber"), (int) pageSpinner.getValueFactory().getValue(), totalPages));
                            }
                            );
                            footerLabel.setText(MessageFormat.format(LocalResource.getString("lbl.pageNumber"), 1, totalPages));
                        }
                    } else if (printMode == JRViewerFxMode.REPORT_PRINT) {
                        print();
                    } else {
                        jasperPrint = null;
                        jasperViewer = null;
                        imageView.setImage(null);
                        btnPrint.setDisable(true);
                        btnSave.setDisable(true);
                    }
                }
            });
        } catch (JRException e) {
            System.out.println(e);
        } catch (FileNotFoundException ex) {
            Logger.getLogger(ReportController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void viewPage(int pageNumber) {
        imageView.setFitHeight(imageHeight * zoomFactor);
        imageView.setFitWidth(imageWidth * zoomFactor);
        imageView.setImage(getImage(pageNumber));
    }

    private WritableImage getImage(int pageNumber) {
        image = null;
        try {
            image = (BufferedImage) JasperPrintManager.printPageToImage(jasperPrint, pageNumber, 2);
        } catch (JRException e) {
            e.printStackTrace();
        }
        fxImage = new WritableImage(jasperPrint.getPageWidth(), jasperPrint.getPageHeight());
        return SwingFXUtils.toFXImage(image, fxImage);
    }

    public void exit() {
        try {
            int height = 0;
            int width = 0;
            if (jasperPrint.getOrientationValue().toString().equals("LANDSCAPE")) {
                height = 595;
                width = 842;
            } else {
                height = 839;
                width = 591;
            }
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            JRGraphics2DExporter exporter = new JRGraphics2DExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            SimpleGraphics2DExporterOutput output = new SimpleGraphics2DExporterOutput();
            output.setGraphics2D((Graphics2D) image.getGraphics());
            exporter.setExporterOutput(output);
            SimpleGraphics2DReportConfiguration configuration = new SimpleGraphics2DReportConfiguration();
            configuration.setPageIndex(0);
            configuration.setZoomRatio(1.0f);
            exporter.setConfiguration(configuration);
            exporter.exportReport();
            ImageIO.write(image, "PNG", new File(selectedReport.getId() + ".png"));
        } catch (JRException | IOException ex) {
            Logger.getLogger(ReportController.class.getName()).log(Level.SEVERE, null, ex);
        }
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
        fileChooser.setInitialFileName(LocalResource.getString("title." + jasperPrint.getName()));
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", Arrays.asList("*.csv", "*.CSV")));
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Excel Document", Arrays.asList("*.xlsx", "*.XLSX")));
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("HTML Document", Arrays.asList("*.html", "*.HTML")));
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Document", Arrays.asList("*.pdf", "*.PDF")));
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG Image File", Arrays.asList("*.png", "*.PNG")));
        file = fileChooser.showSaveDialog(current);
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

                    String filename = file.getAbsolutePath();
                    if (jasperPrint.getPages().size() > 1) {
                        filename = file.getAbsolutePath().replace(".png", "") + fileNumber + ".png";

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
                JRDocxExporter exporter = new JRDocxExporter();
                exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(file.getAbsolutePath()));
                SimpleDocxReportConfiguration config = new SimpleDocxReportConfiguration();
                exporter.setConfiguration(config);

                try {
                    exporter.exportReport();
                } catch (JRException e) {
                }
            } else if (selectedExtension.contains("*.xlsx")) {
                // Set up the Excel exporter
                JRXlsxExporter exporter = new JRXlsxExporter();
                exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
                exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(file.getAbsolutePath()));

                // Set up the exporter configuration
                SimpleXlsxReportConfiguration configuration = new SimpleXlsxReportConfiguration();
                configuration.setSheetNames(new String[]{"Sheet1"});
                exporter.setConfiguration(configuration);

                try {
                    // Export the report to Excel format
                    exporter.exportReport();
                } catch (JRException ex) {
                    Logger.getLogger(ReportController.class.getName()).log(Level.SEVERE, null, ex);
                }

                //       export(query.getText(), file.getAbsolutePath());
            } else if (selectedExtension.contains("*.csv")) {
                try {
                    Statement stmt = ConnectionFactory.getInstance().getConnection().createStatement();
                    ResultSet rs = stmt.executeQuery(query.getText());
                    PrintWriter pw = new PrintWriter(new File(file.getAbsolutePath()));

                    // Write headers to CSV file
                    ResultSetMetaData meta = rs.getMetaData();
                    int colCount = meta.getColumnCount();
                    for (int k = 1; k <= colCount; k++) {
                        pw.print(meta.getColumnName(k));
                        if (k != colCount) {
                            pw.print(",");
                        }
                    }
                    pw.println();

                    // Write data to CSV file
                    while (rs.next()) {
                        for (int i = 1; i <= colCount; i++) {
                            pw.print(rs.getString(i));
                            if (i != colCount) {
                                pw.print(",");
                            }
                        }
                        pw.println();
                    }
                    pw.close();
                } catch (FileNotFoundException | SQLException ex) {
                    Logger.getLogger(ReportController.class.getName()).log(Level.SEVERE, null, ex);
                }
            }
        }
        return false;
    }

    public void export(String sql, String excelFilePath) {
//        try {
//            Statement statement = ConnectionFactory.getInstance().getConnection().createStatement();
//            ResultSet result = statement.executeQuery(sql);
//
//            XSSFWorkbook workbook = new XSSFWorkbook();
//            XSSFSheet sheet = workbook.createSheet("Results");
//
//            writeHeaderLine(result, sheet);
//            writeDataLines(result, workbook, sheet);
//
//            FileOutputStream outputStream = new FileOutputStream(excelFilePath);
//            workbook.write(outputStream);
//            workbook.close();
//
//            statement.close();
//
//        } catch (SQLException e) {
//            System.out.println("Datababse error:");
//        } catch (IOException e) {
//            System.out.println("File IO error:");
//        }
    }

    private void writeHeaderLine(ResultSet result, XSSFSheet sheet) throws SQLException {
        // write header line containing column names
        ResultSetMetaData metaData = result.getMetaData();
        int numberOfColumns = metaData.getColumnCount();

        Row headerRow = sheet.createRow(0);

        // exclude the first column which is the ID field
        for (int i = 2; i <= numberOfColumns; i++) {
            String columnName = metaData.getColumnName(i);
            Cell headerCell = headerRow.createCell(i - 2);
            headerCell.setCellValue(columnName);
        }
    }

    private void writeDataLines(ResultSet result, XSSFWorkbook workbook, XSSFSheet sheet)
            throws SQLException {
        ResultSetMetaData metaData = result.getMetaData();
        int numberOfColumns = metaData.getColumnCount();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(SystemProperty.DATE);

        int rowCount = 1;

        while (result.next()) {
            Row row = sheet.createRow(rowCount++);

            for (int i = 2; i <= numberOfColumns; i++) {
                Object valueObject = result.getObject(i);

                Cell cell = row.createCell(i - 2);

                if (valueObject instanceof Boolean) {
                    cell.setCellValue((Boolean) valueObject);
                } else if (valueObject instanceof Double) {
                    cell.setCellValue((double) valueObject);
                } else if (valueObject instanceof Float) {
                    cell.setCellValue((float) valueObject);
                } else if (valueObject instanceof Date) {
                    cell.setCellValue((Date) valueObject);
                    formatDateCell(workbook, cell);
                } else if (valueObject instanceof Integer) {
                    cell.setCellValue((Integer) valueObject);
                } else if (valueObject instanceof BigDecimal) {
                    cell.setCellValue((Double) ((BigDecimal) valueObject).doubleValue());
                } else if (valueObject instanceof LocalDateTime) {
                    cell.setCellValue(((LocalDateTime) valueObject).format(formatter));
                } else {
                    cell.setCellValue((String) valueObject);
                }
            }
        }
    }

    private void formatDateCell(XSSFWorkbook workbook, Cell cell) {
        CellStyle cellStyle = workbook.createCellStyle();
        CreationHelper creationHelper = workbook.getCreationHelper();
        cellStyle.setDataFormat(creationHelper.createDataFormat().getFormat("yyyy-MM-dd HH:mm:ss"));
        cell.setCellStyle(cellStyle);
    }

    private void createWaiterSalesTable() {
        List<WaiterReportInfo> waiterSales = reportDataLogic.getWaiterSales(java.sql.Date.valueOf(dateFrom.getValue().minusDays(1)), java.sql.Date.valueOf(dateTo.getValue().plusDays(1)));
        //clean table
        reportDataLogic.truncateTable("waiterreport");

        for (WaiterReportInfo w : waiterSales) {
            try {
                reportDataLogic.waiterReportInsert().exec(new Object[]{w.getId(), w.getTicketid(), w.getTransactionDate(),
                    w.getWaiter(), w.getProduct(), w.getUnits(), w.getSoldInc(), w.getSoldExcl(), w.getKitchenSent()});
            } catch (BasicException ex) {
                Logger.getLogger(ReportController.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
    }

}
