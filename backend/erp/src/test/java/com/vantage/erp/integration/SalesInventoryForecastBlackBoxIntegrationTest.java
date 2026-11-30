package com.vantage.erp.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class SalesInventoryForecastBlackBoxIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

// GET /api/inventory 

    @Test
    @DisplayName("GET /api/inventory - Devuelve estado HTTP 200 OK")
    void getInventoryMovements_returnsStatus200() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/inventory", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("GET /api/inventory - Devuelve Content-Type application/json")
    void getInventoryMovements_returnsJsonContentType() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/inventory", String.class);

        assertEquals(MediaType.APPLICATION_JSON, response.getHeaders().getContentType());
    }

    @Test
    @DisplayName("GET /api/inventory - El cuerpo JSON incluye los campos esperados del movimiento")
    void getInventoryMovements_bodyContainsExpectedFields() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/inventory", String.class);

        assertTrue(response.getBody() != null && response.getBody().contains("\"productName\""));
    }

    @Test
    @DisplayName("POST /api/inventory - Método no soportado devuelve 405 Method Not Allowed")
    void postInventoryMovements_returnsStatus405() {
        ResponseEntity<String> response = restTemplate.postForEntity("/api/inventory", "{}", String.class);

        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, response.getStatusCode());
    }

// GET /api/sales 

    @Test
    @DisplayName("GET /api/sales - Devuelve estado HTTP 200 OK")
    void getSales_returnsStatus200() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/sales", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("GET /api/sales - Devuelve Content-Type application/json")
    void getSales_returnsJsonContentType() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/sales", String.class);

        assertEquals(MediaType.APPLICATION_JSON, response.getHeaders().getContentType());
    }

    @Test
    @DisplayName("GET /api/sales - El cuerpo JSON contiene el código de venta esperado")
    void getSales_bodyContainsSaleCode() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/sales", String.class);

        assertTrue(response.getBody() != null && response.getBody().contains("\"VEN-1001\""));
    }

    @Test
    @DisplayName("POST /api/sales - Método no soportado devuelve 405 Method Not Allowed")
    void postSales_returnsStatus405() {
        ResponseEntity<String> response = restTemplate.postForEntity("/api/sales", "{}", String.class);

        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, response.getStatusCode());
    }

// GET /api/products/{id}/predict

    @Test
    @DisplayName("GET /api/products/1/predict - Producto existente devuelve 200 OK")
    void getForecast_existingProductId_returnsStatus200() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/products/1/predict", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("GET /api/products/1/predict - Producto existente devuelve predicción en el cuerpo JSON")
    void getForecast_existingProductId_returnsPredictionBody() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/products/1/predict", String.class);

        assertTrue(response.getBody() != null && response.getBody().contains("\"estimatedDaysToDepletion\""));
    }

    @Test
    @DisplayName("GET /api/products/999999/predict - ID inexistente devuelve 404 Not Found")
    void getForecast_nonExistentProductId_returnsStatus404() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/products/999999/predict", String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @DisplayName("GET /api/products/0/predict - Valor límite ID cero devuelve 404 Not Found")
    void getForecast_zeroProductId_returnsStatus404() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/products/0/predict", String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @DisplayName("GET /api/products/-1/predict - Valor límite ID negativo devuelve 404 Not Found")
    void getForecast_negativeProductId_returnsStatus404() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/products/-1/predict", String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    @DisplayName("GET /api/products/abc/predict - Tipo de parámetro inválido devuelve 400 Bad Request")
    void getForecast_nonNumericProductId_returnsStatus400() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/products/abc/predict", String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

// GET /api/products/forecast-summary 

    @Test
    @DisplayName("GET /api/products/forecast-summary - Devuelve estado HTTP 200 OK")
    void getForecastSummary_returnsStatus200() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/products/forecast-summary", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    @DisplayName("GET /api/products/forecast-summary - Devuelve una lista JSON no nula")
    void getForecastSummary_returnsNonNullBody() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/products/forecast-summary", String.class);

        assertNotNull(response.getBody());
    }
}