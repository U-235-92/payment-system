package aq.project.util;

import aq.project.dto.ProblemDetail;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

import java.util.function.Consumer;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ResponseEntityHandler {

    public static <T> T handleResponseWithBody(
            ResponseEntity<T> responseEntity,
            Consumer<T> onSuccessResponse
    ) {
        if(responseEntity == null)
            throw new NullPointerException("ResponseEntity is null");

        if(!responseEntity.hasBody())
            throw new NullPointerException("ResponseEntity body is null");

        if(onSuccessResponse != null) {
            if(is2xxSuccessful(responseEntity)) {
                onSuccessResponse.accept(responseEntity.getBody());
            }
        }

        if(is4xxClientError(responseEntity)) {
            ProblemDetail problemDetail = getProblemDetail(responseEntity);

            throw getHttpClientErrorException(problemDetail);
        }

        if(is5xxServerError(responseEntity)) {
            ProblemDetail problemDetail = getProblemDetail(responseEntity);

            throw getHttpServerErrorException(problemDetail);
        }

        return responseEntity.getBody();
    }

    public static <Void> void handleResponseWithNoBody(
            ResponseEntity<Void> responseEntity,
            Consumer<Void> onSuccessResponse
    ) {
        if(responseEntity == null)
            throw new NullPointerException("ResponseEntity is null");

        if(onSuccessResponse != null) {
            if(is2xxSuccessful(responseEntity)) {
                onSuccessResponse.accept(responseEntity.getBody());
            }
        }

        if(is4xxClientError(responseEntity)) {
            ProblemDetail problemDetail = getProblemDetail(responseEntity);

            throw getHttpClientErrorException(problemDetail);
        }

        if(is5xxServerError(responseEntity)) {
            ProblemDetail problemDetail = getProblemDetail(responseEntity);

            throw getHttpServerErrorException(problemDetail);
        }
    }

    private static boolean is2xxSuccessful(
            ResponseEntity<?> responseEntity
    ) {
        return responseEntity.getStatusCode().is2xxSuccessful();
    }

    private static boolean is4xxClientError(
            ResponseEntity<?> responseEntity
    ) {
        return responseEntity.getStatusCode().is4xxClientError();
    }

    private static boolean is5xxServerError(
            ResponseEntity<?> responseEntity
    ) {
        return responseEntity.getStatusCode().is5xxServerError();
    }

    private static ProblemDetail getProblemDetail(
            ResponseEntity<?> responseEntity
    ) {
        if(responseEntity == null)
            throw new NullPointerException("ResponseEntity is null");

        if(!responseEntity.hasBody())
            throw new NullPointerException("ResponseEntity body is null");

        if(responseEntity.getBody() instanceof ProblemDetail)
            return (ProblemDetail) responseEntity.getBody();

        throw new ClassCastException();
    }

    private static HttpClientErrorException getHttpClientErrorException(
            ProblemDetail problemDetail
    ) {
        return new HttpClientErrorException(getHttpStatusCode(problemDetail), getProblemMessage(problemDetail));
    }

    private static HttpServerErrorException getHttpServerErrorException(
            ProblemDetail problemDetail
    ) {
        return new HttpServerErrorException(getHttpStatusCode(problemDetail), getProblemMessage(problemDetail));
    }

    private static HttpStatusCode getHttpStatusCode(
            ProblemDetail problemDetail
    ) {
        return HttpStatusCode.valueOf(problemDetail.getStatus());
    }

    private static String getProblemMessage(ProblemDetail problemDetail) {
        String errorTitle = problemDetail.getTitle();
        String errorDetails = problemDetail.getDetail();
        String errorCode = problemDetail.getCode();
        String path = problemDetail.getInstance();
        String traceId = problemDetail.getTraceId();

        Integer statusCode = problemDetail.getStatus();

        return String.format("[%s]: %s occurred while handle request for path: %s. " +
                        "Status code: %s, Error code: %s, Error details: %s",
                traceId, errorTitle, path, statusCode, errorCode, errorDetails);
    }
}