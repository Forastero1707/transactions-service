package com.bank.transactionsservice.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import java.math.BigDecimal;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;


/**
 * Reactive client responsible for communicating with the external Risk service.
 *
 * <p>This client integrates fault tolerance mechanisms using
 * Resilience4j annotations: {@link CircuitBreaker}, {@link Retry}, and {@link TimeLimiter}.
 * It calls a remote risk assessment API to determine if a transaction is allowed,
 * and provides a fallback to a legacy blocking JPA service when necessary.</p>
 *
 * <p>This class applies the **Single Responsibility Principle (SRP)** by focusing solely
 * on remote communication and resilience handling.</p>
 */
@Service
@RequiredArgsConstructor
class RiskRemoteClient {

  private final WebClient riskWebClient;
  private final String baseUrl = "http://localhost:8080"; // o configurable por properties

  @TimeLimiter(name = "riskClient")
  @Retry(name = "riskClient")
  @CircuitBreaker(name = "riskClient", fallbackMethod = "fallback")
  public Mono<Boolean> isAllowed(String currency, String type, BigDecimal amount) {
    URI uri = buildAllowUri(currency, type, amount);

    return riskWebClient.get()
        .uri(uri)
        .retrieve()
        .bodyToMono(Boolean.class);
  }


  protected URI buildAllowUri(String currency, String type, BigDecimal amount) {
    return UriComponentsBuilder
        .fromHttpUrl(baseUrl + "/allow")
        .queryParam("currency", currency)
        .queryParam("type", type)
        .queryParam("amount", amount)
        .queryParam("fail", false)
        .queryParam("delayMs", 200)
        .build()
        .toUri();
  }

  public Mono<Boolean> fallback(String currency, String type, BigDecimal amount, Throwable ex) {
    return legacyAllowed(currency, type, amount);
  }

  private final RiskService legacy;

  private Mono<Boolean> legacyAllowed(String c, String t, BigDecimal a) {
    return legacy.isAllowed(c, t, a);
  }
}
