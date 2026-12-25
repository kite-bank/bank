package ua.kite.bank.customers.internal;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import ua.kite.bank.customers.KycStatus;

/** Демо-клієнти для профілю {@code dev-auth}: ті самі id, що й у моку фронтенду. Лише в порожню таблицю. */
@Component
@Profile("dev-auth")
class DevCustomers implements ApplicationRunner {

	private final CustomerRepository customers;

	DevCustomers(CustomerRepository customers) {
		this.customers = customers;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (customers.count() > 0) {
			return;
		}
		Customer olena = customer(1, "olena@example.com", "Олена", "Коваль", "+380671112233", "1994-03-12");
		olena.decideKyc(KycStatus.VERIFIED);
		Customer taras = customer(2, "taras@example.com", "Тарас", "Мельник", "+380502223344", "1988-10-02");
		taras.decideKyc(KycStatus.VERIFIED);
		Customer iryna = customer(3, "iryna@example.com", "Ірина", "Бондар", "+380933334455", "2001-06-25");
		customers.saveAll(List.of(olena, taras, iryna));
	}

	private static Customer customer(int n, String email, String first, String last, String phone, String birth) {
		UUID id = UUID.fromString("00000000-0000-4000-8000-00000000000" + n);
		return new Customer(id, email, first, last, phone, LocalDate.parse(birth), Instant.now());
	}

}
