package aq.project.it.payment;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.entities.PaymentServiceEntities;
import aq.project.dto.PaymentMethodResponseDto;
import aq.project.services.PaymentService;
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
@EnableWireMock(@ConfigureWireMock(name = "payment-service", port = 18085))
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class GetPaymentMethodsIT {

    private static final String PATH_GET_PAYMENT_METHODS = "/api/v1/payment/get-payment-methods/{currencyCode}/{countryCode}";

    @Container
    private static final KeycloakContainer KEYCLOAK_CONTAINER = Containers.KEYCLOAK_CONTAINER;

    @InjectWireMock("payment-service")
    private WireMockServer paymentServiceMock;

    @Autowired
    private PaymentService paymentService;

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

        PaymentMethodResponseDto paymentMethodResponseDto = PaymentServiceEntities.getPaymentMethodResponseDto();

        paymentServiceMock.stubFor(WireMock.get(PATH_GET_PAYMENT_METHODS.replace("{currencyCode}/{countryCode}", currencyCode + "/" + countryCode))
                .willReturn(ResponseDefinitionBuilder.okForJson(paymentMethodResponseDto)));

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> paymentService.getPaymentMethods(currencyCode, countryCode).block());
    }

    @Test
    public void failureOnPaymentService4xxResponse() {
//        Arrange
        String currencyCode = "USD";
        String countryCode = "ATA";

        paymentServiceMock.stubFor(WireMock.get(PATH_GET_PAYMENT_METHODS.replace("{currencyCode}/{countryCode}", currencyCode + "/" + countryCode))
                .willReturn(WireMock.badRequest()));

//        Act & Assert
        Assertions.assertThrows(HttpClientErrorException.class,
                () -> paymentService.getPaymentMethods(currencyCode, countryCode).block());
    }

    @Test
    public void failureOnPaymentService5xxResponse() {
//        Arrange
        String currencyCode = "USD";
        String countryCode = "ATA";

        paymentServiceMock.stubFor(WireMock.get(PATH_GET_PAYMENT_METHODS.replace("{currencyCode}/{countryCode}", currencyCode + "/" + countryCode))
                .willReturn(WireMock.serverError()));

//        Act & Assert
        Assertions.assertThrows(HttpServerErrorException.class,
                () -> paymentService.getPaymentMethods(currencyCode, countryCode).block());
    }

    @Test
    public void failureOnInvalidRequestDto() {
//        Arrange
        String currencyCode = "INVALID";
        String countryCode = "DATA";

        PaymentMethodResponseDto paymentMethodResponseDto = PaymentServiceEntities.getPaymentMethodResponseDto();

        paymentServiceMock.stubFor(WireMock.get(PATH_GET_PAYMENT_METHODS.replace("{currencyCode}/{countryCode}", currencyCode + "/" + countryCode))
                .willReturn(ResponseDefinitionBuilder.okForJson(paymentMethodResponseDto)));

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> paymentService.getPaymentMethods(currencyCode, countryCode).block());
    }
}