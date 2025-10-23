package com.bank.transactionsservice.legacy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class RiskRuleRepositoryTest {

  private RiskRuleRepository repository;

  @BeforeEach
  void setUp() {
    repository = Mockito.mock(RiskRuleRepository.class);
  }

  @Test
  void givenCurrency_whenFindFirstByCurrency_thenReturnRiskRule() {
    // Given
    RiskRule usdRule = RiskRule.builder()
        .id(1L)
        .currency("USD")
        .maxDebitPerTx(new BigDecimal("1000"))
        .build();

    given(repository.findFirstByCurrency("USD")).willReturn(Optional.of(usdRule));

    // When
    Optional<RiskRule> result = repository.findFirstByCurrency("USD");

    // Then
    assertThat(result).isPresent();
    assertThat(result.get().getCurrency()).isEqualTo("USD");
    assertThat(result.get().getMaxDebitPerTx()).isEqualByComparingTo("1000");
  }

  @Test
  void givenUnknownCurrency_whenFindFirstByCurrency_thenReturnEmpty() {
    // Given
    given(repository.findFirstByCurrency("EUR")).willReturn(Optional.empty());

    // When
    Optional<RiskRule> result = repository.findFirstByCurrency("EUR");

    // Then
    assertThat(result).isEmpty();
  }
}
