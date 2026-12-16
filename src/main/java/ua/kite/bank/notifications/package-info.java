/**
 * Листи клієнтам за доменними подіями. Шар 4: на нього не залежить ніхто.
 * <p>
 * Публічний API модуля — класи прямо в цьому пакеті; реалізація — в {@code internal}.
 * Дозволені залежності — таблиця R3 у docs/bank/modules.md.
 */
@ApplicationModule(
		displayName = "Notifications",
		allowedDependencies = { "customers", "accounts", "transfers", "cards", "shared" })
package ua.kite.bank.notifications;

import org.springframework.modulith.ApplicationModule;
