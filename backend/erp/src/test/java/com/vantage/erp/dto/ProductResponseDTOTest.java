package com.vantage.erp.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.AlphaChars;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.LongRange;
import net.jqwik.api.constraints.StringLength;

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

    // Partición equivalente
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

    // Aleatorios y valores extremos del dominio seleccionado

    @Property(tries = 50)
    void shouldInitializeRandomId(
            @ForAll @LongRange(min = 1, max = Long.MAX_VALUE)
            long id) {

        ProductResponseDTO dto = new ProductResponseDTO(
                id, "Monitor 4K", 25,
                new BigDecimal("299.99"), 10, CREATED_AT
        );

        assertEquals(id, dto.id());
    }

    @Property(tries = 50)
    void shouldInitializeRandomName(
            @ForAll @AlphaChars @StringLength(min = 1, max = 100)
            String name) {

        ProductResponseDTO dto = new ProductResponseDTO(
                10L, name, 25,
                new BigDecimal("299.99"), 10, CREATED_AT
        );

        assertEquals(name, dto.name());
    }

    @Property(tries = 50)
    void shouldInitializeRandomStockQuantity(
            @ForAll @IntRange(min = 0, max = Integer.MAX_VALUE)
            int stockQuantity) {

        ProductResponseDTO dto = new ProductResponseDTO(
                10L, "Monitor 4K", stockQuantity,
                new BigDecimal("299.99"), 10, CREATED_AT
        );

        assertEquals(stockQuantity, dto.stockQuantity());
    }

    @Property(tries = 50)
    void shouldInitializeRandomPrice(
            @ForAll @LongRange(min = 1, max = 1000000)
            long priceInCents) {

        BigDecimal price = BigDecimal.valueOf(priceInCents, 2);

        ProductResponseDTO dto = new ProductResponseDTO(
                10L, "Monitor 4K", 25,
                price, 10, CREATED_AT
        );

        assertEquals(price, dto.price());
    }

    @Property(tries = 50)
    void shouldInitializeRandomMinStockLevel(
            @ForAll @IntRange(min = 0, max = Integer.MAX_VALUE)
            int minStockLevel) {

        ProductResponseDTO dto = new ProductResponseDTO(
                10L, "Monitor 4K", 25,
                new BigDecimal("299.99"), minStockLevel, CREATED_AT
        );

        assertEquals(minStockLevel, dto.minStockLevel());
    }

    @Property(tries = 50)
    void shouldInitializeRandomCreatedAt(
            @ForAll @IntRange(min = -3650, max = 3650)
            int days) {

        OffsetDateTime date = CREATED_AT.plusDays(days);

        ProductResponseDTO dto = new ProductResponseDTO(
                10L, "Monitor 4K", 25,
                new BigDecimal("299.99"), 10, date
        );

        assertEquals(date, dto.createdAt());
    }
}