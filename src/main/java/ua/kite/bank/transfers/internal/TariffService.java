package ua.kite.bank.transfers.internal;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ua.kite.bank.shared.Money;
import ua.kite.bank.transfers.TariffChanged;

@Service
@Transactional(readOnly = true)
class TariffService {

	private final TariffRepository tariffs;

	private final ApplicationEventPublisher events;

	TariffService(TariffRepository tariffs, ApplicationEventPublisher events) {
		this.tariffs = tariffs;
		this.events = events;
	}

	Tariff current() {
		return tariffs.findById(Tariff.ID).orElseThrow(() -> new IllegalStateException("Тариф створює міграція V4"));
	}

	@Transactional
	Tariff change(Money dailyLimit, BigDecimal feeRate, BigDecimal feeMinimum, UUID actorId, String reason) {
		Tariff tariff = current();
		Instant now = Instant.now();
		tariff.change(dailyLimit, feeRate, feeMinimum, actorId, now);
		events.publishEvent(new TariffChanged(dailyLimit, feeRate, feeMinimum, actorId, reason, now));
		return tariff;
	}

}
