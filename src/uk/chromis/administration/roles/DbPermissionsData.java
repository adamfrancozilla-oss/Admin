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


package uk.chromis.administration.roles;

import uk.chromis.data.loader.Datas;
import uk.chromis.data.model.Field;
import uk.chromis.data.model.Row;
import uk.chromis.format.Formats;

public class DbPermissionsData {

    public static String fieldList() {
        return "classname, section, displayname, description, siteguid, userdefined ";
    }

    public static String getKeyedDataString() {
        return "select displayname, classname from dbpermissions order by name ";
    }

    public static Row getRecordRow() {
        Row recordRow = new Row(
                new Field("classname", Datas.STRING, Formats.STRING),
                new Field("section", Datas.STRING, Formats.STRING),
                new Field("displayname", Datas.STRING, Formats.STRING),
                new Field("description", Datas.STRING, Formats.STRING),
                new Field("siteguid", Datas.STRING, Formats.STRING),
                new Field("userdefined", Datas.BOOLEAN, Formats.BOOLEAN)
                );
        return recordRow;
    }


    public static String deleteCustomRow() {
        return "delete from dbpermissions where displayname = ? and classname = ? and siteguid = ? ";
    }

}
