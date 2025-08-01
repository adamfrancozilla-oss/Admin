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

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;
import uk.chromis.pos.forms.LocalResource;

public class ReportDefinitionInfo {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty reportSection = new SimpleStringProperty();
    private SimpleStringProperty reportName = new SimpleStringProperty();
    private SimpleStringProperty reportfile = new SimpleStringProperty();
    private SimpleBooleanProperty search = new SimpleBooleanProperty();
    private SimpleBooleanProperty dates = new SimpleBooleanProperty();
    private SimpleBooleanProperty category = new SimpleBooleanProperty();
    private SimpleBooleanProperty location = new SimpleBooleanProperty();
    private SimpleBooleanProperty stocktake = new SimpleBooleanProperty();
    private SimpleStringProperty description = new SimpleStringProperty();

    public ReportDefinitionInfo(String id, String reportSection, String reportName, String reportfile, Boolean search, Boolean dates, Boolean category, Boolean location, Boolean stocktake) {
        this.id = new SimpleStringProperty(id);
        this.reportSection = new SimpleStringProperty(reportSection);
        if (LocalResource.getString(reportName).startsWith("!!")) {
            this.reportName = new SimpleStringProperty(reportName);
        } else {
            this.reportName = new SimpleStringProperty(LocalResource.getString(reportName));
        }
        this.reportfile = new SimpleStringProperty(reportfile);
        this.search = new SimpleBooleanProperty(search);
        this.dates = new SimpleBooleanProperty(dates);
        this.category = new SimpleBooleanProperty(category);
        this.location = new SimpleBooleanProperty(location);
        this.stocktake = new SimpleBooleanProperty(stocktake);
        this.description = new SimpleStringProperty(LocalResource.getString("description." + id));
    }

    public String getDescription() {
        return description.get();
    }

    public String getId() {
        return id.get();
    }

    public String getReportSection() {
        return reportSection.get();
    }

    public String getReportName() {
        return reportName.get();
    }

    public String getReportFile() {
        return reportfile.get();
    }

    public Boolean showSearch() {
        return search.get();
    }

    public Boolean showDates() {
        return dates.get();
    }

    public Boolean showCategory() {
        return category.get();
    }

    public Boolean showLocation() {
        return location.get();
    }

    public Boolean showStockPeriods() {
        return stocktake.get();
    }

    public static SerializerRead getSerializerRead() {
        return (DataRead dr) -> {
            ReportDefinitionInfo report = new ReportDefinitionInfo(
                    dr.getString(1), //id
                    dr.getString(2), //report name
                    dr.getString(3), //parent type
                    dr.getString(4), //parent type
                    dr.getBoolean(5),//search
                    dr.getBoolean(6),//dates
                    dr.getBoolean(7),//category
                    dr.getBoolean(8),//location   
                    dr.getBoolean(9)//stocktake             
            //  dr.getBoolean(9)
            );
            return report;
        };
    }

}
