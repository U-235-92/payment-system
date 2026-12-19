package aq.project.it.transaction;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.FallbackAssert;
import aq.project.dto.TransactionStatus;
import aq.project.exceptions.FallbackOperationException;
import aq.project.services.TransactionService;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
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
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import java.util.UUID;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableWireMock(@ConfigureWireMock(name = "transaction-service", port = 18085))
public class GetTransactionStatusIT {

    private static final String PATH_TRANSACTION_STATUS = "/api/v1/transaction/{id}/status";

    @Container
    private static final KeycloakContainer KEYCLOAK_CONTAINER = Containers.KEYCLOAK_CONTAINER;

    @InjectWireMock("transaction-service")
    private WireMockServer transactionServiceMock;

    @Autowired
    private TransactionService transactionService;

    @DynamicPropertySource
    static void setUpContainerProperties(DynamicPropertyRegistry registry) {
        ContainerPropertiesConfigurer
                .registerApplicationContextKeycloakContainerProperties(registry, KEYCLOAK_CONTAINER);

        registry.add("application.transaction-service.uri", () -> "http://localhost:18085");
    }

    @Test
    public void successGetTransactionStatus() {
//        Arrange
        UUID transactionId = UUID.randomUUID();

        transactionServiceMock.stubFor(WireMock.get(PATH_TRANSACTION_STATUS.replace("{id}", transactionId.toString()))
                .willReturn(ResponseDefinitionBuilder.okForJson(TransactionStatus.COMPLETED)));

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> transactionService.getTransactionStatus(transactionId).block());
    }

    @Test
    public void failureOnTransactionService4xxResponse() {
//        Arrange
        UUID transactionId = UUID.randomUUID();

        transactionServiceMock.stubFor(WireMock.get(PATH_TRANSACTION_STATUS.replace("{id}", transactionId.toString()))
                .willReturn(WireMock.badRequest()));

//        Act & Assert
        Assertions.assertThrows(HttpClientErrorException.class,
                () -> transactionService.getTransactionStatus(transactionId).block());
    }

    @Test
    public void failureOnTransactionService5xxResponse() {
//        Arrange
        UUID transactionId = UUID.randomUUID();

        transactionServiceMock.stubFor(WireMock.get(PATH_TRANSACTION_STATUS.replace("{id}", transactionId.toString()))
                .willReturn(WireMock.serverError()));

//        Act & Assert
        Assertions.assertThrows(HttpServerErrorException.class,
                () -> transactionService.getTransactionStatus(transactionId).block());
    }

    @Test
    public void failOnRateLimitExceeded() {
//        Arrange
        UUID transactionId = UUID.randomUUID();

        transactionServiceMock.stubFor(WireMock.get(PATH_TRANSACTION_STATUS.replace("{id}", transactionId.toString()))
                .willReturn(ResponseDefinitionBuilder.okForJson(TransactionStatus.COMPLETED)));

//        Act & Assert
        FallbackAssert.assertThrowsRateLimit(FallbackOperationException.class,
                () -> transactionService.getTransactionStatus(transactionId).block());
    }

    @Test
    public void failOnRetryExceeded() {
//        Arrange
        UUID transactionId = UUID.randomUUID();

        transactionServiceMock.stubFor(WireMock.get(PATH_TRANSACTION_STATUS.replace("{id}", transactionId.toString()))
                .willReturn(WireMock.serverError()));

//        Act & Assert
        FallbackAssert.assertThrowsRetryLimit(FallbackOperationException.class,
                () -> transactionService.getTransactionStatus(transactionId).block());
    }
}