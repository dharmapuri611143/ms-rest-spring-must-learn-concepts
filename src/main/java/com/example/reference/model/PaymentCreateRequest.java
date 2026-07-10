package com.example.reference.model;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PaymentCreateRequest(
        @NotBlank String fromAccountId,
        @NotBlank String toAccountId,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @NotBlank String currency
) {}
