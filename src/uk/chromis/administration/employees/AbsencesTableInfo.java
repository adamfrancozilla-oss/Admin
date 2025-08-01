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
package uk.chromis.administration.employees;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.Period;
import java.time.ZoneId;
import java.util.Date;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.CheckBox;
import javafx.scene.image.ImageView;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;
import uk.chromis.globals.IconFactory;
import uk.chromis.globals.SystemProperty;

public class AbsencesTableInfo {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty employee = new SimpleStringProperty();
    private SimpleStringProperty employeeID = new SimpleStringProperty();
    private SimpleStringProperty absenceReasons = new SimpleStringProperty();
    private SimpleStringProperty absenceReasonsId = new SimpleStringProperty();
    private SimpleStringProperty startdate = new SimpleStringProperty();
    private SimpleStringProperty enddate = new SimpleStringProperty();
    private SimpleStringProperty notes = new SimpleStringProperty();
    private SimpleStringProperty siteGuid = new SimpleStringProperty();

    private Boolean paid;
    private ImageView paidImage;
    private Date start;
    private Date end;

    private final DateFormat df = new SimpleDateFormat(SystemProperty.DATE);
    private final ZoneId defaultZoneId = ZoneId.systemDefault();

    public AbsencesTableInfo() {

    }

    public AbsencesTableInfo(String id, String employee, String employeeID, String absenceReasons, String absenceReasonsId,
            Date startDate, Date endDate, Boolean paid, String notes, String siteGuid) {
        this.id = new SimpleStringProperty(id);
        this.employee = new SimpleStringProperty(employee);
        this.employeeID = new SimpleStringProperty(employeeID);
        this.absenceReasons = new SimpleStringProperty(absenceReasons);
        this.absenceReasonsId = new SimpleStringProperty(absenceReasonsId);
        this.startdate = new SimpleStringProperty((startDate == null) ? "" : df.format(startDate));
        this.enddate = new SimpleStringProperty((endDate == null) ? "" : df.format(endDate));
        this.notes = new SimpleStringProperty(notes);
        this.siteGuid = new SimpleStringProperty(siteGuid);
        this.paid = paid;
        this.paidImage = (paid) ? IconFactory.getIconImage("tick.png") : null;

        this.start = startDate;
        this.end = endDate;

    }

    public ImageView getPaidImage() {
        return paidImage;
    }

    public SimpleIntegerProperty leaveDaysProperty() {
        Period period = Period.between(end.toInstant().atZone(defaultZoneId).toLocalDate(), start.toInstant().atZone(defaultZoneId).toLocalDate());
        return new SimpleIntegerProperty((period.getDays() < 0) ? (period.getDays() * -1) + 1 : period.getDays() + 1);
    }

    public Date getDateStart() {
        return start;
    }

    public Date getDateEnd() {
        return end;
    }

    public String getId() {
        return id.get();
    }

    public SimpleStringProperty idProperty() {
        return id;
    }

    public Boolean isPaid() {
        return paid;
    }

    public String getEmployee() {
        return employee.get();
    }

    public SimpleStringProperty employeeProperty() {
        return employee;
    }

    public void setEmployee(String employee) {
        this.employee.set(employee);
    }

    public String getEmployeeID() {
        return employeeID.get();
    }

    public SimpleStringProperty employeeIDProperty() {
        return employeeID;
    }

    public void setEmployeeID(String employeeID) {
        this.employeeID.set(employeeID);
    }

    public String getAbsenceReasons() {
        return absenceReasons.get();
    }

    public SimpleStringProperty absenceReasonsProperty() {
        return absenceReasons;
    }

    public void setAbsenceReasons(String absenceReasons) {
        this.absenceReasons.set(absenceReasons);
    }

    public String getAbsenceReasonsId() {
        return absenceReasonsId.get();
    }

    public SimpleStringProperty absenceReasonsIdProperty() {
        return absenceReasonsId;
    }

    public void setAbsenceReasonsId(String absenceReasonsId) {
        this.absenceReasonsId.set(absenceReasonsId);
    }

    public String getStartdate() {
        return startdate.get();
    }

    public SimpleStringProperty startdateProperty() {
        return startdate;
    }

    public void setStartdate(String startdate) {
        this.startdate.set(startdate);
    }

    public String getEnddate() {
        return enddate.get();
    }

    public SimpleStringProperty enddateProperty() {
        return enddate;
    }

    public void setEnddate(String enddate) {
        this.enddate.set(enddate);
    }

    public String getNotes() {
        return notes.get();
    }

    public SimpleStringProperty notesProperty() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes.set(notes);
    }

    public String getSiteGuid() {
        return siteGuid.get();
    }

    public SimpleStringProperty siteGuidProperty() {
        return siteGuid;
    }

    public void setSiteGuid(String siteGuid) {
        this.siteGuid.set(siteGuid);
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                return new AbsencesTableInfo(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getString(3),
                        dr.getString(4),
                        dr.getString(5),
                        dr.getTimestamp(6),
                        dr.getTimestamp(7),
                        dr.getBoolean(8),
                        dr.getString(9),
                        dr.getString(10)
                );
            }
        };
    }

}
