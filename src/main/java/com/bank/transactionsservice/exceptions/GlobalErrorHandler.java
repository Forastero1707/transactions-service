package com.bank.transactionsservice.exceptions;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import reactor.core.publisher.Mono;


/**
 * Global exception handler for the Transactions Service.
 *
 * <p>This class centralizes the handling of all exceptions thrown within the
 * service layer or controllers. It converts exceptions into meaningful HTTP
 * responses that can be returned to clients in a consistent format.</p>
 *
 * <p>It catches both custom exceptions (like {@link BusinessException})
 * and generic unexpected exceptions.</p>
 */
@RestControllerAdvice
public class GlobalErrorHandler {
  @ExceptionHandler(BusinessException.class)
  public Mono<ResponseEntity<Map<String, Object>>> handleBiz(BusinessException ex) {
    return Mono.just(ResponseEntity.badRequest().body(Map.of("error",
        ex.getMessage())));
  }

  @ExceptionHandler(Exception.class)
  public Mono<ResponseEntity<Map<String, Object>>> handleGen(Exception ex) {
    return Mono.just(ResponseEntity.status(500).body(Map.of("error",
        "internal_error")));
  }
}