package com.example.reference.postgres;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;

class PaymentEntityTest {
    @Test
    void canMoveToPendingReconciliation() {
        PaymentEntity p = PaymentEntity.initiated("p1", "bank1", "k1", "A", "B", new BigDecimal("10.00"), "INR");
        p.pendingReconciliation("timeout");
        assertThat(p.getStatus()).isEqualTo(PaymentStatus.PENDING_RECONCILIATION);
    }
}
