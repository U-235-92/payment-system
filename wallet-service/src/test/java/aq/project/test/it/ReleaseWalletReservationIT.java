package aq.project.test.it;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.FallbackAssert;
import aq.project._utils.entities.ReservationServiceEntities;
import aq.project._utils.entities.WalletServiceEntities;
import aq.project.dto.ReleaseReservationRequestDto;
import aq.project.entities.ReservationStatus;
import aq.project.entities.Wallet;
import aq.project.entities.WalletReservation;
import aq.project.exceptions.EntityNotFoundException;
import aq.project.exceptions.FallbackOperationException;
import aq.project.exceptions.ReservationExpiredException;
import aq.project.exceptions.ReservationStatusInvalidException;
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

import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ReleaseWalletReservationIT {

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
    public void successReleaseWalletReservation() {
//        Arrange
        Wallet newWallet = WalletServiceEntities.getWallet();
        newWallet.getWalletType().setCurrencyCode("RUB");

        Wallet wallet = walletRepository.save(newWallet);

        UUID operationId = UUID.randomUUID();
        UUID walletId = wallet.getId();

        WalletReservation walletReservation = ReservationServiceEntities.getWalletReservation();
        walletReservation.setId(operationId);
        walletReservation.setWalletId(walletId);
        walletReservation.setStatus(ReservationStatus.ACTIVE);
        walletReservation.setExpiresAt(OffsetDateTime.now().plusDays(1));

        walletReservationRepository.save(walletReservation);

        ReleaseReservationRequestDto releaseReservationRequestDto = ReservationServiceEntities
                .getReleaseReservationRequestDto();
        releaseReservationRequestDto.setOperationId(operationId);
        releaseReservationRequestDto.setWalletId(walletId);

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> reservationService.releaseWalletReservation(releaseReservationRequestDto));
    }

    @Test
    public void failureOnWalletReservationNotFound() {
//        Arrange
        Wallet newWallet = WalletServiceEntities.getWallet();
        newWallet.getWalletType().setCurrencyCode("RUB");

        Wallet wallet = walletRepository.save(newWallet);

        UUID operationId = UUID.randomUUID();
        UUID walletId = wallet.getId();

        ReleaseReservationRequestDto releaseReservationRequestDto = ReservationServiceEntities
                .getReleaseReservationRequestDto();
        releaseReservationRequestDto.setOperationId(operationId);
        releaseReservationRequestDto.setWalletId(walletId);

//        Act & Assert
        Assertions.assertThrows(EntityNotFoundException.class,
                () -> reservationService.releaseWalletReservation(releaseReservationRequestDto));
    }

    @Test
    public void failureOnIncorrectStatus() {
//        Arrange
        Wallet newWallet = WalletServiceEntities.getWallet();
        newWallet.getWalletType().setCurrencyCode("RUB");

        Wallet wallet = walletRepository.save(newWallet);

        UUID operationId = UUID.randomUUID();
        UUID walletId = wallet.getId();

        WalletReservation walletReservation = ReservationServiceEntities.getWalletReservation();
        walletReservation.setId(operationId);
        walletReservation.setWalletId(walletId);
        walletReservation.setStatus(ReservationStatus.COMMITTED);
        walletReservation.setExpiresAt(OffsetDateTime.now().plusDays(1));

        walletReservationRepository.save(walletReservation);

        ReleaseReservationRequestDto releaseReservationRequestDto = ReservationServiceEntities
                .getReleaseReservationRequestDto();
        releaseReservationRequestDto.setOperationId(operationId);
        releaseReservationRequestDto.setWalletId(walletId);

//        Act & Assert
        Assertions.assertThrows(ReservationStatusInvalidException.class,
                () -> reservationService.releaseWalletReservation(releaseReservationRequestDto));
    }

    @Test
    public void failureOnWalletReservationExpired() {
//        Arrange
        Wallet newWallet = WalletServiceEntities.getWallet();
        newWallet.getWalletType().setCurrencyCode("RUB");

        Wallet wallet = walletRepository.save(newWallet);

        UUID operationId = UUID.randomUUID();
        UUID walletId = wallet.getId();

        WalletReservation walletReservation = ReservationServiceEntities.getWalletReservation();
        walletReservation.setId(operationId);
        walletReservation.setWalletId(walletId);
        walletReservation.setStatus(ReservationStatus.ACTIVE);
        walletReservation.setExpiresAt(OffsetDateTime.now().minusDays(1));

        walletReservationRepository.save(walletReservation);

        ReleaseReservationRequestDto releaseReservationRequestDto = ReservationServiceEntities
                .getReleaseReservationRequestDto();
        releaseReservationRequestDto.setOperationId(operationId);
        releaseReservationRequestDto.setWalletId(walletId);

//        Act & Assert
        Assertions.assertThrows(ReservationExpiredException.class,
                () -> reservationService.releaseWalletReservation(releaseReservationRequestDto));
    }

    @Test
    public void failureOnInvalidRequest() {
//        Arrange
        Wallet newWallet = WalletServiceEntities.getWallet();
        newWallet.getWalletType().setCurrencyCode("RUB");

        Wallet wallet = walletRepository.save(newWallet);

        UUID walletId = wallet.getId();

        ReleaseReservationRequestDto releaseReservationRequestDto = ReservationServiceEntities
                .getReleaseReservationRequestDto();
        releaseReservationRequestDto.setOperationId(null);
        releaseReservationRequestDto.setWalletId(walletId);

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> reservationService.releaseWalletReservation(releaseReservationRequestDto));
    }

    @Test
    public void failureOnDuplicateRequest() {
//        Arrange
        Wallet newWallet = WalletServiceEntities.getWallet();
        newWallet.getWalletType().setCurrencyCode("RUB");

        Wallet wallet = walletRepository.save(newWallet);

        UUID operationId = UUID.randomUUID();
        UUID walletId = wallet.getId();

        WalletReservation walletReservation = ReservationServiceEntities.getWalletReservation();
        walletReservation.setId(operationId);
        walletReservation.setWalletId(walletId);
        walletReservation.setStatus(ReservationStatus.ACTIVE);
        walletReservation.setExpiresAt(OffsetDateTime.now().plusDays(1));

        walletReservationRepository.save(walletReservation);

        ReleaseReservationRequestDto releaseReservationRequestDto = ReservationServiceEntities
                .getReleaseReservationRequestDto();
        releaseReservationRequestDto.setOperationId(operationId);
        releaseReservationRequestDto.setWalletId(walletId);

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> reservationService
                .releaseWalletReservation(releaseReservationRequestDto));

        Assertions.assertThrows(ReservationStatusInvalidException.class,
                () -> reservationService.releaseWalletReservation(releaseReservationRequestDto));
    }

    @Test
    public void failureOnParallelRequest() throws InterruptedException {
//        Arrange
        Wallet newWallet = WalletServiceEntities.getWallet();
        newWallet.getWalletType().setCurrencyCode("RUB");

        Wallet wallet = walletRepository.save(newWallet);

        UUID operationId = UUID.randomUUID();
        UUID walletId = wallet.getId();

        WalletReservation walletReservation = ReservationServiceEntities.getWalletReservation();
        walletReservation.setId(operationId);
        walletReservation.setWalletId(walletId);
        walletReservation.setStatus(ReservationStatus.ACTIVE);
        walletReservation.setExpiresAt(OffsetDateTime.now().plusDays(1));

        walletReservationRepository.save(walletReservation);

        ReleaseReservationRequestDto releaseReservationRequestDto = ReservationServiceEntities
                .getReleaseReservationRequestDto();
        releaseReservationRequestDto.setOperationId(operationId);
        releaseReservationRequestDto.setWalletId(walletId);

//        Act & Assert
        try(ExecutorService executorService = Executors.newFixedThreadPool(1)) {
            Assertions.assertDoesNotThrow(() -> executorService.execute(() -> reservationService
                    .releaseWalletReservation(releaseReservationRequestDto)));

            Thread.sleep(50);

            Assertions.assertThrows(ReservationStatusInvalidException.class,
                    () -> reservationService.releaseWalletReservation(releaseReservationRequestDto));
        }
    }

    @Test
    public void failureOnRateLimitExceeded() {
//        Arrange
        Wallet newWallet = WalletServiceEntities.getWallet();
        newWallet.getWalletType().setCurrencyCode("RUB");

        Wallet wallet = walletRepository.save(newWallet);

        UUID operationId = UUID.randomUUID();
        UUID walletId = wallet.getId();

        WalletReservation walletReservation = ReservationServiceEntities.getWalletReservation();
        walletReservation.setId(operationId);
        walletReservation.setWalletId(walletId);
        walletReservation.setStatus(ReservationStatus.ACTIVE);
        walletReservation.setExpiresAt(OffsetDateTime.now().plusDays(1));

        walletReservationRepository.save(walletReservation);

        ReleaseReservationRequestDto releaseReservationRequestDto = ReservationServiceEntities
                .getReleaseReservationRequestDto();
        releaseReservationRequestDto.setOperationId(operationId);
        releaseReservationRequestDto.setWalletId(walletId);

//        Act & Assert
        FallbackAssert.assertThrowsRateLimit(FallbackOperationException.class,
                () -> reservationService.releaseWalletReservation(releaseReservationRequestDto));
    }
}