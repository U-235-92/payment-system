package aq.project.services;

import aq.project.dto.InitTransactionRequestDto;
import aq.project.dto.InitTransactionResponseDto;
import aq.project.dto.PaymentType;
import aq.project.utils.telemetry.TraceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class _TransactionHandler {

    private final FeeService feeService;

    private final TraceContext traceContext;

    public InitTransactionResponseDto getInitTransactionResponseDtoOnBlockedWallet(
            UUID walletId,
            PaymentType paymentType
    ) {
        String traceId = traceContext.getTraceId();

        log.warn("[{}]: Success init [{}] transaction for wallet with id: [{}]. " +
                        "Warning: initialization of transaction is not available. Wallet is blocked",
                traceId, paymentType, walletId);

        String description = String.format("Process [%s] transaction is not allowed for wallet with id: [%s]. " +
                "Wallet is blocked", paymentType, walletId);

        return new InitTransactionResponseDto()
                .walletId(walletId)
                .description(description)
                .available(false)
                .paymentType(paymentType);
    }

    public InitTransactionResponseDto getInitTransactionResponseDtoOnNotEnoughSufficient(
            UUID walletId,
            PaymentType paymentType,
            String currencyCode,
            BigDecimal requestAmount,
            BigDecimal totalAmount,
            BigDecimal conversionRate,
            BigDecimal fee
    ) {
        String traceId = traceContext.getTraceId();

        log.warn("[{}]: Success init [{}] transaction for wallet with id: [{}]. " +
                        "Warning: initialization of transaction is not available. " +
                        "Amount of operation is exceeded current balance of wallet",
                traceId, paymentType, walletId);

        String description = String.format("Process [%s] transaction is not allowed for wallet with id: [%s]. " +
                        "Total amount of operation: [%s] is exceeded current balance of wallet",
                paymentType, walletId, totalAmount);

        return new InitTransactionResponseDto()
                .walletId(walletId)
                .amount(requestAmount)
                .conversionRate(conversionRate)
                .fee(fee)
                .totalAmount(totalAmount)
                .available(false)
                .description(description)
                .paymentType(paymentType)
                .currencyCode(currencyCode);
    }

    public InitTransactionResponseDto getInitTransactionResponseDtoOnSuccessInit(
            UUID walletId,
            UUID intiTransactionId,
            PaymentType paymentType,
            String description,
            String currencyCode,
            BigDecimal requestAmount,
            BigDecimal totalAmount,
            BigDecimal conversionRate,
            BigDecimal fee
    ) {
        return new InitTransactionResponseDto()
                .walletId(walletId)
                .operationId(intiTransactionId)
                .amount(requestAmount)
                .conversionRate(conversionRate)
                .fee(fee)
                .totalAmount(totalAmount)
                .available(true)
                .description(description)
                .paymentType(paymentType)
                .currencyCode(currencyCode);
    }

    public BigDecimal getTotalAmount(
            InitTransactionRequestDto initTransactionRequestDto
    ) {
        BigDecimal amount = initTransactionRequestDto.getAmount();
        BigDecimal walletConversionRate = initTransactionRequestDto.getWalletConversionRate();
        BigDecimal convertedAmount = amount.multiply(walletConversionRate);
        BigDecimal fee = feeService.evaluateFeeForAmount(convertedAmount);

        return convertedAmount.add(fee);
    }

    public boolean isBalanceExceedAmount(
            BigDecimal balance,
            BigDecimal amount
    ) {
        return amount != null && balance != null && balance.compareTo(amount) >= 0;
    }
}