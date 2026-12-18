package aq.project.test.web;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.entities.ReservationServiceEntities;
import aq.project._utils.entities.WalletServiceEntities;
import aq.project.dto.ReserveReservationRequestDto;
import aq.project.entities.Wallet;
import aq.project.repositories.WalletRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.UUID;

import static aq.project.controller.ReservationRestControllerApi.PATH_RESERVE_AMOUNT;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@DirtiesContext
@AutoConfigureMockMvc
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ReserveWalletReservationWT {

    @Container
    private static final PostgreSQLContainer POSTGRESQL_CONTAINER = Containers.POSTGRESQL_CONTAINER;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WalletRepository walletRepository;

    @DynamicPropertySource
    static void setUpContainerProperties(DynamicPropertyRegistry registry) {
        ContainerPropertiesConfigurer
                .registerApplicationContextPostgresqlContainerProperties(registry, POSTGRESQL_CONTAINER);
    }

    @Test
    @WithMockUser(username = "user", password = "secret")
    public void successReserveWalletReservation() throws Exception {
//        Arrange
        String xTraceIdKey = "x-trace-id";
        String xTraceIdValue = UUID.randomUUID().toString();

        Wallet newWallet = WalletServiceEntities.getWallet();
        newWallet.getWalletType().setCurrencyCode("RUB");

        Wallet wallet = walletRepository.save(newWallet);

        ReserveReservationRequestDto reserveReservationRequestDto = ReservationServiceEntities
                .getReserveReservationRequestDto();
        reserveReservationRequestDto.setWalletId(wallet.getId());
        reserveReservationRequestDto.setAmount(BigDecimal.valueOf(20.00));
        reserveReservationRequestDto.setCurrencyCode("RUB");

        String json = objectMapper.writeValueAsString(reserveReservationRequestDto);

//        Act & Assert
        mockMvc.perform(post(PATH_RESERVE_AMOUNT)
                        .header(xTraceIdKey, xTraceIdValue)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk());
    }

    @Test
    public void failOnUnauthorizedRequest() throws Exception {
        //        Arrange
        String xTraceIdKey = "x-trace-id";
        String xTraceIdValue = UUID.randomUUID().toString();

        Wallet newWallet = WalletServiceEntities.getWallet();
        newWallet.getWalletType().setCurrencyCode("RUB");

        Wallet wallet = walletRepository.save(newWallet);

        ReserveReservationRequestDto reserveReservationRequestDto = ReservationServiceEntities
                .getReserveReservationRequestDto();
        reserveReservationRequestDto.setWalletId(wallet.getId());
        reserveReservationRequestDto.setAmount(BigDecimal.valueOf(20.00));
        reserveReservationRequestDto.setCurrencyCode("RUB");

        String json = objectMapper.writeValueAsString(reserveReservationRequestDto);

//        Act & Assert
        mockMvc.perform(post(PATH_RESERVE_AMOUNT)
                        .header(xTraceIdKey, xTraceIdValue)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isUnauthorized());
    }
}