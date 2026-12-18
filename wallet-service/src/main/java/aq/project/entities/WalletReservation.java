package aq.project.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.SuperBuilder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Getter @Setter
@NoArgsConstructor
@SuperBuilder(toBuilder = true)
@Table(name = "wallet_reservations")
public class WalletReservation {

    @Id
    @NotNull
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "modified_at")
    private OffsetDateTime modifiedAt;

    @NotNull
    @Column(name = "expires_at", nullable = false)
    private OffsetDateTime expiresAt;

    @NotNull
    @Column(name = "wallet_id", nullable = false, updatable = false)
    private UUID walletId;

    @NotNull
    @PositiveOrZero
    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @NotNull
    @Size(min = 3, max = 3)
    @Pattern(regexp = "^[A-Z]{3}$")
    @Column(name = "currency_code", nullable = false, length = 3, updatable = false)
    private String currencyCode;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReservationStatus status = ReservationStatus.ACTIVE;

    public boolean isActive() {
        return status == ReservationStatus.ACTIVE;
    }

    public boolean isCommited() {
        return status == ReservationStatus.COMMITTED;
    }

    public boolean isReleased() {
        return status == ReservationStatus.RELEASED;
    }

    public boolean isExpired() {
        return OffsetDateTime.now().isAfter(expiresAt);
    }

    public void markCommitted() {
        status = ReservationStatus.COMMITTED;
    }

    public void markReleased() {
        status = ReservationStatus.RELEASED;
    }

    public void markExpired() {
        status = ReservationStatus.EXPIRED;
    }
}