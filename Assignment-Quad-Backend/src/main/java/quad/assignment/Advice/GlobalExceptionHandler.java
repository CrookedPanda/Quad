package quad.assignment.Advice;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> triviaTooManyRequestsException(Exception ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(Map.of(
                        "error", ex.getMessage(),
                        "tijd", String.valueOf(System.currentTimeMillis()),
                        "code", String.valueOf(HttpStatus.TOO_MANY_REQUESTS.value())
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> internalServerException(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                        "error", "Er is iets verkeerd gegaan.",
                        "tijd", String.valueOf(System.currentTimeMillis()),
                        "code", String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value())
                ));
    }
}