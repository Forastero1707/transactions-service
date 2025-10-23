package com.bank.transactionsservice.service;

import org.apache.logging.log4j.ThreadContext;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * Provides reactive context propagation for logging correlation IDs.
 *
 * <p>This component ensures that the correlation ID (stored in Reactor's {@code Context})
 * is propagated to the Log4j {@link ThreadContext} for proper inclusion in log statements.
 * This is essential for maintaining traceability across asynchronous reactive flows.</p>
 *
 * <p>Usage example:</p>
 * <pre>{@code
 * logContext.withMdc(service.someReactiveOperation())
 *     .subscribe();
 * }</pre>
 *
 * <p>Implements a cross-cutting concern commonly used in reactive microservice
 * architectures for distributed tracing.</p>
 */
@Component
public class LogContext {

  /**
   * Wraps a reactive {@link Mono} and binds the correlation ID from the Reactor
   * {@code Context} into the Log4j {@link ThreadContext}.
   *
   * <p>This allows log statements within the reactive chain to automatically include
   * the correlation ID, even across thread boundaries.</p>
   *
   * @param mono the reactive {@link Mono} to be executed within the MDC context
   * @param <T>  the type of the emitted element
   * @return a {@link Mono} that ensures proper MDC propagation
   */
  public <T> Mono<T> withMdc(Mono<T> mono) {
    return mono.deferContextual(ctx -> {
      String corr = ctx.getOrDefault("corrId", "na").toString();
      ThreadContext.put("corrId", corr);
      return mono.doFinally(sig -> ThreadContext.remove("corrId"));
    });
  }
}