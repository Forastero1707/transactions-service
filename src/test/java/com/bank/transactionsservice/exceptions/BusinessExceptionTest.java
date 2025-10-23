package com.bank.transactionsservice.exceptions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BusinessExceptionTest {

  @Test
  @DisplayName("Given a message, when BusinessException is created, then message should match")
  void givenMessage_whenCreated_thenMessageMatches() {
    // Given
    String errorMessage = "insufficient_funds";

    // When
    BusinessException exception = new BusinessException(errorMessage);

    // Then
    assertThat(exception).isInstanceOf(BusinessException.class);
    assertThat(exception.getMessage()).isEqualTo(errorMessage);
  }
}
