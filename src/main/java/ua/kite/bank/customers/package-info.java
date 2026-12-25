/**
 * Профіль клієнта, KYC, блокування. Шар 1.
 * <p>
 * Публічний API модуля — класи прямо в цьому пакеті; реалізація — в {@code internal}.
 * Дозволені залежності — таблиця R3 у docs/bank/modules.md.
 */
@ApplicationModule(
		displayName = "Customers",
		allowedDependencies = { "auth", "auth :: security", "shared" })
package ua.kite.bank.customers;

import org.springframework.modulith.ApplicationModule;
