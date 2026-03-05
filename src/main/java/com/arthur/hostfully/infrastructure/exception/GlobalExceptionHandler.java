package com.arthur.hostfully.infrastructure.exception;

import java.time.Instant;
import java.time.format.DateTimeParseException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.arthur.hostfully.application.exception.EntityNotFoundException;
import com.arthur.hostfully.application.exception.InvalidInputException;
import com.arthur.hostfully.application.exception.UnauthorizedActionException;
import com.arthur.hostfully.application.exception.BusinessRuleViolationException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(EntityNotFoundException.class)
  public ResponseEntity<ApiError> handleEntityNotFound(EntityNotFoundException ex,
      HttpServletRequest request) {

    ApiError error =
        ApiError.builder().timestamp(Instant.now()).status(HttpStatus.NOT_FOUND.value())
            .error("NOT_FOUND").message(ex.getMessage()).path(request.getRequestURI()).build();

    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
  }

  @ExceptionHandler(InvalidInputException.class)
  public ResponseEntity<ApiError> handleInvalidInput(InvalidInputException ex,
      HttpServletRequest request) {

    ApiError error =
        ApiError.builder().timestamp(Instant.now()).status(HttpStatus.BAD_REQUEST.value())
            .error("BAD_REQUEST").message(ex.getMessage()).path(request.getRequestURI()).build();

    return ResponseEntity.badRequest().body(error);
  }

  @ExceptionHandler(UnauthorizedActionException.class)
  public ResponseEntity<ApiError> handleUnauthorized(UnauthorizedActionException ex,
      HttpServletRequest request) {

    ApiError error =
        ApiError.builder().timestamp(Instant.now()).status(HttpStatus.FORBIDDEN.value())
            .error("FORBIDDEN").message(ex.getMessage()).path(request.getRequestURI()).build();

    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
  }

  @ExceptionHandler(BusinessRuleViolationException.class)
  public ResponseEntity<ApiError> handleBusinessRule(BusinessRuleViolationException ex,
      HttpServletRequest request) {

    ApiError error = ApiError.builder().timestamp(Instant.now()).status(HttpStatus.CONFLICT.value())
        .error("CONFLICT").message(ex.getMessage()).path(request.getRequestURI()).build();

    return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex,
      HttpServletRequest request) {

    ApiError error =
        ApiError.builder().timestamp(Instant.now()).status(HttpStatus.BAD_REQUEST.value())
            .error("BAD_REQUEST").message(ex.getMessage()).path(request.getRequestURI()).build();

    return ResponseEntity.badRequest().body(error);
  }

  @ExceptionHandler(IllegalStateException.class)
  public ResponseEntity<ApiError> handleIllegalState(IllegalStateException ex,
      HttpServletRequest request) {

    ApiError error = ApiError.builder().timestamp(Instant.now()).status(HttpStatus.CONFLICT.value())
        .error("CONFLICT").message(ex.getMessage()).path(request.getRequestURI()).build();

    return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
  }

  @ExceptionHandler(DateTimeParseException.class)
  public ResponseEntity<ApiError> handleDateParse(DateTimeParseException ex,
      HttpServletRequest request) {

    ApiError error = ApiError.builder().timestamp(Instant.now())
        .status(HttpStatus.BAD_REQUEST.value()).error("BAD_REQUEST")
        .message("Invalid date format. Expected yyyy-MM-dd").path(request.getRequestURI()).build();

    return ResponseEntity.badRequest().body(error);
  }

  @ExceptionHandler(MissingRequestHeaderException.class)
  public ResponseEntity<ApiError> handleMissingHeader(MissingRequestHeaderException ex,
      HttpServletRequest request) {

    ApiError error =
        ApiError.builder().timestamp(Instant.now()).status(HttpStatus.BAD_REQUEST.value())
            .error("BAD_REQUEST").message("Missing required header: " + ex.getHeaderName())
            .path(request.getRequestURI()).build();

    return ResponseEntity.badRequest().body(error);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest request) {

    ApiError error = ApiError.builder().timestamp(Instant.now())
        .status(HttpStatus.INTERNAL_SERVER_ERROR.value()).error("INTERNAL_SERVER_ERROR")
        .message("Unexpected error").path(request.getRequestURI()).build();

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
  }

}
