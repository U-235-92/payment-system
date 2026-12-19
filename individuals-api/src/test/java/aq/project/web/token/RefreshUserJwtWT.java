package aq.project.web.token;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.entities.PersonServiceEntities;
import aq.project.dto.LoginPersonRequestDto;
import aq.project.dto.TokenRequestDto;
import aq.project.dto.TokenResponseDto;
import aq.project.services.PersonService;
import aq.project.utils.jwt.JwtUtil;
import aq.project.web._util.WebTestUtil;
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

import static aq.project.controller.TokenRestControllerApi.PATH_REFRESH_TOKEN;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@AutoConfigureWebTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class RefreshUserJwtWT {

    @Container
    private static final KeycloakContainer KEYCLOAK_CONTAINER = Containers.KEYCLOAK_CONTAINER;

    @Autowired
    private WebTestClient webTestClient;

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

        String authorization = JwtUtil.toBearerToken(tokenResponseDto.getAccessToken());

//        Act & Assert
        WebTestUtil.testPostOkRequest(webTestClient, PATH_REFRESH_TOKEN, authorization, tokenRequestDto);
    }

    @Test
    public void failureOnUnauthorizedRequest() {
//        Arrange
        LoginPersonRequestDto loginPersonRequestDto = PersonServiceEntities.getLoginPersonRequestDto();

        TokenResponseDto tokenResponseDto = personService.loginPerson(loginPersonRequestDto).block();

        String refreshJwt = tokenResponseDto.getRefreshToken();

        TokenRequestDto tokenRequestDto = new TokenRequestDto(refreshJwt);

//        Act & Assert
        WebTestUtil.testPostUnauthorizedRequest(webTestClient, PATH_REFRESH_TOKEN, tokenRequestDto);
    }
}