package com.bank.transactionsservice.legacy;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * Entity representing a risk control rule for debit transactions.
 *
 * <p>This rule defines transaction limits by currency, such as the maximum
 * allowed debit amount per transaction. It is used by the {@code RiskService}
 * to evaluate whether an operation should be approved or rejected.</p>
 *
 * <p>Example: a rule with currency = "USD" and maxDebitPerTx = 1000.00
 * means any debit transaction greater than $1000 will be denied.</p>
 */
@Entity
@Table(name = "risk_rules")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskRule {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  private String currency;
  private BigDecimal maxDebitPerTx;
}