package ua.kite.bank.auth.security;

import java.util.UUID;

import ua.kite.bank.shared.DomainException;

/**
 * Хто робить запит. Контролер бере його параметром методу, а далі передає лише ідентифікатори (ADR-003).
 *
 * @param customerId є лише в {@link Role#CLIENT}
 */
public record CurrentUser(UUID userId, Role role, UUID customerId) {

	public UUID requireCustomerId() {
		if (role != Role.CLIENT || customerId == null) {
			throw new DomainException.Forbidden("Дія доступна лише клієнту");
		}
		return customerId;
	}

	/** Оператор або адмін. Діє, доки немає {@code @PreAuthorize} (задача безпеки), і не заважатиме після. */
	public UUID requireStaff() {
		if (role != Role.OPERATOR && role != Role.ADMIN) {
			throw new DomainException.Forbidden("Дія доступна лише співробітнику банку");
		}
		return userId;
	}

	public UUID requireAdmin() {
		if (role != Role.ADMIN) {
			throw new DomainException.Forbidden("Дія доступна лише адміністратору");
		}
		return userId;
	}

}
