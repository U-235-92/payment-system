package aq.project.schedulers;

import aq.project.entities.ReservationStatus;
import aq.project.entities.WalletReservation;
import aq.project.services.ReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class WalletReservationScheduler {

    private final ReservationService reservationService;

    @Scheduled(fixedRateString = "${app.schedule.expired-reservation-task}")
    public void checkExpiredWalletReservations() {
//        In case if wallet revision was pessimistic locked while scheduler was called.
//        It prevents crash of scheduler on PessimisticLockException
        log.debug(">>>>> Start scheduled task to check expired wallet reservations");

        try {
            List<WalletReservation> walletReservationList = reservationService.getWalletReservations(ReservationStatus.ACTIVE);

            for(WalletReservation walletReservation : walletReservationList) {
                log.debug(">>>>> Check wallet reservation with id: [{}]", walletReservation.getId());

                try {
                    if(walletReservation.isExpired()) {
                        log.debug(">>>>> Wallet reservation with id: [{}] has expired and will be marked as: [{}]",
                                walletReservation.getId(), ReservationStatus.EXPIRED);

                        walletReservation.markExpired();
                    }
                } catch (Exception e) {
                    logOnError(e);
                }
            }
        } catch (Exception e) {
            logOnError(e);
        }

        log.debug(">>>>> Finish scheduled task to check expired wallet reservations");
    }

    private void logOnError(Exception e) {
        String exceptionClassName = e.getClass().getSimpleName();
        String exceptionMessage = e.getMessage();

        log.error("{} occurred while checking expired wallet reservations. Exception message: {}",
                exceptionClassName, exceptionMessage);
    }
}