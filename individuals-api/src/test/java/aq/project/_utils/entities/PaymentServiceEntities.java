package aq.project._utils.entities;

import aq.project.dto.CreatePaymentResponseDto;
import aq.project.dto.PaymentMethodResponseDto;
import aq.project.dto.PaymentStatus;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class PaymentServiceEntities {

    public static CreatePaymentResponseDto getCreatePaymentResponseDto() {
        CreatePaymentResponseDto createPaymentResponseDto = new CreatePaymentResponseDto();

        createPaymentResponseDto.setTransactionId(UUID.randomUUID());
        createPaymentResponseDto.setPaymentId(UUID.randomUUID());
        createPaymentResponseDto.setPaymentStatus(PaymentStatus.PENDING);

        return createPaymentResponseDto;
    }

    public static PaymentMethodResponseDto getPaymentMethodResponseDto() {
        PaymentMethodResponseDto paymentMethodResponseDto = new PaymentMethodResponseDto();

        paymentMethodResponseDto.setPaymentMethodId(1L);
        paymentMethodResponseDto.setPaymentMethod(PaymentMethodResponseDto.PaymentMethodEnum.CARD);
        paymentMethodResponseDto.setImageUrl("imageUrl");
        paymentMethodResponseDto.setDescription("description");
        paymentMethodResponseDto.setPlaceholder("placeholder");
        paymentMethodResponseDto.setDataType("dataType");
        paymentMethodResponseDto.setValidationType("validationType");
        paymentMethodResponseDto.setValidationRule("validationRule");
        paymentMethodResponseDto.setDefaultValue("defaultValue");

        return paymentMethodResponseDto;
    }
}