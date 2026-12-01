package com.vantage.erp.service;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.vantage.erp.controller.InventoryController;
import com.vantage.erp.controller.SalesController;
import com.vantage.erp.model.Product;
import com.vantage.erp.repository.ProductRepository;

import etm.core.monitor.EtmMonitor;
import etm.core.monitor.EtmPoint;
import etm.core.monitor.FlatMonitor;
import etm.core.renderer.SimpleTextRenderer;

class ForecastingServicePerformanceTest {

    private ProductRepository productRepository;
    private ForecastingService forecastingService;
    private SalesController salesController;
    private InventoryController inventoryController;
    private Product product;

    private static EtmMonitor monitor;

    private static final int ITERATIONS = 50;
    private static final int WARMUP_ITERATIONS = 10;
    private static final double MAX_TIME = 5.0;

    private volatile Object result;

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

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        forecastingService = new ForecastingService(productRepository);
        salesController = new SalesController();
        inventoryController = new InventoryController();

        product = new Product(
                "MacBook Pro", 25,
                new BigDecimal("1999.99"), 10);
        product.setId(1L);
        product.setCreatedAt(OffsetDateTime.parse("2026-11-28T10:00:00+01:00"));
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

    private List<Product> createProducts(int numberOfProducts) {
        List<Product> products = new ArrayList<>();

        for (int i = 0; i < numberOfProducts; i++) {
            Product item = new Product(
                    "Producto " + i, (i % 30) + 1,
                    new BigDecimal("149.99"), 10);
            item.setId(i + 1L);
            item.setCreatedAt(product.getCreatedAt());
            products.add(item);
        }

        return products;
    }
// predict tests

    @Test
    void predict_existingProduct_performance() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        double average = measure("predict - existing product",
                () -> forecastingService.predict(1L));

        assertTrue(average <= MAX_TIME);
    }

    @Test
    void predict_nonExistentProduct_performance() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        double average = measure("predict - non existent product",
                () -> forecastingService.predict(999L));

        assertTrue(average <= MAX_TIME);
    }

// forecastSummary tests

    @Test
    void forecastSummary_with10Products_performance() {
        when(productRepository.findAll()).thenReturn(createProducts(10));

        double average = measure("forecastSummary - 10 products",
                () -> forecastingService.forecastSummary());

        assertTrue(average <= MAX_TIME);
    }

    @Test
    void forecastSummary_with1000Products_performance() {
        when(productRepository.findAll()).thenReturn(createProducts(1000));

        double average = measure("forecastSummary - 1000 products",
                () -> forecastingService.forecastSummary());

        assertTrue(average <= MAX_TIME);
    }

// Sales e  Inventory 

    @Test
    void getSales_performance() {
        double average = measure("getSales",
                () -> salesController.getSales());

        assertTrue(average <= MAX_TIME);
    }

    @Test
    void getInventoryMovements_performance() {
        double average = measure("getInventoryMovements",
                () -> inventoryController.getInventoryMovements());

        assertTrue(average <= MAX_TIME);
    }
}