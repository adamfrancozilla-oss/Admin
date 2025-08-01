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
package uk.chromis.administration.reporting;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author John
 */
public class ReportBean {

    private String report;
    private String query;
    private String dateFormat = "";
    private String siteguid = "";
    private String category = "category";
    private String location = "location";
    private String supplier = "suppliername";
    private String currencySymbol;

    private Boolean logo = false;
    private Boolean noImage = false;
    private Boolean stockTake = false;
    private Boolean useSupplier = false;
    private Boolean red = false;

    private final List<String> paramSearch = new ArrayList<>();
    private final List<String> paramDates = new ArrayList<>();

    public void setReport(String report) {
        this.report = report;
    }

    protected String getReport() {
        return report;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public String getQuery() {
        return query;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getCategory() {
        return category;
    }

    public void setAsSupplier(Boolean value) {
        this.useSupplier = value;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        this.supplier = supplier;
    }

    public Boolean useAsSupplier() {
        return useSupplier;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getLocation() {
        return location;
    }

    public String getSiteGuid() {
        return siteguid;
    }

    public void setSiteGuid(String siteguid) {
        this.siteguid = siteguid;
    }

    public void addSearchField(String name) {
        paramSearch.add(name);
    }

    public void addDateParameter(String name) {
        paramDates.add(name);
    }

    public void setDateFormat(String dateFormat) {
        this.dateFormat = dateFormat;
    }

    public List<String> getSearchFields() {
        return paramSearch;
    }

    public List<String> getDateParamaters() {
        return paramDates;
    }

    public String getDateFormat() {
        return dateFormat;
    }

    public void includeLogo(Boolean value) {
        this.logo = value;
    }

    public Boolean addLogo() {
        return logo;
    }

    public void includeNoImage(Boolean value) {
        this.noImage = value;
    }

    public Boolean addNoImage() {
        return noImage;
    }

    public void negativeRed(Boolean red) {
        this.red = red;
    }

    public Boolean useRed() {
        return red;
    }

    public void stockTakeReport(Boolean value) {
        this.stockTake = value;
    }

    public Boolean isStockTakeReport() {
        return stockTake;
    }

    public void setCurrencySymbol(String currencySymbol) {
        this.currencySymbol = currencySymbol;
    }

    public String getCurrencySymbol() {
        return currencySymbol;
    }

}
