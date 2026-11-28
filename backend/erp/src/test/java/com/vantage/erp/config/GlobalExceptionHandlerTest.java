package com.vantage.erp.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.hibernate.validator.internal.engine.path.PathImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

// handleMethodArgumentNotValid

    @Test
    void testHandleMethodArgumentNotValidStatusCode() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("product", "name", "não pode estar vazio")));
        ResponseEntity<Object> response = exceptionHandler.handleMethodArgumentNotValid(
                ex, new HttpHeaders(), HttpStatus.BAD_REQUEST, mock(WebRequest.class));
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testHandleMethodArgumentNotValidMensajeError() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("product", "price", "deve ser positivo")));
        ResponseEntity<Object> response = exceptionHandler.handleMethodArgumentNotValid(
                ex, new HttpHeaders(), HttpStatus.BAD_REQUEST, mock(WebRequest.class));
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("Validação de entrada falhou", body.get("error"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testHandleMethodArgumentNotValidListaCampos() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(List.of(new FieldError("product", "stock", "mínimo 0")));
        ResponseEntity<Object> response = exceptionHandler.handleMethodArgumentNotValid(
                ex, new HttpHeaders(), HttpStatus.BAD_REQUEST, mock(WebRequest.class));
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        List<String> messages = (List<String>) body.get("messages");
        assertEquals("stock: mínimo 0", messages.get(0));
    }

// handleConstraintViolation

    @Test
    void testHandleConstraintViolationStatusCode() {
        ConstraintViolationException ex = new ConstraintViolationException(Set.of());
        var response = exceptionHandler.handleConstraintViolation(ex);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testHandleConstraintViolationDetalleViolacion() {
        ConstraintViolation<Object> violation = mock(ConstraintViolation.class);
        when(violation.getPropertyPath()).thenReturn(PathImpl.createPathFromString("id"));
        when(violation.getMessage()).thenReturn("deve ser maior que 0");
        ConstraintViolationException ex = new ConstraintViolationException(Set.of(violation));
        var response = exceptionHandler.handleConstraintViolation(ex);
        List<String> messages = (List<String>) response.getBody().get("messages");
        assertEquals("id: deve ser maior que 0", messages.get(0));
    }

// handleHttpRequestMethodNotSupported

    @Test
    void testHandleHttpRequestMethodNotSupportedStatusCode() {
        HttpRequestMethodNotSupportedException ex = new HttpRequestMethodNotSupportedException("DELETE");
        ResponseEntity<Object> response = exceptionHandler.handleHttpRequestMethodNotSupported(
                ex, new HttpHeaders(), HttpStatus.METHOD_NOT_ALLOWED, mock(WebRequest.class));
        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, response.getStatusCode());
    }

    @Test
    @SuppressWarnings("unchecked")
    void testHandleHttpRequestMethodNotSupportedErrorTitle() {
        HttpRequestMethodNotSupportedException ex = new HttpRequestMethodNotSupportedException("PATCH");
        ResponseEntity<Object> response = exceptionHandler.handleHttpRequestMethodNotSupported(
                ex, new HttpHeaders(), HttpStatus.METHOD_NOT_ALLOWED, mock(WebRequest.class));
        Map<String, Object> body = (Map<String, Object>) response.getBody();
        assertEquals("Método HTTP não suportado", body.get("error"));
    }

// handleGenericException

    @Test
    void testHandleGenericExceptionStatusCode() {
        var response = exceptionHandler.handleGenericException(new RuntimeException("Fallo inesperado"));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }

    @Test
    void testHandleGenericExceptionOcultaDetalleInterno() {
        var response = exceptionHandler.handleGenericException(new NullPointerException("Secret stack"));
        assertEquals("Ocorreu um problema ao processar a solicitação.", response.getBody().get("message"));
    }

    @Test
    void testHandleGenericExceptionIncluyeTimestamp() {
        var response = exceptionHandler.handleGenericException(new Exception("Error"));
        assertNotNull(response.getBody().get("timestamp"));
    }

    @Property(tries = 30)
    void testHandleGenericExceptionSiempreDevuelve500(@ForAll String randomMessage) {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        var response = handler.handleGenericException(new RuntimeException(randomMessage));
        assertTrue(response.getStatusCode().is5xxServerError());
    }
}