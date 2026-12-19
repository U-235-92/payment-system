package aq.project.test.it;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.FallbackAssert;
import aq.project._utils.entities.ReservationServiceEntities;
import aq.project._utils.entities.WalletServiceEntities;
import aq.project.dto.ReserveReservationRequestDto;
import aq.project.entities.Wallet;
import aq.project.exceptions.EntityNotFoundException;
import aq.project.exceptions.FallbackOperationException;
import aq.project.exceptions.InvalidCurrencyCodeException;
import aq.project.exceptions.ReservationAmountExceededException;
import aq.project.repositories.WalletRepository;
import aq.project.repositories.WalletReservationRepository;
import aq.project.services.ReservationService;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ReserveWalletReservationIT {

    @Container
    private static final PostgreSQLContainer POSTGRESQL_CONTAINER = Containers.POSTGRESQL_CONTAINER;

    @Autowired
    private WalletReservationRepository walletReservationRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private ReservationService reservationService;

    @DynamicPropertySource
    static void setUpContainerProperties(DynamicPropertyRegistry registry) {
        ContainerPropertiesConfigurer
                .registerApplicationContextPostgresqlContainerProperties(registry, POSTGRESQL_CONTAINER);
    }

    @AfterEach
    public void cleanUpRepositories() {
        walletReservationRepository.deleteAll();
        walletRepository.deleteAll();
    }

    @Test
    public void successReserveWalletReservation() {
//        Arrange
        Wallet newWallet = WalletServiceEntities.getWallet();
        newWallet.getWalletType().setCurrencyCode("RUB");

        Wallet wallet = walletRepository.save(newWallet);

        ReserveReservationRequestDto reserveReservationRequestDto = ReservationServiceEntities
                .getReserveReservationRequestDto();
        reserveReservationRequestDto.setWalletId(wallet.getId());
        reserveReservationRequestDto.setAmount(BigDecimal.valueOf(20.00));
        reserveReservationRequestDto.setCurrencyCode("RUB");

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> reservationService.reserveWalletReservation(reserveReservationRequestDto));
    }

    @Test
    public void successOnDuplicateRequest() {
//        Arrange
        UUID operationId = UUID.randomUUID();

        Wallet newWallet = WalletServiceEntities.getWallet();
        newWallet.getWalletType().setCurrencyCode("RUB");

        Wallet wallet = walletRepository.save(newWallet);

        ReserveReservationRequestDto reserveReservationRequestDto = ReservationServiceEntities
                .getReserveReservationRequestDto();
        reserveReservationRequestDto.setOperationId(operationId);
        reserveReservationRequestDto.setWalletId(wallet.getId());
        reserveReservationRequestDto.setAmount(BigDecimal.valueOf(20.00));
        reserveReservationRequestDto.setCurrencyCode("RUB");

        ReserveReservationRequestDto reserveReservationRequestDtoDuplicate = ReservationServiceEntities
                .getReserveReservationRequestDto();
        reserveReservationRequestDtoDuplicate.setOperationId(operationId);
        reserveReservationRequestDtoDuplicate.setWalletId(wallet.getId());
        reserveReservationRequestDtoDuplicate.setAmount(BigDecimal.valueOf(50.00));
        reserveReservationRequestDtoDuplicate.setCurrencyCode("RUB");

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> reservationService.reserveWalletReservation(reserveReservationRequestDto));

        Assertions.assertDoesNotThrow(() -> reservationService.reserveWalletReservation(reserveReservationRequestDtoDuplicate));

        BigDecimal guessReservedAmount = walletReservationRepository.findReservedAmount(operationId).get();

        Assertions.assertTrue(guessReservedAmount.compareTo(reserveReservationRequestDto.getAmount()) == 0);
    }

    @Test
    public void successOnConcurrentRequestByWalletId() {
//        Arrange
        Wallet newWallet = WalletServiceEntities.getWallet();
        newWallet.setBalance(BigDecimal.valueOf(100.00));
        newWallet.getWalletType().setCurrencyCode("RUB");

        Wallet wallet = walletRepository.save(newWallet);

        ReserveReservationRequestDto firstReserveReservationRequestDto = ReservationServiceEntities
                .getReserveReservationRequestDto();
        firstReserveReservationRequestDto.setWalletId(wallet.getId());
        firstReserveReservationRequestDto.setAmount(BigDecimal.valueOf(20.00));
        firstReserveReservationRequestDto.setCurrencyCode("RUB");

        ReserveReservationRequestDto secondReserveReservationRequestDto = ReservationServiceEntities
                .getReserveReservationRequestDto();
        secondReserveReservationRequestDto.setWalletId(wallet.getId());
        secondReserveReservationRequestDto.setAmount(BigDecimal.valueOf(20.00));
        secondReserveReservationRequestDto.setCurrencyCode("RUB");

//        Act & Assert
        try(ExecutorService executorService = Executors.newFixedThreadPool(2)) {
            Assertions.assertDoesNotThrow(() -> executorService.execute(() -> reservationService
                    .reserveWalletReservation(firstReserveReservationRequestDto)));

            Assertions.assertDoesNotThrow(() -> executorService.execute(() -> reservationService
                    .reserveWalletReservation(secondReserveReservationRequestDto)));

        } catch (Exception e) {
            throw e;
        }

        Assertions.assertTrue(reservationService.getWalletReservationTotalAmount(wallet.getId())
                .compareTo(BigDecimal.valueOf(40.00)) == 0);
    }

    @Test
    public void failureOnWalletNotFound() {
//        Arrange
        ReserveReservationRequestDto reserveReservationRequestDto = ReservationServiceEntities
                .getReserveReservationRequestDto();

//        Act & Assert
        Assertions.assertThrows(EntityNotFoundException.class,
                () -> reservationService.reserveWalletReservation(reserveReservationRequestDto));
    }

    @Test
    public void failureOnMismatchCurrencies() {
//        Arrange
        Wallet newWallet = WalletServiceEntities.getWallet();
        newWallet.getWalletType().setCurrencyCode("USD");

        Wallet wallet = walletRepository.save(newWallet);

        ReserveReservationRequestDto reserveReservationRequestDto = ReservationServiceEntities
                .getReserveReservationRequestDto();
        reserveReservationRequestDto.setCurrencyCode("RUB");
        reserveReservationRequestDto.setWalletId(wallet.getId());

//        Act & Assert
        Assertions.assertThrows(InvalidCurrencyCodeException.class,
                () -> reservationService.reserveWalletReservation(reserveReservationRequestDto));
    }

    @Test
    public void failureOnReservationAmountWasExceeded() {
//        Arrange
        Wallet newWallet = WalletServiceEntities.getWallet();
        newWallet.setBalance(BigDecimal.valueOf(100.00));
        newWallet.getWalletType().setCurrencyCode("RUB");

        Wallet wallet = walletRepository.save(newWallet);

        ReserveReservationRequestDto reserveReservationRequestDto = ReservationServiceEntities
                .getReserveReservationRequestDto();
        reserveReservationRequestDto.setWalletId(wallet.getId());
        reserveReservationRequestDto.setAmount(BigDecimal.valueOf(500.00));
        reserveReservationRequestDto.setCurrencyCode("RUB");

//        Act & Assert
        Assertions.assertThrows(ReservationAmountExceededException.class,
                () -> reservationService.reserveWalletReservation(reserveReservationRequestDto));
    }

    @Test
    public void failureOnInvalidRequest() {
//        Arrange
        ReserveReservationRequestDto reserveReservationRequestDto = ReservationServiceEntities
                .getReserveReservationRequestDto();
        reserveReservationRequestDto.setAmount(BigDecimal.valueOf(-500.00));
        reserveReservationRequestDto.setCurrencyCode("INVALID");

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> reservationService.reserveWalletReservation(reserveReservationRequestDto));
    }

    @Test
    public void failureOnRateLimitExceeded() {
//        Arrange
        Wallet newWallet = WalletServiceEntities.getWallet();
        newWallet.getWalletType().setCurrencyCode("RUB");

        Wallet wallet = walletRepository.save(newWallet);

        UUID operationId = UUID.randomUUID();

        ReserveReservationRequestDto reserveReservationRequestDto = ReservationServiceEntities
                .getReserveReservationRequestDto();
        reserveReservationRequestDto.setOperationId(operationId);
        reserveReservationRequestDto.setWalletId(wallet.getId());
        reserveReservationRequestDto.setAmount(BigDecimal.valueOf(20.00));
        reserveReservationRequestDto.setCurrencyCode("RUB");

//        Act & Assert
        FallbackAssert.assertThrowsRateLimit(FallbackOperationException.class,
                () -> reservationService.reserveWalletReservation(reserveReservationRequestDto));
    }
}