package com.bank.transactionsservice.seeder;

import com.bank.transactionsservice.legacy.RiskRule;
import com.bank.transactionsservice.legacy.RiskRuleRepository;
import com.bank.transactionsservice.model.Account;
import com.bank.transactionsservice.repository.AccountRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;


/**
 * Initializes sample data for the Transactions Service.
 *
 * <p>This component is executed at application startup to populate the MongoDB
 * collections with initial {@link Account} and {@link CommandLineRunner} data. It is
 * useful for local development, testing, and demonstration purposes.</p>
 *
 * <p>Note: In production environments, this component should be disabled to
 * prevent data overwriting.</p>
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
  private final RiskRuleRepository riskRepo;
  private final AccountRepository accountRepo;

  @Override
  public void run(String... args) {
    // Bloqueante (JPA)
    riskRepo.save(RiskRule.builder().currency("PEN").maxDebitPerTx(new
        BigDecimal("1500")).build());
    riskRepo.save(RiskRule.builder().currency("USD").maxDebitPerTx(new
        BigDecimal("500")).build());

    // Reactivo (Mongo)
    accountRepo.deleteAll()
        .thenMany(Flux.just(
            Account.builder()
                .number("001-0001")
                .holderName("Ana Peru")
                .currency("PEN")
                .balance(new BigDecimal("2000"))
                .build(),
            Account
                .builder()
                .number("001-0002")
                .holderName("Luis Acuña")
                .currency("PEN")
                .balance(new BigDecimal("800"))
                .build()
        ))
        .flatMap(accountRepo::save)
        .blockLast(); // solo para seed en arranque
  }
}
