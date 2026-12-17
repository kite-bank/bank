package ua.kite.bank;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaAccess;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaCodeUnit;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.CompositeArchRule;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.assignableTo;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideOutsideOfPackage;
import static com.tngtech.archunit.core.domain.properties.CanBeAnnotated.Predicates.metaAnnotatedWith;
import static com.tngtech.archunit.core.domain.properties.HasName.Predicates.nameEndingWith;
import static com.tngtech.archunit.lang.conditions.ArchConditions.be;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * Тести меж модулів — правила з позначкою {@code A} у docs/bank/modules.md (R4–R10). Правила {@code M}
 * (R1–R3) — у {@link ModularityTests}.
 * <p>
 * Як і там, без Spring-контексту й БД: ArchUnit читає байткод {@code ua.kite.bank..} з main (без тестів).
 * <p>
 * Типи JPA, Spring Data і {@code @ApplicationModuleListener} ми ще не підключили, тому правила називають
 * їх рядком, а не {@code .class}: ArchUnit бачить анотацію за іменем, навіть якщо класу немає на classpath.
 * <p>
 * {@code allowEmptyShould(true)}: модулі поки порожні, а за замовчуванням ArchUnit вважає правило, яке не
 * знайшло жодного класу для перевірки, помилкою («failed to check any classes»). Коли код з'явиться, правила
 * почнуть працювати самі.
 */
class ArchitectureTests {

	static final String ROOT = "ua.kite.bank";

	static final String SHARED = ROOT + ".shared..";

	/** Шар 4: слухачі, на які не залежить ніхто. */
	static final List<String> LISTENER_MODULES = List.of("audit", "notifications", "statements");

	static final String ENTITY = "jakarta.persistence.Entity";

	static final String EVENT_LISTENER = "org.springframework.context.event.EventListener";

	static final String APPLICATION_MODULE_LISTENER = "org.springframework.modulith.events.ApplicationModuleListener";

	static final JavaClasses classes = new ClassFileImporter()
			.withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
			.importPackages(ROOT);

	// ── R4 ──────────────────────────────────────────────────────────────────────────────────────────

	/**
	 * R4: shared — найнижчий шар, прості record і enum. Він не бачить жодного модуля (і кореневого
	 * {@code KiteBankApplication}), не тягне Spring, а JPA дозволено лише в {@code shared.jpa} (ADR-002).
	 * <p>
	 * {@code package-info} виключаємо: його {@code @ApplicationModule} — метадані Modulith, а не код.
	 */
	@Test
	void sharedHasNoModulesSpringOrJpa_R4() {
		ArchRule noModulesNoSpring = noClasses()
				.that().resideInAPackage(SHARED)
				.and().doNotHaveSimpleName("package-info")
				.should().dependOnClassesThat(resideInAPackage(ROOT + "..").and(resideOutsideOfPackage(SHARED))
						.as("live in another module or the application root"))
				.orShould().dependOnClassesThat().resideInAPackage("org.springframework..")
				.allowEmptyShould(true);

		ArchRule jpaOnlyInSharedJpa = noClasses()
				.that().resideInAPackage(SHARED)
				.and().resideOutsideOfPackage(ROOT + ".shared.jpa..")
				.and().doNotHaveSimpleName("package-info")
				.should().dependOnClassesThat().resideInAPackage("jakarta.persistence..")
				.allowEmptyShould(true);

		CompositeArchRule.of(noModulesNoSpring).and(jpaOnlyInSharedJpa).check(classes);
	}

	// ── R5 ──────────────────────────────────────────────────────────────────────────────────────────

	/**
	 * R5: на audit, notifications, statements не залежить ніхто — ні нижчі модулі, ні сусіди по шару.
	 * <p>
	 * R3 вже це забороняє (їх немає в жодному {@code allowedDependencies}), але R3 живе в package-info і
	 * правиться одним рядком. Це правило — запобіжник від такої правки.
	 */
	@Test
	void nobodyDependsOnListenerModules_R5() {
		CompositeArchRule rule = null;
		for (String module : LISTENER_MODULES) {
			String pkg = ROOT + "." + module + "..";
			ArchRule r = noClasses()
					.that().resideOutsideOfPackage(pkg)
					.should().dependOnClassesThat().resideInAPackage(pkg)
					.allowEmptyShould(true);
			rule = rule == null ? CompositeArchRule.of(r) : rule.and(r);
		}
		rule.check(classes);
	}

	// ── R6 ──────────────────────────────────────────────────────────────────────────────────────────

	/**
	 * R6: сутності й репозиторії — деталь реалізації, тому лише в {@code <модуль>.internal}. Разом із R2
	 * (чужий internal недоступний) це означає, що між модулями немає JPA-зв'язків.
	 * <p>
	 * Репозиторій — що-небудь із трьох: інтерфейс Spring Data, клас з {@code @Repository} або просто
	 * {@code *Repository} (наприклад, на JdbcClient без анотації).
	 */
	@Test
	void entitiesAndRepositoriesLiveInInternal_R6() {
		DescribedPredicate<JavaClass> repository = assignableTo("org.springframework.data.repository.Repository")
				.or(metaAnnotatedWith("org.springframework.stereotype.Repository"))
				.or(nameEndingWith("Repository"))
				.as("repositories");

		ArchRule entities = classes()
				.that().areMetaAnnotatedWith(ENTITY)
				.should().resideInAPackage(ROOT + ".*.internal..")
				.allowEmptyShould(true);

		ArchRule repositories = classes()
				.that(repository)
				.should().resideInAPackage(ROOT + ".*.internal..")
				.allowEmptyShould(true);

		CompositeArchRule.of(entities).and(repositories).check(classes);
	}

	// ── R7 ──────────────────────────────────────────────────────────────────────────────────────────

	/**
	 * R7: подія — незмінний {@code record} прямо в публічному пакеті модуля ({@code ua.kite.bank.accounts},
	 * а не {@code accounts.internal} чи {@code accounts.events}).
	 * <p>
	 * «Подія» — будь-який наш тип, який або слухають (параметр методу з {@code @EventListener} чи похідною
	 * анотацією), або публікують: тип, конструктор якого викликано в тому самому методі, що й
	 * {@code ApplicationEventPublisher.publishEvent} — тобто типовий {@code events.publishEvent(new AccountClosed(...))}.
	 * (Modulith уміє шукати опубліковані події сам, але без jMolecules {@code @DomainEvent} цей виклик не бачить.)
	 * <p>
	 * Правило суворе, як у карті: навіть подія, яку модуль слухає сам, — публічний record, а не клас в internal.
	 */
	@Test
	void eventsArePublicRecords_R7() {
		Set<String> events = new HashSet<>();
		classes.stream()
				.flatMap(c -> c.getMethods().stream())
				.filter(m -> m.isMetaAnnotatedWith(EVENT_LISTENER))
				.flatMap(m -> m.getRawParameterTypes().stream())
				.forEach(t -> events.add(t.getName()));
		classes.stream()
				.flatMap(c -> c.getCodeUnits().stream())
				.filter(ArchitectureTests::publishesEvent)
				.flatMap(m -> m.getConstructorCallsFromSelf().stream())
				.map(call -> call.getTargetOwner().getName())
				.filter(name -> name.startsWith(ROOT + "."))
				.forEach(events::add);

		classes()
				.that(describe("are events (listened to or published)", (JavaClass c) -> events.contains(c.getName())))
				.should(be(describe("records", JavaClass::isRecord)))
				.andShould().resideInAPackage(ROOT + ".*")
				.allowEmptyShould(true)
				.check(classes);
	}

	static boolean publishesEvent(JavaCodeUnit method) {
		return method.getMethodCallsFromSelf().stream()
				.anyMatch(call -> call.getName().equals("publishEvent")
						&& call.getTargetOwner().isAssignableTo("org.springframework.context.ApplicationEventPublisher"));
	}

	// ── R8 ──────────────────────────────────────────────────────────────────────────────────────────

	/**
	 * R8: подію чужого модуля слухаємо лише через {@code @ApplicationModuleListener} — після коміту, в окремій
	 * транзакції, з таблицею публікацій. Голий {@code @EventListener} виконався б у транзакції відправника,
	 * а {@code @TransactionalEventListener} — без нової транзакції і без outbox.
	 * <p>
	 * Подію свого модуля можна слухати як завгодно — це внутрішня справа модуля.
	 */
	@Test
	void foreignEventsUseApplicationModuleListener_R8() {
		methods()
				.that(describe("listen to another module's events", ArchitectureTests::listensToForeignEvent))
				.should().beAnnotatedWith(APPLICATION_MODULE_LISTENER)
				.allowEmptyShould(true)
				.check(classes);
	}

	static boolean listensToForeignEvent(JavaMethod method) {
		if (!method.isMetaAnnotatedWith(EVENT_LISTENER)) {
			return false;
		}
		String own = moduleOf(method.getOwner());
		return method.getRawParameterTypes().stream()
				.map(ArchitectureTests::moduleOf)
				.anyMatch(m -> m != null && !m.equals(own));
	}

	// ── R9 ──────────────────────────────────────────────────────────────────────────────────────────

	/**
	 * R9: таблиці {@code ledger.*} змінюють лише класи {@code ledger.internal}. ArchUnit бачить типи, а не SQL,
	 * тож перевіряємо дві речі, які видно в байткоді:
	 * <ol>
	 * <li>клас, змаплений на схему {@code ledger} ({@code @Table(schema = "ledger")} JPA чи Spring Data JDBC),
	 * лежить у {@code ledger.internal};</li>
	 * <li>сутності й репозиторії ledger використовує лише {@code ledger.internal} — навіть публічний пакет
	 * самого ledger іде через сервіс, а не в репозиторій напряму.</li>
	 * </ol>
	 * Сирий SQL {@code insert into ledger.posting} з JdbcClient іншого модуля ArchUnit не побачить — це закриють
	 * окремі ролі БД на схему (тиждень 2).
	 */
	@Test
	void onlyLedgerInternalWritesLedgerTables_R9() {
		String ledgerInternal = ROOT + ".ledger.internal..";

		ArchRule mappedOnLedgerSchema = classes()
				.that(describe("are mapped on schema 'ledger'", ArchitectureTests::mappedOnLedgerSchema))
				.should().resideInAPackage(ledgerInternal)
				.allowEmptyShould(true);

		DescribedPredicate<JavaClass> ledgerPersistence = resideInAPackage(ROOT + ".ledger..")
				.and(metaAnnotatedWith(ENTITY)
						.or(assignableTo("org.springframework.data.repository.Repository"))
						.or(metaAnnotatedWith("org.springframework.stereotype.Repository"))
						.or(nameEndingWith("Repository")))
				.as("are ledger entities or repositories");

		ArchRule onlyInternalTouchesPersistence = noClasses()
				.that().resideOutsideOfPackage(ledgerInternal)
				.should().dependOnClassesThat(ledgerPersistence)
				.allowEmptyShould(true);

		CompositeArchRule.of(mappedOnLedgerSchema).and(onlyInternalTouchesPersistence).check(classes);
	}

	static boolean mappedOnLedgerSchema(JavaClass c) {
		return List.of("jakarta.persistence.Table", "org.springframework.data.relational.core.mapping.Table")
				.stream()
				.flatMap(a -> c.tryGetAnnotationOfType(a).stream())
				.flatMap(a -> a.get("schema").stream())
				.anyMatch("ledger"::equals);
	}

	// ── R10 ─────────────────────────────────────────────────────────────────────────────────────────

	/**
	 * R10: шар 4 лише читає. З API інших модулів він може кликати тільки:
	 * <ul>
	 * <li>query-сервіси — публічні типи з назвою {@code *Queries} ({@code CustomerQueries}, {@code AccountQueries});</li>
	 * <li>аксесори подій-record, які він отримав у слухач.</li>
	 * </ul>
	 * Конструктори чужих типів (зокрема створити й опублікувати чужу подію) — заборонені. shared не рахується:
	 * {@code Money.add} — не виклик чужого модуля.
	 */
	@Test
	void listenerModulesOnlyReadOtherModules_R10() {
		String[] layer4 = LISTENER_MODULES.stream().map(m -> ROOT + "." + m + "..").toArray(String[]::new);

		noClasses()
				.that().resideInAnyPackage(layer4)
				.should().callMethodWhere(describe("target is a non-query method of another module",
						call -> intoOtherModule(call) && !isQueryOrEvent(call.getTargetOwner())))
				.orShould().callConstructorWhere(describe("target is a constructor of another module",
						ArchitectureTests::intoOtherModule))
				.allowEmptyShould(true)
				.check(classes);
	}

	static boolean intoOtherModule(JavaAccess<?> access) {
		String from = moduleOf(access.getOriginOwner());
		String to = moduleOf(access.getTargetOwner());
		return to != null && !to.equals("shared") && !to.equals(from);
	}

	static boolean isQueryOrEvent(JavaClass type) {
		return type.getSimpleName().endsWith("Queries") || type.isRecord();
	}

	// ── helpers ─────────────────────────────────────────────────────────────────────────────────────

	/** Модуль = перший сегмент після {@code ua.kite.bank}; {@code null} — не наш тип або корінь застосунку. */
	static String moduleOf(JavaClass type) {
		String pkg = type.getPackageName();
		if (!pkg.startsWith(ROOT + ".")) {
			return null;
		}
		String rest = pkg.substring(ROOT.length() + 1);
		int dot = rest.indexOf('.');
		return dot < 0 ? rest : rest.substring(0, dot);
	}

}
