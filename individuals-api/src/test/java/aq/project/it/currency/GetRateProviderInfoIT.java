package aq.project.it.currency;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.entities.CurrencyRateServiceEntities;
import aq.project.dto.RateProviderResponseDto;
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
public class GetRateProviderInfoIT {

    private static final String PATH_GET_RATE_PROVIDER_INFO = "/api/v1/currency-rate/get-rate-provider-info/{code}";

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
    public void successGetRateProviderInfo() {
//        Arrange
        String rateProviderCode = "AMCM";

        RateProviderResponseDto rateProviderResponseDto = CurrencyRateServiceEntities.getRateProviderResponseDto();
        rateProviderResponseDto.setProviderCode(rateProviderCode);

        currencyRateServiceMock.stubFor(WireMock.get(PATH_GET_RATE_PROVIDER_INFO.replace("{code}", rateProviderCode))
                .willReturn(ResponseDefinitionBuilder.okForJson(rateProviderResponseDto)));

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> currencyRateService.getRateProviderInfo(rateProviderCode).block());
    }

    @Test
    public void failureOnCurrencyRateService4xxResponse() {
//        Arrange
        String rateProviderCode = "AMCM";

        currencyRateServiceMock.stubFor(WireMock.get(PATH_GET_RATE_PROVIDER_INFO.replace("{code}", rateProviderCode))
                .willReturn(WireMock.badRequest()));

//        Act & Assert
        Assertions.assertThrows(HttpClientErrorException.class,
                () -> currencyRateService.getRateProviderInfo(rateProviderCode).block());
    }

    @Test
    public void failureOnCurrencyRateService5xxResponse() {
//        Arrange
        String rateProviderCode = "AMCM";

        currencyRateServiceMock.stubFor(WireMock.get(PATH_GET_RATE_PROVIDER_INFO.replace("{code}", rateProviderCode))
                .willReturn(WireMock.serverError()));

//        Act & Assert
        Assertions.assertThrows(HttpServerErrorException.class,
                () -> currencyRateService.getRateProviderInfo(rateProviderCode).block());
    }
}