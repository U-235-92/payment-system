package aq.project.services;

import aq.project.dto.*;
import aq.project.entities.InitTransaction;
import aq.project.entities.Transaction;
import aq.project.exceptions.EntityNotFoundException;
import aq.project.exceptions.InsufficientAmountException;
import aq.project.exceptions.InvalidTransactionStatusException;
import aq.project.exceptions.UnexpectedPaymentTypeException;
import aq.project.mappers.TransactionMapper;
import aq.project.repositories.InitTransactionRepository;
import aq.project.repositories.TransactionRepository;
import aq.project.util.SpecificationFactory;
import aq.project.utils.resilence.Fallback;
import aq.project.utils.telemetry.TraceContext;
import aq.project.utils.telemetry.TraceFactory;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionMapper transactionMapper = TransactionMapper.INSTANCE;

    private final InitTransactionRepository initTransactionRepository;

    private final TransactionRepository transactionRepository;

    private final _DepositTransactionService depositTransactionService;

    private final _WithdrawalTransactionService withdrawalTransactionService;

    private final _TransferTransactionService transferTransactionService;

    private final FeeService feeService;

    private final ReservationService reservationService;

    private final TraceContext traceContext;

    private final Fallback fallback;

    @RateLimiter(
            name = "init-transaction-rate-limiter",
            fallbackMethod = "initTransactionRateLimiterFallback"
    )
    public InitTransactionResponseDto initTransaction(
            InitTransactionRequestDto initTransactionRequestDto
    ) {
        PaymentType paymentType = initTransactionRequestDto.getPaymentType();

        switch (paymentType) {
            case DEPOSIT -> {
                return depositTransactionService.initTransaction(initTransactionRequestDto);
            }

            case WITHDRAWAL -> {
                return withdrawalTransactionService.initTransaction(initTransactionRequestDto);
            }

            case TRANSFER -> {
                return transferTransactionService.initTransaction(initTransactionRequestDto);
            }

            default -> {
                throw new UnexpectedPaymentTypeException("Unexpected payment type: " + paymentType);
            }
        }
    }

    private InitTransactionResponseDto initTransactionRateLimiterFallback(
            InitTransactionRequestDto initTransactionRequestDto,
            RequestNotPermitted exception
    ) {
        String action = "init-transaction";

        UUID walletId = initTransactionRequestDto.getWalletId();

        String exceptionClass =  exception.getClass().getSimpleName();
        String exceptionMessage = exception.getMessage();

        String message = String.format(
                "%s occurred during init [%s] transaction for wallet with id: [%s]. Exception message: %s",
                exceptionClass, initTransactionRequestDto.getPaymentType(), walletId, exceptionMessage);

        fallback.handleRateLimiterFallback(action, message, exception);

        return null;
    }

    @RateLimiter(
            name = "confirm-transaction-rate-limiter",
            fallbackMethod = "confirmTransactionRateLimiterFallback"
    )
    @Transactional
    public UUID confirmTransaction(
            ConfirmTransactionRequestDto confirmTransactionRequestDto
    ) {
        UUID operationId = confirmTransactionRequestDto.getOperationId();

        log.debug(">>>>> Received request to confirm transaction with operation id: [{}]", operationId);

        BigDecimal transactionAmount = confirmTransactionRequestDto.getAmount();
        BigDecimal walletConversionRate = confirmTransactionRequestDto.getWalletConversionRate();
        BigDecimal walletConvertedAmount = transactionAmount.multiply(walletConversionRate);
        BigDecimal walletFee = feeService.evaluateFeeForAmount(walletConvertedAmount);
        BigDecimal walletTotalAmount = walletFee.add(walletConvertedAmount);

        InitTransaction initTransaction = initTransactionRepository.get(operationId)
                .orElseThrow(() -> new EntityNotFoundException(String.format(
                        "Not found init transaction operation with id: [%s]", operationId)));

        PaymentType currentPaymentType = initTransaction.getPaymentType();
        PaymentType targetPaymentType = confirmTransactionRequestDto.getPaymentType();

        if(!currentPaymentType.equals(targetPaymentType))
            throw new UnexpectedPaymentTypeException(String.format(
                    "Received request to confirm transaction with payment type: [%s], but expected: [%s]",
                    targetPaymentType, currentPaymentType));

//        Check if reserved amount >= current [converted + fee] amount of confirm request
        if(initTransaction.getAmount().compareTo(walletTotalAmount) < 0)
            throw new InsufficientAmountException(
                    String.format("Insufficient amount for [%s] transaction with wallet id: [%s]",
                            confirmTransactionRequestDto.getPaymentType(), confirmTransactionRequestDto.getWalletId()));

        UUID transactionId = initTransaction.getTransactionId();

//        Prevent duplicate send confirm transaction request into process
//        In case if was received a duplicate request for confirm transaction by operation UUID
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseGet(() -> {
                    log.debug(">>>>> No transaction found for transaction with id: [{}]. " +
                            "Create a new transaction in [{}] state", transactionId, TransactionStatus.PENDING);

                    Transaction newTransaction = transactionMapper.toTransaction(confirmTransactionRequestDto);

                    newTransaction.setId(transactionId);
                    newTransaction.setOperationId(operationId);
                    newTransaction.setTransactionStatus(TransactionStatus.PENDING);
                    newTransaction.setDescription(null);
                    newTransaction.setWalletAmount(walletTotalAmount);

//        The next step of handle of transaction will be on scheduler side.
//        See TransactionScheduler.schedulePendingTransaction() for details.
                    return transactionRepository.save(newTransaction);
                });

        log.debug(">>>>> Finish confirm transaction in state: [{}] with operation id: [{}] and transaction id: [{}]",
                transaction.getTransactionStatus(), operationId, transactionId);

        return transaction.getId();
    }

    private UUID confirmTransactionRateLimiterFallback(
            ConfirmTransactionRequestDto confirmTransactionRequestDto,
            RequestNotPermitted exception
    ) {
        String action = "confirm-transaction";

        UUID walletId = confirmTransactionRequestDto.getWalletId();

        String exceptionClass =  exception.getClass().getSimpleName();
        String exceptionMessage = exception.getMessage();

        String message = String.format(
                "%s occurred during confirm [%s] transaction for wallet with id: [%s]. Exception message: %s",
                exceptionClass, confirmTransactionRequestDto.getPaymentType(), walletId, exceptionMessage);

        fallback.handleRateLimiterFallback(action, message, exception);

        return null;
    }

    @Transactional
    public void confirmTransaction(
            UUID transactionId
    ) {
        Transaction transaction = getTransaction(transactionId);

        PaymentType paymentType = transaction.getPaymentType();

        switch (paymentType) {
            case DEPOSIT -> depositTransactionService.confirmTransaction(transaction);

            case WITHDRAWAL -> withdrawalTransactionService.confirmTransaction(transaction);
        }

        initTransactionRepository.remove(transaction.getOperationId());
    }

    @RateLimiter(
            name = "get-transaction-status-rate-limiter",
            fallbackMethod = "getTransactionStatusRateLimiterFallback"
    )
    public TransactionStatus getTransactionStatus(
            UUID transactionId
    ) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Transaction with id: [%s] not found", transactionId)))
                .getTransactionStatus();
    }

    private TransactionStatus getTransactionStatusRateLimiterFallback(
            UUID transactionId,
            RequestNotPermitted exception
    ) {
        String action = "get-transaction-status";

        String exceptionClass =  exception.getClass().getSimpleName();
        String exceptionMessage = exception.getMessage();

        String message = String.format(
                "%s occurred during getting transaction status for transaction with id: [%s]. Exception message: %s",
                exceptionClass, transactionId, exceptionMessage);

        fallback.handleRateLimiterFallback(action, message, exception);

        return null;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void completeTransaction(
            Transaction transaction
    ) {
        log.debug(">>>>> Received request for update transaction status with id: [{}] to: [{}]",
                transaction.getId(), TransactionStatus.COMPLETED);

        transaction.completeTransaction();

        transactionRepository.save(transaction);

        log.debug(">>>>> Update status of transaction with id: [{}] from [{}] to [{}]",
                transaction.getId(), transaction.getTransactionStatus(), TransactionStatus.COMPLETED);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processingTransaction(
            UUID transactionId
    ) {
        log.debug(">>>>> Received request for update transaction status with id: [{}] to: [{}]",
                transactionId, TransactionStatus.PROCESSING);

        Transaction transaction = getTransaction(transactionId);

        if(transaction.isPending()) {
            transaction.processingTransaction();

            transactionRepository.save(transaction);

            log.debug(">>>>> Update status of transaction with id: [{}] from [{}] to [{}]",
                    transactionId, TransactionStatus.PENDING, TransactionStatus.PROCESSING);
        }
    }

    @RateLimiter(
            name = "fail-transaction-rate-limiter",
            fallbackMethod = "failTransactionRateLimiterFallback"
    )
    @Transactional(noRollbackFor = { HttpClientErrorException.class, HttpServerErrorException.class })
    public void failTransaction(
            UUID transactionId
    ) {
        log.debug(">>>>> Attempt to [fail] transaction with id: [{}]", transactionId);

        Transaction transaction = getTransaction(transactionId);

        if(!transaction.isProcessing()) {
            PaymentType paymentType = transaction.getPaymentType();

            TransactionStatus transactionStatus = transaction.getTransactionStatus();

            String traceId = traceContext.getTraceId();

            String description = String.format(
                    "Incorrect attempt to fail [%s] transaction with id: [%s] in: [%s] status",
                    paymentType, transactionId, transactionStatus);

            log.warn("[{}]: {}", traceId, description);

            throw new InvalidTransactionStatusException(description);
        }

        PaymentType paymentType = transaction.getPaymentType();

        String traceId = traceContext.getTraceId() == null ? TraceFactory.genTraceId() : traceContext.getTraceId();

        switch (paymentType) {
            case DEPOSIT -> {
                failTransaction(transaction);
            }

            case WITHDRAWAL -> {
                failTransaction(transaction);

                UUID operationId = transaction.getOperationId();
                UUID walletId = transaction.getWalletId();

                try {
                    log.debug(">>>>> Attempt to release reservation for transaction with id: [{}] " +
                            "and wallet with id: [{}]", transactionId, walletId);

                    reservationService.releaseReservation(operationId, walletId);

                    log.debug(">>>>> Success release reservation for transaction with id: [{}] " +
                            "and wallet with id: [{}]", transactionId, walletId);

                } catch (Exception e) {
                    String exceptionClass = e.getClass().getSimpleName();
                    String exceptionMessage = e.getMessage();

                    log.error("[{}]: {} occurred while release reservation for transaction with id: [{}] " +
                            "and wallet with id: [{}]. Error message: {}",
                             traceId, exceptionClass, transactionId, walletId, exceptionMessage);
                }
            }

            default -> {
                log.warn("[{}]: Received unexpected transaction payment type: [{}] for transaction with id: [{}]",
                        traceId, paymentType, transactionId);
            }
        }
    }

    private void failTransaction(
            Transaction transaction
    ) {
        transaction.failTransaction();

        UUID transactionId = transaction.getId();
        UUID operationId = transaction.getOperationId();

        PaymentType paymentType = transaction.getPaymentType();

        initTransactionRepository.remove(operationId);

        log.debug(">>>>> Success fail of [{}] transaction with id: [{}]", paymentType, transactionId);
    }

    private void failTransactionRateLimiterFallback(
            UUID transactionId,
            RequestNotPermitted exception
    ) {
        String action = "fail-transaction";

        String exceptionClass =  exception.getClass().getSimpleName();
        String exceptionMessage = exception.getMessage();

        String message = String.format(
                "%s occurred during fail transaction with id: [%s]. Exception message: %s",
                exceptionClass, transactionId, exceptionMessage);

        fallback.handleRateLimiterFallback(action, message, exception);
    }

    private Transaction getTransaction(
            UUID transactionId
    ) {
        return transactionRepository.findByIdWithLock(transactionId)
                .orElseThrow(() -> new EntityNotFoundException(
                        String.format("Transaction with id: [%s] not found", transactionId)));
    }

    @RateLimiter(
            name = "get-transactions-rate-limiter",
            fallbackMethod = "getTransactionsRateLimiterFallback"
    )
    public List<TransactionInfoResponseDto> getTransactions(
            UUID userId,
            UUID walletId,
            PaymentType type,
            TransactionStatus status,
            OffsetDateTime dateFrom,
            OffsetDateTime dateTo,
            Integer page,
            Integer size
    ) {
        final int defaultPage = page == null ? 0 : page;
        final int defaultSize = size == null ? 20 : size;

        PageRequest pageRequest = PageRequest.of(defaultPage, defaultSize);

        Specification<Transaction> spec = Specification
                .where(SpecificationFactory.getSpecFor("userId", userId))
                .and(SpecificationFactory.getSpecFor("walletId", walletId))
                .and(SpecificationFactory.getSpecFor("paymentType", type))
                .and(SpecificationFactory.getSpecFor("transactionStatus", status))
                .and(SpecificationFactory.getSpecGreaterOrEqualFor("createdAt", dateFrom))
                .and(SpecificationFactory.getSpecLessOrEqualFor("createdAt", dateTo));

        return transactionRepository.findAll(spec, pageRequest)
                .stream()
                .map(transactionMapper::toTransactionInfoResponseDto)
                .toList();
    }

    private List<TransactionInfoResponseDto> getTransactionsRateLimiterFallback(
            UUID userId,
            UUID walletId,
            PaymentType type,
            TransactionStatus status,
            OffsetDateTime dateFrom,
            OffsetDateTime dateTo,
            Integer page,
            Integer size,
            RequestNotPermitted exception
    ) {
        String action = "get-transactions";

        String exceptionClass =  exception.getClass().getSimpleName();
        String exceptionMessage = exception.getMessage();

        String message = String.format(
                "%s occurred during getting list of transaction info. Exception message: %s",
                exceptionClass, exceptionMessage);

        fallback.handleRateLimiterFallback(action, message, exception);

        return null;
    }
}