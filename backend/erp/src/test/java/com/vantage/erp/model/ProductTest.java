package com.vantage.erp.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.LongRange;
import net.jqwik.api.constraints.StringLength;
import net.jqwik.api.lifecycle.BeforeContainer;
import net.jqwik.api.lifecycle.AfterContainer;
import net.jqwik.api.lifecycle.BeforeTry;

class ProductTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    private Product product;

    @BeforeAll
    @BeforeContainer
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    @AfterContainer
    static void closeValidator() {
        validatorFactory.close();
    }

    // Producto válido e independiente para cada prueba
    @BeforeEach
    @BeforeTry
    void setUp() {
        product = new Product(
                "Monitor 4K",
                25,
                new BigDecimal("299.99"),
                10
        );
    }

    // Name validation tests

    // Partición equivalente
    @Test
    void shouldRejectNullName() {
        product.setName(null);
        assertFalse(
                validator.validateProperty(product, "name").isEmpty()
        );
    }

    // Próximo a frontera
    @Test
    void shouldRejectEmptyName() {
        product.setName("");
        assertFalse(
                validator.validateProperty(product, "name").isEmpty()
        );
    }

    // Partición equivalente
    @Test
    void shouldRejectBlankName() {
        product.setName("   ");
        assertFalse(
                validator.validateProperty(product, "name").isEmpty()
        );
    }

    // Valor frontera
    @Test
    void shouldAcceptSingleCharacterName() {
        product.setName("A");
        assertTrue(
                validator.validateProperty(product, "name").isEmpty()
        );
    }

    // Próximo a frontera
    @Test
    void shouldAcceptTwoCharacterName() {
        product.setName("AB");
        assertTrue(
                validator.validateProperty(product, "name").isEmpty()
        );
    }

    // Aleatorio y partición equivalente
    @Property(tries = 50)
    void shouldAcceptRandomValidName(
            @ForAll @AlphaChars @StringLength(min = 3, max = 100)
            String name) {
        product.setName(name);
        assertTrue(validator.validateProperty(product, "name").isEmpty());
    }


    // Stock quantity validation tests

    // Partición equivalente
    @Test
    void shouldRejectNullStockQuantity() {
        product.setStockQuantity(null);
        assertFalse(validator.validateProperty(product, "stockQuantity").isEmpty());
    }

    // Próximo a frontera
    @Test
    void shouldRejectStockQuantityBelowZero() {
        product.setStockQuantity(-1);
        assertFalse(validator.validateProperty(product, "stockQuantity").isEmpty());
    }

    // Valor frontera
    @Test
    void shouldAcceptZeroStockQuantity() {
        product.setStockQuantity(0);
        assertTrue(validator.validateProperty(product, "stockQuantity").isEmpty());
    }

    // Próximo a frontera
    @Test
    void shouldAcceptStockQuantityAboveZero() {
        product.setStockQuantity(1);
        assertTrue(validator.validateProperty(product, "stockQuantity").isEmpty());
    }

    // Aleatorios y particiones equivalentes
    @Property(tries = 50)
    void shouldAcceptRandomPositiveStockQuantity(
            @ForAll @IntRange(min = 2, max = Integer.MAX_VALUE)
            int stockQuantity) {
        product.setStockQuantity(stockQuantity);
        assertTrue(validator.validateProperty(product, "stockQuantity").isEmpty());
    }

    @Property(tries = 50)
    void shouldRejectRandomNegativeStockQuantity(
            @ForAll @IntRange(min = Integer.MIN_VALUE, max = -2)
            int stockQuantity) {
        product.setStockQuantity(stockQuantity);
        assertFalse(validator.validateProperty(product, "stockQuantity").isEmpty());
    }


    // Price validation tests

    // Partición equivalente
    @Test
    void shouldRejectNullPrice() {
        product.setPrice(null);
        assertFalse(validator.validateProperty(product, "price").isEmpty());
    }

    // Próximo a frontera
    @Test
    void shouldRejectPriceJustBelowZero() {
        product.setPrice(new BigDecimal("-0.01"));
        assertFalse(validator.validateProperty(product, "price").isEmpty());
    }

    // Valor frontera
    @Test
    void shouldRejectZeroPrice() {
        product.setPrice(BigDecimal.ZERO);
        assertFalse(validator.validateProperty(product, "price").isEmpty());
    }

    // Próximo a frontera
    @Test
    void shouldAcceptPriceJustAboveZero() {
        product.setPrice(new BigDecimal("0.01"));
        assertTrue(validator.validateProperty(product, "price").isEmpty());
    }

    // Aleatorios y particiones equivalentes
    @Property(tries = 50)
    void shouldAcceptRandomPositivePrice(
            @ForAll @LongRange(min = 2, max = 1000000)
            long priceInCents) {
        product.setPrice(BigDecimal.valueOf(priceInCents, 2));
        assertTrue(validator.validateProperty(product, "price").isEmpty());
    }

    @Property(tries = 50)
    void shouldRejectRandomNegativePrice(
            @ForAll @LongRange(min = -1000000, max = -2)
            long priceInCents) {
        product.setPrice(BigDecimal.valueOf(priceInCents, 2));
        assertFalse(validator.validateProperty(product, "price").isEmpty());
    }


    // Minimum stock level validation tests

    // Partición equivalente
    @Test
    void shouldRejectNullMinStockLevel() {
        product.setMinStockLevel(null);
        assertFalse(validator.validateProperty(product, "minStockLevel").isEmpty());
    }

    // Próximo a frontera
    @Test
    void shouldRejectMinStockLevelBelowZero() {
        product.setMinStockLevel(-1);
        assertFalse(validator.validateProperty(product, "minStockLevel").isEmpty());
    }

    // Valor frontera
    @Test
    void shouldAcceptZeroMinStockLevel() {
        product.setMinStockLevel(0);
        assertTrue(validator.validateProperty(product, "minStockLevel").isEmpty());
    }

    // Próximo a frontera
    @Test
    void shouldAcceptMinStockLevelAboveZero() {
        product.setMinStockLevel(1);
        assertTrue(validator.validateProperty(product, "minStockLevel").isEmpty());
    }

    // Aleatorios y particiones equivalentes
    @Property(tries = 50)
    void shouldAcceptRandomPositiveMinStockLevel(
            @ForAll @IntRange(min = 2, max = Integer.MAX_VALUE)
            int minStockLevel) {
        product.setMinStockLevel(minStockLevel);
        assertTrue(validator.validateProperty(product, "minStockLevel").isEmpty());
    }

    @Property(tries = 50)
    void shouldRejectRandomNegativeMinStockLevel(
            @ForAll @IntRange(min = Integer.MIN_VALUE, max = -2)
            int minStockLevel) {
        product.setMinStockLevel(minStockLevel);
        assertFalse(validator.validateProperty(product, "minStockLevel").isEmpty());
    }


    // Tests de constructor vacío
    @Test
    void shouldInitializeIdToNullWithDefaultConstructor() {
        Product emptyProduct = new Product();

        assertNull(emptyProduct.getId());
    }

    @Test
    void shouldInitializeNameToNullWithDefaultConstructor() {
        Product emptyProduct = new Product();

        assertNull(emptyProduct.getName());
    }

    @Test
    void shouldInitializeStockQuantityToNullWithDefaultConstructor() {
        Product emptyProduct = new Product();

        assertNull(emptyProduct.getStockQuantity());
    }

    @Test
    void shouldInitializePriceToNullWithDefaultConstructor() {
        Product emptyProduct = new Product();

        assertNull(emptyProduct.getPrice());
    }

    @Test
    void shouldInitializeMinStockLevelToNullWithDefaultConstructor() {
        Product emptyProduct = new Product();

        assertNull(emptyProduct.getMinStockLevel());
    }

    @Test
    void shouldInitializeCreatedAtToNullWithDefaultConstructor() {
        Product emptyProduct = new Product();

        assertNull(emptyProduct.getCreatedAt());
    }


    // Tests de constructor de 4 parámetros
    @Test
    void shouldInitializeNameWithFourArgumentConstructor() {
        assertEquals("Monitor 4K", product.getName());
    }

    @Test
    void shouldInitializeStockQuantityWithFourArgumentConstructor() {
        assertEquals(25, product.getStockQuantity());
    }

    @Test
    void shouldInitializePriceWithFourArgumentConstructor() {
        assertEquals(new BigDecimal("299.99"), product.getPrice());
    }

    @Test
    void shouldInitializeMinStockLevelWithFourArgumentConstructor() {
        assertEquals(10, product.getMinStockLevel());
    }

    @Test
    void shouldLeaveIdNullWithFourArgumentConstructor() {
        assertNull(product.getId());
    }

    @Test
    void shouldLeaveCreatedAtNullWithFourArgumentConstructor() {
        assertNull(product.getCreatedAt());
    }


    // Tests de constructor de 6 parámetros
    private Product createCompleteProduct() {
        return new Product(
                1L,
                "Keyboard",
                50,
                new BigDecimal("49.99"),
                5,
                OffsetDateTime.parse("2026-01-15T10:00:00Z")
        );
    }

    @Test
    void shouldInitializeIdWithSixArgumentConstructor() {
        Product completeProduct = createCompleteProduct();
        assertEquals(1L, completeProduct.getId());
    }

    @Test
    void shouldInitializeNameWithSixArgumentConstructor() {
        Product completeProduct = createCompleteProduct();
        assertEquals("Keyboard", completeProduct.getName());
    }

    @Test
    void shouldInitializeStockQuantityWithSixArgumentConstructor() {
        Product completeProduct = createCompleteProduct();
        assertEquals(50, completeProduct.getStockQuantity());
    }

    @Test
    void shouldInitializePriceWithSixArgumentConstructor() {
        Product completeProduct = createCompleteProduct();
        assertEquals(new BigDecimal("49.99"), completeProduct.getPrice());
    }

    @Test
    void shouldInitializeMinStockLevelWithSixArgumentConstructor() {
        Product completeProduct = createCompleteProduct();
        assertEquals(5, completeProduct.getMinStockLevel());
    }

    @Test
    void shouldInitializeCreatedAtWithSixArgumentConstructor() {
        Product completeProduct = createCompleteProduct();
        assertEquals(
                OffsetDateTime.parse("2026-01-15T10:00:00Z"),
                completeProduct.getCreatedAt()
        );
    }


    // Getters y setters
    // Comprobamos que al modificar un atributo mediante su setter, el getter devuelve correctamente el nuevo valor.
    @Test
    void shouldUpdateId() {
        product.setId(42L);
        assertEquals(42L, product.getId());
    }

    @Test
    void shouldUpdateName() {
        product.setName("Gaming Mouse");
        assertEquals("Gaming Mouse", product.getName());
    }

    @Test
    void shouldUpdateStockQuantity() {
        product.setStockQuantity(100);
        assertEquals(100, product.getStockQuantity());
    }

    @Test
    void shouldUpdatePrice() {
        product.setPrice(new BigDecimal("149.95"));
        assertEquals(new BigDecimal("149.95"), product.getPrice());
    }

    @Test
    void shouldUpdateMinStockLevel() {
        product.setMinStockLevel(15);
        assertEquals(15, product.getMinStockLevel());
    }

    @Test
    void shouldUpdateCreatedAt() {
        OffsetDateTime date =
                OffsetDateTime.parse("2026-06-20T12:30:00Z");

        product.setCreatedAt(date);
        assertEquals(date, product.getCreatedAt());
    }


    // Equals tests
    @Test
    void shouldBeEqualToItself() {
        assertTrue(product.equals(product));
    }

    @Test
    void shouldBeEqualWhenAllAttributesMatch() {
        Product first = createCompleteProduct();
        Product second = createCompleteProduct();
        assertEquals(first, second);
    }

    @Test
    void shouldNotBeEqualToNull() {
        assertFalse(product.equals(null));
    }

    @Test
    void shouldNotBeEqualToDifferentObjectType() {
        assertFalse(product.equals("Monitor 4K"));
    }

    @Test
    void shouldNotBeEqualWhenIdDiffers() {
        Product first = createCompleteProduct();
        Product second = createCompleteProduct();
        second.setId(2L);
        assertNotEquals(first, second);
    }

    @Test
    void shouldNotBeEqualWhenNameDiffers() {
        Product first = createCompleteProduct();
        Product second = createCompleteProduct();
        second.setName("Mouse");
        assertNotEquals(first, second);
    }

    @Test
    void shouldNotBeEqualWhenStockQuantityDiffers() {
        Product first = createCompleteProduct();
        Product second = createCompleteProduct();
        second.setStockQuantity(51);
        assertNotEquals(first, second);
    }

    @Test
    void shouldNotBeEqualWhenPriceDiffers() {
        Product first = createCompleteProduct();
        Product second = createCompleteProduct();
        second.setPrice(new BigDecimal("50.00"));
        assertNotEquals(first, second);
    }

    @Test
    void shouldNotBeEqualWhenMinStockLevelDiffers() {
        Product first = createCompleteProduct();
        Product second = createCompleteProduct();
        second.setMinStockLevel(6);
        assertNotEquals(first, second);
    }

    @Test
    void shouldNotBeEqualWhenCreatedAtDiffers() {
        Product first = createCompleteProduct();
        Product second = createCompleteProduct();
        second.setCreatedAt(first.getCreatedAt().plusSeconds(1));
        assertNotEquals(first, second);
    }

    @Test
    void shouldBeEqualWhenBothProductsAreEmpty() {
        Product first = new Product();
        Product second = new Product();
        assertEquals(first, second);
    }

    @Test
    void shouldBeSymmetric() {
        Product first = createCompleteProduct();
        Product second = createCompleteProduct();
        assertTrue(first.equals(second) && second.equals(first));
    }

    @Test
    void shouldBeTransitive() {
        Product first = createCompleteProduct();
        Product second = createCompleteProduct();
        Product third = createCompleteProduct();
        assertTrue(first.equals(second)
                && second.equals(third)
                && first.equals(third));
    }

    @Test
    void shouldBeConsistent() {
        Product first = createCompleteProduct();
        Product second = createCompleteProduct();

        boolean initialResult = first.equals(second);
        assertEquals(initialResult, first.equals(second));
    }


    // HashCode tests
    @Test
    void shouldReturnSameHashCodeForEqualProducts() {
        Product first = createCompleteProduct();
        Product second = createCompleteProduct();

        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void shouldReturnConsistentHashCode() {
        int initialHashCode = product.hashCode();

        assertEquals(initialHashCode, product.hashCode());
    }

    @Test
    void shouldReturnSameHashCodeForEmptyProducts() {
        Product first = new Product();
        Product second = new Product();

        assertEquals(first.hashCode(), second.hashCode());
    }

    // Mutación PIT: comprueba que hashCode no devuelve siempre el mismo valor
    @Test
    void shouldReturnDifferentHashCodesForProductsWithDifferentIds() {
        Product first = new Product(
                "Monitor 4K", 25, new BigDecimal("299.99"), 10);
        first.setId(1L);

        Product second = new Product(
                "Monitor 4K", 25, new BigDecimal("299.99"), 10);
        second.setId(2L);

        assertNotEquals(first.hashCode(), second.hashCode());
    }

    // ToString tests
    @Test
    void shouldIncludeIdInStringRepresentation() {
        Product completeProduct = createCompleteProduct();
        assertTrue(completeProduct.toString().contains("id=1"));
    }

    @Test
    void shouldIncludeNameInStringRepresentation() {
        Product completeProduct = createCompleteProduct();
        assertTrue(completeProduct.toString().contains("Keyboard"));
    }

    @Test
    void shouldIncludeStockQuantityInStringRepresentation() {
        Product completeProduct = createCompleteProduct();
        assertTrue(completeProduct.toString().contains("stockQuantity=50"));
    }

    @Test
    void shouldIncludePriceInStringRepresentation() {
        Product completeProduct = createCompleteProduct();
        assertTrue(completeProduct.toString().contains("price=49.99"));
    }

    @Test
    void shouldIncludeMinStockLevelInStringRepresentation() {
        Product completeProduct = createCompleteProduct();
        assertTrue(completeProduct.toString().contains("minStockLevel=5"));
    }

    @Test
    void shouldIncludeCreatedAtInStringRepresentation() {
        Product completeProduct = createCompleteProduct();
        assertTrue(completeProduct.toString()
                .contains(completeProduct.getCreatedAt().toString()));
    }

    @Test
    void shouldReturnStringRepresentationForEmptyProduct() {
        Product emptyProduct = new Product();
        assertNotNull(emptyProduct.toString());
    }
}