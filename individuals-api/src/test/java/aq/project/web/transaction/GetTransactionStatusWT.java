package aq.project.web.transaction;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project.dto.TransactionStatus;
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

import java.util.UUID;

import static aq.project.controller.TransactionRestControllerApi.PATH_GET_TRANSACTION_STATUS;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@AutoConfigureWebTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableWireMock(@ConfigureWireMock(name = "transaction-service", port = 18085))
public class GetTransactionStatusWT {

    @Container
    private static final KeycloakContainer KEYCLOAK_CONTAINER = Containers.KEYCLOAK_CONTAINER;

    @InjectWireMock("transaction-service")
    private WireMockServer transactionServiceMock;

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private PersonService personService;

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

        String requestPath = PATH_GET_TRANSACTION_STATUS.replace("{id}", transactionId.toString());

        String authorization = JwtUtil.toBearerToken(WebTestUtil.authorize(personService));

        transactionServiceMock.stubFor(WireMock.get(requestPath)
                .willReturn(ResponseDefinitionBuilder.okForJson(TransactionStatus.COMPLETED)));

//        Act & Assert
        WebTestUtil.testGetOkRequest(webTestClient, requestPath, authorization);
    }

    @Test
    public void failureOnUnauthorizedRequest() {
//        Arrange
        UUID transactionId = UUID.randomUUID();

        String requestPath = PATH_GET_TRANSACTION_STATUS.replace("{id}", transactionId.toString());

//        Act & Assert
        WebTestUtil.testGetUnauthorizedRequest(webTestClient, requestPath);
    }
}