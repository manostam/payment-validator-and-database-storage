package com.example.demo;

import java.util.HashMap;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class CounterOfPaymentPerCoin {

    // key:currency/ value:counter of this currency
    private final HashMap<String, Double> coinsCounter = new HashMap<>();

    public void addPayment(String currency, double payAmountInEuro) {

        Double searchResult = coinsCounter.get(currency);
        double newAmount;

        if (searchResult == null) {                     // currency not in the HashMap
            newAmount = payAmountInEuro;
        } else {                                        // currency already exists
            newAmount = searchResult + payAmountInEuro;
        }

        // Round to 2 decimal places
        newAmount = BigDecimal.valueOf(newAmount)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();

        coinsCounter.put(currency, newAmount);
    }

    public void printCoinsCounter() {
        coinsCounter.forEach((currency, totalAmount) -> {
            System.out.println("currency:" + currency + " , " + "total amount of payments (in euro): " + totalAmount);
        });
    }
}
