package ua.kite.bank;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModule;
import org.springframework.modulith.core.ApplicationModules;

import static org.assertj.core.api.Assertions.assertThat;

class ModularityTests {

	static final ApplicationModules modules = ApplicationModules.of(KiteBankApplication.class);

	@Test
	void detectsAllModulesFromTheMap() {
		assertThat(modules.stream().map(ApplicationModule::getIdentifier).map(Object::toString))
				.containsExactlyInAnyOrder("auth", "ledger", "fx", "customers", "accounts", "transfers",
						"cards", "notifications", "statements", "audit", "shared");
	}

	@Test
	void verifiesModuleBoundaries() {
		modules.verify();
	}

}
