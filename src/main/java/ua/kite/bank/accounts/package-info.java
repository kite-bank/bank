/**
 * Рахунки: IBAN, валюта, стан. Баланс не зберігає — питає ledger. Шар 2.
 * <p>
 * Публічний API модуля — класи прямо в цьому пакеті; реалізація — в {@code internal}.
 * Дозволені залежності — таблиця R3 у docs/bank/modules.md.
 */
@ApplicationModule(
		displayName = "Accounts",
		allowedDependencies = { "customers", "ledger", "shared" })
package ua.kite.bank.accounts;

import org.springframework.modulith.ApplicationModule;
