package ua.kite.bank.fx.internal;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ua.kite.bank.shared.Currency;
import ua.kite.bank.shared.ExchangeRate;

/** Останні збережені ринкові курси. Це довідка, а не ціна: ціна — лише в котируванні. */
@RestController
@RequestMapping("/api/fx/rates")
class RateController {

	private final RateRepository rates;

	RateController(RateRepository rates) {
		this.rates = rates;
	}

	record RateResponse(Currency from, Currency to, @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal rate,
			Instant fetchedAt) {

		static RateResponse from(Rate r) {
			ExchangeRate rate = r.toExchangeRate();
			return new RateResponse(rate.from(), rate.to(), rate.rate(), r.getFetchedAt());
		}

	}

	@GetMapping
	List<RateResponse> latest() {
		return rates.findLatest().stream().map(RateResponse::from).toList();
	}

}
