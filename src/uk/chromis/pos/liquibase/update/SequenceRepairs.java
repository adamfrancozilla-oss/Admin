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
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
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
public class SequenceRepairs implements liquibase.change.custom.CustomTaskChange {

    @Override
    public void execute(Database dtbs) throws CustomChangeException {

        JdbcConnection conn = (JdbcConnection) dtbs.getConnection();
        PreparedStatement ptmt;

        Statement stmt;
        ResultSet rs;

        try {
            String sql = " select count(*) from ticketsnum ";
            ptmt = conn.prepareStatement(sql);

            rs = ptmt.executeQuery();
            while (rs.next()) {
                if (rs.getInt(1) == 0) {
                    stmt = conn.createStatement();
                    stmt.execute("insert into ticketsnum values(0)");
                }
            }

            sql = " select count(*) from custom_report ";
            ptmt = conn.prepareStatement(sql);
            rs = ptmt.executeQuery();
            while (rs.next()) {
                if (rs.getInt(1) == 0) {
                    stmt = conn.createStatement();
                    stmt.execute("insert into custom_report values(0)");
                }
            }

            sql = " select count(*) from pickup_number ";
            ptmt = conn.prepareStatement(sql);
            rs = ptmt.executeQuery();
            while (rs.next()) {
                if (rs.getInt(1) == 0) {
                    stmt = conn.createStatement();
                    stmt.execute("insert into pickup_number values(0)");
                }
            }

            sql = " select count(*) from ticketsnum_invoice ";
            ptmt = conn.prepareStatement(sql);
            rs = ptmt.executeQuery();
            while (rs.next()) {
                if (rs.getInt(1) == 0) {
                    stmt = conn.createStatement();
                    stmt.execute("insert into ticketsnum_invoice values(0)");
                }
            }

            sql = " select count(*) from ticketsnum_refund ";
            ptmt = conn.prepareStatement(sql);
            rs = ptmt.executeQuery();
            while (rs.next()) {
                if (rs.getInt(1) == 0) {
                    stmt = conn.createStatement();
                    stmt.execute("insert into ticketsnum_refund values(0)");
                }
            }

            sql = " select count(*) from ticketsnum_payment ";
            ptmt = conn.prepareStatement(sql);
            rs = ptmt.executeQuery();
            while (rs.next()) {
                if (rs.getInt(1) == 0) {
                    stmt = conn.createStatement();
                    stmt.execute("insert into ticketsnum_payment values(0)");
                }
            }

        } catch (SQLException ex) {
        } catch (DatabaseException ex) {
            Logger.getLogger(SequenceRepairs.class.getName()).log(Level.SEVERE, null, ex);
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
