package com.vantage.erp.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.vantage.erp.dto.ProductResponseDTO;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProductBlackBoxIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;


    // GET /api/products

    //Devuelve estado HTTP 200 OK
    @Test
    void getProducts_returnsStatus200() {
        ResponseEntity<String> response =
                restTemplate.getForEntity("/api/products", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    //Devuelve Content-Type application/json, formato de respuesta esperado
    @Test
    void getProducts_returnsJsonContentType() {
        ResponseEntity<String> response =
                restTemplate.getForEntity("/api/products", String.class);

        assertEquals(MediaType.APPLICATION_JSON,
                response.getHeaders().getContentType());
    }

    //Devuelve una lista de productos no nula, cuerpo de la respuesta esperado
    @Test
    void getProducts_returnsNonNullBody() {
        ResponseEntity<ProductResponseDTO[]> response =
                restTemplate.getForEntity("/api/products", ProductResponseDTO[].class);

        assertNotNull(response.getBody());
    }

    //Devuelve los productos existentes, lista no vacía
    @Test
    void getProducts_returnsExistingProducts() {
        ResponseEntity<ProductResponseDTO[]> response =
                restTemplate.getForEntity("/api/products", ProductResponseDTO[].class);

        assertTrue(response.getBody().length > 0);
    }

    //Los productos tienen un identificador
    @Test
    void getProducts_returnsProductsWithId() {
        ResponseEntity<ProductResponseDTO[]> response =
                restTemplate.getForEntity("/api/products", ProductResponseDTO[].class);

        assertTrue(response.getBody() != null
                && response.getBody().length > 0
                && Arrays.stream(response.getBody())
                        .allMatch(product -> product.id() != null));
    }

    //Los productos tienen una fecha de creación
    @Test
    void getProducts_returnsProductsWithCreationDate() {
        ResponseEntity<ProductResponseDTO[]> response =
                restTemplate.getForEntity("/api/products", ProductResponseDTO[].class);

        assertTrue(response.getBody() != null
                && response.getBody().length > 0
                && Arrays.stream(response.getBody())
                        .allMatch(product -> product.createdAt() != null));
    }

    //Comprueba que se devuelve un producto conocido, contenido correcto en la respuesta
    @Test
    void getProducts_returnsExpectedProduct() {
        ResponseEntity<ProductResponseDTO[]> response =
                restTemplate.getForEntity("/api/products", ProductResponseDTO[].class);

        assertTrue(response.getBody() != null
                && Arrays.stream(response.getBody())
                        .anyMatch(product ->
                                "MacBook Pro".equals(product.name())
                                && product.stockQuantity() == 8
                                && product.minStockLevel() == 5
                                && new BigDecimal("14299.90")
                                        .compareTo(product.price()) == 0));
    }

}