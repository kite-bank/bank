package ua.kite.bank.fx.internal;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import ua.kite.bank.shared.Currency;
import ua.kite.bank.shared.ExchangeRate;

/** Ринковий курс на момент часу. Рядки лише додаються: разом вони — історія курсів. */
@Entity
@Table(schema = "fx", name = "rate")
class Rate {

	@Id
	private UUID id;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.CHAR)
	@Column(length = 3)
	private Currency fromCurrency;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.CHAR)
	@Column(length = 3)
	private Currency toCurrency;

	@Column(precision = 19, scale = ExchangeRate.SCALE)
	private BigDecimal rate;

	private Instant fetchedAt;

	protected Rate() {
	}

	Rate(ExchangeRate rate, Instant fetchedAt) {
		this.id = UUID.randomUUID();
		this.fromCurrency = rate.from();
		this.toCurrency = rate.to();
		this.rate = rate.rate();
		this.fetchedAt = fetchedAt;
	}

	ExchangeRate toExchangeRate() {
		return new ExchangeRate(fromCurrency, toCurrency, rate);
	}

	Instant getFetchedAt() {
		return fetchedAt;
	}

}
