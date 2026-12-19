package aq.project.it.person;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.FallbackAssert;
import aq.project._utils.entities.PersonServiceEntities;
import aq.project.dto.CreatePersonRequestDto;
import aq.project.exceptions.FallbackOperationException;
import aq.project.services.PersonService;
import com.github.tomakehurst.wiremock.WireMockServer;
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

import static aq.project.controller.PersonRestControllerApi.PATH_CREATE_PERSON;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@EnableWireMock(@ConfigureWireMock(name = "person-service", port = 18085))
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CreatePersonIT {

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
    public void successCreatePerson() {
//        Arrange
        CreatePersonRequestDto createPersonRequestDto = PersonServiceEntities.getCreatePersonRequestDto();

        personServiceMock.stubFor(WireMock.post(PATH_CREATE_PERSON)
                .willReturn(WireMock.ok()));

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> personService.createPerson(createPersonRequestDto).block());
    }

    @Test
    public void failOnPersonService4xxResponse() {
//        Arrange
        CreatePersonRequestDto createPersonRequestDto = PersonServiceEntities.getCreatePersonRequestDto();

        personServiceMock.stubFor(WireMock.post(PATH_CREATE_PERSON)
                .willReturn(WireMock.badRequest()));

//        Act & Assert
        Assertions.assertThrows(HttpClientErrorException.class,
                () -> personService.createPerson(createPersonRequestDto).block());
    }

    @Test
    public void failOnPersonService5xxResponse() {
//        Arrange
        CreatePersonRequestDto createPersonRequestDto = PersonServiceEntities.getCreatePersonRequestDto();

        personServiceMock.stubFor(WireMock.post(PATH_CREATE_PERSON)
                .willReturn(WireMock.serverError()));

//        Act & Assert
        Assertions.assertThrows(HttpServerErrorException.class,
                () -> personService.createPerson(createPersonRequestDto).block());
    }

    @Test
    public void failOnInvalidDto() {
//        Arrange
        CreatePersonRequestDto createPersonRequestDto = PersonServiceEntities.getCreatePersonRequestDto();

        createPersonRequestDto.setEmail(null);
        createPersonRequestDto.setFirstName("Firstname");
        createPersonRequestDto.setLastName("Lastname");

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> personService.createPerson(createPersonRequestDto).block());
    }

    @Test
    public void failOnNullDto() {
//        Arrange
        CreatePersonRequestDto createPersonRequestDto = null;

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> personService.createPerson(createPersonRequestDto).block());
    }

    @Test
    public void failOnRateLimitExceeded() {
//        Arrange
        CreatePersonRequestDto createPersonRequestDto = PersonServiceEntities.getCreatePersonRequestDto();

        personServiceMock.stubFor(WireMock.post(PATH_CREATE_PERSON)
                .willReturn(WireMock.ok()));

//        Act & Assert
        FallbackAssert.assertThrowsRateLimit(FallbackOperationException.class,
                () -> personService.createPerson(createPersonRequestDto).block());
    }

    @Test
    public void failOnRetryExceeded() {
//        Arrange
        CreatePersonRequestDto createPersonRequestDto = PersonServiceEntities.getCreatePersonRequestDto();

        personServiceMock.stubFor(WireMock.post(PATH_CREATE_PERSON)
                .willReturn(WireMock.ok()));

//        Act & Assert
        FallbackAssert.assertThrowsRetryLimit(FallbackOperationException.class,
                () -> personService.createPerson(createPersonRequestDto).block());
    }
}