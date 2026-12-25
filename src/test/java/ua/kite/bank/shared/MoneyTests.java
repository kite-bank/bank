package ua.kite.bank.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static ua.kite.bank.shared.Currency.EUR;
import static ua.kite.bank.shared.Currency.UAH;
import static ua.kite.bank.shared.Currency.USD;

class MoneyTests {

	@Test
	void normalizesScaleSoEqualsWorks() {
		assertThat(Money.of("100.5", UAH)).isEqualTo(Money.of("100.50", UAH));
	}

	@Test
	void rejectsExtraDigitsInsteadOfRounding() {
		assertThatThrownBy(() -> Money.of("10.005", UAH)).isInstanceOf(ArithmeticException.class);
	}

	@Test
	void addsAndSubtractsWithinOneCurrency() {
		assertThat(Money.of("0.10", UAH).add(Money.of("0.20", UAH))).isEqualTo(Money.of("0.30", UAH));
		assertThat(Money.of("1.00", UAH).subtract(Money.of("1.50", UAH)).isNegative()).isTrue();
	}

	@Test
	void neverMixesCurrencies() {
		Money uah = Money.of("1.00", UAH);
		Money usd = Money.of("1.00", USD);
		assertThatThrownBy(() -> uah.add(usd)).isInstanceOf(CurrencyMismatchException.class);
		assertThatThrownBy(() -> uah.compareTo(usd)).isInstanceOf(CurrencyMismatchException.class);
	}

	/** Приклади комісії з TR-8: половинка йде до парної копійки — і вниз, і вгору. */
	@ParameterizedTest
	@CsvSource({ "2001.00, 10.00", "2003.00, 10.02", "4000.00, 20.00" })
	void roundsHalfEven(String amount, String fee) {
		assertThat(Money.of(amount, UAH).multiply(new BigDecimal("0.005"), RoundingMode.HALF_EVEN))
				.isEqualTo(Money.of(fee, UAH));
	}

	@Test
	void convertsOnlyFromItsCurrency() {
		ExchangeRate rate = new ExchangeRate(USD, UAH, new BigDecimal("41.5"));
		assertThat(rate.convert(Money.of("1000.00", USD))).isEqualTo(Money.of("41500.00", UAH));
		assertThatThrownBy(() -> rate.convert(Money.of("1.00", EUR))).isInstanceOf(CurrencyMismatchException.class);
	}

}
