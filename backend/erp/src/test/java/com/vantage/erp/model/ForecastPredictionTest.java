package com.vantage.erp.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.LongRange;

class ForecastPredictionTest {

    @Test
    void testConstructorVacioProductIdNulo() {
        ForecastPrediction prediction = new ForecastPrediction();
        assertNull(prediction.getProductId());
    }

    @Test
    void testGetProductId() {
        ForecastPrediction prediction = new ForecastPrediction(1L, 5, "Repor em breve", false);
        assertEquals(1L, prediction.getProductId());
    }

    @Test
    void testSetProductId() {
        ForecastPrediction prediction = new ForecastPrediction();
        prediction.setProductId(10L);
        assertEquals(10L, prediction.getProductId());
    }

    @Test
    void testGetEstimatedDaysToDepletion() {
        ForecastPrediction prediction = new ForecastPrediction(1L, 5, "Repor em breve", false);
        assertEquals(5, prediction.getEstimatedDaysToDepletion());
    }

    @Test
    void testSetEstimatedDaysToDepletion() {
        ForecastPrediction prediction = new ForecastPrediction();
        prediction.setEstimatedDaysToDepletion(12);
        assertEquals(12, prediction.getEstimatedDaysToDepletion());
    }

    @Test
    void testGetForecastNote() {
        ForecastPrediction prediction = new ForecastPrediction(1L, 5, "Repor em breve", false);
        assertEquals("Repor em breve", prediction.getForecastNote());
    }

    @Test
    void testSetForecastNote() {
        ForecastPrediction prediction = new ForecastPrediction();
        prediction.setForecastNote("Estoque estável");
        assertEquals("Estoque estável", prediction.getForecastNote());
    }

    @Test
    void testIsCriticalTrue() {
        ForecastPrediction prediction = new ForecastPrediction(1L, 1, "Repor imediatamente", true);
        assertTrue(prediction.isCritical());
    }

    @Test
    void testSetCriticalFalse() {
        ForecastPrediction prediction = new ForecastPrediction();
        prediction.setCritical(false);
        assertFalse(prediction.isCritical());
    }

    @Property(tries = 50)
    void testConstructorAleatorioMantieneDatos(
            @ForAll @LongRange(min = 1, max = 1000) long id,
            @ForAll @IntRange(min = 0, max = 365) int days,
            @ForAll String note,
            @ForAll boolean critical) {
        ForecastPrediction prediction = new ForecastPrediction(id, days, note, critical);
        assertEquals(days, prediction.getEstimatedDaysToDepletion());
    }


    @Test
    void testEqualsMismoObjeto() {
        ForecastPrediction prediction = new ForecastPrediction(1L, 5, "Nota", false);
        assertEquals(prediction, prediction);
    }

    @Test
    void testEqualsObjetosIguales() {
        ForecastPrediction p1 = new ForecastPrediction(1L, 5, "Nota", false);
        ForecastPrediction p2 = new ForecastPrediction(1L, 5, "Nota", false);
        assertEquals(p1, p2);
    }

    @Test
    void testEqualsConNulo() {
        ForecastPrediction prediction = new ForecastPrediction(1L, 5, "Nota", false);
        assertNotEquals(prediction, null);
    }

    @Test
    void testEqualsOtraClase() {
        ForecastPrediction prediction = new ForecastPrediction(1L, 5, "Nota", false);
        assertNotEquals(prediction, "otro objeto");
    }

    @Test
    void testEqualsDiferenteProductId() {
        ForecastPrediction p1 = new ForecastPrediction(1L, 5, "Nota", false);
        ForecastPrediction p2 = new ForecastPrediction(2L, 5, "Nota", false);
        assertNotEquals(p1, p2);
    }

    @Test
    void testEqualsDiferenteDias() {
        ForecastPrediction p1 = new ForecastPrediction(1L, 5, "Nota", false);
        ForecastPrediction p2 = new ForecastPrediction(1L, 6, "Nota", false);
        assertNotEquals(p1, p2);
    }

    @Test
    void testEqualsDiferenteNota() {
        ForecastPrediction p1 = new ForecastPrediction(1L, 5, "Nota 1", false);
        ForecastPrediction p2 = new ForecastPrediction(1L, 5, "Nota 2", false);
        assertNotEquals(p1, p2);
    }

    @Test
    void testEqualsDiferenteCritical() {
        ForecastPrediction p1 = new ForecastPrediction(1L, 5, "Nota", true);
        ForecastPrediction p2 = new ForecastPrediction(1L, 5, "Nota", false);
        assertNotEquals(p1, p2);
    }

    @Test
    void testHashCodeObjetosIguales() {
        ForecastPrediction p1 = new ForecastPrediction(1L, 5, "Nota", false);
        ForecastPrediction p2 = new ForecastPrediction(1L, 5, "Nota", false);
        assertEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    void testToStringContieneCampos() {
        ForecastPrediction prediction = new ForecastPrediction(1L, 5, "Nota", true);
        assertTrue(prediction.toString().contains("productId=1"));
    }

    @Test
    void testToStringContieneNota() {
        ForecastPrediction prediction = new ForecastPrediction(1L, 5, "Nota", true);
        assertTrue(prediction.toString().contains("forecastNote='Nota'"));
    }

    @Test
    void testHashCodeNoEsCeroParaObjetoConDatos() {
        ForecastPrediction prediction = new ForecastPrediction(1L, 5, "Repor em breve", false);
        assertNotEquals(0, prediction.hashCode());
    }
}