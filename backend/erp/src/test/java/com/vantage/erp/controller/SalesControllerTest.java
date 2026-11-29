package com.vantage.erp.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.vantage.erp.controller.SalesController.SaleResponse;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.LongRange;

class SalesControllerTest {

    private SalesController salesController;

    @BeforeEach
    void setUp() {
        salesController = new SalesController();
    }

// getSales

    @Test
    void testGetSalesStatusOk() {
        ResponseEntity<List<SaleResponse>> response = salesController.getSales();
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testGetSalesCuerpoNoNulo() {
        ResponseEntity<List<SaleResponse>> response = salesController.getSales();
        assertNotNull(response.getBody());
    }

    @Test
    void testGetSalesCantidadElementos() {
        ResponseEntity<List<SaleResponse>> response = salesController.getSales();
        assertEquals(4, response.getBody().size());
    }

    @Test
    void testGetSalesPrimeraVentaCodigo() {
        ResponseEntity<List<SaleResponse>> response = salesController.getSales();
        assertEquals("VEN-1001", response.getBody().get(0).code());
    }

    @Test
    void testGetSalesPrimeraVentaTotal() {
        ResponseEntity<List<SaleResponse>> response = salesController.getSales();
        assertEquals(new BigDecimal("14299.90"), response.getBody().get(0).total());
    }

    @Test
    void testGetSalesTerceraVentaEstadoPending() {
        ResponseEntity<List<SaleResponse>> response = salesController.getSales();
        assertEquals("PENDING", response.getBody().get(2).status());
    }

    @Test
    void testGetSalesUltimaVentaProducto() {
        ResponseEntity<List<SaleResponse>> response = salesController.getSales();
        assertEquals("Mouse Ergonomico", response.getBody().get(3).productName());
    }

    @Test
    void testGetSalesFechasAnterioresAAhora() {
        ResponseEntity<List<SaleResponse>> response = salesController.getSales();
        assertTrue(response.getBody().stream().allMatch(s -> s.soldAt().isBefore(OffsetDateTime.now().plusSeconds(1))));
    }

// SaleResponse

    @Test
    void testSaleResponseId() {
        OffsetDateTime now = OffsetDateTime.now();
        SaleResponse sale = new SaleResponse(10L, "VEN-2001", "Teclado", 2, new BigDecimal("199.90"), "PAID", now);
        assertEquals(10L, sale.id());
    }

    @Test
    void testSaleResponseQuantity() {
        OffsetDateTime now = OffsetDateTime.now();
        SaleResponse sale = new SaleResponse(10L, "VEN-2001", "Teclado", 2, new BigDecimal("199.90"), "PAID", now);
        assertEquals(2, sale.quantity());
    }

    @Test
    void testSaleResponseStatus() {
        OffsetDateTime now = OffsetDateTime.now();
        SaleResponse sale = new SaleResponse(10L, "VEN-2001", "Teclado", 2, new BigDecimal("199.90"), "PAID", now);
        assertEquals("PAID", sale.status());
    }

    @Test
    void testSaleResponseSoldAt() {
        OffsetDateTime now = OffsetDateTime.now();
        SaleResponse sale = new SaleResponse(10L, "VEN-2001", "Teclado", 2, new BigDecimal("199.90"), "PAID", now);
        assertEquals(now, sale.soldAt());
    }

    @Property(tries = 50)
    void testSaleResponseAleatorioMantieneTotal(
            @ForAll @LongRange(min = 1, max = 1000) long id,
            @ForAll String productName,
            @ForAll @IntRange(min = 1, max = 100) int quantity,
            @ForAll @IntRange(min = 1, max = 10000) int cents) {
        BigDecimal total = BigDecimal.valueOf(cents, 2);
        SaleResponse sale = new SaleResponse(id, "VEN-9999", productName, quantity, total, "PAID", OffsetDateTime.now());
        assertEquals(total, sale.total());
    }
}