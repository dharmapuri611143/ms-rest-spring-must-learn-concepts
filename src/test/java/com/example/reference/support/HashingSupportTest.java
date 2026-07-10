package com.example.reference.support;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class HashingSupportTest {
    @Test
    void sameInputProducesSameHash() {
        assertThat(HashingSupport.sha256("abc")).isEqualTo(HashingSupport.sha256("abc"));
    }
}
