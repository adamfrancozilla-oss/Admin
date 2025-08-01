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

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.CheckBox;
import javafx.scene.image.ImageView;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;
import uk.chromis.globals.IconFactory;

public class BreaksTableInfo {

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty description = new SimpleStringProperty();
    private SimpleIntegerProperty duration = new SimpleIntegerProperty();
    private SimpleStringProperty notes = new SimpleStringProperty();
    private SimpleStringProperty siteGuid = new SimpleStringProperty();

    private Boolean visible;
    private ImageView visibleImage;

    public BreaksTableInfo() {

    }

    public BreaksTableInfo(String id, String description, Integer duration, Boolean visible, String notes, String siteGuid) {
        this.id = new SimpleStringProperty(id);
        this.description = new SimpleStringProperty(description);
        this.duration = new SimpleIntegerProperty(duration);
        this.notes = new SimpleStringProperty(notes);
        this.siteGuid = new SimpleStringProperty(siteGuid);
        this.visible = visible;
        this.visibleImage = (visible) ? IconFactory.getIconImage("tick.png") : null;
    }

    public ImageView getVisibleImage() {
        return visibleImage;
    }

    public String getId() {
        return id.get();
    }

    public SimpleStringProperty idProperty() {
        return id;
    }

    public Boolean isVisible() {
        return visible;
    }

    public String getDescription() {
        return description.get();
    }

    public SimpleStringProperty descriptionReasonsProperty() {
        return description;
    }

    public void descriptionReasons(String absenceReasons) {
        this.description.set(absenceReasons);
    }

    public void setDescription(String description) {
        this.description.set(description);
    }

    public SimpleIntegerProperty durationProperty() {
        return duration;
    }

    public Integer getDuration() {
        return duration.getValue();
    }

    public void setDuration(Integer duration) {
        this.duration.set(duration);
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
                return new BreaksTableInfo(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getInt(3),
                        dr.getBoolean(4),
                        dr.getString(5),
                        dr.getString(6)
                );
            }
        };
    }

}
