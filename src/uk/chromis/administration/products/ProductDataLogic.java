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
package uk.chromis.administration.products;

import uk.chromis.administration.recipes.RecipeLineInfo;
import java.util.ArrayList;
import java.util.Iterator;
import uk.chromis.administration.dialogs.Dialogs;
import uk.chromis.basic.BasicException;
import uk.chromis.data.loader.*;
import uk.chromis.data.model.Field;
import uk.chromis.data.model.Row;
import uk.chromis.format.Formats;
import java.util.List;
import java.util.UUID;
import javafx.collections.ObservableList;
import javafx.scene.control.TableView;
import org.tinylog.Logger;
import uk.chromis.administration.auxiliary.AuxiliaryTableInfo;
import uk.chromis.administration.recipes.IngredientsTableInfo;
import uk.chromis.administration.suppliers.SuppliedProductInfo;
import uk.chromis.administration.tax.TaxDataLogic;
import uk.chromis.administration.KeyedData;

public class ProductDataLogic {

    protected Session session;
    protected Row productsRow;
    protected Row CategoryRow;
    protected Datas[] stockdiaryDatas;
    protected Datas[] stockAdjustDatas;

    protected StaticSentence productFieldChecks;
    protected StaticSentence categoriesFieldChecks;
    private final SentenceExec updatePricing;
    private final SentenceExec updatePricingInc;

    public ProductDataLogic() {
        session = SessionFactory.getInstance().getSession();

        stockAdjustDatas = new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.DOUBLE,
            Datas.STRING
        };
        stockdiaryDatas = new Datas[]{
            Datas.STRING, // 0 - ID  
            Datas.TIMESTAMP, // 1- Time  
            Datas.INT, // 2 - Reason  
            Datas.STRING, // 3 - Location  
            Datas.STRING, // 4 - Product  
            Datas.STRING, // 5 - Attribute  
            Datas.DOUBLE, // 6 - Units  
            Datas.DOUBLE, // 7 - Price  
            Datas.STRING, // 8 - User  
            Datas.STRING, // 9 - Product Reference  
            Datas.STRING, // 10 - Product Code  
            Datas.STRING, // 11 - Product Name  
            Datas.STRING, // 12 - Attribute set ID  
            Datas.STRING, // 13 - Attribute set inst desc  
            Datas.DOUBLE, // 14 - Units in stock  
            Datas.DOUBLE, // 15 - Stock Security  
            Datas.DOUBLE, // 16 - Stock Maximum  
            Datas.DOUBLE, // 17 - Buy Price  
            Datas.DOUBLE, // 18 - Sell Price 
            Datas.STRING // 19 siteguid    
        };

        productsRow = new Row(
                new Field("id", Datas.STRING, Formats.STRING),
                new Field("reference", Datas.STRING, Formats.STRING), // index 1
                new Field("code", Datas.STRING, Formats.STRING), // index 2
                new Field("codetype", Datas.STRING, Formats.STRING), // index 3
                new Field("name", Datas.STRING, Formats.STRING), // index 4
                new Field("pricebuy", Datas.DOUBLE, Formats.DOUBLE), // index 5
                new Field("pricesell", Datas.DOUBLE, Formats.DOUBLE), // index 6
                new Field("pricesellinc", Datas.DOUBLE, Formats.DOUBLE), // index 7
                new Field("category", Datas.STRING, Formats.STRING), // index 8
                new Field("taxcat", Datas.STRING, Formats.STRING), // index 9
                new Field("attributeset_id", Datas.STRING, Formats.STRING), // index 10
                new Field("iscom", Datas.BOOLEAN, Formats.BOOLEAN), // index 11
                new Field("isscale", Datas.BOOLEAN, Formats.BOOLEAN), // index 12
                new Field("iskitchen", Datas.BOOLEAN, Formats.BOOLEAN), // index 13
                new Field("kitchendescription", Datas.STRING, Formats.STRING), // index 14
                new Field("isservice", Datas.BOOLEAN, Formats.BOOLEAN), // index 15
                new Field("display", Datas.STRING, Formats.STRING), // index 16                
                new Field("attributes", Datas.BYTES, Formats.NULL), // index 17
                new Field("isvprice", Datas.BOOLEAN, Formats.BOOLEAN), // index 18
                new Field("isverpatrib", Datas.BOOLEAN, Formats.BOOLEAN), // index 19
                new Field("warranty", Datas.BOOLEAN, Formats.BOOLEAN), // index 20
                new Field("image", Datas.IMAGE, Formats.NULL), // index 21
                new Field("alias", Datas.STRING, Formats.STRING), // index 22
                new Field("alwaysavailable", Datas.BOOLEAN, Formats.BOOLEAN), // index 23
                new Field("candiscount", Datas.DOUBLE, Formats.DOUBLE), // index 24
                new Field("iscatalog", Datas.BOOLEAN, Formats.BOOLEAN), // index 25 
                new Field("catorder", Datas.INT, Formats.INT), // index 26
                new Field("managestock", Datas.BOOLEAN, Formats.BOOLEAN), // index 27    
                new Field("commission", Datas.DOUBLE, Formats.DOUBLE), // index 28
                new Field("remotedisplay", Datas.BOOLEAN, Formats.BOOLEAN), // index 29
                new Field("averagecost", Datas.DOUBLE, Formats.DOUBLE), // index 30
                new Field("burnvalue", Datas.INT, Formats.INT), // index 31
                new Field("earnvalue", Datas.INT, Formats.INT), // index 32
                new Field("loyaltymultiplier", Datas.DOUBLE, Formats.DOUBLE), // index 33
                new Field("sellunit", Datas.STRING, Formats.STRING), // index 34
                new Field("stockunit", Datas.STRING, Formats.STRING), // index 35
                new Field("buyunit", Datas.STRING, Formats.STRING), // index 36
                new Field("agerestricted", Datas.INT, Formats.INT), // index 37
                new Field("isrecipe", Datas.BOOLEAN, Formats.BOOLEAN), // index 38
                new Field("isingredient", Datas.BOOLEAN, Formats.BOOLEAN), // index 39
                new Field("retired", Datas.BOOLEAN, Formats.BOOLEAN), // index 40
                new Field("auxiliarypermitted", Datas.BOOLEAN, Formats.BOOLEAN), // index 41
                new Field("systemobject", Datas.BOOLEAN, Formats.BOOLEAN), // index 42
                new Field("remoteprinter", Datas.STRING, Formats.STRING), // index 43
                new Field("remotedisplayid", Datas.INT, Formats.INT), // index 44
                new Field("buytax", Datas.STRING, Formats.STRING), // index 45
                new Field("siteguid", Datas.STRING, Formats.STRING) // index 46
        );

        productFieldChecks = new StaticSentence(session, "select "
                + " 'reference', CAST(count(*) as CHAR(5)) "
                + " from products "
                + " where reference = ? "
                + " and id <> ? "
                + " union all "
                + " select "
                + " 'code', CAST(count(*) as CHAR(5)) "
                + " from products "
                + " where code = ? "
                + " and id <> ? "
                + " union all "
                + " select "
                + " 'name', CAST(count(*) as CHAR(5)) "
                + " from products "
                + " where name = ? "
                + " and id <> ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING,
            Datas.STRING
        }), KeyedData.getSerializerRead());

        updatePricing = new StaticSentence(session, "update products set pricesell = ? where id = ?  ",
                new SerializerWriteBasic(new Datas[]{
            Datas.DOUBLE,
            Datas.STRING
        }));

        updatePricingInc = new StaticSentence(session, "update products set pricesellinc = ? where id = ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.DOUBLE,
            Datas.STRING
        }));

    }

    /*
    **
//    ** Here are the new observabale list methods
    **
     */
    public ObservableList<ProductTableInfo> getProductsForTableView(String siteGuid) {
        try {
            return new PreparedSentence(session, "select "
                    + " p.id,"
                    + " reference,"
                    + " code,"
                    + " p.name,"
                    + " alias,"
                    + " c.name,"
                    + " pricesell,"
                    + " pricebuy,"
                    + " pricesellinc,"
                    + " isingredient,"
                    + " iscom, "
                    + " 0"
                    + " from products as p"
                    + " join categories as c on p.category=c.id"
                    + " where retired = false "
                    + " and p.isrecipe = false "
                    // + " and p.category != 'giftcards' "
                    + " and p.category != 'loyaltycards' "
                    + " and p.siteguid = ?"
                    + " order by reference ",
                    SerializerWriteString.INSTANCE,
                    ProductTableInfo.getSerializerRead()).observablelist(siteGuid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public ObservableList<ProductTableInfo> getProductsForAuxiliaryTableViews(String siteGuid) {
        System.out.println("getProductsForAuxiliaryTableView");
        try {
            return new PreparedSentence(session, "select "
                    + " p.id,"
                    + " reference,"
                    + " code,"
                    + " p.name,"
                    + " alias,"
                    + " c.name,"
                    + " pricesell,"
                    + " pricebuy,"
                    + " pricesellinc,"
                    + " isingredient,"
                    + " iscom, "
                    + " (select count(*) from products_com where product = p.id) as used"
                    + " from products as p"
                    + " join categories as c on p.category=c.id"
                    + " where retired = false "
                    //    + " and p.isrecipe = false "
                    + " and p.systemobject = false"
                    + " and p.auxiliarypermitted = true"
                    + " and p.siteguid = ?"
                    + " order by reference ",
                    SerializerWriteString.INSTANCE,
                    ProductTableInfo.getSerializerRead()).observablelist(siteGuid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public ObservableList<ProductTableInfo> getProductsFreeSearch(String searchStr) {
        try {
            return new PreparedSentence(session, "select "
                    + " p.id,"
                    + " reference,"
                    + " code,"
                    + " p.name,"
                    + " alias,"
                    + " c.name,"
                    + " pricesell,"
                    + " pricebuy,"
                    + " pricesellinc,"
                    + " isingredient,"
                    + " iscom, "
                    + " 0"
                    + " from products as p"
                    + " join categories as c on p.category=c.id"
                    + " where "
                    + searchStr,
                    //SerializerWriteString.INSTANCE,
                    null,
                    ProductTableInfo.getSerializerRead()).observablelist();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public ObservableList<ProductTableInfo> getProductsByValueSearch(String searchStr, String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " p.id,"
                    + " reference,"
                    + " code,"
                    + " p.name,"
                    + " alias,"
                    + " c.name,"
                    + " pricesell,"
                    + " pricebuy,"
                    + " pricesellinc,"
                    + " isingredient,"
                    + " iscom,"
                    + " 0"
                    + " from products as p"
                    + " join categories as c on p.category=c.id"
                    + " where "
                    + searchStr
                    + " and retired = false "
                    + " and p.siteguid = ?"
                    + " order by reference ",
                    SerializerWriteString.INSTANCE,
                    ProductTableInfo.getSerializerRead()).observablelist(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public ObservableList<ProductTableInfo> getProductRecipeList(String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " p.id,"
                    + " reference,"
                    + " code,"
                    + " p.name,"
                    + " alias,"
                    + " c.name,"
                    + " pricesell,"
                    + " pricebuy,"
                    + " pricesellinc,"
                    + " isingredient,"
                    + " iscom, "
                    + " 0"
                    + " from products as p"
                    + " join categories as c on p.category=c.id"
                    + " where retired = false "
                    + " and p.siteguid = ? "
                    + " and isrecipe = true "
                    + " order by reference ",
                    SerializerWriteString.INSTANCE,
                    ProductTableInfo.getSerializerRead()).observablelist(siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public ObservableList<AuxiliaryTableInfo> getAuxilaryProductList(String product, String siteGuid) {
        try {
            return new PreparedSentence(session, "select "
                    + " distinct"
                    + " p.id, "
                    + " p.reference, "
                    + " p.name, "
                    + " p.pricesell, "
                    + " p.pricesellinc, "
                    + " ?, "
                    + " p.siteguid, "
                    + " case when "
                    + " (select id FROM products_com where product = ? and product2 = p.id and c.siteguid = ? ) is null then false "
                    + " else "
                    + " true "
                    + " end as assigned "
                    + " from products as p "
                    + " left join products_com as c on p.id=c.product2 "
                    + " where iscom = true and p.siteguid = ? and retired = false"
                    + " order by p.name ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING, Datas.STRING, Datas.STRING}, new int[]{0, 1, 2, 3}),
                    AuxiliaryTableInfo.getSerializerRead()).observablelist(product, product, siteGuid, siteGuid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public ObservableList<AuxiliaryTableInfo> getAllAuxilaryProductList(String siteGuid) {
        try {
            return new PreparedSentence(session, "select "
                    + " distinct"
                    + " p.id, "
                    + " p.reference, "
                    + " p.name, "
                    + " p.pricesell, "
                    + " p.pricesellinc, "
                    + " '', "
                    + " p.siteguid, "
                    + " false "
                    + " from products as p "
                    + " where iscom = true and p.siteguid = ? and retired = false"
                    + " order by p.name ",
                    SerializerWriteString.INSTANCE,
                    AuxiliaryTableInfo.getSerializerRead()).observablelist(siteGuid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public ObservableList<SuppliedProductInfo> getSuppliedProductsByValueSearch(String searchStr, String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " p.id,"
                    + " reference,"
                    + " code,"
                    + " p.name,"
                    + " alias,"
                    + " c.name,"
                    + " pricesell,"
                    + " pricebuy,"
                    + " pricesellinc,"
                    + " isingredient,"
                    + " iscom"
                    + " from products as p"
                    + " join categories as c on p.category=c.id"
                    + " where "
                    + searchStr
                    + " and retired = false "
                    + " and p.siteguid = ?"
                    + " order by reference ",
                    SerializerWriteString.INSTANCE,
                    SuppliedProductInfo.getSerializerRead()).observablelist(searchStr);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public ObservableList<StockLevelInfo> getProductLevelsList(String product, String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " l.id as level_id, "
                    + " lc.id as location_id, "
                    + " lc.name as location_name,  "
                    + " s.product, "
                    + " s.units, "
                    + " l.stocksecurity, "
                    + " l.stockmaximum, "
                    + " s.siteguid "
                    + " from stockcurrent as s "
                    + " inner join stocklevel as l on (s.product=l.product and s.location = l.location) "
                    + " inner join products as p on s.product =p.id "
                    + " JOIN locations AS lc ON lc.id=l.location "
                    + " where s.product = ? "
                    + " and l.siteguid = ? ",
                   // + " group by l.id, s.product ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING}, new int[]{0, 1}),
                    StockLevelInfo.getSerializerRead()).observablelist(product, siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public List<BarcodeInfo> getProductBarcodes(String product) {
        try {
            return new PreparedSentence(session, "select "
                    + " b.id,"
                    + " b.productid,"
                    + " b.barcode,"
                    + " b.sellingqty,"
                    + " u.id as uomid,"
                    + " u.uomfactor,"
                    + " u.uomdescription"
                    + " from barcodes as b"
                    + " join uom as u on u.id = b.uomid"
                    + " where b.productid = ? and b.id != b.productid ",
                    SerializerWriteString.INSTANCE,
                    BarcodeInfo.getSerializerRead()).list(product);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get get barcodes error error");
        }
        return null;
    }

    public List<RecipeLineInfo> getrecipeLines(String product, String siteguid) {
        try {
            return new PreparedSentence(session, "select "
                    + " id,"
                    + " product,"
                    + " ingredient, "
                    + " quantity, "
                    + " siteguid "
                    + " from recipe_ingredients "
                    + " where product = ? and siteguid = ? ",
                    //SerializerWriteString.INSTANCE,
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING}, new int[]{0, 1}),
                    RecipeLineInfo.getSerializerRead()).list(product, siteguid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get get recipe line error");
        }
        return null;
    }

    public List<ProductSupplierInfo> getProductSuppliers(String product) {
        try {
            return new PreparedSentence(session, "select "
                    + " p.id,"
                    + " p.productid,"
                    + " p.supplierid,"
                    + " s.suppliername,"
                    + " p.stockcode,"
                    + " u.id as uomid,"
                    + " u.uomfactor,"
                    + " u.uomdescription, "
                    + " p.packcost, "
                    + " p.taxrate "
                    + " from productsuppliers  as p"
                    + " join suppliers as s on p.supplierid=s.id"
                    + " join uom as u on u.id=p.uomid"
                    + " where productid = ? ",
                    SerializerWriteString.INSTANCE,
                    ProductSupplierInfo.getSerializerRead()).list(product);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get search Product error");
        }
        return null;
    }

    //Used by Recipe Controller
    public List<KeyedData> getAllIngredients(String id) {
        try {
            return new PreparedSentence(session, "select "
                    + " id, concat(name,  ' - ',  reference)"
                    + " from products"
                    + " where isingredient = true "
                    + " and siteguid =?  and retired = false"
                    + " order by name ",
                    SerializerWriteString.INSTANCE,
                    KeyedData.getSerializerRead()).list(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list error");
        }
        return null;
    }

    //Used by Product Pricing Controller
    public List<ProductInfo> getProductsOnly(String siteGuid) {
        try {
            return new PreparedSentence(session, "select "
                    + ProductData.getFieldList()
                    + " from products "
                    + " where siteguid = ? "
                    + " and isrecipe = false  and retired = false"
                    + " order by reference ",
                    SerializerWriteString.INSTANCE,
                    ProductInfo.getSerializerRead()).list(siteGuid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public List<ProductInfo> getProductsByTax(String tax) {
        try {
            return new PreparedSentence(session, "select "
                    + ProductData.getFieldList()
                    + " from products "
                    + " where taxcat = ? ",
                    SerializerWriteString.INSTANCE,
                    ProductInfo.getSerializerRead()).list(tax);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    public final void updatePricing(String product, Double price) {
        try {
            updatePricing.exec(new Object[]{price, product});
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Updatepring save error");
        }
    }

    public final void updatePricingInc(String product, Double price) {
        try {
            updatePricingInc.exec(new Object[]{price, product});
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Updatepring save error");
        }
    }

    //Used by Product Pricing Controller
    public List<ProductInfo> getNonSystemProductsOnly(String siteGuid) {
        try {
            return new PreparedSentence(session, "select "
                    + ProductData.getFieldList()
                    + " from products "
                    + " where siteguid = ? "
                    + " and (isrecipe = false "
                    + " and systemobject = false)  and retired = false "
                    // + " or id='DefaultProduct' "
                    + " order by reference ",
                    SerializerWriteString.INSTANCE,
                    ProductInfo.getSerializerRead()).list(siteGuid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list Error");
        }
        return null;
    }

    //used by multiple controllers
    public ProductInfo getProduct(String id) {
        try {
            return (ProductInfo) new StaticSentence(session, "select "
                    + ProductData.getFieldList()
                    + " from products where id = ?  and retired = false",
                    SerializerWriteString.INSTANCE,
                    ProductInfo.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product error");
        }
        return null;
    }

    public List<String> getBarcodesForProduct(String productid) {
        try {
            return new PreparedSentence(session, "select "
                    + " id "
                    + " from barcodes where productid = ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadString.INSTANCE).list(productid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get list error");
        }
        return null;
    }

    public List<String> getSuppliersForProduct(String productid) {
        try {
            return new PreparedSentence(session, "select "
                    + " id "
                    + " from productsuppliers where productid = ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadString.INSTANCE).list(productid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get list error");
        }
        return null;
    }

    public List<String> getLevelsForProduct(String productid) {
        try {
            return new PreparedSentence(session, "select "
                    + " id "
                    + " from stocklevel where product = ? ",
                    SerializerWriteString.INSTANCE,
                    SerializerReadString.INSTANCE).list(productid);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get list error");
        }
        return null;
    }

//    public final SentenceExec productImportInsert() {
//        return new SentenceExecTransaction(session) {
//            @Override
//            public int execInTransaction(Object params) throws BasicException {
//                Object[] values = (Object[]) params;
//                int i = new PreparedSentence(session, "insert into products ("
//                        + getProductFieldList("")
//                        + ") values ("
//                        + getProductFieldValues()
//                        + ")",
//                        new SerializerWriteBasicExt(productsRow.getDatas(), getProductIndexInsert())).exec(params);
//                return i;
//            }
//        ;
//    }
//
//    ;
//    }
    public void productImportInsert(Object params) throws BasicException {
        Transaction t = new Transaction(session) {
            @Override
            public Object transact() throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into products ("
                        + getProductFieldList("")
                        + ") values ("
                        + getProductFieldValues()
                        + ")",
                        new SerializerWriteBasicExt(productsRow.getDatas(), getProductIndexInsert())).exec(values);

                i = new PreparedSentence(session, "insert into barcodes (id, productid, barcode, sellingqty, uomid, uomfactor, description)"
                        + "  values (?, ?, ?, ?, ?, ?, ?) ",
                        new SerializerWriteBasicExt(
                                new Datas[]{Datas.STRING, Datas.STRING, Datas.STRING, Datas.DOUBLE, Datas.STRING, Datas.DOUBLE, Datas.STRING},
                                new int[]{0, 1, 2, 3, 4, 5, 6})).exec(
                        new Object[]{UUID.randomUUID().toString(), values[0], values[2], 1.00, "000-each", 1.00, values[4]});
                return null;
            }
        };

        t.execute();

    }

//        
//    
//       Transaction t = new Transaction(s) {
//            @Override
//            public Object transact() throws BasicException {
//                // update the inventory
//                Date date = new Date();
//                for (int i = 0; i < ticket.getLinesCount(); i++) {
//                    if (ticket.getLine(i).getProductID() != null
//                            && ticket.getLine(i).getManageStock() == true) {
//
//                        processStockDiaryInsert().exec(new Object[]{
//                            date,
//                            ticket.getLine(i).getMultiply() >= 0.0
//                            ? MovementReason.IN_REFUND.getKey()
//                            : MovementReason.OUT_SALE.getKey(),
//                            location,
//                            ticket.getLine(i).getProductID(),
//                            //  ticket.getLine(i).getProductAttSetInstId(),
//                            ticket.getLine(i).getMultiply(),
//                            ticket.getLine(i).getAverageCost(),
//                            ticket.getLine(i).getSoldPriceExe(),
//                            ticket.getLine(i).getPrice(),
//                            ticket.getUser().getName(),
//                            getSiteGUID(),
//                            ticket.getLine(i).isRecipe()
//                        });
//                    }
//                }
//
//                // update customer debts
//                for (PaymentInfo p : ticket.getPayments()) {
//                    if ("debt".equals(p.getName()) || "debtpaid".equals(p.getName())) {
//
//                        // udate customer fields...
//                        ticket.getCustomer().updateCurDebt(-p.getTotal(), ticket.getDate());
//
//                        // save customer fields...
//                        getDebtUpdate().exec(new DataParams() {
//                            @Override
//                            public void writeValues() throws BasicException {
//                                setDouble(1, ticket.getCustomer().getCurrentDebt());
//                                setTimestamp(2, ticket.getCustomer().getCurDate());
//                                setString(3, ticket.getCustomer().getId());
//                            }
//                        });
//                    }
//                }
//
//                // and delete the receipt
//                new StaticSentence(s, "delete from taxlines where receipt = ?", SerializerWriteString.INSTANCE).exec(ticket.getId());
//                new StaticSentence(s, "delete from payments where receipt = ?", SerializerWriteString.INSTANCE).exec(ticket.getId());
//                new StaticSentence(s, "delete from ticketlines where ticket = ?", SerializerWriteString.INSTANCE).exec(ticket.getId());
//                new StaticSentence(s, "delete from tickets where id = ?", SerializerWriteString.INSTANCE).exec(ticket.getId());
//                new StaticSentence(s, "delete from receipts where id = ?", SerializerWriteString.INSTANCE).exec(ticket.getId());
//                return null;
//            }
//        };
//        t.execute();
//    
    public final SentenceExec createStockRecord() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into stockcurrent ("
                        + " location, "
                        + " product, "
                        + " units, "
                        + " siteguid "
                        + ") values (?, ?, 0.0, ?)",
                        new SerializerWriteBasic(new Datas[]{
                    Datas.STRING,
                    Datas.STRING,
                    Datas.STRING})).exec(values[0], values[1], values[2]);
                return i;
            }
        ;
    }

    ;
    }
    
    public final SentenceExec productImportUpdate() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "update products set "
                        + getProductFieldUpdate("")
                        + " where id = ? and siteguid = ? ",
                        new SerializerWriteBasicExt(productsRow.getDatas(), getProductIndexUpdate())).exec(params);
                return i;
            }
        };
    }

    public final SentenceExec productInsert() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into products ("
                        + getProductFieldList("")
                        + ") values ("
                        + getProductFieldValues()
                        + ")",
                        new SerializerWriteBasicExt(productsRow.getDatas(), getProductIndexInsert())).exec(params);

                new PreparedSentence(session, "insert into stockcurrent (location, product, units, siteguid) values ('MainStore', ?, 0.0, ?)",
                        new SerializerWriteBasicExt(productsRow.getDatas(), new int[]{ProductData.INDEX_ID, ProductData.INDEX_SITEGUID})).exec(params);

                TableView barcodes = (TableView) values[ProductData.INDEX_TABLEVIEWBARCODES];
                TableView suppliers = (TableView) values[ProductData.INDEX_TABLEVIEWSUPPLIERS];
                TableView stockLevels = (TableView) values[ProductData.INDEX_STOCKLEVELS];
                List<TierPricing> prices = (List<TierPricing>) values[ProductData.INDEX_PRICING];

                try {
                    new PreparedSentence(session, "insert into tierpricing (productid, "
                            + " tier1_qty, tier1_sellpriceinc, tier1_sellprice,"
                            + " tier2_qty, tier2_sellpriceinc, tier2_sellprice,"
                            + " tier3_qty, tier3_sellpriceinc, tier3_sellprice,"
                            + " tier4_qty, tier4_sellpriceinc, tier4_sellprice,"
                            + " tier5_qty, tier5_sellpriceinc, tier5_sellprice, "
                            + " siteguid) "
                            + "values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ",
                            new SerializerWriteBasic(new Datas[]{
                        Datas.STRING,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.STRING
                    })).exec(values[ProductData.INDEX_ID],
                            prices.get(0).getTierQty(), prices.get(0).getTierPriceInc(), prices.get(0).getTierPrice(),
                            prices.get(1).getTierQty(), prices.get(1).getTierPriceInc(), prices.get(1).getTierPrice(),
                            prices.get(2).getTierQty(), prices.get(2).getTierPriceInc(), prices.get(2).getTierPrice(),
                            prices.get(3).getTierQty(), prices.get(3).getTierPriceInc(), prices.get(3).getTierPrice(),
                            prices.get(4).getTierQty(), prices.get(4).getTierPriceInc(), prices.get(4).getTierPrice(),
                            values[ProductData.INDEX_SITEGUID]);
                } catch (BasicException ex) {
                    Logger.error(ex);
                }

                try {
                    new PreparedSentence(session, "insert into barcodes (id, productid, barcode, sellingqty, uomid, uomfactor, description, siteguid) values (?, ?, ?, ?, ?, ?, ?, ?)  ",
                            new SerializerWriteBasic(new Datas[]{
                        Datas.STRING,
                        Datas.STRING,
                        Datas.STRING,
                        Datas.DOUBLE,
                        Datas.STRING,
                        Datas.DOUBLE,
                        Datas.STRING,
                        Datas.STRING
                    })).exec((String) values[0], (String) values[0], values[ProductData.INDEX_CODE].toString(), 1.00, "000-each", 1.00,
                            values[ProductData.INDEX_NAME].toString(), values[ProductData.INDEX_SITEGUID]);
                } catch (BasicException ex) {
                    Logger.error(ex);
                }

                barcodes.getItems().forEach(b -> {
                    try {
                        BarcodeInfo barcode = (BarcodeInfo) b;
                        new PreparedSentence(session, "insert into barcodes (id, productid, barcode, sellingqty, uomid, uomfactor, description, siteguid) values (?, ?, ?, ?, ?, ?, ?, ?)  ",
                                new SerializerWriteBasic(new Datas[]{
                            Datas.STRING,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.DOUBLE,
                            Datas.STRING,
                            Datas.DOUBLE,
                            Datas.STRING,
                            Datas.STRING
                        })).exec(barcode.getId(), (String) values[0], barcode.getBarcode(), barcode.getSellQty(), barcode.getUomid(),
                                barcode.getUomfactor(), null, values[ProductData.INDEX_SITEGUID]);
                    } catch (BasicException ex) {
                        Logger.error(ex);
                    }
                });

                stockLevels.getItems().forEach(l -> {
                    try {
                        StockLevelInfo level = (StockLevelInfo) l;
                        new PreparedSentence(session, "insert into stocklevel (id, location, product, stocksecurity, stockmaximum, siteguid) values (?, ?, ?, ?, ?, ?)  ",
                                new SerializerWriteBasic(new Datas[]{
                            Datas.STRING,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.DOUBLE,
                            Datas.DOUBLE,
                            Datas.STRING
                        })).exec((String) level.getId(), (String) level.getLocationId(), (String) values[0], (Double) level.getMinimum(), (Double) level.getMaximum(), (String) level.getSiteguid());
                    } catch (BasicException ex) {
                        Logger.error(ex);
                    }
                });

                TaxDataLogic taxDataLogic = new TaxDataLogic();
                suppliers.getItems().forEach(b -> {
                    try {
                        ProductSupplierInfo supplier = (ProductSupplierInfo) b;
                        new PreparedSentence(session, "insert into productsuppliers (id, productid, supplierid, stockcode, uomid, packcost, taxrate) values (?, ?, ?, ?, ?, ?, ?)  ",
                                new SerializerWriteBasic(new Datas[]{
                            Datas.STRING,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.DOUBLE,
                            Datas.DOUBLE
                        })).exec(supplier.getId(), (String) values[0], supplier.getSupplierId(), supplier.getSupplierCode(), supplier.getUomId(),
                                supplier.getPackCost(), taxDataLogic.getTaxRate((String) values[ProductData.INDEX_BUYTAX]));
                    } catch (BasicException ex) {
                        Logger.error(ex);
                    }
                });
                return i;
            }
        };
    }

    public final SentenceExec productUpdate() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "update products set "
                        + getProductFieldUpdate("")
                        + " where id = ? and siteguid = ? ",
                        new SerializerWriteBasicExt(productsRow.getDatas(), getProductIndexUpdate())).exec(params);

                TableView barcodes = (TableView) values[ProductData.INDEX_TABLEVIEWBARCODES];
                TableView suppliers = (TableView) values[ProductData.INDEX_TABLEVIEWSUPPLIERS];
                TableView stockLevels = (TableView) values[ProductData.INDEX_STOCKLEVELS];

                List<String> barcodeList = getBarcodesForProduct((String) values[ProductData.INDEX_ID]);
                List<String> supplierList = getSuppliersForProduct((String) values[ProductData.INDEX_ID]);
                List<String> levelsList = getLevelsForProduct((String) values[ProductData.INDEX_ID]);

                List<TierPricing> prices = (List<TierPricing>) values[ProductData.INDEX_PRICING];

                try {
                    new PreparedSentence(session, "replace into tierpricing (productid, "
                            + " tier1_qty, tier1_sellpriceinc, tier1_sellprice,"
                            + " tier2_qty, tier2_sellpriceinc, tier2_sellprice,"
                            + " tier3_qty, tier3_sellpriceinc, tier3_sellprice,"
                            + " tier4_qty, tier4_sellpriceinc, tier4_sellprice,"
                            + " tier5_qty, tier5_sellpriceinc, tier5_sellprice,"
                            + " siteguid) "
                            + "values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ",
                            new SerializerWriteBasic(new Datas[]{
                        Datas.STRING,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.STRING
                    })).exec(values[ProductData.INDEX_ID],
                            prices.get(0).getTierQty(), prices.get(0).getTierPriceInc(), prices.get(0).getTierPrice(),
                            prices.get(1).getTierQty(), prices.get(1).getTierPriceInc(), prices.get(1).getTierPrice(),
                            prices.get(2).getTierQty(), prices.get(2).getTierPriceInc(), prices.get(2).getTierPrice(),
                            prices.get(3).getTierQty(), prices.get(3).getTierPriceInc(), prices.get(3).getTierPrice(),
                            prices.get(4).getTierQty(), prices.get(4).getTierPriceInc(), prices.get(4).getTierPrice(),
                            values[ProductData.INDEX_SITEGUID]);
                } catch (BasicException ex) {
                    Logger.error(ex);
                }

                try {
                    new PreparedSentence(session, "replace into barcodes (id, productid, barcode, sellingqty, uomid, uomfactor, description) values (?, ?, ?, ?, ?, ?, ?)  ",
                            new SerializerWriteBasic(new Datas[]{
                        Datas.STRING,
                        Datas.STRING,
                        Datas.STRING,
                        Datas.DOUBLE,
                        Datas.STRING,
                        Datas.DOUBLE,
                        Datas.STRING
                    })).exec((String) values[0], (String) values[0], values[ProductData.INDEX_CODE].toString(), 1.00, "000-each", 1.00, values[ProductData.INDEX_NAME].toString());
                } catch (BasicException ex) {
                    Logger.error(ex);
                }

                barcodes.getItems().forEach(b -> {
                    try {
                        BarcodeInfo barcode = (BarcodeInfo) b;
                        barcodeList.remove(barcode.getId());
                        new PreparedSentence(session, "replace into barcodes (id, productid, barcode, sellingqty, uomid, uomfactor, description) values (?, ?, ?, ?, ?, ?, ?)  ",
                                new SerializerWriteBasic(new Datas[]{
                            Datas.STRING,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.DOUBLE,
                            Datas.STRING,
                            Datas.DOUBLE,
                            Datas.STRING
                        })).exec(barcode.getId(), (String) values[0], barcode.getBarcode(), barcode.getSellQty(), barcode.getUomid(), barcode.getUomfactor(), null);
                    } catch (BasicException ex) {
                        Logger.error(ex);
                    }
                });

                for (String b : barcodeList) {
                    new StaticSentence(session, "delete from barcodes where id = ? and (id != productid) ", SerializerWriteString.INSTANCE).exec(b);
                }

                if (!(Boolean) values[ProductData.INDEX_MANAGESTOCK]) {
                    new StaticSentence(session, "update stockcurrent set units = 0.00  where product = ? and siteguid = ? ",
                            new SerializerWriteBasic(new Datas[]{
                        Datas.STRING,
                        Datas.STRING})).exec((String) values[0], (String) values[ProductData.INDEX_SITEGUID]);
                }

                new StaticSentence(session, "delete from stocklevel where product = ? and siteguid = ? ",
                        new SerializerWriteBasic(new Datas[]{
                    Datas.STRING,
                    Datas.STRING})).exec((String) values[0], (String) values[ProductData.INDEX_SITEGUID]);

                if ((Boolean) values[ProductData.INDEX_MANAGESTOCK]) {
                    stockLevels.getItems().forEach(l -> {
                        try {
                            StockLevelInfo level = (StockLevelInfo) l;
                            new PreparedSentence(session, "replace into stockcurrent (location, product, units, siteguid) values (?, ?, ?, ?)  ",
                                    new SerializerWriteBasic(new Datas[]{
                                Datas.STRING,
                                Datas.STRING,
                                Datas.DOUBLE,
                                Datas.STRING
                            })).exec((String) level.getLocationId(), (String) values[0], (Double) level.getCurrent(), level.getSiteguid());

                            new PreparedSentence(session, "replace into stocklevel (id, location, product, stocksecurity, stockmaximum, siteguid) values (?, ?, ?, ?, ?, ?)  ",
                                    new SerializerWriteBasic(new Datas[]{
                                Datas.STRING,
                                Datas.STRING,
                                Datas.STRING,
                                Datas.DOUBLE,
                                Datas.DOUBLE,
                                Datas.STRING
                            })).exec((String) level.getId(), (String) level.getLocationId(), (String) values[0], (Double) level.getMinimum(), (Double) level.getMaximum(), (String) level.getSiteguid());
                        } catch (BasicException ex) {
                            Logger.error(ex);
                        }
                    });
                }

                TaxDataLogic taxDataLogic = new TaxDataLogic();
                suppliers.getItems().forEach(b -> {
                    try {
                        ProductSupplierInfo supplier = (ProductSupplierInfo) b;
                        supplierList.remove(supplier.getId());
                        new PreparedSentence(session, "replace into productsuppliers (id, productid, supplierid, stockcode, uomid, packcost, taxrate) values (?, ?, ?, ?, ?, ?, ?)  ",
                                new SerializerWriteBasic(new Datas[]{
                            Datas.STRING,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.DOUBLE,
                            Datas.DOUBLE
                        })).exec(supplier.getId(), (String) values[0], supplier.getSupplierId(), supplier.getSupplierCode(), supplier.getUomId(),
                                supplier.getPackCost(), taxDataLogic.getTaxRate((String) values[ProductData.INDEX_BUYTAX]));
                    } catch (BasicException ex) {
                        Logger.error(ex);
                    }
                });

                for (String b : supplierList) {
                    new StaticSentence(session, "delete from productsuppliers where id = ?", SerializerWriteString.INSTANCE).exec(b);
                }
                return i;
            }
        };
    }

    public final SentenceExec productTaxUpdate() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "Insert into sql_tasks ("
                        + " id, sql_execution, effectivedate)"
                        + " values (?, ?, ?)",
                        new SerializerWriteBasic(new Datas[]{
                    Datas.STRING, Datas.STRING, Datas.TIMESTAMP
                })).exec(params);

                return i;
            }
        };
    }

    public final SentenceExec productPricingUpdate() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "Insert into product_pricingchange ("
                        + " id,  pricebuy, pricesell, pricesellinc, taxcat, effectivedate, siteguid)"
                        + " values (?, ?, ?, ?, ?, ?, ?)",
                        new SerializerWriteBasic(new Datas[]{
                    Datas.STRING, Datas.DOUBLE,
                    Datas.DOUBLE, Datas.DOUBLE,
                    Datas.STRING, Datas.TIMESTAMP,
                    Datas.STRING
                })).exec(params);

                List<TierPricing> prices = (List<TierPricing>) values[7];

                try {
                    new PreparedSentence(session, "insert into tierpricingchange (productid, "
                            + " tier1_qty, tier1_sellpriceinc, tier1_sellprice,"
                            + " tier2_qty, tier2_sellpriceinc, tier2_sellprice,"
                            + " tier3_qty, tier3_sellpriceinc, tier3_sellprice,"
                            + " tier4_qty, tier4_sellpriceinc, tier4_sellprice,"
                            + " tier5_qty, tier5_sellpriceinc, tier5_sellprice, "
                            + " siteguid) "
                            + " values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ",
                            new SerializerWriteBasic(new Datas[]{
                        Datas.STRING,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.STRING
                    })).exec(values[0],
                            prices.get(0).getTierQty(), prices.get(0).getTierPriceInc(), prices.get(0).getTierPrice(),
                            prices.get(1).getTierQty(), prices.get(1).getTierPriceInc(), prices.get(1).getTierPrice(),
                            prices.get(2).getTierQty(), prices.get(2).getTierPriceInc(), prices.get(2).getTierPrice(),
                            prices.get(3).getTierQty(), prices.get(3).getTierPriceInc(), prices.get(3).getTierPrice(),
                            prices.get(4).getTierQty(), prices.get(4).getTierPriceInc(), prices.get(4).getTierPrice(),
                            values[6]);
                } catch (BasicException ex) {
                    Logger.error(ex);
                }
                return i;
            }
        };
    }

    public void runPricingUpdate() throws BasicException {
        new PreparedSentence(session,
                " update products as p "
                + " inner join product_pricingchange as pc on p.id = pc.id "
                + " set p.pricesellinc = pc.pricesellinc, "
                + " p.pricebuy = pc.pricebuy, "
                + " p.pricesell = pc.pricesell, "
                + " p.taxcat = pc.taxcat, "
                + " pc.processed = true "
                + " where p.siteguid = pc.siteguid "
                + " and pc.effectivedate <= now() and pc.processed = false;"
                + " update tierpricing as t "
                + " inner join tierpricingchange as tc on t.productid = tc.productid "
                + " set "
                + " t.tier1_qty = t.tier1_qty, "
                + " t.tier1_sellprice = t.tier1_sellprice, "
                + " t.tier1_sellpriceinc = t.tier1_sellpriceinc, "
                + " t.tier2_qty = t.tier2_qty, "
                + " t.tier2_sellprice = t.tier2_sellprice, "
                + " t.tier2_sellpriceinc = t.tier2_sellpriceinc, "
                + " t.tier3_qty = t.tier3_qty, "
                + " t.tier3_sellprice = t.tier3_sellprice, "
                + " t.tier3_sellpriceinc = t.tier3_sellpriceinc, "
                + " t.tier4_qty = t.tier4_qty, "
                + " t.tier4_sellprice = t.tier4_sellprice, "
                + " t.tier4_sellpriceinc = t.tier4_sellpriceinc, "
                + " t.tier5_qty = t.tier4_qty, "
                + " t.tier5_sellprice = t.tier5_sellprice, "
                + " t.tier5_sellpriceinc = t.tier5_sellpriceinc, "
                + " tc.processed = true "
                + " where t.siteguid = tc.siteguid "
                + " and tc.effectivedate <= now()  and tc.processed = false; "
                + " delete from product_pricingchange where processed = true; "
                + " delete from tierpricingchange where processed = true ").exec();

    }

    public final SentenceExec recipeInsert() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "insert into products ("
                        + getProductFieldList("")
                        + ") values ("
                        + getProductFieldValues()
                        + ")",
                        new SerializerWriteBasicExt(productsRow.getDatas(), getProductIndexInsert())).exec(params);

                new PreparedSentence(session, "insert into stockcurrent (location, product, units, siteguid) values ('MainStore', ?, 0.0, ?)",
                        new SerializerWriteBasicExt(productsRow.getDatas(), new int[]{ProductData.INDEX_ID, ProductData.INDEX_SITEGUID})).exec(params);

                TableView ingredients = (TableView) values[ProductData.INDEX_INGREDIENTS];
                List<TierPricing> prices = (List<TierPricing>) values[ProductData.INDEX_PRICING];

                try {
                    new PreparedSentence(session, "insert into tierpricing (productid, "
                            + " tier1_qty, tier1_sellpriceinc, tier1_sellprice,"
                            + " tier2_qty, tier2_sellpriceinc, tier2_sellprice,"
                            + " tier3_qty, tier3_sellpriceinc, tier3_sellprice,"
                            + " tier4_qty, tier4_sellpriceinc, tier4_sellprice,"
                            + " tier5_qty, tier5_sellpriceinc, tier5_sellprice,"
                            + " siteguid) "
                            + "values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ",
                            new SerializerWriteBasic(new Datas[]{
                        Datas.STRING,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.STRING
                    })).exec(values[ProductData.INDEX_ID],
                            prices.get(0).getTierQty(), prices.get(0).getTierPriceInc(), prices.get(0).getTierPrice(),
                            prices.get(1).getTierQty(), prices.get(1).getTierPriceInc(), prices.get(1).getTierPrice(),
                            prices.get(2).getTierQty(), prices.get(2).getTierPriceInc(), prices.get(2).getTierPrice(),
                            prices.get(3).getTierQty(), prices.get(3).getTierPriceInc(), prices.get(3).getTierPrice(),
                            prices.get(4).getTierQty(), prices.get(4).getTierPriceInc(), prices.get(4).getTierPrice(),
                            values[ProductData.INDEX_SITEGUID]);
                } catch (BasicException ex) {
                    Logger.error(ex);
                }

                try {
                    new PreparedSentence(session, "insert into barcodes (id, productid, barcode, sellingqty, uomid, uomfactor, description) values (?, ?, ?, ?, ?, ?, ?)  ",
                            new SerializerWriteBasic(new Datas[]{
                        Datas.STRING,
                        Datas.STRING,
                        Datas.STRING,
                        Datas.DOUBLE,
                        Datas.STRING,
                        Datas.DOUBLE,
                        Datas.STRING
                    })).exec((String) values[0], (String) values[0], values[ProductData.INDEX_CODE].toString(), 1.00, "000-each", 1.00, values[ProductData.INDEX_NAME].toString());
                } catch (BasicException ex) {
                    Logger.error(ex);
                }

                TaxDataLogic taxDataLogic = new TaxDataLogic();

                Double cost = 0.00;
                new StaticSentence(session, "update products set pricebuy = 0.00 where id = ? and siteguid = ? ",
                        new SerializerWriteBasic(new Datas[]{
                    Datas.STRING,
                    Datas.STRING})
                ).exec((String) values[0], (String) values[ProductData.INDEX_SITEGUID]);

                ingredients.getItems().forEach(b -> {
                    try {
                        IngredientsTableInfo ingredient = (IngredientsTableInfo) b;
                        new PreparedSentence(session, "replace into recipe_ingredients (id, product, ingredient, quantity, siteguid) values (?, ?, ?, ?, ?)  ",
                                new SerializerWriteBasic(new Datas[]{
                            Datas.STRING,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.DOUBLE,
                            Datas.STRING
                        })).exec(ingredient.getId(), (String) values[0], ingredient.getIngredient(), ingredient.getQty(), ingredient.getSiteguid());

                        new PreparedSentence(session, "update products set pricebuy = pricebuy + ?, averagecost = pricebuy  where id = ? and siteguid = ? ",
                                new SerializerWriteBasic(new Datas[]{
                            Datas.DOUBLE,
                            Datas.STRING,
                            Datas.STRING})
                        ).exec(ingredient.getQty() * ingredient.getBuyPrice(),
                                (String) values[0], (String) values[ProductData.INDEX_SITEGUID]);

                    } catch (BasicException ex) {
                        Logger.error(ex);
                    }
                });

                return i;
            }
        };
    }

    public final SentenceExec recipeUpdate() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;
                int i = new PreparedSentence(session, "update products set "
                        + getProductFieldUpdate("")
                        + " where id = ? and siteguid = ? ",
                        new SerializerWriteBasicExt(productsRow.getDatas(), getProductIndexUpdate())).exec(params);

                TableView ingredients = (TableView) values[ProductData.INDEX_INGREDIENTS];
                List<TierPricing> prices = (List<TierPricing>) values[ProductData.INDEX_PRICING];

                try {
                    new PreparedSentence(session, "replace into tierpricing (productid, "
                            + " tier1_qty, tier1_sellpriceinc, tier1_sellprice,"
                            + " tier2_qty, tier2_sellpriceinc, tier2_sellprice,"
                            + " tier3_qty, tier3_sellpriceinc, tier3_sellprice,"
                            + " tier4_qty, tier4_sellpriceinc, tier4_sellprice,"
                            + " tier5_qty, tier5_sellpriceinc, tier5_sellprice,"
                            + " siteguid) "
                            + "values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ",
                            new SerializerWriteBasic(new Datas[]{
                        Datas.STRING,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.INT, Datas.DOUBLE, Datas.DOUBLE,
                        Datas.STRING
                    })).exec(values[ProductData.INDEX_ID],
                            prices.get(0).getTierQty(), prices.get(0).getTierPriceInc(), prices.get(0).getTierPrice(),
                            prices.get(1).getTierQty(), prices.get(1).getTierPriceInc(), prices.get(1).getTierPrice(),
                            prices.get(2).getTierQty(), prices.get(2).getTierPriceInc(), prices.get(2).getTierPrice(),
                            prices.get(3).getTierQty(), prices.get(3).getTierPriceInc(), prices.get(3).getTierPrice(),
                            prices.get(4).getTierQty(), prices.get(4).getTierPriceInc(), prices.get(4).getTierPrice(),
                            values[ProductData.INDEX_SITEGUID]);
                } catch (BasicException ex) {
                    Logger.error(ex);
                }

                try {
                    new PreparedSentence(session, "replace into barcodes (id, productid, barcode, sellingqty, uomid, uomfactor, description) values (?, ?, ?, ?, ?, ?, ?)  ",
                            new SerializerWriteBasic(new Datas[]{
                        Datas.STRING,
                        Datas.STRING,
                        Datas.STRING,
                        Datas.DOUBLE,
                        Datas.STRING,
                        Datas.DOUBLE,
                        Datas.STRING
                    })).exec((String) values[0], (String) values[0], values[ProductData.INDEX_CODE].toString(), 1.00, "000-each", 1.00, values[ProductData.INDEX_NAME].toString());
                } catch (BasicException ex) {
                    Logger.error(ex);
                }

                new StaticSentence(session, "delete from recipe_ingredients where product = ? and siteguid = ? ",
                        new SerializerWriteBasic(new Datas[]{
                    Datas.STRING,
                    Datas.STRING})
                ).exec((String) values[0], (String) values[ProductData.INDEX_SITEGUID]);

                Double cost = 0.00;
                new StaticSentence(session, "update products set pricebuy = 0.00 where id = ? and siteguid = ? ",
                        new SerializerWriteBasic(new Datas[]{
                    Datas.STRING,
                    Datas.STRING})
                ).exec((String) values[0], (String) values[ProductData.INDEX_SITEGUID]);

                ingredients.getItems().forEach(b -> {
                    try {
                        IngredientsTableInfo ingredient = (IngredientsTableInfo) b;

                        new PreparedSentence(session, "replace into recipe_ingredients (id, product, ingredient, quantity, siteguid) values (?, ?, ?, ?, ?)  ",
                                new SerializerWriteBasic(new Datas[]{
                            Datas.STRING,
                            Datas.STRING,
                            Datas.STRING,
                            Datas.DOUBLE,
                            Datas.STRING
                        })).exec(ingredient.getId(), ingredient.getProduct(), ingredient.getIngredient(), ingredient.getQty(), ingredient.getSiteguid());

                        new PreparedSentence(session, "update products set pricebuy = pricebuy + ?, averagecost = pricebuy  where id = ? and siteguid = ? ",
                                new SerializerWriteBasic(new Datas[]{
                            Datas.DOUBLE,
                            Datas.STRING,
                            Datas.STRING})
                        ).exec(ingredient.getQty() * ingredient.getBuyPrice(),
                                (String) values[0], (String) values[ProductData.INDEX_SITEGUID]);
                    } catch (BasicException ex) {
                        Logger.error(ex);
                    }
                });

                TaxDataLogic taxDataLogic = new TaxDataLogic();
                return i;
            }
        };
    }

    public final SentenceExec processAuxiliary() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object params) throws BasicException {
                Object[] values = (Object[]) params;

                TableView auxiliaries = (TableView) values[0];

                int i = 0;

                auxiliaries.getItems().forEach(aux -> {
                    try {
                        AuxiliaryTableInfo auxiliary = (AuxiliaryTableInfo) aux;
                        if (auxiliary.isAssigned()) {
                            new PreparedSentence(session, "insert into products_com (id, product, product2, siteguid) values (?, ?, ?, ?)  ",
                                    new SerializerWriteBasic(new Datas[]{
                                Datas.STRING,
                                Datas.STRING,
                                Datas.STRING,
                                Datas.STRING
                            })).exec(UUID.randomUUID().toString(), auxiliary.getProduct(), auxiliary.getId(), auxiliary.getSiteguid());
                        }
                    } catch (BasicException ex) {
                        Logger.error(ex);
                    }
                });

                return i;
            }
        };
    }

    public void removeAuxiliaries(String product, String siteGuid) throws BasicException {
        new PreparedSentence(session,
                "delete from products_com where product = ? and siteguid = ? ",
                new SerializerWriteBasic(new Datas[]{
            Datas.STRING,
            Datas.STRING
        })).exec(product, siteGuid);
    }

    public final String getUOMDescription(String id) {
        try {
            String record = (String) new StaticSentence(session, "select uomdescription from uom  where id = ? ",
                    SerializerWriteString.INSTANCE, SerializerReadString.INSTANCE).find(id);
            return record;
        } catch (BasicException ex) {
            System.out.println("Error with uom");
        }
        return null;
    }

    public final Double getUomFactor(String id) {
        Double record = 0.00;
        try {
            record = (Double) new StaticSentence(session, "select uomfactor from uom where id = ? ",
                    SerializerWriteString.INSTANCE, SerializerReadDouble.INSTANCE).find(id);
        } catch (BasicException ex) {
            Logger.error(ex);
        }
        return record == null ? 0.00 : record;
    }

    public Boolean barcodeInUse(String barcode) throws BasicException {
        Object record = (Object) new StaticSentence(session, "select count(*) from barcodes where barcode = ? ",
                SerializerWriteString.INSTANCE, SerializerReadInteger.INSTANCE).find(barcode);
        return (Integer) record == 0 ? false : true;

    }

    public List<KeyedData> getIngredients(String id) {
        try {
            return new PreparedSentence(session, "select "
                    + " id, concat(reference,  ' - ',  name)"
                    + " from products"
                    + " where isingredient = true "
                    + " and (id != ? "
                    + " and id not in (select ingredient from recipe_ingredients where  product = ?))  and retired = false"
                    + " order by name ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING}, new int[]{0, 1}),
                    KeyedData.getSerializerRead()).list(id, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list error");
        }
        return null;
    }

    public KeyedData getIngredient(String id) {
        try {
            return (KeyedData) new PreparedSentence(session, "select "
                    + " id, concat(reference,  ' - ',  name)"
                    + " from products"
                    + " where id = ?  and retired = false",
                    SerializerWriteString.INSTANCE,
                    KeyedData.getSerializerRead()).find(id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get Product list error");
        }
        return null;
    }

    public List<KeyedData> getProductName(String productID, String categoryID) {
        String sql;
        if (productID.length() == 0) {
            return null;
        }

        if (categoryID == null || categoryID.length() == 0 || categoryID.equals("**all**")) {
            try {
                return new PreparedSentence(session, "select "
                        + " id, name"
                        + " from products"
                        + " where id != ?  and retired = false"
                        + " order by name ",
                        SerializerWriteString.INSTANCE,
                        KeyedData.getSerializerRead()).list(productID);
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Get Product error");
            }
        } else {
            try {
                return new PreparedSentence(session, "select "
                        + " id, name"
                        + " from products"
                        + " where id != ? "
                        + " and category = ?  and retired = false"
                        + " order by name ",
                        new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING}, new int[]{0, 1}),
                        KeyedData.getSerializerRead()).list(productID, categoryID);
            } catch (BasicException e) {
                Dialogs.errorAlert(e, "Get Product error");
            }
        }

        return null;
    }

    public void removeProduct(String id, String siteGUID) throws BasicException {
        new PreparedSentence(session, "delete from products where id ='"
                + id + "'  and siteguid ='" + siteGUID + "'", null).exec();
    }

    public void removeCategory(String id, String siteGUID) throws BasicException {
        new PreparedSentence(session, "delete from categories where id ='"
                + id + "'  and siteguid ='" + siteGUID + "'", null).exec();
    }

    public void removeStockCurrentIfNoStock(String productID, String siteGUID) throws BasicException {
        new PreparedSentence(session, "delete from stockcurrent where product ='"
                + productID + "'  and siteguid ='" + siteGUID + "' and units = 0 ", null).exec();
    }

    public void removeProductSuppliers(String productID, String siteGUID) throws BasicException {
        new PreparedSentence(session, "delete from productsuppliers where productid ='"
                + productID + "'  and siteguid ='" + siteGUID + "'", null).exec();
    }

    public void removeProductBarcodes(String productID, String siteGUID) throws BasicException {
        new PreparedSentence(session, "delete from barcodes where productid ='"
                + productID + "'  and siteguid ='" + siteGUID + "'", null).exec();
    }

    public void removeTierPricing(String productID, String siteGUID) throws BasicException {
        new PreparedSentence(session, "delete from tierpricing where productid ='"
                + productID + "'  and siteguid ='" + siteGUID + "'", null).exec();
    }

    public void removeRecipeIngredients(String productID, String siteGUID) throws BasicException {
        new PreparedSentence(session, "delete from recipe_ingredients where product ='"
                + productID + "'  and siteguid ='" + siteGUID + "'", null).exec();
    }

    public final ProductInfo getProductInfo(String id) {
        try {
            return (ProductInfo) new PreparedSentence(session, "SELECT "
                    + ProductData.getFieldList()
                    + " from products where id = ? ",
                    SerializerWriteString.INSTANCE,
                    ProductInfo.getSerializerRead()).find(id);

        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get ProductInfo error");
        }
        return null;
    }

    public List<ProductInfo> searchProduct(String searchStr) {
        try {
            return new StaticSentence(session, "select "
                    + ProductData.getFieldList()
                    + " from products "
                    + " where CONCAT_WS(id, reference, code, name, alias) LIKE ? ",
                    SerializerWriteString.INSTANCE,
                    ProductInfo.getSerializerRead()).list(searchStr);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get search Product error");
        }
        return null;
    }

    public List<ProductInfo> searchByValue(String searchStr) {
        try {
            return new StaticSentence(session, "select "
                    + ProductData.getFieldList()
                    + " from products "
                    + " where "
                    + searchStr
                    + "  and retired = false",
                    null,
                    ProductInfo.getSerializerRead()).list();
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get search Product error");
        }
        return null;
    }

    public List<TierPricing> getTierPricing(String product, String siteguid) {
        List<TierPricing> prices = new ArrayList<>();
        try {
            return new PreparedSentence(session, "select "
                    + " tier1_qty, tier1_sellpriceinc, tier1_sellprice,"
                    + " tier2_qty, tier2_sellpriceinc, tier2_sellprice,"
                    + " tier3_qty, tier3_sellpriceinc, tier3_sellprice,"
                    + " tier4_qty, tier4_sellpriceinc, tier4_sellprice,"
                    + " tier5_qty, tier5_sellpriceinc, tier5_sellprice"
                    + " from tierpricing "
                    + " where productid = ? and siteguid = ? ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING}, new int[]{0, 1}),
                    new SerializerRead() {
                @Override
                public Object readValues(DataRead dr) throws BasicException {
                    prices.add(new TierPricing(dr.getInt(1), dr.getDouble(2), dr.getDouble(3)));
                    prices.add(new TierPricing(dr.getInt(4), dr.getDouble(5), dr.getDouble(6)));
                    prices.add(new TierPricing(dr.getInt(7), dr.getDouble(8), dr.getDouble(9)));
                    prices.add(new TierPricing(dr.getInt(10), dr.getDouble(11), dr.getDouble(12)));
                    prices.add(new TierPricing(dr.getInt(13), dr.getDouble(14), dr.getDouble(15)));
                    return prices;
                }
            }).list(product, siteguid);
        } catch (BasicException e) {
            // Dialogs.errorAlert(e, "Get Tier Pricing error");
            System.out.println(e);
        }
        return null;
    }

    public List<KeyedData> getProductFieldChecks(String reference, String code, String name, String id) {//throws BasicException {
        try {
            return productFieldChecks.list(reference, id, code, id, name, id);
        } catch (BasicException e) {
            Dialogs.errorAlert(e, "Get productFieldChecks Data error");
        }
        return null;
    }

    private String getProductFieldList(String prefix) {
        Iterator<String> i = ProductData.getProductTableInsert().iterator();
        StringBuilder fieldList = new StringBuilder();

        while (i.hasNext()) {
            if (prefix != null) {
                fieldList.append(prefix);
                fieldList.append(i.next());
            } else {
                fieldList.append(i.next());
            }
        }
        return fieldList.toString();
    }

    private String getProductFieldValues() {
        Iterator<String> i = ProductData.getProductTableInsert().iterator();
        StringBuilder fieldList = new StringBuilder();

        while (i.hasNext()) {
            fieldList.append("?,");
            i.next();
        }
        fieldList.deleteCharAt(fieldList.length() - 1);
        return fieldList.toString();
    }

    private String getProductFieldUpdate(String prefix) {
        Iterator<String> i = ProductData.getProductTableUpdate().iterator();
        StringBuilder fieldList = new StringBuilder();

        while (i.hasNext()) {
            if (prefix != null) {
                fieldList.append(prefix);
                fieldList.append(i.next());
            } else {
                fieldList.append(i.next());
            }
        }
        return fieldList.toString();
    }

    public Double getProductLocationStockLevel(String product, String location, String siteguid) {
        try {
            Double stock = (Double) new StaticSentence(session,
                    " select units from stockcurrent "
                    + " where product = ? "
                    + " and location = ? "
                    + " and siteguid = ? ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING, Datas.STRING}, new int[]{0, 1, 2}),
                    SerializerReadDouble.INSTANCE).find(product, location, siteguid);

            return (stock != null) ? stock : 0.00;
        } catch (BasicException ex) {
            System.out.println("Error with siteguid");
        }
        return 0.00;
    }

    public Double getProductTotalStockLevel(String product, String siteguid) {
        try {
            Double stock = (Double) new StaticSentence(session,
                    " select sum(units) from stockcurrent "
                    + " where product = ? "
                    + " and siteguid = ? ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING}, new int[]{0, 1}),
                    SerializerReadDouble.INSTANCE).find(product, siteguid);

            return (stock != null) ? stock : 0.00;
        } catch (BasicException ex) {
            System.out.println("Error with siteguid");
        }
        return 0.00;
    }

    public Double getSuppliedUOMQty(String uom, String siteguid) {
        try {
            Double qty = (Double) new StaticSentence(session,
                    " select uomfactor from uom "
                    + " where id = ? "
                    + " and siteguid = ? ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING}, new int[]{0, 1}),
                    SerializerReadDouble.INSTANCE).find(uom, siteguid);

            return (qty != null) ? qty : 0.00;
        } catch (BasicException ex) {
            System.out.println("Error with uom factor");
        }
        return 0.00;
    }

    private String geUOMDescription(String uom, String siteguid) {
        try {
            String description = (String) new StaticSentence(session,
                    " select uomfactor from uomdescription "
                    + " where id = ? "
                    + " and siteguid = ? ",
                    new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING}, new int[]{0, 1}),
                    SerializerReadDouble.INSTANCE).find(uom, siteguid);

            return description;
        } catch (BasicException ex) {
            System.out.println("Error with uom description");
        }
        return "";
    }

    public final SentenceExec stockDiaryInsert() {
        return new SentenceExecTransaction(session) {
            @Override
            public int execInTransaction(Object values) throws BasicException {
                Object[] params = (Object[]) values;

                int i = new PreparedSentence(session,
                        " insert into stockdiary (datenew, reason, location, product, units, cost, price, appuser, siteguid, supplier, reference)"
                        + " values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        new SerializerWriteBasicExt(new Datas[]{
                    Datas.TIMESTAMP, //0  date
                    Datas.INT, //1  reason
                    Datas.STRING, //2  location
                    Datas.STRING, //3  product
                    Datas.DOUBLE, //4  units
                    Datas.DOUBLE, //5  cost
                    Datas.DOUBLE, //6  price
                    Datas.STRING, //7  user
                    Datas.STRING, //8 siteguid 
                    Datas.STRING, //9 supplier
                    Datas.STRING, //10 reference
                }, new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10})).exec(params);

                Double openingStock = (Double) new StaticSentence(session,
                        " select ifnull(sum(units),0.0) from stockcurrent "
                        + " where product = ? and siteguid = ? ",
                        new SerializerWriteBasicExt(new Datas[]{Datas.STRING, Datas.STRING}, new int[]{0, 1}),
                        SerializerReadDouble.INSTANCE).find((String) params[3], (String) params[8]);

                Double average = (Double) new PreparedSentence(session, "select "
                        + " (case when averagecost = 0.00 "
                        + " then pricebuy else averagecost end) as result "
                        + " from products where id = ? ",
                        SerializerWriteString.INSTANCE, SerializerReadDouble.INSTANCE).find((String) params[3]);

                Double newAverage = ((openingStock * average) + ((Double) params[4] * (Double) params[5])) / (openingStock + (Double) params[4]);

                if ((Integer) params[1] == 1 || ((Integer) params[1] == 1000)) {
                    int result = new StaticSentence(session, "update products set averagecost = ?, pricebuy = ?  where id = ? ", new SerializerWriteBasic(new Datas[]{
                        Datas.DOUBLE,
                        Datas.DOUBLE,
                        Datas.STRING
                    })).exec(newAverage, (Double) params[5], (String) params[3]);
                }

                params[5] = (Double) new StaticSentence(session,
                        " select ifnull(units,0.0) + ?  from stockcurrent "
                        + " where location = ? and product = ? and siteguid = ?",
                        new SerializerWriteBasicExt(new Datas[]{Datas.DOUBLE, Datas.STRING, Datas.STRING, Datas.STRING}, new int[]{0, 1, 2, 3}),
                        SerializerReadDouble.INSTANCE).find(params[4], params[2], params[3], params[8]);

                new PreparedSentence(session, "replace into stockcurrent (location, product, units, siteguid) values (?, ?, ?, ?)",
                        new SerializerWriteBasicExt(stockAdjustDatas, new int[]{0, 1, 2, 3})).exec(params[2], params[3], params[5], params[8]);

                return i;
            }
        ;
    }

    ;
}     

    private int[] getProductIndexInsert() {
        return new int[]{
            0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
            11, 12, 13, 14, 15, 16, 17, 18, 19, 20,
            21, 22, 23, 24, 25, 26, 27, 28, 29, 30,
            31, 32, 33, 34, 35, 36, 37, 38, 39, 40,
            41, 42, 43, 44, 45, 46

        };
    }

    private int[] getProductIndexUpdate() {
        return new int[]{
            1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
            11, 12, 13, 14, 15, 16, 17, 18, 19, 20,
            21, 22, 23, 24, 25, 26, 27, 28, 29,
            31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41,
            43, 44, 45, 0, 46
        };
    }

}
