package com.bank.transactionsservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import lombok.Data;


/**
 * Represents a request to create a transaction.
 * Contains essential data such as the account ID and transaction amount.
 *
 * <p>Used by the POST /accounts/{id}/transactions endpoint.</p>
 */
@Data
public class CreateTxRequest {
  @NotBlank
  private String accountNumber;
  @NotBlank
  private String type; // CREDIT/DEBIT
  @NotNull
  @DecimalMin("0.01")
  private BigDecimal amount;
}
