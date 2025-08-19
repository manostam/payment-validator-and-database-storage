package com.example.demo;

import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;


public class ExchangeRateApi {

    public String baseAPIconvertURL = "http://api.exchangerate.host/convert";
    private String APIAccessKey = "?access_key=" + "placeholderPutYourKeyHere"; // ?access_key + YOUR_ACCESS_KEY

    private String inWhichCurr = "&to=EUR";
    private String theFormat = "&format=1";
    private String APIconvertURL;

    public String createAPIURL(String currToBeExchanged, double amountOfCurrToBeExchanged) {
        String amountStr = String.format("%.2f", amountOfCurrToBeExchanged);
        amountStr = amountStr.replace(',', '.'); // to make 100,20 -> 100.20 as accepted from the API
        APIconvertURL = baseAPIconvertURL + APIAccessKey + "&from=" + currToBeExchanged + inWhichCurr + "&amount="
                + amountStr + theFormat;
        // System.out.println(APIconvertURL);
        return APIconvertURL;
    }

    public static double fetchQuote(String apiURLwithParameters) {
        try {
            RestTemplate restTemplate = new RestTemplate();
            String jsonResponse = restTemplate.getForObject(apiURLwithParameters, String.class);
            // System.out.println(jsonResponse);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(jsonResponse);
            double quote = root.path("info").path("quote").asDouble();
            System.out.println("Exchange ratio - quote: " + quote);
            return quote;
        } catch (Exception e) {
            e.printStackTrace();
            return -1; // some default or error value
        }
    }
}
