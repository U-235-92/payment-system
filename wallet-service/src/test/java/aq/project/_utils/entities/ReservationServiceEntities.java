package aq.project._utils.entities;

import aq.project.dto.ReleaseReservationRequestDto;
import aq.project.dto.ReserveReservationRequestDto;
import aq.project.entities.ReservationStatus;
import aq.project.entities.WalletReservation;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class ReservationServiceEntities {

    public static WalletReservation getWalletReservation() {
        return WalletReservation.builder()
                .id(null)
                .createdAt(null)
                .modifiedAt(null)
                .expiresAt(null)
                .walletId(UUID.randomUUID())
                .amount(BigDecimal.valueOf(20.00))
                .currencyCode("RUB")
                .status(ReservationStatus.ACTIVE)
                .build();
    }

    public static ReserveReservationRequestDto getReserveReservationRequestDto() {
        return ReserveReservationRequestDto.builder()
                .walletId(UUID.randomUUID())
                .operationId(UUID.randomUUID())
                .amount(BigDecimal.valueOf(85.58))
                .currencyCode("RUB")
                .build();
    }

    public static ReleaseReservationRequestDto getReleaseReservationRequestDto() {
        return ReleaseReservationRequestDto.builder()
                .walletId(UUID.randomUUID())
                .operationId(UUID.randomUUID())
                .build();
    }
}