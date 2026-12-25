package ua.kite.bank.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonFormat;

/** Курс «з → у», масштаб 6 знаків (ADR-002). Це не {@link Money}: курс не має валюти. */
public record ExchangeRate(Currency from, Currency to,
		@JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal rate) {

	public static final int SCALE = 6;

	public ExchangeRate {
		Objects.requireNonNull(from, "from");
		Objects.requireNonNull(to, "to");
		Objects.requireNonNull(rate, "rate");
		if (from == to) {
			throw new IllegalArgumentException("Курс потребує двох різних валют");
		}
		if (rate.signum() <= 0) {
			throw new IllegalArgumentException("Курс має бути більшим за нуль");
		}
		rate = rate.setScale(SCALE, RoundingMode.UNNECESSARY);
	}

	public Money convert(Money money) {
		if (money.currency() != from) {
			throw new CurrencyMismatchException(from, money.currency());
		}
		return new Money(money.amount().multiply(rate).setScale(Currency.SCALE, RoundingMode.HALF_EVEN), to);
	}

}
