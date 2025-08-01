/*
**    Chromis Administration  - Open Source Point of Sale
**
**    This file is part of Chromis Administration Version Chromis V1.5.4
**
**    Copyright (c) 2015-2022 Chromis & previous Openbravo POS related works   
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


package uk.chromis.pos.liquibase.update;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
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
public class CreateTaxScheduler implements liquibase.change.custom.CustomTaskChange {

    @Override
    public void execute(Database dtbs) throws CustomChangeException {
        JdbcConnection conn = (JdbcConnection) dtbs.getConnection();
        PreparedStatement pstmt;
        Statement stmt;
        ClassLoader cloader;

        try {

            String sql = "drop event if exists process_taxprice_changes; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
					+ " event if not exists process_taxprice_changes "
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
            Logger.getLogger(SiteGUID.class.getName()).log(Level.SEVERE, null, ex);
        } catch (DatabaseException ex) {
            Logger.getLogger(SiteGUID.class.getName()).log(Level.SEVERE, null, ex);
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
