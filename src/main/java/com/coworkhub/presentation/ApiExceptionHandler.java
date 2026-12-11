package com.coworkhub.presentation;

import com.coworkhub.business.BusinessException;
import com.coworkhub.business.BookingRules;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import java.time.Instant;

@RestControllerAdvice
public class ApiExceptionHandler {
    public record ErrorBody(String error, String codigo, Instant timestamp) {}
    private ResponseEntity<ErrorBody> error(int status, String code, String message) {
        return ResponseEntity.status(status).body(new ErrorBody(message,code,Instant.now()));
    }
    @ExceptionHandler(org.springframework.security.authentication.BadCredentialsException.class)
    public ResponseEntity<ErrorBody> credentials(Exception e) { return error(401,"UNAUTHORIZED","Credenciales inválidas"); }
    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    public ResponseEntity<ErrorBody> denied(Exception e) { return error(403,"RN-13","No tiene permiso"); }
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorBody> business(BusinessException e) {
        int status = switch (e.getKind()) {
            case NOT_FOUND -> 404; case CONFLICT -> 409; case FORBIDDEN -> 403; case INVALID -> 400;
        };
        return error(status,e.getCode(),e.getMessage());
    }
    @ExceptionHandler(BookingRules.RuleViolation.class)
    public ResponseEntity<ErrorBody> rules(BookingRules.RuleViolation e) {
        return error(409,e.getCode(),e.getMessage());
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorBody> integrity(DataIntegrityViolationException e) {
        return error(409,"RN-11","Datos duplicados o relacionados con otro recurso");
    }
    @ExceptionHandler({MethodArgumentNotValidException.class, MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class, MissingServletRequestParameterException.class})
    public ResponseEntity<ErrorBody> invalid(Exception e) {
        return error(400,"VALIDATION","Datos faltantes o con formato inválido");
    }
}

