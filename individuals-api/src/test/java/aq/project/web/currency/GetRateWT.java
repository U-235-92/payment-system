package aq.project.web.currency;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.entities.CurrencyRateServiceEntities;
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

import static aq.project.controller.RateRestControllerApi.PATH_GET_RATE;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@AutoConfigureWebTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableWireMock(@ConfigureWireMock(name = "currency-rate-service", port = 18085))
public class GetRateWT {

    @Container
    private static final KeycloakContainer KEYCLOAK_CONTAINER = Containers.KEYCLOAK_CONTAINER;

    @InjectWireMock("currency-rate-service")
    private WireMockServer currencyRateServiceMock;

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private PersonService personService;

    @DynamicPropertySource
    static void setUpContainerProperties(DynamicPropertyRegistry registry) {
        ContainerPropertiesConfigurer
                .registerApplicationContextKeycloakContainerProperties(registry, KEYCLOAK_CONTAINER);

        registry.add("application.currency-rate-service.uri", () -> "http://localhost:18085");
    }

    @Test
    public void successGetRate() {
//        Arrange
        RateResponseDto rateResponseDto = CurrencyRateServiceEntities.getRateResponseDto();

        String fromCurrencyCode = "USD";
        String toCurrencyCode = "RUB";

        String requestParameters = String.format("?from=%s&to=%s", fromCurrencyCode, toCurrencyCode);

        String requestPath = PATH_GET_RATE + requestParameters;

        String authorization = JwtUtil.toBearerToken(WebTestUtil.authorize(personService));

        currencyRateServiceMock.stubFor(WireMock.get(requestPath)
                .willReturn(ResponseDefinitionBuilder.okForJson(rateResponseDto)));

//        Act & Assert
        WebTestUtil.testGetOkRequest(webTestClient, requestPath, authorization);
    }

    @Test
    public void failureOnUnauthorizedRequest() {
//        Arrange
        String fromCurrencyCode = "USD";
        String toCurrencyCode = "RUB";

        String requestParameters = String.format("?from=%s&to=%s", fromCurrencyCode, toCurrencyCode);

        String requestPath = PATH_GET_RATE + requestParameters;

//        Act & Assert
        WebTestUtil.testGetUnauthorizedRequest(webTestClient, requestPath);
    }
}