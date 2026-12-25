package ua.kite.bank.customers;

import java.time.Instant;
import java.util.UUID;

/** Оператор вирішив KYC клієнта (CA-4). Слухатимуть notifications і audit. */
public record KycChanged(UUID customerId, KycStatus from, KycStatus to, UUID actorId, String reason,
		Instant changedAt) {
}
