package ua.kite.bank.transfers;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.transaction.annotation.Transactional;

import ua.kite.bank.TestcontainersConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev-auth")
@Import(TestcontainersConfiguration.class)
@Transactional
class TariffApiTests {

	static final String USER = "00000000-0000-4000-9000-000000000001";

	@Autowired
	MockMvcTester mvc;

	@Test
	void startsWithValuesFromStories() {
		assertThat(mvc.get().uri("/api/transfers/tariff").header("Authorization", "Bearer dev.OPERATOR." + USER))
				.hasStatusOk().bodyJson().isLenientlyEqualTo("""
						{"dailyLimit": {"amount": "50000.00", "currency": "UAH"}, "feeRate": "0.0050", "feeMinimum": "5.00"}""");
	}

	@Test
	void onlyAdminChangesIt() {
		String body = """
				{"dailyLimit": {"amount": "60000.00", "currency": "UAH"}, "feeRate": "0.01", "feeMinimum": "7.50", "reason": "Новий тариф"}""";
		assertThat(put("OPERATOR", body)).hasStatus(403);
		assertThat(put("ADMIN", body)).hasStatusOk().bodyJson().extractingPath("$.dailyLimit.amount")
				.isEqualTo("60000.00");
	}

	@Test
	void rejectsTooPreciseOrForeignAmounts() {
		assertThat(put("ADMIN", """
				{"dailyLimit": {"amount": "1.005", "currency": "UAH"}, "feeRate": "0.01", "feeMinimum": "5", "reason": "x"}"""))
				.hasStatus(400);
		assertThat(put("ADMIN", """
				{"dailyLimit": {"amount": "1.00", "currency": "USD"}, "feeRate": "0.01", "feeMinimum": "5", "reason": "x"}"""))
				.hasStatus(400);
	}

	private MockMvcTester.MockMvcRequestBuilder put(String role, String body) {
		return mvc.put().uri("/api/transfers/tariff").header("Authorization", "Bearer dev." + role + "." + USER)
				.contentType(MediaType.APPLICATION_JSON).content(body);
	}

}
