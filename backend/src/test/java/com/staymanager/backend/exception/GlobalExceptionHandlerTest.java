package com.staymanager.backend.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.staymanager.backend.dto.ErrorResponse;
import java.sql.SQLException;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.server.ResponseStatusException;

class GlobalExceptionHandlerTest {

  private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

  @Test
  void handleEmailAlreadyRegisteredReturnsConflict() {
    EmailAlreadyRegisteredException exception =
        new EmailAlreadyRegisteredException("Email already registered");

    ResponseEntity<ErrorResponse> result = handler.handleEmailAlreadyRegistered(exception);

    assertErrorResponse(HttpStatus.CONFLICT, "Email already registered", result);
  }

  @Test
  void handleIllegalArgumentExceptionReturnsBadRequest() {
    IllegalArgumentException exception = new IllegalArgumentException("Invalid argument");

    ResponseEntity<ErrorResponse> result = handler.handleIllegalArgumentException(exception);

    assertErrorResponse(HttpStatus.BAD_REQUEST, "Invalid argument", result);
  }

  @Test
  void handleMethodArgumentNotValidExceptionReturnsFirstFieldError() {
    MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);

    BeanPropertyBindingResult bindingResult =
        new BeanPropertyBindingResult(new Object(), "request");

    bindingResult.addError(new FieldError("request", "email", "must be a valid email"));
    bindingResult.addError(new FieldError("request", "name", "must not be blank"));

    when(exception.getBindingResult()).thenReturn(bindingResult);

    ResponseEntity<ErrorResponse> result = handler.handleMethodArgumentNotValidException(exception);

    assertErrorResponse(HttpStatus.BAD_REQUEST, "email: must be a valid email", result);
  }

  @Test
  void handleMethodArgumentNotValidExceptionReturnsDefaultMessage() {
    MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);

    BeanPropertyBindingResult bindingResult =
        new BeanPropertyBindingResult(new Object(), "request");

    when(exception.getBindingResult()).thenReturn(bindingResult);

    ResponseEntity<ErrorResponse> result = handler.handleMethodArgumentNotValidException(exception);

    assertErrorResponse(HttpStatus.BAD_REQUEST, "Validation failed", result);
  }

  @Test
  void handleInvalidCredentialsExceptionReturnsUnauthorized() {
    InvalidCredentialsException exception = new InvalidCredentialsException("Invalid credentials");

    ResponseEntity<ErrorResponse> result = handler.handleInvalidCredentialsException(exception);

    assertErrorResponse(HttpStatus.UNAUTHORIZED, "Invalid credentials", result);
  }

  @Test
  void handleResponseStatusExceptionReturnsStatusAndReason() {
    ResponseStatusException exception =
        new ResponseStatusException(HttpStatus.NOT_FOUND, "Accommodation not found");

    ResponseEntity<ErrorResponse> result = handler.handleResponseStatusException(exception);

    assertErrorResponse(HttpStatus.NOT_FOUND, "Accommodation not found", result);
  }

  @Test
  void handleResponseStatusExceptionReturnsDefaultMessageWhenReasonIsNull() {
    ResponseStatusException exception = new ResponseStatusException(HttpStatus.BAD_REQUEST);

    ResponseEntity<ErrorResponse> result = handler.handleResponseStatusException(exception);

    assertErrorResponse(HttpStatus.BAD_REQUEST, "Request failed", result);
  }

  @Test
  void handleDataIntegrityViolationReturnsConflictForOverlappingBooking() {
    SQLException sqlException =
        new SQLException("Violation of constraint bookings_no_overlap", "23P01");

    DataIntegrityViolationException exception =
        new DataIntegrityViolationException("Database error", new RuntimeException(sqlException));

    ResponseEntity<ErrorResponse> result = handler.handleDataIntegrityViolation(exception);

    assertErrorResponse(
        HttpStatus.CONFLICT, "A szállás a kiválasztott időszakban már foglalt.", result);
  }

  @ParameterizedTest
  @MethodSource("unrelatedCauses")
  void handleDataIntegrityViolationRethrowsUnrelatedExceptions(Throwable cause) {
    DataIntegrityViolationException exception =
        new DataIntegrityViolationException("Database error", cause);

    DataIntegrityViolationException result =
        assertThrows(
            DataIntegrityViolationException.class,
            () -> handler.handleDataIntegrityViolation(exception));

    assertSame(exception, result);
  }

  private static Stream<Throwable> unrelatedCauses() {
    return Stream.of(
        new RuntimeException("Unexpected error"),
        new SQLException("Violation of constraint bookings_no_overlap", "23505"),
        new SQLException(null, "23P01"),
        new SQLException("Violation of another constraint", "23P01"));
  }

  private void assertErrorResponse(
      HttpStatus expectedStatus, String expectedMessage, ResponseEntity<ErrorResponse> response) {
    assertEquals(expectedStatus, response.getStatusCode());
    assertNotNull(response.getBody());
    assertEquals(expectedMessage, response.getBody().message());
  }
}
