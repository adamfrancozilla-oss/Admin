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


package uk.chromis.administration.orders;

import uk.chromis.data.loader.*;
import uk.chromis.data.model.Field;
import uk.chromis.data.model.Row;
import uk.chromis.format.Formats;
import uk.chromis.administration.KeyedData;

public class OrdersDataLogic {

    protected Session session;
    protected Row uomRow;
    protected StaticSentence uomFieldChecks;
    protected SentenceFind uniqueOrder;

    public OrdersDataLogic() {
        session = SessionFactory.getInstance().getSession();

        uomRow = new Row(
                new Field("id", Datas.STRING, Formats.STRING),
                new Field("uomcode", Datas.STRING, Formats.STRING),
                new Field("uomdescription", Datas.STRING, Formats.STRING),
                new Field("uomfactor", Datas.DOUBLE, Formats.DOUBLE),
                new Field("systemobject", Datas.BOOLEAN, null),
                new Field("siteguid", Datas.STRING, Formats.STRING)
        );

        uomFieldChecks = new StaticSentence(session, "select "
                + " 'uomcode', CAST(count(*) as CHAR(5)) "
                + " from uom "
                + " where uomcode = ? "
                + " and id <> ? "
                //Next field
                + " union all "
                + " select "
                + " 'uomdescription', CAST(count(*) as CHAR(5)) "
                + " from uom "
                + " where uomdescription = ? "
                + " and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING
        }), KeyedData.getSerializerRead());
    }

}
