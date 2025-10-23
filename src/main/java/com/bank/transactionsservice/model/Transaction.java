package com.bank.transactionsservice.model;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Represents a financial transaction within the banking system.
 *
 * <p>This entity records all movements of money related to a bank account,
 * including deposits, withdrawals, payments, and credit card consumptions.</p>
 *
 * <p>Each transaction is linked to a specific account and contains details such as
 * the transaction type, amount, and timestamp.</p>
 *
 * <p>Part of the <b>Transaction Service</b> in the BankX microservices architecture.</p>
 */
@Document("transactions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
  @Id
  private String id;
  private String accountId;
  private String type;      // "CREDIT" or "DEBIT"
  private BigDecimal amount;
  private Instant timestamp;
  private String status;    // "OK" or "REJECTED"
  private String reason;    // null if OK
}

