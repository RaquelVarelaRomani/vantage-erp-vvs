package com.vantage.erp.service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import org.springframework.dao.DataAccessResourceFailureException;

import com.vantage.erp.model.Product;
import com.vantage.erp.repository.ProductRepository;
import com.vantage.erp.dto.ProductResponseDTO;
import com.vantage.erp.dto.ProductRequestDTO;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.LongRange;
import net.jqwik.api.constraints.StringLength;
import net.jqwik.api.lifecycle.BeforeTry;

class ProductServiceTest {

    private ProductRepository productRepository;

    private ProductService productService;

    private Product product;

    @BeforeEach
    @BeforeTry
    void setUp() {
        productRepository = mock(ProductRepository.class);
        productService = new ProductService(productRepository);

        product = new Product(
                "Monitor 4K",
                25,
                new BigDecimal("299.99"),
                10
        );

        product.setId(10L);
        product.setCreatedAt(
                OffsetDateTime.parse("2026-11-28T10:00:00+01:00")
        );
    }

    private ProductRequestDTO createValidRequestDTO() {
        return new ProductRequestDTO(
                "Monitor 4K",
                25,
                new BigDecimal("299.99"),
                10
        );
    }

    private ProductRequestDTO createUpdatedRequestDTO() {
        return new ProductRequestDTO(
                "Gaming Monitor",
                40,
                new BigDecimal("399.99"),
                15
        );
    }

    // isStockCritical tests

    // Partición equivalente: prueba original
    @Test
    void shouldReturnTrueWhenStockIsAtOrBelowMinimumLevel() {
        Product testProduct = new Product();
        testProduct.setStockQuantity(3);
        testProduct.setMinStockLevel(5);

        assertTrue(productService.isStockCritical(testProduct));
    }

    // Partición equivalente: prueba original
    @Test
    void shouldReturnFalseWhenStockIsAboveMinimumLevel() {
        Product testProduct = new Product();
        testProduct.setStockQuantity(10);
        testProduct.setMinStockLevel(5);

        assertFalse(productService.isStockCritical(testProduct));
    }

    // Hallazgo documentado: cantidad de stock nula
    @Tag("known-bug")
    @Test
    void shouldReturnFalseWhenStockQuantityIsNull() {
        product.setStockQuantity(null);

        assertFalse(productService.isStockCritical(product));
    }

    // Hallazgo documentado: nivel mínimo nulo
    @Tag("known-bug")
    @Test
    void shouldReturnFalseWhenMinStockLevelIsNull() {
        product.setMinStockLevel(null);

        assertFalse(productService.isStockCritical(product));
    }

    // Partición equivalente: producto nulo
    @Test
    void shouldReturnFalseWhenProductIsNull() {
        assertFalse(productService.isStockCritical(null));
    }

    // Próximo a frontera
    @Test
    void shouldReturnTrueWhenStockIsJustBelowMinimumLevel() {
        product.setStockQuantity(9);
        product.setMinStockLevel(10);

        assertTrue(productService.isStockCritical(product));
    }

    // Valor frontera
    @Test
    void shouldReturnTrueWhenStockEqualsMinimumLevel() {
        product.setStockQuantity(10);
        product.setMinStockLevel(10);

        assertTrue(productService.isStockCritical(product));
    }

    // Próximo a frontera
    @Test
    void shouldReturnFalseWhenStockIsJustAboveMinimumLevel() {
        product.setStockQuantity(11);
        product.setMinStockLevel(10);

        assertFalse(productService.isStockCritical(product));
    }

    // Valor frontera del dominio
    @Test
    void shouldReturnTrueWhenStockIsZero() {
        product.setStockQuantity(0);
        product.setMinStockLevel(10);

        assertTrue(productService.isStockCritical(product));
    }

    // Valor frontera del dominio
    @Test
    void shouldReturnTrueWhenStockAndMinimumLevelAreZero() {
        product.setStockQuantity(0);
        product.setMinStockLevel(0);

        assertTrue(productService.isStockCritical(product));
    }

    // Próximo a frontera del dominio
    @Test
    void shouldReturnFalseWhenStockIsOneAndMinimumLevelIsZero() {
        product.setStockQuantity(1);
        product.setMinStockLevel(0);

        assertFalse(productService.isStockCritical(product));
    }

    // Aleatorio y partición equivalente: stock inferior al mínimo
    @Property(tries = 50)
    void shouldReturnTrueWhenRandomStockIsBelowMinimumLevel(
            @ForAll @IntRange(min = 0, max = Integer.MAX_VALUE - 1) int stock,
            @ForAll @IntRange(min = 1, max = 1000) int difference) {
        int minimum = stock + Math.min(difference, Integer.MAX_VALUE - stock);
        product.setStockQuantity(stock);
        product.setMinStockLevel(minimum);
        assertTrue(productService.isStockCritical(product));
    }

    // Aleatorio y partición equivalente: stock superior al mínimo
    @Property(tries = 50)
    void shouldReturnFalseWhenRandomStockIsAboveMinimumLevel(
            @ForAll @IntRange(min = 0, max = Integer.MAX_VALUE - 1) int minimum,
            @ForAll @IntRange(min = 1, max = 1000) int difference) {
        int stock = minimum + Math.min(difference, Integer.MAX_VALUE - minimum);
        product.setStockQuantity(stock);
        product.setMinStockLevel(minimum);
        assertFalse(productService.isStockCritical(product));
    }

    // findAll tests

    // Valor frontera
    @Test
    void shouldReturnEmptyListWhenNoProductsExist() {
        when(productRepository.findAll()).thenReturn(List.of());

        List<ProductResponseDTO> result = productService.findAll();

        assertTrue(result.isEmpty());
    }

    // Próximo a frontera
    @Test
    void shouldReturnOneProductWhenOnlyOneExists() {
        when(productRepository.findAll()).thenReturn(List.of(product));
        ProductResponseDTO expected = new ProductResponseDTO(
                10L, "Monitor 4K", 25, new BigDecimal("299.99"), 10,
                product.getCreatedAt()
        );
        assertEquals(List.of(expected), productService.findAll());
    }

    // Aleatorio y partición equivalente: varios productos
    @Property(tries = 50)
    void shouldReturnRandomNumberOfProducts(
            @ForAll @IntRange(min = 2, max = 100) int numberOfProducts) {
        List<Product> products = new ArrayList<>();
        List<ProductResponseDTO> expected = new ArrayList<>();

        for (int i = 0; i < numberOfProducts; i++) {
            long id = i + 1L;
            String name = "Product " + i;
            int stock = i + 20;
            BigDecimal price = BigDecimal.valueOf(1000L + i, 2);
            int minimum = i + 5;
            OffsetDateTime date = product.getCreatedAt().minusDays(i);
            Product item = new Product(name, stock, price, minimum);
            item.setId(id);
            item.setCreatedAt(date);
            products.add(item);
            expected.add(new ProductResponseDTO(id, name, stock, price, minimum, date));
        }

        when(productRepository.findAll()).thenReturn(products);
        assertEquals(expected, productService.findAll());
    }

    // Caso excepcional
    @Test
    void shouldPropagateRepositoryExceptionWhenFindingAll() {
        when(productRepository.findAll())
                .thenThrow(new DataAccessResourceFailureException("Database error"));

        assertThrowsExactly(
                DataAccessResourceFailureException.class,
                () -> productService.findAll()
        );
    }

    // findById tests

    // Aleatorio y partición equivalente: producto existente
    @Property(tries = 50)
    void shouldReturnProductWithRandomExistingId(
            @ForAll @LongRange(min = 1, max = Long.MAX_VALUE) long id) {
        product.setId(id);
        when(productRepository.findById(id)).thenReturn(Optional.of(product));
        assertEquals(Optional.of(product), productService.findById(id));
    }

    // Aleatorio y partición equivalente: producto inexistente
    @Property(tries = 50)
    void shouldReturnEmptyWithRandomNonExistingId(
            @ForAll @LongRange(min = 1, max = Long.MAX_VALUE) long id) {
        when(productRepository.findById(id)).thenReturn(Optional.empty());
        assertTrue(productService.findById(id).isEmpty());
    }

    // Aleatorio: interacción con el repositorio
    @Property(tries = 50)
    void shouldSearchRepositoryWithCorrectId(
            @ForAll @LongRange(min = 1, max = Long.MAX_VALUE) long id) {
        productService.findById(id);
        verify(productRepository).findById(id);
    }

    // Caso excepcional
    @Test
    void shouldPropagateRepositoryExceptionWhenFindingById() {
        when(productRepository.findById(10L))
                .thenThrow(new DataAccessResourceFailureException("Database error"));

        assertThrowsExactly(
                DataAccessResourceFailureException.class,
                () -> productService.findById(10L)
        );
    }

    // save tests

    // Aleatorio y partición equivalente: conversión y respuesta del guardado
    @Property(tries = 50)
    void shouldSaveProductWithRandomValidData(
            @ForAll @AlphaChars @StringLength(min = 1, max = 100) String name,
            @ForAll @IntRange(min = 0, max = Integer.MAX_VALUE) int stockQuantity,
            @ForAll @LongRange(min = 1, max = 1000000) long priceInCents,
            @ForAll @IntRange(min = 0, max = Integer.MAX_VALUE) int minStockLevel) {
        BigDecimal price = BigDecimal.valueOf(priceInCents, 2);
        ProductRequestDTO request = new ProductRequestDTO(name, stockQuantity, price, minStockLevel);
        OffsetDateTime date = product.getCreatedAt();
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product saved = invocation.getArgument(0);
            saved.setId(10L);
            saved.setCreatedAt(date);
            return saved;
        });
        ProductResponseDTO expected = new ProductResponseDTO(
                10L, name, stockQuantity, price, minStockLevel, date
        );
        assertEquals(expected, productService.save(request));
    }

    // Valores frontera del dominio de entrada
    @Test
    void shouldSaveProductWithBoundaryValues() {
        ProductRequestDTO request = new ProductRequestDTO("A", 0, new BigDecimal("0.01"), 0);
        OffsetDateTime date = product.getCreatedAt();
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product saved = invocation.getArgument(0);
            saved.setId(10L);
            saved.setCreatedAt(date);
            return saved;
        });
        ProductResponseDTO expected = new ProductResponseDTO(
                10L, "A", 0, new BigDecimal("0.01"), 0, date
        );
        assertEquals(expected, productService.save(request));
    }

    // Respuesta del repositorio tras persistir
    @Test
    void shouldReturnProductActuallySavedByRepository() {
        ProductRequestDTO request = createValidRequestDTO();
        Product persisted = new Product("Persisted monitor", 26, new BigDecimal("300.00"), 11);
        persisted.setId(42L);
        persisted.setCreatedAt(product.getCreatedAt().plusSeconds(1));
        when(productRepository.save(any(Product.class))).thenReturn(persisted);
        ProductResponseDTO expected = new ProductResponseDTO(
                42L, "Persisted monitor", 26, new BigDecimal("300.00"), 11, persisted.getCreatedAt()
        );
        assertEquals(expected, productService.save(request));
    }

    // Caso excepcional
    @Test
    void shouldPropagateRepositoryExceptionWhenSaving() {
        ProductRequestDTO request = createValidRequestDTO();

        when(productRepository.save(any(Product.class)))
                .thenThrow(new DataAccessResourceFailureException("Database error"));

        assertThrowsExactly(
                DataAccessResourceFailureException.class,
                () -> productService.save(request)
        );
    }

    // update tests

    // Aleatorio y partición equivalente: actualización y conservación de ID y fecha
    @Property(tries = 50)
    void shouldUpdateProductWithRandomValidData(
            @ForAll @AlphaChars @StringLength(min = 1, max = 100) String name,
            @ForAll @IntRange(min = 0, max = Integer.MAX_VALUE) int stockQuantity,
            @ForAll @LongRange(min = 1, max = 1000000) long priceInCents,
            @ForAll @IntRange(min = 0, max = Integer.MAX_VALUE) int minStockLevel) {
        BigDecimal price = BigDecimal.valueOf(priceInCents, 2);
        ProductRequestDTO request = new ProductRequestDTO(name, stockQuantity, price, minStockLevel);
        ProductResponseDTO expected = new ProductResponseDTO(
                product.getId(), name, stockQuantity, price, minStockLevel, product.getCreatedAt()
        );
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        assertEquals(expected, productService.update(10L, request));
    }

    // Valores frontera del dominio de entrada
    @Test
    void shouldUpdateProductWithBoundaryValues() {
        ProductRequestDTO request = new ProductRequestDTO("A", 0, new BigDecimal("0.01"), 0);
        ProductResponseDTO expected = new ProductResponseDTO(
                product.getId(), "A", 0, new BigDecimal("0.01"), 0, product.getCreatedAt()
        );
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        assertEquals(expected, productService.update(10L, request));
    }

    // Respuesta del repositorio tras persistir
    @Test
    void shouldReturnProductActuallyUpdatedByRepository() {
        ProductRequestDTO request = createUpdatedRequestDTO();
        Product persisted = new Product("Persisted monitor", 41, new BigDecimal("400.00"), 16);
        persisted.setId(product.getId());
        persisted.setCreatedAt(product.getCreatedAt());
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(persisted);
        ProductResponseDTO expected = new ProductResponseDTO(
                product.getId(), "Persisted monitor", 41, new BigDecimal("400.00"), 16, product.getCreatedAt()
        );
        assertEquals(expected, productService.update(10L, request));
    }

    // Aleatorio y partición equivalente: producto inexistente
    @Property(tries = 50)
    void shouldThrowExceptionWhenUpdatingNonExistingProduct(
            @ForAll @LongRange(min = 1, max = Long.MAX_VALUE) long id) {
        ProductRequestDTO request = createUpdatedRequestDTO();
        when(productRepository.findById(id)).thenReturn(Optional.empty());
        assertThrowsExactly(RuntimeException.class,
                () -> productService.update(id, request));
    }

    // Caso excepcional
    @Test
    void shouldPropagateRepositoryExceptionWhenUpdating() {
        ProductRequestDTO request = createUpdatedRequestDTO();

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenThrow(new DataAccessResourceFailureException("Database error"));

        assertThrowsExactly(
                DataAccessResourceFailureException.class,
                () -> productService.update(10L, request)
        );
    }

    // deleteById tests

    // Aleatorio: interacción con el repositorio
    @Property(tries = 50)
    void shouldDeleteProductWithRandomId(
            @ForAll @LongRange(min = 1, max = Long.MAX_VALUE) long id) {
        productService.deleteById(id);
        verify(productRepository).deleteById(id);
    }

    // Caso excepcional
    @Test
    void shouldPropagateRepositoryExceptionWhenDeleting() {
        doThrow(new DataAccessResourceFailureException("Database error"))
                .when(productRepository).deleteById(10L);

        assertThrowsExactly(
                DataAccessResourceFailureException.class,
                () -> productService.deleteById(10L)
        );
    }
}
