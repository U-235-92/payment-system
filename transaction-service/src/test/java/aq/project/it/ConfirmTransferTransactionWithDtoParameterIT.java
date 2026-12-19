package aq.project.it;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.FallbackAssert;
import aq.project._utils.entities.TransactionServiceEntities;
import aq.project.dto.ConfirmTransactionRequestDto;
import aq.project.dto.PaymentType;
import aq.project.entities.InitTransaction;
import aq.project.exceptions.EntityNotFoundException;
import aq.project.exceptions.FallbackOperationException;
import aq.project.exceptions.InsufficientAmountException;
import aq.project.exceptions.UnexpectedPaymentTypeException;
import aq.project.repositories.InitTransactionRepository;
import aq.project.repositories.TransactionRepository;
import aq.project.services.TransactionService;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.client.WireMock;
import dasniko.testcontainers.keycloak.KeycloakContainer;
import jakarta.validation.ConstraintViolationException;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableWireMock(value = @ConfigureWireMock(name = "wallet-service", port = 18085))
public class ConfirmTransferTransactionWithDtoParameterIT {

    @Container
    private static final KeycloakContainer KEYCLOAK_CONTAINER = Containers.KEYCLOAK_CONTAINER;

    @Container
    private static final PostgreSQLContainer POSTGRESQL_CONTAINER = Containers.POSTGRESQL_CONTAINER;

    @InjectWireMock("wallet-service")
    private WireMockServer walletServiceMock;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private InitTransactionRepository initTransactionRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @DynamicPropertySource
    static void setUpConfigurationProperties(DynamicPropertyRegistry registry) {
        ContainerPropertiesConfigurer
                .registerApplicationContextKeycloakContainerProperties(registry, KEYCLOAK_CONTAINER);

        ContainerPropertiesConfigurer
                .registerApplicationContextPostgresqlContainerProperties(registry, POSTGRESQL_CONTAINER);

        registry.add("app.service.wallet-service.uri", () -> "http://localhost:18085");
    }

    @Test
    public void successConfirmTransaction() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID targetWalletId = UUID.randomUUID();
        UUID operationId = UUID.randomUUID();

        InitTransaction initTransaction = TransactionServiceEntities.getInitTransaction();

        initTransaction.setId(operationId);
        initTransaction.setWalletId(walletId);

        initTransactionRepository.put(initTransaction);

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto();

        confirmTransactionRequestDto.setOperationId(operationId);
        confirmTransactionRequestDto.setWalletId(walletId);
        confirmTransactionRequestDto.setTargetWalletId(targetWalletId);
        confirmTransactionRequestDto.setAmount(BigDecimal.valueOf(50.00));
        confirmTransactionRequestDto.setPaymentType(PaymentType.TRANSFER);

        String transferWalletEndpoint = "/api/v1/wallet/transfer";

        walletServiceMock.stubFor(WireMock.post(transferWalletEndpoint)
                .willReturn(ResponseDefinitionBuilder.okForJson(List.of(walletId.toString(), targetWalletId.toString()))));

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> transactionService.confirmTransaction(confirmTransactionRequestDto));
    }

    @Test
    public void successOnDuplicateRequest() throws InterruptedException {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID operationId = UUID.randomUUID();
        UUID transactionId = UUID.randomUUID();

        InitTransaction initTransaction = TransactionServiceEntities.getInitTransaction();

        initTransaction.setId(operationId);
        initTransaction.setTransactionId(transactionId);
        initTransaction.setWalletId(walletId);
        initTransaction.setPaymentType(PaymentType.TRANSFER);

        initTransactionRepository.put(initTransaction);

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto();

        confirmTransactionRequestDto.setOperationId(operationId);
        confirmTransactionRequestDto.setWalletId(walletId);
        confirmTransactionRequestDto.setTargetWalletId(null);
        confirmTransactionRequestDto.setTargetWalletConversionRate(null);
        confirmTransactionRequestDto.setAmount(BigDecimal.valueOf(50.00));
        confirmTransactionRequestDto.setPaymentType(PaymentType.TRANSFER);

        walletServiceMock.stubFor(WireMock.post("/api/v1/wallet/transfer")
                .willReturn(ResponseDefinitionBuilder.okForJson(List.of(UUID.randomUUID(), UUID.randomUUID()))));

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> transactionService.confirmTransaction(confirmTransactionRequestDto));

        Assertions.assertDoesNotThrow(() -> transactionRepository.findById(transactionId).get().isPending());

        Thread.sleep(10000);

        Assertions.assertThrows(EntityNotFoundException.class,
                () -> transactionService.confirmTransaction(confirmTransactionRequestDto));

        Assertions.assertDoesNotThrow(() -> transactionRepository.findById(transactionId).get().isComplete());
    }

    @Test
    public void failureOnUnexpectedPaymentType() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID operationId = UUID.randomUUID();

        InitTransaction initTransaction = TransactionServiceEntities.getInitTransaction();

        initTransaction.setId(operationId);
        initTransaction.setWalletId(walletId);
        initTransaction.setPaymentType(PaymentType.TRANSFER);

        initTransactionRepository.put(initTransaction);

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto();

        confirmTransactionRequestDto.setOperationId(operationId);
        confirmTransactionRequestDto.setWalletId(walletId);
        confirmTransactionRequestDto.setTargetWalletId(null);
        confirmTransactionRequestDto.setTargetWalletConversionRate(null);
        confirmTransactionRequestDto.setAmount(BigDecimal.valueOf(50.00));
        confirmTransactionRequestDto.setPaymentType(PaymentType.DEPOSIT);

//        Act & Assert
        Assertions.assertThrows(UnexpectedPaymentTypeException.class,
                () -> transactionService.confirmTransaction(confirmTransactionRequestDto));
    }

    @Test
    public void failureOnInitTransactionNotFound() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID targetWalletId = UUID.randomUUID();
        UUID operationId = UUID.randomUUID();

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto();

        confirmTransactionRequestDto.setOperationId(operationId);
        confirmTransactionRequestDto.setWalletId(walletId);
        confirmTransactionRequestDto.setTargetWalletId(targetWalletId);
        confirmTransactionRequestDto.setAmount(BigDecimal.valueOf(50.00));
        confirmTransactionRequestDto.setPaymentType(PaymentType.TRANSFER);

        String transferWalletEndpoint = "/api/v1/wallet/transfer";

        walletServiceMock.stubFor(WireMock.post(transferWalletEndpoint)
                .willReturn(ResponseDefinitionBuilder.okForJson(List.of(walletId.toString(), targetWalletId.toString()))));

//        Act & Assert
        Assertions.assertThrows(EntityNotFoundException.class,
                () -> transactionService.confirmTransaction(confirmTransactionRequestDto));
    }

    @Test
    public void failureOnUnsufficientFunds() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID targetWalletId = UUID.randomUUID();
        UUID operationId = UUID.randomUUID();

        InitTransaction initTransaction = TransactionServiceEntities.getInitTransaction();

        initTransaction.setId(operationId);
        initTransaction.setWalletId(walletId);
        initTransaction.setAmount(BigDecimal.valueOf(50.00));

        initTransactionRepository.put(initTransaction);

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto();

        confirmTransactionRequestDto.setOperationId(operationId);
        confirmTransactionRequestDto.setWalletId(walletId);
        confirmTransactionRequestDto.setTargetWalletId(targetWalletId);
        confirmTransactionRequestDto.setAmount(BigDecimal.valueOf(80.00));
        confirmTransactionRequestDto.setPaymentType(PaymentType.TRANSFER);

        String transferWalletEndpoint = "/api/v1/wallet/transfer";

        walletServiceMock.stubFor(WireMock.post(transferWalletEndpoint)
                .willReturn(ResponseDefinitionBuilder.okForJson(List.of(walletId.toString(), targetWalletId.toString()))));

//        Act & Assert
        Assertions.assertThrows(InsufficientAmountException.class,
                () -> transactionService.confirmTransaction(confirmTransactionRequestDto));
    }

    @Test
    public void failureOnWalletService4xxResponse() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID targetWalletId = UUID.randomUUID();
        UUID operationId = UUID.randomUUID();

        InitTransaction initTransaction = TransactionServiceEntities.getInitTransaction();

        initTransaction.setId(operationId);
        initTransaction.setWalletId(walletId);

        initTransactionRepository.put(initTransaction);

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto();

        confirmTransactionRequestDto.setOperationId(operationId);
        confirmTransactionRequestDto.setWalletId(walletId);
        confirmTransactionRequestDto.setTargetWalletId(targetWalletId);
        confirmTransactionRequestDto.setAmount(BigDecimal.valueOf(50.00));
        confirmTransactionRequestDto.setPaymentType(PaymentType.TRANSFER);

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> transactionService.confirmTransaction(confirmTransactionRequestDto));
    }

    @Test
    public void failureOnWalletService5xxResponse() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID targetWalletId = UUID.randomUUID();
        UUID operationId = UUID.randomUUID();

        InitTransaction initTransaction = TransactionServiceEntities.getInitTransaction();

        initTransaction.setId(operationId);
        initTransaction.setWalletId(walletId);

        initTransactionRepository.put(initTransaction);

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto();

        confirmTransactionRequestDto.setOperationId(operationId);
        confirmTransactionRequestDto.setWalletId(walletId);
        confirmTransactionRequestDto.setTargetWalletId(targetWalletId);
        confirmTransactionRequestDto.setAmount(BigDecimal.valueOf(50.00));
        confirmTransactionRequestDto.setPaymentType(PaymentType.TRANSFER);

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> transactionService.confirmTransaction(confirmTransactionRequestDto));
    }

    @Test
    public void failureOnInvalidRequestDto() {
//        Arrange
        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto();

        confirmTransactionRequestDto.setWalletId(null);
        confirmTransactionRequestDto.setTargetWalletId(null);
        confirmTransactionRequestDto.setTargetWalletConversionRate(null);
        confirmTransactionRequestDto.setAmount(BigDecimal.valueOf(-50.00));
        confirmTransactionRequestDto.setPaymentType(PaymentType.TRANSFER);

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> transactionService.confirmTransaction(confirmTransactionRequestDto));
    }

    @Test
    public void failureOnRateLimitExceeded() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID targetWalletId = UUID.randomUUID();

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto();

        confirmTransactionRequestDto.setOperationId(UUID.randomUUID());
        confirmTransactionRequestDto.setWalletId(walletId);
        confirmTransactionRequestDto.setTargetWalletId(targetWalletId);
        confirmTransactionRequestDto.setAmount(BigDecimal.valueOf(50.00));
        confirmTransactionRequestDto.setPaymentType(PaymentType.TRANSFER);

//        Act & Assert
        FallbackAssert.assertThrowsRateLimit(FallbackOperationException.class,
                () -> transactionService.confirmTransaction(confirmTransactionRequestDto));
    }
}