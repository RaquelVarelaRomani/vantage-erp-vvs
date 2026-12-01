package com.vantage.erp.service;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import com.vantage.erp.model.Product;
import com.vantage.erp.repository.ProductRepository;
import com.vantage.erp.dto.ProductRequestDTO;

import etm.core.monitor.EtmMonitor;
import etm.core.monitor.EtmPoint;
import etm.core.monitor.FlatMonitor;
import etm.core.renderer.SimpleTextRenderer;

//Medimos el rendimiento del servicio de forma aislada, sin incluir el coste del acceso a la base de datos.
class ProductServicePerformanceTest {

    private ProductRepository productRepository;
    private ProductService productService;
    private Product product;

    private static EtmMonitor monitor;

    private static final int ITERATIONS = 50;
    private static final int WARMUP_ITERATIONS = 10;

    // Límites orientativos de tiempo promedio en milisegundos
    private static final double MAX_TIME = 5.0;

    // Guarda el resultado para evitar que se descarte la operación
    private volatile Object result;

    // Iniciamos JETM antes de ejecutar las pruebas
    @BeforeAll
    static void startMonitor() {
        monitor = new FlatMonitor();
        monitor.start();
    }

    // Mostramos los resultados y detenemos JETM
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
        // Simulamos el repositorio para aislar el servicio
        productRepository = mock(ProductRepository.class);
        productService = new ProductService(productRepository);

        product = new Product(
                "Monitor 4K", 25,
                new BigDecimal("299.99"), 10);

        product.setId(10L);
        product.setCreatedAt(
                OffsetDateTime.parse("2026-11-28T10:00:00+01:00"));
    }

    // Mide el tiempo medio de ejecución de una operación
    private double measure(String name, Supplier<?> operation) {

        // Ejecutamos primero la operación sin medirla para reducir el efecto de la inicialización de Java
        for (int i = 0; i < WARMUP_ITERATIONS; i++) {
            result = operation.get();
        }

        double totalTime = 0;

        for (int i = 0; i < ITERATIONS; i++) {
            // Iniciamos la medición
            EtmPoint point = monitor.createPoint(name);

            try {
                result = operation.get();
            } finally {
                // Finalizamos y registramos la medición
                point.collect();
            }

            totalTime += point.getTransactionTime();
        }

        return totalTime / ITERATIONS;
    }

    // Genera una lista con la cantidad de productos indicada
    private List<Product> createProducts(int numberOfProducts) {
        List<Product> products = new ArrayList<>();

        for (int i = 0; i < numberOfProducts; i++) {
            Product item = new Product(
                    "Producto " + i, 25,
                    new BigDecimal("299.99"), 10);

            item.setId(i + 1L);
            item.setCreatedAt(product.getCreatedAt());
            products.add(item);
        }

        return products;
    }


    // findAll tests

    // Rendimiento del listado con pocos productos
    @Test
    void findAll_with10Products_performance() {
        when(productRepository.findAll())
                .thenReturn(createProducts(10));

        double average = measure("findAll - 10 products",
                () -> productService.findAll());

        assertTrue(average <= MAX_TIME);
    }

    // Rendimiento del listado con una mayor cantidad de productos
    @Test
    void findAll_with1000Products_performance() {
        when(productRepository.findAll())
                .thenReturn(createProducts(1000));

        double average = measure("findAll - 1000 products",
                () -> productService.findAll());

        assertTrue(average <= MAX_TIME);
    }


    // findById tests

    // Rendimiento de la búsqueda de un producto existente
    @Test
    void findById_performance() {
        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        double average = measure("findById",
                () -> productService.findById(10L));

        assertTrue(average <= MAX_TIME);
    }


    // save tests

    // Rendimiento de la creación de un producto
    @Test
    void save_performance() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Monitor 4K", 25,
                new BigDecimal("299.99"), 10);

        // Simulamos el guardado del producto
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> {
                    Product saved = invocation.getArgument(0);
                    saved.setId(10L);
                    saved.setCreatedAt(product.getCreatedAt());
                    return saved;
                });

        double average = measure("save",
                () -> productService.save(request));

        assertTrue(average <= MAX_TIME);
    }


    // update tests

    // Rendimiento de la modificación de un producto
    @Test
    void update_performance() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Gaming Monitor", 40,
                new BigDecimal("399.99"), 15);

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        double average = measure("update",
                () -> productService.update(10L, request));

        assertTrue(average <= MAX_TIME);
    }


    // deleteById tests

    // Rendimiento de la eliminación de un producto
    @Test
    void deleteById_performance() {
        double average = measure("deleteById", () -> {
            productService.deleteById(10L);
            return null;
        });

        assertTrue(average <= MAX_TIME);
    }


    // isStockCritical tests

    // Rendimiento de la comprobación de stock de 1000 productos
    @Test
    void isStockCritical_performance() {
        List<Product> products = createProducts(1000);

        // Introducimos productos con diferentes cantidades de stock
        for (int i = 0; i < products.size(); i++) {
            products.get(i).setStockQuantity(i % 20);
        }

        double average = measure("isStockCritical - 1000 products", () -> {
            int criticalCount = 0;

            for (Product item : products) {
                if (productService.isStockCritical(item)) {
                    criticalCount++;
                }
            }

            return criticalCount;
        });

        assertTrue(average <= MAX_TIME);
    }
}