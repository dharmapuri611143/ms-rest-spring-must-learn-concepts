package com.example.principal.shared.correlation;
import java.util.UUID; import org.slf4j.MDC; import org.springframework.http.server.reactive.ServerHttpRequest; import org.springframework.web.server.*; import reactor.core.publisher.Mono;
public class CorrelationWebFilter implements WebFilter {
  public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain){
    String cid=exchange.getRequest().getHeaders().getFirst(CorrelationConstants.CORRELATION_ID); if(cid==null||cid.isBlank()) cid=UUID.randomUUID().toString();
    ServerHttpRequest req=exchange.getRequest().mutate().header(CorrelationConstants.CORRELATION_ID,cid).build(); exchange.getResponse().getHeaders().set(CorrelationConstants.CORRELATION_ID,cid);
    String finalCid=cid; return chain.filter(exchange.mutate().request(req).build()).contextWrite(ctx->ctx.put(CorrelationConstants.CORRELATION_ID,finalCid)).doOnEach(s->MDC.put(CorrelationConstants.CORRELATION_ID,finalCid)).doFinally(s->MDC.remove(CorrelationConstants.CORRELATION_ID));
  }
}
