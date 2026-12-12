package aq.project.controllers.handlers;

import aq.project.dto.ProblemDetail;
import aq.project.exceptions.EntityAlreadyExistException;
import aq.project.exceptions.EntityNotFoundException;
import aq.project.exceptions.FallbackOperationException;
import aq.project.exceptions.ProcessOperationException;
import aq.project.utils.logging.ControllerExceptionLogger;
import aq.project.utils.rest_controller_error_handle.ErrorResponseEntityFactory;
import aq.project.utils.telemetry.TraceContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@RequiredArgsConstructor
public class PersonRestControllerExceptionHandler {

    private final TraceContext traceContext;

    private final ControllerExceptionLogger controllerExceptionLogger;

//    Project specific exceptions
    @ExceptionHandler(EntityAlreadyExistException.class)
    public ResponseEntity<ProblemDetail> onEntityAlreadyExistException(
            HttpServletRequest request,
            EntityAlreadyExistException e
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

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ProblemDetail> onEntityNotFoundException(
            HttpServletRequest request,
            EntityNotFoundException e
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "ENTITY_NOT_FOUND";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(ProcessOperationException.class)
    public ResponseEntity<ProblemDetail> onProcessOperationException(
            HttpServletRequest request,
            ProcessOperationException e
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "ILLEGAL_OPERATION_STATE";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

//    Non project specific exceptions
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> onMethodArgumentNotValidException(
            HttpServletRequest request,
            MethodArgumentNotValidException e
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

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> onHttpMessageNotReadableException(
            HttpServletRequest request,
            HttpMessageNotReadableException e
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "MALFORMED_REQUEST_BODY";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> onIllegalArgumentException(
            HttpServletRequest request,
            IllegalArgumentException e
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "ILLEGAL_ARGUMENT";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ProblemDetail> onRuntimeException(
            HttpServletRequest request,
            RuntimeException e
    ) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "UNEXPECTED_ERROR";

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
