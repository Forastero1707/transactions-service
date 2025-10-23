package com.bank.transactionsservice.model;

import jakarta.persistence.Id;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Document;


/**
 * Represents a bank account within the system.
 *
 * <p>This entity stores core information about an account such as its number,
 * type, currency, balance, and relationships to its owners and authorized signers.</p>
 *
 * <p>Each account belongs to a customer (or multiple customers in the case of business accounts)
 * and can be associated with transactions such as deposits, withdrawals, or payments.</p>
 *
 * <p>Part of the <b>Account Service</b> in the BankX microservices architecture.</p>
 */
@Document("accounts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Account {
  @Id
  private String id;
  private String number;
  private String holderName;
  private String currency; // "PEN" / "USD"
  private BigDecimal balance;
}
