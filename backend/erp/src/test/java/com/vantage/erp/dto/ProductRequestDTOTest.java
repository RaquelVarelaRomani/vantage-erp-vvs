package com.vantage.erp.dto;

import java.math.BigDecimal;
import java.util.Random;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductRequestDTOTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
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
    void shouldAcceptValidName() {
        ProductRequestDTO dto = createValidDTO();
        assertTrue(validator.validateProperty(dto, "name").isEmpty());
    }

    // Partición equivalente
    @Test
    void shouldRejectNullName() {
        ProductRequestDTO dto = new ProductRequestDTO(
                null, 25, new BigDecimal("299.99"), 10
        );
        assertFalse(validator.validateProperty(dto, "name").isEmpty());
    }

    // Partición equivalente: nombre visualmente vacío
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

    // Aleatorio
    @Test
    void shouldAcceptRandomValidName() {
        Random random = new Random(42);

        int length = random.nextInt(1, 101);
        StringBuilder name = new StringBuilder();

        for (int i = 0; i < length; i++) {
            name.append((char) random.nextInt('A', 'Z' + 1));
        }

        ProductRequestDTO dto = new ProductRequestDTO(
                name.toString(), 25, new BigDecimal("299.99"), 10
        );
        assertTrue(validator.validateProperty(dto, "name").isEmpty());
    }


    // Stock quantity validation tests

    // Partición equivalente
    @Test
    void shouldAcceptPositiveStockQuantity() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 50, new BigDecimal("299.99"), 10
        );
        assertTrue(validator.validateProperty(dto, "stockQuantity").isEmpty());
    }

    // Partición equivalente
    @Test
    void shouldRejectNegativeStockQuantity() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", -25, new BigDecimal("299.99"), 10
        );
        assertFalse(validator.validateProperty(dto, "stockQuantity").isEmpty());
    }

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

    // Aleatorios
    @Test
    void shouldAcceptRandomPositiveStockQuantity() {
        Random random = new Random(42);
        int stockQuantity = random.nextInt(2, Integer.MAX_VALUE);

        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", stockQuantity, new BigDecimal("299.99"), 10
        );
        assertTrue(validator.validateProperty(dto, "stockQuantity").isEmpty());
    }

    @Test
    void shouldRejectRandomNegativeStockQuantity() {
        Random random = new Random(42);
        int stockQuantity = random.nextInt(Integer.MIN_VALUE, -1);

        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", stockQuantity, new BigDecimal("299.99"), 10
        );
        assertFalse(validator.validateProperty(dto, "stockQuantity").isEmpty());
    }


    // Price validation tests

    // Partición equivalente
    @Test
    void shouldAcceptPositivePrice() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, new BigDecimal("125.50"), 10
        );
        assertTrue(validator.validateProperty(dto, "price").isEmpty());
    }

    // Partición equivalente
    @Test
    void shouldRejectNegativePrice() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, new BigDecimal("-25.50"), 10
        );
        assertFalse(validator.validateProperty(dto, "price").isEmpty());
    }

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

    // Aleatorios
    @Test
    void shouldAcceptRandomPositivePrice() {
        Random random = new Random(42);
        BigDecimal price = BigDecimal.valueOf(
                random.nextLong(2, 1000000), 2
        );

        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, price, 10
        );
        assertTrue(validator.validateProperty(dto, "price").isEmpty());
    }

    @Test
    void shouldRejectRandomNegativePrice() {
        Random random = new Random(42);
        BigDecimal price = BigDecimal.valueOf(
                random.nextLong(-1000000, -1), 2
        );

        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, price, 10
        );
        assertFalse(validator.validateProperty(dto, "price").isEmpty());
    }


    // Minimum stock level validation tests

    // Partición equivalente
    @Test
    void shouldAcceptPositiveMinStockLevel() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, new BigDecimal("299.99"), 15
        );
        assertTrue(validator.validateProperty(dto, "minStockLevel").isEmpty());
    }

    // Partición equivalente
    @Test
    void shouldRejectNegativeMinStockLevel() {
        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, new BigDecimal("299.99"), -10
        );
        assertFalse(validator.validateProperty(dto, "minStockLevel").isEmpty());
    }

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

    // Aleatorios
    @Test
    void shouldAcceptRandomPositiveMinStockLevel() {
        Random random = new Random(42);
        int minStockLevel = random.nextInt(2, Integer.MAX_VALUE);

        ProductRequestDTO dto = new ProductRequestDTO(
                "Monitor 4K", 25, new BigDecimal("299.99"), minStockLevel
        );
        assertTrue(validator.validateProperty(dto, "minStockLevel").isEmpty());
    }

    @Test
    void shouldRejectRandomNegativeMinStockLevel() {
        Random random = new Random(42);
        int minStockLevel = random.nextInt(Integer.MIN_VALUE, -1);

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