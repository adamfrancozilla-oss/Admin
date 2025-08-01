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


package uk.chromis.administration.exchangerates;

import java.math.BigDecimal;
import java.util.logging.Level;
import java.util.logging.Logger;
import uk.chromis.exchangerates.ExchangeRate;
import uk.chromis.exchangerates.RateException;

public class BRLRate {

    public static void main(String[] args) {

        try {
            ExchangeRate eRates = new ExchangeRate("b368d109d07140fb84741d993442df7a");
            
            System.out.println(eRates.getRemainingRequests());
            
            System.out.println(eRates.getAccountStatus());
            
          // eRates.getLatestRates();
            eRates.setBaseCountry("RON");

            System.out.println(eRates.convertCurrency("NAD", 5.0));
            System.out.println(eRates.convertCurrency("USD", "5.0"));

            System.out.println(eRates.convertCurrency("USD", new BigDecimal("5.0")));
        } catch (RateException ex) {
            Logger.getLogger(BRLRate.class.getName()).log(Level.SEVERE, null, ex);
        }

    }
}
