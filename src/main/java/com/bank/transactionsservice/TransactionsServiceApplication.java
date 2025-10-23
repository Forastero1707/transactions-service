package com.bank.transactionsservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the BankX Transactions microservice.
 *
 * <p>This Spring Boot application is responsible for handling
 * transaction-related operations, including creating, listing,
 * and streaming banking transactions in a reactive, event-driven manner.</p>
 *
 * <p>It uses Spring WebFlux, Reactive MongoDB, and Resilience4j
 * to ensure high scalability and fault tolerance.</p>
 */
@SpringBootApplication
public class TransactionsServiceApplication {

  public static void main(String[] args) {
    SpringApplication.run(TransactionsServiceApplication.class, args);
  }

}
