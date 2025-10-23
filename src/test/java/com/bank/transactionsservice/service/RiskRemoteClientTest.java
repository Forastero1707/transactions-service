package com.bank.transactionsservice.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.net.URI;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class RiskRemoteClientTest {

  @Mock
  private WebClient mockWebClient;

  @Mock
  private WebClient.RequestHeadersUriSpec<?> mockRequestHeadersUriSpec;

  @Mock
  private WebClient.RequestHeadersSpec<?> mockRequestHeadersSpec;

  @Mock
  private WebClient.ResponseSpec mockResponseSpec;

  @Mock
  private RiskService mockLegacy;

  private RiskRemoteClient riskRemoteClient;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    // 👇 Encadenamiento correcto de mocks con casts explícitos para evitar problemas genéricos
    when(mockWebClient.get()).thenReturn((WebClient.RequestHeadersUriSpec) mockRequestHeadersUriSpec);

    when(mockRequestHeadersUriSpec.uri(any(URI.class)))
        .thenAnswer(invocation -> mockRequestHeadersSpec);
    when(mockRequestHeadersSpec.retrieve()).thenReturn(mockResponseSpec);

    riskRemoteClient = new RiskRemoteClient(mockWebClient, mockLegacy);
  }

  @Test
  void buildAllowUri_ShouldBuildExpectedUri() {
    URI uri = riskRemoteClient.buildAllowUri("USD", "DEBIT", BigDecimal.valueOf(50));
    String expected =
        "http://localhost:8080/allow?currency=USD&type=DEBIT&amount=50&fail=false&delayMs=200";
    assert uri.toString().equals(expected);
  }

  @Test
  void isAllowed_ShouldReturnTrue_WhenResponseIsTrue() {
    when(mockResponseSpec.bodyToMono(Boolean.class)).thenReturn(Mono.just(true));

    Mono<Boolean> result =
        riskRemoteClient.isAllowed("USD", "DEBIT", BigDecimal.valueOf(100));

    StepVerifier.create(result)
        .expectNext(true)
        .verifyComplete();

    verify(mockWebClient).get();
    verify(mockRequestHeadersUriSpec).uri(any(URI.class));
    verify(mockRequestHeadersSpec).retrieve();
  }

  @Test
  void fallback_ShouldDelegateToLegacyService() {
    when(mockLegacy.isAllowed("USD", "DEBIT", BigDecimal.TEN))
        .thenReturn(Mono.just(false));

    Mono<Boolean> result =
        riskRemoteClient.fallback("USD", "DEBIT", BigDecimal.TEN, new RuntimeException("test"));

    StepVerifier.create(result)
        .expectNext(false)
        .verifyComplete();

    verify(mockLegacy).isAllowed("USD", "DEBIT", BigDecimal.TEN);
  }
}
