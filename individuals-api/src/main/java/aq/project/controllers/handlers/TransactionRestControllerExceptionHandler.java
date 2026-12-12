package aq.project.controllers.handlers;

import aq.project.controllers.TransactionRestController;
import aq.project.dto.ProblemDetail;
import aq.project.exceptions.FallbackOperationException;
import aq.project.exceptions.UnexpectedArgumentException;
import aq.project.logging.ControllerExceptionLogger;
import aq.project.utils.rest_controller_error_handle.ErrorResponseEntityFactory;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.io.IOException;

import static aq.project.constants.CustomHttpHeaders.X_TRACE_ID_HEADER;
import static aq.project.telemetry.TracePropagator.genTraceId;

@RequiredArgsConstructor
@RestControllerAdvice(basePackageClasses = TransactionRestController.class)
public class TransactionRestControllerExceptionHandler {

    private final ControllerExceptionLogger controllerExceptionLogger;

//    Project specific exceptions
    @ExceptionHandler(value = FallbackOperationException.class)
    public Mono<ResponseEntity<ProblemDetail>> onFallbackOperationException(
            ServerWebExchange exchange,
            FallbackOperationException exc
    ) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        controllerExceptionLogger.logException(exc, status);

        String exceptionClass =  exc.getClass().getSimpleName();
        String exceptionMessage = exc.getMessage();
        String path = getPath(exchange);
        String code = "SERVICE_CALL_LIMIT_EXCEEDED";

        return getProblemDetailResponse(
                status.value(), exceptionClass, exceptionMessage, code, path, status);
    }

//    Non-project specific exceptions
    @ExceptionHandler(value = ConstraintViolationException.class)
    public Mono<ResponseEntity<ProblemDetail>> onConstraintViolationException(
            ServerWebExchange exchange,
            ConstraintViolationException exc
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(exc, status);

        String exceptionClass =  exc.getClass().getSimpleName();
        String exceptionMessage = exc.getMessage();
        String path = getPath(exchange);
        String code = "VALIDATION_FAILED";

        return getProblemDetailResponse(
                status.value(), exceptionClass, exceptionMessage, code, path, status);
    }

    @ExceptionHandler(value = IOException.class)
    public Mono<ResponseEntity<ProblemDetail>> onIOException(
            ServerWebExchange exchange,
            IOException exc
    ) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

        controllerExceptionLogger.logException(exc, status);

        String exceptionClass =  exc.getClass().getSimpleName();
        String exceptionMessage = exc.getMessage();
        String path = getPath(exchange);
        String code = "IO_ERROR";

        return getProblemDetailResponse(
                status.value(), exceptionClass, exceptionMessage, code, path, status);
    }

    @ExceptionHandler(value = HttpClientErrorException.class)
    public Mono<ResponseEntity<ProblemDetail>> onHttpClientErrorException(
            ServerWebExchange exchange,
            HttpClientErrorException exc
    ) {
        HttpStatus status = HttpStatus.valueOf(exc.getStatusCode().value());

        controllerExceptionLogger.logException(exc, status);

        String exceptionClass =  exc.getClass().getSimpleName();
        String exceptionMessage = exc.getMessage();
        String path = getPath(exchange);
        String code = "EXTERNAL_SERVICE_CALL_CLIENT_ERROR";

        return getProblemDetailResponse(
                status.value(), exceptionClass, exceptionMessage, code, path, status);
    }

    @ExceptionHandler(value = HttpServerErrorException.class)
    public Mono<ResponseEntity<ProblemDetail>> onHttpServerErrorException(
            ServerWebExchange exchange,
            HttpServerErrorException exc
    ) {
        HttpStatus status = HttpStatus.valueOf(exc.getStatusCode().value());

        controllerExceptionLogger.logException(exc, status);

        String exceptionClass =  exc.getClass().getSimpleName();
        String exceptionMessage = exc.getMessage();
        String path = getPath(exchange);
        String code = "EXTERNAL_SERVICE_CALL_SERVER_ERROR";

        return getProblemDetailResponse(
                status.value(), exceptionClass, exceptionMessage, code, path, status);
    }

    @ExceptionHandler(value = UnexpectedArgumentException.class)
    public Mono<ResponseEntity<ProblemDetail>> onUnexpectedArgumentException(
            ServerWebExchange exchange,
            UnexpectedArgumentException exc
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        controllerExceptionLogger.logException(exc, status);

        String exceptionClass =  exc.getClass().getSimpleName();
        String exceptionMessage = exc.getMessage();
        String path = getPath(exchange);
        String code = "UNEXPECTED_ARGUMENT";

        return getProblemDetailResponse(
                status.value(), exceptionClass, exceptionMessage, code, path, status);
    }

    private String getPath(
            ServerWebExchange exchange
    ) {
        return exchange.getRequest().getURI().getPath();
    }

    private Mono<ResponseEntity<ProblemDetail>> getProblemDetailResponse(
            int status,
            String title,
            String detail,
            String code,
            String instance,
            HttpStatus httpStatus
    ) {
        return Mono.deferContextual(context -> {
            String traceId = context.getOrDefault(X_TRACE_ID_HEADER, genTraceId());

            ProblemDetail problemDetail = ProblemDetail.builder()
                    .title(title)
                    .status(status)
                    .detail(detail)
                    .instance(instance)
                    .code(code)
                    .traceId(traceId)
                    .build();

            return Mono.just(ErrorResponseEntityFactory.getErrorResponseEntity(problemDetail, httpStatus));
        });
    }
}