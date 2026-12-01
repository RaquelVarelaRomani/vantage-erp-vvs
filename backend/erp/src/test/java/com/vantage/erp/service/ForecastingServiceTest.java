package com.vantage.erp.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import com.vantage.erp.model.ForecastPrediction;
import com.vantage.erp.model.Product;
import com.vantage.erp.repository.ProductRepository;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.lifecycle.BeforeProperty;

class ForecastingServiceTest {

    private ProductRepository productRepository;
    private ForecastingService forecastingService;

    @BeforeEach
    @BeforeProperty
    void setUp() {
        productRepository = mock(ProductRepository.class);
        forecastingService = new ForecastingService(productRepository);
    }

    private Product createProduct(Long id, int stockQuantity, int minStockLevel) {
        Product product = new Product();
        product.setId(id);
        product.setName("Produto Teste " + id);
        product.setPrice(BigDecimal.valueOf(100.0));
        product.setStockQuantity(stockQuantity);
        product.setMinStockLevel(minStockLevel);
        return product;
    }

// predict

    @Test
    void testPredictIdNulo() {
        when(productRepository.findById(null)).thenReturn(Optional.empty());
        Optional<ForecastPrediction> result = forecastingService.predict(null);
        assertTrue(result.isEmpty());
    }

    @Test
    void testPredictProductoInexistente() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        Optional<ForecastPrediction> result = forecastingService.predict(99L);
        assertTrue(result.isEmpty());
    }

    @Test
    void testPredictDevuelveIdCorrecto() {
        Product product = createProduct(42L, 50, 10);
        when(productRepository.findById(42L)).thenReturn(Optional.of(product));
        Optional<ForecastPrediction> result = forecastingService.predict(42L);
        assertEquals(42L, result.get().getProductId());
    }

    @Test
    void testPredictStockSaludableMensaje() {
        Product product = createProduct(1L, 100, 10);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        Optional<ForecastPrediction> result = forecastingService.predict(1L);
        assertEquals("Estoque estável", result.get().getForecastNote());
    }

    @Test
    void testPredictStockSaludableNoCritico() {
        Product product = createProduct(1L, 100, 10);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        Optional<ForecastPrediction> result = forecastingService.predict(1L);
        assertFalse(result.get().isCritical());
    }

    @Test
    void testPredictStockBajoMensaje() {
        Product product = createProduct(2L, 12, 10);
        when(productRepository.findById(2L)).thenReturn(Optional.of(product));
        Optional<ForecastPrediction> result = forecastingService.predict(2L);
        assertEquals("Repor em breve", result.get().getForecastNote());
    }

    @Test
    void testPredictStockIgualMinimoMensaje() {
        Product product = createProduct(3L, 10, 10);
        when(productRepository.findById(3L)).thenReturn(Optional.of(product));
        Optional<ForecastPrediction> result = forecastingService.predict(3L);
        assertEquals("Repor imediatamente", result.get().getForecastNote());
    }

    @Test
    void testPredictStockIgualMinimoCritico() {
        Product product = createProduct(3L, 10, 10);
        when(productRepository.findById(3L)).thenReturn(Optional.of(product));
        Optional<ForecastPrediction> result = forecastingService.predict(3L);
        assertTrue(result.get().isCritical());
    }

    @Test
    void testPredictStockUnoSobreMinimoNoCritico() {
        Product product = createProduct(4L, 11, 10);
        when(productRepository.findById(4L)).thenReturn(Optional.of(product));
        Optional<ForecastPrediction> result = forecastingService.predict(4L);
        assertFalse(result.get().isCritical());
    }

    @Tag("known-bug")
    @Test
    void testPredictStockCero() {
        Product product = createProduct(5L, 0, 5);
        when(productRepository.findById(5L)).thenReturn(Optional.of(product));
        Optional<ForecastPrediction> result = forecastingService.predict(5L);
        assertEquals(0, result.get().getEstimatedDaysToDepletion()); 
        //Cuando el stock es 0, el tiempo para agotarse debería de ser 0 días
    }

    @Test
    void testPredictMinimoCero() {
        Product product = createProduct(6L, 10, 0);
        when(productRepository.findById(6L)).thenReturn(Optional.of(product));
        Optional<ForecastPrediction> result = forecastingService.predict(6L);
        assertEquals(7, result.get().getEstimatedDaysToDepletion());
    }

    @Test
    void testPredictStockMenorCincoUsoDiarioMinimo() {
        Product product = createProduct(7L, 4, 0);
        when(productRepository.findById(7L)).thenReturn(Optional.of(product));
        Optional<ForecastPrediction> result = forecastingService.predict(7L);
        assertEquals(4, result.get().getEstimatedDaysToDepletion());
    }

    @Test
    void testPredictStockUnoMinimoCero() {
        Product product = createProduct(8L, 1, 0);
        when(productRepository.findById(8L)).thenReturn(Optional.of(product));
        Optional<ForecastPrediction> result = forecastingService.predict(8L);
        assertEquals(1, result.get().getEstimatedDaysToDepletion());
    }

    @Property(tries = 100)
    void testPredictAleatorioDiasPositivos(
            @ForAll @IntRange(min = 0, max = 10000) int stock,
            @ForAll @IntRange(min = 0, max = 5000) int minLevel) {
        Product product = createProduct(10L, stock, minLevel);
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));
        Optional<ForecastPrediction> result = forecastingService.predict(10L);
        assertTrue(result.isPresent() && result.get().getEstimatedDaysToDepletion() >= 1);
    }

    @Test
    void testPredictFronteraExactaSieteDiasMensaje() {
        Product product = createProduct(9L, 10, 0);
        when(productRepository.findById(9L)).thenReturn(Optional.of(product));
        Optional<ForecastPrediction> result = forecastingService.predict(9L);
        assertEquals("Repor em breve", result.get().getForecastNote());
    }

    @Test
    void testPredictCalculoExactoDiasConMinStockAlto() {
        Product product = createProduct(11L, 80, 20);
        when(productRepository.findById(11L)).thenReturn(Optional.of(product));
        Optional<ForecastPrediction> result = forecastingService.predict(11L);
        assertEquals(5, result.get().getEstimatedDaysToDepletion());
    }
    
// forecastSummary

    @Test
    void testForecastSummaryListaVacia() {
        when(productRepository.findAll()).thenReturn(Collections.emptyList());
        List<ForecastPrediction> summary = forecastingService.forecastSummary();
        assertTrue(summary.isEmpty());
    }

    @Test
    void testForecastSummaryFiltraUrgentes() {
        Product urgentProduct = createProduct(1L, 5, 10);
        Product stableProduct = createProduct(2L, 100, 10);
        when(productRepository.findAll()).thenReturn(List.of(urgentProduct, stableProduct));
        List<ForecastPrediction> summary = forecastingService.forecastSummary();
        assertEquals(1, summary.size());
    }

    @Tag("known-bug")
    @Test
    void testForecastSummaryFronteraSieteDias() {
        Product sevenDaysProduct = createProduct(7L, 10, 0);
        when(productRepository.findAll()).thenReturn(List.of(sevenDaysProduct));
        List<ForecastPrediction> summary = forecastingService.forecastSummary();
        assertEquals(1, summary.size());
    }

    @Property(tries = 50)
    void testForecastSummaryAleatorioMenorSieteDias(
            @ForAll @IntRange(min = 0, max = 500) int stock1,
            @ForAll @IntRange(min = 0, max = 500) int stock2) {
        Product p1 = createProduct(1L, stock1, 10);
        Product p2 = createProduct(2L, stock2, 20);
        when(productRepository.findAll()).thenReturn(List.of(p1, p2));
        List<ForecastPrediction> summary = forecastingService.forecastSummary();
        assertTrue(summary.stream().allMatch(p -> p.getEstimatedDaysToDepletion() < 7));
    }
}