package aq.project.test.it;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.FallbackAssert;
import aq.project._utils.entities.ReservationServiceEntities;
import aq.project._utils.entities.WalletServiceEntities;
import aq.project.dto.CreateWalletRequestDto;
import aq.project.dto.TransferWalletRequestDto;
import aq.project.dto.WalletStatus;
import aq.project.entities.ReservationStatus;
import aq.project.entities.WalletReservation;
import aq.project.exceptions.*;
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
public class TransferWalletIT {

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

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> walletService.transferWallet(transferWalletRequestDto));

        BigDecimal walletAssertBalance = BigDecimal.valueOf(50.00);
        BigDecimal walletBalance = walletRepository.findById(sourceWalletId).get().getBalance();

        BigDecimal targetWalletAssertBalance = BigDecimal.valueOf(80.00);
        BigDecimal targetWalletBalance = walletRepository.findById(targetWalletId).get().getBalance();

        Assertions.assertTrue(walletAssertBalance.compareTo(walletBalance) == 0);
        Assertions.assertTrue(targetWalletAssertBalance.compareTo(targetWalletBalance) == 0);
    }

    @Test
    public void successOnDuplicateOperationRequest() {
//        Arrange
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

//        Act & Assert
        walletService.transferWallet(transferWalletRequestDto);
        walletService.transferWallet(transferWalletRequestDto);

        BigDecimal walletAssertBalance = BigDecimal.valueOf(50.00);
        BigDecimal walletBalance = walletRepository.findById(sourceWalletId).get().getBalance();

        BigDecimal targetWalletAssertBalance = BigDecimal.valueOf(80.00);
        BigDecimal targetWalletBalance = walletRepository.findById(targetWalletId).get().getBalance();

        Assertions.assertTrue(walletAssertBalance.compareTo(walletBalance) == 0);
        Assertions.assertTrue(targetWalletAssertBalance.compareTo(targetWalletBalance) == 0);
    }

    @Test
    public void failureOnBlockedWallet() {
//        Arrange
        CreateWalletRequestDto createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();
        createWalletRequestDto.setCurrencyCode("RUB");
        createWalletRequestDto.setWalletStatus(WalletStatus.BLOCKED);

        UUID sourceWalletId = walletService.createWallet(createWalletRequestDto);

        createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();
        createWalletRequestDto.setCurrencyCode("RUB");
        UUID targetWalletId = walletService.createWallet(createWalletRequestDto);

        BigDecimal transferAmount = BigDecimal.valueOf(30.00);

        TransferWalletRequestDto transferWalletRequestDto = WalletServiceEntities.getTransferWalletRequestDto();
        transferWalletRequestDto.setTransferAmount(transferAmount);
        transferWalletRequestDto.setTotalAmount(transferAmount);
        transferWalletRequestDto.setSourceWalletId(sourceWalletId);
        transferWalletRequestDto.setTargetWalletId(targetWalletId);

//        Act & Assert
        Assertions.assertThrows(WalletBlockedException.class,
                () -> walletService.transferWallet(transferWalletRequestDto));
    }

    @Test
    public void failureOnRequestAmountExceededWalletBalance() {
//        Arrange
        CreateWalletRequestDto createWalletRequestDto = WalletServiceEntities.getCreateWalletRequestDto();
        createWalletRequestDto.setCurrencyCode("RUB");
        createWalletRequestDto.setBalance(BigDecimal.valueOf(0.00));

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

//        Act & Assert
        Assertions.assertThrows(WalletBalanceExceededException.class,
                () -> walletService.transferWallet(transferWalletRequestDto));
    }

    @Test
    public void failureOnInvalidRequestDto() {
//        Arrange
        TransferWalletRequestDto transferWalletRequestDto = WalletServiceEntities.getTransferWalletRequestDto();

        transferWalletRequestDto.setTotalAmount(BigDecimal.valueOf(-30.00));
        transferWalletRequestDto.setTransferAmount(BigDecimal.valueOf(30.00));
        transferWalletRequestDto.setSourceWalletId(null);
        transferWalletRequestDto.setTargetWalletId(null);

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> walletService.transferWallet(transferWalletRequestDto));
    }

    @Test
    public void failureOnNotFoundWalletReservation() {
//        Arrange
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

        TransferWalletRequestDto transferWalletRequestDto = WalletServiceEntities.getTransferWalletRequestDto();
        transferWalletRequestDto.setOperationId(operationId);
        transferWalletRequestDto.setTransferAmount(transferAmount);
        transferWalletRequestDto.setTotalAmount(transferAmount);
        transferWalletRequestDto.setSourceWalletId(sourceWalletId);
        transferWalletRequestDto.setTargetWalletId(targetWalletId);

//        Act & Assert
        Assertions.assertThrows(EntityNotFoundException.class,
                () -> walletService.transferWallet(transferWalletRequestDto));
    }

    @Test
    public void failureOnRequestAmountExceededReservedAmount() {
//        Arrange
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
        BigDecimal reservedAmount = BigDecimal.valueOf(20.00);

        WalletReservation walletReservation = ReservationServiceEntities.getWalletReservation();
        walletReservation.setId(operationId);
        walletReservation.setWalletId(sourceWalletId);
        walletReservation.setAmount(reservedAmount);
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

//        Act & Assert
        Assertions.assertThrows(WalletBalanceExceededException.class,
                () -> walletService.transferWallet(transferWalletRequestDto));
    }

    @Test
    public void failureOnRateLimitExceeded() {
//        Arrange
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

//        Act & Assert
        FallbackAssert.assertThrowsRateLimit(FallbackOperationException.class,
                () -> walletService.transferWallet(transferWalletRequestDto));
    }
}