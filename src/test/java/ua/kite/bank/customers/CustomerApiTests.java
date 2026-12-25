package ua.kite.bank.customers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import ua.kite.bank.TestcontainersConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

/** CA-3 і CA-4 через HTTP; користувачів дає заглушка dev-auth. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev-auth")
@Import(TestcontainersConfiguration.class)
@RecordApplicationEvents
class CustomerApiTests {

	static final String OLENA = "00000000-0000-4000-8000-000000000001";

	static final String IRYNA = "00000000-0000-4000-8000-000000000003";

	static final String STAFF = "00000000-0000-4000-9000-000000000001";

	static final String AS_IRYNA = "Bearer dev.CLIENT." + STAFF + "." + IRYNA;

	static final String AS_OPERATOR = "Bearer dev.OPERATOR." + STAFF;

	@Autowired
	MockMvcTester mvc;

	@Autowired
	JdbcClient jdbc;

	@BeforeEach
	void resetIryna() {
		jdbc.sql("update customers.customer set kyc_status = 'PENDING', first_name = 'Ірина', phone = '+380933334455' where id = :id::uuid")
				.param("id", IRYNA).update();
	}

	@Test
	void clientSeesOwnProfile() {
		assertThat(mvc.get().uri("/api/customers/me").header("Authorization", AS_IRYNA))
				.hasStatusOk().bodyJson()
				.hasPathSatisfying("$.email", v -> v.assertThat().isEqualTo("iryna@example.com"))
				.hasPathSatisfying("$.kycStatus", v -> v.assertThat().isEqualTo("PENDING"));
	}

	@Test
	void clientChangesNameAndCannotTouchKyc() {
		assertThat(mvc.patch().uri("/api/customers/me").header("Authorization", AS_IRYNA)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"firstName": "Іра", "kycStatus": "VERIFIED"}"""))
				.hasStatusOk().bodyJson()
				.hasPathSatisfying("$.firstName", v -> v.assertThat().isEqualTo("Іра"))
				.hasPathSatisfying("$.lastName", v -> v.assertThat().isEqualTo("Бондар"))
				.hasPathSatisfying("$.kycStatus", v -> v.assertThat().isEqualTo("PENDING"));
	}

	@Test
	void takenPhoneIsConflict() {
		assertThat(mvc.patch().uri("/api/customers/me").header("Authorization", AS_IRYNA)
				.contentType(MediaType.APPLICATION_JSON).content("""
						{"phone": "+380671112233"}"""))
				.hasStatus(409);
	}

	@Test
	void reportsAllInvalidFieldsAtOnce() {
		assertThat(mvc.patch().uri("/api/customers/me").header("Authorization", AS_IRYNA)
				.contentType(MediaType.APPLICATION_JSON).content("""
						{"firstName": " ", "phone": "123"}"""))
				.hasStatus(400).bodyJson().extractingPath("$.errors[*].field").asArray()
				.containsExactlyInAnyOrder("firstName", "phone");
	}

	@Test
	void operatorDecidesKycOnce(ApplicationEvents events) {
		assertThat(decideKyc(AS_OPERATOR, IRYNA, "VERIFIED", "Документи збігаються")).hasStatusOk();
		assertThat(events.stream(KycChanged.class)).singleElement()
				.satisfies(e -> assertThat(e.reason()).isEqualTo("Документи збігаються"))
				.satisfies(e -> assertThat(e.actorId()).hasToString(STAFF));

		assertThat(decideKyc(AS_OPERATOR, IRYNA, "REJECTED", "Передумали")).hasStatus(409);
	}

	@Test
	void kycNeedsReasonDecisionAndExistingCustomer() {
		assertThat(decideKyc(AS_OPERATOR, IRYNA, "VERIFIED", " ")).hasStatus(400);
		assertThat(decideKyc(AS_OPERATOR, IRYNA, "PENDING", "x")).hasStatus(400);
		assertThat(decideKyc(AS_OPERATOR, STAFF, "VERIFIED", "x")).hasStatus(404);
	}

	@Test
	void clientCannotUseStaffEndpoints() {
		assertThat(decideKyc(AS_IRYNA, IRYNA, "VERIFIED", "сама собі")).hasStatus(403);
		assertThat(mvc.get().uri("/api/customers").header("Authorization", AS_IRYNA)).hasStatus(403);
		assertThat(mvc.get().uri("/api/customers/" + OLENA).header("Authorization", AS_IRYNA)).hasStatus(403);
	}

	@Test
	void operatorSearchesByNameAndFilters() {
		assertThat(mvc.get().uri("/api/customers?query=олена ков").header("Authorization", AS_OPERATOR))
				.hasStatusOk().bodyJson().extractingPath("$.items[*].id").asArray().containsExactly(OLENA);
		assertThat(mvc.get().uri("/api/customers?kyc=PENDING&access=ACTIVE").header("Authorization", AS_OPERATOR))
				.hasStatusOk().bodyJson().extractingPath("$.items[*].id").asArray().containsExactly(IRYNA);
		// «_» — звичайний символ, а не «будь-яка літера».
		assertThat(mvc.get().uri("/api/customers?query=_").header("Authorization", AS_OPERATOR))
				.hasStatusOk().bodyJson().extractingPath("$.total").isEqualTo(0);
	}

	private MockMvcTester.MockMvcRequestBuilder decideKyc(String as, String id, String status, String reason) {
		return mvc.post().uri("/api/customers/" + id + "/kyc").header("Authorization", as)
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"status": "%s", "reason": "%s"}""".formatted(status, reason));
	}

}
