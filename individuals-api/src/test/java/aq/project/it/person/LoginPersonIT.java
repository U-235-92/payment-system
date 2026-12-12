package aq.project.it.person;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.FallbackAssert;
import aq.project._utils.entities.PersonServiceEntities;
import aq.project.dto.LoginPersonRequestDto;
import aq.project.exceptions.FallbackOperationException;
import aq.project.services.PersonService;
import com.github.tomakehurst.wiremock.WireMockServer;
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
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@EnableWireMock(@ConfigureWireMock(name = "person-service", port = 18085))
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LoginPersonIT {

    @Container
    private static final KeycloakContainer KEYCLOAK_CONTAINER = Containers.KEYCLOAK_CONTAINER;

    @InjectWireMock("person-service")
    private WireMockServer personServiceMock;

    @Autowired
    private PersonService personService;

    @DynamicPropertySource
    static void setUpContainerProperties(DynamicPropertyRegistry registry) {
        ContainerPropertiesConfigurer
                .registerApplicationContextKeycloakContainerProperties(registry, KEYCLOAK_CONTAINER);

        registry.add("application.person-service.uri", () -> "http://localhost:18085");
    }

    @Test
    public void successLoginPerson() {
//        Arrange
        LoginPersonRequestDto loginPersonRequestDto = PersonServiceEntities.getLoginPersonRequestDto();

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> personService.loginPerson(loginPersonRequestDto).block());
    }

    @Test
    public void failOnInvalidCredentials() {
//        Arrange
        LoginPersonRequestDto loginPersonRequestDto = PersonServiceEntities.getLoginPersonRequestDto();

        loginPersonRequestDto.setEmail("invalid@mail.aq");
        loginPersonRequestDto.setPassword("invalid");

//        Act & Assert
        Assertions.assertThrows(HttpClientErrorException.class,
                () -> personService.loginPerson(loginPersonRequestDto).block());
    }

    @Test
    public void failOnInvalidRequest() {
//        Arrange
        LoginPersonRequestDto loginPersonRequestDto = PersonServiceEntities.getLoginPersonRequestDto();

        loginPersonRequestDto.setEmail(null);

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> personService.loginPerson(loginPersonRequestDto).block());
    }

    @Test
    public void failOnNullRequest() {
//        Arrange
        LoginPersonRequestDto loginPersonRequestDto = null;

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> personService.loginPerson(loginPersonRequestDto).block());
    }

    @Test
    public void failOnRateLimitExceeded() {
//        Arrange
        LoginPersonRequestDto loginPersonRequestDto = PersonServiceEntities.getLoginPersonRequestDto();

//        Act & Assert
        FallbackAssert.assertThrowsRateLimit(FallbackOperationException.class,
                () -> personService.loginPerson(loginPersonRequestDto).block());
    }

    @Test
    public void failOnRetryExceeded() {
//        Arrange
        LoginPersonRequestDto loginPersonRequestDto = PersonServiceEntities.getLoginPersonRequestDto();

//        Act & Assert
        FallbackAssert.assertThrowsRetryLimit(FallbackOperationException.class,
                () -> personService.loginPerson(loginPersonRequestDto).block());
    }
}