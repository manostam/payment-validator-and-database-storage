package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import java.math.BigDecimal;
import java.math.RoundingMode;

@SpringBootApplication
public class DemoApplication {

	@Autowired
	private PaymentReader paymentReader;

	@Autowired
	private DatabaseHandler dbHandler;

	@Autowired
	private CounterOfPaymentPerCoin counterOfPaymentPerCoin;

	private double paymentsInEuroCounter;

	private List<Payment> validPayments;
	private List<Payment> invalidPayments;

	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(DemoApplication.class);
		app.setWebApplicationType(WebApplicationType.NONE); // This tells Spring Boot not to start the web server, so
															// the app will exit once everything is done.
		app.run(args);

		// System.out.println(CowboyGreet.getGreeting("Manos"));
	}

	@Bean
	@Order(1)
	public CommandLineRunner runPaymentReader() {
		return new CommandLineRunner() {
			@Override
			public void run(String... args) throws Exception { // "String... args" this method takes zero or more String
																// arguments.
				PaymentReadResult result = paymentReader.readPayments("PF.csv"); // just this refers to the anonymous
																					// inner CommandLineRunner class

				DemoApplication.this.validPayments = result.getValidPayments();
				DemoApplication.this.invalidPayments = result.getInvalidPayments();

			}
		};
	}

	@Bean
	@Order(2)
	public CommandLineRunner turnCurrencyToEuro() {
		return new CommandLineRunner() {
			@Override
			public void run(String... args) throws Exception { // "String... args" this method takes zero or more String
																// arguments.
				for (Payment p : validPayments) {
					String pCurr = p.getCurrency();
					double pPayAmount = p.getPayAmount();
					double pBalance = p.getBalance();
					if (!pCurr.equals("EUR")) { // currency not euro
						Thread.sleep(1100); // delay the call of the API because of API error: "maximum rate limitation
											// allowed on your subscription plan"
						System.out.println(pCurr);
						String apiURL = new ExchangeRateApi().createAPIURL(pCurr, pPayAmount);
						double exchangeRatio = ExchangeRateApi.fetchQuote(apiURL);
						// BigDecimal instead of Math.round() for precision - standard rounding rules
						p.setPayAmountCurrency(
								BigDecimal.valueOf(pPayAmount * exchangeRatio)
										.setScale(2, RoundingMode.HALF_UP)
										.doubleValue());
						p.setBalanceCurrency(
								BigDecimal.valueOf(pBalance * exchangeRatio)
										.setScale(2, RoundingMode.HALF_UP)
										.doubleValue());

						// counting payments in currencies other than euro
						counterOfPaymentPerCoin.addPayment(pCurr, p.getPayAmountCurrency());

					} else {
						p.setPayAmountCurrency(pPayAmount);
						p.setBalanceCurrency(pBalance);

						// counting payments in euro
						paymentsInEuroCounter += pPayAmount;

					}
					// p.prettyPrint();
				}
				// adding the paymentsInEuroCounter in counterOfPaymentPerCoin
				counterOfPaymentPerCoin.addPayment("EUR", paymentsInEuroCounter);

			}
		};
	}

	@Bean
	@Order(3)
	public CommandLineRunner saveValidPaymentsToDB() {
		return new CommandLineRunner() {
			@Override
			public void run(String... args) throws Exception { // "String... args" this method takes zero or more String
																// arguments.
				dbHandler.initializeDatabase();
				List<Payment> databaseInvalids = dbHandler.writePayments(validPayments);
				dbHandler.printAllPayments();

				// append (or initialize) the invalidPayments with the records of
				// databaseInvalids
				if (databaseInvalids != null && !databaseInvalids.isEmpty()) {
					if (DemoApplication.this.invalidPayments == null) {
						DemoApplication.this.invalidPayments = new ArrayList<>();
					}
					DemoApplication.this.invalidPayments.addAll(databaseInvalids);
				}
			}
		};
	}

	@Bean
	@Order(4)
	public CommandLineRunner writeInvalidPayments() {
		return new CommandLineRunner() {
			@Override
			public void run(String... args) throws Exception { // "String... args" this method takes zero or more String
																// arguments.

				InvalidPaymentsWriter csvWriter = new InvalidPaymentsWriter();
				csvWriter.writeToCSV(invalidPayments);

			}
		};
	}

	@Bean
	@Order(5)
	public CommandLineRunner printPayments() {
		return new CommandLineRunner() {
			@Override
			public void run(String... args) throws Exception { // "String... args" this method takes zero or more String
																// arguments.
				counterOfPaymentPerCoin.printCoinsCounter();

			}
		};
	}

}
