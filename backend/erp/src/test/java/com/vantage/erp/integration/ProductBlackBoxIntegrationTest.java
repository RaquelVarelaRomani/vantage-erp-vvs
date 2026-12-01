package com.vantage.erp.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Random;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vantage.erp.dto.ProductRequestDTO;
import com.vantage.erp.dto.ProductResponseDTO;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProductBlackBoxIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private Long createdProductId;

    // Elimina únicamente el producto temporal creado por la prueba
    @AfterEach
    void cleanUp() {
        if (createdProductId != null) {
            ResponseEntity<String> response = restTemplate.exchange(
                    "/api/products/" + createdProductId, HttpMethod.DELETE,
                    HttpEntity.EMPTY, String.class);

            // Una prueba de DELETE puede haber eliminado ya el producto
            if (!response.getStatusCode().is2xxSuccessful()
                    && !response.getStatusCode().equals(HttpStatus.NOT_FOUND)) {
                throw new IllegalStateException("No se pudo eliminar el producto temporal: "
                        + response.getStatusCode());
            }
            if (Arrays.stream(getProducts()).anyMatch(p -> createdProductId.equals(p.id()))) {
                throw new IllegalStateException("El producto temporal sigue en el listado");
            }
            createdProductId = null;
        }
    }

    // Métodos auxiliares para preparar y limpiar los datos de las pruebas

    // Recupera el listado para comprobar los cambios en la base de datos
    private ProductResponseDTO[] getProducts() {
        ResponseEntity<ProductResponseDTO[]> response =
                restTemplate.getForEntity("/api/products", ProductResponseDTO[].class);
        if (!response.getStatusCode().equals(HttpStatus.OK) || response.getBody() == null) {
            throw new IllegalStateException("No se pudo recuperar el listado de productos");
        }
        return response.getBody();
    }

    // Crea un producto y guarda su ID para eliminarlo después
    private ResponseEntity<ProductResponseDTO> createProduct(ProductRequestDTO request) {
        ResponseEntity<ProductResponseDTO> response =
                restTemplate.postForEntity("/api/products", request, ProductResponseDTO.class);
        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            createdProductId = response.getBody().id();
        }
        return response;
    }

    // Crea un producto temporal para las pruebas de PUT y DELETE
    private ProductResponseDTO createTestProduct() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10, new BigDecimal("25.50"), 5);
        ResponseEntity<ProductResponseDTO> response = createProduct(request);
        if (!response.getStatusCode().is2xxSuccessful() || createdProductId == null) {
            throw new IllegalStateException("No se pudo crear el producto temporal");
        }
        return response.getBody();
    }

    // Si una petición inválida crea un producto, guarda su ID para limpiarlo
    private void rememberUnexpectedProduct(ResponseEntity<String> response) {
        if (response.getStatusCode().is2xxSuccessful()) {
            if (response.getBody() == null) {
                throw new IllegalStateException("La respuesta no identifica el producto creado");
            }
            try {
                ProductResponseDTO product = objectMapper.readValue(
                        response.getBody(), ProductResponseDTO.class);
                createdProductId = product.id();
            } catch (JsonProcessingException e) {
                throw new IllegalStateException("No se pudo identificar el producto creado", e);
            }
            if (createdProductId == null) {
                throw new IllegalStateException("La respuesta no identifica el producto creado");
            }
        }
    }

    // GET /api/products

    // Devuelve estado HTTP 200 OK
    @Test
    void getProducts_returnsStatus200() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/products", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // Devuelve Content-Type application/json
    @Test
    void getProducts_returnsJsonContentType() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/products", String.class);

        assertEquals(MediaType.APPLICATION_JSON, response.getHeaders().getContentType());
    }

    // Comprueba el contenido de un producto conocido
    @Test
    void getProducts_returnsExpectedProduct() {
        ResponseEntity<ProductResponseDTO[]> response =
                restTemplate.getForEntity("/api/products", ProductResponseDTO[].class);
        ProductResponseDTO[] products = response.getBody();

        assertTrue(products != null && Arrays.stream(products).anyMatch(product ->
                "MacBook Pro".equals(product.name()) && product.id() != null
                && product.createdAt() != null && Integer.valueOf(8).equals(product.stockQuantity())
                && Integer.valueOf(5).equals(product.minStockLevel()) && product.price() != null
                && new BigDecimal("14299.90").compareTo(product.price()) == 0));
    }

    // POST /api/products

    // Partición de equivalencia válida: entrada pseudoaleatoria reproducible
    @Test
    void createProduct_withRandomValidData_returnsStatus200() {
        Random random = new Random(42);
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto " + random.nextInt(10000), random.nextInt(1000),
                BigDecimal.valueOf(random.nextInt(100000) + 1, 2), random.nextInt(100));
        ResponseEntity<ProductResponseDTO> response = createProduct(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // Comprueba los datos devueltos y los atributos generados
    @Test
    void createProduct_returnsCorrectProductData() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10, new BigDecimal("25.50"), 5);
        ProductResponseDTO product = createProduct(request).getBody();

        assertTrue(product != null && product.id() != null && product.createdAt() != null
                && request.name().equals(product.name())
                && request.stockQuantity().equals(product.stockQuantity())
                && product.price() != null && request.price().compareTo(product.price()) == 0
                && request.minStockLevel().equals(product.minStockLevel()));
    }

    // Comprueba que el producto creado aparece en el listado
    @Test
    void createProduct_isPersisted() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10, new BigDecimal("25.50"), 5);
        createProduct(request);
        ProductResponseDTO[] products = getProducts();

        assertTrue(createdProductId != null && Arrays.stream(products).anyMatch(product ->
                createdProductId.equals(product.id()) && request.name().equals(product.name())
                && request.stockQuantity().equals(product.stockQuantity())
                && product.price() != null && request.price().compareTo(product.price()) == 0
                && request.minStockLevel().equals(product.minStockLevel())));
    }

    // Valores frontera válidos: stock y mínimo a cero, precio de un céntimo
    @Test
    void createProduct_withValidBoundaryValues_returnsStatus200() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto límite", 0, new BigDecimal("0.01"), 0);
        ResponseEntity<ProductResponseDTO> response = createProduct(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // Nombre vacío
    @Test
    void createProduct_withEmptyName_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "", 10, new BigDecimal("25.50"), 5);
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/products", request, String.class);
        rememberUnexpectedProduct(response);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Nombre formado por espacios
    @Test
    void createProduct_withBlankName_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "   ", 10, new BigDecimal("25.50"), 5);
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/products", request, String.class);
        rememberUnexpectedProduct(response);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Valor próximo a la frontera inválida: stock igual a -1
    @Test
    void createProduct_withNegativeStock_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", -1, new BigDecimal("25.50"), 5);
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/products", request, String.class);
        rememberUnexpectedProduct(response);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Valor frontera inválido: precio igual a cero
    @Test
    void createProduct_withZeroPrice_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10, BigDecimal.ZERO, 5);
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/products", request, String.class);
        rememberUnexpectedProduct(response);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Valor próximo a la frontera inválida: stock mínimo igual a -1
    @Test
    void createProduct_withNegativeMinStock_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10, new BigDecimal("25.50"), -1);
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/products", request, String.class);
        rememberUnexpectedProduct(response);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Precio nulo
    @Test
    void createProduct_withNullPrice_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10, null, 5);
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/products", request, String.class);
        rememberUnexpectedProduct(response);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Formato inválido: JSON mal formado
    @Test
    void createProduct_withMalformedJson_returnsStatus400() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>("{\"name\":", headers);
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/products", request, String.class);
        rememberUnexpectedProduct(response);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Formato inválido: tipo de dato incorrecto
    @Test
    void createProduct_withInvalidStockType_returnsStatus400() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>("{\"name\":\"Producto\",\"stockQuantity\":\"abc\",\"price\":25.50,\"minStockLevel\":5}", headers);
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/products", request, String.class);
        rememberUnexpectedProduct(response);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Una creación inválida no añade productos al listado
    @Test
    void createProduct_withInvalidData_doesNotCreateProduct() {
        ProductResponseDTO[] before = getProducts();
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto inválido", -1, new BigDecimal("25.50"), 5);
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/products", request, String.class);
        rememberUnexpectedProduct(response);
        ProductResponseDTO[] after = getProducts();

        assertEquals(before.length, after.length);
    }

    // Restricciones de persistencia: fallos documentados en GitHub

    // Nombre de 256 caracteres: comprueba el tratamiento de nombres largos
    @Tag("known-bug")
    @Test
    void createProduct_withTooLongName_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "a".repeat(256), 10, new BigDecimal("25.50"), 5);
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/products", request, String.class);
        rememberUnexpectedProduct(response);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Comprueba que no se pierde precisión decimal al almacenar el precio
    @Tag("known-bug")
    @Test
    void createProduct_withMoreThanTwoDecimals_preservesPrice() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10, new BigDecimal("25.123"), 5);
        createProduct(request);
        ProductResponseDTO[] products = getProducts();
        BigDecimal storedPrice = Arrays.stream(products)
                .filter(product -> createdProductId != null && createdProductId.equals(product.id()))
                .map(ProductResponseDTO::price).filter(price -> price != null)
                .findFirst().orElse(null);

        assertEquals(request.price().stripTrailingZeros(),
                storedPrice == null ? null : storedPrice.stripTrailingZeros());
    }

    // PUT /api/products/{id}

    // Partición equivalente válida: entrada pseudoaleatoria reproducible
    @Test
    void updateProduct_withRandomValidData_returnsStatus200() {
        Long id = createTestProduct().id();
        Random random = new Random(43);
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto modificado " + random.nextInt(10000), random.nextInt(1000),
                BigDecimal.valueOf(random.nextInt(100000) + 1, 2), random.nextInt(100));
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/" + id, HttpMethod.PUT, new HttpEntity<>(request), String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // Comprueba los datos actualizados y conserva el ID y la fecha de creación
    @Test
    void updateProduct_returnsCorrectProductData() {
        Long id = createTestProduct().id();
        ProductResponseDTO original = Arrays.stream(getProducts())
                .filter(product -> id.equals(product.id())).findFirst().orElse(null);
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto modificado", 20, new BigDecimal("35.50"), 8);
        ResponseEntity<ProductResponseDTO> response = restTemplate.exchange(
                "/api/products/" + id, HttpMethod.PUT,
                new HttpEntity<>(request), ProductResponseDTO.class);
        ProductResponseDTO product = response.getBody();

        assertTrue(original != null && original.createdAt() != null && product != null
                && id.equals(product.id()) && product.createdAt() != null
                && original.createdAt().toInstant().equals(product.createdAt().toInstant())
                && request.name().equals(product.name())
                && request.stockQuantity().equals(product.stockQuantity())
                && product.price() != null && request.price().compareTo(product.price()) == 0
                && request.minStockLevel().equals(product.minStockLevel()));
    }

    // Comprueba que los cambios se recuperan mediante GET
    @Test
    void updateProduct_changesArePersisted() {
        Long id = createTestProduct().id();
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto modificado", 20, new BigDecimal("35.50"), 8);
        restTemplate.exchange("/api/products/" + id, HttpMethod.PUT,
                new HttpEntity<>(request), String.class);
        ProductResponseDTO[] products = getProducts();

        assertTrue(Arrays.stream(products).anyMatch(product ->
                id.equals(product.id()) && request.name().equals(product.name())
                && request.stockQuantity().equals(product.stockQuantity())
                && product.price() != null && request.price().compareTo(product.price()) == 0
                && request.minStockLevel().equals(product.minStockLevel())));
    }

    // Valores frontera válidos: stock y mínimo a cero, precio de un céntimo
    @Test
    void updateProduct_withValidBoundaryValues_returnsStatus200() {
        Long id = createTestProduct().id();
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto límite", 0, new BigDecimal("0.01"), 0);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/" + id, HttpMethod.PUT, new HttpEntity<>(request), String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // Nombre vacío: devuelve 400 Bad Request
    @Test
    void updateProduct_withEmptyName_returnsStatus400() {
        Long id = createTestProduct().id();
        ProductRequestDTO request = new ProductRequestDTO(
                "", 10, new BigDecimal("25.50"), 5);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/" + id, HttpMethod.PUT, new HttpEntity<>(request), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Nombre formado por espacios: devuelve 400 Bad Request
    @Test
    void updateProduct_withBlankName_returnsStatus400() {
        Long id = createTestProduct().id();
        ProductRequestDTO request = new ProductRequestDTO(
                "   ", 10, new BigDecimal("25.50"), 5);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/" + id, HttpMethod.PUT, new HttpEntity<>(request), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Valor próximo a la frontera inválida: stock igual a -1
    @Test
    void updateProduct_withNegativeStock_returnsStatus400() {
        Long id = createTestProduct().id();
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", -1, new BigDecimal("25.50"), 5);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/" + id, HttpMethod.PUT, new HttpEntity<>(request), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Valor frontera inválido: precio igual a cero
    @Test
    void updateProduct_withZeroPrice_returnsStatus400() {
        Long id = createTestProduct().id();
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10, BigDecimal.ZERO, 5);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/" + id, HttpMethod.PUT, new HttpEntity<>(request), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Valor próximo a la frontera inválida: stock mínimo igual a -1
    @Test
    void updateProduct_withNegativeMinStock_returnsStatus400() {
        Long id = createTestProduct().id();
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10, new BigDecimal("25.50"), -1);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/" + id, HttpMethod.PUT, new HttpEntity<>(request), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Precio nulo
    @Test
    void updateProduct_withNullPrice_returnsStatus400() {
        Long id = createTestProduct().id();
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10, null, 5);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/" + id, HttpMethod.PUT, new HttpEntity<>(request), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Formato inválido: JSON mal formado
    @Test
    void updateProduct_withMalformedJson_returnsStatus400() {
        Long id = createTestProduct().id();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>("{\"name\":", headers);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/" + id, HttpMethod.PUT, request, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Formato inválido: tipo de dato incorrecto
    @Test
    void updateProduct_withInvalidStockType_returnsStatus400() {
        Long id = createTestProduct().id();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>("{\"name\":\"Producto\",\"stockQuantity\":\"abc\",\"price\":25.50,\"minStockLevel\":5}", headers);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/" + id, HttpMethod.PUT, request, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // Una modificación inválida conserva los datos originales
    @Test
    void updateProduct_withInvalidData_doesNotModifyProduct() {
        Long id = createTestProduct().id();
        ProductResponseDTO original = Arrays.stream(getProducts())
                .filter(product -> id.equals(product.id())).findFirst().orElse(null);
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto modificado", -1, new BigDecimal("35.50"), 8);
        restTemplate.exchange("/api/products/" + id, HttpMethod.PUT,
                new HttpEntity<>(request), String.class);
        ProductResponseDTO[] products = getProducts();

        assertTrue(original != null && Arrays.stream(products).anyMatch(original::equals));
    }

    // Identificador inexistente: devuelve 404 Not Found
    @Test
    void updateProduct_withNonExistingId_returnsStatus404() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto modificado", 20, new BigDecimal("35.50"), 8);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/999999", HttpMethod.PUT, new HttpEntity<>(request), String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // Valor frontera: identificador igual a cero
    @Test
    void updateProduct_withZeroId_returnsStatus404() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto modificado", 20, new BigDecimal("35.50"), 8);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/0", HttpMethod.PUT, new HttpEntity<>(request), String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // Valor próximo a la frontera: identificador negativo
    @Test
    void updateProduct_withNegativeId_returnsStatus404() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto modificado", 20, new BigDecimal("35.50"), 8);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/-1", HttpMethod.PUT, new HttpEntity<>(request), String.class);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    // Identificador no numérico: devuelve 400 Bad Request
    @Test
    void updateProduct_withNonNumericId_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto modificado", 20, new BigDecimal("35.50"), 8);
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/abc", HttpMethod.PUT, new HttpEntity<>(request), String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    // DELETE /api/products/{id}

    // Eliminación de un producto existente: devuelve 204 No Content
    @Test
    void deleteProduct_returnsStatus204() {
        Long id = createTestProduct().id();
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/" + id, HttpMethod.DELETE, HttpEntity.EMPTY, String.class);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    // Comprueba que el producto eliminado no aparece en el listado
    @Test
    void deleteProduct_isRemoved() {
        Long id = createTestProduct().id();
        restTemplate.exchange("/api/products/" + id, HttpMethod.DELETE,
                HttpEntity.EMPTY, String.class);
        ProductResponseDTO[] products = getProducts();

        assertTrue(Arrays.stream(products).noneMatch(product -> id.equals(product.id())));
    }

    // Identificador inexistente: devuelve 204 No Content
    @Test
    void deleteProduct_withNonExistingId_returnsStatus204() {
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/999999", HttpMethod.DELETE, HttpEntity.EMPTY, String.class);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    // Valor frontera: identificador igual a cero
    @Test
    void deleteProduct_withZeroId_returnsStatus204() {
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/0", HttpMethod.DELETE, HttpEntity.EMPTY, String.class);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    // Valor próximo a la frontera: identificador negativo
    @Test
    void deleteProduct_withNegativeId_returnsStatus204() {
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/-1", HttpMethod.DELETE, HttpEntity.EMPTY, String.class);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
    }

    // Identificador no numérico
    @Test
    void deleteProduct_withNonNumericId_returnsStatus400() {
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/products/abc", HttpMethod.DELETE, HttpEntity.EMPTY, String.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
