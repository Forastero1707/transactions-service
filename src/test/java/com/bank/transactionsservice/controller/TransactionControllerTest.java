package com.bank.transactionsservice.controller;

import com.bank.transactionsservice.dto.CreateTxRequest;
import com.bank.transactionsservice.model.Transaction;
import com.bank.transactionsservice.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionControllerPureTest {

  @Mock
  private TransactionService transactionService;

  @InjectMocks
  private TransactionController controller;

  private Transaction mockTx;

  @BeforeEach
  void setUp() {
    mockTx = new Transaction();
    mockTx.setId("tx123");
    mockTx.setAccountId("ACC123");
    mockTx.setType("DEBIT");
    mockTx.setAmount(BigDecimal.valueOf(100));
    mockTx.setTimestamp(Instant.now());
    mockTx.setStatus("OK");
  }

  @Test
  @DisplayName("Should create transaction and return ResponseEntity with CREATED status")
  void shouldCreateTransaction() {
    CreateTxRequest req = new CreateTxRequest();
    req.setAccountNumber("ACC123");
    req.setType("DEBIT");
    req.setAmount(BigDecimal.valueOf(100));

    when(transactionService.create(req)).thenReturn(Mono.just(mockTx));

    Mono<ResponseEntity<Transaction>> result = controller.create(req);

    StepVerifier.create(result)
        .expectNextMatches(resp ->
            resp.getStatusCode().is2xxSuccessful()
                && resp.getBody().getAccountId().equals("ACC123"))
        .verifyComplete();
  }

  @Test
  @DisplayName("Should list transactions by account")
  void shouldListTransactionsByAccount() {
    when(transactionService.byAccount("ACC123")).thenReturn(Flux.just(mockTx));

    StepVerifier.create(controller.list("ACC123"))
        .expectNext(mockTx)
        .verifyComplete();
  }

  @Test
  @DisplayName("Should stream transactions as SSE")
  void shouldStreamTransactions() {
    when(transactionService.stream())
        .thenReturn(Flux.just(ServerSentEvent.builder(mockTx).build()));

    StepVerifier.create(controller.stream())
        .expectNextCount(1)
        .verifyComplete();
  }
}
