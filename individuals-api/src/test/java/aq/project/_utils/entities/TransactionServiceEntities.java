package aq.project._utils.entities;

import aq.project.dto.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TransactionServiceEntities {

    public static ConfirmTransactionRequestDto getConfirmTransactionRequestDto(
            UUID walletId,
            String currencyCode,
            BigDecimal amount,
            PaymentType paymentType
    ) {
        return ConfirmTransactionRequestDto.builder()
                .userId(UUID.randomUUID())
                .walletId(walletId)
                .targetWalletId(UUID.randomUUID())
                .paymentMethodId(1L)
                .amount(amount)
                .walletConversionRate(BigDecimal.valueOf(1.00))
                .targetWalletConversionRate(BigDecimal.valueOf(1.00))
                .paymentType(paymentType)
                .currencyCode(currencyCode)
                .build();
    }

    public static ConfirmTransactionRequestDto getConfirmTransactionRequestDto() {
        return ConfirmTransactionRequestDto.builder()
                .userId(UUID.randomUUID())
                .walletId(UUID.randomUUID())
                .targetWalletId(UUID.randomUUID())
                .paymentMethodId(1L)
                .amount(BigDecimal.valueOf(85.58))
                .walletConversionRate(BigDecimal.valueOf(1.00))
                .targetWalletConversionRate(BigDecimal.valueOf(1.00))
                .paymentType(PaymentType.DEPOSIT)
                .currencyCode("USD")
                .build();
    }

    public static InitTransactionRequestDto getInitTransactionRequestDto(
            UUID walletId,
            String currencyCode,
            BigDecimal amount,
            PaymentType paymentType
    ) {
        return InitTransactionRequestDto.builder()
                .walletId(walletId)
                .targetWalletId(UUID.randomUUID())
                .amount(amount)
                .walletConversionRate(BigDecimal.valueOf(1.00))
                .targetWalletConversionRate(BigDecimal.valueOf(1.00))
                .paymentType(paymentType)
                .currencyCode(currencyCode)
                .build();
    }

    public static InitTransactionRequestDto getInitTransactionRequestDto() {
        return InitTransactionRequestDto.builder()
                .walletId(UUID.randomUUID())
                .targetWalletId(UUID.randomUUID())
                .amount(BigDecimal.valueOf(85.58))
                .walletConversionRate(BigDecimal.valueOf(1.00))
                .targetWalletConversionRate(BigDecimal.valueOf(1.00))
                .paymentType(PaymentType.DEPOSIT)
                .currencyCode("USD")
                .build();
    }

    public static InitTransactionResponseDto getInitTransactionResponseDto(
            UUID walletId,
            String currencyCode,
            BigDecimal amount
    ) {
        InitTransactionResponseDto initTransactionResponseDto = new InitTransactionResponseDto();

        initTransactionResponseDto.setWalletId(walletId);
        initTransactionResponseDto.setAmount(amount);
        initTransactionResponseDto.setConversionRate(BigDecimal.valueOf(1.00));
        initTransactionResponseDto.setFee(BigDecimal.valueOf(0.00));
        initTransactionResponseDto.setTotalAmount(BigDecimal.valueOf(85.58));
        initTransactionResponseDto.setAvailable(true);
        initTransactionResponseDto.setDescription("Description");
        initTransactionResponseDto.setPaymentType(PaymentType.DEPOSIT);
        initTransactionResponseDto.setCurrencyCode(currencyCode);

        return initTransactionResponseDto;
    }

    public static InitTransactionResponseDto getInitTransactionResponseDto() {
        InitTransactionResponseDto initTransactionResponseDto = new InitTransactionResponseDto();

        initTransactionResponseDto.setWalletId(UUID.randomUUID());
        initTransactionResponseDto.setAmount(BigDecimal.valueOf(85.58));
        initTransactionResponseDto.setConversionRate(BigDecimal.valueOf(1.00));
        initTransactionResponseDto.setFee(BigDecimal.valueOf(0.00));
        initTransactionResponseDto.setTotalAmount(BigDecimal.valueOf(85.58));
        initTransactionResponseDto.setAvailable(true);
        initTransactionResponseDto.setDescription("Description");
        initTransactionResponseDto.setPaymentType(PaymentType.DEPOSIT);
        initTransactionResponseDto.setCurrencyCode("USD");

        return initTransactionResponseDto;
    }

    public static TransactionInfoResponseDto getTransactionInfoResponseDto() {
        TransactionInfoResponseDto transactionInfoResponseDto = new TransactionInfoResponseDto();

        transactionInfoResponseDto.setTransactionId(UUID.randomUUID());
        transactionInfoResponseDto.setUserId(UUID.randomUUID());
        transactionInfoResponseDto.setWalletId(UUID.randomUUID());
        transactionInfoResponseDto.setTargetWalletId(UUID.randomUUID());
        transactionInfoResponseDto.setWalletAmount(BigDecimal.valueOf(85.58));
        transactionInfoResponseDto.setTargetWalletAmount(BigDecimal.valueOf(85.58));
        transactionInfoResponseDto.setPaymentType(PaymentType.DEPOSIT);
        transactionInfoResponseDto.setCurrencyCode("USD");

        return transactionInfoResponseDto;
    }
}