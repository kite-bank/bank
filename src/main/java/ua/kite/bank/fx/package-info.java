/**
 * Курси валют і котирування. Шар 0: листок, лише зовнішній API курсів.
 * <p>
 * Публічний API модуля — класи прямо в цьому пакеті; реалізація — в {@code internal}.
 * Дозволені залежності — таблиця R3 у docs/bank/modules.md.
 */
@ApplicationModule(
		displayName = "FX",
		allowedDependencies = { "shared" })
package ua.kite.bank.fx;

import org.springframework.modulith.ApplicationModule;
