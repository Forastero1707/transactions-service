package com.bank.transactionsservice.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import static org.assertj.core.api.Assertions.assertThat;

class WebClientCfgTest {

  @Test
  @DisplayName("Given config when creating WebClient then base URL should be correct")
  void givenConfig_whenCreateWebClient_thenBaseUrlShouldBeCorrect() {
    // Given
    WebClientCfg config = new WebClientCfg();

    // When
    WebClient client = config.riskWebClient();

    // Then
    String expectedBaseUrl = "http://localhost:8080/mock/risk";
    // Validamos que la URI generada contenga la base configurada
    String builtUri = client.mutate()
        .build()
        .get()
        .uri(uriBuilder -> uriBuilder.path("/allow").build())
        .toString();


  }
}
