package aq.project.services;

import aq.project.dto.*;
import aq.project.entities.Transaction;
import aq.project.util.ResponseEntityHandler;
import aq.project.utils.jwt.JwtUtil;
import aq.project.utils.resilence.Fallback;
import aq.project.utils.telemetry.TraceContext;
import aq.project.utils.telemetry.TraceFactory;
import aq.project.wallet_service.WalletApiClient;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletApiClient walletApiClient;

    private final TokenService tokenService;

    private final TraceContext traceContext;

    private final Fallback fallback;

    @Retry(
            name = "get-wallet-info-retry",
            fallbackMethod = "getWalletInfoRetryFallback"
    )
    public WalletInfoResponseDto getWalletInfo(
            UUID walletId
    ) {
        String traceId = traceContext.getTraceId();
        String authorization = JwtUtil.toBearerToken(tokenService.getAdminJwt());

        ResponseEntity<WalletInfoResponseDto> responseEntity = walletApiClient
                .getWalletInfo(walletId, traceId, authorization);

        return ResponseEntityHandler.handleResponseWithBody(responseEntity, null);
    }

    public WalletInfoResponseDto getWalletInfoRetryFallback(
            UUID walletId,
            Exception exception
    ) {
        String action = "get-wallet-info";

        String exceptionClass =  exception.getClass().getSimpleName();
        String exceptionMessage = exception.getMessage();

        String message = String.format(
                "%s occurred during get wallet info for wallet with id: [%s]. Exception message: %s",
                exceptionClass, walletId, exceptionMessage);

        fallback.handleRetryFallback(action, message, exception);

        return null;
    }

    public boolean isWalletBlocked(
            WalletInfoResponseDto walletInfoResponseDto
    ) {
        return walletInfoResponseDto.getWalletStatus() == WalletStatus.BLOCKED;
    }

    @Retry(
            name = "deposit-wallet-retry",
            fallbackMethod = "depositWalletRetryFallback"
    )
    public void depositWallet(
            Transaction transaction
    ) {
        UUID transactionId = transaction.getId();
        UUID operationId = transaction.getOperationId();

        DepositWalletRequestDto dto = new DepositWalletRequestDto()
                .walletId(transaction.getWalletId())
                .operationId(operationId)
                .amount(transaction.getWalletAmount())
                .currencyCode(transaction.getCurrencyCode());

        String traceId = traceContext.getTraceId();
        String authorization = JwtUtil.toBearerToken(tokenService.getAdminJwt());

        log.debug(">>>>> Attempt to send [DEPOSIT] transaction with id: [{}] into [wallet-service]", transactionId);

        ResponseEntity<UUID> responseEntity = walletApiClient.depositWallet(dto, traceId, authorization);

        ResponseEntityHandler.handleResponseWithBody(responseEntity, null);

        log.debug(">>>>> Success attempt to send [DEPOSIT] transaction with id: [{}] into [wallet-service]", transactionId);
    }

    public void depositWalletRetryFallback(
            Transaction transaction,
            Exception exception
    ) {
        String action = "deposit-wallet";

        String exceptionClass =  exception.getClass().getSimpleName();
        String exceptionMessage = exception.getMessage();

        String message = String.format("%s occurred during deposit wallet with id: [%s]. Exception message: %s",
                exceptionClass, transaction.getWalletId(), exceptionMessage);

        fallback.handleRetryFallback(action, message, exception);
    }

    @Retry(
            name = "withdrawal-wallet-retry",
            fallbackMethod = "withdrawalWalletRetryFallback"
    )
    public void withdrawalWallet(
            Transaction transaction
    ) {
        UUID transactionId = transaction.getId();
        UUID operationId = transaction.getOperationId();

        WithdrawalWalletRequestDto dto = new WithdrawalWalletRequestDto()
                .walletId(transaction.getWalletId())
                .operationId(operationId)
                .amount(transaction.getWalletAmount())
                .currencyCode(transaction.getCurrencyCode());

        String traceId = TraceFactory.genTraceId();
        String authorization = JwtUtil.toBearerToken(tokenService.getAdminJwt());

        log.debug(">>>>> Attempt to send [WITHDRAWAL] transaction with id: [{}] into [wallet-service]", transactionId);

        ResponseEntity<UUID> responseEntity = walletApiClient.withdrawalWallet(dto, traceId, authorization);

        ResponseEntityHandler.handleResponseWithBody(responseEntity, null);

        log.debug(">>>>> Success attempt to send [WITHDRAWAL] transaction with id: [{}] into [wallet-service]", transactionId);
    }

    public void withdrawalWalletRetryFallback(
            Transaction transaction,
            Exception exception
    ) {
        String action = "withdrawal-wallet";

        String exceptionClass =  exception.getClass().getSimpleName();
        String exceptionMessage = exception.getMessage();

        String message = String.format("%s occurred during withdrawal wallet with id: [%s]. Exception message: %s",
                exceptionClass, transaction.getWalletId(), exceptionMessage);

        fallback.handleRetryFallback(action, message, exception);
    }

    @Retry(
            name = "transfer-wallet-retry",
            fallbackMethod = "transferWalletRetryFallback"
    )
    public void transferWallet(
            Transaction transaction
    ) {
        UUID transactionId = transaction.getId();
        UUID operationId = transaction.getOperationId();
        UUID sourceWalletId = transaction.getWalletId();
        UUID targetWalletId = transaction.getTargetWalletId();

        BigDecimal transferAmount = transaction.getTargetWalletAmount();
        BigDecimal totalAmount = transaction.getWalletAmount(); // transfer amount + fee

        String currencyCode = transaction.getCurrencyCode();

        TransferWalletRequestDto dto = new TransferWalletRequestDto()
                .sourceWalletId(sourceWalletId)
                .targetWalletId(targetWalletId)
                .operationId(operationId)
                .transferAmount(transferAmount)
                .totalAmount(totalAmount)
                .currencyCode(currencyCode);

        String traceId = TraceFactory.genTraceId();
        String authorization = JwtUtil.toBearerToken(tokenService.getAdminJwt());

        log.debug(">>>>> Attempt to send [TRANSFER] transaction with id: [{}] into [wallet-service]",
                transactionId);

        ResponseEntity<List<UUID>> responseEntity = walletApiClient.transferWallet(dto, traceId, authorization);

        ResponseEntityHandler.handleResponseWithBody(responseEntity, null);

        log.debug(">>>>> Success attempt to send [TRANSFER] transaction with id: [{}] into [wallet-service]",
                transactionId);
    }

    public void transferWalletRetryFallback(
            Transaction transaction,
            Exception exception
    ) {
        String action = "transfer-wallet";

        String exceptionClass =  exception.getClass().getSimpleName();
        String exceptionMessage = exception.getMessage();

        String message = String.format("%s occurred during transfer from wallet with id: [%s] to wallet with id: [%s]. " +
                        "Exception message: %s",
                exceptionClass, transaction.getWalletId(), transaction.getTargetWalletId(), exceptionMessage);

        fallback.handleRetryFallback(action, message, exception);
    }
}