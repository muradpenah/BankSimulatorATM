package com.ltc.banksimulatoratm;

public enum AtmOperation {
    DEPOSIT("Pul Daxil Etmə", "Məbləğ"),
    WITHDRAW("Pul Çıxarma", "Məbləğ"),
    TRANSFER("Köçürmə", "Alan Kart, Məbləğ"),
    CHECK_BALANCE("Balans Yoxlama", "PIN"),
    ADD_CARD("Kart Əlavə Et", "Yeni PIN, Başlanğıc Balans, Valyuta"),
    REMOVE_CARD("Kart Sil", "PIN"),
    EXIT("Çıxış", ""),
    BLOCK("Kartı blok et.","Kart nömrəsi");
    private final String description;
    private final String requiredFields; // İstifadəçiyə lazım olan sahələri göstərmək üçün
    AtmOperation(String description, String requiredFields) {
        this.description = description;
        this.requiredFields = requiredFields;
    }
    public String getDescription() {
        return description;
    }
    public String getRequiredFields() {
        return requiredFields;
    }
    @Override
    public String toString() {
        return description;
    }
}
