package ru.nsi.msaccountreservation.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.nsi.msaccountreservation.model.ErrorDto;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ClientAlreadyExistsException.class)
    public ResponseEntity<ErrorDto> handleAlreadyExists(ClientAlreadyExistsException ex) {
        log.warn("Конфликт: {}", ex.getMessage());
        return buildError(HttpStatus.CONFLICT, "CLIENT_ALREADY_EXISTS", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDto> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining("; "));

        log.warn("Ошибка валидации: {}", message);

        return buildError(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", message);
    }

    @ExceptionHandler(ClientNotFoundException.class)
    public ResponseEntity<ErrorDto> handleNotFound(ClientNotFoundException ex) {
        log.warn("Клиент не найден: {}", ex.getMessage());
        return buildError(HttpStatus.NOT_FOUND, "CLIENT_NOT_FOUND", ex.getMessage());
    }

    private ResponseEntity<ErrorDto> buildError(HttpStatus status, String code, String description) {
        ErrorDto dto = new ErrorDto();
        dto.setErrorCode(code);
        dto.setErrorDescription(description);
        dto.setStatusCode(status.value());
        return ResponseEntity.status(status).body(dto);
    }

}
