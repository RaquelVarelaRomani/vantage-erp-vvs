package com.vantage.erp.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.vantage.erp.model.Product;
import com.vantage.erp.repository.ProductRepository;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.LongRange;

@ExtendWith(MockitoExtension.class)
class DataSeederTest {

    @Mock
    private ProductRepository productRepository;
    private DataSeeder dataSeeder;

    @BeforeEach
    void setUp() {
        dataSeeder = new DataSeeder(productRepository);
    }

// run

    @Test
    void testRunConProductosExistentesNoGuardaNada() {
        when(productRepository.count()).thenReturn(1L);
        dataSeeder.run();
        verify(productRepository, never()).saveAll(anyList());
    }

    @Test
    void testRunConArgumentosYProductosExistentesNoGuardaNada() {
        when(productRepository.count()).thenReturn(5L);
        dataSeeder.run("--spring.profiles.active=dev");
        verify(productRepository, never()).saveAll(anyList());
    }

    @Property(tries = 30)
    void testRunConCualquierCountPositivoNoInvocaSaveAll(
            @ForAll @LongRange(min = 1, max = 10000) long existingCount) {
        ProductRepository repoMock = org.mockito.Mockito.mock(ProductRepository.class);
        when(repoMock.count()).thenReturn(existingCount);
        DataSeeder seeder = new DataSeeder(repoMock);
        seeder.run();
        verify(repoMock, never()).saveAll(anyList());
    }

    @Test
    void testRunBaseDatosVaciaInvocaSaveAllUnaVez() {
        when(productRepository.count()).thenReturn(0L);
        dataSeeder.run();
        verify(productRepository, times(1)).saveAll(anyList());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testRunBaseDatosVaciaGuardaCincoProductos() {
        when(productRepository.count()).thenReturn(0L);
        ArgumentCaptor<List<Product>> captor = ArgumentCaptor.forClass(List.class);
        dataSeeder.run();
        verify(productRepository).saveAll(captor.capture());
        assertEquals(5, captor.getValue().size());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testRunBaseDatosVaciaPrimerProductoEsMacBookPro() {
        when(productRepository.count()).thenReturn(0L);
        ArgumentCaptor<List<Product>> captor = ArgumentCaptor.forClass(List.class);
        dataSeeder.run();
        verify(productRepository).saveAll(captor.capture());
        assertEquals("MacBook Pro", captor.getValue().get(0).getName());
    }

@Test
    @SuppressWarnings("unchecked")
    void testRunBaseDatosVaciaPrimerProductoPrecioCorrecto() {
        when(productRepository.count()).thenReturn(0L);
        ArgumentCaptor<List<Product>> captor = ArgumentCaptor.forClass(List.class);
        dataSeeder.run();
        verify(productRepository).saveAll(captor.capture());
        assertEquals(new BigDecimal("14299.90"), captor.getValue().get(0).getPrice());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testRunBaseDatosVaciaUltimoProductoEsMouseErgonomico() {
        when(productRepository.count()).thenReturn(0L);
        ArgumentCaptor<List<Product>> captor = ArgumentCaptor.forClass(List.class);
        dataSeeder.run();
        verify(productRepository).saveAll(captor.capture());
        assertEquals("Mouse Ergonômico", captor.getValue().get(4).getName());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testRunBaseDatosVaciaProductosConIdNuloParaInsercion() {
        when(productRepository.count()).thenReturn(0L);
        ArgumentCaptor<List<Product>> captor = ArgumentCaptor.forClass(List.class);
        dataSeeder.run();
        verify(productRepository).saveAll(captor.capture());
        assertNull(captor.getValue().get(0).getId());
    }
}