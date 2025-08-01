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
import java.sql.SQLException;
import java.sql.ResultSet;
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
public class UpdateTierPrices implements liquibase.change.custom.CustomTaskChange {

    @Override
    public void execute(Database dtbs) throws CustomChangeException {
        JdbcConnection conn = (JdbcConnection) dtbs.getConnection();
        PreparedStatement pstmt;
        PreparedStatement prodstmt;
        PreparedStatement addpstmt;
        Double pricesell = 0.00;
        Double pricesellinc = 0.00;
        Double discount = 0.00;
        ClassLoader cloader;

        String product = null;
        try {
            pstmt = conn.prepareStatement("select * from tierpricingbak ");
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                product = rs.getString("productid");

                String SQL = "insert into tierpricing (productid) values (?) ";
                addpstmt = conn.prepareStatement(SQL);
                addpstmt.setString(1, product);
                addpstmt.executeUpdate();

                prodstmt = conn.prepareStatement("select pricesell, pricesellinc  from products where id ='" + product + "'");
                ResultSet prodrs = prodstmt.executeQuery();

                while (prodrs.next()) {
                    pricesell = prodrs.getDouble("pricesell");
                    pricesellinc = prodrs.getDouble("pricesellinc");

                    if (rs.getInt("tier1_qty") > 0) {
                        discount = rs.getDouble("tier1_discount");
                        SQL = "update tierpricing set tier1_qty = ?, tier1_sellprice = ?, tier1_sellpriceinc = ? where productid = ? ";
                        addpstmt = conn.prepareStatement(SQL);
                        addpstmt.setInt(1, rs.getInt("tier1_qty"));
                        addpstmt.setDouble(2, pricesell * (1 - (discount / 100)));
                        addpstmt.setDouble(3, pricesellinc * (1 - (discount / 100)));
                        addpstmt.setString(4, product);
                        addpstmt.executeUpdate();
                    }

                    if (rs.getInt("tier2_qty") > 0) {
                        discount = rs.getDouble("tier2_discount");
                        SQL = "update tierpricing set tier2_qty = ?, tier2_sellprice = ?, tier2_sellpriceinc = ? where productid = ? ";
                        addpstmt = conn.prepareStatement(SQL);
                        addpstmt.setInt(1, rs.getInt("tier2_qty"));
                        addpstmt.setDouble(2, pricesell * (1 - (discount / 100)));
                        addpstmt.setDouble(3, pricesellinc * (1 - (discount / 100)));
                        addpstmt.setString(4, product);
                        addpstmt.executeUpdate();
                    }
                    if (rs.getInt("tier3_qty") > 0) {
                        discount = rs.getDouble("tier3_discount");
                        SQL = "update tierpricing set tier3_qty = ?, tier3_sellprice = ?, tier3_sellpriceinc = ? where productid = ? ";
                        addpstmt = conn.prepareStatement(SQL);
                        addpstmt.setInt(1, rs.getInt("tier3_qty"));
                        addpstmt.setDouble(2, pricesell * (1 - (discount / 100)));
                        addpstmt.setDouble(3, pricesellinc * (1 - (discount / 100)));
                        addpstmt.setString(4, product);
                        addpstmt.executeUpdate();
                    }
                    if (rs.getInt("tier4_qty") > 0) {
                        discount = rs.getDouble("tier4_discount");
                        SQL = "update tierpricing set tier4_qty = ?, tier4_sellprice = ?, tier4_sellpriceinc = ? where productid = ? ";
                        addpstmt = conn.prepareStatement(SQL);
                        addpstmt.setInt(1, rs.getInt("tier4_qty"));
                        addpstmt.setDouble(2, pricesell * (1 - (discount / 100)));
                        addpstmt.setDouble(3, pricesellinc * (1 - (discount / 100)));
                        addpstmt.setString(4, product);
                        addpstmt.executeUpdate();
                    }
                    if (rs.getInt("tier5_qty") > 0) {
                        discount = rs.getDouble("tier5_discount");
                        SQL = "update tierpricing set tier5_qty = ?, tier5_sellprice = ?, tier5_sellpriceinc = ? where productid = ? ";
                        addpstmt = conn.prepareStatement(SQL);
                        addpstmt.setInt(1, rs.getInt("tier5_qty"));
                        addpstmt.setDouble(2, pricesell * (1 - (discount / 100)));
                        addpstmt.setDouble(3, pricesellinc * (1 - (discount / 100)));
                        addpstmt.setString(4, product);
                        addpstmt.executeUpdate();
                    }
                }

            }

//            String SQL = "alter table tierpricing add column if not exists siteguid varchar(50) not null default '" + guid + "'";
//            pstmt = conn.prepareStatement(SQL);
//            pstmt.executeUpdate();
//
//            SQL = "alter table tierpricingchange add column if not exists siteguid varchar(50) not null default '" + guid + "'";
//            pstmt = conn.prepareStatement(SQL);
//            pstmt.executeUpdate();
        } catch (SQLException | DatabaseException ex) {
            Logger.getLogger(UpdateTierPrices.class.getName()).log(Level.SEVERE, null, ex);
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
