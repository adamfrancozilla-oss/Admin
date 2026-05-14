/*
**    Chromis POS  - Dual Currency Support
**
**    This file is part of Chromis POS Dual Currency Feature
**
**    Copyright (c) 2015-2026 Chromis
**
**    https://www.chromis.co.uk
**
**    Chromis POS is free software: you can redistribute it and/or modify
**    it under the terms of the GNU General Public License as published by
**    the Free Software Foundation, either version 3 of the License, or
**    (at your option) any later version.
*/

package uk.chromis.pos.multicurrency;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * Manages dual currency configuration and exchange rates
 * Supports offline/manually entered exchange rates
 */
public class CurrencyManager {

    private static CurrencyManager instance;
    
    // Primary (Base) currency
    private String primaryCurrency = "USD";
    private String primaryCurrencySymbol = "$";
    
    // Secondary currency
    private String secondaryCurrency = "EUR";
    private String secondaryCurrencySymbol = "€";
    
    // Exchange rate: 1 primary = X secondary
    private BigDecimal exchangeRate = BigDecimal.ONE;
    
    // Toggle for dual currency mode
    private boolean dualCurrencyEnabled = true;
    
    // Rate update tracking
    private long lastRateUpdateTime = System.currentTimeMillis();
    private String lastUpdatedBy = "SYSTEM";
    
    // Manual rates storage
    private Map<String, BigDecimal> manualRates = new HashMap<>();

    private CurrencyManager() {
        initializeDefaults();
    }

    /**
     * Get singleton instance
     */
    public static synchronized CurrencyManager getInstance() {
        if (instance == null) {
            instance = new CurrencyManager();
        }
        return instance;
    }

    /**
     * Initialize with default values
     */
    private void initializeDefaults() {
        // Store common currency pairs
        manualRates.put("USD_EUR", new BigDecimal("0.92"));
        manualRates.put("EUR_USD", new BigDecimal("1.09"));
        manualRates.put("USD_GBP", new BigDecimal("0.79"));
        manualRates.put("GBP_USD", new BigDecimal("1.27"));
        manualRates.put("USD_JPY", new BigDecimal("110.50"));
    }

    /**
     * Set manual exchange rate (offline rate entry)
     * @param fromCurrency Source currency code (e.g., "USD")
     * @param toCurrency Target currency code (e.g., "EUR")
     * @param rate Exchange rate value
     * @param userId User entering the rate
     */
    public void setExchangeRate(String fromCurrency, String toCurrency, 
                                BigDecimal rate, String userId) {
        String key = fromCurrency + "_" + toCurrency;
        manualRates.put(key, rate);
        this.exchangeRate = rate;
        this.lastRateUpdateTime = System.currentTimeMillis();
        this.lastUpdatedBy = userId;
    }

    /**
     * Get exchange rate between two currencies
     * @param fromCurrency Source currency
     * @param toCurrency Target currency
     * @return Exchange rate or null if not found
     */
    public BigDecimal getExchangeRate(String fromCurrency, String toCurrency) {
        String key = fromCurrency + "_" + toCurrency;
        return manualRates.getOrDefault(key, exchangeRate);
    }

    /**
     * Convert amount from one currency to another
     * @param amount Amount to convert
     * @param fromCurrency Source currency
     * @param toCurrency Target currency
     * @return Converted amount
     */
    public BigDecimal convertAmount(BigDecimal amount, String fromCurrency, String toCurrency) {
        if (fromCurrency.equals(toCurrency)) {
            return amount;
        }
        
        BigDecimal rate = getExchangeRate(fromCurrency, toCurrency);
        if (rate == null) {
            throw new IllegalArgumentException(
                "Exchange rate not found for " + fromCurrency + " to " + toCurrency);
        }
        
        return amount.multiply(rate);
    }

    /**
     * Convert to secondary currency
     * @param amountInPrimary Amount in primary currency
     * @return Amount in secondary currency
     */
    public BigDecimal convertToSecondary(BigDecimal amountInPrimary) {
        return convertAmount(amountInPrimary, primaryCurrency, secondaryCurrency);
    }

    /**
     * Convert to primary currency
     * @param amountInSecondary Amount in secondary currency
     * @return Amount in primary currency
     */
    public BigDecimal convertToPrimary(BigDecimal amountInSecondary) {
        return convertAmount(amountInSecondary, secondaryCurrency, primaryCurrency);
    }

    // ============ Getters and Setters ============

    public String getPrimaryCurrency() {
        return primaryCurrency;
    }

    public void setPrimaryCurrency(String currency) {
        this.primaryCurrency = currency;
    }

    public String getPrimaryCurrencySymbol() {
        return primaryCurrencySymbol;
    }

    public void setPrimaryCurrencySymbol(String symbol) {
        this.primaryCurrencySymbol = symbol;
    }

    public String getSecondaryCurrency() {
        return secondaryCurrency;
    }

    public void setSecondaryCurrency(String currency) {
        this.secondaryCurrency = currency;
    }

    public String getSecondaryCurrencySymbol() {
        return secondaryCurrencySymbol;
    }

    public void setSecondaryCurrencySymbol(String symbol) {
        this.secondaryCurrencySymbol = symbol;
    }

    public BigDecimal getCurrentExchangeRate() {
        return exchangeRate;
    }

    public void setCurrentExchangeRate(BigDecimal rate) {
        this.exchangeRate = rate;
    }

    public boolean isDualCurrencyEnabled() {
        return dualCurrencyEnabled;
    }

    public void setDualCurrencyEnabled(boolean enabled) {
        this.dualCurrencyEnabled = enabled;
    }

    public long getLastRateUpdateTime() {
        return lastRateUpdateTime;
    }

    public String getLastUpdatedBy() {
        return lastUpdatedBy;
    }

    public Map<String, BigDecimal> getAllManualRates() {
        return new HashMap<>(manualRates);
    }

    /**
     * Get currency pair display (e.g., "USD / EUR")
     */
    public String getCurrencyPairDisplay() {
        return primaryCurrency + " / " + secondaryCurrency;
    }

    /**
     * Get exchange rate display (e.g., "1 USD = 0.92 EUR")
     */
    public String getExchangeRateDisplay() {
        return "1 " + primaryCurrency + " = " + exchangeRate + " " + secondaryCurrency;
    }
}
