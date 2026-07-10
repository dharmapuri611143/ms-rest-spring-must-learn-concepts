package com.example.principal.shared.api; import java.time.Instant; import java.util.Map;
public record ApiError(String code,String message,String correlationId,Instant timestamp,Map<String,Object> details){ public static ApiError of(String c,String m,String cid){ return new ApiError(c,m,cid,Instant.now(),Map.of());}}
