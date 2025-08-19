package com.example.demo;

import java.io.FileReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;

@Service
public class PaymentReader {

    public PaymentReadResult readPayments(String filePath) {
        List<Payment> payments;
        List<Payment> validPayments = new ArrayList<>();
        List<Payment> invalidPayments = new ArrayList<>();

        try {
            // Create a Reader for the file
            Reader reader = new FileReader(filePath);

            // Create CsvToBean for mapping CSV rows to Payment objects
            CsvToBean<Payment> csvToBean = new CsvToBeanBuilder<Payment>(reader)
                    .withSeparator(';')
                    .withType(Payment.class) // The class type to map to
                    .withIgnoreLeadingWhiteSpace(true) // Trim spaces from fields
                    .withSkipLines(0) // Skip header lines if needed, not needed I map with @CsvBindByName
                    .withThrowExceptions(false) // // Don't throw exceptions, capture them for invalid data
                    .build();

            // Parse the CSV into a list
            payments = csvToBean.parse();
            for (Payment p : payments) {
                try {
                    Long.parseLong(p.getAccountNumber());
                    // if succesful
                    validPayments.add(p);
                    // System.out.println("Okay this is numeric: " + p.getAccountNumber());
                } catch (Exception e) {
                    invalidPayments.add(p);
                    // System.out.println("NOT numeric: " + p.getAccountNumber());
                }
            }

            // Close the reader
            reader.close();

        } catch (Exception e) {
            throw new RuntimeException("Error reading CSV file: " + filePath, e);
        }

        return new PaymentReadResult(validPayments, invalidPayments);
    }
}
