package aq.project.controllers.handlers;

import aq.project.dto.ErrorDto;
import aq.project.exceptions.FallbackOperationException;
import aq.project.exceptions.UnknownOperationStatusException;
import aq.project.exceptions.UnknownOperationTypeException;
import aq.project.utils.logging.ControllerExceptionLogger;
import aq.project.utils.rest_controller_error_handle.ErrorResponseEntityFactory;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class WebhookRestControllerExceptionHandler {

    private final ControllerExceptionLogger controllerExceptionLogger;

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorDto> onConstraintViolationException(ConstraintViolationException e) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        return ErrorResponseEntityFactory.getErrorResponseEntity(getErrorDto(e), status);
    }

    @ExceptionHandler(UnknownOperationTypeException.class)
    public ResponseEntity<ErrorDto> onUnknownOperationTypeException(UnknownOperationTypeException e) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        return ErrorResponseEntityFactory.getErrorResponseEntity(getErrorDto(e), status);
    }

    @ExceptionHandler(UnknownOperationStatusException.class)
    public ResponseEntity<ErrorDto> onUnknownOperationStatusException(UnknownOperationStatusException e) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        return ErrorResponseEntityFactory.getErrorResponseEntity(getErrorDto(e), status);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorDto> onIllegalStateException(IllegalStateException e) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        return ErrorResponseEntityFactory.getErrorResponseEntity(getErrorDto(e), status);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorDto> onIllegalArgumentException(IllegalArgumentException e) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        return ErrorResponseEntityFactory.getErrorResponseEntity(getErrorDto(e), status);
    }

    @ExceptionHandler(FallbackOperationException.class)
    public ResponseEntity<ErrorDto> onFallbackOperationException(FallbackOperationException e) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        controllerExceptionLogger.logException(e, status);

        return ErrorResponseEntityFactory.getErrorResponseEntity(getErrorDto(e), status);
    }

    private ErrorDto getErrorDto(Exception e) {
        return ErrorDto.builder()
                .message(e.getMessage())
                .build();
    }
}