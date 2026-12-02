package com.exam.account.exception;

import java.util.Locale;

import com.exam.account.dto.ErrorResponseDto;

import org.hibernate.exception.ConstraintViolationException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(CustomerNotFoundException.class)
  public ResponseEntity<ErrorResponseDto> handleCustomerNotFound(
      CustomerNotFoundException exception) {

    return buildErrorResponse(
        HttpStatus.UNAUTHORIZED,
        exception.getMessage());
  }

  @ExceptionHandler(DuplicateCustomerException.class)
  public ResponseEntity<ErrorResponseDto> handleDuplicateCustomer(
      DuplicateCustomerException exception) {

    return buildErrorResponse(
        HttpStatus.BAD_REQUEST,
        exception.getMessage());
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ErrorResponseDto> handleDataIntegrityViolation(
      DataIntegrityViolationException exception) {

    Throwable cause = exception;

    while (cause != null) {

      if (cause instanceof ConstraintViolationException) {

        ConstraintViolationException violation = (ConstraintViolationException) cause;

        String constraintName = violation.getConstraintName();

        if (constraintName != null) {

          String normalizedName = constraintName.toUpperCase(Locale.ROOT);

          if (normalizedName.contains("UK_CUSTOMERS_MOBILE")) {
            return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Mobile number already exists");
          }

          if (normalizedName.contains("UK_CUSTOMERS_EMAIL")) {
            return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Email already exists");
          }
        }
      }

      cause = cause.getCause();
    }

    return buildErrorResponse(
        HttpStatus.INTERNAL_SERVER_ERROR,
        "Unable to process customer account");
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ErrorResponseDto> handleValidationException(
      MethodArgumentNotValidException exception) {

    String message = exception.getBindingResult()
        .getFieldErrors()
        .stream()
        .map(error -> error.getDefaultMessage())
        .findFirst()
        .orElse("Invalid request");

    return buildErrorResponse(
        HttpStatus.BAD_REQUEST,
        message);
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ErrorResponseDto> handleInvalidRequestBody(
      HttpMessageNotReadableException exception) {

    return buildErrorResponse(
        HttpStatus.BAD_REQUEST,
        "Invalid request body");
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ErrorResponseDto> handleTypeMismatch(
      MethodArgumentTypeMismatchException exception) {

    return buildErrorResponse(
        HttpStatus.BAD_REQUEST,
        "Invalid " + exception.getName());
  }

  private ResponseEntity<ErrorResponseDto> buildErrorResponse(
      HttpStatus status,
      String message) {

    ErrorResponseDto response = ErrorResponseDto.builder()
        .transactionStatusCode(status.value())
        .transactionStatusDescription(message)
        .build();

    return ResponseEntity.status(status).body(response);
  }
}