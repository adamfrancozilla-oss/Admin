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


package uk.chromis.pos.liquibase.triggers;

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
public class UpdatePreventionTriggers implements liquibase.change.custom.CustomTaskChange {

    private ResourceAccessor resourceAccessor;

    @Override
    public void execute(Database dtbs) throws CustomChangeException {

        JdbcConnection conn = (JdbcConnection) dtbs.getConnection();

        try {

            String sql = " drop trigger if exists update_stockdiary; ";
            Statement stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger update_stockdiary before update on stockdiary "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'UPDATE cancelled stockdiary';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //Stock take record
            sql = " drop trigger if exists update_stock_take_record; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger update_stock_take_record before update on stock_take_record "
                    + " for each row"
                    + " begin"
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'UPDATE cancelled stock_take_record';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //Account period
            sql = " drop trigger if exists update_accountperiod; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger update_accountperiod before update on accountperiod "
                    + " for each row"
                    + " begin "
                    + " if old.closed = true then "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'UPDATE cancelled accountperiod';"
                    + " end if; "
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //tickets
            sql = " drop trigger if exists update_tickets; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger update_tickets before update on tickets "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'UPDATE cancelled tickets';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //Ticketlines
            sql = " drop trigger if exists update_ticketlines; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger update_ticketlines before update on ticketlines "
                    + " for each row"
                    + " begin "
                    + " if old.units != new.units || old.soldprice != new.soldprice "
                    + " || old.soldpriceexc != new.soldpriceexc || old.priceinc != new.priceinc "
                    + " || old.buyprice != new.buyprice || old.taxinclusive != new.taxinclusive "
                    + " || old.taxrate != new.taxrate || old.taxamount != new.taxamount"
                    + " || old.commission != new.commission then "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'UPDATE cancelled ticketlines';"
                    + " end if; "
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //giftcardtrans
            sql = " drop trigger if exists update_giftcardtrans; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger update_giftcardtrans before update on giftcardtrans "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'UPDATE cancelled giftcardtrans';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //loyaltycardtrans
            sql = " drop trigger if exists update_loyaltycardtrans; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger update_loyaltycardtrans before update on loyaltytrans "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'UPDATE cancelled loyaltytrans';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //retiredcards
            sql = " drop trigger if exists update_retiredcards; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger update_retiredcards before update on retiredcards "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'UPDATE cancelled retiredcards';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //linetaxrates
            sql = " drop trigger if exists update_linetaxrates; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger update_linetaxrates before update on linetaxrates "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'UPDATE cancelled linetaxrates';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //payments
            sql = " drop trigger if exists update_payments; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger update_payments before update on payments "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'UPDATE cancelled payments';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " drop trigger if exists update_receiptedorderlines; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create trigger update_receiptedorderlines before update on receiptedorderlines "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'UPDATE cancelled receiptedorderlines';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);                        
            
        } catch (SQLException ex) {
            
        } catch (DatabaseException ex) {
            Logger.getLogger(UpdatePreventionTriggers.class.getName()).log(Level.SEVERE, null, ex);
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
