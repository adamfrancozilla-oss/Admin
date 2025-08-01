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
import javafx.collections.ObservableList;
import liquibase.database.Database;
import liquibase.database.jvm.JdbcConnection;
import liquibase.exception.CustomChangeException;
import liquibase.exception.DatabaseException;
import liquibase.exception.SetupException;
import liquibase.exception.ValidationErrors;
import liquibase.resource.ResourceAccessor;
import uk.chromis.administration.users.UserDataLogic;
import uk.chromis.administration.users.UserInfo;

/**
 * @author John Lewis
 */
public class RefactorUsers implements liquibase.change.custom.CustomTaskChange {

    private ResourceAccessor resourceAccessor;
    private UserDataLogic userDataLogic = new UserDataLogic();
    private ObservableList<UserInfo> users;
    private PreparedStatement pstmt;
    private String guid = null;

    @Override
    public void execute(Database dtbs) throws CustomChangeException {

        JdbcConnection conn = (JdbcConnection) dtbs.getConnection();

//        try {
//            pstmt = conn.prepareStatement("select guid from siteguid ");
//            ResultSet rs = pstmt.executeQuery();
//
//            while (rs.next()) {
//                guid = rs.getString("guid");
//            }
//        } catch (DatabaseException | SQLException ex) {
//            Logger.getLogger(RefactorUsers.class.getName()).log(Level.SEVERE, null, ex);
//        }

        try {
            pstmt = conn.prepareStatement("select guid from siteguid ");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                guid = rs.getString("guid");
            }

            String sql = "drop trigger if exists update_stockdiary ";
            Statement stmt = conn.createStatement();
            stmt.execute(sql);

            sql = "update stockdiary set appuser = (select id from people where  stockdiary.appuser=people.name) where siteguid = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, guid);
            pstmt.executeUpdate();

            sql = "update supplierorders set user = (select id from people where  supplierorders.user=people.name) where siteguid = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, guid);
            pstmt.executeUpdate();

            sql = "update lineremoved set name = (select id from people where  lineremoved.name=people.name) where siteguid = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, guid);
            pstmt.executeUpdate();

            sql = "update draweropened set name = (select id from people where  draweropened.name=people.name) where siteguid = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, guid);
            pstmt.executeUpdate();

            sql = " create trigger update_stockdiary before update on stockdiary "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'UPDATE cancelled stockdiary';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

        } catch (SQLException ex) {

        } catch (DatabaseException ex) {
            Logger.getLogger(RestoreUpdateTriggers.class.getName()).log(Level.SEVERE, null, ex);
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
