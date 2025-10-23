package com.bank.transactionsservice.exceptions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalErrorHandlerTest {

  private GlobalErrorHandler handler;

  @BeforeEach
  void setUp() {
    handler = new GlobalErrorHandler();
  }

  @Test
  @DisplayName("Given BusinessException, when handleBiz is called, then returns 400 with error message")
  void givenBusinessException_whenHandleBiz_thenReturnBadRequest() {
    // Given
    String msg = "insufficient_funds";
    BusinessException ex = new BusinessException(msg);

    // When
    Mono<ResponseEntity<Map<String, Object>>> responseMono = handler.handleBiz(ex);

    // Then
    StepVerifier.create(responseMono)
        .assertNext(response -> {
          assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
          assertThat(response.getBody()).containsEntry("error", msg);
        })
        .verifyComplete();
  }

  @Test
  @DisplayName("Given generic Exception, when handleGen is called, then returns 500 with internal_error")
  void givenGenericException_whenHandleGen_thenReturnInternalError() {
    // Given
    Exception ex = new Exception("some failure");

    // When
    Mono<ResponseEntity<Map<String, Object>>> responseMono = handler.handleGen(ex);

    // Then
    StepVerifier.create(responseMono)
        .assertNext(response -> {
          assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
          assertThat(response.getBody()).containsEntry("error", "internal_error");
        })
        .verifyComplete();
  }
}

