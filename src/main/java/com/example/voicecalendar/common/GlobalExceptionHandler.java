package com.example.voicecalendar.common;

import com.example.voicecalendar.agent.CalendarIntentException;
import com.example.voicecalendar.calendar.CalendarEventNotFoundException;
import com.example.voicecalendar.speech.SpeechRecognitionNotConfiguredException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CalendarIntentException.class)
    public ResponseEntity<ApiErrorResponse> handleIntent(CalendarIntentException ex) {
        return ResponseEntity.badRequest()
                .body(ApiErrorResponse.of(400, "Bad Request", ex.getMessage()));
    }

    @ExceptionHandler(SpeechRecognitionNotConfiguredException.class)
    public ResponseEntity<ApiErrorResponse> handleSpeechNotConfigured(SpeechRecognitionNotConfiguredException ex) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
                .body(ApiErrorResponse.of(501, "Not Implemented", ex.getMessage()));
    }

    @ExceptionHandler(CalendarEventNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleEventNotFound(CalendarEventNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiErrorResponse.of(404, "Not Found", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .orElse("请求参数不合法");
        return ResponseEntity.badRequest()
                .body(ApiErrorResponse.of(400, "Bad Request", message));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        return ResponseEntity.badRequest()
                .body(ApiErrorResponse.of(400, "Bad Request", ex.getMessage()));
    }
}
