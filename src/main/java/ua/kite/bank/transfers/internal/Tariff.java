package ua.kite.bank.transfers.internal;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import ua.kite.bank.shared.Currency;
import ua.kite.bank.shared.Money;

/** Чинний тариф переказів: добовий ліміт і комісія на IBAN іншого банку. У таблиці завжди один рядок. */
@Entity
@Table(schema = "transfers", name = "tariff")
class Tariff {

	static final short ID = 1;

	@Id
	private short id;

	@Column(precision = 19, scale = 2)
	private BigDecimal dailyLimitAmount;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.CHAR)
	@Column(length = 3)
	private Currency dailyLimitCurrency;

	/** Частка, а не відсоток: 0.0050 = 0.5 %. */
	@Column(precision = 7, scale = 4)
	private BigDecimal feeRate;

	/** Мінімальна комісія — число без валюти: 5.00 у валюті рахунку-джерела, якою б вона не була. */
	@Column(precision = 19, scale = 2)
	private BigDecimal feeMinimum;

	private Instant updatedAt;

	private UUID updatedBy;

	@Version
	private long version;

	protected Tariff() {
	}

	void change(Money dailyLimit, BigDecimal feeRate, BigDecimal feeMinimum, UUID actorId, Instant now) {
		this.dailyLimitAmount = dailyLimit.amount();
		this.dailyLimitCurrency = dailyLimit.currency();
		this.feeRate = feeRate;
		this.feeMinimum = feeMinimum;
		this.updatedBy = actorId;
		this.updatedAt = now;
	}

	Money getDailyLimit() {
		return new Money(dailyLimitAmount, dailyLimitCurrency);
	}

	BigDecimal getFeeRate() {
		return feeRate;
	}

	BigDecimal getFeeMinimum() {
		return feeMinimum;
	}

	Instant getUpdatedAt() {
		return updatedAt;
	}

}
