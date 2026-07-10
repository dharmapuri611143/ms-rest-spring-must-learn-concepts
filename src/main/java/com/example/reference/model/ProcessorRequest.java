package com.example.reference.model;

import java.math.BigDecimal;

public record ProcessorRequest(String paymentId, String fromAccountId, String toAccountId, BigDecimal amount, String currency) {}
