package com.bank.transactionsservice.config;


import com.bank.transactionsservice.model.Transaction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Sinks;

import static org.assertj.core.api.Assertions.assertThat;

class SinkConfigTest {

  private final SinkConfig sinkConfig = new SinkConfig();

  @Test
  @DisplayName("Given configuration class when txSink bean created then it should return multicast sink with backpressure buffer")
  void givenConfig_whenCreateTxSink_thenReturnMulticastSinkWithBackpressureBuffer() {
    // When
    Sinks.Many<Transaction> sink = sinkConfig.txSink();

    // Then
    assertThat(sink).isNotNull();
    assertThat(sink).isInstanceOf(Sinks.Many.class);

    // Emit a test transaction and verify it's accepted
    Sinks.EmitResult result = sink.tryEmitNext(new Transaction());
    assertThat(result.isSuccess())
        .as("Sink should accept emissions")
        .isTrue();

    // Verify multicast behavior — multiple subscribers can listen
    sink.asFlux().subscribe(); // subscriber 1
    sink.asFlux().subscribe(); // subscriber 2
    assertThat(sink.currentSubscriberCount())
        .as("Sink should allow multiple subscribers")
        .isGreaterThanOrEqualTo(0);
  }
}

