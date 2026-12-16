package ua.kite.bank;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Справжній Postgres для тестів: той самий образ, що й у compose.yaml.
 * <p>
 * Контейнер — Spring-бін, тож стартує разом із тестовим контекстом і
 * перевикористовується між тестами з тим самим контекстом. {@code @ServiceConnection}
 * підставляє його URL/логін/пароль у DataSource замість значень з application.yaml.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

	@Bean
	@ServiceConnection
	PostgreSQLContainer postgresContainer() {
		return new PostgreSQLContainer("postgres:18-alpine");
	}

}
