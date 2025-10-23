package com.bank.transactionsservice.controller;

import com.bank.transactionsservice.dto.CreateTxRequest;
import com.bank.transactionsservice.model.Transaction;
import com.bank.transactionsservice.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * REST controller that exposes reactive endpoints for managing transactions.
 *
 * <p>This controller provides APIs to:</p>
 * <ul>
 *   <li>Create new transactions (debit/credit).</li>
 *   <li>List transactions for a given account.</li>
 *   <li>Stream live transaction events using Server-Sent Events (SSE).</li>
 * </ul>
 *
 * <p>Implements non-blocking reactive endpoints using {@link Mono} and {@link Flux}.</p>
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TransactionController {
  private final TransactionService service;

  @PostMapping("/transactions")
  public Mono<ResponseEntity<Transaction>> create(@Valid @RequestBody
                                                  CreateTxRequest req) {
    return service.create(req).map(t ->
        ResponseEntity.status(HttpStatus.CREATED).body(t));
  }

  @GetMapping("/transactions")
  public Flux<Transaction> list(@RequestParam String accountNumber) {
    return service.byAccount(accountNumber);
  }

  @GetMapping(value = "/stream/transactions", produces =
      MediaType.TEXT_EVENT_STREAM_VALUE)
  public Flux<ServerSentEvent<Transaction>> stream() {
    return service.stream();
  }
}
