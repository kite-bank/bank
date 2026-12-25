package ua.kite.bank.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Сума з валютою (ADR-002). Масштаб завжди 2, тож {@code equals} працює: 100.5 і 100.50 — та сама сума.
 * Зайві знаки — виняток, а не тихе округлення. Сума може бути від'ємною: проводки мають знак.
 * <p>
 * У JSON {@code amount} — рядок: {@code {"amount": "100.50", "currency": "UAH"}}.
 */
public record Money(@JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal amount, Currency currency)
		implements Comparable<Money> {

	public Money {
		Objects.requireNonNull(amount, "amount");
		Objects.requireNonNull(currency, "currency");
		amount = amount.setScale(Currency.SCALE, RoundingMode.UNNECESSARY);
	}

	public static Money of(String amount, Currency currency) {
		return new Money(new BigDecimal(amount), currency);
	}

	public static Money zero(Currency currency) {
		return new Money(BigDecimal.ZERO, currency);
	}

	public Money add(Money other) {
		requireSameCurrency(other);
		return new Money(amount.add(other.amount), currency);
	}

	public Money subtract(Money other) {
		requireSameCurrency(other);
		return new Money(amount.subtract(other.amount), currency);
	}

	public Money negate() {
		return new Money(amount.negate(), currency);
	}

	/** Єдине місце, де сума округлюється: режим завжди видно у виклику. */
	public Money multiply(BigDecimal factor, RoundingMode rounding) {
		return new Money(amount.multiply(factor).setScale(Currency.SCALE, rounding), currency);
	}

	@JsonIgnore
	public boolean isZero() {
		return amount.signum() == 0;
	}

	@JsonIgnore
	public boolean isNegative() {
		return amount.signum() < 0;
	}

	@Override
	public int compareTo(Money other) {
		requireSameCurrency(other);
		return amount.compareTo(other.amount);
	}

	private void requireSameCurrency(Money other) {
		if (currency != other.currency) {
			throw new CurrencyMismatchException(currency, other.currency);
		}
	}

}
