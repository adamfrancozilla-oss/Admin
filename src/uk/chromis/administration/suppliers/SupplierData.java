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


package uk.chromis.administration.suppliers;

import static java.util.Arrays.asList;
import java.util.LinkedHashSet;

public class SupplierData {

    public static int FIELD_COUNT = 0;
    public static int INDEX_ID = FIELD_COUNT++;                         // 0
    public static int INDEX_SUPPLIERNAME = FIELD_COUNT++;               // 1
    public static int INDEX_ACCOUNTNUMBER = FIELD_COUNT++;              // 2
    public static int INDEX_ADDRESS1 = FIELD_COUNT++;                   // 3    
    public static int INDEX_ADDRESS2 = FIELD_COUNT++;                   // 4
    public static int INDEX_CITY = FIELD_COUNT++;                       // 5
    public static int INDEX_POSTCODE = FIELD_COUNT++;                   // 6
    public static int INDEX_EMAIL = FIELD_COUNT++;                      // 7
    public static int INDEX_PHONE = FIELD_COUNT++;                      // 8
    public static int INDEX_MOBILE = FIELD_COUNT++;                     // 9
    public static int INDEX_FAX = FIELD_COUNT++;                        // 10
    public static int INDEX_CREDITLIMIT = FIELD_COUNT++;                // 11
    public static int INDEX_CREDITTERMS = FIELD_COUNT++;                // 12
    public static int INDEX_WEBSITE = FIELD_COUNT++;                    // 13
    public static int INDEX_CONTACTNAME = FIELD_COUNT++;                // 14
    public static int INDEX_ACCOUNTACTIVE = FIELD_COUNT++;              // 15
    public static int INDEX_COMMENTS = FIELD_COUNT++;                   // 16
    public static int INDEX_SITEGUID = FIELD_COUNT++;                   // 17
    
    
    // 

    private static LinkedHashSet<String> supplierTableInsert;
    private LinkedHashSet<String> supplierTableUpdate;

    public SupplierData() {
    }

    public static LinkedHashSet getSupplierTableInsert() {
        return new LinkedHashSet<>(asList(
                "id, ", "suppliername, ", "accountnumber, ", "address1, ", "address2, ", "city, ", "postcode, ", "email, ", "phone, ", "mobile, ", "fax, ",
                "creditlimit, ", "creditterms, ", "website, ", "contactname, ", "accountactive, ", "comments, ", "siteguid "
        ));
    }

    public static LinkedHashSet getSupplierTableUpdate() {
        return new LinkedHashSet<>(asList(
                "suppliername = ? , ", "accountnumber = ? , ", "address1 = ? , ", "address2 = ? , ", "city = ? , ", "postcode = ? , ", "email = ? , ", "phone = ? , ",
                "mobile = ? , ", "fax = ? , ", "creditlimit = ? , ", "creditterms = ? , ", "website = ? , ", "contactname = ? , ", "accountactive = ? , ", "comments = ?  "
        ));
    }

    public static String getFieldList() {
        StringBuilder sb = new StringBuilder();
        getSupplierTableInsert().forEach((s) -> {
            sb.append((String) s);
        });
        return sb.toString();
    }
}
