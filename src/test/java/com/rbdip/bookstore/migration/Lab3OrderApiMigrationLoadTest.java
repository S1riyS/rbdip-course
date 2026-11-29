package com.rbdip.bookstore.migration;

import static org.assertj.core.api.Assertions.assertThat;

import com.rbdip.bookstore.BookstoreApplication;
import com.rbdip.bookstore.order.CreateOrderRequest;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.http.HttpStatus;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * ЛР3: собственный нагрузочный тест — HTTP к API заказов параллельно с накатом
 * contract-миграции lab3. Expand/backfill накатываются до старта приложения
 * (схема совместима с JPA); под нагрузкой выполняется финальный contract-шаг.
 */
@Testcontainers
class Lab3OrderApiMigrationLoadTest {

    private static final int API_WORKERS = 4;

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("bookstore_lab3_api_load")
            .withUsername("bookstore")
            .withPassword("bookstore");

    @Test
    void orderApiHasNoServerErrorsDuringLab3ContractMigration() throws Exception {
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setUrl(postgres.getJdbcUrl());
        dataSource.setUser(postgres.getUsername());
        dataSource.setPassword(postgres.getPassword());

        MigrationInfo[] all = flyway(dataSource, null).info().all();
        List<MigrationInfo> lab3 = Arrays.stream(all)
                .filter(m -> m.getDescription().toLowerCase(Locale.ROOT).contains("lab3"))
                .toList();
        assertThat(lab3).hasSizeGreaterThanOrEqualTo(2);
        String lastBeforeContract = all[all.length - 2].getVersion().getVersion();

        flyway(dataSource, lastBeforeContract).migrate();

        ConfigurableApplicationContext context = new SpringApplication(BookstoreApplication.class)
                .run(
                        "--server.port=0",
                        "--spring.flyway.enabled=false",
                        "--spring.datasource.url=" + postgres.getJdbcUrl(),
                        "--spring.datasource.username=" + postgres.getUsername(),
                        "--spring.datasource.password=" + postgres.getPassword());

        int port = context.getEnvironment().getProperty("local.server.port", Integer.class, 8080);
        TestRestTemplate rest = new TestRestTemplate();
        String base = "http://localhost:" + port;

        @SuppressWarnings("unchecked")
        Map<String, Object> productBody = rest.postForEntity(
                        base + "/products", Map.of("name", "Migration Load", "price", new BigDecimal("25.00")), Map.class)
                .getBody();
        Long productId = Long.valueOf(productBody.get("id").toString());

        CreateOrderRequest orderRequest = new CreateOrderRequest(
                "Petr Ivanov", "Nevsky 1", null, "regular", null,
                List.of(new CreateOrderRequest.Item(productId, 1)));

        List<Throwable> errors = new CopyOnWriteArrayList<>();
        AtomicBoolean keepCallingApi = new AtomicBoolean(true);
        CountDownLatch started = new CountDownLatch(API_WORKERS);
        ExecutorService apiPool = Executors.newFixedThreadPool(API_WORKERS);

        Runnable apiWorker = () -> {
            started.countDown();
            while (keepCallingApi.get()) {
                try {
                    var list = rest.getForEntity(base + "/orders", List.class);
                    if (list.getStatusCode().is5xxServerError()) {
                        errors.add(new IllegalStateException("GET /orders -> " + list.getStatusCode()));
                    }
                    var created = rest.postForEntity(base + "/orders", orderRequest, Map.class);
                    if (created.getStatusCode().is5xxServerError()) {
                        errors.add(new IllegalStateException("POST /orders -> " + created.getStatusCode()));
                    }
                } catch (Exception e) {
                    errors.add(e);
                }
            }
        };
        for (int i = 0; i < API_WORKERS; i++) {
            apiPool.submit(apiWorker);
        }
        started.await(5, TimeUnit.SECONDS);

        ExecutorService migratePool = Executors.newSingleThreadExecutor();
        migratePool.submit(() -> {
            try {
                flyway(dataSource, null).migrate();
            } catch (Exception e) {
                errors.add(e);
            }
        });
        migratePool.shutdown();
        migratePool.awaitTermination(60, TimeUnit.SECONDS);

        keepCallingApi.set(false);
        apiPool.shutdown();
        apiPool.awaitTermination(10, TimeUnit.SECONDS);

        var healthCheck = rest.getForEntity(base + "/orders", List.class);
        assertThat(healthCheck.getStatusCode()).isEqualTo(HttpStatus.OK);

        context.close();
        assertThat(errors).isEmpty();
    }

    private static Flyway flyway(PGSimpleDataSource dataSource, String target) {
        var config = Flyway.configure().dataSource(dataSource).locations("classpath:db/migration");
        if (target != null) {
            config.target(target);
        }
        return config.load();
    }
}