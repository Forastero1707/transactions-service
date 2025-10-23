package com.bank.transactionsservice.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom exception used to represent business rule violations
 * in the banking transaction domain.
 *
 * <p>This exception is thrown when a specific business condition
 * (such as insufficient balance, exceeded transaction limit, or invalid operation)
 * prevents completing the requested action.</p>
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class BusinessException extends RuntimeException {
  public BusinessException(String message) {
    super(message);
  }
}