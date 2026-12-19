package aq.project.it;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.FallbackAssert;
import aq.project._utils.entities.TransactionServiceEntities;
import aq.project.dto.PaymentType;
import aq.project.dto.TransactionStatus;
import aq.project.entities.Transaction;
import aq.project.exceptions.EntityNotFoundException;
import aq.project.exceptions.FallbackOperationException;
import aq.project.exceptions.InvalidTransactionStatusException;
import aq.project.repositories.TransactionRepository;
import aq.project.services.TransactionService;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import dasniko.testcontainers.keycloak.KeycloakContainer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableWireMock(value = @ConfigureWireMock(name = "wallet-service", port = 18085))
public class FailWithdrawalTransactionIT {

    @Container
    private static final KeycloakContainer KEYCLOAK_CONTAINER = Containers.KEYCLOAK_CONTAINER;

    @Container
    private static final PostgreSQLContainer POSTGRESQL_CONTAINER = Containers.POSTGRESQL_CONTAINER;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private ObjectMapper objectMapper;

    @InjectWireMock("wallet-service")
    private WireMockServer walletServiceMock;

    @DynamicPropertySource
    static void setUpConfigurationProperties(DynamicPropertyRegistry registry) {
        ContainerPropertiesConfigurer
                .registerApplicationContextKeycloakContainerProperties(registry, KEYCLOAK_CONTAINER);

        ContainerPropertiesConfigurer
                .registerApplicationContextPostgresqlContainerProperties(registry, POSTGRESQL_CONTAINER);

        registry.add("app.service.wallet-service.uri", () -> "http://localhost:18085");
    }

    @Test
    public void successFailTransaction() {
//        Arrange
        Transaction newTransaction = TransactionServiceEntities.getTransaction();

        newTransaction.setTransactionStatus(TransactionStatus.PROCESSING);
        newTransaction.setPaymentType(PaymentType.WITHDRAWAL);

        UUID transactionId = transactionRepository.save(newTransaction).getId();
        UUID operationId = newTransaction.getOperationId();

        walletServiceMock.stubFor(WireMock.post("/api/v1/wallet/reservation/release")
                .willReturn(WireMock.ok(operationId.toString())));

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> transactionService.failTransaction(transactionId));

        Transaction savedTransaction = transactionRepository.findById(transactionId).get();

        Assertions.assertEquals(TransactionStatus.FAILED, savedTransaction.getTransactionStatus());
    }

    @Test
    public void successOnReleaseReservationErrorOccurred() {
//        Arrange
        Transaction newTransaction = TransactionServiceEntities.getTransaction();

        newTransaction.setTransactionStatus(TransactionStatus.PROCESSING);
        newTransaction.setPaymentType(PaymentType.WITHDRAWAL);

        UUID transactionId = transactionRepository.save(newTransaction).getId();

        String errorJson = objectMapper.writeValueAsString(TransactionServiceEntities.getProblemDetail());

        walletServiceMock.stubFor(WireMock.post("/api/v1/wallet/reservation/release")
                .willReturn(WireMock.badRequest()
                        .withHeader("Content-Type", "application/json")
                        .withBody(errorJson)
                ));

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> transactionService.failTransaction(transactionId));

        Transaction savedTransaction = transactionRepository.findById(transactionId).get();

        Assertions.assertEquals(TransactionStatus.FAILED, savedTransaction.getTransactionStatus());
    }

    @Test
    public void successOnTransactionIsNotProcessing() {
//        Arrange
        Transaction newTransaction = TransactionServiceEntities.getTransaction();

        newTransaction.setTransactionStatus(TransactionStatus.COMPLETED);
        newTransaction.setPaymentType(PaymentType.WITHDRAWAL);

        UUID transactionId = transactionRepository.save(newTransaction).getId();

//        Act & Assert
        Assertions.assertThrows(InvalidTransactionStatusException.class,
                () -> transactionService.failTransaction(transactionId));
    }

    @Test
    public void successOnTransactionIsTransfer() {
//        Arrange
        Transaction newTransaction = TransactionServiceEntities.getTransaction();

        newTransaction.setTransactionStatus(TransactionStatus.PROCESSING);
        newTransaction.setPaymentType(PaymentType.TRANSFER);

        UUID transactionId = transactionRepository.save(newTransaction).getId();

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> transactionService.failTransaction(transactionId));
    }

    @Test
    public void failureOnTransactionNotFound() {
//        Arrange
        UUID transactionId = UUID.randomUUID();

//        Act & Assert
        Assertions.assertThrows(EntityNotFoundException.class,
                () -> transactionService.failTransaction(transactionId));
    }

    @Test
    public void failureOnRateLimiterExceeded() {
//        Arrange
        Transaction newTransaction = TransactionServiceEntities.getTransaction();

        newTransaction.setTransactionStatus(TransactionStatus.PROCESSING);
        newTransaction.setPaymentType(PaymentType.WITHDRAWAL);

        UUID transactionId = transactionRepository.save(newTransaction).getId();
        UUID operationId = newTransaction.getOperationId();

        walletServiceMock.stubFor(WireMock.post("/api/v1/wallet/reservation/release")
                .willReturn(WireMock.ok(operationId.toString())));

//        Act & Assert
        FallbackAssert.assertThrowsRateLimit(FallbackOperationException.class,
                () -> transactionService.failTransaction(transactionId));
    }
}