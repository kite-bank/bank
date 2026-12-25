package ua.kite.bank.shared;

/**
 * Очікувана відмова: текст бачить користувач. Модулі кидають підкласи й не знають про HTTP;
 * код відповіді вибирає {@code ApiExceptionHandler}.
 */
public abstract sealed class DomainException extends RuntimeException {

	protected DomainException(String message) {
		super(message);
	}

	/** 401 — невідомо, хто робить запит. */
	public static final class Unauthenticated extends DomainException {
		public Unauthenticated() {
			super("Потрібно увійти");
		}
	}

	/** 403 — роль не дозволяє дію. */
	public static final class Forbidden extends DomainException {
		public Forbidden(String message) {
			super(message);
		}
	}

	/** 404 — об'єкта немає або він чужий: відповідь однакова. */
	public static final class NotFound extends DomainException {
		public NotFound(String message) {
			super(message);
		}
	}

	/** 409 — поточний стан не дозволяє дію. */
	public static final class Conflict extends DomainException {
		public Conflict(String message) {
			super(message);
		}
	}

}
