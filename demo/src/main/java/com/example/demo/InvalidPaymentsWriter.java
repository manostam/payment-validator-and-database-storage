package com.example.demo;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class InvalidPaymentsWriter {

    private static final String CSV_FILE = "invalid_payments.csv";

    public void writeToCSV(List<Payment> invalidPayments) {
        if (invalidPayments == null || invalidPayments.isEmpty()) {
            System.out.println("No invalid payments to write.");
            return;
        }

        try (FileWriter writer = new FileWriter(CSV_FILE)) {
            // Write header
            writer.append(
                    "ACCOUNT,DESCRIPTION,PAY_DATE,PAY_AMOUNT,BALANCE,CURRENCY,BALANCE_CURRENCY,PAY_AMOUNT_CURRENCY\n");

            // Write each payment
            for (Payment p : invalidPayments) {
                writer.append(p.getAccountNumber()).append(",");
                writer.append(p.getDescription() != null ? p.getDescription() : "").append(",");
                writer.append(p.getPaydate()).append(",");
                writer.append(String.valueOf(p.getPayAmount())).append(",");
                writer.append(String.valueOf(p.getBalance())).append(",");
                writer.append(p.getCurrency()).append(",");
                writer.append(String.valueOf(p.getBalanceCurrency())).append(",");
                writer.append(String.valueOf(p.getPayAmountCurrency())).append("\n");
            }

            System.out.println("--- Invalid payments written to " + CSV_FILE + " ---");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
