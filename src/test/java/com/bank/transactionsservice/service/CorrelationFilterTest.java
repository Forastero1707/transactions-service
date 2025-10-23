package com.bank.transactionsservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.*;

class CorrelationFilterTest {

  private CorrelationFilter correlationFilter;
  private WebFilterChain filterChain;
  private ServerWebExchange exchange;
  private ServerHttpRequest request;

  @BeforeEach
  void setUp() {
    correlationFilter = new CorrelationFilter();
    filterChain = mock(WebFilterChain.class);
    exchange = mock(ServerWebExchange.class);
    request = mock(ServerHttpRequest.class);
    when(exchange.getRequest()).thenReturn(request);
  }

  @Test
  void givenExistingCorrelationIdHeader_whenFilterInvoked_thenShouldUseExistingCorrelationId() {
    // given
    String existingCorrId = "test-corr-id-123";
    HttpHeaders headers = new HttpHeaders();
    headers.add("X-Correlation-Id", existingCorrId);

    when(request.getHeaders()).thenReturn(headers);
    when(filterChain.filter(exchange))
        .thenReturn(Mono.deferContextual(ctxView -> {
          // 🔍 Validamos dentro del contexto reactor
          String corrId = ctxView.get("corrId");
          assertThat(corrId).isEqualTo(existingCorrId);
          return Mono.empty();
        }));

    // when
    Mono<Void> result = correlationFilter.filter(exchange, filterChain);

    // then
    StepVerifier.create(result)
        .verifyComplete();

    verify(filterChain, times(1)).filter(exchange);
  }

  @Test
  void givenNoCorrelationIdHeader_whenFilterInvoked_thenShouldGenerateNewCorrelationId() {
    // given
    HttpHeaders headers = new HttpHeaders(); // sin cabecera
    when(request.getHeaders()).thenReturn(headers);

    when(filterChain.filter(exchange))
        .thenReturn(Mono.deferContextual(ctxView -> {
          // 🔍 validamos que se generó un UUID nuevo
          String corrId = ctxView.get("corrId");
          assertThat(corrId).isNotBlank();
          assertThatCode(() -> UUID.fromString(corrId))
              .doesNotThrowAnyException();
          return Mono.empty();
        }));

    // when
    Mono<Void> result = correlationFilter.filter(exchange, filterChain);

    // then
    StepVerifier.create(result)
        .verifyComplete();

    verify(filterChain, times(1)).filter(exchange);
  }
}
