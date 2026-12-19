package aq.project.services;

import aq.project.dto.*;
import aq.project.entities.InitTransaction;
import aq.project.entities.Transaction;
import aq.project.exceptions.InvalidTransactionStatusException;
import aq.project.repositories.InitTransactionRepository;
import aq.project.repositories.TransactionRepository;
import aq.project.utils.telemetry.TraceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class _WithdrawalTransactionService {

    private final InitTransactionRepository initTransactionRepository;

    private final TransactionRepository transactionRepository;

    private final FeeService feeService;

    private final WalletService walletService;

    private final ReservationService reservationService;

    private final _TransactionHandler transactionHandler;

    private final TraceContext traceContext;

    public InitTransactionResponseDto initTransaction(
            InitTransactionRequestDto initTransactionRequestDto
    ) {
        UUID walletId = initTransactionRequestDto.getWalletId();

        WalletInfoResponseDto walletInfoResponseDto = walletService.getWalletInfo(walletId);

        PaymentType paymentType = initTransactionRequestDto.getPaymentType();

        String requestCurrencyCode = initTransactionRequestDto.getCurrencyCode();
        String walletCurrencyCode = walletInfoResponseDto.getCurrencyCode();

        if(walletService.isWalletBlocked(walletInfoResponseDto))
            return transactionHandler.getInitTransactionResponseDtoOnBlockedWallet(walletId, paymentType);

        BigDecimal requestAmount = initTransactionRequestDto.getAmount();
        BigDecimal conversionRate = initTransactionRequestDto.getWalletConversionRate();
        BigDecimal fee = feeService.evaluateFeeForAmount(requestAmount.multiply(conversionRate));
        BigDecimal totalAmount = transactionHandler.getTotalAmount(initTransactionRequestDto);
        BigDecimal walletBalance = walletInfoResponseDto.getBalance();

        if(walletBalance.compareTo(totalAmount) >= 0) {
            UUID operationId = UUID.randomUUID();
            UUID transactionId = UUID.randomUUID();

//            Reserve sufficient before initialize
            reservationService.reserveAmount(operationId, walletId, totalAmount, walletCurrencyCode);

            InitTransaction initTransaction = InitTransaction.builder()
                    .id(operationId)
                    .transactionId(transactionId)
                    .walletId(initTransactionRequestDto.getWalletId())
                    .amount(totalAmount)
                    .currencyCode(requestCurrencyCode)
                    .paymentType(PaymentType.WITHDRAWAL)
                    .build();

            initTransactionRepository.put(initTransaction);

            return transactionHandler.getInitTransactionResponseDtoOnSuccessInit(
                    walletId, operationId, paymentType, null, requestCurrencyCode, requestAmount, totalAmount, conversionRate, fee);
        } else {
            return transactionHandler.getInitTransactionResponseDtoOnNotEnoughSufficient(
                    walletId, paymentType, requestCurrencyCode, requestAmount, totalAmount, conversionRate, fee);
        }
    }

    @Transactional
    public void confirmTransaction(
            Transaction transaction
    ) {
        UUID transactionId = transaction.getId();

        PaymentType paymentType = transaction.getPaymentType();

        TransactionStatus transactionStatus = transaction.getTransactionStatus();

        String traceId = traceContext.getTraceId();

        if(!transaction.isProcessing()) {
            String description = String.format("[%s]: Incorrect attempt to confirm [%s] transaction with id: [%s] " +
                            "in: [%s] status", traceId, paymentType, transactionId, transactionStatus);

            log.warn(description);

            throw new InvalidTransactionStatusException(description);
        }

        log.debug(">>>>> Start to handle [{}] transaction with id: [{}]", paymentType, transactionId);

        walletService.withdrawalWallet(transaction);

        transaction.completeTransaction();

        transactionRepository.save(transaction);

        log.debug(">>>>> Success handle confirm [{}] transaction with id: [{}]", paymentType, transactionId);
    }
}