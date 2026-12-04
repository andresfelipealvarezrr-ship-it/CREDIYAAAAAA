package co.com.bancolombia.api;

import co.com.bancolombia.model.user.exception.EmailAlreadyRegisteredException;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebInputException;

@RestControllerAdvice
public class ApiExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);
    @ExceptionHandler(EmailAlreadyRegisteredException.class)
    ResponseEntity<Map<String, String>> duplicate(EmailAlreadyRegisteredException ex) {
        log.warn("Registro rechazado: correo ya registrado");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
    }
    @ExceptionHandler(WebExchangeBindException.class)
    ResponseEntity<Map<String, String>> invalid(WebExchangeBindException ex) {
        log.warn("Registro rechazado: datos de entrada inválidos");
        String message = ex.getFieldErrors().stream().map(e -> e.getField() + ": " + e.getDefaultMessage())
                .distinct().collect(Collectors.joining("; "));
        return ResponseEntity.badRequest().body(Map.of("error", message));
    }
    @ExceptionHandler(ServerWebInputException.class)
    ResponseEntity<Map<String, String>> malformed(ServerWebInputException ex) {
        log.warn("Solicitud rechazada: formato de entrada incorrecto");
        return ResponseEntity.badRequest().body(Map.of("error", "Los datos enviados no tienen el formato esperado"));
    }
    @ExceptionHandler(Exception.class)
    ResponseEntity<Map<String, String>> unexpected(Exception ex) {
        log.error("Error inesperado al procesar la solicitud", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "No fue posible procesar la solicitud"));
    }
}
