package aq.project.test.it;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.FallbackAssert;
import aq.project._utils.entities.WebhookServiceEntities;
import aq.project.dto.OperationType;
import aq.project.dto.Status;
import aq.project.dto.UpdateStatusOperationRequestDto;
import aq.project.exceptions.DuplicateOperationRequestException;
import aq.project.exceptions.FallbackOperationException;
import aq.project.exceptions.UnknownBodyRequestException;
import aq.project.exceptions.UnknownOperationException;
import aq.project.repositories.PaymentProviderCallbackRepository;
import aq.project.repositories.UnknownCallbackRepository;
import aq.project.services.WebhookService;
import jakarta.validation.ConstraintViolationException;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.ObjectMapper;

import java.util.Collections;
import java.util.Properties;
import java.util.UUID;

@Testcontainers
@DirtiesContext
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ConfirmOperationIT {

    @Container
    private static final PostgreSQLContainer POSTGRESQL_CONTAINER = Containers.POSTGRESQL_CONTAINER;

    @Container
    private static final KafkaContainer KAFKA_CONTAINER = Containers.KAFKA_CONTAINER;

    @Autowired
    private WebhookService webhookService;

    @Autowired
    private PaymentProviderCallbackRepository paymentProviderCallbackRepository;

    @Autowired
    private UnknownCallbackRepository unknownCallbackRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private static AdminClient adminClient;

    @DynamicPropertySource
    static void setUpContainerProperties(DynamicPropertyRegistry registry) {
        ContainerPropertiesConfigurer
                .registerApplicationContextPostgresqlContainerProperties(registry, POSTGRESQL_CONTAINER);

        ContainerPropertiesConfigurer
                .registerApplicationContextKafkaContainerProperties(registry, KAFKA_CONTAINER);
    }

    @BeforeAll
    public static void createKafkaTopics() {
        Properties props = new Properties();
        props.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA_CONTAINER.getBootstrapServers());

        NewTopic topic = new NewTopic("payment.status.updated", 3, (short) 1);

        adminClient = AdminClient.create(props);
        adminClient.createTopics(Collections.singleton(topic));
    }

    @AfterAll
    public static void cleanKafkaTopics() {
        adminClient.close();
    }

    @AfterEach
    public void cleanUpRepositories() {
        paymentProviderCallbackRepository.deleteAll();
        unknownCallbackRepository.deleteAll();
    }

    @Test
    public void successConfirmOperation() {
//        Arrange
        UpdateStatusOperationRequestDto updateStatusOperationRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();
        updateStatusOperationRequestDto.setOperationType(OperationType.TRANSACTION.getValue());

        UUID transactionId = updateStatusOperationRequestDto.getTransactionId();

        String rawStringDto = objectMapper.writeValueAsString(updateStatusOperationRequestDto);

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> webhookService.confirmOperation(rawStringDto));

        Assertions.assertTrue(() -> paymentProviderCallbackRepository.findByTransactionId(transactionId).isPresent());
    }

    @Test
    public void failureOnUnknownOperationStatus() {
//        Arrange
        UpdateStatusOperationRequestDto updateStatusOperationRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();
        updateStatusOperationRequestDto.setStatus(Status.SUCCESS);

        String oldStatus = "\"status\":\"SUCCESS\"";
        String newStatus = "\"status\":\"I_WILL_BUG_YOU!\"";

        String rawStringDto = objectMapper.writeValueAsString(updateStatusOperationRequestDto)
                .replace(oldStatus, newStatus);

//        Act & Assert
        Assertions.assertThrows(UnknownOperationException.class,
                () -> webhookService.confirmOperation(rawStringDto));
    }

    @Test
    public void failureOnUnknownOperationType() {
//        Arrange
        UpdateStatusOperationRequestDto updateStatusOperationRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();
        updateStatusOperationRequestDto.setOperationType("UNKNOWN_OPERATION");

        String rawStringDto = objectMapper.writeValueAsString(updateStatusOperationRequestDto);

//        Act & Assert
        Assertions.assertThrows(UnknownOperationException.class,
                () -> webhookService.confirmOperation(rawStringDto));
    }

    @Test
    public void failureConfirmOperationOnDuplicateRequestByOperationId() {
//        Arrange
        UUID operationId = UUID.randomUUID();

        UpdateStatusOperationRequestDto updateStatusOperationFirstRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();
        updateStatusOperationFirstRequestDto.setId(operationId);
        updateStatusOperationFirstRequestDto.setStatus(Status.SUCCESS);

        UpdateStatusOperationRequestDto updateStatusOperationSecondRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();
        updateStatusOperationSecondRequestDto.setId(operationId);
        updateStatusOperationSecondRequestDto.setStatus(Status.SUCCESS);

        String firstRawStringDto = objectMapper.writeValueAsString(updateStatusOperationFirstRequestDto);
        String secondRawStringDto = objectMapper.writeValueAsString(updateStatusOperationSecondRequestDto);

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> webhookService.confirmOperation(firstRawStringDto));

        Assertions.assertDoesNotThrow(() -> webhookService.confirmOperation(secondRawStringDto));
    }

    @Test
    public void failureConfirmOperationOnDuplicateRequestByTransactionId() {
//        Arrange
        UUID transactionId = UUID.randomUUID();

        UpdateStatusOperationRequestDto updateStatusOperationFirstRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();
        updateStatusOperationFirstRequestDto.setTransactionId(transactionId);
        updateStatusOperationFirstRequestDto.setOperationType(OperationType.TRANSACTION.getValue());
        updateStatusOperationFirstRequestDto.setStatus(Status.SUCCESS);

        UpdateStatusOperationRequestDto updateStatusOperationSecondRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();
        updateStatusOperationSecondRequestDto.setTransactionId(transactionId);
        updateStatusOperationSecondRequestDto.setOperationType(OperationType.TRANSACTION.getValue());
        updateStatusOperationSecondRequestDto.setStatus(Status.SUCCESS);

        String firstRawStringDto = objectMapper.writeValueAsString(updateStatusOperationFirstRequestDto);
        String secondRawStringDto = objectMapper.writeValueAsString(updateStatusOperationSecondRequestDto);

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> webhookService.confirmOperation(firstRawStringDto));

        Assertions.assertDoesNotThrow(() -> webhookService.confirmOperation(secondRawStringDto));
    }

    @Test
    public void failureConfirmOperationOnDuplicateRequestByPaymentId() {
//        Arrange
        UUID paymentId = UUID.randomUUID();

        UpdateStatusOperationRequestDto updateStatusOperationFirstRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();
        updateStatusOperationFirstRequestDto.setPaymentId(paymentId);
        updateStatusOperationFirstRequestDto.setOperationType(OperationType.PAYOUT.getValue());
        updateStatusOperationFirstRequestDto.setStatus(Status.SUCCESS);

        UpdateStatusOperationRequestDto updateStatusOperationSecondRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();
        updateStatusOperationSecondRequestDto.setPaymentId(paymentId);
        updateStatusOperationSecondRequestDto.setOperationType(OperationType.PAYOUT.getValue());
        updateStatusOperationSecondRequestDto.setStatus(Status.SUCCESS);

        String firstRawStringDto = objectMapper.writeValueAsString(updateStatusOperationFirstRequestDto);
        String secondRawStringDto = objectMapper.writeValueAsString(updateStatusOperationSecondRequestDto);

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> webhookService.confirmOperation(firstRawStringDto));

        Assertions.assertDoesNotThrow(() -> webhookService.confirmOperation(secondRawStringDto));
    }

    @Test
    public void failureConfirmOperationOnDuplicateRequestWhenOperationStatusesAreDifferent() {
//        Arrange
        UUID operationId = UUID.randomUUID();

        UpdateStatusOperationRequestDto updateStatusOperationFirstRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();
        updateStatusOperationFirstRequestDto.setId(operationId);
        updateStatusOperationFirstRequestDto.setStatus(Status.SUCCESS);

        UpdateStatusOperationRequestDto updateStatusOperationSecondRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();
        updateStatusOperationSecondRequestDto.setId(operationId);
        updateStatusOperationSecondRequestDto.setStatus(Status.FAIL);

        String firstRawStringDto = objectMapper.writeValueAsString(updateStatusOperationFirstRequestDto);
        String secondRawStringDto = objectMapper.writeValueAsString(updateStatusOperationSecondRequestDto);

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> webhookService.confirmOperation(firstRawStringDto));

        Assertions.assertThrows(DuplicateOperationRequestException.class,
                () -> webhookService.confirmOperation(secondRawStringDto));
    }

    @Test
    public void failureConfirmOperationOnDuplicateRequestWhenOperationStatusesAreTheSame() {
//        Arrange
        UUID operationId = UUID.randomUUID();

        UpdateStatusOperationRequestDto updateStatusOperationFirstRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();
        updateStatusOperationFirstRequestDto.setId(operationId);
        updateStatusOperationFirstRequestDto.setStatus(Status.SUCCESS);

        UpdateStatusOperationRequestDto updateStatusOperationSecondRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();
        updateStatusOperationSecondRequestDto.setId(operationId);
        updateStatusOperationSecondRequestDto.setStatus(Status.SUCCESS);

        String firstRawStringDto = objectMapper.writeValueAsString(updateStatusOperationFirstRequestDto);
        String secondRawStringDto = objectMapper.writeValueAsString(updateStatusOperationSecondRequestDto);

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> webhookService.confirmOperation(firstRawStringDto));

        Assertions.assertDoesNotThrow(() -> webhookService.confirmOperation(secondRawStringDto));
    }

    @Test
    public void failureOnUnknownOperationTypeRequest() {
//        Arrange
        UpdateStatusOperationRequestDto updateStatusOperationRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();

        updateStatusOperationRequestDto.setOperationType("UNKNOWN_OPERATION");

        UUID operationId = updateStatusOperationRequestDto.getId();

        String rawStringDto = objectMapper.writeValueAsString(updateStatusOperationRequestDto);

//        Act & Assert
        Assertions.assertThrows(UnknownOperationException.class,
                () -> webhookService.confirmOperation(rawStringDto));

        Assertions.assertTrue(() -> unknownCallbackRepository.findById(operationId).isPresent());
    }

    @Test
    public void failureOnUnknownRequestBody() {
//        Arrange
        String rawStringDto = "Unknown body";

//        Act & Assert
        Assertions.assertThrows(UnknownBodyRequestException.class,
                () -> webhookService.confirmOperation(rawStringDto));
    }

    @Test
    public void failureOnInvalidDtoRequest() {
//        Arrange
        UpdateStatusOperationRequestDto updateStatusOperationRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();

        updateStatusOperationRequestDto.setId(null);

        String rawStringDto = objectMapper.writeValueAsString(updateStatusOperationRequestDto);

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> webhookService.confirmOperation(rawStringDto));
    }

    @Test
    public void failureOnNullDtoRequest() {
//        Arrange
        String rawStringDto = null;

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> webhookService.confirmOperation(rawStringDto));
    }

    @Test
    public void failureOnRateLimiterExceeded() {
//        Arrange
        UpdateStatusOperationRequestDto updateStatusOperationRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();
        updateStatusOperationRequestDto.setOperationType(OperationType.TRANSACTION.getValue());

        String rawStringDto = objectMapper.writeValueAsString(updateStatusOperationRequestDto);

//        Act & Assert
        FallbackAssert.assertThrowsRateLimit(FallbackOperationException.class,
                () -> webhookService.confirmOperation(rawStringDto));
    }
}