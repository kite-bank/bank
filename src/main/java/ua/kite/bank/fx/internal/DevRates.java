package ua.kite.bank.fx.internal;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import ua.kite.bank.shared.Currency;
import ua.kite.bank.shared.ExchangeRate;

/** Вигадані курси для профілю {@code dev-auth}, доки немає клієнта зовнішнього API. */
@Component
@Profile("dev-auth")
class DevRates implements ApplicationRunner {

	private final RateRepository rates;

	DevRates(RateRepository rates) {
		this.rates = rates;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (rates.count() > 0) {
			return;
		}
		Instant now = Instant.now();
		rates.saveAll(List.of(
				new Rate(new ExchangeRate(Currency.USD, Currency.UAH, new BigDecimal("41.500000")), now),
				new Rate(new ExchangeRate(Currency.EUR, Currency.UAH, new BigDecimal("48.200000")), now)));
	}

}
