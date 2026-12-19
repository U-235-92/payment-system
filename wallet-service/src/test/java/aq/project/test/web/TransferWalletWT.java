package aq.project.test.web;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.entities.ReservationServiceEntities;
import aq.project._utils.entities.WalletServiceEntities;
import aq.project.dto.CreateWalletRequestDto;
import aq.project.dto.TransferWalletRequestDto;
import aq.project.entities.ReservationStatus;
import aq.project.entities.WalletReservation;
import aq.project.repositories.WalletReservationRepository;
import aq.project.services.WalletService;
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
import java.time.OffsetDateTime;
import java.util.UUID;

import static aq.project.controller.WalletRestControllerApi.PATH_TRANSFER_WALLET;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@DirtiesContext
@AutoConfigureMockMvc
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TransferWalletWT {

    @Container
    private static final PostgreSQLContainer POSTGRESQL_CONTAINER = Containers.POSTGRESQL_CONTAINER;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WalletService walletService;

    @Autowired
    private WalletReservationRepository walletReservationRepository;

    @DynamicPropertySource
    static void setUpContainerProperties(DynamicPropertyRegistry registry) {
        ContainerPropertiesConfigurer
                .registerApplicationContextPostgresqlContainerProperties(registry, POSTGRESQL_CONTAINER);
    }

    @Test
    @WithMockUser(username = "user", password = "secret")
    public void successCreateWallet() throws Exception {
//        Arrange
        String xTraceIdKey = "x-trace-id";
        String xTraceIdValue = UUID.randomUUID().toString();

        CreateWalletRequestDto createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();
        createWalletRequestDto.setCurrencyCode("RUB");
        createWalletRequestDto.setBalance(BigDecimal.valueOf(80.00));

        UUID sourceWalletId = walletService.createWallet(createWalletRequestDto);

        createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();
        createWalletRequestDto.setCurrencyCode("RUB");
        createWalletRequestDto.setBalance(BigDecimal.valueOf(50.00));

        UUID targetWalletId = walletService.createWallet(createWalletRequestDto);

        UUID operationId = UUID.randomUUID();

        BigDecimal transferAmount = BigDecimal.valueOf(30.00);

        WalletReservation walletReservation = ReservationServiceEntities.getWalletReservation();
        walletReservation.setId(operationId);
        walletReservation.setWalletId(sourceWalletId);
        walletReservation.setAmount(transferAmount);
        walletReservation.setCurrencyCode("RUB");
        walletReservation.setStatus(ReservationStatus.ACTIVE);
        walletReservation.setExpiresAt(OffsetDateTime.now().plusDays(1));

        walletReservationRepository.save(walletReservation);

        TransferWalletRequestDto transferWalletRequestDto = WalletServiceEntities.getTransferWalletRequestDto();
        transferWalletRequestDto.setOperationId(operationId);
        transferWalletRequestDto.setTransferAmount(transferAmount);
        transferWalletRequestDto.setTotalAmount(transferAmount);
        transferWalletRequestDto.setSourceWalletId(sourceWalletId);
        transferWalletRequestDto.setTargetWalletId(targetWalletId);

        String json = objectMapper.writeValueAsString(transferWalletRequestDto);

//        Act & Assert
        mockMvc.perform(post(PATH_TRANSFER_WALLET)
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

        CreateWalletRequestDto createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();
        createWalletRequestDto.setCurrencyCode("RUB");
        createWalletRequestDto.setBalance(BigDecimal.valueOf(80.00));

        UUID sourceWalletId = walletService.createWallet(createWalletRequestDto);

        createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();
        createWalletRequestDto.setCurrencyCode("RUB");
        createWalletRequestDto.setBalance(BigDecimal.valueOf(50.00));

        UUID targetWalletId = walletService.createWallet(createWalletRequestDto);

        UUID operationId = UUID.randomUUID();

        BigDecimal transferAmount = BigDecimal.valueOf(30.00);

        WalletReservation walletReservation = ReservationServiceEntities.getWalletReservation();
        walletReservation.setId(operationId);
        walletReservation.setWalletId(sourceWalletId);
        walletReservation.setAmount(transferAmount);
        walletReservation.setCurrencyCode("RUB");
        walletReservation.setStatus(ReservationStatus.ACTIVE);
        walletReservation.setExpiresAt(OffsetDateTime.now().plusDays(1));

        walletReservationRepository.save(walletReservation);

        TransferWalletRequestDto transferWalletRequestDto = WalletServiceEntities.getTransferWalletRequestDto();
        transferWalletRequestDto.setOperationId(operationId);
        transferWalletRequestDto.setTransferAmount(transferAmount);
        transferWalletRequestDto.setTotalAmount(transferAmount);
        transferWalletRequestDto.setSourceWalletId(sourceWalletId);
        transferWalletRequestDto.setTargetWalletId(targetWalletId);

        String json = objectMapper.writeValueAsString(transferWalletRequestDto);

//        Act & Assert
        mockMvc.perform(post(PATH_TRANSFER_WALLET)
                        .header(xTraceIdKey, xTraceIdValue)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isUnauthorized());
    }
}