package com.bank.transactionsservice.legacy;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing {@link RiskRule} entities.
 *
 * <p>This interface provides reactive CRUD operations for the Risk Service.
 * It extends {@link JpaRepository}, allowing non-blocking access
 * to Sql. Custom query methods can also be added when necessary.</p>
 *
 * <p>Example: findByRuleCode(String code)</p>
 */
public interface RiskRuleRepository extends JpaRepository<RiskRule, Long> {
  Optional<RiskRule> findFirstByCurrency(String currency);
}
