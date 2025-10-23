package com.bank.transactionsservice.repository;

import com.bank.transactionsservice.model.Account;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

/**
 * Reactive repository interface for managing {@link Account} entities.
 *
 * <p>This repository provides standard CRUD operations for bank accounts using
 * Spring Data Reactive MongoDB. It serves as the data access layer for the
 * Account domain within the Transaction Service.</p>
 */
@Repository
public interface AccountRepository extends ReactiveMongoRepository<Account, String> {
  Mono<Account> findByNumber(String number);
}