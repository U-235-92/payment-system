package aq.project.web.person;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project.services.PersonService;
import aq.project.utils.jwt.JwtUtil;
import aq.project.web._util.WebTestUtil;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import dasniko.testcontainers.keycloak.KeycloakContainer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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

import static aq.project.controller.PersonRestControllerApi.PATH_DELETE_PERSON;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@AutoConfigureWebTestClient
@EnableWireMock(@ConfigureWireMock(name = "person-service", port = 18085))
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class DeletePersonWT {

    @Value("${individuals-api.test.valid-test-user-keycloak-id}")
    private String validTestPersonKeycloakId;

    @Container
    private static final KeycloakContainer KEYCLOAK_CONTAINER = Containers.KEYCLOAK_CONTAINER;

    @InjectWireMock("person-service")
    private WireMockServer personServiceMock;

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private PersonService personService;

    @DynamicPropertySource
    static void setUpContainerProperties(DynamicPropertyRegistry registry) {
        ContainerPropertiesConfigurer
                .registerApplicationContextKeycloakContainerProperties(registry, KEYCLOAK_CONTAINER);

        registry.add("application.person-service.uri", () -> "http://localhost:18085");
    }

    @Test
    public void successDeletePerson() {
//        Arrange
        UUID requestPersonKeycloakId = UUID.fromString(validTestPersonKeycloakId);

        String requestPath = PATH_DELETE_PERSON.replace("{personKeycloakId}", requestPersonKeycloakId.toString());

        String authorization = JwtUtil.toBearerToken(WebTestUtil.authorize(personService));

        personServiceMock.stubFor(WireMock.delete(requestPath)
                .willReturn(WireMock.ok()));

//        Act & Assert
        WebTestUtil.testDeleteOkRequest(webTestClient, requestPath, authorization);
    }

    @Test
    public void failureOnUnauthorizedRequest() {
//        Arrange
        UUID requestPersonKeycloakId = UUID.fromString(validTestPersonKeycloakId);

        String requestPath = PATH_DELETE_PERSON.replace("{personKeycloakId}", requestPersonKeycloakId.toString());

//        Act & Assert
        WebTestUtil.testDeleteUnauthorizedRequest(webTestClient, requestPath);
    }
}