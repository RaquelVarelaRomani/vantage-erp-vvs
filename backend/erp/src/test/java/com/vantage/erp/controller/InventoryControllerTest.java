package com.vantage.erp.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.OffsetDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.vantage.erp.controller.InventoryController.InventoryMovementResponse;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.LongRange;

class InventoryControllerTest {

    private InventoryController inventoryController;

    @BeforeEach
    void setUp() {
        inventoryController = new InventoryController();
    }

// getInventoryMovements

    @Test
    void testGetInventoryMovementsStatusOk() {
        ResponseEntity<List<InventoryMovementResponse>> response = inventoryController.getInventoryMovements();
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void testGetInventoryMovementsCuerpoNoNulo() {
        ResponseEntity<List<InventoryMovementResponse>> response = inventoryController.getInventoryMovements();
        assertNotNull(response.getBody());
    }

    @Test
    void testGetInventoryMovementsCantidadElementos() {
        ResponseEntity<List<InventoryMovementResponse>> response = inventoryController.getInventoryMovements();
        assertEquals(4, response.getBody().size());
    }

    @Test
    void testGetInventoryMovementsPrimerElementoProducto() {
        ResponseEntity<List<InventoryMovementResponse>> response = inventoryController.getInventoryMovements();
        assertEquals("MacBook Pro", response.getBody().get(0).productName());
    }

    @Test
    void testGetInventoryMovementsPrimerElementoTipo() {
        ResponseEntity<List<InventoryMovementResponse>> response = inventoryController.getInventoryMovements();
        assertEquals("ENTRY", response.getBody().get(0).type());
    }

    @Test
    void testGetInventoryMovementsSegundoElementoTipoExit() {
        ResponseEntity<List<InventoryMovementResponse>> response = inventoryController.getInventoryMovements();
        assertEquals("EXIT", response.getBody().get(1).type());
    }

    @Test
    void testGetInventoryMovementsUltimoElementoCantidad() {
        ResponseEntity<List<InventoryMovementResponse>> response = inventoryController.getInventoryMovements();
        assertEquals(4, response.getBody().get(3).quantity());
    }

    @Test
    void testGetInventoryMovementsFechasAnterioresAAhora() {
        ResponseEntity<List<InventoryMovementResponse>> response = inventoryController.getInventoryMovements();
        assertTrue(response.getBody().stream().allMatch(m -> m.createdAt().isBefore(OffsetDateTime.now().plusSeconds(1))));
    }

// InventoryMovementResponse

    @Test
    void testInventoryMovementResponseId() {
        OffsetDateTime now = OffsetDateTime.now();
        InventoryMovementResponse movement = new InventoryMovementResponse(10L, 20L, "Monitor", "ENTRY", 5, "Compra", now);
        assertEquals(10L, movement.id());
    }

    @Test
    void testInventoryMovementResponseProductId() {
        OffsetDateTime now = OffsetDateTime.now();
        InventoryMovementResponse movement = new InventoryMovementResponse(10L, 20L, "Monitor", "ENTRY", 5, "Compra", now);
        assertEquals(20L, movement.productId());
    }

    @Test
    void testInventoryMovementResponseReason() {
        OffsetDateTime now = OffsetDateTime.now();
        InventoryMovementResponse movement = new InventoryMovementResponse(10L, 20L, "Monitor", "ENTRY", 5, "Compra", now);
        assertEquals("Compra", movement.reason());
    }

    @Test
    void testInventoryMovementResponseCreatedAt() {
        OffsetDateTime now = OffsetDateTime.now();
        InventoryMovementResponse movement = new InventoryMovementResponse(10L, 20L, "Monitor", "ENTRY", 5, "Compra", now);
        assertEquals(now, movement.createdAt());
    }

    @Property(tries = 50)
    void testInventoryMovementResponseAleatorioMantieneCantidad(
            @ForAll @LongRange(min = 1, max = 1000) long id,
            @ForAll @LongRange(min = 1, max = 1000) long productId,
            @ForAll String productName,
            @ForAll @IntRange(min = 0, max = 500) int quantity) {
        InventoryMovementResponse movement = new InventoryMovementResponse(id, productId, productName, "ENTRY", quantity, "Motivo", OffsetDateTime.now());
        assertEquals(quantity, movement.quantity());
    }
}