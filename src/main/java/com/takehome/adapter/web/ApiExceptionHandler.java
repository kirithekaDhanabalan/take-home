package com.takehome.adapter.web;

import com.takehome.application.CurrencyChangeNotAllowedException;
import com.takehome.application.InvalidSummaryRangeException;
import com.takehome.application.ShiftNotFoundException;
import com.takehome.application.ShiftGrossLimitExceededException;
import com.takehome.application.WorkerProfileNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(WorkerProfileNotFoundException.class)
    ResponseEntity<ProblemDetail> profileRequired(WorkerProfileNotFoundException exception) {
        return problem(HttpStatus.CONFLICT, "profile_setup_required", exception.getMessage());
    }

    @ExceptionHandler(ShiftNotFoundException.class)
    ResponseEntity<ProblemDetail> shiftNotFound(ShiftNotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, "shift_not_found", exception.getMessage());
    }

    @ExceptionHandler(ShiftGrossLimitExceededException.class)
    ResponseEntity<ProblemDetail> shiftGrossLimit(ShiftGrossLimitExceededException exception) {
        return problem(HttpStatus.BAD_REQUEST, "shift_gross_limit_exceeded", exception.getMessage());
    }

    @ExceptionHandler(CurrencyChangeNotAllowedException.class)
    ResponseEntity<ProblemDetail> currencyConflict(CurrencyChangeNotAllowedException exception) {
        return problem(HttpStatus.CONFLICT, "currency_locked", exception.getMessage());
    }

    @ExceptionHandler({InvalidSummaryRangeException.class, IllegalArgumentException.class})
    ResponseEntity<ProblemDetail> invalidRequest(RuntimeException exception) {
        return problem(HttpStatus.BAD_REQUEST, "invalid_request", exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ProblemDetail> validation(MethodArgumentNotValidException exception) {
        String detail = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst().orElse("Request validation failed");
        return problem(HttpStatus.BAD_REQUEST, "validation_failed", detail);
    }

    private static ResponseEntity<ProblemDetail> problem(HttpStatus status, String code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(code);
        problem.setProperty("code", code);
        return ResponseEntity.status(status).body(problem);
    }
}
