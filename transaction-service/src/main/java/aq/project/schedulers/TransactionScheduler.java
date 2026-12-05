package aq.project.schedulers;

import aq.project.dto.PaymentType;
import aq.project.dto.TransactionStatus;
import aq.project.entities.Transaction;
import aq.project.kafka.TransactionEventKafkaProducer;
import aq.project.repositories.InitTransactionRepository;
import aq.project.repositories.TransactionRepository;
import aq.project.services.TransactionService;
import aq.project.services.WalletService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransactionScheduler {

    private final TransactionRepository transactionRepository;

    private final InitTransactionRepository initTransactionRepository;

    private final WalletService walletService;

    private final TransactionService transactionService;

    private final TransactionEventKafkaProducer transactionEventKafkaProducer;

    @Scheduled(
            fixedDelayString = "${app.scheduler.pending-transaction-scheduler}",
            timeUnit = TimeUnit.SECONDS
    )
    public void schedulePendingTransaction() {
        List<Transaction> pendingTransactionList = transactionRepository.findAllByStatus(TransactionStatus.PENDING);

        for(Transaction pendingTransaction : pendingTransactionList) {
            UUID transactionId = pendingTransaction.getId();
            
            PaymentType paymentType = pendingTransaction.getPaymentType();

            switch (paymentType) {
                case DEPOSIT, WITHDRAWAL -> {
                    log.debug(">>>>> Attempt to publish [{}] transaction event with transaction id: [{}] into [Kafka]",
                            paymentType, transactionId);

                    try {
                        transactionEventKafkaProducer.publishTransactionEvent(pendingTransaction);
                        
                        pendingTransaction.processingTransaction();
                    } catch (Exception e) {
                        String exceptionClass = e.getClass().getSimpleName();
                        String exceptionMessage = e.getMessage();
                        
                        log.error("{} while publishing transaction event with transaction id: [{}] into [Kafka]. " +
                                        "Exception message: {}", 
                                exceptionClass, transactionId, exceptionMessage);
                    }
                }

                case TRANSFER -> {
                    log.debug(">>>>> Attempt to send [TRANSFER] transaction with transaction id: [{}] into [wallet-service]",
                            transactionId);

                    try {
                        walletService.transferWallet(pendingTransaction);

                        transactionService.completeTransaction(pendingTransaction);

                        initTransactionRepository.remove(pendingTransaction.getOperationId());
                    } catch (Exception e) {
                        String exceptionClass = e.getClass().getSimpleName();
                        String exceptionMessage = e.getMessage();

                        log.error("{} while process [TRANSFER] transaction with transaction id: [{}]. Exception message: {}",
                                exceptionClass, transactionId, exceptionMessage);
                    }
                }
            }
        }
    }
}