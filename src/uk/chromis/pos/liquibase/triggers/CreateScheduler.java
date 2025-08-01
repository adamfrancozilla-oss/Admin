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


package uk.chromis.pos.liquibase.triggers;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.SQLException;
import liquibase.database.Database;
import liquibase.database.jvm.JdbcConnection;
import liquibase.exception.CustomChangeException;
import liquibase.exception.DatabaseException;
import liquibase.exception.SetupException;
import liquibase.exception.ValidationErrors;
import liquibase.resource.ResourceAccessor;

/**
 * @author John Lewis
 */
public class CreateScheduler implements liquibase.change.custom.CustomTaskChange {

    @Override
    public void execute(Database dtbs) throws CustomChangeException {
        JdbcConnection conn = (JdbcConnection) dtbs.getConnection();
        PreparedStatement pstmt;
        Statement stmt;
        ClassLoader cloader;
        try {
            String sql = "set global event_scheduler=on";
            pstmt = conn.prepareStatement(sql);
            pstmt.executeUpdate();

            sql = "drop event if exists price_updater; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " event if not exists price_updater "
                    + " on schedule every 6 HOUR "
                    //+ " on schedule every 5 MINUTE "
                    + " starts current_timestamp "
                    + " on completion preserve "
                    + " do"
                    + " Begin"
                    + " update products as p "
                    + " inner join product_pricingchange as pc on p.id = pc.id "
                    + " set p.pricesellinc = pc.pricesellinc, "
                    + " p.pricebuy = pc.pricebuy, "
                    + " p.pricesell = pc.pricesell, "
                    + " p.taxcat = pc.taxcat, "
                    + " pc.processed = true "
                    + " where p.siteguid = pc.siteguid "
                    + " and date(pc.effectivedate) <= date(now()) and pc.processed = false;"
                    + " insert into schedulelog(message,run_time) values('Product update ran',NOW());"
                    + " update tierpricing as t "
                    + " inner join tierpricingchange as tc on t.productid = tc.productid "
                    + " set "
                    + " t.tier1_qty = t.tier1_qty, "
                    + " t.tier1_discount = t.tier1_discount, "
                    + " t.tier2_qty = t.tier2_qty, "
                    + " t.tier2_discount = t.tier2_discount, "
                    + " t.tier3_qty = t.tier3_qty, "
                    + " t.tier3_discount = t.tier3_discount, "
                    + " t.tier4_qty = t.tier4_qty, "
                    + " t.tier4_discount = t.tier4_discount, "
                    + " t.tier5_qty = t.tier5_qty, "
                    + " t.tier5_discount = t.tier5_discount, "
                    + " tc.processed = true "
                    + " where t.siteguid = tc.siteguid "
                    + " and date(tc.effectivedate) <= date(now())  and tc.processed = false; "
                    + " insert into schedulelog(message,run_time) values('Tier Pricing update ran',NOW());"
                    + " delete from product_pricingchange where processed = true; "
                    + " delete from tierpricingchange where processed = true;"
                    + " end ";

            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = "drop event if exists clean_removedlines; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " event if not exists clean_removedlines "
                    + " on schedule every 6 HOUR "
                    + " starts current_timestamp "
                    + " on completion preserve "
                    + " do"
                    + " Begin"
                    + " delete from lineremoved where {fn timestampdiff(sql_tsi_day, removeddate, current_timestamp)} > "
                    + "(select uservalue from systemproperties where constant ='removedlinedays');"
                    + " insert into schedulelog(message,run_time) values('Clean removed_line ran',NOW());"
                    + " end ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = "drop event if exists clean_nosales; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " event if not exists clean_nosales "
                    + " on schedule every 6 HOUR "
                    + " starts current_timestamp "
                    + " on completion preserve "
                    + " do"
                    + " Begin"
                    + " delete from draweropened where {fn timestampdiff(sql_tsi_day, removeddate, current_timestamp)} > "
                    + "(select uservalue from systemproperties where constant ='draweropeneddays');"
                    + " insert into schedulelog(message,run_time) values('Clean NoSales ran',NOW());"
                    + " end ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = "drop event if exists process_taxprice_changes; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create event if not exists process_taxprice_changes "
                    + " on schedule every 2 HOUR "
                    // + " on schedule every 10 MINUTE "
                    + " starts current_timestamp "
                    + " on completion preserve "
                    + " do "
                    + "BEGIN "
                    + "DECLARE sql_message varchar(255); "
                    + "DECLARE jobid varchar(50); "
                    + "DECLARE done INT DEFAULT 0;"
                    + "DECLARE loop_tasks CURSOR FOR SELECT id, sql_execution FROM sql_tasks where date(effectivedate) <= date(now());"
                    + "DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = 1; "
                    + "OPEN loop_tasks; "
                    + "read_loop: LOOP "
                    + "FETCH loop_tasks INTO jobid, sql_message; "
                    + " IF done = 1 THEN "
                    + "     LEAVE read_loop; "
                    + " END IF; "
                    + "PREPARE stmt FROM sql_message; "
                    + "EXECUTE stmt; "
                    + "DEALLOCATE PREPARE stmt; "
                    + "insert into schedulelog(message,run_time) values(sql_message,NOW());"
                    + "update sql_tasks set processed = true where id = jobid; "
                    + "END LOOP; "
                    + "CLOSE loop_tasks; "
                    + " delete from sql_tasks where processed = true; "
                    + " end ";

            stmt = conn.createStatement();
            stmt.execute(sql);

        } catch (SQLException ex) {

        } catch (DatabaseException ex) {

        }

    }

    @Override
    public String getConfirmationMessage() {
        return null;
    }

    @Override
    public void setUp() throws SetupException {

    }

    @Override
    public void setFileOpener(ResourceAccessor ra) {

    }

    @Override
    public ValidationErrors validate(Database dtbs) {
        return null;
    }

}
