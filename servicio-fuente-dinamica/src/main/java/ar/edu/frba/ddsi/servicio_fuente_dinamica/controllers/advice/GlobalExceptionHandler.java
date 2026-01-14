package ar.edu.frba.ddsi.servicio_fuente_dinamica.controllers.advice;

import ar.edu.frba.ddsi.servicio_fuente_dinamica.exceptions.multimedia.MultimediaNotFoundException;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.exceptions.multimedia.MultimediaOperationException;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.exceptions.multimedia.NotFoundException;
import ar.edu.frba.ddsi.servicio_fuente_dinamica.exceptions.multimedia.ValidacionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(MultimediaNotFoundException.class)
  public ResponseEntity<Map<String, Object>> handleMultimediaNotFound(MultimediaNotFoundException ex) {
    Map<String, Object> body = new HashMap<>();
    body.put("error", "No encontrado");
    body.put("mensaje", ex.getMessage());
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
  }

  @ExceptionHandler(MultimediaOperationException.class)
  public ResponseEntity<Map<String, Object>> handleMultimediaOperation(MultimediaOperationException ex) {
    Map<String, Object> body = new HashMap<>();
    body.put("error", "Error en la operacion");
    body.put("mensaje", ex.getMessage());
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
  }

  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<Map<String, Object>> handleNotFoundException(NotFoundException ex) {
    return buildResponse(HttpStatus.NOT_FOUND, "Recurso no encontrado", ex.getMessage());
  }

  @ExceptionHandler(ValidacionException.class)
  public ResponseEntity<Map<String, Object>> handleValidacionException(ValidacionException ex) {
    return buildResponse(HttpStatus.UNPROCESSABLE_ENTITY, "Error de validacion", ex.getMessage());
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
