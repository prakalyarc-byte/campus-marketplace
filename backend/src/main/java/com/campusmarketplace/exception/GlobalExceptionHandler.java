package com.campusmarketplace.exception;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException exception) {
    return build(HttpStatus.NOT_FOUND, exception.getMessage(), null);
  }

  @ExceptionHandler(BadRequestException.class)
  public ResponseEntity<Map<String, Object>> handleBadRequest(BadRequestException exception) {
    return build(HttpStatus.BAD_REQUEST, exception.getMessage(), null);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, Object>> handleValidation(
      MethodArgumentNotValidException exception) {
    List<Map<String, String>> fieldErrors =
        exception.getBindingResult().getFieldErrors().stream()
            .map(
                fieldError ->
                    Map.of(
                        "field",
                        fieldError.getField(),
                        "message",
                        fieldError.getDefaultMessage() == null
                            ? "Invalid value"
                            : fieldError.getDefaultMessage()))
            .collect(Collectors.toList());
    return build(HttpStatus.BAD_REQUEST, "Validation failed", fieldErrors);
  }

  @ExceptionHandler(org.springframework.security.authentication.DisabledException.class)
  public ResponseEntity<Map<String, Object>> unverified(Exception ex) {
    return build(HttpStatus.FORBIDDEN, "Verify your email before signing in", null);
  }

  @ExceptionHandler(org.springframework.mail.MailException.class)
  public ResponseEntity<Map<String, Object>> mailUnavailable(Exception ex) {
    return build(
        HttpStatus.SERVICE_UNAVAILABLE,
        "Email delivery is temporarily unavailable. Please try again later.",
        null);
  }

  @ExceptionHandler(org.springframework.security.core.AuthenticationException.class)
  public ResponseEntity<Map<String, Object>> authentication(Exception ex) {
    return build(HttpStatus.UNAUTHORIZED, "Invalid credentials", null);
  }

  @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
  public ResponseEntity<Map<String, Object>> forbidden(Exception ex) {
    return build(HttpStatus.FORBIDDEN, "Access denied", null);
  }

  @ExceptionHandler({
    IllegalArgumentException.class,
    org.springframework.http.converter.HttpMessageNotReadableException.class,
    org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class
  })
  public ResponseEntity<Map<String, Object>> invalid(Exception ex) {
    return build(HttpStatus.BAD_REQUEST, "Invalid request value", null);
  }

  @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
  public ResponseEntity<Map<String, Object>> conflict(Exception ex) {
    return build(HttpStatus.CONFLICT, "This record already exists or is still in use", null);
  }

  @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
  public ResponseEntity<Map<String, Object>> tooLarge(Exception ex) {
    return build(HttpStatus.PAYLOAD_TOO_LARGE, "Image must be smaller than 5 MB", null);
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<Map<String, Object>> handleGeneric(Exception exception) {
    return build(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", null);
  }

  private ResponseEntity<Map<String, Object>> build(
      HttpStatus status, String message, Object details) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("status", status.value());
    body.put("error", status.getReasonPhrase());
    body.put("message", message);
    if (details != null) {
      body.put("details", details);
    }
    return ResponseEntity.status(status).body(body);
  }
}
