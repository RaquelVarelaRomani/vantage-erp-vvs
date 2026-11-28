package com.vantage.erp.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Random;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductResponseDTOTest {

    private static final OffsetDateTime CREATED_AT =
            OffsetDateTime.parse("2026-11-28T10:00:00+01:00");

    private ProductResponseDTO createDTO() {
        return new ProductResponseDTO(
                10L,
                "Monitor 4K",
                25,
                new BigDecimal("299.99"),
                10,
                CREATED_AT
        );
    }


    // Tests del constructor y métodos de acceso

    // Particiones equivalentes
    @Test
    void shouldInitializeId() {
        ProductResponseDTO dto = createDTO();
        assertEquals(10L, dto.id());
    }

    @Test
    void shouldInitializeName() {
        ProductResponseDTO dto = createDTO();
        assertEquals("Monitor 4K", dto.name());
    }

    @Test
    void shouldInitializeStockQuantity() {
        ProductResponseDTO dto = createDTO();
        assertEquals(25, dto.stockQuantity());
    }

    @Test
    void shouldInitializePrice() {
        ProductResponseDTO dto = createDTO();
        assertEquals(new BigDecimal("299.99"), dto.price());
    }

    @Test
    void shouldInitializeMinStockLevel() {
        ProductResponseDTO dto = createDTO();
        assertEquals(10, dto.minStockLevel());
    }

    @Test
    void shouldInitializeCreatedAt() {
        ProductResponseDTO dto = createDTO();
        assertEquals(CREATED_AT, dto.createdAt());
    }

    // Valores frontera
    @Test
    void shouldInitializeMinimumId() {
        ProductResponseDTO dto = new ProductResponseDTO(
                1L, "Monitor 4K", 25,
                new BigDecimal("299.99"), 10, CREATED_AT
        );
        assertEquals(1L, dto.id());
    }

    @Test
    void shouldInitializeSingleCharacterName() {
        ProductResponseDTO dto = new ProductResponseDTO(
                10L, "A", 25,
                new BigDecimal("299.99"), 10, CREATED_AT
        );
        assertEquals("A", dto.name());
    }

    @Test
    void shouldInitializeZeroStockQuantity() {
        ProductResponseDTO dto = new ProductResponseDTO(
                10L, "Monitor 4K", 0,
                new BigDecimal("299.99"), 10, CREATED_AT
        );
        assertEquals(0, dto.stockQuantity());
    }

    @Test
    void shouldInitializeSmallPositivePrice() {
        ProductResponseDTO dto = new ProductResponseDTO(
                10L, "Monitor 4K", 25,
                new BigDecimal("0.01"), 10, CREATED_AT
        );
        assertEquals(new BigDecimal("0.01"), dto.price());
    }

    @Test
    void shouldInitializeZeroMinStockLevel() {
        ProductResponseDTO dto = new ProductResponseDTO(
                10L, "Monitor 4K", 25,
                new BigDecimal("299.99"), 0, CREATED_AT
        );
        assertEquals(0, dto.minStockLevel());
    }

    // Caso alternativo
    @Test
    void shouldInitializeDifferentCreatedAt() {
        OffsetDateTime date =
                OffsetDateTime.parse("2025-01-01T00:00:00Z");

        ProductResponseDTO dto = new ProductResponseDTO(
                10L, "Monitor 4K", 25,
                new BigDecimal("299.99"), 10, date
        );
        assertEquals(date, dto.createdAt());
    }

    // Aleatorio
    @Test
    void shouldInitializeRandomStockQuantity() {
        Random random = new Random(42);
        int stockQuantity = random.nextInt(2, Integer.MAX_VALUE);

        ProductResponseDTO dto = new ProductResponseDTO(
                10L, "Monitor 4K", stockQuantity,
                new BigDecimal("299.99"), 10, CREATED_AT
        );
        assertEquals(stockQuantity, dto.stockQuantity());
    }

    @Test
    void shouldInitializeRandomId() {
        Random random = new Random(42);
        long id = random.nextLong(2, Long.MAX_VALUE);

        ProductResponseDTO dto = new ProductResponseDTO(
                id, "Monitor 4K", 25,
                new BigDecimal("299.99"), 10, CREATED_AT
        );
        assertEquals(id, dto.id());
    }

    @Test
    void shouldInitializeRandomName() {
        Random random = new Random(42);
        int length = random.nextInt(1, 101);
        StringBuilder name = new StringBuilder();

        for (int i = 0; i < length; i++) {
            name.append((char) random.nextInt('A', 'Z' + 1));
        }

        ProductResponseDTO dto = new ProductResponseDTO(
                10L, name.toString(), 25,
                new BigDecimal("299.99"), 10, CREATED_AT
        );
        assertEquals(name.toString(), dto.name());
    }

    @Test
    void shouldInitializeRandomPrice() {
        Random random = new Random(42);
        BigDecimal price = BigDecimal.valueOf(
                random.nextLong(2, 1000000), 2
        );

        ProductResponseDTO dto = new ProductResponseDTO(
                10L, "Monitor 4K", 25,
                price, 10, CREATED_AT
        );
        assertEquals(price, dto.price());
    }

    @Test
    void shouldInitializeRandomMinStockLevel() {
        Random random = new Random(42);
        int minStockLevel = random.nextInt(2, Integer.MAX_VALUE);

        ProductResponseDTO dto = new ProductResponseDTO(
                10L, "Monitor 4K", 25,
                new BigDecimal("299.99"), minStockLevel, CREATED_AT
        );
        assertEquals(minStockLevel, dto.minStockLevel());
    }

    @Test
    void shouldInitializeRandomCreatedAt() {
        Random random = new Random(42);
        OffsetDateTime date = CREATED_AT.minusDays(
                random.nextInt(1, 3651)
        );

        ProductResponseDTO dto = new ProductResponseDTO(
                10L, "Monitor 4K", 25,
                new BigDecimal("299.99"), 10, date
        );
        assertEquals(date, dto.createdAt());
    }
}