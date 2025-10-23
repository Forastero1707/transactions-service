package com.bank.transactionsservice.legacy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class RiskRuleTest {

  @Test
  @DisplayName("Given parameters, when build RiskRule, then fields should be correctly set")
  void givenParameters_whenBuildRiskRule_thenFieldsMatch() {
    // Given
    Long id = 1L;
    String currency = "USD";
    BigDecimal maxDebit = new BigDecimal("1000.00");

    // When
    RiskRule rule = RiskRule.builder()
        .id(id)
        .currency(currency)
        .maxDebitPerTx(maxDebit)
        .build();

    // Then
    assertThat(rule.getId()).isEqualTo(id);
    assertThat(rule.getCurrency()).isEqualTo(currency);
    assertThat(rule.getMaxDebitPerTx()).isEqualByComparingTo(maxDebit);
  }

  @Test
  @DisplayName("Given RiskRule instance, when set fields, then getters return correct values")
  void givenRiskRule_whenSetFields_thenGettersReturnValues() {
    // Given
    RiskRule rule = new RiskRule();
    Long id = 2L;
    String currency = "EUR";
    BigDecimal maxDebit = new BigDecimal("500.00");

    // When
    rule.setId(id);
    rule.setCurrency(currency);
    rule.setMaxDebitPerTx(maxDebit);

    // Then
    assertThat(rule.getId()).isEqualTo(id);
    assertThat(rule.getCurrency()).isEqualTo(currency);
    assertThat(rule.getMaxDebitPerTx()).isEqualByComparingTo(maxDebit);
  }
}
