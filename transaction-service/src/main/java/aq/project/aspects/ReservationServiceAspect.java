package aq.project.aspects;

import aq.project.utils.telemetry.ServiceAspectHandler;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.UUID;

@Aspect
@Order(1)
@Validated
@Component
@RequiredArgsConstructor
public class ReservationServiceAspect {

    @Value("${spring.application.name}")
    private String serviceName;

    private final ServiceAspectHandler serviceAspectHandler;

    @Around("execution(* aq.project.services.ReservationService.reserveAmount(..)) " +
            "&& args(operationId, walletId, amount, currencyCode)")
    public UUID reserveAmount(
            ProceedingJoinPoint pjp,
            @NotNull UUID operationId,
            @NotNull UUID walletId,
            @NotNull @Positive BigDecimal amount,
            @NotBlank @Pattern(regexp = "[A-Z]{3}") String currencyCode
    ) throws Throwable {
//        Prepare handler metadata
        String actionName = "reserve-amount";
        String tracerName = serviceName + "." + actionName + "-tracer";

        String logOnBeginning = String.format("Received request to reserve amount for wallet with id: [%s] " +
                        "and operation id: [%s]", walletId, operationId);

//        Handler logic call
        return serviceAspectHandler.handle(
                UUID.class,
                pjp,
                tracerName,
                serviceName,
                actionName,
                logOnBeginning,
                null
        );
    }

    @Around("execution(* aq.project.services.ReservationService.releaseReservation(..)) " +
            "&& args(operationId, walletId)")
    public UUID releaseReservation(
            ProceedingJoinPoint pjp,
            @NotNull UUID operationId,
            @NotNull UUID walletId
    ) throws Throwable {
//        Prepare handler metadata
        String actionName = "release-reservation";
        String tracerName = serviceName + "." + actionName + "-tracer";

        String logOnBeginning = String.format("Received request to release reservation for wallet with id: [%s] " +
                "and operation id: [%s]", walletId, operationId);

//        Handler logic call
        return serviceAspectHandler.handle(
                UUID.class,
                pjp,
                tracerName,
                serviceName,
                actionName,
                logOnBeginning,
                null
        );
    }
}