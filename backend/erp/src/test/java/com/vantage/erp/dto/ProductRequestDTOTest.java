package com.vantage.erp.dto;

import java.math.BigDecimal;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.LongRange;
import net.jqwik.api.constraints.StringLength;
import net.jqwik.api.lifecycle.BeforeContainer;
import net.jqwik.api.lifecycle.AfterContainer;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductRequestDTOTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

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

    private ProductRequestDTO createValidDTO() {
        return new ProductRequestDTO(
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
        ProductRequestDTO dto = new ProductRequestDTO(
                null, 25, new BigDecimal("299.99"), 10
        );
        assertFalse(validator.validateProperty(dto, "name").isEmpty());
    }

    // Partición equivalente: nombre visualmente vacío
    @Tag("known-bug")
    @Test
    void shouldRejectNameWithNonBreakingSpaces() {
        ProductRequestDTO request = new ProductRequestDTO(
                "\u00A0",
                25,
                new BigDecimal("299.99"),
                10
        );

        assertFalse(
                validator.validateProperty(request, "name").isEmpty()
        );
    }

    // Partición equivalente: nombre con caracteres invisibles
    @Tag("known-bug")
    @Test
    void shouldRejectNameWithZeroWidthSpaces() {
        ProductRequestDTO request = new ProductRequestDTO(
                "\u200B",
                25,
                new BigDecimal("299.99"),
                10
        );

        assertFalse(
                validator.validateProperty(request, "name").isEmpty()
        );
    }

    // Próximo a frontera
    @Test
    void shouldRejectEmptyName() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "", 25, new BigDecimal("299.99"), 10
        );
        assertFalse(validator.validateProperty(dto, "name").isEmpty());
    }

    // Partición equivalente
    @Test
    void shouldRejectBlankName() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "   ", 25, new BigDecimal("299.99"), 10
        );
        assertFalse(validator.validateProperty(dto, "name").isEmpty());
    }

    // Valor frontera
    @Test
    void shouldAcceptSingleCharacterName() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "A", 25, new BigDecimal("299.99"), 10
        );
        assertTrue(validator.validateProperty(dto, "name").isEmpty());
    }

    // Próximo a frontera
    @Test
    void shouldAcceptTwoCharacterName() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "AB", 25, new BigDecimal("299.99"), 10
        );
        assertTrue(validator.validateProperty(dto, "name").isEmpty());
    }

    // Aleatorio y partición equivalente
    @Property(tries = 50)
    void shouldAcceptRandomValidName(
            @ForAll @AlphaChars @StringLength(min = 3, max = 100) String name) {

        ProductRequestDTO dto = new ProductRequestDTO(
                name, 25, new BigDecimal("299.99"), 10
        );
        assertTrue(validator.validateProperty(dto, "name").isEmpty());
    }

    // Stock quantity validation tests

    // Partición equivalente
    @Test
    void shouldRejectNullStockQuantity() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", null, new BigDecimal("299.99"), 10
        );
        assertFalse(validator.validateProperty(dto, "stockQuantity").isEmpty());
    }

    // Próximo a frontera
    @Test
    void shouldRejectStockQuantityBelowZero() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", -1, new BigDecimal("299.99"), 10
        );
        assertFalse(validator.validateProperty(dto, "stockQuantity").isEmpty());
    }

    // Valor frontera
    @Test
    void shouldAcceptZeroStockQuantity() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 0, new BigDecimal("299.99"), 10
        );
        assertTrue(validator.validateProperty(dto, "stockQuantity").isEmpty());
    }

    // Próximo a frontera
    @Test
    void shouldAcceptStockQuantityAboveZero() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 1, new BigDecimal("299.99"), 10
        );
        assertTrue(validator.validateProperty(dto, "stockQuantity").isEmpty());
    }

    // Aleatorio y particiones equivalentes
    @Property(tries = 50)
    void shouldAcceptRandomPositiveStockQuantity(
            @ForAll @IntRange(min = 2, max = Integer.MAX_VALUE) int stockQuantity) {

        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", stockQuantity, new BigDecimal("299.99"), 10
        );
        assertTrue(validator.validateProperty(dto, "stockQuantity").isEmpty());
    }

    @Property(tries = 50)
    void shouldRejectRandomNegativeStockQuantity(
            @ForAll @IntRange(min = Integer.MIN_VALUE, max = -2) int stockQuantity) {

        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", stockQuantity, new BigDecimal("299.99"), 10
        );
        assertFalse(validator.validateProperty(dto, "stockQuantity").isEmpty());
    }

    // Price validation tests

    // Partición equivalente
    @Test
    void shouldRejectNullPrice() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, null, 10
        );
        assertFalse(validator.validateProperty(dto, "price").isEmpty());
    }

    // Próximo a frontera
    @Test
    void shouldRejectPriceJustBelowZero() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, new BigDecimal("-0.01"), 10
        );
        assertFalse(validator.validateProperty(dto, "price").isEmpty());
    }

    // Valor frontera
    @Test
    void shouldRejectZeroPrice() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, BigDecimal.ZERO, 10
        );
        assertFalse(validator.validateProperty(dto, "price").isEmpty());
    }

    // Próximo a frontera
    @Test
    void shouldAcceptPriceJustAboveZero() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, new BigDecimal("0.01"), 10
        );
        assertTrue(validator.validateProperty(dto, "price").isEmpty());
    }

    // Aleatorio y particiones equivalentes
    @Property(tries = 50)
    void shouldAcceptRandomPositivePrice(
            @ForAll @LongRange(min = 2, max = 1000000) long priceInCents) {

        BigDecimal price = BigDecimal.valueOf(priceInCents, 2);

        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, price, 10
        );
        assertTrue(validator.validateProperty(dto, "price").isEmpty());
    }

    @Property(tries = 50)
    void shouldRejectRandomNegativePrice(
            @ForAll @LongRange(min = -1000000, max = -2) long priceInCents) {

        BigDecimal price = BigDecimal.valueOf(priceInCents, 2);

        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, price, 10
        );
        assertFalse(validator.validateProperty(dto, "price").isEmpty());
    }

    // Minimum stock level validation tests

    // Partición equivalente
    @Test
    void shouldRejectNullMinStockLevel() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, new BigDecimal("299.99"), null
        );
        assertFalse(validator.validateProperty(dto, "minStockLevel").isEmpty());
    }

    // Próximo a frontera
    @Test
    void shouldRejectMinStockLevelBelowZero() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, new BigDecimal("299.99"), -1
        );
        assertFalse(validator.validateProperty(dto, "minStockLevel").isEmpty());
    }

    // Valor frontera
    @Test
    void shouldAcceptZeroMinStockLevel() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, new BigDecimal("299.99"), 0
        );
        assertTrue(validator.validateProperty(dto, "minStockLevel").isEmpty());
    }

    // Próximo a frontera
    @Test
    void shouldAcceptMinStockLevelAboveZero() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, new BigDecimal("299.99"), 1
        );
        assertTrue(validator.validateProperty(dto, "minStockLevel").isEmpty());
    }

    // Aleatorio y particiones equivalentes
    @Property(tries = 50)
    void shouldAcceptRandomPositiveMinStockLevel(
            @ForAll @IntRange(min = 2, max = Integer.MAX_VALUE) int minStockLevel) {

        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, new BigDecimal("299.99"), minStockLevel
        );
        assertTrue(validator.validateProperty(dto, "minStockLevel").isEmpty());
    }

    @Property(tries = 50)
    void shouldRejectRandomNegativeMinStockLevel(
            @ForAll @IntRange(min = Integer.MIN_VALUE, max = -2) int minStockLevel) {

        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, new BigDecimal("299.99"), minStockLevel
        );
        assertFalse(validator.validateProperty(dto, "minStockLevel").isEmpty());
    }

    // Tests del constructor y métodos de acceso
    @Test
    void shouldInitializeName() {
        ProductRequestDTO dto = createValidDTO();
        assertEquals("Monitor 4K", dto.name());
    }

    @Test
    void shouldInitializeStockQuantity() {
        ProductRequestDTO dto = createValidDTO();
        assertEquals(25, dto.stockQuantity());
    }

    @Test
    void shouldInitializePrice() {
        ProductRequestDTO dto = createValidDTO();
        assertEquals(new BigDecimal("299.99"), dto.price());
    }

    @Test
    void shouldInitializeMinStockLevel() {
        ProductRequestDTO dto = createValidDTO();
        assertEquals(10, dto.minStockLevel());
    }

}