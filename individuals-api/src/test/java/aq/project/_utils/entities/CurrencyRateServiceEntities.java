package aq.project._utils.entities;

import aq.project.dto.CurrencyResponseDto;
import aq.project.dto.RateProviderResponseDto;
import aq.project.dto.RateResponseDto;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class CurrencyRateServiceEntities {

    public static RateResponseDto getRateResponseDto(
            String sourceCurrencyCode,
            String destinationCurrencyCode
    ) {
        RateResponseDto rateResponseDto = new RateResponseDto();

        rateResponseDto.setSourceCode(sourceCurrencyCode);
        rateResponseDto.setDestinationCode(destinationCurrencyCode);
        rateResponseDto.setRate(BigDecimal.valueOf(1.00));
        rateResponseDto.setRateDate(OffsetDateTime.now());
        rateResponseDto.setProviderCode("AMCM");

        return rateResponseDto;
    }

    public static RateResponseDto getRateResponseDto() {
        RateResponseDto rateResponseDto = new RateResponseDto();

        rateResponseDto.setSourceCode("USD");
        rateResponseDto.setDestinationCode("USD");
        rateResponseDto.setRate(BigDecimal.valueOf(1.00));
        rateResponseDto.setRateDate(OffsetDateTime.now());
        rateResponseDto.setProviderCode("AMCM");

        return rateResponseDto;
    }

    public static CurrencyResponseDto getCurrencyResponseDto() {
        CurrencyResponseDto currencyResponseDto = new CurrencyResponseDto();

        currencyResponseDto.setActive(true);
        currencyResponseDto.setCode("USD");
        currencyResponseDto.setDescription("Description");
        currencyResponseDto.setIsoCode(58);
        currencyResponseDto.setSymbol("Symbol");

        return currencyResponseDto;
    }

    public static RateProviderResponseDto getRateProviderResponseDto() {
        RateProviderResponseDto rateProviderResponseDto = new RateProviderResponseDto();

        rateProviderResponseDto.setProviderCode("AMCM");
        rateProviderResponseDto.setProviderName("Provider");
        rateProviderResponseDto.setDescription("Description");
        rateProviderResponseDto.setDate(OffsetDateTime.now());
        rateProviderResponseDto.setActive(true);

        return rateProviderResponseDto;
    }
}