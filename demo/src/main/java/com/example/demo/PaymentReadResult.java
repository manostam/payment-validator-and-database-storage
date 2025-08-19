package com.example.demo;

import java.util.List;

public class PaymentReadResult {
    private List<Payment> validPayments;
    private List<Payment> invalidPayments;

    public PaymentReadResult(List<Payment> validPayments, List<Payment> invalidPayments) {
        this.validPayments = validPayments;
        this.invalidPayments = invalidPayments;
    }

    public List<Payment> getValidPayments() {
        return validPayments;
    }

    public List<Payment> getInvalidPayments() {
        return invalidPayments;
    }

    public void setValidPayments(List<Payment> validPayments) {
        this.validPayments = validPayments;
    }

    public void setInvalidPayments(List<Payment> invalidPayments) {
        this.invalidPayments = invalidPayments;
    }

    
}
