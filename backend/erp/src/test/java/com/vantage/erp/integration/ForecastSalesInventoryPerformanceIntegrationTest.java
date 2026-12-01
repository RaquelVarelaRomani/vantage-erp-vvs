package com.vantage.erp.integration;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.vantage.erp.controller.InventoryController;
import com.vantage.erp.controller.ProductController;
import com.vantage.erp.controller.SalesController;
import com.vantage.erp.model.Product;
import com.vantage.erp.repository.ProductRepository;
import com.vantage.erp.service.ForecastingService;

import etm.core.monitor.EtmMonitor;
import etm.core.monitor.EtmPoint;
import etm.core.monitor.FlatMonitor;
import etm.core.renderer.SimpleTextRenderer;

@SpringBootTest
@ActiveProfiles("dev")
class ForecastSalesInventoryPerformanceIntegrationTest {

    @Autowired
    private ForecastingService forecastingService;

    @Autowired
    private ProductController productController;

    @Autowired
    private SalesController salesController;

    @Autowired
    private InventoryController inventoryController;

    @Autowired
    private ProductRepository productRepository;

    private static EtmMonitor monitor;

    private static final int ITERATIONS = 50;
    private static final int WARMUP_ITERATIONS = 10;
    private static final double MAX_TIME = 20.0;
    private static final double MAX_LIST_TIME = 50.0;

    private volatile Object result;

    private final List<Long> createdIds = new ArrayList<>();

    @BeforeAll
    static void startMonitor() {
        monitor = new FlatMonitor();
        monitor.start();
    }

    @AfterAll
    static void stopMonitor() {
        try {
            monitor.render(new SimpleTextRenderer());
        } finally {
            monitor.stop();
        }
    }

    @AfterEach
    void cleanUp() {
        if (!createdIds.isEmpty()) {
            productRepository.deleteAllByIdInBatch(createdIds);
            createdIds.clear();
        }
    }

    private double measure(String name, Supplier<?> operation) {
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            result = operation.get();
        }

        double totalTime = 0;

        for (int i = 0; i < ITERATIONS; i++) {
            EtmPoint point = monitor.createPoint(name);

            try {
                result = operation.get();
            } finally {
                point.collect();
            }

            totalTime += point.getTransactionTime();
        }

        return totalTime / ITERATIONS;
    }

    private List<Long> createProducts(int numberOfProducts) {
        List<Product> products = new ArrayList<>();

        for (int i = 0; i < numberOfProducts; i++) {
            Product product = new Product(
                    "Producto forecast rendimiento " + i,
                    (i % 30) + 1,
                    new BigDecimal("199.99"),
                    10);

            products.add(product);
        }

        List<Long> ids = new ArrayList<>();

        for (Product product : productRepository.saveAll(products)) {
            ids.add(product.getId());
        }

        createdIds.addAll(ids);

        return ids;
    }

// Forecasting

    @Test
    void predict_existingProduct_performance() {
        Long id = createProducts(1).get(0);

        double average = measure("predict - existing product (DB)",
                () -> forecastingService.predict(id));

        assertTrue(average <= MAX_TIME);
    }

    @Test
    void predict_nonExistentProduct_performance() {
        double average = measure("predict - non existent product (DB)",
                () -> forecastingService.predict(999999L));

        assertTrue(average <= MAX_TIME);
    }

    @Test
    void forecastSummary_with10AdditionalProducts_performance() {
        createProducts(5);

        long numberOfProducts = productRepository.count();

        double average = measure(
                "forecastSummary - " + numberOfProducts + " products (DB)",
                () -> forecastingService.forecastSummary());

        assertTrue(average <= MAX_TIME);
    }

    @Test
    void forecastSummary_with1000AdditionalProducts_performance() {
        createProducts(995);

        long numberOfProducts = productRepository.count();

        double average = measure(
                "forecastSummary - " + numberOfProducts + " products (DB)",
                () -> forecastingService.forecastSummary());

        assertTrue(average <= MAX_LIST_TIME);
    }

// Controllers

    @Test
    void productControllerForecastSummary_performance() {
        double average = measure("ProductController.getForecastSummary",
                () -> productController.getForecastSummary());

        assertTrue(average <= MAX_TIME);
    }

    @Test
    void salesControllerGetSales_performance() {
        double average = measure("SalesController.getSales",
                () -> salesController.getSales());

        assertTrue(average <= MAX_TIME);
    }

    @Test
    void inventoryControllerGetMovements_performance() {
        double average = measure("InventoryController.getInventoryMovements",
                () -> inventoryController.getInventoryMovements());

        assertTrue(average <= MAX_TIME);
    }
}