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
import uk.chromis.pos.liquibase.update.SiteGUID;

/**
 * @author John Lewis
 */
public class CreateViews implements liquibase.change.custom.CustomTaskChange {

    private ResourceAccessor resourceAccessor;

    @Override
    public void execute(Database dtbs) throws CustomChangeException {

        JdbcConnection conn = (JdbcConnection) dtbs.getConnection();

        try {

            String sql = " drop view if exists recipes; ";
            Statement stmt = conn.createStatement();
            stmt.execute(sql);

            sql = " create definer = CURRENT_USER "                    
                    + " view recipes as " 
                    + " select p.name as name, pr.name as ingredient, p.code, p.pricesell, "
                    + " p.pricesellinc, t.rate, pr.pricebuy, i.quantity "
                    + " from "
                    + " recipe_ingredients as i "
                    + " join products as p on p.id=i.product "
                    + " join products as pr on pr.id=i.ingredient "
                    + " join taxes as t on t.category=p.taxcat "
                    + " where i.ingredient not  in (select distinct product "
                    + " from  recipe_ingredients) "
                    + " union all "
                    + " select pc.name as name, pr.name as ingredient, "
                    + " pc.code, p.pricesell, p.pricesellinc, t.rate, pr.pricebuy, i.quantity "
                    + " from "
                    + " recipe_ingredients as i "
                    + " join recipe_ingredients as ri on i.product=ri.ingredient "
                    + " join products as p on p.id=i.product "
                    + " join products as pr on pr.id=i.ingredient "
                    + " join taxes as t on t.category=p.taxcat "
                    + " join products as pc on pc.id=ri.product "
                    + " where "
                    + " i.product in (select distinct product "
                    + " from recipe_ingredients) ";

            stmt = conn.createStatement();
            stmt.execute(sql);

        } catch (SQLException ex) {
            Logger.getLogger(SiteGUID.class.getName()).log(Level.SEVERE, null, ex);
        } catch (DatabaseException ex) {
            Logger.getLogger(CreateViews.class.getName()).log(Level.SEVERE, null, ex);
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
