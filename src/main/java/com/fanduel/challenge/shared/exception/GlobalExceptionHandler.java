package com.fanduel.challenge.shared.exception;

import com.fanduel.challenge.depthchart.exception.InvalidDepthException;
import com.fanduel.challenge.position.exception.PositionNotFoundException;
import com.fanduel.challenge.sport.exception.SportNotFoundException;
import com.fanduel.challenge.team.exception.TeamNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(TeamNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTeamNotFound(final TeamNotFoundException ex, final HttpServletRequest request) {
        log.warn("Team not found: teamCode={}, path={}", ex.getTeamCode(), request.getRequestURI());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("TEAM_NOT_FOUND", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(SportNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleSportNotFound(final SportNotFoundException ex, final HttpServletRequest request) {
        log.warn("Sport not found: sportCode={}, path={}", ex.getSportCode(), request.getRequestURI());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("SPORT_NOT_FOUND", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResource(final DuplicateResourceException ex, final HttpServletRequest request) {
        log.warn("Duplicate resource: type={}, code={}, path={}", ex.getResourceType(), ex.getCode(), request.getRequestURI());

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("DUPLICATE_RESOURCE", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(PositionNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePositionNotFound(
            final PositionNotFoundException ex,
            final HttpServletRequest request) {
        log.warn("Position not found: positionCode={}, sportCode={}, path={}",
                ex.getPositionCode(), ex.getSportCode(), request.getRequestURI());

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("POSITION_NOT_FOUND", ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            final MethodArgumentNotValidException ex,
            final HttpServletRequest request) {

        final String errorMessages = ex.getBindingResult().getFieldErrors().stream()
                .map((final FieldError error) -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        log.warn("Validation failed: errors={}, path={}", errorMessages, request.getRequestURI());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("VALIDATION_ERROR", errorMessages, request.getRequestURI()));
    }

    @ExceptionHandler({IllegalArgumentException.class, InvalidDepthException.class})
    public ResponseEntity<ErrorResponse> handleBadRequest(
            final RuntimeException ex,
            final HttpServletRequest request) {
        log.warn("Bad request: message={}, path={}", ex.getMessage(), request.getRequestURI());

        final String code = ex instanceof InvalidDepthException ? "INVALID_DEPTH" : "VALIDATION_ERROR";
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(code, ex.getMessage(), request.getRequestURI()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(final Exception ex, final HttpServletRequest request) {
        log.error("Unexpected error occurred: path={}", request.getRequestURI(), ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(
                        "INTERNAL_ERROR",
                        "An unexpected error occurred. Please try again later.",
                        request.getRequestURI()));
    }
}
