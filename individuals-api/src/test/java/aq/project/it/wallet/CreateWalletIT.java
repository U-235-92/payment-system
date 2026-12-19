package aq.project.it.wallet;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.FallbackAssert;
import aq.project._utils.entities.WalletServiceEntities;
import aq.project.dto.CreateWalletRequestDto;
import aq.project.exceptions.FallbackOperationException;
import aq.project.services.WalletService;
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

import java.util.UUID;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@EnableWireMock(@ConfigureWireMock(name = "wallet-service", port = 18085))
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CreateWalletIT {
    
    private static final String PATH_CREATE_WALLET = "/api/v1/wallet/create";

    @Container
    private static final KeycloakContainer KEYCLOAK_CONTAINER = Containers.KEYCLOAK_CONTAINER;

    @InjectWireMock("wallet-service")
    private WireMockServer walletServiceMock;

    @Autowired
    private WalletService walletService;

    @DynamicPropertySource
    static void setUpContainerProperties(DynamicPropertyRegistry registry) {
        ContainerPropertiesConfigurer.registerApplicationContextKeycloakContainerProperties(registry, KEYCLOAK_CONTAINER);
        registry.add("application.wallet-service.uri", () -> "http://localhost:18085");
    }

    @Test
    public void successCreateWallet() {
//        Arrange
        CreateWalletRequestDto createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();

        WireMock.stubFor(WireMock.post(PATH_CREATE_WALLET)
                .willReturn(ResponseDefinitionBuilder.okForJson(UUID.randomUUID().toString())));

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> walletService.createWallet(createWalletRequestDto).block());
    }

    @Test
    public void failOnWalletService5xxErrorResponse() {
//        Arrange
        CreateWalletRequestDto createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();

        WireMock.stubFor(WireMock.post(PATH_CREATE_WALLET)
                .willReturn(WireMock.serverError()));

//        Act & Assert
        Assertions.assertThrows(HttpServerErrorException.class,
                () -> walletService.createWallet(createWalletRequestDto).block());
    }

    @Test
    public void failOnWalletService4xxErrorResponse() {
//        Arrange
        CreateWalletRequestDto createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();

        WireMock.stubFor(WireMock.post(PATH_CREATE_WALLET)
                .willReturn(WireMock.badRequest()));

//        Act & Assert
        Assertions.assertThrows(HttpClientErrorException.class,
                () -> walletService.createWallet(createWalletRequestDto).block());
    }

    @Test
    public void failOnInvalidCreateWalletRequestDto() {
//        Arrange
        CreateWalletRequestDto createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();

        createWalletRequestDto.setUserId(null);

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> walletService.createWallet(createWalletRequestDto).block());
    }

    @Test
    public void failOnNullCreateWalletRequestDto() {
//        Arrange
        CreateWalletRequestDto createWalletRequestDto = null;

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> walletService.createWallet(createWalletRequestDto).block());
    }

    @Test
    public void failOnRateLimitExceeded() {
//        Arrange
        CreateWalletRequestDto createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();

        WireMock.stubFor(WireMock.post(PATH_CREATE_WALLET)
                .willReturn(ResponseDefinitionBuilder.okForJson(UUID.randomUUID().toString())));

//        Act & Assert
        FallbackAssert.assertThrowsRateLimit(FallbackOperationException.class,
                () -> walletService.createWallet(createWalletRequestDto).block());
    }

    @Test
    public void failOnRetryExceeded() {
//        Arrange
        CreateWalletRequestDto createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();

        WireMock.stubFor(WireMock.post(PATH_CREATE_WALLET)
                .willReturn(ResponseDefinitionBuilder.okForJson(UUID.randomUUID().toString())));

//        Act & Assert
        FallbackAssert.assertThrowsRetryLimit(FallbackOperationException.class,
                () -> walletService.createWallet(createWalletRequestDto).block());
    }
}