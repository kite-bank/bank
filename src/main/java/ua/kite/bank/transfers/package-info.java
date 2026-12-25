/**
 * Перекази, зокрема валютні за котируванням fx; ліміти, ідемпотентність. Шар 3.
 * <p>
 * Публічний API модуля — класи прямо в цьому пакеті; реалізація — в {@code internal}.
 * Дозволені залежності — таблиця R3 у docs/bank/modules.md.
 */
@ApplicationModule(
		displayName = "Transfers",
		allowedDependencies = { "accounts", "ledger", "fx", "auth :: security", "shared" })
package ua.kite.bank.transfers;

import org.springframework.modulith.ApplicationModule;
