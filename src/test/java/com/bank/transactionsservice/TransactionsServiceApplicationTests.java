package com.bank.transactionsservice;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifica que el contexto de Spring Boot pueda cargarse correctamente.
 */
@SpringBootTest
class TransactionsServiceApplicationTest {

  @Mock
  private ApplicationContext context;

  @Test
  void mainMethodRunsApplication() {
    // Llama al método main y asegura que no lanza excepciones.
    assertDoesNotThrow(() -> {
      TransactionsServiceApplication.main(new String[] {});
    });
  }

  @Test
  void contextLoads() {
    // Si el contexto se carga sin excepciones, la prueba pasa.
    assertTrue(true);
  }
}
