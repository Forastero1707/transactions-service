package com.bank.transactionsservice.service;

import com.bank.transactionsservice.dto.CreateTxRequest;
import com.bank.transactionsservice.exceptions.BusinessException;
import com.bank.transactionsservice.model.Account;
import com.bank.transactionsservice.model.Transaction;
import com.bank.transactionsservice.repository.AccountRepository;
import com.bank.transactionsservice.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;


/**
 * Service layer responsible for handling transaction operations in a reactive, non-blocking way.
 *
 * <p>This class encapsulates all transaction-related business logic including validation,
 * balance updates, persistence, and event publishing. It communicates with repositories,
 * remote risk validation clients, and the log context for correlation tracking.</p>
 *
 * <p>Applies SOLID principles:</p>
 * <ul>
 *   <li><b>SRP (Single Responsibility):</b> Handles only transaction domain logic.</li>
 *   <li><b>OCP (Open/Closed):</b> Easily extendable for new transaction types
 *   without modifying core logic.</li>
 *   <li><b>DIP (Dependency Inversion):</b> Depends on abstractions (repositories,
 *   services, sinks).</li>
 * </ul>
 */
@Log4j2
@Service
@RequiredArgsConstructor
public class TransactionService {
  private final AccountRepository accountRepo;
  private final TransactionRepository txRepo;
  private final RiskService riskService;
  private final Sinks.Many<Transaction> txSink;
  private final LogContext logContext;
  private final RiskRemoteClient riskRemoteClient;

  /**
   * Creates a new transaction request, performing validation, balance updates, and persistence.
   *
   * <p>Flow:</p>
   * <ol>
   *   <li>Finds the associated account by its number.</li>
   *   <li>Validates business and risk rules.</li>
   *   <li>Updates account balance.</li>
   *   <li>Persists transaction and emits it via reactive sink for SSE streaming.</li>
   * </ol>
   *
   * @param req the transaction creation request payload
   * @return a {@link Mono} emitting the created {@link Transaction}
   */
  public Mono<Transaction> create(CreateTxRequest req) {
    log.info("Creating tx {}", req);
    return logContext.withMdc(
        accountRepo.findByNumber(req.getAccountNumber())
            .switchIfEmpty(Mono.error(new BusinessException("account_not_found")))
            .flatMap(acc -> validateAndApply(acc, req))
            .onErrorMap(IllegalStateException.class, e -> new
                BusinessException(e.getMessage()))
    ).doOnSuccess(tx -> log.info("tx_created account={} amount={}",
        req.getAccountNumber(), req.getAmount()));

    //return ;
  }

  private Mono<Transaction> validateAndApply(Account acc, CreateTxRequest req) {
    String type = req.getType().toUpperCase();
    BigDecimal amount = req.getAmount();

    // 1) Riesgo (bloqueante envuelto -> elastic)
    return riskService.isAllowed(acc.getCurrency(), type, amount)
        .flatMap(allowed -> {
          if (!allowed) {
            return Mono.error(new BusinessException("risk_rejected"));
          }
          // 2) Reglas de negocio
          if ("DEBIT".equals(type) && acc.getBalance().compareTo(amount) < 0) {
            return Mono.error(new BusinessException("insuficient_funds"));
          }
          // 3) Actualiza balance (CPU-light, podemos publishOn paralelo si deseamos)
          return Mono.just(acc).publishOn(Schedulers.parallel())
              .map(a -> {
                riskRemoteClient.isAllowed(acc.getCurrency(), type, amount);
                BigDecimal newBal = "DEBIT".equals(type)
                    ? a.getBalance().subtract(amount) : a.getBalance().add(amount);
                a.setBalance(newBal);
                return a;
              })
              .flatMap(accountRepo::save)
              // 4) Persiste transacción
              .flatMap(saved -> txRepo.save(Transaction.builder()
                  .accountId(saved.getId())
                  .type(type)
                  .amount(amount)
                  .timestamp(Instant.now())
                  .status("OK")
                  .build()))
              // 5) Notifica por SSE
              .doOnNext(tx -> txSink.tryEmitNext(tx));
        });
  }

  /**
   * Retrieves all transactions belonging to a given account.
   *
   * @param accountNumber the account number
   * @return a {@link Flux} emitting all {@link Transaction} entries for the account
   */
  public Flux<Transaction> byAccount(String accountNumber) {
    return accountRepo.findByNumber(accountNumber)
        .switchIfEmpty(Mono.error(new BusinessException("account_not_found")))
        .flatMapMany(acc ->
            txRepo.findByAccountIdOrderByTimestampDesc(acc.getId()));
  }

  /**
   * Streams real-time transaction events to connected clients using Server-Sent Events (SSE).
   *
   * @return a {@link Flux} of {@link ServerSentEvent} containing {@link Transaction} updates
   */
  public Flux<ServerSentEvent<Transaction>> stream() {
    return txSink.asFlux()
        .map(tx -> ServerSentEvent.builder(tx).event("transaction").build());
  }
}
