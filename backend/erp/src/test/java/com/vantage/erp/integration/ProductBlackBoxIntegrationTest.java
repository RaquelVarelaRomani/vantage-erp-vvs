package com.vantage.erp.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Random;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.vantage.erp.dto.ProductRequestDTO;
import com.vantage.erp.dto.ProductResponseDTO;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ProductBlackBoxIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    private Long createdProductId;

    // Elimina el producto temporal para mantener la independencia entre pruebas
    @AfterEach
    void cleanUp() {
        if (createdProductId != null) {
            restTemplate.delete("/api/products/" + createdProductId);
            createdProductId = null;
        }
    }

    // Métodos auxiliares

    // Recupera la lista de productos
    private ProductResponseDTO[] getProducts() {
        return restTemplate.getForEntity("/api/products",
                ProductResponseDTO[].class).getBody();
    }

    // Crea un producto y guarda su identificador para eliminarlo después
    private ResponseEntity<ProductResponseDTO> createProduct(
            ProductRequestDTO request) {

        ResponseEntity<ProductResponseDTO> response =
                restTemplate.postForEntity("/api/products",
                        request, ProductResponseDTO.class);

        if (response.getBody() != null) {
            createdProductId = response.getBody().id();
        }

        return response;
    }

    // Envía una petición POST con datos que se espera que sean inválidos
    private ResponseEntity<String> createInvalidProduct(
            ProductRequestDTO request) {

        return restTemplate.postForEntity("/api/products",
                request, String.class);
    }

    // Envía una petición POST con un JSON construido manualmente
    private ResponseEntity<String> createProductFromJson(String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(json, headers);

        return restTemplate.postForEntity("/api/products",
                request, String.class);
    }


    // GET /api/products

    // Devuelve estado HTTP 200 OK
    @Test
    void getProducts_returnsStatus200() {
        ResponseEntity<String> response =
                restTemplate.getForEntity("/api/products", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    // Devuelve el formato de respuesta esperado
    @Test
    void getProducts_returnsJsonContentType() {
        ResponseEntity<String> response =
                restTemplate.getForEntity("/api/products", String.class);

        assertEquals(MediaType.APPLICATION_JSON,
                response.getHeaders().getContentType());
    }

    // Comprueba los datos de un producto conocido
    @Test
    void getProducts_returnsExpectedProduct() {
        ProductResponseDTO[] products = getProducts();

        assertTrue(products != null
                && Arrays.stream(products).anyMatch(product ->
                        "MacBook Pro".equals(product.name())
                        && product.id() != null
                        && product.createdAt() != null
                        && product.stockQuantity() == 8
                        && product.minStockLevel() == 5
                        && new BigDecimal("14299.90")
                                .compareTo(product.price()) == 0));
    }


    // POST /api/products

    // Creación de productos con datos válidos

    // Partición de equivalencia válida: creación de un producto
    @Test
    void createProduct_returnsStatus200() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10,
                new BigDecimal("25.50"), 5);

        assertEquals(HttpStatus.OK,
                createProduct(request).getStatusCode());
    }

    // Comprueba los datos devueltos y los atributos generados
    @Test
    void createProduct_returnsCorrectProductData() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10,
                new BigDecimal("25.50"), 5);

        ProductResponseDTO product = createProduct(request).getBody();

        assertTrue(product != null
                && product.id() != null
                && product.createdAt() != null
                && request.name().equals(product.name())
                && request.stockQuantity().equals(product.stockQuantity())
                && request.price().compareTo(product.price()) == 0
                && request.minStockLevel().equals(product.minStockLevel()));
    }

    // Comprueba que el producto creado aparece en el listado al hacer un GET
    @Test
    void createProduct_isPersisted() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10,
                new BigDecimal("25.50"), 5);

        createProduct(request);

        ProductResponseDTO[] products = getProducts();

        assertTrue(createdProductId != null
                && products != null
                && Arrays.stream(products).anyMatch(product ->
                        createdProductId.equals(product.id())
                        && request.name().equals(product.name())
                        && request.stockQuantity().equals(product.stockQuantity())
                        && request.price().compareTo(product.price()) == 0
                        && request.minStockLevel().equals(product.minStockLevel())));
    }


    // Análisis de valores frontera válidos

    // Valor frontera válido: stock igual a cero
    @Test
    void createProduct_withZeroStock_returnsStatus200() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto sin stock", 0,
                new BigDecimal("25.50"), 5);

        assertEquals(HttpStatus.OK,
                createProduct(request).getStatusCode());
    }

    // Valor próximo a la frontera válida: stock igual a uno
    @Test
    void createProduct_withStockOne_returnsStatus200() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 1,
                new BigDecimal("25.50"), 5);

        assertEquals(HttpStatus.OK,
                createProduct(request).getStatusCode());
    }

    // Valor positivo próximo a la frontera del precio
    @Test
    void createProduct_withPriceOneCent_returnsStatus200() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10,
                new BigDecimal("0.01"), 5);

        assertEquals(HttpStatus.OK,
                createProduct(request).getStatusCode());
    }

    // Valor frontera válido: stock mínimo igual a cero
    @Test
    void createProduct_withZeroMinStock_returnsStatus200() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10,
                new BigDecimal("25.50"), 0);

        assertEquals(HttpStatus.OK,
                createProduct(request).getStatusCode());
    }

    // Valor próximo a la frontera válida: stock mínimo igual a uno
    @Test
    void createProduct_withMinStockOne_returnsStatus200() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10,
                new BigDecimal("25.50"), 1);

        assertEquals(HttpStatus.OK,
                createProduct(request).getStatusCode());
    }


    // Validación de datos de entrada: particiones inválidas y valores frontera

    // Validación del nombre

    // Partición de equivalencia inválida: nombre vacío
    @Test
    void createProduct_withEmptyName_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "", 10, new BigDecimal("25.50"), 5);

        assertEquals(HttpStatus.BAD_REQUEST,
                createInvalidProduct(request).getStatusCode());
    }

    // Partición de equivalencia inválida: nombre formado por espacios
    @Test
    void createProduct_withBlankName_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "   ", 10, new BigDecimal("25.50"), 5);

        assertEquals(HttpStatus.BAD_REQUEST,
                createInvalidProduct(request).getStatusCode());
    }

    // Partición de equivalencia inválida: nombre nulo
    @Test
    void createProduct_withNullName_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                null, 10, new BigDecimal("25.50"), 5);

        assertEquals(HttpStatus.BAD_REQUEST,
                createInvalidProduct(request).getStatusCode());
    }


    // Validación del stock

    // Valor próximo a la frontera inválida: stock igual a -1
    @Test
    void createProduct_withNegativeStock_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", -1,
                new BigDecimal("25.50"), 5);

        assertEquals(HttpStatus.BAD_REQUEST,
                createInvalidProduct(request).getStatusCode());
    }

    // Partición de equivalencia inválida: stock nulo
    @Test
    void createProduct_withNullStock_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", null,
                new BigDecimal("25.50"), 5);

        assertEquals(HttpStatus.BAD_REQUEST,
                createInvalidProduct(request).getStatusCode());
    }


    // Validación del precio

    // Valor frontera inválido: precio igual a cero
    @Test
    void createProduct_withZeroPrice_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10,
                BigDecimal.ZERO, 5);

        assertEquals(HttpStatus.BAD_REQUEST,
                createInvalidProduct(request).getStatusCode());
    }

    // Valor próximo a la frontera inválida: precio negativo
    @Test
    void createProduct_withNegativePrice_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10,
                new BigDecimal("-0.01"), 5);

        assertEquals(HttpStatus.BAD_REQUEST,
                createInvalidProduct(request).getStatusCode());
    }

    // Partición de equivalencia inválida: precio nulo
    @Test
    void createProduct_withNullPrice_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10, null, 5);

        assertEquals(HttpStatus.BAD_REQUEST,
                createInvalidProduct(request).getStatusCode());
    }


    // Validación del stock mínimo

    // Valor próximo a la frontera inválida: stock mínimo igual a -1
    @Test
    void createProduct_withNegativeMinStock_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10,
                new BigDecimal("25.50"), -1);

        assertEquals(HttpStatus.BAD_REQUEST,
                createInvalidProduct(request).getStatusCode());
    }

    // Partición de equivalencia inválida: stock mínimo nulo
    @Test
    void createProduct_withNullMinStock_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10,
                new BigDecimal("25.50"), null);

        assertEquals(HttpStatus.BAD_REQUEST,
                createInvalidProduct(request).getStatusCode());
    }


    // Validación del formato de la petición

    // Partición de equivalencia inválida: JSON mal formado
    @Test
    void createProduct_withMalformedJson_returnsStatus400() {
        String json = "{\"name\": \"Producto de integración\",";

        assertEquals(HttpStatus.BAD_REQUEST,
                createProductFromJson(json).getStatusCode());
    }

    // Partición de equivalencia inválida: tipo de dato incorrecto
    @Test
    void createProduct_withInvalidStockType_returnsStatus400() {
        String json = """
                {
                    "name": "Producto de integración",
                    "stockQuantity": "abc",
                    "price": 25.50,
                    "minStockLevel": 5
                }
                """;

        assertEquals(HttpStatus.BAD_REQUEST,
                createProductFromJson(json).getStatusCode());
    }

    // Partición de equivalencia inválida: objeto JSON sin atributos
    @Test
    void createProduct_withEmptyJson_returnsStatus400() {
        assertEquals(HttpStatus.BAD_REQUEST,
                createProductFromJson("{}").getStatusCode());
    }


    // Pruebas con entradas aleatorias

    // Entrada aleatoria dentro de las particiones de equivalencia válidas
    @Test
    void createProduct_withRandomValidData_returnsStatus200() {
        Random random = new Random(42);

        ProductRequestDTO request = new ProductRequestDTO(
                "Producto " + random.nextInt(10000),
                random.nextInt(1000),
                BigDecimal.valueOf(random.nextInt(100000) + 1, 2),
                random.nextInt(100));

        assertEquals(HttpStatus.OK,
                createProduct(request).getStatusCode());
    }


    // Validación de restricciones de persistencia

    // Nombre de 256 caracteres: comprueba el tratamiento de nombres largos
    @Test
    void createProduct_withTooLongName_returnsStatus400() {
        ProductRequestDTO request = new ProductRequestDTO(
                "a".repeat(256), 10,
                new BigDecimal("25.50"), 5);

        assertEquals(HttpStatus.BAD_REQUEST,
                createInvalidProduct(request).getStatusCode());
    }

    // Comprueba que no se pierde precisión decimal al almacenar el precio
    @Test
    void createProduct_withMoreThanTwoDecimals_preservesPrice() {
        ProductRequestDTO request = new ProductRequestDTO(
                "Producto de integración", 10,
                new BigDecimal("25.123"), 5);

        createProduct(request);

        ProductResponseDTO[] products = getProducts();

        BigDecimal storedPrice = products == null
                ? null
                : Arrays.stream(products)
                        .filter(product -> createdProductId != null
                                && createdProductId.equals(product.id()))
                        .map(ProductResponseDTO::price)
                        .findFirst()
                        .orElse(null);

        assertEquals(request.price().stripTrailingZeros(),
                storedPrice == null
                        ? null
                        : storedPrice.stripTrailingZeros());
    }
}