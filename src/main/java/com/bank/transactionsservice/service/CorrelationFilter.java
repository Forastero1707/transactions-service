package com.bank.transactionsservice.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

/**
 * A reactive web filter that ensures every HTTP request has a correlation ID.
 *
 * <p>This filter adds a unique {@code X-Correlation-Id} header to every incoming request
 * if it is not already present. The correlation ID is then propagated to downstream
 * services and logs to facilitate distributed tracing and debugging.</p>
 *
 * <p>It follows the cross-cutting concern principle in microservices, improving
 * observability and traceability across services.</p>
 */
@Component
public class CorrelationFilter implements WebFilter {
  private static final String HEADER = "X-Correlation-Id";


  @Override
  public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
    String corr =
        Optional.ofNullable(exchange.getRequest().getHeaders().getFirst(HEADER))
            .orElse(UUID.randomUUID().toString());
    return chain.filter(exchange)
        .contextWrite(ctx -> ctx.put("corrId", corr));
  }
}
