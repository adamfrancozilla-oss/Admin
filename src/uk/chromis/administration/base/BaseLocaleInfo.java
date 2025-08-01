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



package uk.chromis.administration.base;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;
import uk.chromis.globals.SystemProperty;

/**
 *
 * @author Chromis
 */
public abstract class BaseLocaleInfo {

    public final static Locale currentLocale =  new Locale(SystemProperty.USERLANGUAGE, SystemProperty.USERCOUNTRY);
    public final static NumberFormat nf = NumberFormat.getInstance(currentLocale); 


    
    public Double parseLocaleString(String value) {
        try {
            return nf.parse(value).doubleValue();
        } catch (ParseException ex) {
            Logger.getLogger(BaseLocaleInfo.class.getName()).log(Level.SEVERE, null, ex);
        }
        return 0.0;
    }


    public String localeString(Double value) {
        return String.format(currentLocale, "%.2f", value);
    }

    public String localeString(String value) {
        return String.format(currentLocale, "%.2f", parseLocaleString(value));
    }
}
