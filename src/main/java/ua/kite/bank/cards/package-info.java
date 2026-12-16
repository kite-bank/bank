/**
 * Картки й авторизації: hold → capture / release у ledger. Шар 3.
 * <p>
 * Публічний API модуля — класи прямо в цьому пакеті; реалізація — в {@code internal}.
 * Дозволені залежності — таблиця R3 у docs/bank/modules.md.
 */
@ApplicationModule(
		displayName = "Cards",
		allowedDependencies = { "accounts", "ledger", "shared" })
package ua.kite.bank.cards;

import org.springframework.modulith.ApplicationModule;
