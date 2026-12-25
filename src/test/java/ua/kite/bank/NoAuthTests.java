package ua.kite.bank;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import static org.assertj.core.api.Assertions.assertThat;

/** Без профілю dev-auth (тобто скрізь, крім локальної розробки) заглушка входу не працює. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class NoAuthTests {

	@Autowired
	MockMvcTester mvc;

	@Test
	void devTokenIsRejected() {
		assertThat(mvc.get().uri("/api/customers")
				.header("Authorization", "Bearer dev.ADMIN.00000000-0000-4000-9000-000000000001"))
				.hasStatus(401);
	}

	@Test
	void currentUserIsNotBoundFromQueryParameters() {
		assertThat(mvc.get().uri("/api/customers?role=ADMIN&userId=00000000-0000-4000-9000-000000000001"))
				.hasStatus(401);
	}

}
