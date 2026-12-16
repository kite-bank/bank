/**
 * Подвійний запис: операції, проводки, hold, баланси. Шар 0: єдиний, хто пише гроші.
 * <p>
 * Публічний API модуля — класи прямо в цьому пакеті; реалізація — в {@code internal}.
 * Дозволені залежності — таблиця R3 у docs/bank/modules.md.
 */
@ApplicationModule(
		displayName = "Ledger",
		allowedDependencies = { "shared" })
package ua.kite.bank.ledger;

import org.springframework.modulith.ApplicationModule;
