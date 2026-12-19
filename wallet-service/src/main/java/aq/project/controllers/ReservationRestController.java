package aq.project.controllers;

import aq.project.controller.ReservationRestControllerApi;
import aq.project.dto.ReleaseReservationRequestDto;
import aq.project.dto.ReserveReservationRequestDto;
import aq.project.services.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class ReservationRestController implements ReservationRestControllerApi {

    private final ReservationService reservationService;

    @Override
    public ResponseEntity<UUID> releaseReservation(
            ReleaseReservationRequestDto releaseReservationRequestDto,
            String xTraceId,
            String authorization
    ) {
        return ResponseEntity.ok(reservationService.releaseWalletReservation(releaseReservationRequestDto));
    }

    @Override
    public ResponseEntity<UUID> reserveAmount(
            ReserveReservationRequestDto reserveReservationRequestDto,
            String xTraceId,
            String authorization
    ) {
        return ResponseEntity.ok(reservationService.reserveWalletReservation(reserveReservationRequestDto));
    }
}