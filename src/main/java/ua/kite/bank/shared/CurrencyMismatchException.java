package ua.kite.bank.shared;

/** Арифметика між різними валютами — помилка в коді, а не дія користувача. */
public class CurrencyMismatchException extends RuntimeException {

	public CurrencyMismatchException(Currency expected, Currency actual) {
		super("Очікували %s, отримали %s".formatted(expected, actual));
	}

}
