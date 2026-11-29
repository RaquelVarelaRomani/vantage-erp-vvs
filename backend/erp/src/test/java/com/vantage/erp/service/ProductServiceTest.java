package com.vantage.erp.service;

import java.math.BigDecimal;
import java.util.Random;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;

import com.vantage.erp.model.Product;
import com.vantage.erp.repository.ProductRepository;
import com.vantage.erp.dto.ProductResponseDTO;
import com.vantage.erp.dto.ProductRequestDTO;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;

    @BeforeEach
    void setUp() {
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

    //Partición equivalente
    @Test
    void shouldReturnTrueWhenStockIsAtOrBelowMinimumLevel() {
        Product testProduct = new Product();
        testProduct.setStockQuantity(3);
        testProduct.setMinStockLevel(5);

        assertTrue(productService.isStockCritical(testProduct));
    }

    //Partición equivalente
    @Test
    void shouldReturnFalseWhenStockIsAboveMinimumLevel() {
        Product testProduct = new Product();
        testProduct.setStockQuantity(10);
        testProduct.setMinStockLevel(5);

        assertFalse(productService.isStockCritical(testProduct));
    }

    // Partición equivalente: cantidad de stock nula
    @Test
    void shouldReturnFalseWhenStockQuantityIsNull() {
        product.setStockQuantity(null);

        assertFalse(productService.isStockCritical(product));
    }

    // Partición equivalente: nivel mínimo de stock nulo
    @Test
    void shouldReturnFalseWhenMinStockLevelIsNull() {
        product.setMinStockLevel(null);

        assertFalse(productService.isStockCritical(product));
    }

    // Partición equivalente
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

    // Aleatorios
    @Test
    void shouldReturnTrueWhenRandomStockIsBelowMinimumLevel() {
        Random random = new Random(42);

        product.setStockQuantity(random.nextInt(1, 99));
        product.setMinStockLevel(100);

        assertTrue(productService.isStockCritical(product));
    }

    @Test
    void shouldReturnFalseWhenRandomStockIsAboveMinimumLevel() {
        Random random = new Random(42);

        product.setStockQuantity(random.nextInt(102, Integer.MAX_VALUE));
        product.setMinStockLevel(100);

        assertFalse(productService.isStockCritical(product));
    }



    //findAll tests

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

        List<ProductResponseDTO> result = productService.findAll();

        assertEquals(1, result.size());
    }

    // Próximo a frontera
    @Test
    void shouldReturnTwoProductsWhenTwoExist() {
        Product secondProduct = new Product(
                "Keyboard", 15, new BigDecimal("49.99"), 5
        );
        secondProduct.setId(11L);

        when(productRepository.findAll()).thenReturn(
                List.of(product, secondProduct)
        );

        List<ProductResponseDTO> result = productService.findAll();

        assertEquals(2, result.size());
    }

    // Aleatorio y partición equivalente: varios productos
    @Test
    void shouldReturnRandomNumberOfProducts() {
        Random random = new Random(42);
        int numberOfProducts = random.nextInt(3, 101);

        List<Product> products = new ArrayList<>();

        for (int i = 0; i < numberOfProducts; i++) {
            Product newProduct = new Product(
                    "Product " + i,
                    25,
                    new BigDecimal("299.99"),
                    10
            );

            newProduct.setId((long) i + 1);
            products.add(newProduct);
        }

        when(productRepository.findAll()).thenReturn(products);

        List<ProductResponseDTO> result = productService.findAll();

        assertEquals(numberOfProducts, result.size());
    }

    // Caso excepcional, propagación de excepciones del repositorio
    @Test
    void shouldPropagateRepositoryExceptionWhenFindingAll() {
        when(productRepository.findAll())
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(
                RuntimeException.class,
                () -> productService.findAll()
        );
    }



    // Conversión de Product a ProductResponseDTO

    @Test
    void shouldPreserveProductIdWhenFindingAll() {
        when(productRepository.findAll()).thenReturn(List.of(product));

        ProductResponseDTO result = productService.findAll().get(0);

        assertEquals(10L, result.id());
    }

    @Test
    void shouldPreserveProductNameWhenFindingAll() {
        when(productRepository.findAll()).thenReturn(List.of(product));

        ProductResponseDTO result = productService.findAll().get(0);

        assertEquals("Monitor 4K", result.name());
    }

    @Test
    void shouldPreserveStockQuantityWhenFindingAll() {
        when(productRepository.findAll()).thenReturn(List.of(product));

        ProductResponseDTO result = productService.findAll().get(0);

        assertEquals(25, result.stockQuantity());
    }

    @Test
    void shouldPreservePriceWhenFindingAll() {
        when(productRepository.findAll()).thenReturn(List.of(product));

        ProductResponseDTO result = productService.findAll().get(0);

        assertEquals(new BigDecimal("299.99"), result.price());
    }

    @Test
    void shouldPreserveMinStockLevelWhenFindingAll() {
        when(productRepository.findAll()).thenReturn(List.of(product));

        ProductResponseDTO result = productService.findAll().get(0);

        assertEquals(10, result.minStockLevel());
    }

    @Test
    void shouldPreserveCreatedAtWhenFindingAll() {
        when(productRepository.findAll()).thenReturn(List.of(product));

        ProductResponseDTO result = productService.findAll().get(0);

        assertEquals(
                OffsetDateTime.parse("2026-11-28T10:00:00+01:00"),
                result.createdAt()
        );
    }

    @Test
    void shouldReturnCorrectProductsWhenFindingAll() {
        Product secondProduct = new Product(
                "Keyboard", 15, new BigDecimal("49.99"), 5
        );
        secondProduct.setId(11L);

        when(productRepository.findAll()).thenReturn(
                List.of(product, secondProduct)
        );

        List<Long> resultIds = productService.findAll().stream()
                .map(ProductResponseDTO::id)
                .toList();

        assertEquals(List.of(10L, 11L), resultIds);
    }




    // findById tests

    // Valor frontera
    @Test
    void shouldReturnProductWithMinimumId() {
        product.setId(1L);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Optional<Product> result = productService.findById(1L);

        assertEquals(Optional.of(product), result);
    }

    // Próximo a frontera
    @Test
    void shouldReturnProductWithIdJustAboveMinimum() {
        product.setId(2L);

        when(productRepository.findById(2L))
                .thenReturn(Optional.of(product));

        Optional<Product> result = productService.findById(2L);

        assertEquals(Optional.of(product), result);
    }

    // Aleatorios y particiones equivalentes: id existente y no existente
    @Test
    void shouldReturnProductWithRandomExistingId() {
        Random random = new Random(42);
        long id = random.nextLong(3, Long.MAX_VALUE);

        product.setId(id);

        when(productRepository.findById(id))
                .thenReturn(Optional.of(product));

        Optional<Product> result = productService.findById(id);

        assertEquals(Optional.of(product), result);
    }

    @Test
    void shouldReturnEmptyWithRandomNonExistingId() {
        Random random = new Random(42);
        long id = random.nextLong(3, Long.MAX_VALUE);

        when(productRepository.findById(id))
                .thenReturn(Optional.empty());

        Optional<Product> result = productService.findById(id);

        assertTrue(result.isEmpty());
    }

    // Interacción con el repositorio, comprueba que el servicio consulta el ID correcto en el repositorio
    @Test
    void shouldSearchRepositoryWithCorrectId() {
        Random random = new Random(42);
        long id = random.nextLong(1, Long.MAX_VALUE);

        productService.findById(id);

        verify(productRepository).findById(id);
    }

    // Caso excepcional, propagación de excepciones del repositorio
    @Test
    void shouldPropagateRepositoryExceptionWhenFindingById() {
        when(productRepository.findById(10L))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(
                RuntimeException.class,
                () -> productService.findById(10L)
        );
    }



    // save tests

    // Conversión de ProductRequestDTO a Product
    @Test
    void shouldPreserveNameWhenSaving() {
        ProductRequestDTO request = createValidRequestDTO();

        when(productRepository.save(any(Product.class)))
                .thenReturn(product);

        productService.save(request);

        ArgumentCaptor<Product> captor =
                ArgumentCaptor.forClass(Product.class);

        verify(productRepository).save(captor.capture());

        assertEquals(request.name(), captor.getValue().getName());
    }

     @Test
    void shouldPreserveStockQuantityWhenSaving() {
        ProductRequestDTO request = createValidRequestDTO();

        when(productRepository.save(any(Product.class)))
                .thenReturn(product);

        productService.save(request);

        ArgumentCaptor<Product> captor =
                ArgumentCaptor.forClass(Product.class);

        verify(productRepository).save(captor.capture());

        assertEquals(
                request.stockQuantity(),
                captor.getValue().getStockQuantity()
        );
    }

    @Test
    void shouldPreservePriceWhenSaving() {
        ProductRequestDTO request = createValidRequestDTO();

        when(productRepository.save(any(Product.class)))
                .thenReturn(product);

        productService.save(request);

        ArgumentCaptor<Product> captor =
                ArgumentCaptor.forClass(Product.class);

        verify(productRepository).save(captor.capture());

        assertEquals(request.price(), captor.getValue().getPrice());
    }

    @Test
    void shouldPreserveMinStockLevelWhenSaving() {
        ProductRequestDTO request = createValidRequestDTO();

        when(productRepository.save(any(Product.class)))
                .thenReturn(product);

        productService.save(request);

        ArgumentCaptor<Product> captor =
                ArgumentCaptor.forClass(Product.class);

        verify(productRepository).save(captor.capture());

        assertEquals(
                request.minStockLevel(),
                captor.getValue().getMinStockLevel()
        );
    }

    // Valor frontera
    @Test
    void shouldSaveProductWithZeroStockQuantity() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Monitor 4K", 0, new BigDecimal("299.99"), 10
        );

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.save(request);

        assertEquals(0, result.stockQuantity());
    }

    // Próximo a frontera
    @Test
    void shouldSaveProductWithStockQuantityOfOne() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Monitor 4K", 1, new BigDecimal("299.99"), 10
        );

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.save(request);

        assertEquals(1, result.stockQuantity());
    }

    // Próximo a frontera
    @Test
    void shouldSaveProductWithSmallPositivePrice() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Monitor 4K", 25, new BigDecimal("0.01"), 10
        );

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.save(request);

        assertEquals(new BigDecimal("0.01"), result.price());
    }

    // Valor frontera
    @Test
    void shouldSaveProductWithZeroMinStockLevel() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Monitor 4K", 25, new BigDecimal("299.99"), 0
        );

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.save(request);

        assertEquals(0, result.minStockLevel());
    }

    // Próximo a frontera
    @Test
    void shouldSaveProductWithMinStockLevelOfOne() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Monitor 4K", 25, new BigDecimal("299.99"), 1
        );

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.save(request);

        assertEquals(1, result.minStockLevel());
    }

    // Valor frontera
    @Test
    void shouldSaveProductWithSingleCharacterName() {
        ProductRequestDTO request = new ProductRequestDTO(
                "A", 25, new BigDecimal("299.99"), 10
        );

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.save(request);

        assertEquals("A", result.name());
    }

    // Próximo a frontera
    @Test
    void shouldSaveProductWithTwoCharacterName() {
        ProductRequestDTO request = new ProductRequestDTO(
                "AB", 25, new BigDecimal("299.99"), 10
        );

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.save(request);

        assertEquals("AB", result.name());
    }

    // Aleatorio y partición equivalente: producto válido
    @Test
    void shouldSaveProductWithRandomValidData() {
        Random random = new Random(42);

        int length = random.nextInt(2, 101);
        StringBuilder name = new StringBuilder();

        for (int i = 0; i < length; i++) {
            name.append((char) random.nextInt('A', 'Z' + 1));
        }

        int stockQuantity = random.nextInt(2, 1000);
        BigDecimal price = BigDecimal.valueOf(
                random.nextLong(2, 1000000), 2
        );
        int minStockLevel = random.nextInt(2, 100);

        ProductRequestDTO request = new ProductRequestDTO(
                name.toString(), stockQuantity, price, minStockLevel
        );

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> {
                    Product savedProduct = invocation.getArgument(0);
                    savedProduct.setId(10L);
                    savedProduct.setCreatedAt(product.getCreatedAt());
                    return savedProduct;
                });

        ProductResponseDTO expected = new ProductResponseDTO(
                10L, name.toString(), stockQuantity, price,
                minStockLevel, product.getCreatedAt()
        );

        assertEquals(expected, productService.save(request));
    }

    @Test
    void shouldReturnGeneratedIdWhenSaving() {
        ProductRequestDTO request = createValidRequestDTO();

        when(productRepository.save(any(Product.class)))
                .thenReturn(product);

        ProductResponseDTO result = productService.save(request);

        assertEquals(10L, result.id());
    }

    @Test
    void shouldReturnCreatedAtWhenSaving() {
        ProductRequestDTO request = createValidRequestDTO();

        when(productRepository.save(any(Product.class)))
                .thenReturn(product);

        ProductResponseDTO result = productService.save(request);

        assertEquals(product.getCreatedAt(), result.createdAt());
    }

    // Caso excepcional, propagación de excepciones del repositorio
    @Test
    void shouldPropagateRepositoryExceptionWhenSaving() {
        ProductRequestDTO request = createValidRequestDTO();

        when(productRepository.save(any(Product.class)))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(
                RuntimeException.class,
                () -> productService.save(request)
        );
    }



    // update tests

    // Actualización de los atributos

    @Test
    void shouldUpdateProductName() {
        ProductRequestDTO request = createUpdatedRequestDTO();

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.update(10L, request);

        assertEquals(request.name(), result.name());
    }

    @Test
    void shouldUpdateProductStockQuantity() {
        ProductRequestDTO request = createUpdatedRequestDTO();

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.update(10L, request);

        assertEquals(request.stockQuantity(), result.stockQuantity());
    }

    @Test
    void shouldUpdateProductPrice() {
        ProductRequestDTO request = createUpdatedRequestDTO();

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.update(10L, request);

        assertEquals(request.price(), result.price());
    }

    @Test
    void shouldUpdateProductMinStockLevel() {
        ProductRequestDTO request = createUpdatedRequestDTO();

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.update(10L, request);

        assertEquals(request.minStockLevel(), result.minStockLevel());
    }

    @Test
    void shouldPreserveProductIdWhenUpdating() {
        ProductRequestDTO request = createUpdatedRequestDTO();
        Long originalId = product.getId();

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.update(10L, request);

        assertEquals(originalId, result.id());
    }

    @Test
    void shouldPreserveCreatedAtWhenUpdating() {
        ProductRequestDTO request = createUpdatedRequestDTO();
        OffsetDateTime originalCreatedAt = product.getCreatedAt();

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.update(10L, request);

        assertEquals(originalCreatedAt, result.createdAt());
    }

    // Valor frontera
    @Test
    void shouldUpdateProductWithZeroStockQuantity() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Gaming Monitor", 0, new BigDecimal("399.99"), 15
        );

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.update(10L, request);

        assertEquals(0, result.stockQuantity());
    }

    // Próximo a frontera
    @Test
    void shouldUpdateProductWithStockQuantityOfOne() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Gaming Monitor", 1, new BigDecimal("399.99"), 15
        );

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.update(10L, request);

        assertEquals(1, result.stockQuantity());
    }

    // Próximo a frontera
    @Test
    void shouldUpdateProductWithSmallPositivePrice() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Gaming Monitor", 40, new BigDecimal("0.01"), 15
        );

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.update(10L, request);

        assertEquals(new BigDecimal("0.01"), result.price());
    }

    // Valor frontera
    @Test
    void shouldUpdateProductWithZeroMinStockLevel() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Gaming Monitor", 40, new BigDecimal("399.99"), 0
        );

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.update(10L, request);

        assertEquals(0, result.minStockLevel());
    }

    // Próximo a frontera
    @Test
    void shouldUpdateProductWithMinStockLevelOfOne() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Gaming Monitor", 40, new BigDecimal("399.99"), 1
        );

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.update(10L, request);

        assertEquals(1, result.minStockLevel());
    }

    // Valor frontera
    @Test
    void shouldUpdateProductWithSingleCharacterName() {
        ProductRequestDTO request = new ProductRequestDTO(
                "A", 40, new BigDecimal("399.99"), 15
        );

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.update(10L, request);

        assertEquals("A", result.name());
    }

    // Próximo a frontera
    @Test
    void shouldUpdateProductWithTwoCharacterName() {
        ProductRequestDTO request = new ProductRequestDTO(
                "AB", 40, new BigDecimal("399.99"), 15
        );

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.update(10L, request);

        assertEquals("AB", result.name());
    }

    // Aleatorio y partición equivalente: actualización válida
    @Test
    void shouldUpdateProductWithRandomValidData() {
        Random random = new Random(42);

        int length = random.nextInt(2, 101);
        StringBuilder name = new StringBuilder();

        for (int i = 0; i < length; i++) {
            name.append((char) random.nextInt('A', 'Z' + 1));
        }

        int stockQuantity = random.nextInt(41, 1000);

        BigDecimal price = BigDecimal.valueOf(
                random.nextLong(40000, 1000000), 2
        );

        int minStockLevel = random.nextInt(16, 100);

        ProductRequestDTO request = new ProductRequestDTO(
                name.toString(),
                stockQuantity,
                price,
                minStockLevel
        );

        ProductResponseDTO expected = new ProductResponseDTO(
                product.getId(),
                name.toString(),
                stockQuantity,
                price,
                minStockLevel,
                product.getCreatedAt()
        );

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponseDTO result = productService.update(10L, request);

        assertEquals(expected, result);
    }

    // Aleatorio y partición equivalente: producto no existente
    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingProduct() {
        Random random = new Random(42);
        long id = random.nextLong(11, Long.MAX_VALUE);

        ProductRequestDTO request = createUpdatedRequestDTO();

        when(productRepository.findById(id))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> productService.update(id, request)
        );
    }

    // Caso excepcional, propagación de excepciones del repositorio
    @Test
    void shouldPropagateRepositoryExceptionWhenUpdating() {
        ProductRequestDTO request = createUpdatedRequestDTO();

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(any(Product.class)))
                .thenThrow(new RuntimeException("Database error"));

        assertThrows(
                RuntimeException.class,
                () -> productService.update(10L, request)
        );
    }




    // deleteById tests

    // Valor frontera
    @Test
    void shouldDeleteProductWithMinimumId() {
        productService.deleteById(1L);

        verify(productRepository).deleteById(1L);
    }

    // Próximo a frontera
    @Test
    void shouldDeleteProductWithIdJustAboveMinimum() {
        productService.deleteById(2L);

        verify(productRepository).deleteById(2L);
    }

    // Aleatorio y partición equivalente
    @Test
    void shouldDeleteProductWithRandomId() {
        Random random = new Random(42);
        long id = random.nextLong(3, Long.MAX_VALUE);

        productService.deleteById(id);

        verify(productRepository).deleteById(id);
    }

    // Caso excepcional
    @Test
    void shouldPropagateRepositoryExceptionWhenDeleting() {
        doThrow(new RuntimeException("Database error"))
                .when(productRepository).deleteById(10L);

        assertThrows(
                RuntimeException.class,
                () -> productService.deleteById(10L)
        );
    }
}
