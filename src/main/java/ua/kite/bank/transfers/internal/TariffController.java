package ua.kite.bank.transfers.internal;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ua.kite.bank.auth.security.CurrentUser;
import ua.kite.bank.shared.Currency;
import ua.kite.bank.shared.Money;

/** Глобальні ліміт і комісія: бачать співробітники, змінює лише адмін (матриця прав). */
@RestController
@RequestMapping("/api/transfers/tariff")
class TariffController {

	private final TariffService service;

	TariffController(TariffService service) {
		this.service = service;
	}

	record TariffResponse(Money dailyLimit, @JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal feeRate,
			@JsonFormat(shape = JsonFormat.Shape.STRING) BigDecimal feeMinimum, Instant updatedAt) {

		static TariffResponse from(Tariff t) {
			return new TariffResponse(t.getDailyLimit(), t.getFeeRate(), t.getFeeMinimum(), t.getUpdatedAt());
		}

	}

	record ChangeTariffRequest(
			@NotNull(message = "Вкажіть добовий ліміт") Money dailyLimit,
			@NotNull(message = "Вкажіть ставку комісії") @DecimalMin(value = "0", message = "Ставка не може бути від’ємною") @DecimalMax(value = "1", message = "Ставка — частка від 0 до 1") @Digits(integer = 1, fraction = 4, message = "До 4 знаків після коми") BigDecimal feeRate,
			@NotNull(message = "Вкажіть мінімальну комісію") @DecimalMin(value = "0", message = "Комісія не може бути від’ємною") @Digits(integer = 17, fraction = 2, message = "До 2 знаків після коми") BigDecimal feeMinimum,
			@NotBlank(message = "Вкажіть причину") @Size(max = 500, message = "До 500 символів") String reason) {

		@AssertTrue(message = "Ліміт — невід’ємна сума в UAH")
		boolean isLimitInUah() {
			return dailyLimit == null || (dailyLimit.currency() == Currency.UAH && !dailyLimit.isNegative());
		}

	}

	@GetMapping
	TariffResponse current(CurrentUser user) {
		user.requireStaff();
		return TariffResponse.from(service.current());
	}

	@PutMapping
	TariffResponse change(CurrentUser user, @Valid @RequestBody ChangeTariffRequest body) {
		UUID actorId = user.requireAdmin();
		return TariffResponse.from(service.change(body.dailyLimit(), body.feeRate(), body.feeMinimum(), actorId,
				body.reason().strip()));
	}

}
