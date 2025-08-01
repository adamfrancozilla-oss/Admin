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


package uk.chromis.administration.users;

import uk.chromis.data.loader.Datas;
import uk.chromis.data.model.Field;
import uk.chromis.data.model.Row;
import uk.chromis.format.Formats;

public class UserData {

    public static String fieldList() {
        return "id, name, firstname, surname, apppassword, card, role, visible, iswaiter, image, siteguid ";
    }

    public static String getKeyedDataString() {
        return "select id, name from roles order by name ";
    }

    public static String getKeyedDataString(Integer value) {
        return "select id, name from roles where rightslevel < " + value + " order by name ";
    }

    public static Row getRecordRow() {
        Row recordRow = new Row(
                new Field("id", Datas.STRING, Formats.STRING),
                new Field("name", Datas.STRING, Formats.STRING),
                new Field("firstname", Datas.STRING, Formats.STRING),
                new Field("surname", Datas.STRING, Formats.STRING),
                new Field("apppassword", Datas.STRING, Formats.STRING),
                new Field("card", Datas.STRING, Formats.STRING),
                new Field("role", Datas.STRING, Formats.STRING),
                new Field("visible", Datas.BOOLEAN, Formats.BOOLEAN),
                new Field("iswaiter", Datas.BOOLEAN, Formats.BOOLEAN),
                new Field("image", Datas.IMAGE, Formats.NULL),
                new Field("siteguid", Datas.STRING, Formats.STRING)
        );
        return recordRow;
    }

    public static String deleteRow() {
        return "delete from people where id = ? and siteguid = ? ";
    }

}
