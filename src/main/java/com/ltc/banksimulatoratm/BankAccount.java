package com.ltc.banksimulatoratm;

import java.util.Objects;

public class BankAccount {

    private String cardNumber;
    private String name;
    private String pin;
    private double balance;
    private boolean isBlocked = false;
    private final Currency currency;

    public BankAccount(String name, String cardNumber, String pin, double balance, Currency currency) {
        this.name = name;
        this.cardNumber = cardNumber;
        this.pin = pin;
        this.balance = balance;
        this.currency = currency;
    }

    public void deposit(double amount) {
        if (amount > 0) {
            this.balance += amount;
        }
        if (amount > 100) {
            this.balance += amount * 0.99;
        }
    }
    public boolean withdraw(double amount) {
        if (amount > 0 && amount <= this.balance) {
            if (amount > 100) {
                this.balance -= amount*1.01;
            }
            else {
                this.balance -= amount;
            }
                return true;
        }
        return false;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BankAccount that = (BankAccount) o;
        return Objects.equals(cardNumber, that.cardNumber);
    }
    @Override
    public int hashCode() {
        return Objects.hash(cardNumber);
    }
    public double getBalance() {
        return this.balance;
    }
    public void setBalance(double balance) {
        this.balance = balance;
    }
    public String getCardNumber() {
        return cardNumber;
    }
    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getPin() {
        return pin;
    }
    public void setPin(String pin) {
        this.pin = pin;
    }
    public Currency getCurrency() { return currency; }
    public double getAznBalance() { return this.balance * this.currency.getAznConversionRate(); }
    public boolean isBlocked() { return isBlocked; }
    public void setBlocked(boolean blocked) { isBlocked = blocked; }

}

