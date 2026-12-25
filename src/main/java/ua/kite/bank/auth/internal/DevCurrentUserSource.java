package ua.kite.bank.auth.internal;

import java.util.Optional;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import ua.kite.bank.auth.security.CurrentUser;
import ua.kite.bank.auth.security.Role;

/**
 * ⚠️ Тимчасова заглушка входу для локальної розробки: вірить токену на слово, нічого не перевіряє.
 * Вмикається лише профілем {@code dev-auth}. Формат: {@code Bearer dev.<ROLE>.<userId>[.<customerId>]} —
 * такі токени видає мок фронтенду. Видалити, коли з'явиться вхід за JWT.
 */
@Component
@Profile("dev-auth")
class DevCurrentUserSource implements CurrentUserSource {

	private static final String PREFIX = "Bearer dev.";

	DevCurrentUserSource() {
		LoggerFactory.getLogger(getClass()).warn("Профіль dev-auth: токени НЕ перевіряються. Лише для локальної розробки");
	}

	@Override
	public Optional<CurrentUser> resolve(HttpServletRequest request) {
		String header = request.getHeader("Authorization");
		if (header == null || !header.startsWith(PREFIX)) {
			return Optional.empty();
		}
		String[] parts = header.substring(PREFIX.length()).split("\\.");
		try {
			UUID customerId = parts.length > 2 ? UUID.fromString(parts[2]) : null;
			return Optional.of(new CurrentUser(UUID.fromString(parts[1]), Role.valueOf(parts[0]), customerId));
		}
		catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) {
			return Optional.empty();
		}
	}

}
