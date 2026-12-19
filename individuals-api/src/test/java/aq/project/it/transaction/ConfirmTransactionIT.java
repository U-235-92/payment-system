package aq.project.it.transaction;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.FallbackAssert;
import aq.project._utils.entities.CurrencyRateServiceEntities;
import aq.project._utils.entities.PaymentServiceEntities;
import aq.project._utils.entities.TransactionServiceEntities;
import aq.project.dto.ConfirmTransactionRequestDto;
import aq.project.dto.CreatePaymentResponseDto;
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
        @ConfigureWireMock(name = "transaction-service", port = 18087),
        @ConfigureWireMock(name = "payment-service", port = 18088)
})
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ConfirmTransactionIT {

    private static final String PATH_GET_WALLET_CURRENCY = "/api/v1/wallet/currency/{id}";

    private static final String PATH_GET_CURRENCY_RATE = "/api/v1/currency-rate/get-rate";

    private static final String PATH_CONFIRM_TRANSACTION = "/api/v1/transaction/confirm";

    private static final String PATH_FAIL_TRANSACTION = "/api/v1/transaction/{id}/fail";

    private static final String PATH_CREATE_PAYMENT = "/api/v1/payment/create-payment";

    @Container
    private static final KeycloakContainer KEYCLOAK_CONTAINER = Containers.KEYCLOAK_CONTAINER;

    @InjectWireMock("wallet-service")
    private WireMockServer walletServiceMock;

    @InjectWireMock("currency-rate-service")
    private WireMockServer currencyRateServiceMock;

    @InjectWireMock("transaction-service")
    private WireMockServer transactionServiceMock;

    @InjectWireMock("payment-service")
    private WireMockServer paymentServiceMock;

    @Autowired
    private TransactionService transactionService;

    @DynamicPropertySource
    static void setUpContainerProperties(DynamicPropertyRegistry registry) {
        ContainerPropertiesConfigurer
                .registerApplicationContextKeycloakContainerProperties(registry, KEYCLOAK_CONTAINER);

        registry.add("application.wallet-service.uri", () -> "http://localhost:18085");

        registry.add("application.currency-rate-service.uri", () -> "http://localhost:18086");

        registry.add("application.transaction-service.uri", () -> "http://localhost:18087");

        registry.add("application.payment-service.uri", () -> "http://localhost:18088");
    }

    @Test
    public void successConfirmTransaction() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID transactionId = UUID.randomUUID();

        String currencyCode = "USD";

        BigDecimal amount = BigDecimal.valueOf(85);

        PaymentType paymentType = PaymentType.DEPOSIT;

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto(walletId, currencyCode, amount, paymentType);

        RateResponseDto rateResponseDto = CurrencyRateServiceEntities
                .getRateResponseDto(currencyCode, currencyCode);

        CreatePaymentResponseDto createPaymentResponseDto = PaymentServiceEntities.getCreatePaymentResponseDto();
        createPaymentResponseDto.setTransactionId(transactionId);

        String pathGetWalletCurrency = getPathWalletCurrency(walletId);
        String pathCurrencyRate = getPathCurrencyRate(currencyCode, currencyCode);

        walletServiceMock.stubFor(WireMock.get(pathGetWalletCurrency)
                .willReturn(WireMock.ok(currencyCode)));

        currencyRateServiceMock.stubFor(WireMock.get(pathCurrencyRate)
                .willReturn(ResponseDefinitionBuilder.okForJson(rateResponseDto)));

        transactionServiceMock.stubFor(WireMock.post(PATH_CONFIRM_TRANSACTION)
                .willReturn(ResponseDefinitionBuilder.okForJson(transactionId)));

        paymentServiceMock.stubFor(WireMock.post(PATH_CREATE_PAYMENT)
                .willReturn(ResponseDefinitionBuilder.okForJson(createPaymentResponseDto)));

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> transactionService
                .confirmTransaction(paymentType, confirmTransactionRequestDto).block());
    }

    @Test
    public void failureOnWalletServiceErrorCodeResponse() {
//        Arrange
        UUID walletId = UUID.randomUUID();

        String currencyCode = "USD";

        BigDecimal amount = BigDecimal.valueOf(85);

        PaymentType paymentType = PaymentType.DEPOSIT;

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto(walletId, currencyCode, amount, paymentType);

        String pathGetWalletCurrency = getPathWalletCurrency(walletId);

        walletServiceMock.stubFor(WireMock.get(pathGetWalletCurrency)
                .willReturn(WireMock.serverError()));

//        Act & Assert
        Assertions.assertThrows(HttpServerErrorException.class,
                () -> transactionService.confirmTransaction(paymentType, confirmTransactionRequestDto).block());
    }

    @Test
    public void failureOnCurrencyRateServiceErrorCodeResponse() {
//        Arrange
        UUID walletId = UUID.randomUUID();

        String currencyCode = "USD";

        BigDecimal amount = BigDecimal.valueOf(85);

        PaymentType paymentType = PaymentType.DEPOSIT;

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto(walletId, currencyCode, amount, paymentType);

        String pathGetWalletCurrency = getPathWalletCurrency(walletId);
        String pathCurrencyRate = getPathCurrencyRate(currencyCode, currencyCode);

        walletServiceMock.stubFor(WireMock.get(pathGetWalletCurrency)
                .willReturn(WireMock.ok(currencyCode)));

        currencyRateServiceMock.stubFor(WireMock.get(pathCurrencyRate)
                .willReturn(WireMock.serverError()));

//        Act & Assert
        Assertions.assertThrows(HttpServerErrorException.class,
                () -> transactionService.confirmTransaction(paymentType, confirmTransactionRequestDto).block());
    }

    @Test
    public void failureOnTransactionServiceErrorCodeResponse() {
//        Arrange
        UUID walletId = UUID.randomUUID();

        String currencyCode = "USD";

        BigDecimal amount = BigDecimal.valueOf(85);

        PaymentType paymentType = PaymentType.DEPOSIT;

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto(walletId, currencyCode, amount, paymentType);

        RateResponseDto rateResponseDto = CurrencyRateServiceEntities
                .getRateResponseDto(currencyCode, currencyCode);

        String pathGetWalletCurrency = getPathWalletCurrency(walletId);
        String pathCurrencyRate = getPathCurrencyRate(currencyCode, currencyCode);

        walletServiceMock.stubFor(WireMock.get(pathGetWalletCurrency)
                .willReturn(WireMock.ok(currencyCode)));

        currencyRateServiceMock.stubFor(WireMock.get(pathCurrencyRate)
                .willReturn(ResponseDefinitionBuilder.okForJson(rateResponseDto)));

        transactionServiceMock.stubFor(WireMock.post(PATH_CONFIRM_TRANSACTION)
                .willReturn(WireMock.serverError()));

//        Act & Assert
        Assertions.assertThrows(HttpServerErrorException.class,
                () -> transactionService.confirmTransaction(paymentType, confirmTransactionRequestDto).block());
    }

    @Test
    public void failureOnPaymentServiceErrorCodeResponseAndOnTransactionServiceFallbackSuccessResponse() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID transactionId = UUID.randomUUID();

        String currencyCode = "USD";

        BigDecimal amount = BigDecimal.valueOf(85);

        PaymentType paymentType = PaymentType.DEPOSIT;

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto(walletId, currencyCode, amount, paymentType);

        RateResponseDto rateResponseDto = CurrencyRateServiceEntities
                .getRateResponseDto(currencyCode, currencyCode);

        CreatePaymentResponseDto createPaymentResponseDto = PaymentServiceEntities.getCreatePaymentResponseDto();
        createPaymentResponseDto.setTransactionId(transactionId);

        String pathGetWalletCurrency = getPathWalletCurrency(walletId);
        String pathCurrencyRate = getPathCurrencyRate(currencyCode, currencyCode);

        walletServiceMock.stubFor(WireMock.get(pathGetWalletCurrency)
                .willReturn(WireMock.ok(currencyCode)));

        currencyRateServiceMock.stubFor(WireMock.get(pathCurrencyRate)
                .willReturn(ResponseDefinitionBuilder.okForJson(rateResponseDto)));

        transactionServiceMock.stubFor(WireMock.post(PATH_CONFIRM_TRANSACTION)
                .willReturn(ResponseDefinitionBuilder.okForJson(transactionId)));

        paymentServiceMock.stubFor(WireMock.post(PATH_CREATE_PAYMENT)
                .willReturn(WireMock.serverError()));

        transactionServiceMock.stubFor(WireMock.post(PATH_FAIL_TRANSACTION.replace("{id}", transactionId.toString()))
                .willReturn(WireMock.ok()));

//        Act & Assert
        Assertions.assertThrows(HttpServerErrorException.class,
                () -> transactionService.confirmTransaction(paymentType, confirmTransactionRequestDto).block());
    }

    @Test
    public void failureOnPaymentServiceErrorCodeResponseAndOnTransactionServiceFallbackErrorResponse() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID transactionId = UUID.randomUUID();

        String currencyCode = "USD";

        BigDecimal amount = BigDecimal.valueOf(85);

        PaymentType paymentType = PaymentType.DEPOSIT;

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto(walletId, currencyCode, amount, paymentType);

        RateResponseDto rateResponseDto = CurrencyRateServiceEntities
                .getRateResponseDto(currencyCode, currencyCode);

        CreatePaymentResponseDto createPaymentResponseDto = PaymentServiceEntities.getCreatePaymentResponseDto();
        createPaymentResponseDto.setTransactionId(transactionId);

        String pathGetWalletCurrency = getPathWalletCurrency(walletId);
        String pathCurrencyRate = getPathCurrencyRate(currencyCode, currencyCode);

        walletServiceMock.stubFor(WireMock.get(pathGetWalletCurrency)
                .willReturn(WireMock.ok(currencyCode)));

        currencyRateServiceMock.stubFor(WireMock.get(pathCurrencyRate)
                .willReturn(ResponseDefinitionBuilder.okForJson(rateResponseDto)));

        transactionServiceMock.stubFor(WireMock.post(PATH_CONFIRM_TRANSACTION)
                .willReturn(ResponseDefinitionBuilder.okForJson(transactionId)));

        paymentServiceMock.stubFor(WireMock.post(PATH_CREATE_PAYMENT)
                .willReturn(WireMock.serverError()));

        transactionServiceMock.stubFor(WireMock.post(PATH_FAIL_TRANSACTION.replace("{id}", transactionId.toString()))
                .willReturn(WireMock.serverError()));

//        Act & Assert
        Assertions.assertThrows(HttpServerErrorException.class,
                () -> transactionService.confirmTransaction(paymentType, confirmTransactionRequestDto).block());
    }

    @Test
    public void failureOnInvalidDto() {
//        Arrange
        PaymentType paymentType = PaymentType.DEPOSIT;

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto();
        confirmTransactionRequestDto.setWalletId(null);
        confirmTransactionRequestDto.setAmount(BigDecimal.valueOf(-100500.00));

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> transactionService.confirmTransaction(paymentType, confirmTransactionRequestDto).block());
    }

    @Test
    public void failOnRateLimitExceeded() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID transactionId = UUID.randomUUID();

        String currencyCode = "USD";

        BigDecimal amount = BigDecimal.valueOf(85);

        PaymentType paymentType = PaymentType.DEPOSIT;

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto(walletId, currencyCode, amount, paymentType);

        RateResponseDto rateResponseDto = CurrencyRateServiceEntities
                .getRateResponseDto(currencyCode, currencyCode);

        CreatePaymentResponseDto createPaymentResponseDto = PaymentServiceEntities.getCreatePaymentResponseDto();
        createPaymentResponseDto.setTransactionId(transactionId);

        String pathGetWalletCurrency = getPathWalletCurrency(walletId);
        String pathCurrencyRate = getPathCurrencyRate(currencyCode, currencyCode);

        walletServiceMock.stubFor(WireMock.get(pathGetWalletCurrency)
                .willReturn(WireMock.ok(currencyCode)));

        currencyRateServiceMock.stubFor(WireMock.get(pathCurrencyRate)
                .willReturn(ResponseDefinitionBuilder.okForJson(rateResponseDto)));

        transactionServiceMock.stubFor(WireMock.post(PATH_CONFIRM_TRANSACTION)
                .willReturn(ResponseDefinitionBuilder.okForJson(transactionId)));

        paymentServiceMock.stubFor(WireMock.post(PATH_CREATE_PAYMENT)
                .willReturn(ResponseDefinitionBuilder.okForJson(createPaymentResponseDto)));

//        Act & Assert
        FallbackAssert.assertThrowsRateLimit(FallbackOperationException.class,
                () -> transactionService.confirmTransaction(paymentType, confirmTransactionRequestDto).block());
    }

    @Test
    public void failOnRetryExceeded() {
//        Arrange
        UUID walletId = UUID.randomUUID();
        UUID transactionId = UUID.randomUUID();

        String currencyCode = "USD";

        BigDecimal amount = BigDecimal.valueOf(85);

        PaymentType paymentType = PaymentType.DEPOSIT;

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto(walletId, currencyCode, amount, paymentType);

        RateResponseDto rateResponseDto = CurrencyRateServiceEntities
                .getRateResponseDto(currencyCode, currencyCode);

        CreatePaymentResponseDto createPaymentResponseDto = PaymentServiceEntities.getCreatePaymentResponseDto();
        createPaymentResponseDto.setTransactionId(transactionId);

        String pathGetWalletCurrency = getPathWalletCurrency(walletId);
        String pathCurrencyRate = getPathCurrencyRate(currencyCode, currencyCode);

        walletServiceMock.stubFor(WireMock.get(pathGetWalletCurrency)
                .willReturn(WireMock.ok(currencyCode)));

        currencyRateServiceMock.stubFor(WireMock.get(pathCurrencyRate)
                .willReturn(ResponseDefinitionBuilder.okForJson(rateResponseDto)));

        transactionServiceMock.stubFor(WireMock.post(PATH_CONFIRM_TRANSACTION)
                .willReturn(ResponseDefinitionBuilder.okForJson(transactionId)));

        paymentServiceMock.stubFor(WireMock.post(PATH_CREATE_PAYMENT)
                .willReturn(WireMock.serverError()));

//        Act & Assert
        FallbackAssert.assertThrowsRetryLimit(FallbackOperationException.class,
                () -> transactionService.confirmTransaction(paymentType, confirmTransactionRequestDto).block());
    }

    private String getPathWalletCurrency(UUID walletId) {
        return PATH_GET_WALLET_CURRENCY.replace("{id}", walletId.toString());
    }

    private String getPathCurrencyRate(String sourceCurrencyCode, String targetCurrencyCode) {
        return String.format("%s?from=%s&to=%s", PATH_GET_CURRENCY_RATE, sourceCurrencyCode, targetCurrencyCode);
    }
}