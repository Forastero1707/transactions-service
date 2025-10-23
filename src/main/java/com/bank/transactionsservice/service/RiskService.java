package com.bank.transactionsservice.service;

import com.bank.transactionsservice.legacy.RiskRule;
import com.bank.transactionsservice.legacy.RiskRuleRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;


/**
 * Service responsible for performing risk evaluation logic for transactions.
 *
 * <p>This service queries the {@link RiskRuleRepository} to retrieve the maximum
 * permitted amount per transaction, and determines whether a transaction is
 * allowed based on that rule.</p>
 *
 * <p>Applies the **Single Responsibility Principle (SRP)** by handling only
 * business logic related to risk validation, and delegates persistence to the repository.</p>
 *
 * <p>Also demonstrates good reactive practices by running blocking calls in
 * {@link Schedulers#boundedElastic()}.</p>
 */
@Service
@RequiredArgsConstructor
public class RiskService {
  private final RiskRuleRepository riskRepo;

  /**
   * Validates whether a transaction is allowed according to configured risk rules.
   *
   * <p>Looks up the maximum allowed debit per transaction for the given currency,
   * compares it to the requested amount, and returns {@code true} if the transaction
   * is within limits. Credit transactions are always allowed.</p>
   *
   * <p>This method wraps blocking JPA calls inside a {@link Mono#fromCallable}
   * and schedules them on the elastic thread pool to avoid blocking the event loop.</p>
   *
   * @param currency the transaction currency (e.g., "USD", "PEN")
   * @param type     the transaction type (e.g., "DEBIT" or "CREDIT")
   * @param amount   the transaction amount to evaluate
   * @return a {@link Mono} emitting {@code true} if allowed, {@code false} otherwise
   */
  public Mono<Boolean> isAllowed(String currency, String type, BigDecimal
      amount) {
    return Mono.fromCallable(() ->
            riskRepo.findFirstByCurrency(currency)
                .map(RiskRule::getMaxDebitPerTx)
                .orElse(new BigDecimal("0")))
        .subscribeOn(Schedulers.boundedElastic()) // bloqueante a elastic
        .map(max -> {
          if ("DEBIT".equalsIgnoreCase(type)) {
            return amount.compareTo(max) <= 0;
          }
          return true;
        });
  }
}
