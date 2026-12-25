plugins {
	java
	// Boot-плагін: задачі bootRun / bootJar і версії всіх Spring-залежностей (BOM Boot).
	id("org.springframework.boot") version "4.2.0"
	// Дає блок dependencyManagement: імпорт BOM, щоб не писати версії біля кожної залежності.
	id("io.spring.dependency-management") version "1.1.7"
}

group = "ua.kite"
version = "0.0.1-SNAPSHOT"
description = "Kite Bank — навчальний необанк, модульний моноліт (ADR-001)"

java {
	// Gradle збирає саме на JDK 25, навіть якщо JAVA_HOME або CI дивиться на іншу.
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
}

repositories {
	mavenCentral()
}

// Modulith має власний реліз-цикл, тому його BOM підключаємо окремо від BOM Boot.
// 2.2.x — лінія для Spring Boot 4.2.x.
extra["springModulithVersion"] = "2.2.0"

dependencyManagement {
	imports {
		mavenBom("org.springframework.modulith:spring-modulith-bom:${property("springModulithVersion")}")
	}
}

dependencies {
	// Boot 4 розбив стартери: webmvc — це Spring MVC + вбудований Tomcat + Jackson.
	implementation("org.springframework.boot:spring-boot-starter-webmvc")
	// Ядро Modulith: розпізнає модулі за пакетами ua.kite.bank.<модуль>.
	implementation("org.springframework.modulith:spring-modulith-starter-core")
	// Spring Data JPA (Hibernate) для CRUD-модулів; усередині — той самий starter-jdbc, тож JdbcClient теж є.
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	// Bean Validation: @Valid на тілах запитів.
	implementation("org.springframework.boot:spring-boot-starter-validation")
	// Boot 4 виніс автоконфігурацію Flyway в окремий стартер: міграції з db/migration на старті.
	implementation("org.springframework.boot:spring-boot-starter-flyway")
	// Від Flyway 10 підтримка кожної СУБД — окремий модуль; без нього «Unsupported Database».
	implementation("org.flywaydb:flyway-database-postgresql")
	// JDBC-драйвер потрібен лише під час виконання: у коді ми з ним напряму не працюємо.
	runtimeOnly("org.postgresql:postgresql")

	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
	// @ServiceConnection: Boot сам бере URL/логін/пароль із контейнера, без властивостей.
	testImplementation("org.springframework.boot:spring-boot-testcontainers")
	// Testcontainers 2.x: модуль Postgres (Boot керує версією).
	testImplementation("org.testcontainers:testcontainers-postgresql")
	testImplementation("org.testcontainers:testcontainers-junit-jupiter")
	// verify(), @ApplicationModuleTest, Scenario — знадобляться для тестів меж модулів.
	testImplementation("org.springframework.modulith:spring-modulith-starter-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
	// Без цього Gradle не знайде тести JUnit 5/6 і «зелено» пропустить їх усі.
	useJUnitPlatform()
}
