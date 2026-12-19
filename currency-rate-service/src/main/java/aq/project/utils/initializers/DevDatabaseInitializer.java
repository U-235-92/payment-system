package aq.project.utils.initializers;

import aq.project.entities.AdjustmentFactor;
import aq.project.entities.ConversionRate;
import aq.project.entities.Currency;
import aq.project.entities.RateProvider;
import aq.project.repositories.AdjustmentFactorRepository;
import aq.project.repositories.ConversionRateRepository;
import aq.project.repositories.CurrencyRepository;
import aq.project.repositories.RateProviderRepository;
import aq.project.services.RateService;
import aq.project.utils.mappers.rate.AbstractRateProviderMapper;
import aq.project.utils.mappers.rate.FrankfurterRateProviderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DevDatabaseInitializer implements ApplicationRunner {

    @Value("${application.rates.provider.default.adjustment-factor}")
    private String defaultAdjustmentFactor;

    private final CurrencyRepository currencyRepository;

    private final RateProviderRepository rateProviderRepository;

    private final ConversionRateRepository conversionRateRepository;

    private final AdjustmentFactorRepository adjustmentFactorRepository;

    private final RateService rateService;

    private final AbstractRateProviderMapper rateProviderMapper;

    private final FrankfurterRateProviderMapper frankfurterRateProviderMapper;

    @Override
    public void run(ApplicationArguments args) {
        loadAdjustmentFactors();
        loadCurrencies();
    }

    private void loadAdjustmentFactors()  {
        try(DataInputStream rateProviderDis = new DataInputStream(
                new BufferedInputStream(
                        new FileInputStream("currency-rate-service/src/main/resources/dev_rate_providers.json")))
        ) {
            log.info("Beginning to save AdjustmentFactors");

            String rateProvidersJsonString = new String(rateProviderDis.readAllBytes());

            Map<String, RateProvider> rateProviderMap = frankfurterRateProviderMapper
                    .getRateProvidersMap(rateProvidersJsonString);

            rateProviderRepository.saveAll(rateProviderMap.values());

            rateProviderMap.forEach((k, v) -> {
                log.debug("Loading adjustment factor for rate provider: {}", k);

                AdjustmentFactor adjustmentFactor = new AdjustmentFactor();
                adjustmentFactor.setRateProvider(v);
                adjustmentFactor.setFactor(BigDecimal.valueOf(Double.valueOf(defaultAdjustmentFactor)));
                adjustmentFactor.setCreatedAt(OffsetDateTime.now());
                adjustmentFactor.setModifiedAt(OffsetDateTime.now());
                AdjustmentFactor saved = adjustmentFactorRepository.save(adjustmentFactor);

                log.debug("Saved adjustment factor for rate provider with id: {}", saved.getId());
            });

            log.info("AdjustmentFactors saved successfully");

        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    private void loadCurrencies() {
        try(DataInputStream currenciesDis = new DataInputStream(
                new BufferedInputStream(
                        new FileInputStream("currency-rate-service/src/main/resources/dev_currencies.json")))
        ) {
            log.info("Beginning to save ConversionRates");

            String currenciesJsonString = new String(currenciesDis.readAllBytes());

            Map<String, Currency> currencyMap = frankfurterRateProviderMapper.getCurrencyMap(currenciesJsonString);

            List<List<ConversionRate>> conversionRatesList = new ArrayList<>();

            for(String currencyCode : currencyMap.keySet()) {
                switch (currencyCode) {
                    case "USD" -> {
                        String ratesJsonResponse = getRatesJson("dev_rates_base_USD_expand_providers.json");

                        conversionRatesList.add(rateProviderMapper.getConversionRateList(ratesJsonResponse, currencyMap));
                    }

                    case "EUR" -> {
                        String ratesJsonResponse = getRatesJson("dev_rates_base_EUR_expand_providers.json");

                        conversionRatesList.add(rateProviderMapper.getConversionRateList(ratesJsonResponse, currencyMap));
                    }

                    case "RUB" -> {
                        String ratesJsonResponse = getRatesJson("dev_rates_base_RUB_expand_providers.json");

                        conversionRatesList.add(rateProviderMapper.getConversionRateList(ratesJsonResponse, currencyMap));
                    }
                }
            }

            currencyRepository.saveAll(currencyMap.values());

            conversionRatesList.forEach(conversionRateRepository::saveAll);

            log.info("ConversionRates saved successfully");

        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    private String getRatesJson(String ratesJsonFile) throws IOException {
        try(DataInputStream ratesDis = new DataInputStream(
                new BufferedInputStream(
                        new FileInputStream("currency-rate-service/src/main/resources/" + ratesJsonFile)))) {
            return new String(ratesDis.readAllBytes());
        } catch (Exception e) {
            log.error(e.getMessage(), e);

            throw e;
        }
    }
}