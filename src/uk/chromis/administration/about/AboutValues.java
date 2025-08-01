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


package uk.chromis.administration.about;

import javafx.beans.property.SimpleStringProperty;

public class AboutValues {

    private SimpleStringProperty detail = new SimpleStringProperty();
    private SimpleStringProperty value= new SimpleStringProperty();

    public AboutValues(String para1, String para2) {
        detail = new SimpleStringProperty(para1);
        value = new SimpleStringProperty(para2);
    }

    public String getDetail() {
        return detail.get();
    }

    public void setDetails(String details) {
        detail.set(details);
    }

    public String getValue() {
        return value.get();
    }

    public void setValue(String val) {
        value.set(val);
    }
}



