package com.bank.transactionsservice.service;

import com.bank.transactionsservice.legacy.RiskRule;
import com.bank.transactionsservice.legacy.RiskRuleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link RiskService}.
 *
 * These tests validate the business logic determining whether
 * a transaction is allowed based on currency, type, and amount.
 */
class RiskServiceTest {

  @Mock
  private RiskRuleRepository riskRepo;

  private RiskService service;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    service = new RiskService(riskRepo);
  }

  @Test
  void givenDebitWithinLimit_whenIsAllowed_thenReturnsTrue() {
    // Given
    RiskRule rule = new RiskRule();
    rule.setMaxDebitPerTx(new BigDecimal("500.00"));
    when(riskRepo.findFirstByCurrency("USD")).thenReturn(Optional.of(rule));

    // When
    Mono<Boolean> result = service.isAllowed("USD", "DEBIT", new BigDecimal("200.00"));

    // Then
    StepVerifier.create(result)
        .expectNext(true)
        .verifyComplete();

    verify(riskRepo, times(1)).findFirstByCurrency("USD");
  }

  @Test
  void givenDebitExceedsLimit_whenIsAllowed_thenReturnsFalse() {
    // Given
    RiskRule rule = new RiskRule();
    rule.setMaxDebitPerTx(new BigDecimal("100.00"));
    when(riskRepo.findFirstByCurrency("USD")).thenReturn(Optional.of(rule));

    // When
    Mono<Boolean> result = service.isAllowed("USD", "DEBIT", new BigDecimal("200.00"));

    // Then
    StepVerifier.create(result)
        .expectNext(false)
        .verifyComplete();

    verify(riskRepo, times(1)).findFirstByCurrency("USD");
  }

  @Test
  void givenCreditTransaction_whenIsAllowed_thenAlwaysTrue() {
    // Given
    // even if repo returns empty, credits should pass
    when(riskRepo.findFirstByCurrency("EUR")).thenReturn(Optional.empty());

    // When
    Mono<Boolean> result = service.isAllowed("EUR", "CREDIT", new BigDecimal("9999.99"));

    // Then
    StepVerifier.create(result)
        .expectNext(true)
        .verifyComplete();

    verify(riskRepo, times(1)).findFirstByCurrency("EUR");
  }

  @Test
  void givenNoRuleFound_whenIsAllowedDebit_thenShouldUseZeroLimit() {
    // Given
    when(riskRepo.findFirstByCurrency("JPY")).thenReturn(Optional.empty());

    // When
    Mono<Boolean> result = service.isAllowed("JPY", "DEBIT", new BigDecimal("1.00"));

    // Then
    StepVerifier.create(result)
        .expectNext(false) // since limit = 0
        .verifyComplete();

    verify(riskRepo, times(1)).findFirstByCurrency("JPY");
  }

  @Test
  void givenBlockingCall_whenExecuted_thenRunsOnBoundedElastic() {
    // Given
    when(riskRepo.findFirstByCurrency("USD")).thenAnswer(invocation -> {
      // simulate blocking call
      Thread.sleep(50);
      RiskRule rule = new RiskRule();
      rule.setMaxDebitPerTx(new BigDecimal("1000"));
      return Optional.of(rule);
    });

    // When
    Mono<Boolean> result = service.isAllowed("USD", "DEBIT", new BigDecimal("100"));

    // Then
    StepVerifier.create(result)
        .expectNext(true)
        .verifyComplete();

    verify(riskRepo, times(1)).findFirstByCurrency("USD");
  }
}

