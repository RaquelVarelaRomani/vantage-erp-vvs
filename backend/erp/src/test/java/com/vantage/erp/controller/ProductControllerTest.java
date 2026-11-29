package com.vantage.erp.controller;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataAccessResourceFailureException;

import com.vantage.erp.dto.ProductRequestDTO;
import com.vantage.erp.dto.ProductResponseDTO;
import com.vantage.erp.service.ProductService;
import com.vantage.erp.service.ForecastingService;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.lifecycle.BeforeTry;
import net.jqwik.api.constraints.LongRange;
import net.jqwik.api.constraints.StringLength;
import net.jqwik.api.constraints.AlphaChars;

class ProductControllerTest {

    private ProductService productService;
    private ForecastingService forecastingService;
    private ProductController productController;

    private ProductRequestDTO productRequest;
    private ProductResponseDTO productResponse;

    @BeforeEach
    @BeforeTry
    void setUp() {
        productService = mock(ProductService.class);
        forecastingService = mock(ForecastingService.class);

        productController = new ProductController(
                productService, forecastingService
        );

        productRequest = new ProductRequestDTO(
                "Monitor 4K",
                25,
                new BigDecimal("299.99"),
                10
        );

        productResponse = new ProductResponseDTO(
                10L,
                "Monitor 4K",
                25,
                new BigDecimal("299.99"),
                10,
                OffsetDateTime.parse("2026-11-28T10:00:00+01:00")
        );
    }


    // getAllProducts tests

    //Código HTTP 200 OK
    @Test
    void shouldReturnOkWhenGettingAllProducts() {
        when(productService.findAll())
                .thenReturn(List.of(productResponse));

        ResponseEntity<List<ProductResponseDTO>> result =
                productController.getAllProducts();

        assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    // Valor frontera
    @Test
    void shouldReturnEmptyListWhenNoProductsExist() {
        when(productService.findAll())
                .thenReturn(List.of());

        ResponseEntity<List<ProductResponseDTO>> result =
                productController.getAllProducts();

        assertEquals(List.of(), result.getBody());
    }

    // Próximo a frontera
    @Test
    void shouldReturnOneProductWhenOnlyOneExists() {
        when(productService.findAll())
                .thenReturn(List.of(productResponse));

        ResponseEntity<List<ProductResponseDTO>> result =
                productController.getAllProducts();

        assertEquals(List.of(productResponse), result.getBody());
    }

    // Próximo a frontera
    @Test
    void shouldReturnTwoProductsWhenTwoExist() {
        ProductResponseDTO secondProduct = new ProductResponseDTO(
                11L,
                "Keyboard",
                15,
                new BigDecimal("49.99"),
                5,
                productResponse.createdAt()
        );

        List<ProductResponseDTO> products =
                List.of(productResponse, secondProduct);

        when(productService.findAll()).thenReturn(products);

        ResponseEntity<List<ProductResponseDTO>> result =
                productController.getAllProducts();

        assertEquals(products, result.getBody());
    }

    // Aleatorio y partición equivalente: varios productos
    @Property(tries = 50)
    void shouldReturnRandomNumberOfProducts(
            @ForAll @IntRange(min = 3, max = 100)
            int numberOfProducts) {

        List<ProductResponseDTO> products = new ArrayList<>();

        for (int i = 0; i < numberOfProducts; i++) {
            ProductResponseDTO newProduct = new ProductResponseDTO(
                    (long) i + 1,
                    "Product " + i,
                    25,
                    new BigDecimal("299.99"),
                    10,
                    productResponse.createdAt()
            );

            products.add(newProduct);
        }

        when(productService.findAll()).thenReturn(products);

        ResponseEntity<List<ProductResponseDTO>> result =
                productController.getAllProducts();

        assertEquals(products, result.getBody());
    }

    // Caso excepcional, propagación de excepciones del servicio
    @Test
    void shouldPropagateServiceExceptionWhenGettingAllProducts() {
        when(productService.findAll())
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(
                RuntimeException.class,
                () -> productController.getAllProducts()
        );
    }




    // createProduct tests

    // Código HTTP 200 OK
    @Test
    void shouldReturnOkWhenCreatingProduct() {
        when(productService.save(productRequest))
                .thenReturn(productResponse);

        ResponseEntity<ProductResponseDTO> result =
                productController.createProduct(productRequest);

        assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    // Partición equivalente: creación válida
    @Test
    void shouldReturnSavedProductWhenCreatingProduct() {
        when(productService.save(productRequest))
                .thenReturn(productResponse);

        ResponseEntity<ProductResponseDTO> result =
                productController.createProduct(productRequest);

        assertEquals(productResponse, result.getBody());
    }

    @Test
    void shouldPassCorrectRequestToServiceWhenCreatingProduct() {
        when(productService.save(productRequest))
                .thenReturn(productResponse);

        productController.createProduct(productRequest);

        verify(productService).save(productRequest);
    }

    // Valor frontera
    @Test
    void shouldCreateProductWithZeroStockQuantity() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Monitor 4K", 0, new BigDecimal("299.99"), 10
        );

        ProductResponseDTO expected = new ProductResponseDTO(
                10L, "Monitor 4K", 0, new BigDecimal("299.99"),
                10, productResponse.createdAt()
        );

        when(productService.save(request)).thenReturn(expected);

        ResponseEntity<ProductResponseDTO> result =
                productController.createProduct(request);

        assertEquals(expected, result.getBody());
    }

    // Próximo a frontera
    @Test
    void shouldCreateProductWithStockQuantityOfOne() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Monitor 4K", 1, new BigDecimal("299.99"), 10
        );

        ProductResponseDTO expected = new ProductResponseDTO(
                10L, "Monitor 4K", 1, new BigDecimal("299.99"),
                10, productResponse.createdAt()
        );

        when(productService.save(request)).thenReturn(expected);

        ResponseEntity<ProductResponseDTO> result =
                productController.createProduct(request);

        assertEquals(expected, result.getBody());
    }

    // Aleatorio y partición equivalente: creación válida
    @Property(tries = 50)
    void shouldCreateProductWithRandomValidData(
            @ForAll @AlphaChars @StringLength(min = 1, max = 100)
            String name,
            @ForAll @IntRange(min = 2, max = 10000)
            int stockQuantity,
            @ForAll @LongRange(min = 1, max = 1000000)
            long priceInCents,
            @ForAll @IntRange(min = 0, max = 1000)
            int minStockLevel) {

        BigDecimal price = BigDecimal.valueOf(priceInCents, 2);

        ProductRequestDTO request = new ProductRequestDTO(
                name,
                stockQuantity,
                price,
                minStockLevel
        );

        ProductResponseDTO expected = new ProductResponseDTO(
                10L,
                name,
                stockQuantity,
                price,
                minStockLevel,
                productResponse.createdAt()
        );

        when(productService.save(request)).thenReturn(expected);

        ResponseEntity<ProductResponseDTO> result =
                productController.createProduct(request);

        assertEquals(expected, result.getBody());
    }

    // Caso excepcional, propagación de excepciones del servicio
    @Test
    void shouldPropagateServiceExceptionWhenCreatingProduct() {
        when(productService.save(productRequest))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(
                RuntimeException.class,
                () -> productController.createProduct(productRequest)
        );
    }




    // updateProduct tests

    // Código HTTP 200 OK
    @Test
    void shouldReturnOkWhenUpdatingProduct() {
        when(productService.update(10L, productRequest))
                .thenReturn(productResponse);

        ResponseEntity<ProductResponseDTO> result =
                productController.updateProduct(10L, productRequest);

        assertEquals(HttpStatus.OK, result.getStatusCode());
    }

    // Partición equivalente: producto existente
    @Test
    void shouldReturnUpdatedProductWhenUpdatingProduct() {
        when(productService.update(10L, productRequest))
                .thenReturn(productResponse);

        ResponseEntity<ProductResponseDTO> result =
                productController.updateProduct(10L, productRequest);

        assertEquals(productResponse, result.getBody());
    }

    @Test
    void shouldPassCorrectIdAndRequestWhenUpdatingProduct() {
        when(productService.update(10L, productRequest))
                .thenReturn(productResponse);

        productController.updateProduct(10L, productRequest);

        verify(productService).update(10L, productRequest);
    }

    // Valor frontera
    @Test
    void shouldUpdateProductWithZeroStockQuantity() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Monitor 4K", 0, new BigDecimal("299.99"), 10
        );

        ProductResponseDTO expected = new ProductResponseDTO(
                10L, "Monitor 4K", 0, new BigDecimal("299.99"),
                10, productResponse.createdAt()
        );

        when(productService.update(10L, request))
                .thenReturn(expected);

        ResponseEntity<ProductResponseDTO> result =
                productController.updateProduct(10L, request);

        assertEquals(expected, result.getBody());
    }

    // Próximo a frontera
    @Test
    void shouldUpdateProductWithStockQuantityOfOne() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Monitor 4K", 1, new BigDecimal("299.99"), 10
        );

        ProductResponseDTO expected = new ProductResponseDTO(
                10L, "Monitor 4K", 1, new BigDecimal("299.99"),
                10, productResponse.createdAt()
        );

        when(productService.update(10L, request))
                .thenReturn(expected);

        ResponseEntity<ProductResponseDTO> result =
                productController.updateProduct(10L, request);

        assertEquals(expected, result.getBody());
    }

    // Aleatorio y partición equivalente: producto existente
    @Property(tries = 50)
    void shouldUpdateProductWithRandomValidData(
            @ForAll @LongRange(min = 1, max = 10000)
            long id,
            @ForAll @AlphaChars @StringLength(min = 1, max = 100)
            String name,
            @ForAll @IntRange(min = 2, max = 10000)
            int stockQuantity,
            @ForAll @LongRange(min = 1, max = 1000000)
            long priceInCents,
            @ForAll @IntRange(min = 0, max = 1000)
            int minStockLevel) {

        BigDecimal price = BigDecimal.valueOf(priceInCents, 2);

        ProductRequestDTO request = new ProductRequestDTO(
                name,
                stockQuantity,
                price,
                minStockLevel
        );

        ProductResponseDTO expected = new ProductResponseDTO(
                id,
                name,
                stockQuantity,
                price,
                minStockLevel,
                productResponse.createdAt()
        );

        when(productService.update(id, request))
                .thenReturn(expected);

        ResponseEntity<ProductResponseDTO> result =
                productController.updateProduct(id, request);

        assertEquals(expected, result.getBody());
    }

    // Aleatorio y partición equivalente: producto no existente
    @Property(tries = 50)
    void shouldReturnNotFoundWhenUpdatingNonExistingProduct(
            @ForAll @LongRange(min = 1, max = 10000)
            long id) {

        when(productService.update(id, productRequest))
                .thenThrow(new RuntimeException(
                        "Product not found with id " + id
                ));

        ResponseEntity<ProductResponseDTO> result =
                productController.updateProduct(id, productRequest);

        assertEquals(HttpStatus.NOT_FOUND, result.getStatusCode());
    }

    // Partición equivalente: producto no existente
    @Test
    void shouldReturnEmptyBodyWhenUpdatingNonExistingProduct() {
        when(productService.update(10L, productRequest))
                .thenThrow(new RuntimeException(
                        "Product not found with id 10"
                ));

        ResponseEntity<ProductResponseDTO> result =
                productController.updateProduct(10L, productRequest);

        assertNull(result.getBody());
    }

    // Caso excepcional: fallo de acceso a la base de datos
    @Test
    void shouldPropagateDatabaseExceptionWhenUpdatingProduct() {
        when(productService.update(10L, productRequest))
                .thenThrow(new DataAccessResourceFailureException(
                        "Database connection failed"
                ));

        assertThrows(
                DataAccessResourceFailureException.class,
                () -> productController.updateProduct(10L, productRequest)
        );
    }
}