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
public class DeletePreventionTriggers implements liquibase.change.custom.CustomTaskChange {

    private ResourceAccessor resourceAccessor;

    @Override
    public void execute(Database dtbs) throws CustomChangeException {

        JdbcConnection conn = (JdbcConnection) dtbs.getConnection();

        try {

            String sql = " drop trigger if exists delete_locations; ";
            Statement stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_locations before delete on locations "
                    + " for each row"
                    + " begin "
                    + "	IF  old.systemobject = true then "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled SystemObject';"
                    + " END IF; "
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //closedcash
            sql = " drop trigger if exists delete_closedcash; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_closedcash before delete on closedcash "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'This table is delete protected';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //terminals
            sql = " drop trigger if exists delete_terminals; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_terminals before delete on terminals "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'This table is delete protected';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //Stock take records
            sql = " drop trigger if exists delete_stock_take_record; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_stock_take_record before delete on stock_take_record "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled stock_take_record';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //UOM
            sql = " drop trigger if exists delete_uom; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_uom before delete on uom "
                    + " for each row"
                    + " begin "
                    + "	IF  old.systemobject = true then "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled SystemObject';"
                    + " END IF; "
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //products
            sql = " drop trigger if exists delete_products; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_products before delete on products "
                    + " for each row"
                    + " begin "
                    + "	IF  old.systemobject = true then "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled SystemObject';"
                    + " END IF; "
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //Stockdiary
            sql = " drop trigger if exists delete_stock_diary; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_stock_diary before delete on stockdiary "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled stockdiary';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //Account period
            sql = " drop trigger if exists delete_accountperiod; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_accountperiod before delete on accountperiod "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled accountperiod';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //tickets
            sql = " drop trigger if exists delete_tickets; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_tickets before delete on tickets "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled tickets';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //ticketlines
            sql = " drop trigger if exists delete_ticketlines; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_ticketlines before delete on ticketlines "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled ticketlines';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //giftcardtrans
            sql = " drop trigger if exists delete_giftcardtrans; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_giftcardtrans before delete on giftcardtrans "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled giftcardtrans';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //giftcardtrans
            sql = " drop trigger if exists delete_loyaltytrans; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_loyaltytrans before delete on loyaltytrans "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled loyaltytrans';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //retiredcard
            sql = " drop trigger if exists delete_retiredcards; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_retiredcards before delete on retiredcards "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled retiredcards';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //giftcards
            sql = " drop trigger if exists delete_giftcards; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_giftcards before delete on giftcards "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled giftcards';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //loyaltycards
            sql = " drop trigger if exists delete_loyaltycards; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

           sql = " create definer = current_user "
                    + " trigger delete_loyaltycards before delete on loyaltycards "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled loyaltycards';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //linetaxrates
            sql = " drop trigger if exists delete_linetaxrates; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_linetaxrates before delete on linetaxrates "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled linetaxrates';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //payments
            sql = " drop trigger if exists delete_payments; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_payments before delete on payments "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled payments';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //supplierorders
            sql = " drop trigger if exists delete_supplierorders; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_supplierorders before delete on supplierorders "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled supplierorders';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //supplierorderlines
            sql = " drop trigger if exists delete_supplierorderlines; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_supplierorderlines before delete on supplierorderlines "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled supplierorderlines';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //receiptedorderlines
            sql = " drop trigger if exists delete_receiptedorderlines; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create trigger delete_receiptedorderlines before delete on receiptedorderlines "
                    + " for each row"
                    + " begin "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled receiptedorderlines';"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //taxes
            sql = " drop trigger if exists delete_taxes; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_taxes before delete on taxes "
                    + " for each row"
                    + " begin "
                    + " if (OLD.systemobject = TRUE) then "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled taxes';"
                    + " end if;"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            //taxcategories
            sql = " drop trigger if exists delete_taxcategories; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = current_user "
                    + " trigger delete_taxcategories before delete on taxcategories "
                    + " for each row"
                    + " begin "
                    + " if (OLD.systemobject = TRUE) then "
                    + " SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'DELETE cancelled delete_taxcategories';"
                    + " end if;"
                    + " end; ";
            stmt = conn.createStatement();
            stmt.execute(sql);

        } catch (SQLException ex) {

        } catch (DatabaseException ex) {
            Logger.getLogger(DeletePreventionTriggers.class.getName()).log(Level.SEVERE, null, ex);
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
