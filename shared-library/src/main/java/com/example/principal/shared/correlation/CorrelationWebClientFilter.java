package com.example.principal.shared.correlation;
import org.springframework.web.reactive.function.client.*; import reactor.core.publisher.Mono;
public final class CorrelationWebClientFilter { private CorrelationWebClientFilter(){} public static ExchangeFilterFunction filter(){ return (request,next)->Mono.deferContextual(ctx->{ String cid=ctx.getOrDefault(CorrelationConstants.CORRELATION_ID,"missing"); return next.exchange(ClientRequest.from(request).header(CorrelationConstants.CORRELATION_ID,cid).build());});}}
