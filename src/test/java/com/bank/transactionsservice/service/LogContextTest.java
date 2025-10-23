package com.bank.transactionsservice.service;

import org.apache.logging.log4j.ThreadContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

class LogContextTest {

  private LogContext logContext;

  @BeforeEach
  void setUp() {
    logContext = new LogContext();
    ThreadContext.clearAll();
  }

  @AfterEach
  void tearDown() {
    ThreadContext.clearAll();
  }

  /**
   * Given a Mono executed with a Reactor Context containing a correlation ID,
   * when the withMdc() wrapper is applied,
   * then the ThreadContext should contain that correlation ID during execution
   * and it should be removed afterward.
   */
  @Test
  void givenContextWithCorrelationId_whenWithMdcApplied_thenThreadContextShouldContainCorrId() {
    // Given
    String expectedCorrId = "abc-123-corr";
    Mono<String> sourceMono = Mono.defer(() -> {
      // Inside the reactive flow, the correlation ID must be present in Log4j context
      String currentCorr = ThreadContext.get("corrId");
      assertThat(currentCorr).isEqualTo(expectedCorrId);
      return Mono.just("ok");
    });

    Mono<String> wrapped = logContext.withMdc(sourceMono)
        .contextWrite(ctx -> ctx.put("corrId", expectedCorrId));

    // When & Then
    StepVerifier.create(wrapped)
        .expectNext("ok")
        .verifyComplete();

    // After completion, the ThreadContext should be cleaned up
    assertThat(ThreadContext.get("corrId")).isNull();
  }

  /**
   * Given a Mono executed without any correlation ID in the context,
   * when the withMdc() wrapper is applied,
   * then the ThreadContext should use "na" as the default correlation ID.
   */
  @Test
  void givenNoCorrelationIdInContext_whenWithMdcApplied_thenThreadContextShouldUseDefaultNa() {
    // Given
    Mono<String> sourceMono = Mono.defer(() -> {
      String currentCorr = ThreadContext.get("corrId");
      assertThat(currentCorr).isEqualTo("na");
      return Mono.just("done");
    });

    Mono<String> wrapped = logContext.withMdc(sourceMono);

    // When & Then
    StepVerifier.create(wrapped)
        .expectNext("done")
        .verifyComplete();

    // After execution, the ThreadContext should be cleared
    assertThat(ThreadContext.get("corrId")).isNull();
  }
}
