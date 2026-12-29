package com.example.websupport;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Returns every error as a ProblemDetail, in the language the caller asked for. */
@RestControllerAdvice
public class ApiErrors extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiErrors.class);

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ex.getBody().setProperty("errors", byField(ex.getFieldErrors()));
        return super.handleMethodArgumentNotValid(ex, headers, status, request);
    }

    /** Spring throws this one instead when a method also has rules for its other parameters, such as a header. */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ex.getBody().setProperty("errors", byField(ex.getBeanResults().stream().flatMap(result -> result.getFieldErrors().stream()).toList()));
        return super.handleHandlerMethodValidationException(ex, headers, status, request);
    }

    private Map<String, String> byField(List<FieldError> found) {
        Map<String, String> errors = new TreeMap<>();
        found.forEach(error -> errors.putIfAbsent(error.getField(), translate(error.getDefaultMessage())));
        return errors;
    }

    @ExceptionHandler
    ProblemDetail serviceUnavailable(ServiceUnavailableException ex) {
        log.warn("{}: {}", ex.getMessage(), String.valueOf(ex.getCause()));
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "Please try again shortly.");
    }

    @ExceptionHandler
    ProblemDetail denied(AccessDeniedException ex) {
        return problem(HttpStatus.FORBIDDEN, "You do not have access to this.");
    }

    /** The admin app asks for the code when it sees this value, then repeats the request. */
    @ExceptionHandler
    ProblemDetail secondFactorNeeded(SecondFactorNeededException ex) {
        ProblemDetail problem = problem(HttpStatus.FORBIDDEN, "Enter a code from your authenticator app first.");
        problem.setProperty("code", "SECOND_FACTOR_NEEDED");
        return problem;
    }

    @ExceptionHandler
    ProblemDetail unexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong.");
    }

    private ProblemDetail problem(HttpStatus status, String detail) {
        return ProblemDetail.forStatusAndDetail(status, translate(detail));
    }

    private String translate(String text) {
        return getMessageSource() == null || text == null ? text : getMessageSource().getMessage(text, null, text, LocaleContextHolder.getLocale());
    }
}
