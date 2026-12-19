package aq.project.aspects;

import aq.project.dto.ReleaseReservationRequestDto;
import aq.project.dto.ReserveReservationRequestDto;
import aq.project.utils.telemetry.ServiceAspectHandler;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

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

    @Around("execution(* aq.project.services.ReservationService.reserveWalletReservation(..)) " +
            "&& args(reserveReservationRequestDto)")
    public UUID reserveWalletReservation(
            ProceedingJoinPoint pjp,
            @NotNull @Valid ReserveReservationRequestDto reserveReservationRequestDto
    ) throws Throwable {
//        Prepare handler metadata
        String actionName = "reserve-reservation";
        String tracerName = serviceName + "." + actionName + "-tracer";

        String logOnBeginning = String.format(
                "Received request to reserve reservation for wallet reservation with id: [%s]",
                reserveReservationRequestDto.getOperationId());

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

    @Around("execution(* aq.project.services.ReservationService.releaseWalletReservation(..)) " +
            "&& args(releaseReservationRequestDto)")
    public UUID releaseWalletReservation(
            ProceedingJoinPoint pjp,
            @NotNull @Valid ReleaseReservationRequestDto releaseReservationRequestDto
    ) throws Throwable {
//        Prepare handler metadata
        String actionName = "release-reservation";
        String tracerName = serviceName + "." + actionName + "-tracer";

        String logOnBeginning = String.format(
                "Received request to release reservation for wallet reservation with id: [%s]",
                releaseReservationRequestDto.getOperationId());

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