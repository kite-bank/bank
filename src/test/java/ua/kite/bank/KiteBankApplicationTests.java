package ua.kite.bank;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class KiteBankApplicationTests {

	@Autowired
	JdbcClient jdbc;

	@Test
	void contextLoads() {
	}

	@Test
	void flywayAppliesBaselineMigration() {
		Boolean applied = jdbc.sql("""
				select success from flyway_schema_history where version = '1'
				""").query(Boolean.class).single();

		assertThat(applied).isTrue();
	}

}
