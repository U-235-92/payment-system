package aq.project.services;

import aq.project.dto.ReleaseReservationRequestDto;
import aq.project.dto.ReserveReservationRequestDto;
import aq.project.entities.ReservationStatus;
import aq.project.entities.Wallet;
import aq.project.entities.WalletReservation;
import aq.project.exceptions.*;
import aq.project.repositories.WalletRepository;
import aq.project.repositories.WalletReservationRepository;
import aq.project.utils.resilence.Fallback;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationService {

    @Value("${app.reservation.expiration-duration}")
    private Duration expirationDuration;

    private final WalletRepository walletRepository;

    private final WalletReservationRepository walletReservationRepository;

    private final Fallback fallback;

    @RateLimiter(
            name = "reserve-reservation-rate-limiter",
            fallbackMethod = "reserveWalletReservationFallback"
    )
    @Transactional
    public UUID reserveWalletReservation(
            ReserveReservationRequestDto reserveReservationRequestDto
    ) {
        UUID walletId = reserveReservationRequestDto.getWalletId();
        UUID operationId = reserveReservationRequestDto.getOperationId();

        log.debug(">>>>> [{}] Received request to reserve amount for operation with id: [{}] and wallet id: [{}]",
                Thread.currentThread().getName(), operationId, walletId);

//        Prevent handle of duplicate request
        if(walletReservationRepository.existsById(operationId))
            return operationId;

        Wallet wallet = getWalletWithLock(walletId);

        String walletCurrencyCode = wallet.getWalletType().getCurrencyCode();
        String requestCurrencyCode = reserveReservationRequestDto.getCurrencyCode();

        if(!walletCurrencyCode.equals(requestCurrencyCode))
            throw new InvalidCurrencyCodeException(String.format("Received request with operation id: [%s] " +
                            "with currency code: [%s] which mismatch target wallet currency code: [%s]",
                            operationId, requestCurrencyCode, walletCurrencyCode));

        BigDecimal walletBalance = wallet.getBalance();
        BigDecimal requestReservedAmount = reserveReservationRequestDto.getAmount();
        BigDecimal totalReservedAmount = getWalletReservationTotalAmount(walletId);

//        Check if total reserved amount is not exceeded of current balance of wallet
        assertWalletReservationTotalAmountNotExceededBalance(
                walletId, operationId, walletBalance, requestReservedAmount, totalReservedAmount);

        WalletReservation walletReservation = WalletReservation.builder()
                .id(operationId)
                .walletId(walletId)
                .amount(requestReservedAmount)
                .currencyCode(reserveReservationRequestDto.getCurrencyCode())
                .status(ReservationStatus.ACTIVE)
                .expiresAt(OffsetDateTime.now().plus(expirationDuration))
                .build();

        walletReservationRepository.save(walletReservation);

        log.debug(">>>>> [{}] Finish process of reserve amount for operation with id: [{}] and wallet id: [{}]",
                Thread.currentThread().getName(), operationId, walletId);

        return operationId;
    }

    private UUID reserveWalletReservationFallback(
            ReserveReservationRequestDto reserveReservationRequestDto,
            RequestNotPermitted exception
    ) {
        String action = "reserve-reservation";

        UUID operationId = reserveReservationRequestDto.getOperationId();
        UUID walletId = reserveReservationRequestDto.getWalletId();

        String exceptionClass = exception.getClass().getSimpleName();
        String exceptionMessage = exception.getMessage();

        String message = String.format(
                "[%s] occurred during reserve reservation for wallet id: [%s] and operation id: [%s]. " +
                        "Exception message: %s",
                exceptionClass, walletId, operationId, exceptionMessage);

        fallback.handleRateLimiterFallback(action, message, exception);

        return null;
    }

    @Transactional
    public BigDecimal getWalletReservationTotalAmount(
            UUID walletId
    ) {
        return walletReservationRepository.findTotalReservedAmount(walletId)
                .orElse(BigDecimal.ZERO);
    }

    private void assertWalletReservationTotalAmountNotExceededBalance(
            UUID walletId,
            UUID operationId,
            BigDecimal walletBalance,
            BigDecimal requestReservedAmount,
            BigDecimal totalReservedAmount
    ) {
        if(isWalletReservationTotalAmountExceededBalance(walletBalance, requestReservedAmount, totalReservedAmount))
            throw new ReservationAmountExceededException(
                    String.format("Total reserved amount is greater than wallet balance for wallet with id: [%s] " +
                            "and operation with id: [%s]", walletId, operationId));
    }

    private boolean isWalletReservationTotalAmountExceededBalance(
            BigDecimal walletBalance,
            BigDecimal requestReservedAmount,
            BigDecimal totalReservedAmount
    ) {
        return totalReservedAmount.add(requestReservedAmount).compareTo(walletBalance) > 0;
    }

    public List<WalletReservation> getWalletReservations(
            ReservationStatus reservationStatus
    ) {
        return walletReservationRepository.findAllByStatus(reservationStatus);
    }

    public void assertAmountNotExceededReserved(
            BigDecimal amount,
            BigDecimal reservedAmount
    ) {
        if(amount.compareTo(reservedAmount) > 0)
            throw new WalletBalanceExceededException(String.format(
                    "Requested amount: [%s] is greater than reserved amount: [%s]", amount, reservedAmount));
    }

    @Transactional
    public BigDecimal getReservedAmount(
            UUID operationId
    ) {
        return walletReservationRepository.findReservedAmount(operationId)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Not found reserved amount for wallet reservation with id: [%s]",
                                operationId)));
    }

    @RateLimiter(
            name = "release-reservation-rate-limiter",
            fallbackMethod = "releaseWalletReservationFallback"
    )
    @Transactional(noRollbackFor = ReservationExpiredException.class)
    public UUID releaseWalletReservation(
            ReleaseReservationRequestDto releaseReservationRequestDto
    ) {
        UUID operationId = releaseReservationRequestDto.getOperationId();

        processWalletReservationStatus(operationId, ReservationStatus.RELEASED);

        return operationId;
    }

    private UUID releaseWalletReservationFallback(
            ReleaseReservationRequestDto releaseReservationRequestDto,
            RequestNotPermitted exception
    ) {
        String action = "release-reservation";

        UUID operationId = releaseReservationRequestDto.getOperationId();
        UUID walletId = releaseReservationRequestDto.getWalletId();

        String exceptionClass = exception.getClass().getSimpleName();
        String exceptionMessage = exception.getMessage();

        String message = String.format(
                "[%s] occurred during release reservation for wallet id: [%s] and operation id: [%s]. " +
                        "Exception message: %s",
                exceptionClass, walletId, operationId, exceptionMessage);

        fallback.handleRateLimiterFallback(action, message, exception);

        return null;
    }

    @Transactional
    public void commitWalletReservation(
            UUID operationId
    ) {
        processWalletReservationStatus(operationId, ReservationStatus.COMMITTED);
    }

    private void processWalletReservationStatus(
            UUID operationId,
            ReservationStatus targetStatus
    ) {
        WalletReservation walletReservation = getWalletReservationWithLock(operationId);

        if(walletReservation.isActive()) {

            if(!walletReservation.isExpired()) {
                walletReservation.setStatus(targetStatus);

            } else {
                throw new ReservationExpiredException(
                        String.format("Fail attempt to change wallet reservation with id: [%s] to status: [%s] " +
                                "reservation was expired", operationId, targetStatus));
            }
        } else {
            ReservationStatus currentStatus = walletReservation.getStatus();

            throw new ReservationStatusInvalidException(
                    String.format("Fail attempt to change wallet reservation with id: [%s] to status: [%s] " +
                            "when current is: [%s]", operationId, targetStatus, currentStatus));
        }
    }

    private Wallet getWalletWithLock(UUID walletId) {
        return walletRepository.findByIdWithLock(walletId)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Wallet with id: [%s] not found", walletId)));
    }

    private WalletReservation getWalletReservationWithLock(
            UUID operationId
    ) {
        return walletReservationRepository.findByIdWithLock(operationId)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Wallet reservation with id: [%s] not found", operationId)));
    }
}