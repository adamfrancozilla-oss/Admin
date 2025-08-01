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


package uk.chromis.validation;

import uk.chromis.data.loader.ConnectionFactory;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Validate {

    public static void main(String args[]) {

        try {
            int count = 0;
            Connection conn = ConnectionFactory.getInstance().getConnection();

            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("show triggers ");

            List<String> triggers = new ArrayList<>();
            System.out.println("Triggers");
            System.out.println("**********************************************");
            while (rs.next()) {
                // System.out.println(rs.getString("Trigger"));
                triggers.add(rs.getString("Trigger"));
                count++;
            }

            Collections.sort(triggers);
            triggers.forEach(t -> System.out.println(t));


//            System.out.println("");
//            System.out.println("Foreign Keys");
//            System.out.println("**********************************************");
//            rs = stmt.executeQuery(
//                    " select i.table_name, i.constraint_name, k.referenced_table_name "
//                    + " from information_schema.table_constraints i "
//                    + " left join information_schema.key_column_usage k on i.constraint_name = k.constraint_name "
//                    + " where i.constraint_type = 'foreign key' "
//                    + " and i.table_schema = database()"
//                    + " group by i.constraint_name");
//
//            count = 0;
//            while (rs.next()) {
//                System.out.println(rs.getString("constraint_name"));
//                count++;
//            }
//            System.out.println("Entries : " + count);
//
//            System.out.println("");
//            System.out.println("Primary");
//            System.out.println("**********************************************");
//            count = 0;
//            rs = stmt.executeQuery(
//                    " select "
//                    + " distinct table_name, "
//                    + " index_name "
//                    + " from"
//                    + " information_schema.statistics"
//                    + " where table_schema = database()"
//                    + " and index_name = 'primary'");
//
//            while (rs.next()) {
//                System.out.println(rs.getString("table_name"));
//                count++;
//            }
//            System.out.println("Entries : " + count);
//
//            System.out.println("");
//            System.out.println("Indexes");
//            System.out.println("**********************************************");
//            count = 0;
//            rs = stmt.executeQuery(
//                    //                    " select "
//                    //                    + " distinct table_name, "
//                    //                    + " index_name "
//                    //                    + " from"
//                    //                    + " information_schema.statistics"
//                    //                    + " where table_schema = database()"
//                    //                    + " and non_unique != 0 and  index_name != 'primary'");
//                    " select "
//                    + " distinct i.table_name, s.index_name"
//                    + " from information_schema.table_constraints i "
//                    + " left join information_schema.key_column_usage k on i.constraint_name = k.constraint_name "
//                    + " left join information_schema.statistics as s on s.table_name = i.table_name "
//                    + " where  i.table_schema = database()"
//                    + " and s.index_name != 'primary'"
//                    + " and s.non_unique = '1'"
//                    + " and i.constraint_type != 'foreign key'"
//            );
//
//            while (rs.next()) {
//                System.out.println(rs.getString("index_name"));
//                count++;
//            }
//            System.out.println("Entries : " + count);
//
//            System.out.println("");
//            System.out.println("Unique");
//            System.out.println("**********************************************");
//            count = 0;
//            rs = stmt.executeQuery(
//                    " select "
//                    + " distinct table_name, "
//                    + " index_name "
//                    + " from"
//                    + " information_schema.statistics"
//                    + " where table_schema = database()"
//                    + " and non_unique = 0 and index_name != 'primary'");
//
//            while (rs.next()) {
//                System.out.println(rs.getString("index_name"));
//                count++;
//            }
//            System.out.println("Entries : " + count);
//
//            System.out.println("");
//            System.out.println("Tables");
//            System.out.println("**********************************************");
//            count = 0;
//            rs = stmt.executeQuery(
//                    " SELECT table_name FROM information_schema.tables "
//                    + " WHERE table_schema = database()");
//
//
//            while (rs.next()) {
//                System.out.println(rs.getString("table_name"));
//                count++;
//            }
//            System.out.println("Tables : " + count);

        } catch (SQLException ex) {
            Logger.getLogger(Validate.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
