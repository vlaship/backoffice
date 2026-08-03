package dev.vlaship.backoffice.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class BusinessMetrics {

    private final Counter categoryCreated;
    private final Counter categoryUpdated;
    private final Counter categoryDeleted;
    private final Counter productCreated;
    private final Counter productUpdated;
    private final Counter productDeleted;
    private final Counter warehouseCreated;
    private final Counter warehouseUpdated;
    private final Counter warehouseDeleted;
    private final Counter authLogin;
    private final Counter authSignup;

    public BusinessMetrics(MeterRegistry registry) {
        categoryCreated  = Counter.builder("backoffice.category.created").description("Categories created").register(registry);
        categoryUpdated  = Counter.builder("backoffice.category.updated").description("Categories updated").register(registry);
        categoryDeleted  = Counter.builder("backoffice.category.deleted").description("Categories deleted").register(registry);
        productCreated   = Counter.builder("backoffice.product.created").description("Products created").register(registry);
        productUpdated   = Counter.builder("backoffice.product.updated").description("Products updated").register(registry);
        productDeleted   = Counter.builder("backoffice.product.deleted").description("Products deleted").register(registry);
        warehouseCreated = Counter.builder("backoffice.warehouse.created").description("Warehouses created").register(registry);
        warehouseUpdated = Counter.builder("backoffice.warehouse.updated").description("Warehouses updated").register(registry);
        warehouseDeleted = Counter.builder("backoffice.warehouse.deleted").description("Warehouses deleted").register(registry);
        authLogin        = Counter.builder("backoffice.auth.login").description("Login attempts").register(registry);
        authSignup       = Counter.builder("backoffice.auth.signup").description("Signup attempts").register(registry);
    }

    public void categoryCreated()  { categoryCreated.increment(); }
    public void categoryUpdated()  { categoryUpdated.increment(); }
    public void categoryDeleted()  { categoryDeleted.increment(); }
    public void productCreated()   { productCreated.increment(); }
    public void productUpdated()   { productUpdated.increment(); }
    public void productDeleted()   { productDeleted.increment(); }
    public void warehouseCreated() { warehouseCreated.increment(); }
    public void warehouseUpdated() { warehouseUpdated.increment(); }
    public void warehouseDeleted() { warehouseDeleted.increment(); }
    public void authLogin()        { authLogin.increment(); }
    public void authSignup()       { authSignup.increment(); }
}
