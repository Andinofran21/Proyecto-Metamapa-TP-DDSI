package ar.edu.frba.ddsi.servicio_agregador.controllers.advice;

import ar.edu.frba.ddsi.servicio_agregador.exceptions.DuplicateException;
import ar.edu.frba.ddsi.servicio_agregador.exceptions.NotFoundException;
import ar.edu.frba.ddsi.servicio_agregador.exceptions.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<Map<String, Object>> handleNotFoundException(NotFoundException ex) {
    return buildResponse(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage());
  }

  @ExceptionHandler(DuplicateException.class)
  public ResponseEntity<Map<String, Object>> handleDuplicateException(DuplicateException ex) {
    return buildResponse(HttpStatus.CONFLICT, "Conflicto de datos", ex.getMessage());
  }

  @ExceptionHandler(ValidationException.class)
  public ResponseEntity<Map<String, Object>> handleValidationException(ValidationException ex) {
    return buildResponse(HttpStatus.BAD_REQUEST, "Error de validación", ex.getMessage());
  }

  // Método auxiliar para armar el JSON de respuesta limpio
  private ResponseEntity<Map<String, Object>> buildResponse(HttpStatus status, String error, String mensaje) {
    Map<String, Object> body = new HashMap<>();
    body.put("timestamp", LocalDateTime.now());
    body.put("status", status.value());
    body.put("error", error);
    body.put("mensaje", mensaje);
    return ResponseEntity.status(status).body(body);
  }
}
