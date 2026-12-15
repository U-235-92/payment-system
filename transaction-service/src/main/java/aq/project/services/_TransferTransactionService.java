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

    private final _TransactionHandler transactionHandler;

    public InitTransactionResponseDto initTransaction(
            InitTransactionRequestDto initTransactionRequestDto
    ) {
        PaymentType paymentType = initTransactionRequestDto.getPaymentType();

        String currencyCode = initTransactionRequestDto.getCurrencyCode();

        UUID sourceWalletId = initTransactionRequestDto.getWalletId();
        UUID targetWalletId = initTransactionRequestDto.getTargetWalletId();

        WalletInfoResponseDto sourceWalletInfo = walletService.getWalletInfo(sourceWalletId);
        WalletInfoResponseDto targetWalletInfo = walletService.getWalletInfo(targetWalletId);

        if(walletService.isWalletBlocked(sourceWalletInfo))
            return transactionHandler.getInitTransactionResponseDtoOnBlockedWallet(sourceWalletId, paymentType);

        if(walletService.isWalletBlocked(targetWalletInfo))
            return transactionHandler.getInitTransactionResponseDtoOnBlockedWallet(targetWalletId, paymentType);

        BigDecimal requestAmount = initTransactionRequestDto.getAmount();
        BigDecimal conversionRate = initTransactionRequestDto.getWalletConversionRate();
        BigDecimal fee = feeService.evaluateFeeForAmount(requestAmount.multiply(conversionRate));
        BigDecimal totalAmount = transactionHandler.getTotalAmount(initTransactionRequestDto);
        BigDecimal walletBalance = sourceWalletInfo.getBalance();

        if(transactionHandler.isBalanceExceedAmount(walletBalance, totalAmount)) {
            UUID intiTransactionId = UUID.randomUUID();
            UUID transactionId = UUID.randomUUID();

            InitTransaction initTransaction = InitTransaction.builder()
                    .id(intiTransactionId)
                    .transactionId(transactionId)
                    .walletId(sourceWalletId)
                    .targetWalletId(targetWalletId)
                    .amount(totalAmount)
                    .currencyCode(currencyCode)
                    .paymentType(PaymentType.TRANSFER)
                    .build();

            initTransactionRepository.put(initTransaction);

            return transactionHandler.getInitTransactionResponseDtoOnSuccessInit(
                    sourceWalletId, intiTransactionId, paymentType, null, currencyCode, requestAmount, totalAmount, conversionRate, fee);
        } else {
            return transactionHandler.getInitTransactionResponseDtoOnNotEnoughSufficient(
                    sourceWalletId, paymentType, currencyCode, requestAmount, totalAmount, conversionRate, fee);
        }
    }
}