package com.arthur.hostfully.infrastructure.exception;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.format.DateTimeParseException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MissingRequestHeaderException;
import com.arthur.hostfully.application.exception.BusinessRuleViolationException;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.InvalidInputException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;

import jakarta.servlet.http.HttpServletRequest;

class GlobalExceptionHandlerTest {

  private GlobalExceptionHandler handler;
  private HttpServletRequest request;

  @BeforeEach
  void setup() {
    handler = new GlobalExceptionHandler();
    request = mock(HttpServletRequest.class);
    when(request.getRequestURI()).thenReturn("/test");
  }

  @SuppressWarnings("null")
  @Test
  void shouldHandleEntityNotFound() {

    EntityNotFoundException ex = new EntityNotFoundException("Not found");

    var response = handler.handleEntityNotFound(ex, request);

    assertEquals(404, response.getStatusCode().value());
    assertEquals("NOT_FOUND", response.getBody().getError());
    assertEquals("Not found", response.getBody().getMessage());
    assertEquals("/test", response.getBody().getPath());
  }

  @SuppressWarnings("null")
  @Test
  void shouldHandleInvalidInput() {

    InvalidInputException ex = new InvalidInputException("Invalid");

    var response = handler.handleInvalidInput(ex, request);

    assertEquals(400, response.getStatusCode().value());
    assertEquals("BAD_REQUEST", response.getBody().getError());
    assertEquals("Invalid", response.getBody().getMessage());
  }

  @SuppressWarnings("null")
  @Test
  void shouldHandleUnauthorized() {

    UnauthorizedActionException ex = new UnauthorizedActionException("Forbidden");

    var response = handler.handleUnauthorized(ex, request);

    assertEquals(403, response.getStatusCode().value());
    assertEquals("FORBIDDEN", response.getBody().getError());
    assertEquals("Forbidden", response.getBody().getMessage());
  }

  @SuppressWarnings("null")
  @Test
  void shouldHandleBusinessRule() {

    BusinessRuleViolationException ex = new BusinessRuleViolationException("Conflict");

    var response = handler.handleBusinessRule(ex, request);

    assertEquals(409, response.getStatusCode().value());
    assertEquals("CONFLICT", response.getBody().getError());
    assertEquals("Conflict", response.getBody().getMessage());
  }

  @SuppressWarnings("null")
  @Test
  void shouldHandleIllegalArgument() {

    IllegalArgumentException ex = new IllegalArgumentException("Bad request");

    var response = handler.handleIllegalArgument(ex, request);

    assertEquals(400, response.getStatusCode().value());
    assertEquals("BAD_REQUEST", response.getBody().getError());
    assertEquals("Bad request", response.getBody().getMessage());
  }

  @SuppressWarnings("null")
  @Test
  void shouldHandleIllegalState() {

    IllegalStateException ex = new IllegalStateException("Conflict state");

    var response = handler.handleIllegalState(ex, request);

    assertEquals(409, response.getStatusCode().value());
    assertEquals("CONFLICT", response.getBody().getError());
    assertEquals("Conflict state", response.getBody().getMessage());
  }

  @SuppressWarnings("null")
  @Test
  void shouldHandleDateParse() {

    DateTimeParseException ex = new DateTimeParseException("Invalid", "2026", 0);

    var response = handler.handleDateParse(ex, request);

    assertEquals(400, response.getStatusCode().value());
    assertEquals("BAD_REQUEST", response.getBody().getError());
    assertEquals("Invalid date format. Expected yyyy-MM-dd", response.getBody().getMessage());
  }

  @SuppressWarnings("null")
  @Test
  void shouldHandleGenericException() {

    Exception ex = new Exception("Unexpected");

    var response = handler.handleGeneric(ex, request);

    assertEquals(500, response.getStatusCode().value());
    assertEquals("INTERNAL_SERVER_ERROR", response.getBody().getError());
    assertEquals("Unexpected error", response.getBody().getMessage());
  }

  @Test
  void shouldHandleMissingRequestHeaderException() {

    MissingRequestHeaderException ex = new MissingRequestHeaderException("userId", null);

    HttpServletRequest request = mock(HttpServletRequest.class);

    when(request.getRequestURI()).thenReturn("/bookings");

    var response = handler.handleMissingHeader(ex, request);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

    ApiError body = response.getBody();

    assertNotNull(body);
    assertEquals(400, body.getStatus());
    assertEquals("BAD_REQUEST", body.getError());
    assertEquals("Missing required header: userId", body.getMessage());
    assertEquals("/bookings", body.getPath());
  }
}
