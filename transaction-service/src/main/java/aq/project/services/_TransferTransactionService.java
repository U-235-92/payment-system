package aq.project.services;

import aq.project.dto.InitTransactionRequestDto;
import aq.project.dto.InitTransactionResponseDto;
import aq.project.dto.PaymentType;
import aq.project.dto.WalletInfoResponseDto;
import aq.project.entities.InitTransaction;
import aq.project.repositories.InitTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class _TransferTransactionService {

    private final InitTransactionRepository initTransactionRepository;

    private final FeeService feeService;

    private final WalletService walletService;

    private final ReservationService reservationService;

    private final _TransactionHandler transactionHandler;

    public InitTransactionResponseDto initTransaction(
            InitTransactionRequestDto initTransactionRequestDto
    ) {
        UUID sourceWalletId = initTransactionRequestDto.getWalletId();
        UUID targetWalletId = initTransactionRequestDto.getTargetWalletId();

        WalletInfoResponseDto sourceWalletInfo = walletService.getWalletInfo(sourceWalletId);
        WalletInfoResponseDto targetWalletInfo = walletService.getWalletInfo(targetWalletId);

        PaymentType paymentType = initTransactionRequestDto.getPaymentType();

        String requestCurrencyCode = initTransactionRequestDto.getCurrencyCode();
        String sourceWalletCurrencyCode = sourceWalletInfo.getCurrencyCode();

        if(walletService.isWalletBlocked(sourceWalletInfo))
            return transactionHandler.getInitTransactionResponseDtoOnBlockedWallet(sourceWalletId, paymentType);

        if(walletService.isWalletBlocked(targetWalletInfo))
            return transactionHandler.getInitTransactionResponseDtoOnBlockedWallet(targetWalletId, paymentType);

        BigDecimal requestAmount = initTransactionRequestDto.getAmount();
        BigDecimal conversionRate = initTransactionRequestDto.getWalletConversionRate();
        BigDecimal fee = feeService.evaluateFeeForAmount(requestAmount.multiply(conversionRate));
        BigDecimal totalAmount = transactionHandler.getTotalAmount(initTransactionRequestDto);
        BigDecimal walletBalance = sourceWalletInfo.getBalance();

        if(walletBalance.compareTo(totalAmount) >= 0) {
            UUID operationId = UUID.randomUUID();
            UUID transactionId = UUID.randomUUID();

//            Reserve sufficient before initialize
            reservationService.reserveAmount(operationId, sourceWalletId, totalAmount, sourceWalletCurrencyCode);

            InitTransaction initTransaction = InitTransaction.builder()
                    .id(operationId)
                    .transactionId(transactionId)
                    .walletId(sourceWalletId)
                    .targetWalletId(targetWalletId)
                    .amount(totalAmount)
                    .currencyCode(requestCurrencyCode)
                    .paymentType(PaymentType.TRANSFER)
                    .build();

            initTransactionRepository.put(initTransaction);

            return transactionHandler.getInitTransactionResponseDtoOnSuccessInit(
                    sourceWalletId, operationId, paymentType, null, requestCurrencyCode, requestAmount, totalAmount, conversionRate, fee);
        } else {
            return transactionHandler.getInitTransactionResponseDtoOnNotEnoughSufficient(
                    sourceWalletId, paymentType, requestCurrencyCode, requestAmount, totalAmount, conversionRate, fee);
        }
    }
}