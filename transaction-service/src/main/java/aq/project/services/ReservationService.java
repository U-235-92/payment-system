package aq.project.services;

import aq.project.dto.ReleaseReservationRequestDto;
import aq.project.dto.ReserveReservationRequestDto;
import aq.project.util.ResponseEntityHandler;
import aq.project.utils.jwt.JwtUtil;
import aq.project.utils.resilence.Fallback;
import aq.project.utils.telemetry.TraceContext;
import aq.project.wallet_service.ReservationApiClient;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationApiClient reservationApiClient;

    private final TokenService tokenService;

    private final TraceContext traceContext;

    private final Fallback fallback;

    @Retry(
            name = "reserve-amount-retry",
            fallbackMethod = "reserveAmountFallback"
    )
    public UUID reserveAmount(
            UUID operationId,
            UUID walletId,
            BigDecimal amount,
            String currencyCode
    ) {
        String traceId = traceContext.getTraceId();
        String authorization = JwtUtil.toBearerToken(tokenService.getAdminJwt());

        ReserveReservationRequestDto reserveReservationRequestDto = ReserveReservationRequestDto.builder()
                .operationId(operationId)
                .walletId(walletId)
                .amount(amount)
                .currencyCode(currencyCode)
                .build();

        ResponseEntity<UUID> responseEntity = reservationApiClient
                .reserveAmount(reserveReservationRequestDto, traceId, authorization);

        return ResponseEntityHandler.handleResponseWithBody(responseEntity, null);
    }

    private UUID reserveAmountFallback(
            UUID operationId,
            UUID walletId,
            BigDecimal amount,
            String currencyCode,
            Exception exception
    ) {
        String action = "reserve-amount";

        String exceptionClass =  exception.getClass().getSimpleName();
        String exceptionMessage = exception.getMessage();

        String message = String.format(
                "%s occurred during reserve amount for wallet with id: [%s] and operation id: [%s]. " +
                        "Exception message: %s", exceptionClass, walletId, operationId, exceptionMessage);

        fallback.handleRetryFallback(action, message, exception);

        return null;
    }

    @Retry(
            name = "release-reservation-retry",
            fallbackMethod = "releaseReservationFallback"
    )
    public UUID releaseReservation(
            UUID operationId,
            UUID walletId
    ) {
        String traceId = traceContext.getTraceId();
        String authorization = JwtUtil.toBearerToken(tokenService.getAdminJwt());

        ReleaseReservationRequestDto releaseReservationRequestDto = ReleaseReservationRequestDto.builder()
                .walletId(walletId)
                .operationId(operationId)
                .build();

        ResponseEntity<UUID> responseEntity = reservationApiClient
                .releaseReservation(releaseReservationRequestDto, traceId, authorization);

        return ResponseEntityHandler.handleResponseWithBody(responseEntity, null);
    }

    private UUID releaseReservationFallback(
            UUID operationId,
            UUID walletId,
            Exception exception
    ) {
        String action = "release-reservation";

        String exceptionClass =  exception.getClass().getSimpleName();
        String exceptionMessage = exception.getMessage();

        String message = String.format(
                "%s occurred during release reservation for wallet with id: [%s] and operation id: [%s]. " +
                        "Exception message: %s", exceptionClass, walletId, operationId, exceptionMessage);

        fallback.handleRetryFallback(action, message, exception);

        return null;
    }
}