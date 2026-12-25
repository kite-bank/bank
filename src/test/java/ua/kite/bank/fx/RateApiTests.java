package ua.kite.bank.fx;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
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
class RateApiTests {

	@Autowired
	MockMvcTester mvc;

	@Autowired
	JdbcClient jdbc;

	@Test
	void returnsOnlyLatestRatePerPair() {
		jdbc.sql("""
				insert into fx.rate values
				(gen_random_uuid(), 'USD', 'UAH', 39.000000, now() - interval '1 day'),
				(gen_random_uuid(), 'USD', 'UAH', 42.123456, now() + interval '1 minute')
				""").update();

		assertThat(mvc.get().uri("/api/fx/rates")).hasStatusOk().bodyJson()
				.extractingPath("$[?(@.from == 'USD')].rate").asArray().containsExactly("42.123456");
	}

}
