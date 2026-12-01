package aq.project.web._util;

import aq.project._utils.entities.PersonServiceEntities;
import aq.project.dto.LoginPersonRequestDto;
import aq.project.dto.TokenResponseDto;
import aq.project.services.PersonService;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.test.web.reactive.server.WebTestClient;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class WebTestUtil {

    public static String authorize(
            PersonService personService
    ) {
        LoginPersonRequestDto loginPersonRequestDto = PersonServiceEntities.getLoginPersonRequestDto();

        TokenResponseDto tokenResponseDto = personService.loginPerson(loginPersonRequestDto).block();

        return tokenResponseDto.getAccessToken();
    }

    public static void testGetOkRequest(
            WebTestClient webTestClient,
            String path,
            String authorization
    ) {
        webTestClient.get()
                .uri(path)
                .header("Authorization", authorization)
                .exchange()
                .expectStatus()
                .isOk();
    }

    public static void testGetUnauthorizedRequest(
            WebTestClient webTestClient,
            String path
    ) {
        webTestClient.get()
                .uri(path)
                .exchange()
                .expectStatus()
                .isUnauthorized();
    }

    public static void testPostOkRequest(
            WebTestClient webTestClient,
            String path,
            String authorization,
            Object body
    ) {
        if(body != null) {
            testPostOkRequestWithBody(webTestClient, path, authorization, body);
            return;
        }
        testPostOkRequestWithNoBody(webTestClient, path, authorization);
    }

    private static void testPostOkRequestWithBody(
            WebTestClient webTestClient,
            String path,
            String authorization,
            Object body
    ) {
        webTestClient.post()
                .uri(path)
                .header("Authorization", authorization)
                .bodyValue(body)
                .exchange()
                .expectStatus()
                .isOk();
    }

    private static void testPostOkRequestWithNoBody(
            WebTestClient webTestClient,
            String path,
            String authorization
    ) {
        webTestClient.post()
                .uri(path)
                .header("Authorization", authorization)
                .exchange()
                .expectStatus()
                .isOk();
    }

    public static void testPostUnauthorizedRequest(
            WebTestClient webTestClient,
            String path,
            Object body
    ) {
        if(body != null) {
            testPostUnauthorizedRequestWithBody(webTestClient, path, body);
            return;
        }
        testPostUnauthorizedRequestWithNoBody(webTestClient, path);
    }

    private static void testPostUnauthorizedRequestWithBody(
            WebTestClient webTestClient,
            String path,
            Object body
    ) {
        webTestClient.post()
                .uri(path)
                .bodyValue(body)
                .exchange()
                .expectStatus()
                .isUnauthorized();
    }

    private static void testPostUnauthorizedRequestWithNoBody(
            WebTestClient webTestClient,
            String path
    ) {
        webTestClient.post()
                .uri(path)
                .exchange()
                .expectStatus()
                .isUnauthorized();
    }

    public static void testDeleteOkRequest(
            WebTestClient webTestClient,
            String path,
            String authorization
    ) {
        webTestClient.delete()
                .uri(path)
                .header("Authorization", authorization)
                .exchange()
                .expectStatus()
                .isOk();
    }

    public static void testDeleteUnauthorizedRequest(
            WebTestClient webTestClient,
            String path
    ) {
        webTestClient.delete()
                .uri(path)
                .exchange()
                .expectStatus()
                .isUnauthorized();
    }
}