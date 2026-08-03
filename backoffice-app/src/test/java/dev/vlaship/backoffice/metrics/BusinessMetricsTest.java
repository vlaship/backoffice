package dev.vlaship.backoffice.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BusinessMetricsTest {

    private SimpleMeterRegistry registry;
    private BusinessMetrics metrics;

    @BeforeEach
    void setUp() {
        registry = new SimpleMeterRegistry();
        metrics = new BusinessMetrics(registry);
    }

    @Test
    void allCountersAreRegistered() {
        assertThat(registry.find("backoffice.category.created").counter()).isNotNull();
        assertThat(registry.find("backoffice.category.updated").counter()).isNotNull();
        assertThat(registry.find("backoffice.category.deleted").counter()).isNotNull();
        assertThat(registry.find("backoffice.product.created").counter()).isNotNull();
        assertThat(registry.find("backoffice.product.updated").counter()).isNotNull();
        assertThat(registry.find("backoffice.product.deleted").counter()).isNotNull();
        assertThat(registry.find("backoffice.warehouse.created").counter()).isNotNull();
        assertThat(registry.find("backoffice.warehouse.updated").counter()).isNotNull();
        assertThat(registry.find("backoffice.warehouse.deleted").counter()).isNotNull();
        assertThat(registry.find("backoffice.auth.login").counter()).isNotNull();
        assertThat(registry.find("backoffice.auth.signup").counter()).isNotNull();
    }

    @Test
    void categoryCreatedIncrements() {
        metrics.categoryCreated();
        assertThat(registry.find("backoffice.category.created").counter())
                .isNotNull()
                .extracting(Counter::count)
                .isEqualTo(1.0);
    }

    @Test
    void productDeletedIncrements() {
        metrics.productDeleted();
        metrics.productDeleted();
        assertThat(registry.find("backoffice.product.deleted").counter())
                .isNotNull()
                .extracting(Counter::count)
                .isEqualTo(2.0);
    }
}
