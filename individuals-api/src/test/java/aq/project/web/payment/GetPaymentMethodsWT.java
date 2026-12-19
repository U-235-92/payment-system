package aq.project.web.payment;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.entities.PaymentServiceEntities;
import aq.project.dto.PaymentMethodResponseDto;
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

import static aq.project.controller.PaymentRestControllerApi.PATH_GET_PAYMENT_METHODS;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@AutoConfigureWebTestClient
@EnableWireMock(@ConfigureWireMock(name = "payment-service", port = 18085))
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class GetPaymentMethodsWT {

    @Container
    private static final KeycloakContainer KEYCLOAK_CONTAINER = Containers.KEYCLOAK_CONTAINER;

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

        registry.add("application.payment-service.uri", () -> "http://localhost:18085");
    }

    @Test
    public void successGetPaymentMethods() {
//        Arrange
        String currencyCode = "USD";
        String countryCode = "ATA";

        String requestPath = PATH_GET_PAYMENT_METHODS
                .replace("{currencyCode}/{countryCode}",  currencyCode + "/" + countryCode);

        String authorization = JwtUtil.toBearerToken(WebTestUtil.authorize(personService));

        PaymentMethodResponseDto paymentMethodResponseDto = PaymentServiceEntities.getPaymentMethodResponseDto();

        paymentServiceMock.stubFor(WireMock.get(requestPath)
                .willReturn(ResponseDefinitionBuilder.okForJson(paymentMethodResponseDto)));

//        Act & Assert
        WebTestUtil.testGetOkRequest(webTestClient, requestPath, authorization);
    }

    @Test
    public void failureOnUnauthorizedRequest() {
//        Arrange
        String currencyCode = "USD";
        String countryCode = "ATA";

        String requestPath = PATH_GET_PAYMENT_METHODS
                .replace("{currencyCode}/{countryCode}",  currencyCode + "/" + countryCode);

//        Act & Assert
        WebTestUtil.testGetUnauthorizedRequest(webTestClient, requestPath);
    }
}