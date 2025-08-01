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


package uk.chromis.administration.utilities;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

public class ImportMappingInfo {

    private SimpleStringProperty tableName = new SimpleStringProperty();
    private SimpleStringProperty source = new SimpleStringProperty();
    private SimpleStringProperty target = new SimpleStringProperty();
    private SimpleStringProperty commonname = new SimpleStringProperty();
    private SimpleStringProperty datatype = new SimpleStringProperty();
    private SimpleIntegerProperty columnindex = new SimpleIntegerProperty();

    public ImportMappingInfo(String tableName, String source, String target, String commonname, String datatype, Integer columnindex) {
        this.tableName = new SimpleStringProperty(tableName);
        this.source = new SimpleStringProperty(source);
        this.target = new SimpleStringProperty(target);
        this.commonname = new SimpleStringProperty(commonname);
        this.datatype = new SimpleStringProperty(datatype);
        this.columnindex = new SimpleIntegerProperty(columnindex);
    }

    public SimpleIntegerProperty columnindexProperty() {
        return columnindex;
    }

    public Integer getColumnIndex() {
        return columnindex.get();
    }

    public SimpleStringProperty commonnameProperty() {
        return commonname;
    }

    public String getCommonname() {
        return commonname.get();
    }

    public SimpleStringProperty sourceProperty() {
        return source;
    }

    public String getSource() {
        return source.get();
    }

    public SimpleStringProperty tableNameProperty() {
        return tableName;
    }

    public String getTableName() {
        return tableName.get();
    }

    public SimpleStringProperty targetProperty() {
        return target;
    }

    public String getTarget() {
        return target.get();
    }

    public SimpleStringProperty datatypeProperty() {
        return datatype;
    }

    public String getDatatype() {
        return datatype.get();
    }

    public static SerializerRead getSerializerRead() {
        return new SerializerRead() {
            @Override
            public Object readValues(DataRead dr) throws BasicException {
                ImportMappingInfo mapping = new ImportMappingInfo(
                        dr.getString(1),
                        dr.getString(2),
                        dr.getString(3),
                        dr.getString(4),
                        dr.getString(5),
                        dr.getInt(6));
                return mapping;
            }
        };
    }
}
