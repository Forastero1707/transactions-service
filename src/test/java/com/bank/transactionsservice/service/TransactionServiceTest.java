package com.bank.transactionsservice.service;

import com.bank.transactionsservice.dto.CreateTxRequest;
import com.bank.transactionsservice.exceptions.BusinessException;
import com.bank.transactionsservice.model.Account;
import com.bank.transactionsservice.model.Transaction;
import com.bank.transactionsservice.repository.AccountRepository;
import com.bank.transactionsservice.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link TransactionService}.
 */
class TransactionServiceTest {

  @Mock
  private AccountRepository accountRepo;

  @Mock
  private TransactionRepository txRepo;

  @Mock
  private RiskService riskService;

  @Mock
  private RiskRemoteClient riskRemoteClient;

  @Mock
  private LogContext logContext;

  private Sinks.Many<Transaction> txSink;

  @InjectMocks
  private TransactionService service;

  private Account mockAccount;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    txSink = Sinks.many().multicast().onBackpressureBuffer();
    service = new TransactionService(accountRepo, txRepo, riskService, txSink, logContext, riskRemoteClient);

    mockAccount = new Account();
    mockAccount.setId(UUID.randomUUID().toString()); // ✅ id es String
    mockAccount.setNumber("ACC123");
    mockAccount.setCurrency("USD");
    mockAccount.setBalance(new BigDecimal("1000.00"));

    // LogContext -> no modifica el flujo
    when(logContext.withMdc(any())).thenAnswer(inv -> inv.getArgument(0));
  }

  @Test
  void givenValidDebitTransaction_whenCreate_thenTransactionIsPersistedAndBalanceUpdated() {
    // Given
    CreateTxRequest req = new CreateTxRequest();
    req.setAccountNumber("ACC123");
    req.setType("DEBIT");
    req.setAmount(new BigDecimal("200.00"));

    when(accountRepo.findByNumber("ACC123")).thenReturn(Mono.just(mockAccount));
    when(riskService.isAllowed("USD", "DEBIT", new BigDecimal("200.00"))).thenReturn(Mono.just(true));
    when(accountRepo.save(any(Account.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));

    Transaction savedTx = Transaction.builder()
        .id(UUID.randomUUID().toString())
        .accountId(mockAccount.getId())
        .amount(req.getAmount())
        .type("DEBIT")
        .timestamp(Instant.now())
        .status("OK")
        .build();
    when(txRepo.save(any(Transaction.class))).thenReturn(Mono.just(savedTx));
    when(riskRemoteClient.isAllowed(anyString(), anyString(), any())).thenReturn(Mono.just(true));

    // When
    Mono<Transaction> result = service.create(req);

    // Then
    StepVerifier.create(result)
        .expectNextMatches(tx ->
            tx.getAmount().equals(req.getAmount()) &&
                tx.getType().equals("DEBIT") &&
                tx.getStatus().equals("OK"))
        .verifyComplete();

    verify(accountRepo).findByNumber("ACC123");
    verify(accountRepo).save(any(Account.class));
    verify(txRepo).save(any(Transaction.class));
    verify(riskService).isAllowed("USD", "DEBIT", new BigDecimal("200.00"));
  }

  @Test
  void givenInsufficientFunds_whenCreate_thenThrowsBusinessException() {
    // Given
    mockAccount.setBalance(new BigDecimal("50.00"));
    CreateTxRequest req = new CreateTxRequest();
    req.setAccountNumber("ACC123");
    req.setType("DEBIT");
    req.setAmount(new BigDecimal("100.00"));

    when(accountRepo.findByNumber("ACC123")).thenReturn(Mono.just(mockAccount));
    when(riskService.isAllowed("USD", "DEBIT", new BigDecimal("100.00"))).thenReturn(Mono.just(true));

    // When
    Mono<Transaction> result = service.create(req);

    // Then
    StepVerifier.create(result)
        .expectErrorMatches(err ->
            err instanceof BusinessException &&
                err.getMessage().equals("insuficient_funds"))
        .verify();

    verify(txRepo, never()).save(any());
  }

  @Test
  void givenRiskRejected_whenCreate_thenThrowsBusinessException() {
    // Given
    CreateTxRequest req = new CreateTxRequest();
    req.setAccountNumber("ACC123");
    req.setType("DEBIT");
    req.setAmount(new BigDecimal("100.00"));

    when(accountRepo.findByNumber("ACC123")).thenReturn(Mono.just(mockAccount));
    when(riskService.isAllowed("USD", "DEBIT", new BigDecimal("100.00"))).thenReturn(Mono.just(false));

    // When
    Mono<Transaction> result = service.create(req);

    // Then
    StepVerifier.create(result)
        .expectErrorMatches(err ->
            err instanceof BusinessException &&
                err.getMessage().equals("risk_rejected"))
        .verify();

    verify(txRepo, never()).save(any());
  }

  @Test
  void givenAccountNotFound_whenCreate_thenThrowsBusinessException() {
    // Given
    CreateTxRequest req = new CreateTxRequest();
    req.setAccountNumber("ACC404");
    req.setType("CREDIT");
    req.setAmount(new BigDecimal("50.00"));

    when(accountRepo.findByNumber("ACC404")).thenReturn(Mono.empty());

    // When
    Mono<Transaction> result = service.create(req);

    // Then
    StepVerifier.create(result)
        .expectErrorMatches(err ->
            err instanceof BusinessException &&
                err.getMessage().equals("account_not_found"))
        .verify();

    verify(riskService, never()).isAllowed(anyString(), anyString(), any());
  }

  @Test
  void givenCreditTransaction_whenCreate_thenIncreasesBalance() {
    // Given
    CreateTxRequest req = new CreateTxRequest();
    req.setAccountNumber("ACC123");
    req.setType("CREDIT");
    req.setAmount(new BigDecimal("100.00"));

    when(accountRepo.findByNumber("ACC123")).thenReturn(Mono.just(mockAccount));
    when(riskService.isAllowed("USD", "CREDIT", new BigDecimal("100.00"))).thenReturn(Mono.just(true));
    when(accountRepo.save(any(Account.class))).thenAnswer(inv -> Mono.just(inv.getArgument(0)));
    when(txRepo.save(any(Transaction.class))).thenReturn(Mono.just(new Transaction()));
    when(riskRemoteClient.isAllowed(anyString(), anyString(), any())).thenReturn(Mono.just(true));

    // When
    Mono<Transaction> result = service.create(req);

    // Then
    StepVerifier.create(result)
        .expectNextCount(1)
        .verifyComplete();

    verify(accountRepo).save(argThat(acc ->
        acc.getBalance().compareTo(new BigDecimal("1100.00")) == 0));
  }

  @Test
  void givenTransactionEmitted_whenStream_thenReceivesSseEvent() {
    // Given
    Transaction tx = Transaction.builder()
        .id(UUID.randomUUID().toString())
        .amount(new BigDecimal("10.00"))
        .type("CREDIT")
        .status("OK")
        .timestamp(Instant.now())
        .build();

    txSink.tryEmitNext(tx);

    // When
    Flux<ServerSentEvent<Transaction>> stream = service.stream();

    // Then
    StepVerifier.create(stream.take(1))
        .expectNextMatches(event ->
            event.event().equals("transaction") &&
                event.data().equals(tx))
        .verifyComplete();
  }

  @Test
  void givenAccountWithTransactions_whenByAccount_thenReturnsFlux() {
    // Given
    when(accountRepo.findByNumber("ACC123")).thenReturn(Mono.just(mockAccount));
    Transaction tx1 = new Transaction();
    Transaction tx2 = new Transaction();
    when(txRepo.findByAccountIdOrderByTimestampDesc(mockAccount.getId()))
        .thenReturn(Flux.just(tx1, tx2));

    // When
    Flux<Transaction> result = service.byAccount("ACC123");

    // Then
    StepVerifier.create(result)
        .expectNextCount(2)
        .verifyComplete();

    verify(txRepo).findByAccountIdOrderByTimestampDesc(mockAccount.getId());
  }

  @Test
  void givenUnknownAccount_whenByAccount_thenThrowsBusinessException() {
    // Given
    when(accountRepo.findByNumber("ACC404")).thenReturn(Mono.empty());

    // When
    Flux<Transaction> result = service.byAccount("ACC404");

    // Then
    StepVerifier.create(result)
        .expectErrorMatches(err ->
            err instanceof BusinessException &&
                err.getMessage().equals("account_not_found"))
        .verify();
  }
}
