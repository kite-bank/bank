package ua.kite.bank.transfers;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import ua.kite.bank.shared.Money;

/** Адмін змінив ліміт або комісію. Слухатиме audit. */
public record TariffChanged(Money dailyLimit, BigDecimal feeRate, BigDecimal feeMinimum, UUID actorId,
		String reason, Instant changedAt) {
}
