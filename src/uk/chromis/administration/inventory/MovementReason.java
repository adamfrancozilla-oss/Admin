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


package uk.chromis.administration.inventory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import uk.chromis.administration.KeyedData;
import uk.chromis.pos.forms.LocalResource;

public class MovementReason {

    public static final KeyedData IN_PURCHASE = new KeyedData(+1, LocalResource.getString("msg.stockPurchase"));
    public static final KeyedData IN_REFUND = new KeyedData(+2,  LocalResource.getString("msg.refundeditem"));
    public static final KeyedData IN_MOVEMENT = new KeyedData(+4, "stock.in.movement");
    public static final KeyedData IN_STOCKCHANGE = new KeyedData(+7, "stock.in.stockchange");
    public static final KeyedData IN_DELIVERY = new KeyedData(+9, LocalResource.getString("msg.delivery"));

    public static final KeyedData OUT_SALE_INGREDIENT = new KeyedData(-99, "stock.out.sale");
    public static final KeyedData OUT_SALE = new KeyedData(-1, LocalResource.getString("msg.salesrecord"));
    public static final KeyedData OUT_REFUND = new KeyedData(-2, "stock.out.refund");
    public static final KeyedData OUT_BREAK = new KeyedData(-3, LocalResource.getString("msg.stockBreakages"));
    public static final KeyedData OUT_MOVEMENT = new KeyedData(-4, "stock.out.movement");
    public static final KeyedData OUT_STOCKCHANGE = new KeyedData(-7, "stock.out.stockchange");
    public static final KeyedData OUT_RECIPES = new KeyedData(-8, "stock.out.recipes");
    public static final KeyedData OUT_WASTAGE = new KeyedData(-9, LocalResource.getString("msg.stockWastage"));
    public static final KeyedData OUT_SUPPLIER_RETURN = new KeyedData(-10, LocalResource.getString("msg.supplierReturn"));
    public static final KeyedData OUT_SALE_RECIPE = new KeyedData(-11, LocalResource.getString("msg.recipesale"));
    public static final KeyedData OUT_BUSINESS_USE = new KeyedData(-12, LocalResource.getString("msg.businessuse"));
    public static final KeyedData RECIPE_INGREDIENT = new KeyedData(-99, LocalResource.getString("msg.recipeingredient"));

    public static final KeyedData OUT_TRANSFER = new KeyedData(-1000, LocalResource.getString("msg.stockOutTransfers"));
    public static final KeyedData IN_TRANSFER = new KeyedData(1000, LocalResource.getString("msg.stockInTransfers"));

    public static List<KeyedData> getReasonList(Boolean transfersAllowed) {
        List<KeyedData> reasons = new ArrayList<>();

        reasons.add(IN_PURCHASE);
        reasons.add(OUT_BREAK);
        reasons.add(OUT_BUSINESS_USE);
        reasons.add(OUT_SUPPLIER_RETURN);
        reasons.add(OUT_WASTAGE);

        if (transfersAllowed) {
            reasons.add(IN_TRANSFER);
        }
        return reasons;
    }

    public static String getReason(Integer reason) {
        HashMap<String, String> transfers = new HashMap<>();

        transfers.put(IN_PURCHASE.getId(), IN_PURCHASE.getName());
        transfers.put(OUT_BREAK.getId(), OUT_BREAK.getName());
        transfers.put(OUT_BUSINESS_USE.getId(), OUT_BUSINESS_USE.getName());
        transfers.put(OUT_SUPPLIER_RETURN.getId(), OUT_SUPPLIER_RETURN.getName());
        transfers.put(OUT_WASTAGE.getId(), OUT_WASTAGE.getName());
        transfers.put(OUT_TRANSFER.getId(), OUT_TRANSFER.getName());
        transfers.put(IN_TRANSFER.getId(), IN_TRANSFER.getName());
        transfers.put(IN_DELIVERY.getId(), IN_DELIVERY.getName());
        transfers.put(OUT_SALE_RECIPE.getId(), OUT_SALE_RECIPE.getName());
        transfers.put(RECIPE_INGREDIENT.getId(), RECIPE_INGREDIENT.getName());
        transfers.put(OUT_SALE.getId(), OUT_SALE.getName());
        transfers.put(IN_REFUND.getId(), IN_REFUND.getName());
        

        return transfers.get(String.valueOf(reason));
    }

}
