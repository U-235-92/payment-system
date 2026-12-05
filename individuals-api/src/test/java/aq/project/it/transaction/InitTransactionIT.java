package aq.project.it.transaction;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.FallbackAssert;
import aq.project._utils.entities.CurrencyRateServiceEntities;
import aq.project._utils.entities.TransactionServiceEntities;
import aq.project.dto.InitTransactionRequestDto;
import aq.project.dto.InitTransactionResponseDto;
import aq.project.dto.PaymentType;
import aq.project.dto.RateResponseDto;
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
import org.springframework.web.client.HttpServerErrorException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import java.math.BigDecimal;
import java.util.UUID;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@EnableWireMock(value = {
        @ConfigureWireMock(name = "wallet-service", port = 18085),
        @ConfigureWireMock(name = "currency-rate-service", port = 18086),
        @ConfigureWireMock(name = "transaction-service", port = 18087)
})
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class InitTransactionIT {

    private static final String PATH_GET_WALLET_CURRENCY = "/api/v1/wallet/currency/{id}";

    private static final String PATH_GET_CURRENCY_RATE = "/api/v1/currency-rate/get-rate";

    private static final String PATH_INIT_TRANSACTION = "/api/v1/transaction/init";

    @Container
    private static final KeycloakContainer KEYCLOAK_CONTAINER = Containers.KEYCLOAK_CONTAINER;

    @InjectWireMock("wallet-service")
    private WireMockServer walletServiceMock;

    @InjectWireMock("currency-rate-service")
    private WireMockServer currencyRateServiceMock;

    @InjectWireMock("transaction-service")
    private WireMockServer transactionServiceMock;

    @Autowired
    private TransactionService transactionService;

    @DynamicPropertySource
    static void setUpContainerProperties(DynamicPropertyRegistry registry) {
        ContainerPropertiesConfigurer
                .registerApplicationContextKeycloakContainerProperties(registry, KEYCLOAK_CONTAINER);

        registry.add("application.wallet-service.uri", () -> "http://localhost:18085");

        registry.add("application.currency-rate-service.uri", () -> "http://localhost:18086");

        registry.add("application.transaction-service.uri", () -> "http://localhost:18087");
    }

    @Test
    public void successInitTransaction() {
//        Arrange
        UUID walletId = UUID.randomUUID();

        String currencyCode = "USD";

        BigDecimal amount = BigDecimal.valueOf(85);

        PaymentType paymentType = PaymentType.DEPOSIT;

        InitTransactionRequestDto initTransactionRequestDto = TransactionServiceEntities
                .getInitTransactionRequestDto(walletId, currencyCode, amount, paymentType);

        InitTransactionResponseDto initTransactionResponseDto = TransactionServiceEntities
                .getInitTransactionResponseDto(walletId, currencyCode, amount);

        RateResponseDto rateResponseDto = CurrencyRateServiceEntities
                .getRateResponseDto(currencyCode, currencyCode);

        String pathGetWalletCurrency = getPathWalletCurrency(walletId);
        String pathCurrencyRate = getPathCurrencyRate(currencyCode, currencyCode);

        walletServiceMock.stubFor(WireMock.get(pathGetWalletCurrency)
                .willReturn(WireMock.ok(currencyCode)));

        currencyRateServiceMock.stubFor(WireMock.get(pathCurrencyRate)
                .willReturn(ResponseDefinitionBuilder.okForJson(rateResponseDto)));

        transactionServiceMock.stubFor(WireMock.post(PATH_INIT_TRANSACTION)
                .willReturn(ResponseDefinitionBuilder.okForJson(initTransactionResponseDto)));

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> transactionService
                .initTransaction(paymentType, initTransactionRequestDto).block());
    }

    @Test
    public void failureOnWalletServiceErrorCodeResponse() {
//        Arrange
        UUID walletId = UUID.randomUUID();

        String currencyCode = "USD";

        BigDecimal amount = BigDecimal.valueOf(85);

        PaymentType paymentType = PaymentType.DEPOSIT;

        InitTransactionRequestDto initTransactionRequestDto = TransactionServiceEntities
                .getInitTransactionRequestDto(walletId, currencyCode, amount, paymentType);

        String pathGetWalletCurrency = getPathWalletCurrency(walletId);

//        Returns 5xx code response
        walletServiceMock.stubFor(WireMock.get(pathGetWalletCurrency)
                .willReturn(WireMock.serverError()));

//        Act & Assert
        Assertions.assertThrows(HttpServerErrorException.class,
                () -> transactionService.initTransaction(paymentType, initTransactionRequestDto).block());
    }

    @Test
    public void failureOnCurrencyRateServiceErrorCodeResponse() {
//        Arrange
        UUID walletId = UUID.randomUUID();

        String currencyCode = "USD";

        BigDecimal amount = BigDecimal.valueOf(85);

        PaymentType paymentType = PaymentType.DEPOSIT;

        InitTransactionRequestDto initTransactionRequestDto = TransactionServiceEntities
                .getInitTransactionRequestDto(walletId, currencyCode, amount, paymentType);

        String pathGetWalletCurrency = getPathWalletCurrency(walletId);
        String pathCurrencyRate = getPathCurrencyRate(currencyCode, currencyCode);

        walletServiceMock.stubFor(WireMock.get(pathGetWalletCurrency)
                .willReturn(WireMock.ok(currencyCode)));

        currencyRateServiceMock.stubFor(WireMock.get(pathCurrencyRate)
                .willReturn(WireMock.serverError()));

//        Act & Assert
        Assertions.assertThrows(HttpServerErrorException.class,
                () -> transactionService.initTransaction(paymentType, initTransactionRequestDto).block());
    }

    @Test
    public void failureOnTransactionServiceErrorCodeResponse() {
//        Arrange
        UUID walletId = UUID.randomUUID();

        String currencyCode = "USD";

        BigDecimal amount = BigDecimal.valueOf(85);

        PaymentType paymentType = PaymentType.DEPOSIT;

        InitTransactionRequestDto initTransactionRequestDto = TransactionServiceEntities
                .getInitTransactionRequestDto(walletId, currencyCode, amount, paymentType);

        RateResponseDto rateResponseDto = CurrencyRateServiceEntities
                .getRateResponseDto(currencyCode, currencyCode);

        String pathGetWalletCurrency = getPathWalletCurrency(walletId);
        String pathCurrencyRate = getPathCurrencyRate(currencyCode, currencyCode);

        walletServiceMock.stubFor(WireMock.get(pathGetWalletCurrency)
                .willReturn(WireMock.ok(currencyCode)));

        currencyRateServiceMock.stubFor(WireMock.get(pathCurrencyRate)
                .willReturn(ResponseDefinitionBuilder.okForJson(rateResponseDto)));

        transactionServiceMock.stubFor(WireMock.post(PATH_INIT_TRANSACTION)
                .willReturn(WireMock.serverError()));

//        Act & Assert
        Assertions.assertThrows(HttpServerErrorException.class,
                () -> transactionService.initTransaction(paymentType, initTransactionRequestDto).block());
    }

    @Test
    public void failureOnInvalidDto() {
//        Arrange
        PaymentType paymentType = PaymentType.DEPOSIT;

        InitTransactionRequestDto initTransactionRequestDto = TransactionServiceEntities
                .getInitTransactionRequestDto();
        initTransactionRequestDto.setPaymentType(paymentType);
        initTransactionRequestDto.setCurrencyCode("WRONG");
        initTransactionRequestDto.setWalletId(null);
        initTransactionRequestDto.setAmount(BigDecimal.valueOf(-100500.00));

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> transactionService.initTransaction(paymentType, initTransactionRequestDto).block());
    }

    @Test
    public void failOnRateLimitExceeded() {
//        Arrange
        UUID walletId = UUID.randomUUID();

        String currencyCode = "USD";

        BigDecimal amount = BigDecimal.valueOf(85);

        PaymentType paymentType = PaymentType.DEPOSIT;

        InitTransactionRequestDto initTransactionRequestDto = TransactionServiceEntities
                .getInitTransactionRequestDto(walletId, currencyCode, amount, paymentType);

        String pathGetWalletCurrency = getPathWalletCurrency(walletId);
        String pathCurrencyRate = getPathCurrencyRate(currencyCode, currencyCode);

        walletServiceMock.stubFor(WireMock.get(pathGetWalletCurrency)
                .willReturn(WireMock.ok(currencyCode)));

        currencyRateServiceMock.stubFor(WireMock.get(pathCurrencyRate)
                .willReturn(WireMock.ok(currencyCode)));

        transactionServiceMock.stubFor(WireMock.post(PATH_INIT_TRANSACTION)
                .willReturn(WireMock.ok(currencyCode)));

//        Act & Assert
        FallbackAssert.assertThrowsRateLimit(FallbackOperationException.class,
                () -> transactionService.initTransaction(paymentType, initTransactionRequestDto).block());
    }

    @Test
    public void failOnRetryExceeded() {
//        Arrange
        UUID walletId = UUID.randomUUID();

        String currencyCode = "USD";

        BigDecimal amount = BigDecimal.valueOf(85);

        PaymentType paymentType = PaymentType.DEPOSIT;

        InitTransactionRequestDto initTransactionRequestDto = TransactionServiceEntities
                .getInitTransactionRequestDto(walletId, currencyCode, amount, paymentType);

        RateResponseDto rateResponseDto = CurrencyRateServiceEntities
                .getRateResponseDto(currencyCode, currencyCode);

        String pathGetWalletCurrency = getPathWalletCurrency(walletId);
        String pathCurrencyRate = getPathCurrencyRate(currencyCode, currencyCode);

        walletServiceMock.stubFor(WireMock.get(pathGetWalletCurrency)
                .willReturn(WireMock.ok(currencyCode)));

        currencyRateServiceMock.stubFor(WireMock.get(pathCurrencyRate)
                .willReturn(ResponseDefinitionBuilder.okForJson(rateResponseDto)));

        transactionServiceMock.stubFor(WireMock.post(PATH_INIT_TRANSACTION)
                .willReturn(WireMock.serverError()));

//        Act & Assert
        FallbackAssert.assertThrowsRetryLimit(FallbackOperationException.class,
                () -> transactionService.initTransaction(paymentType, initTransactionRequestDto).block());
    }

    private String getPathWalletCurrency(UUID walletId) {
        return PATH_GET_WALLET_CURRENCY.replace("{id}", walletId.toString());
    }

    private String getPathCurrencyRate(String sourceCurrencyCode, String targetCurrencyCode) {
        return String.format("%s?from=%s&to=%s", PATH_GET_CURRENCY_RATE, sourceCurrencyCode, targetCurrencyCode);
    }
}