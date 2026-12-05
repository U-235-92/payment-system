package aq.project.it.currency;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.entities.CurrencyRateServiceEntities;
import aq.project.dto.RateResponseDto;
import aq.project.services.CurrencyRateService;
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

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableWireMock(@ConfigureWireMock(name = "currency-rate-service", port = 18085))
public class GetRateIT {

    private static final String PATH_GET_RATE = "/api/v1/currency-rate/get-rate";

    @Container
    private static final KeycloakContainer KEYCLOAK_CONTAINER = Containers.KEYCLOAK_CONTAINER;

    @InjectWireMock("currency-rate-service")
    private WireMockServer currencyRateServiceMock;

    @Autowired
    private CurrencyRateService currencyRateService;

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

        currencyRateServiceMock.stubFor(WireMock.get(PATH_GET_RATE + requestParameters)
                .willReturn(ResponseDefinitionBuilder.okForJson(rateResponseDto)));

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> currencyRateService.getRate(fromCurrencyCode, toCurrencyCode, null, null).block());
    }

    @Test
    public void failureOnCurrencyRateService4xxResponse() {
//        Arrange
        RateResponseDto rateResponseDto = CurrencyRateServiceEntities.getRateResponseDto();

        String fromCurrencyCode = "USD";
        String toCurrencyCode = "RUB";

        String requestParameters = String.format("?from=%s&to=%s", fromCurrencyCode, toCurrencyCode);

        currencyRateServiceMock.stubFor(WireMock.get(PATH_GET_RATE + requestParameters)
                .willReturn(WireMock.badRequest()));

//        Act & Assert
        Assertions.assertThrows(HttpClientErrorException.class,
                () -> currencyRateService.getRate(fromCurrencyCode, toCurrencyCode, null, null).block());
    }

    @Test
    public void failureOnCurrencyRateService5xxResponse() {
//        Arrange
        RateResponseDto rateResponseDto = CurrencyRateServiceEntities.getRateResponseDto();

        String fromCurrencyCode = "USD";
        String toCurrencyCode = "RUB";

        String requestParameters = String.format("?from=%s&to=%s", fromCurrencyCode, toCurrencyCode);

        currencyRateServiceMock.stubFor(WireMock.get(PATH_GET_RATE + requestParameters)
                .willReturn(WireMock.serverError()));

//        Act & Assert
        Assertions.assertThrows(HttpServerErrorException.class,
                () -> currencyRateService.getRate(fromCurrencyCode, toCurrencyCode, null, null).block());
    }
}