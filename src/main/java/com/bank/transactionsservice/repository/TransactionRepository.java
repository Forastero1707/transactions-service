package com.bank.transactionsservice.repository;

import com.bank.transactionsservice.model.Transaction;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;


/**
 * Reactive repository interface for managing {@link Transaction} entities.
 *
 * <p>Provides reactive CRUD operations and custom query methods for transactions
 * within the banking system. Each transaction belongs to a specific account.</p>
 */
@Repository
public interface TransactionRepository extends ReactiveMongoRepository<Transaction, String> {
  Flux<Transaction> findByAccountIdOrderByTimestampDesc(String accountId);
}
