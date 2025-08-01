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


package uk.chromis.pos.barcodes;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.regex.Pattern;
import uk.chromis.globals.SystemProperty;

/**
 *
 * @author John
 */
public class Barcode {

    public static final int INVALID = -1;
    public static final int NORMAL = 0;
    public static final int CUSTOMER = 1;
    public static final int CUSTOMERWITHLOYALTY = 2;
    public static final int LOYALTYCARD = 3;
    public static final int GIFTCARD = 4;
    public static final int GIFTVOUCHER = 5;
    public static final int PICKUPBARCODE = 6;
    public static final int VOUCHER = 7;

    private StringBuilder barcodeSB;
    private int returnCode = NORMAL;
    private Boolean validCode = true;

//    private DataLogicCustomers dlCustomers;
    private final StringBuilder msrRegex = new StringBuilder("^[");
    private final StringBuilder cardSchemeRegex = new StringBuilder("^");
    private final StringBuilder prefixRegex = new StringBuilder("^[");
    private final String customerRegex = "^[Cc][0-9]*$";
    private final String giftVoucherRegex = "^[0-9][0-9][vV]*$";
    private final String pickupRegex = "^[Pp][a-zA-Z0-9]*$";
    private HashMap<String, Integer> cardTypes = new HashMap();
    private Boolean eof = false;
    private Iterator it;
    private String barcode;

    public Barcode(String barcode) {
        this.barcode = barcode.toUpperCase();
        
//        dlCustomers = new DataLogicCustomers();
//        dlCustomers.init(SessionFactory.getInstance().getSession());

        barcodeSB = new StringBuilder(barcode);

        if (barcode.length() == 0) {
            returnCode = INVALID;
            validCode = false;
            return;
        }

        if ((int) barcodeSB.charAt(barcodeSB.length() - 1) == 255) {
            barcodeSB.deleteCharAt(barcodeSB.length() - 1);
            eof = true;
        }

        msrRegex.append(SystemProperty.MAGNETICLEADING);
        msrRegex.append("][0-9]*[");
        msrRegex.append(SystemProperty.MAGNETICTRAILING);
        msrRegex.append("]$");

        cardSchemeRegex.append("[0-9]*$");

        prefixRegex.append("]*$");

        //Build up card type list
        cardTypes.put(SystemProperty.LOYALTYSTART, LOYALTYCARD);
        cardTypes.put(SystemProperty.GIFTCARDSTART, GIFTCARD);
        it = cardTypes.entrySet().iterator();

        if (Pattern.matches(customerRegex.toString(), barcodeSB)) {
//            if (LoyaltyDataLogic.customerHasLoyaltyCard(barcodeSB.toString()) & LoyaltyDataLogic.isCardAvailable(barcodeSB.toString())) {
//                returnCode = CUSTOMERWITHLOYALTY;
//            } else {
//                returnCode = CUSTOMER;
//            }
            validCode = true;
            return;
        }

        if (Pattern.matches(pickupRegex.toString(), barcodeSB)) {
            returnCode = PICKUPBARCODE;
            validCode = true;
            return;
        }

        //Check if this comes from MSR read
        if (Pattern.matches(msrRegex.toString(), barcodeSB)) {
            barcodeSB.deleteCharAt(0);
            barcodeSB.deleteCharAt(barcodeSB.length() - 1);
            while (it.hasNext()) {
                Map.Entry pair = (Map.Entry) it.next();
                if (checkGiftCard(barcodeSB, (String) pair.getKey())) {
                    returnCode = (Integer) pair.getValue();
                    validCode = true;
                    return;
                }
                it.remove();
            }
            return;
        }

        //Check for card scheme regex match
        if (Pattern.matches(cardSchemeRegex.toString(), barcodeSB)) {
            while (it.hasNext()) {
                Map.Entry pair = (Map.Entry) it.next();
                if (checkGiftCard(barcodeSB, (String) pair.getKey())) {
                    returnCode = (Integer) pair.getValue();
                    validCode = true;
                    return;
                }
                it.remove();
            }
          //  return;
        }

        //Check if number is card scheme
        while (it.hasNext()) {
            Map.Entry pair = (Map.Entry) it.next();
            if (checkGiftCard(barcodeSB, (String) pair.getKey())) {
                returnCode = (Integer) pair.getValue();
                validCode = true;
                return;
            }
            it.remove();
        }

                //check if this is alternative customer ID
//        if (dlCustomers.customerExists(barcode)) {
//            returnCode = CUSTOMER;
//            validCode = true;
//            return;
//        }
        
        //check if the barcode is in the loyalty card table, this allows reads from mifare 1k cards etc
//        if (LoyaltyDataLogic.isCardPresent(barcode)) {
//            returnCode = LOYALTYCARD;
//            validCode = true;
//            return;
//        }


        validCode = false;
    }

    private Boolean checkGiftCard(StringBuilder stringSB, String startCode) {
        return stringSB.toString().startsWith(startCode);
    }

    public int getBarcodeType() {
        return returnCode;
    }

    public String getBarCode() {
        return barcodeSB.toString();
    }

    public Boolean isValid() {
        return validCode;
    }

    public Boolean isEOF() {
        return eof;
    }

    public Boolean isCustomer() {
    //    return dlCustomers.customerExists(barcode);
    return true;
    }

}
