package aq.project.web.wallet;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.entities.WalletServiceEntities;
import aq.project.dto.WalletInfoResponseDto;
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

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@AutoConfigureWebTestClient
@EnableWireMock(@ConfigureWireMock(name = "wallet-service", port = 18085))
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class GetWalletInfoWT {

    private static final String PATH_GET_WALLET_INFO = "/api/v1/wallet/info/{id}";

    @Container
    private static final KeycloakContainer KEYCLOAK_CONTAINER = Containers.KEYCLOAK_CONTAINER;

    @InjectWireMock("wallet-service")
    private WireMockServer walletServiceMock;

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private PersonService personService;

    @DynamicPropertySource
    static void setUpContainerProperties(DynamicPropertyRegistry registry) {
        ContainerPropertiesConfigurer.registerApplicationContextKeycloakContainerProperties(registry, KEYCLOAK_CONTAINER);
        registry.add("application.wallet-service.uri", () -> "http://localhost:18085");
    }

    @Test
    public void successGetWalletInfo() {
//        Arrange
        UUID walletId = UUID.randomUUID();

        WalletInfoResponseDto walletInfoResponseDto = WalletServiceEntities.getWalletInfoResponseDto();
        walletInfoResponseDto.setWalletId(walletId);

        String requestPath = PATH_GET_WALLET_INFO.replace("{id}", walletId.toString());

        String authorization = JwtUtil.toBearerToken(WebTestUtil.authorize(personService));

        WireMock.stubFor(WireMock.get(requestPath)
                .willReturn(ResponseDefinitionBuilder.okForJson(walletInfoResponseDto)));

//        Act & Assert
        WebTestUtil.testGetOkRequest(webTestClient, requestPath, authorization);
    }

    @Test
    public void failureOnUnauthorizedRequest() {
//        Arrange
        UUID walletId = UUID.randomUUID();

        String requestPath = PATH_GET_WALLET_INFO.replace("{id}", walletId.toString());

//        Act & Assert
        WebTestUtil.testGetUnauthorizedRequest(webTestClient, requestPath);
    }
}