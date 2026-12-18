package aq.project.repositories;

import aq.project.entities.ReservationStatus;
import aq.project.entities.WalletReservation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WalletReservationRepository extends CrudRepository<WalletReservation, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT wr FROM WalletReservation wr WHERE wr.id = :id")
    Optional<WalletReservation> findByIdWithLock(@Param("id") UUID id);

    @Query(
            "SELECT wr " +
            "FROM WalletReservation wr " +
            "WHERE wr.walletId = :walletId"
    )
    List<WalletReservation> findByWalletId(UUID walletId);

    @Query(
            "SELECT wr " +
            "FROM WalletReservation wr " +
            "WHERE wr.walletId = :walletId " +
                    "AND wr.status = :status"
    )
    List<WalletReservation> findAllByWalletIdAndStatus(UUID walletId, ReservationStatus status);

    @Query(
            "SELECT wr " +
            "FROM WalletReservation wr " +
            "WHERE wr.status = :status"
    )
    List<WalletReservation> findAllByStatus(ReservationStatus status);


    default Optional<BigDecimal> findTotalReservedAmount(UUID walletId) {
        return findTotalReservedAmountInternal(walletId, ReservationStatus.ACTIVE, OffsetDateTime.now());
    }

    @Query(
            "SELECT SUM(wr.amount) " +
            "FROM WalletReservation wr " +
            "WHERE wr.walletId = :walletId " +
                    "AND wr.status = :status " +
                    "AND wr.expiresAt > :now"
    )
    Optional<BigDecimal> findTotalReservedAmountInternal(UUID walletId, ReservationStatus status, OffsetDateTime now);

    default Optional<BigDecimal> findReservedAmount(UUID operationId) {
        return findReservedAmountInternal(operationId, ReservationStatus.ACTIVE, OffsetDateTime.now());
    }

    @Query(
            "SELECT wr.amount " +
            "FROM WalletReservation wr " +
            "WHERE wr.id = :operationId " +
                    "AND wr.status = :status " +
                    "AND wr.expiresAt > :now"
    )
    Optional<BigDecimal> findReservedAmountInternal(UUID operationId, ReservationStatus status, OffsetDateTime now);
}