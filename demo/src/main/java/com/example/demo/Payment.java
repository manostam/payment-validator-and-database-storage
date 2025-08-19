package com.example.demo;

import com.opencsv.bean.CsvBindByName;

public class Payment {

    @CsvBindByName
    private String ACCOUNT_NUMBER;

    @CsvBindByName
    private String DESCRIPTION;

    @CsvBindByName
    private String PAYDATE;

    @CsvBindByName
    private double PAY_AMOUNT;

    @CsvBindByName
    private double BALANCE;

    @CsvBindByName
    private String CURRENCY;

    private double PAY_AMOUNT_CURRENCY;
    private double BALANCE_CURRENCY;
    

    // Getters
    public String getAccountNumber() {
        return ACCOUNT_NUMBER;
    }

    public long getAccountNumberAsNumber() {
    try {
        return Long.parseLong(ACCOUNT_NUMBER); // assuming account numbers fit in a long - okay for 17 digits
    } catch (NumberFormatException e) {
        // handle the error, maybe return 0 or throw a RuntimeException
        throw new IllegalArgumentException("Account number is not numeric or exceeds the predicted length: " + ACCOUNT_NUMBER);
    }
}

    public String getDescription() {
        return DESCRIPTION;
    }

    public String getPaydate() {
        return PAYDATE;
    }

    public double getPayAmount() {
        return PAY_AMOUNT;
    }

    public double getBalance() {
        return BALANCE;
    }

    public String getCurrency() {
        return CURRENCY;
    }

    public double getBalanceCurrency() {
        return BALANCE_CURRENCY;
    }

    public double getPayAmountCurrency() {
        return PAY_AMOUNT_CURRENCY;
    }

    // Setters
    public void setAccountNumber(String accountNumber) {
        this.ACCOUNT_NUMBER = accountNumber;
    }

    public void setDescription(String description) {
        this.DESCRIPTION = description;
    }

    public void setPaydate(String paydate) {
        this.PAYDATE = paydate;
    }

    public void setPayAmount(double payAmount) {
        this.PAY_AMOUNT = payAmount;
    }

    public void setBalance(double balance) {
        this.BALANCE = balance;
    }

    public void setCurrency(String currency) {
        this.CURRENCY = currency;
    }

    public void setBalanceCurrency(double balanceCurrency) {
        this.BALANCE_CURRENCY = balanceCurrency;
    }

    public void setPayAmountCurrency(double payAmountCurrency) {
        this.PAY_AMOUNT_CURRENCY = payAmountCurrency;
    }

    @Override
    public String toString() {
        return "Payment{" +
                "accountNumber='" + ACCOUNT_NUMBER + '\'' +
                ", description='" + DESCRIPTION + '\'' +
                ", paydate='" + PAYDATE + '\'' +
                ", payAmount=" + PAY_AMOUNT +
                ", balance=" + BALANCE +
                ", currency='" + CURRENCY + '\'' +
                '}';
    }

    public void prettyPrint() {
        System.out.println("accountNumber= " + ACCOUNT_NUMBER + 
                            ", paydate= " + PAYDATE + 
                            ", payAmount= " + PAY_AMOUNT + 
                            ", balance= " + BALANCE +
                            ", currency= " + CURRENCY +
                            ", MOD payAmount= " + PAY_AMOUNT_CURRENCY +
                            ", MOD balance= " + BALANCE_CURRENCY);
    }
}
