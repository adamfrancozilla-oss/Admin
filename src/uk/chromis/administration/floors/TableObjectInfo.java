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
package uk.chromis.administration.floors;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.TextField;
import static uk.chromis.administration.base.BasePanelController.dirty;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

/**
 *
 * @author John
 */
public class TableObjectInfo {

    public TableObjectInfo() {

    }

    private SimpleStringProperty id = new SimpleStringProperty();
    private SimpleStringProperty tablename = new SimpleStringProperty();
    private SimpleIntegerProperty xPos = new SimpleIntegerProperty();
    private SimpleIntegerProperty yPos = new SimpleIntegerProperty();
    private SimpleIntegerProperty width = new SimpleIntegerProperty();
    private SimpleIntegerProperty height = new SimpleIntegerProperty();
    private SimpleStringProperty floor = new SimpleStringProperty();
    private SimpleStringProperty siteguid = new SimpleStringProperty();
    private TextField covers;

    public TableObjectInfo(String id, String name, Integer cover, Integer xPos, Integer yPos, Integer width, Integer height, String floor, String siteguid) {
        this.id = new SimpleStringProperty(id);
        this.tablename = new SimpleStringProperty(name);
        this.xPos = new SimpleIntegerProperty(xPos);
        this.yPos = new SimpleIntegerProperty(yPos);
        this.width = new SimpleIntegerProperty(width);
        this.height = new SimpleIntegerProperty(height);
        this.floor = new SimpleStringProperty(floor);
        this.siteguid = new SimpleStringProperty(siteguid);

        this.covers = new TextField(Integer.toString(cover));
        this.covers.prefWidth(25);
        this.covers.prefHeight(17);

        covers.textProperty().addListener((ObservableValue<? extends String> observable, String oldValue, String newValue) -> {
            if (!newValue.matches("\\d*?")) {
                covers.setText(oldValue);
            }
            dirty.setValue(true);
        });
    }

    public SimpleStringProperty getIdProperty() {
        return id;
    }

    public SimpleStringProperty getTablenameProperty() {
        return tablename;
    }

    public SimpleIntegerProperty getXPosProperty() {
        return xPos;
    }

    public SimpleIntegerProperty getYPosProperty() {
        return yPos;
    }

    public SimpleStringProperty getFloorProperty() {
        return floor;
    }

    public SimpleStringProperty getSiteguidProperty() {
        return siteguid;
    }

    public String getId() {
        return id.get();
    }

    public String getTablename() {
        return tablename.get();
    }

    public void setTablename(String tablename) {
        this.tablename = new SimpleStringProperty(tablename);
    }

    public Integer getXPos() {
        return xPos.get();
    }

    public Integer getYPos() {
        return yPos.get();
    }

    public Integer getWidth() {
        return width.get();
    }

    public Integer getHeight() {
        return height.get();
    }

    public String getFloor() {
        return floor.get();
    }

    public String getSiteguid() {
        return siteguid.get();
    }

    public void setXPos(Integer xpos) {
        xPos.setValue(xpos);
    }

    public void setYPos(Integer ypos) {
        yPos.setValue(ypos);
    }

    public void setWidth(Integer width) {
        this.width.setValue(width);
    }

    public void setHeight(Integer height) {
        this.height.setValue(height);
    }

    public void resetCoversLevel() {
        covers.setText("0");
    }

    public void setCovers(TextField cover) {
        this.covers = cover;
    }

    public Integer getCoversValue() {
        return Integer.valueOf(covers.getText());
    }

    public TextField getCovers() {
        return covers;
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                TableObjectInfo tableInfo = new TableObjectInfo(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getInt(3),
                        dr.getInt(4),
                        dr.getInt(5),
                        dr.getInt(6),
                        dr.getInt(7),
                        dr.getString(8),
                        dr.getString(9));
                return tableInfo;
            }
        };
    }

}
