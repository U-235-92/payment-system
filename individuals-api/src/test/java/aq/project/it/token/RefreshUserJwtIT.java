package aq.project.it.token;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.entities.PersonServiceEntities;
import aq.project.dto.LoginPersonRequestDto;
import aq.project.dto.TokenRequestDto;
import aq.project.dto.TokenResponseDto;
import aq.project.services.PersonService;
import aq.project.services.TokenService;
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

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.Scanner;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class RefreshUserJwtIT {

    @Container
    private static final KeycloakContainer KEYCLOAK_CONTAINER = Containers.KEYCLOAK_CONTAINER;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private PersonService personService;

    @DynamicPropertySource
    static void setUpContainerProperties(DynamicPropertyRegistry registry) {
        ContainerPropertiesConfigurer
                .registerApplicationContextKeycloakContainerProperties(registry, KEYCLOAK_CONTAINER);
    }

    @Test
    public void successRefreshToken() {
//        Arrange
        LoginPersonRequestDto loginPersonRequestDto = PersonServiceEntities.getLoginPersonRequestDto();

        TokenResponseDto tokenResponseDto = personService.loginPerson(loginPersonRequestDto).block();

        String refreshJwt = tokenResponseDto.getRefreshToken();

        TokenRequestDto tokenRequestDto = new TokenRequestDto(refreshJwt);

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> tokenService.refreshUserJwt(tokenRequestDto).block());
    }

    @Test
    public void failureOnExpiredRefreshToken() throws FileNotFoundException {
//        Arrange
        Scanner scanner = new Scanner(new FileInputStream("src/test/resources/expired-refresh-token.txt"));

        String refreshJwt = scanner.nextLine();

        TokenRequestDto tokenRequestDto = new TokenRequestDto(refreshJwt);

        scanner.close();

//        Act & Assert
        Assertions.assertThrows(HttpClientErrorException.class,
                () -> tokenService.refreshUserJwt(tokenRequestDto).block());
    }

    @Test
    public void failureOnInvalidDto() {
//        Arrange
        TokenRequestDto tokenRequestDto = new TokenRequestDto(null);

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> tokenService.refreshUserJwt(tokenRequestDto).block());
    }
}