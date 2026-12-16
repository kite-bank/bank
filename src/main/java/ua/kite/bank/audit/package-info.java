/**
 * Журнал дій клієнтів і співробітників. Шар 4: на нього не залежить ніхто.
 * <p>
 * Публічний API модуля — класи прямо в цьому пакеті; реалізація — в {@code internal}.
 * Дозволені залежності — таблиця R3 у docs/bank/modules.md.
 */
@ApplicationModule(
		displayName = "Audit",
		allowedDependencies = { "customers", "auth", "accounts", "transfers", "cards", "shared" })
package ua.kite.bank.audit;

import org.springframework.modulith.ApplicationModule;
