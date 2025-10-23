package com.bank.transactionsservice.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

class MockRiskControllerTest {

  private final WebTestClient webTestClient = WebTestClient
      .bindToController(new MockRiskController())
      .configureClient()
      .baseUrl("/mock/risk")
      .build();

  @Test
  @DisplayName("Given CREDIT type when calling /allow then should return true")
  void givenCreditType_whenAllowCalled_thenReturnTrue() {
    webTestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/allow")
            .queryParam("currency", "USD")
            .queryParam("type", "CREDIT")
            .queryParam("amount", 500)
            .build())
        .exchange()
        .expectStatus().isOk()
        .expectBody(Boolean.class)
        .isEqualTo(true);
  }

  @Test
  @DisplayName("Given DEBIT and amount <= 1200 when calling /allow then should return true")
  void givenDebitBelowLimit_whenAllowCalled_thenReturnTrue() {
    webTestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/allow")
            .queryParam("currency", "USD")
            .queryParam("type", "DEBIT")
            .queryParam("amount", 1000)
            .build())
        .exchange()
        .expectStatus().isOk()
        .expectBody(Boolean.class)
        .isEqualTo(true);
  }

  @Test
  @DisplayName("Given DEBIT and amount > 1200 when calling /allow then should return false")
  void givenDebitAboveLimit_whenAllowCalled_thenReturnFalse() {
    webTestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/allow")
            .queryParam("currency", "USD")
            .queryParam("type", "DEBIT")
            .queryParam("amount", 1500)
            .build())
        .exchange()
        .expectStatus().isOk()
        .expectBody(Boolean.class)
        .isEqualTo(false);
  }

  @Test
  void givenFailFlag_whenAllowCalled_thenReturnError() {
    webTestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/mock/risk/allow")
            .queryParam("currency", "USD")
            .queryParam("type", "DEBIT")
            .queryParam("amount", 500)
            .queryParam("fail", "true")
            .build())
        .exchange()
        .expectStatus().is4xxClientError()
        .expectBody().isEmpty(); // ✅ No esperamos contenido, solo el status
  }
}
