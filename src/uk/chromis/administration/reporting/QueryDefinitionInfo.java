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

import javafx.beans.property.SimpleStringProperty;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;
import uk.chromis.pos.forms.LocalResource;

public class QueryDefinitionInfo {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty reportSection = new SimpleStringProperty();
    private SimpleStringProperty reportID = new SimpleStringProperty();
    private SimpleStringProperty reportTitle = new SimpleStringProperty();
    private SimpleStringProperty queryName = new SimpleStringProperty();
    private SimpleStringProperty query = new SimpleStringProperty();

    public QueryDefinitionInfo(String id, String reportSection, String reportID, String reportTitle, String queryName, String query) {
        this.id = new SimpleStringProperty(id);
        this.reportSection = new SimpleStringProperty(reportSection);
        this.reportID = new SimpleStringProperty(reportID);
        if (LocalResource.getString(reportTitle).startsWith("!!")) {
            this.reportTitle = new SimpleStringProperty(reportTitle);
        } else {
            this.reportTitle = new SimpleStringProperty(LocalResource.getString(reportTitle));
        }
        this.queryName = new SimpleStringProperty(queryName);
        this.query = new SimpleStringProperty(query);
    }

    public QueryDefinitionInfo() {

    }

    public String getId() {
        return id.get();
    }

    public SimpleStringProperty reportSectionProperty() {
        return reportSection;
    }

    public String getSectionName() {
        return reportSection.get();
    }

    public String getReportId() {
        return reportID.get();
    }

    public SimpleStringProperty reportTitleProperty() {
        return reportTitle;
    }

    public String getReportTitle() {
        return reportTitle.get();
    }

    public SimpleStringProperty queryNameProperty() {
        return queryName;
    }

    public String getQueryName() {
        return queryName.get();
    }

    public SimpleStringProperty queryProperty() {
        return query;
    }

    public String getQuery() {
        return query.get();
    }

    public static SerializerRead getSerializerRead() {
        return (DataRead dr) -> {
            QueryDefinitionInfo report = new QueryDefinitionInfo(
                    dr.getString(1), //id
                    dr.getString(2), //section name
                    dr.getString(3), //report id
                    dr.getString(4),
                    dr.getString(5), //query name  
                    dr.getString(6) //query   
            );
            return report;
        };
    }

}
