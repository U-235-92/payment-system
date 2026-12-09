package aq.project.controllers.handlers;

import aq.project.dto.ProblemDetail;
import aq.project.exceptions.EntityAlreadyExistsException;
import aq.project.exceptions.EntityNotFoundException;
import aq.project.exceptions.FallbackOperationException;
import aq.project.exceptions.NotEqualsEntityException;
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
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

@RestControllerAdvice
@RequiredArgsConstructor
public class CommonRestControllerExceptionHandler {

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

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ProblemDetail> onEntityNotFoundException(
            HttpServletRequest request,
            EntityNotFoundException e
    ) {
        HttpStatus status = HttpStatus.NOT_FOUND;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "ENTITY_NOT_FOUND";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(EntityAlreadyExistsException.class)
    public ResponseEntity<ProblemDetail> onEntityAlreadyExistsException(
            HttpServletRequest request,
            EntityAlreadyExistsException e
    ) {
        HttpStatus status = HttpStatus.CONFLICT;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "ENTITY_ALREADY_EXISTS";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(NotEqualsEntityException.class)
    public ResponseEntity<ProblemDetail> onNotEqualsEntityException(
            HttpServletRequest request,
            NotEqualsEntityException e
    ) {
        HttpStatus status = HttpStatus.FORBIDDEN;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "FORBIDDEN_MERCHANT_ID";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ProblemDetail> onIllegalStateException(
            HttpServletRequest request,
            IllegalStateException e
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "OPERATION_NOT_ALLOWED";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ProblemDetail> onNullPointerException(
            HttpServletRequest request,
            NullPointerException e
    ) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "UNEXPECTED_NULL_VALUE";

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

    @ExceptionHandler(HttpClientErrorException.class)
    public ResponseEntity<ProblemDetail> onHttpClientErrorException(
            HttpServletRequest request,
            HttpClientErrorException e
    ) {
        HttpStatus status = HttpStatus.valueOf(e.getStatusCode().value());

        controllerExceptionLogger.logException(e, status);

        String externalService = request.getRemoteHost();
        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = String.format("External service: [%s]. External service exception message: %s",
                externalService, e.getMessage());
        String path = request.getRequestURI();
        String code = "EXTERNAL_SERVICE_CALL_CLIENT_ERROR";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(HttpServerErrorException.class)
    public ResponseEntity<ProblemDetail> onHttpServerErrorException(
            HttpServletRequest request,
            HttpServerErrorException e
    ) {
        HttpStatus status = HttpStatus.valueOf(e.getStatusCode().value());

        controllerExceptionLogger.logException(e, status);

        String externalService = request.getRemoteHost();
        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = String.format("External service: [%s]. External service exception message: %s",
                externalService, e.getMessage());
        String path = request.getRequestURI();
        String code = "EXTERNAL_SERVICE_CALL_SERVER_ERROR";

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