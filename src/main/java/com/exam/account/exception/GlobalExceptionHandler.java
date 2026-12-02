package com.exam.account.exception;

import com.exam.account.dto.ErrorResponseDto;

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