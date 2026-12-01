package com.vantage.erp.integration;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Supplier;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.vantage.erp.model.Product;
import com.vantage.erp.repository.ProductRepository;
import com.vantage.erp.service.ProductService;
import com.vantage.erp.dto.ProductRequestDTO;
import com.vantage.erp.dto.ProductResponseDTO;

import etm.core.monitor.EtmMonitor;
import etm.core.monitor.EtmPoint;
import etm.core.monitor.FlatMonitor;
import etm.core.renderer.SimpleTextRenderer;

//Medimos el rendimiento de la interacción entre los componentes reales de la aplicación.
@SpringBootTest
@ActiveProfiles("dev")
class ProductPerformanceIntegrationTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    private static EtmMonitor monitor;

    private static final int ITERATIONS = 50;
    private static final int WARMUP_ITERATIONS = 10;

    // Límites orientativos de tiempo medio en milisegundos
    private static final double MAX_TIME = 20.0;
    private static final double MAX_LIST_TIME = 50.0;

    private volatile Object result;

    // Almacenamos los IDs de los productos creados durante las pruebas
    private final List<Long> createdIds = new ArrayList<>();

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

    // Eliminamos únicamente los productos creados durante cada prueba
    @AfterEach
    void cleanUp() {
        if (!createdIds.isEmpty()) {
            productRepository.deleteAllByIdInBatch(createdIds);
            createdIds.clear();
        }
    }

    // Mide el tiempo medio de ejecución de una operación
    private double measure(String name, Supplier<?> operation) {

        // Calentamiento previo sin registrar los tiempos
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

    // Crea productos en la base de datos antes de iniciar la medición
    private List<Long> createProducts(int numberOfProducts) {
        List<Product> products = new ArrayList<>();

        for (int i = 0; i < numberOfProducts; i++) {
            Product product = new Product(
                    "Producto rendimiento " + i,
                    25,
                    new BigDecimal("299.99"),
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


    // findAll tests

    // Rendimiento del listado con pocos productos
    @Test
    void findAll_with10AdditionalProducts_performance() {
        createProducts(5);

        long numberOfProducts = productRepository.count();

        double average = measure(
                "findAll - " + numberOfProducts + " products",
                () -> productService.findAll());

        assertTrue(average <= MAX_TIME);
    }

    // Rendimiento del listado con una mayor cantidad de productos
    @Test
    void findAll_with1000AdditionalProducts_performance() {
        createProducts(995);

        long numberOfProducts = productRepository.count();

        double average = measure(
                "findAll - " + numberOfProducts + " products",
                () -> productService.findAll());

        assertTrue(average <= MAX_LIST_TIME);
    }


    // findById tests

    // Rendimiento de la búsqueda de un producto en la base de datos
    @Test
    void findById_performance() {
        Long id = createProducts(1).get(0);

        double average = measure("findById",
                () -> productService.findById(id));

        assertTrue(average <= MAX_TIME);
    }


    // save tests

    // Rendimiento de la creación y persistencia de productos
    @Test
    void save_performance() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto rendimiento", 25,
                new BigDecimal("299.99"), 10);

        double average = measure("save", () -> {
            ProductResponseDTO saved = productService.save(request);

            // Guardamos el ID para eliminar el producto al finalizar
            createdIds.add(saved.id());

            return saved;
        });

        assertTrue(average <= MAX_TIME);
    }


    // update tests

    // Rendimiento de la modificación de productos almacenados
    @Test
    void update_performance() {

        // Creamos un producto diferente para cada ejecución
        List<Long> ids = createProducts(
                WARMUP_ITERATIONS + ITERATIONS);

        Iterator<Long> iterator = ids.iterator();

        ProductRequestDTO request = new ProductRequestDTO(
                "Producto actualizado", 40,
                new BigDecimal("399.99"), 15);

        double average = measure("update",
                () -> productService.update(iterator.next(), request));

        assertTrue(average <= MAX_TIME);
    }


    // deleteById tests

    // Rendimiento de la eliminación de productos almacenados
    @Test
    void deleteById_performance() {

        // Creamos un producto para cada eliminación
        List<Long> ids = createProducts(
                WARMUP_ITERATIONS + ITERATIONS);

        Iterator<Long> iterator = ids.iterator();

        double average = measure("deleteById", () -> {
            productService.deleteById(iterator.next());
            return null;
        });

        assertTrue(average <= MAX_TIME);
    }


    // isStockCritical tests

    // Rendimiento de la recuperación y comprobación del stock
    @Test
    void isStockCritical_performance() {
        Long id = createProducts(1).get(0);

        double average = measure("findById and isStockCritical", () -> {
            Product product = productService.findById(id).orElseThrow();

            return productService.isStockCritical(product);
        });

        assertTrue(average <= MAX_TIME);
    }
}