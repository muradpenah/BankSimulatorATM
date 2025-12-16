package com.ltc.banksimulatoratm;

public enum Currency {
    AZN(1.0, "Azərbaycan Manatı"),
    USD(1.7, "Amerika Dolları"),
    EUR(1.85, "Avro");
    private final double aznConversionRate;
    private final String currencyName;
    Currency(double aznConversionRate, String currencyName) {
        this.aznConversionRate = aznConversionRate;
        this.currencyName = currencyName;
    }
    public double getAznConversionRate() {
        return aznConversionRate;
    }
    public String getCurrencyName() {
        return currencyName;
    }
}

