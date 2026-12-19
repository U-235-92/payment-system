package aq.project.it;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.FallbackAssert;
import aq.project._utils.entities.TransactionServiceEntities;
import aq.project.dto.InitTransactionRequestDto;
import aq.project.dto.PaymentType;
import aq.project.dto.WalletInfoResponseDto;
import aq.project.dto.WalletStatus;
import aq.project.exceptions.FallbackOperationException;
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
import java.util.UUID;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableWireMock(value = @ConfigureWireMock(name = "wallet-service", port = 18085))
public class InitTransferTransactionIT {

    @Container
    private static final KeycloakContainer KEYCLOAK_CONTAINER = Containers.KEYCLOAK_CONTAINER;

    @Container
    private static final PostgreSQLContainer POSTGRESQL_CONTAINER = Containers.POSTGRESQL_CONTAINER;

    @InjectWireMock("wallet-service")
    private WireMockServer walletServiceMock;

    @Autowired
    private TransactionService transactionService;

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
    public void successInitTransaction() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID targetWalletId = UUID.randomUUID();

        InitTransactionRequestDto initTransactionRequestDto = TransactionServiceEntities.getInitTransactionRequestDto();

        initTransactionRequestDto.setWalletId(walletId);
        initTransactionRequestDto.setTargetWalletId(targetWalletId);
        initTransactionRequestDto.setAmount(BigDecimal.valueOf(50.00));
        initTransactionRequestDto.setPaymentType(PaymentType.TRANSFER);

        WalletInfoResponseDto walletInfoResponseDto = TransactionServiceEntities.getWalletInfoResponseDto();

        walletInfoResponseDto.setUserId(UUID.randomUUID());
        walletInfoResponseDto.setWalletId(walletId);
        walletInfoResponseDto.setBalance(BigDecimal.valueOf(100.00));
        walletInfoResponseDto.setWalletStatus(WalletStatus.ACTIVE);

        String walletInfoEndpoint = "/api/v1/wallet/info/{id}".replace("{id}", walletId.toString());
        String targetWalletInfoEndpoint = "/api/v1/wallet/info/{id}".replace("{id}", targetWalletId.toString());

        walletServiceMock.stubFor(WireMock.get(walletInfoEndpoint)
                .willReturn(ResponseDefinitionBuilder.okForJson(walletInfoResponseDto)));

        walletServiceMock.stubFor(WireMock.get(targetWalletInfoEndpoint)
                .willReturn(ResponseDefinitionBuilder.okForJson(walletInfoResponseDto)));

        walletServiceMock.stubFor(WireMock.post("/api/v1/wallet/reservation/reserve")
                .willReturn(ResponseDefinitionBuilder.okForJson((UUID.randomUUID()))));

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> transactionService.initTransaction(initTransactionRequestDto));
    }

    @Test
    public void successInitTransactionOnWalletIsBlocked() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID targetWalletId = UUID.randomUUID();

        InitTransactionRequestDto initTransactionRequestDto = TransactionServiceEntities.getInitTransactionRequestDto();

        initTransactionRequestDto.setWalletId(walletId);
        initTransactionRequestDto.setTargetWalletId(targetWalletId);
        initTransactionRequestDto.setAmount(BigDecimal.valueOf(50.00));
        initTransactionRequestDto.setPaymentType(PaymentType.TRANSFER);

        WalletInfoResponseDto walletInfoResponseDto = TransactionServiceEntities.getWalletInfoResponseDto();

        walletInfoResponseDto.setUserId(UUID.randomUUID());
        walletInfoResponseDto.setWalletId(walletId);
        walletInfoResponseDto.setBalance(BigDecimal.valueOf(100.00));
        walletInfoResponseDto.setWalletStatus(WalletStatus.BLOCKED);

        String walletInfoEndpoint = "/api/v1/wallet/info/{id}".replace("{id}", walletId.toString());
        String targetWalletInfoEndpoint = "/api/v1/wallet/info/{id}".replace("{id}", targetWalletId.toString());

        walletServiceMock.stubFor(WireMock.get(walletInfoEndpoint)
                .willReturn(ResponseDefinitionBuilder.okForJson(walletInfoResponseDto)));

        walletServiceMock.stubFor(WireMock.get(targetWalletInfoEndpoint)
                .willReturn(ResponseDefinitionBuilder.okForJson(walletInfoResponseDto)));

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> transactionService.initTransaction(initTransactionRequestDto));
    }

    @Test
    public void successInitTransactionOWalletBalanceLessThanAmount() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID targetWalletId = UUID.randomUUID();

        InitTransactionRequestDto initTransactionRequestDto = TransactionServiceEntities.getInitTransactionRequestDto();

        initTransactionRequestDto.setWalletId(walletId);
        initTransactionRequestDto.setTargetWalletId(targetWalletId);
        initTransactionRequestDto.setAmount(BigDecimal.valueOf(80.00));
        initTransactionRequestDto.setPaymentType(PaymentType.TRANSFER);

        WalletInfoResponseDto walletInfoResponseDto = TransactionServiceEntities.getWalletInfoResponseDto();

        walletInfoResponseDto.setUserId(UUID.randomUUID());
        walletInfoResponseDto.setWalletId(walletId);
        walletInfoResponseDto.setBalance(BigDecimal.valueOf(50.00));
        walletInfoResponseDto.setWalletStatus(WalletStatus.ACTIVE);

        String walletInfoEndpoint = "/api/v1/wallet/info/{id}".replace("{id}", walletId.toString());
        String targetWalletInfoEndpoint = "/api/v1/wallet/info/{id}".replace("{id}", targetWalletId.toString());

        walletServiceMock.stubFor(WireMock.get(walletInfoEndpoint)
                .willReturn(ResponseDefinitionBuilder.okForJson(walletInfoResponseDto)));

        walletServiceMock.stubFor(WireMock.get(targetWalletInfoEndpoint)
                .willReturn(ResponseDefinitionBuilder.okForJson(walletInfoResponseDto)));

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> transactionService.initTransaction(initTransactionRequestDto));
    }

    @Test
    public void failureInitTransactionOnWalletInfo4xxResponse() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID targetWalletId = UUID.randomUUID();

        InitTransactionRequestDto initTransactionRequestDto = TransactionServiceEntities.getInitTransactionRequestDto();

        initTransactionRequestDto.setWalletId(walletId);
        initTransactionRequestDto.setTargetWalletId(targetWalletId);
        initTransactionRequestDto.setAmount(BigDecimal.valueOf(50.00));
        initTransactionRequestDto.setPaymentType(PaymentType.TRANSFER);

        String walletInfoEndpoint = "/api/v1/wallet/info/{id}".replace("{id}", walletId.toString());
        String targetWalletInfoEndpoint = "/api/v1/wallet/info/{id}".replace("{id}", targetWalletId.toString());

        String errorJson = objectMapper.writeValueAsString(TransactionServiceEntities.getProblemDetail());

        walletServiceMock.stubFor(WireMock.get(walletInfoEndpoint)
                .willReturn(WireMock.badRequest()
                        .withHeader("Content-Type", "application/json")
                        .withBody(errorJson)
                ));

        walletServiceMock.stubFor(WireMock.get(targetWalletInfoEndpoint)
                .willReturn(WireMock.badRequest()
                        .withHeader("Content-Type", "application/json")
                        .withBody(errorJson)
                ));

//        Act & Assert
        Assertions.assertThrows(FallbackOperationException.class,
                () -> transactionService.initTransaction(initTransactionRequestDto));
    }

    @Test
    public void failureInitTransactionOnWalletInfo5xxResponse() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID targetWalletId = UUID.randomUUID();

        InitTransactionRequestDto initTransactionRequestDto = TransactionServiceEntities.getInitTransactionRequestDto();

        initTransactionRequestDto.setWalletId(walletId);
        initTransactionRequestDto.setTargetWalletId(targetWalletId);
        initTransactionRequestDto.setAmount(BigDecimal.valueOf(50.00));
        initTransactionRequestDto.setPaymentType(PaymentType.TRANSFER);

        String walletInfoEndpoint = "/api/v1/wallet/info/{id}".replace("{id}", walletId.toString());
        String targetWalletInfoEndpoint = "/api/v1/wallet/info/{id}".replace("{id}", targetWalletId.toString());

        String errorJson = objectMapper.writeValueAsString(TransactionServiceEntities.getProblemDetail());

        walletServiceMock.stubFor(WireMock.get(walletInfoEndpoint)
                .willReturn(WireMock.serverError()
                        .withHeader("Content-Type", "application/json")
                        .withBody(errorJson)
                ));

        walletServiceMock.stubFor(WireMock.get(targetWalletInfoEndpoint)
                .willReturn(WireMock.serverError()
                        .withHeader("Content-Type", "application/json")
                        .withBody(errorJson)
                ));

//        Act & Assert
        Assertions.assertThrows(FallbackOperationException.class,
                () -> transactionService.initTransaction(initTransactionRequestDto));
    }

    @Test
    public void failureInitTransactionOnWalletReservation4xxResponse() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID targetWalletId = UUID.randomUUID();

        InitTransactionRequestDto initTransactionRequestDto = TransactionServiceEntities.getInitTransactionRequestDto();

        initTransactionRequestDto.setWalletId(walletId);
        initTransactionRequestDto.setTargetWalletId(targetWalletId);
        initTransactionRequestDto.setAmount(BigDecimal.valueOf(50.00));
        initTransactionRequestDto.setPaymentType(PaymentType.TRANSFER);

        WalletInfoResponseDto walletInfoResponseDto = TransactionServiceEntities.getWalletInfoResponseDto();

        walletInfoResponseDto.setUserId(UUID.randomUUID());
        walletInfoResponseDto.setWalletId(walletId);
        walletInfoResponseDto.setBalance(BigDecimal.valueOf(100.00));
        walletInfoResponseDto.setWalletStatus(WalletStatus.ACTIVE);

        String walletInfoEndpoint = "/api/v1/wallet/info/{id}".replace("{id}", walletId.toString());
        String targetWalletInfoEndpoint = "/api/v1/wallet/info/{id}".replace("{id}", targetWalletId.toString());

        String errorJson = objectMapper.writeValueAsString(TransactionServiceEntities.getProblemDetail());

        walletServiceMock.stubFor(WireMock.get(walletInfoEndpoint)
                .willReturn(ResponseDefinitionBuilder.okForJson(walletInfoResponseDto)));

        walletServiceMock.stubFor(WireMock.get(targetWalletInfoEndpoint)
                .willReturn(ResponseDefinitionBuilder.okForJson(walletInfoResponseDto)));

        walletServiceMock.stubFor(WireMock.post("/api/v1/wallet/reservation/reserve")
                .willReturn(WireMock.badRequest()
                        .withHeader("Content-Type", "application/json")
                        .withBody(errorJson)
                ));

//        Act & Assert
        Assertions.assertThrows(FallbackOperationException.class,
                () -> transactionService.initTransaction(initTransactionRequestDto));
    }

    @Test
    public void failureInitTransactionOnWalletReservation5xxResponse() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID targetWalletId = UUID.randomUUID();

        InitTransactionRequestDto initTransactionRequestDto = TransactionServiceEntities.getInitTransactionRequestDto();

        initTransactionRequestDto.setWalletId(walletId);
        initTransactionRequestDto.setTargetWalletId(targetWalletId);
        initTransactionRequestDto.setAmount(BigDecimal.valueOf(50.00));
        initTransactionRequestDto.setPaymentType(PaymentType.TRANSFER);

        WalletInfoResponseDto walletInfoResponseDto = TransactionServiceEntities.getWalletInfoResponseDto();

        walletInfoResponseDto.setUserId(UUID.randomUUID());
        walletInfoResponseDto.setWalletId(walletId);
        walletInfoResponseDto.setBalance(BigDecimal.valueOf(100.00));
        walletInfoResponseDto.setWalletStatus(WalletStatus.ACTIVE);

        String walletInfoEndpoint = "/api/v1/wallet/info/{id}".replace("{id}", walletId.toString());
        String targetWalletInfoEndpoint = "/api/v1/wallet/info/{id}".replace("{id}", targetWalletId.toString());

        String errorJson = objectMapper.writeValueAsString(TransactionServiceEntities.getProblemDetail());

        walletServiceMock.stubFor(WireMock.get(walletInfoEndpoint)
                .willReturn(ResponseDefinitionBuilder.okForJson(walletInfoResponseDto)));

        walletServiceMock.stubFor(WireMock.get(targetWalletInfoEndpoint)
                .willReturn(ResponseDefinitionBuilder.okForJson(walletInfoResponseDto)));

        walletServiceMock.stubFor(WireMock.post("/api/v1/wallet/reservation/reserve")
                .willReturn(WireMock.serverError()
                        .withHeader("Content-Type", "application/json")
                        .withBody(errorJson)
                ));

//        Act & Assert
        Assertions.assertThrows(FallbackOperationException.class,
                () -> transactionService.initTransaction(initTransactionRequestDto));
    }

    @Test
    public void failureInitTransactionOnInvalidRequestDto() {
//        Arrange
        InitTransactionRequestDto initTransactionRequestDto = TransactionServiceEntities.getInitTransactionRequestDto();

        initTransactionRequestDto.setWalletId(null);
        initTransactionRequestDto.setAmount(BigDecimal.valueOf(-50.00));
        initTransactionRequestDto.setTargetWalletId(null);
        initTransactionRequestDto.setTargetWalletConversionRate(null);
        initTransactionRequestDto.setPaymentType(PaymentType.TRANSFER);

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> transactionService.initTransaction(initTransactionRequestDto));
    }

    @Test
    public void failureOnRateLimitExceeded() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID targetWalletId = UUID.randomUUID();

        InitTransactionRequestDto initTransactionRequestDto = TransactionServiceEntities.getInitTransactionRequestDto();

        initTransactionRequestDto.setWalletId(walletId);
        initTransactionRequestDto.setTargetWalletId(targetWalletId);
        initTransactionRequestDto.setAmount(BigDecimal.valueOf(50.00));
        initTransactionRequestDto.setPaymentType(PaymentType.TRANSFER);

        WalletInfoResponseDto walletInfoResponseDto = TransactionServiceEntities.getWalletInfoResponseDto();

        walletInfoResponseDto.setUserId(UUID.randomUUID());
        walletInfoResponseDto.setWalletId(walletId);
        walletInfoResponseDto.setBalance(BigDecimal.valueOf(100.00));
        walletInfoResponseDto.setWalletStatus(WalletStatus.ACTIVE);

        String walletInfoEndpoint = "/api/v1/wallet/info/{id}".replace("{id}", walletId.toString());
        String targetWalletInfoEndpoint = "/api/v1/wallet/info/{id}".replace("{id}", targetWalletId.toString());

        walletServiceMock.stubFor(WireMock.get(walletInfoEndpoint)
                .willReturn(ResponseDefinitionBuilder.okForJson(walletInfoResponseDto)));

        walletServiceMock.stubFor(WireMock.get(targetWalletInfoEndpoint)
                .willReturn(ResponseDefinitionBuilder.okForJson(walletInfoResponseDto)));

        walletServiceMock.stubFor(WireMock.post("/api/v1/wallet/reservation/reserve")
                .willReturn(ResponseDefinitionBuilder.okForJson((UUID.randomUUID()))));

//        Act & Assert
        FallbackAssert.assertThrowsRateLimit(FallbackOperationException.class,
                () -> transactionService.initTransaction(initTransactionRequestDto));
    }
}