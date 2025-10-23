package com.bank.transactionsservice.seeder;

import com.bank.transactionsservice.legacy.RiskRule;
import com.bank.transactionsservice.legacy.RiskRuleRepository;
import com.bank.transactionsservice.model.Account;
import com.bank.transactionsservice.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DataSeederTest {

  private RiskRuleRepository riskRepo;
  private AccountRepository accountRepo;
  private DataSeeder dataSeeder;

  @BeforeEach
  void setUp() {
    riskRepo = Mockito.mock(RiskRuleRepository.class);
    accountRepo = Mockito.mock(AccountRepository.class);
    dataSeeder = new DataSeeder(riskRepo, accountRepo);
  }

  @Test
  void testRun_ShouldSeedRiskRulesAndAccounts() {
    // Arrange mocks
    when(riskRepo.save(any(RiskRule.class))).thenAnswer(inv -> inv.getArgument(0));
    when(accountRepo.deleteAll()).thenReturn(Mono.empty());
    when(accountRepo.save(any(Account.class)))
        .thenAnswer(inv -> Mono.just(inv.getArgument(0)));

    // Act
    dataSeeder.run();

    // Assert riskRepo.save() called twice
    ArgumentCaptor<RiskRule> riskCaptor = ArgumentCaptor.forClass(RiskRule.class);
    verify(riskRepo, times(2)).save(riskCaptor.capture());
    List<RiskRule> savedRules = riskCaptor.getAllValues();
    assertEquals(2, savedRules.size());
    assertTrue(savedRules.stream().anyMatch(r -> r.getCurrency().equals("PEN")));
    assertTrue(savedRules.stream().anyMatch(r -> r.getCurrency().equals("USD")));

    // Assert accountRepo.deleteAll() called once
    verify(accountRepo, times(1)).deleteAll();

    // Assert accountRepo.save() called twice
    ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
    verify(accountRepo, times(2)).save(accountCaptor.capture());
    List<Account> savedAccounts = accountCaptor.getAllValues();

    assertEquals(2, savedAccounts.size());
    assertTrue(savedAccounts.stream().anyMatch(a -> a.getHolderName().equals("Ana Peru")));
    assertTrue(savedAccounts.stream().anyMatch(a -> a.getHolderName().equals("Luis Acuña")));
  }
}
