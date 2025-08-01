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

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Date;
import java.util.Properties;
import uk.chromis.data.loader.DataRead;
import uk.chromis.data.loader.SerializerRead;

public class WaiterReportInfo {

    private String id;
    private Integer ticketid;
    private Date transactionDate;
    private String waiter;
    private String product;
    private Double units;
    private Double soldInc;
    private Double soldExcl;
    private Boolean kitchenSent;

    public WaiterReportInfo() {

    }

    public String getId() {
        return id;
    }

    public Integer getTicketid() {
        return ticketid;
    }

    public Date getTransactionDate() {
        return transactionDate;
    }

    public String getWaiter() {
        return waiter;
    }

    public String getProduct() {
        return product;
    }

    public Double getUnits() {
        return units;
    }

    public Boolean getKitchenSent() {
        return kitchenSent;
    }

    public Double getSoldInc() {
        return soldInc;
    }

    public Double getSoldExcl() {
        return soldExcl;
    }

    public static SerializerRead getSerializerRead() {
        return (DataRead dr) -> {
            WaiterReportInfo report = new WaiterReportInfo();
            Properties attributes = new Properties();
            report.id = dr.getString(1); //ticket guid
            report.ticketid = dr.getInt(2); //ticket number
            report.transactionDate = dr.getTimestamp(3); //transaction date
            report.waiter = dr.getString(4); //waiter name
            report.product = dr.getString(5); //product
            report.units = dr.getDouble(6); //units sold
            report.soldInc = dr.getDouble(7); //sold price  
            report.soldExcl = dr.getDouble(8); //sold price exec  

            report.kitchenSent = false;
            if (dr.getBytes(9) != null) {
                try {
                    attributes.loadFromXML(new ByteArrayInputStream(dr.getBytes(9)));
                    report.kitchenSent = attributes.get("sendstatus").toString().equalsIgnoreCase("ok");
                } catch (IOException ex) {
                }
            }
            return report;
        };
    }
}
