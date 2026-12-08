package aq.project.controllers.handlers;

import aq.project.dto.ProblemDetail;
import aq.project.exceptions.*;
import aq.project.utils.logging.ControllerExceptionLogger;
import aq.project.utils.rest_controller_error_handle.ErrorResponseEntityFactory;
import aq.project.utils.telemetry.TraceContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@RequiredArgsConstructor
public class WebhookRestControllerExceptionHandler {

    private final TraceContext traceContext;

    private final ControllerExceptionLogger controllerExceptionLogger;

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> onConstraintViolationException(
            HttpServletRequest request,
            ConstraintViolationException e
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "VALIDATION_FAILED";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(UnknownOperationTypeException.class)
    public ResponseEntity<ProblemDetail> onUnknownOperationTypeException(
            HttpServletRequest request,
            UnknownOperationTypeException e
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "UNKNOWN_OPERATION_TYPE";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(UnknownOperationStatusException.class)
    public ResponseEntity<ProblemDetail> onUnknownOperationStatusException(
            HttpServletRequest request,
            UnknownOperationStatusException e
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "UNKNOWN_OPERATION_STATUS";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(UnknownBodyRequestException.class)
    public ResponseEntity<ProblemDetail> onUnknownBodyRequestException(
            HttpServletRequest request,
            UnknownBodyRequestException e
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "UNKNOWN_REQUEST_BODY";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(DuplicateOperationRequestException.class)
    public ResponseEntity<ProblemDetail> onDuplicateOperationRequestException(
            HttpServletRequest request,
            DuplicateOperationRequestException e
    ) {
        HttpStatus status = HttpStatus.CONFLICT;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "NOT_IDEMPOTENT_REQUEST";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(FallbackOperationException.class)
    public ResponseEntity<ProblemDetail> onFallbackOperationException(
            HttpServletRequest request,
            FallbackOperationException e
    ) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "SERVICE_CALL_LIMIT_EXCEEDED";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    private ProblemDetail getProblemDetail(
            int status,
            String title,
            String detail,
            String code,
            String instance
    ) {
        String traceId = traceContext.getTraceId();

        return ProblemDetail.builder()
                .title(title)
                .status(status)
                .detail(detail)
                .instance(instance)
                .code(code)
                .traceId(traceId)
                .build();
    }
}