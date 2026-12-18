package aq.project.test.it;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.FallbackAssert;
import aq.project._utils.entities.ReservationServiceEntities;
import aq.project._utils.entities.WalletServiceEntities;
import aq.project.dto.CreateWalletRequestDto;
import aq.project.dto.WalletStatus;
import aq.project.dto.WithdrawalWalletRequestDto;
import aq.project.entities.ReservationStatus;
import aq.project.entities.WalletReservation;
import aq.project.exceptions.EntityNotFoundException;
import aq.project.exceptions.WalletBalanceExceededException;
import aq.project.exceptions.FallbackOperationException;
import aq.project.exceptions.WalletBlockedException;
import aq.project.repositories.WalletOperationRepository;
import aq.project.repositories.WalletRepository;
import aq.project.repositories.WalletReservationRepository;
import aq.project.services.WalletService;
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
import java.time.OffsetDateTime;
import java.util.UUID;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class WithdrawalWalletIT {

    @Container
    private static final PostgreSQLContainer POSTGRESQL_CONTAINER = Containers.POSTGRESQL_CONTAINER;

    @Autowired
    private WalletService walletService;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private WalletOperationRepository walletOperationRepository;

    @Autowired
    private WalletReservationRepository walletReservationRepository;

    @DynamicPropertySource
    static void setUpContainerProperties(DynamicPropertyRegistry registry) {
        ContainerPropertiesConfigurer
                .registerApplicationContextPostgresqlContainerProperties(registry, POSTGRESQL_CONTAINER);
    }

    @AfterEach
    public void cleanUpRepositories() {
        walletReservationRepository.deleteAll();
        walletOperationRepository.deleteAll();
        walletRepository.deleteAll();
    }

    @Test
    public void successWithdrawalWallet() {
//        Arrange
        CreateWalletRequestDto createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();
        createWalletRequestDto.setCurrencyCode("RUB");
        createWalletRequestDto.setBalance(BigDecimal.valueOf(80));

        UUID walletId = walletService.createWallet(createWalletRequestDto);

        UUID operationId = UUID.randomUUID();

        BigDecimal withdrawalAmount = BigDecimal.valueOf(50.00);

        WalletReservation walletReservation = ReservationServiceEntities.getWalletReservation();
        walletReservation.setId(operationId);
        walletReservation.setWalletId(walletId);
        walletReservation.setAmount(withdrawalAmount);
        walletReservation.setCurrencyCode("RUB");
        walletReservation.setStatus(ReservationStatus.ACTIVE);
        walletReservation.setExpiresAt(OffsetDateTime.now().plusDays(1));

        walletReservationRepository.save(walletReservation);

        WithdrawalWalletRequestDto withdrawalWalletRequestDto = WalletServiceEntities.getWithdrawalWalletRequestDto();
        withdrawalWalletRequestDto.setOperationId(operationId);
        withdrawalWalletRequestDto.setWalletId(walletId);
        withdrawalWalletRequestDto.setAmount(withdrawalAmount);

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> walletService.withdrawalWallet(withdrawalWalletRequestDto));

        BigDecimal assertBalance = BigDecimal.valueOf(30);
        BigDecimal walletBalance = walletRepository.findById(walletId).get().getBalance();

        Assertions.assertTrue(assertBalance.compareTo(walletBalance) == 0);
    }

    @Test
    public void successOnDuplicateOperationRequest() {
//        Arrange
        CreateWalletRequestDto createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();
        createWalletRequestDto.setCurrencyCode("RUB");
        createWalletRequestDto.setBalance(BigDecimal.valueOf(80.00));

        UUID walletId = walletService.createWallet(createWalletRequestDto);

        UUID operationId = UUID.randomUUID();

        BigDecimal withdrawalAmount = BigDecimal.valueOf(50.00);

        WalletReservation walletReservation = ReservationServiceEntities.getWalletReservation();
        walletReservation.setId(operationId);
        walletReservation.setWalletId(walletId);
        walletReservation.setAmount(withdrawalAmount);
        walletReservation.setCurrencyCode("RUB");
        walletReservation.setStatus(ReservationStatus.ACTIVE);
        walletReservation.setExpiresAt(OffsetDateTime.now().plusDays(1));

        walletReservationRepository.save(walletReservation);

        WithdrawalWalletRequestDto withdrawalWalletRequestDto = WalletServiceEntities.getWithdrawalWalletRequestDto();
        withdrawalWalletRequestDto.setOperationId(operationId);
        withdrawalWalletRequestDto.setWalletId(walletId);
        withdrawalWalletRequestDto.setAmount(withdrawalAmount);

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> walletService.withdrawalWallet(withdrawalWalletRequestDto));
        Assertions.assertDoesNotThrow(() -> walletService.withdrawalWallet(withdrawalWalletRequestDto));

        BigDecimal assertBalance = BigDecimal.valueOf(30);
        BigDecimal walletBalance = walletRepository.findById(walletId).get().getBalance();

        Assertions.assertTrue(assertBalance.compareTo(walletBalance) == 0);
    }

    @Test
    public void failureOnBlockedWallet() {
//        Arrange
        CreateWalletRequestDto createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();
        createWalletRequestDto.setCurrencyCode("RUB");
        createWalletRequestDto.setWalletStatus(WalletStatus.BLOCKED);

        UUID walletId = walletService.createWallet(createWalletRequestDto);

        WithdrawalWalletRequestDto withdrawalWalletRequestDto = WalletServiceEntities.getWithdrawalWalletRequestDto();
        withdrawalWalletRequestDto.setWalletId(walletId);

//        Act & Assert
        Assertions.assertThrows(WalletBlockedException.class,
                () -> walletService.withdrawalWallet(withdrawalWalletRequestDto));
    }

    @Test
    public void failureOnRequestAmountExceededWalletBalance() {
//        Arrange
        CreateWalletRequestDto createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();
        createWalletRequestDto.setCurrencyCode("RUB");
        createWalletRequestDto.setBalance(BigDecimal.valueOf(0.00));

        UUID walletId = walletService.createWallet(createWalletRequestDto);

        UUID operationId = UUID.randomUUID();

        BigDecimal withdrawalAmount = BigDecimal.valueOf(85.00);

        WalletReservation walletReservation = ReservationServiceEntities.getWalletReservation();
        walletReservation.setId(operationId);
        walletReservation.setWalletId(walletId);
        walletReservation.setAmount(withdrawalAmount);
        walletReservation.setCurrencyCode("RUB");
        walletReservation.setStatus(ReservationStatus.ACTIVE);
        walletReservation.setExpiresAt(OffsetDateTime.now().plusDays(1));

        walletReservationRepository.save(walletReservation);

        WithdrawalWalletRequestDto withdrawalWalletRequestDto = WalletServiceEntities.getWithdrawalWalletRequestDto();
        withdrawalWalletRequestDto.setOperationId(operationId);
        withdrawalWalletRequestDto.setWalletId(walletId);
        withdrawalWalletRequestDto.setAmount(withdrawalAmount);

//        Act & Assert
        Assertions.assertThrows(WalletBalanceExceededException.class,
                () -> walletService.withdrawalWallet(withdrawalWalletRequestDto));
    }

    @Test
    public void failureOnInvalidRequestDto() {
//        Arrange
        WithdrawalWalletRequestDto withdrawalWalletRequestDto = WalletServiceEntities.getWithdrawalWalletRequestDto();
        withdrawalWalletRequestDto.setWalletId(null);
        withdrawalWalletRequestDto.setAmount(BigDecimal.valueOf(-10.00));

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> walletService.withdrawalWallet(withdrawalWalletRequestDto));
    }

    @Test
    public void failureOnNotFoundWalletReservation() {
//        Arrange
        CreateWalletRequestDto createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();
        createWalletRequestDto.setCurrencyCode("RUB");
        createWalletRequestDto.setBalance(BigDecimal.valueOf(80));

        UUID walletId = walletService.createWallet(createWalletRequestDto);

        UUID operationId = UUID.randomUUID();

        BigDecimal withdrawalAmount = BigDecimal.valueOf(50.00);

        WithdrawalWalletRequestDto withdrawalWalletRequestDto = WalletServiceEntities.getWithdrawalWalletRequestDto();
        withdrawalWalletRequestDto.setOperationId(operationId);
        withdrawalWalletRequestDto.setWalletId(walletId);
        withdrawalWalletRequestDto.setAmount(withdrawalAmount);

//        Act & Assert
        Assertions.assertThrows(EntityNotFoundException.class,
                () -> walletService.withdrawalWallet(withdrawalWalletRequestDto));
    }

    @Test
    public void failureOnRequestAmountExceededReservedAmount() {
//        Arrange
        CreateWalletRequestDto createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();
        createWalletRequestDto.setCurrencyCode("RUB");
        createWalletRequestDto.setBalance(BigDecimal.valueOf(80));

        UUID walletId = walletService.createWallet(createWalletRequestDto);

        UUID operationId = UUID.randomUUID();

        BigDecimal withdrawalAmount = BigDecimal.valueOf(50.00);
        BigDecimal reservedAmount = BigDecimal.valueOf(30.00);

        WalletReservation walletReservation = ReservationServiceEntities.getWalletReservation();
        walletReservation.setId(operationId);
        walletReservation.setWalletId(walletId);
        walletReservation.setAmount(reservedAmount);
        walletReservation.setCurrencyCode("RUB");
        walletReservation.setStatus(ReservationStatus.ACTIVE);
        walletReservation.setExpiresAt(OffsetDateTime.now().plusDays(1));

        walletReservationRepository.save(walletReservation);

        WithdrawalWalletRequestDto withdrawalWalletRequestDto = WalletServiceEntities.getWithdrawalWalletRequestDto();
        withdrawalWalletRequestDto.setOperationId(operationId);
        withdrawalWalletRequestDto.setWalletId(walletId);
        withdrawalWalletRequestDto.setAmount(withdrawalAmount);

//        Act & Assert
        Assertions.assertThrows(WalletBalanceExceededException.class,
                () -> walletService.withdrawalWallet(withdrawalWalletRequestDto));
    }

    @Test
    public void failureOnRateLimitExceeded() {
//        Arrange
        CreateWalletRequestDto createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();
        createWalletRequestDto.setCurrencyCode("RUB");
        createWalletRequestDto.setBalance(BigDecimal.valueOf(80));

        UUID walletId = walletService.createWallet(createWalletRequestDto);

        UUID operationId = UUID.randomUUID();

        BigDecimal withdrawalAmount = BigDecimal.valueOf(50.00);

        WalletReservation walletReservation = ReservationServiceEntities.getWalletReservation();
        walletReservation.setId(operationId);
        walletReservation.setWalletId(walletId);
        walletReservation.setAmount(withdrawalAmount);
        walletReservation.setCurrencyCode("RUB");
        walletReservation.setStatus(ReservationStatus.ACTIVE);
        walletReservation.setExpiresAt(OffsetDateTime.now().plusDays(1));

        walletReservationRepository.save(walletReservation);

        WithdrawalWalletRequestDto withdrawalWalletRequestDto = WalletServiceEntities.getWithdrawalWalletRequestDto();
        withdrawalWalletRequestDto.setOperationId(operationId);
        withdrawalWalletRequestDto.setWalletId(walletId);
        withdrawalWalletRequestDto.setAmount(withdrawalAmount);

//        Act & Assert
        FallbackAssert.assertThrowsRateLimit(FallbackOperationException.class,
                () -> walletService.withdrawalWallet(withdrawalWalletRequestDto));
    }
}