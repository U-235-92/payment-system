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

    @ExceptionHandler(WalletBlockedException.class)
    public ResponseEntity<ProblemDetail> onWalletBlockedException(
            HttpServletRequest request,
            WalletBlockedException e
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "WALLET_IS_BLOCKED";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(InsufficientAmountException.class)
    public ResponseEntity<ProblemDetail> onInsufficientAmountException(
            HttpServletRequest request,
            InsufficientAmountException e
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "INSUFFICIENT_AMOUNT";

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

    @ExceptionHandler(ReservationAmountExceededException.class)
    public ResponseEntity<ProblemDetail> onReservationAmountExceededException(
            HttpServletRequest request,
            ReservationAmountExceededException e
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "RESERVED_AMOUNT_EXCEEDED";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(ReservationExpiredException.class)
    public ResponseEntity<ProblemDetail> onReservationExpiredException(
            HttpServletRequest request,
            ReservationExpiredException e
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "RESERVATION_EXPIRED";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(ReservationStatusInvalidException.class)
    public ResponseEntity<ProblemDetail> onReservationStatusInvalidException(
            HttpServletRequest request,
            ReservationStatusInvalidException e
    ) {
        HttpStatus status = HttpStatus.CONFLICT;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "RESERVATION_STATUS_CONFLICT";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(InvalidCurrencyCodeException.class)
    public ResponseEntity<ProblemDetail> onInvalidCurrencyCodeException(
            HttpServletRequest request,
            InvalidCurrencyCodeException e
    ) {
        HttpStatus status = HttpStatus.CONFLICT;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "INVALID_CURRENCY_CODE";

        ProblemDetail problemDetail = getProblemDetail(
                status.value(), exceptionClass, exceptionMessage, code, path);

        return ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, status);
    }

    @ExceptionHandler(WalletBalanceExceededException.class)
    public ResponseEntity<ProblemDetail> onExceededAmountException(
            HttpServletRequest request,
            WalletBalanceExceededException e
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(e, status);

        String exceptionClass =  e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();
        String path = request.getRequestURI();
        String code = "WALLET_BALANCE_EXCEEDED";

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