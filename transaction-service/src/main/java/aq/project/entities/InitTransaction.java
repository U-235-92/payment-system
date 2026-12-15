package aq.project.entities;

import aq.project.dto.PaymentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class InitTransaction {

    @NotNull
    private UUID id;

    @NotNull
    private UUID transactionId;

    @NotNull
    private UUID walletId;

    private UUID targetWalletId;

    @NotNull
    @Positive
    private BigDecimal amount;

    @NotBlank
    @Pattern(regexp = "[A-Z]{3}")
    private String currencyCode;

    @NotNull
    PaymentType paymentType;
}