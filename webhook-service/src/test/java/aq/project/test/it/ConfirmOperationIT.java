package aq.project.test.it;

import aq.project._utils.ContainerPropertiesConfigurer;
import aq.project._utils.Containers;
import aq.project._utils.FallbackAssert;
import aq.project._utils.entities.WebhookServiceEntities;
import aq.project.dto.UpdateStatusOperationRequestDto;
import aq.project.exceptions.FallbackOperationException;
import aq.project.exceptions.UnknownOperationTypeException;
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

        UUID transactionId = updateStatusOperationRequestDto.getTransactionId();

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> webhookService.confirmOperation(updateStatusOperationRequestDto));

        Assertions.assertTrue(() -> paymentProviderCallbackRepository.findByTransactionId(transactionId).isPresent());
    }

    @Test
    public void successConfirmOperationOnDuplicateRequestByOperationId() {
//        Arrange
        UpdateStatusOperationRequestDto updateStatusOperationFirstRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();

        UpdateStatusOperationRequestDto updateStatusOperationSecondRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> webhookService.confirmOperation(updateStatusOperationFirstRequestDto));

        Assertions.assertDoesNotThrow(() -> webhookService.confirmOperation(updateStatusOperationSecondRequestDto));
    }

    @Test
    public void successConfirmOperationOnDuplicateRequestByTransactionId() {
//        Arrange
        UpdateStatusOperationRequestDto updateStatusOperationFirstRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();

        UpdateStatusOperationRequestDto updateStatusOperationSecondRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();

        updateStatusOperationSecondRequestDto.setId(UUID.randomUUID());

//        Act & Assert
        Assertions.assertDoesNotThrow(() -> webhookService.confirmOperation(updateStatusOperationFirstRequestDto));

        Assertions.assertDoesNotThrow(() -> webhookService.confirmOperation(updateStatusOperationSecondRequestDto));
    }

    @Test
    public void failureOnUnknownOperationTypeRequest() {
//        Arrange
        UpdateStatusOperationRequestDto updateStatusOperationRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();

        updateStatusOperationRequestDto.setOperationType("UNKNOWN_OPERATION");

        UUID operationId = updateStatusOperationRequestDto.getId();

//        Act & Assert
        Assertions.assertThrows(UnknownOperationTypeException.class,
                () -> webhookService.confirmOperation(updateStatusOperationRequestDto));

        Assertions.assertTrue(() -> unknownCallbackRepository.findById(operationId).isPresent());
    }

    @Test
    public void failureOnInvalidDtoRequest() {
//        Arrange
        UpdateStatusOperationRequestDto updateStatusOperationRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();

        updateStatusOperationRequestDto.setId(null);

//        Act & Assert
        Assertions.assertThrows(ConstraintViolationException.class,
                () -> webhookService.confirmOperation(updateStatusOperationRequestDto));
    }

    @Test
    public void failureOnRateLimiterExceeded() {
//        Arrange
        UpdateStatusOperationRequestDto updateStatusOperationRequestDto = WebhookServiceEntities
                .getUpdateStatusOperationRequestDto();

//        Act & Assert
        FallbackAssert.assertThrowsRateLimit(FallbackOperationException.class,
                () -> webhookService.confirmOperation(updateStatusOperationRequestDto));
    }
}