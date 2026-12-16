package ua.kite.bank;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModule;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Тести меж модулів — правила з позначкою {@code M} у docs/bank/modules.md.
 * <p>
 * Без Spring-контексту і БД: Modulith читає байткод пакетів {@code ua.kite.bank.*} через ArchUnit,
 * тож тест швидкий і йде в кожному {@code ./gradlew build} (і в CI).
 */
class ModularityTests {

	static final ApplicationModules modules = ApplicationModules.of(KiteBankApplication.class);

	@Test
	void detectsAllModulesFromTheMap() {
		assertThat(modules.stream().map(ApplicationModule::getIdentifier).map(Object::toString))
				.containsExactlyInAnyOrder("auth", "ledger", "fx", "customers", "accounts", "transfers",
						"cards", "notifications", "statements", "audit", "shared");
	}

	/**
	 * Один виклик перевіряє одразу три правила; на порушенні падає з {@code Violations}, де кожен рядок
	 * називає клас і залежність:
	 * <ul>
	 * <li>R1 — немає циклів між модулями ({@code Cycle detected: Slice accounts -> Slice ledger -> Slice accounts});</li>
	 * <li>R2 — лише публічний пакет: тип з {@code internal} чужого модуля
	 * ({@code Module 'customers' depends on non-exposed type ...auth.internal...});</li>
	 * <li>R3 — лише {@code allowedDependencies} з package-info модуля
	 * ({@code Module 'fx' depends on module 'customers' via ... Allowed targets: shared.}).</li>
	 * </ul>
	 * Граф дозволених залежностей R3 сам без циклів, тож будь-який цикл водночас порушує R3; R1 —
	 * страховка на випадок, якщо хтось розширить {@code allowedDependencies}.
	 */
	@Test
	void verifiesModuleBoundaries_R1_R2_R3() {
		modules.verify();
	}

	/**
	 * Діаграми й канви модулів у build/spring-modulith-docs: загальна C4-діаграма (PlantUML), по одній на
	 * модуль і канва (.adoc) з публічним API, подіями й залежностями. Стрілки — реальні залежності з коду,
	 * а не дозволені з R3, тож поки модулі порожні, на діаграмі лише прямокутники.
	 */
	@Test
	void writesModuleDocumentation() {
		new Documenter(modules).writeDocumentation();
	}

}
