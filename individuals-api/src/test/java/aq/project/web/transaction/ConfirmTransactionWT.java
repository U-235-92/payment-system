package aq.project.web.transaction;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.entities.CurrencyRateServiceEntities;
import aq.project._utils.entities.PaymentServiceEntities;
import aq.project._utils.entities.TransactionServiceEntities;
import aq.project.dto.ConfirmTransactionRequestDto;
import aq.project.dto.CreatePaymentResponseDto;
import aq.project.dto.PaymentType;
import aq.project.dto.RateResponseDto;
import aq.project.services.PersonService;
import aq.project.utils.jwt.JwtUtil;
import aq.project.web._util.WebTestUtil;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.client.WireMock;
import dasniko.testcontainers.keycloak.KeycloakContainer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import java.math.BigDecimal;
import java.util.UUID;

import static aq.project.controller.TransactionRestControllerApi.PATH_CONFIRM_TRANSACTION;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@EnableWireMock(value = {
        @ConfigureWireMock(name = "wallet-service", port = 18085),
        @ConfigureWireMock(name = "currency-rate-service", port = 18086),
        @ConfigureWireMock(name = "transaction-service", port = 18087),
        @ConfigureWireMock(name = "payment-service", port = 18088)
})
@AutoConfigureWebTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ConfirmTransactionWT {

    private static final String PATH_GET_WALLET_CURRENCY = "/api/v1/wallet/currency/{id}";

    private static final String PATH_GET_CURRENCY_RATE = "/api/v1/currency-rate/get-rate";

    private static final String PATH_CONFIRM_TRANSACTION_ON_TRANSACTION_SERVICE = "/api/v1/transaction/confirm";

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
    private WebTestClient webTestClient;

    @Autowired
    private PersonService personService;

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

        String pathGetWalletCurrency = PATH_GET_WALLET_CURRENCY.replace("{id}", walletId.toString());
        String pathCurrencyRate = String.format("%s?from=%s&to=%s", PATH_GET_CURRENCY_RATE, currencyCode, currencyCode);

        String requestPath = PATH_CONFIRM_TRANSACTION.replace("{type}", "deposit");

        String authorization = JwtUtil.toBearerToken(WebTestUtil.authorize(personService));

        walletServiceMock.stubFor(WireMock.get(pathGetWalletCurrency)
                .willReturn(WireMock.ok(currencyCode)));

        currencyRateServiceMock.stubFor(WireMock.get(pathCurrencyRate)
                .willReturn(ResponseDefinitionBuilder.okForJson(rateResponseDto)));

        transactionServiceMock.stubFor(WireMock.post(PATH_CONFIRM_TRANSACTION_ON_TRANSACTION_SERVICE)
                .willReturn(ResponseDefinitionBuilder.okForJson(transactionId)));

        paymentServiceMock.stubFor(WireMock.post(PATH_CREATE_PAYMENT)
                .willReturn(ResponseDefinitionBuilder.okForJson(createPaymentResponseDto)));

//        Act & Assert
        WebTestUtil.testPostOkRequest(webTestClient, requestPath, authorization, confirmTransactionRequestDto);
    }

    @Test
    public void failureOnUnauthorizedRequest() {
//        Arrange
        String requestPath = PATH_CONFIRM_TRANSACTION.replace("{type}", "deposit");

        UUID walletId = UUID.randomUUID();

        String currencyCode = "USD";

        BigDecimal amount = BigDecimal.valueOf(85);

        PaymentType paymentType = PaymentType.DEPOSIT;

        ConfirmTransactionRequestDto confirmTransactionRequestDto = TransactionServiceEntities
                .getConfirmTransactionRequestDto(walletId, currencyCode, amount, paymentType);

//        Act & Assert
        WebTestUtil.testPostUnauthorizedRequest(webTestClient, requestPath, confirmTransactionRequestDto);
    }
}