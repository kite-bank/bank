/**
 * Користувачі (клієнти й співробітники), паролі, ролі, вхід. Шар 0: найнижчий модуль ідентичності.
 * <p>
 * Публічний API модуля — класи прямо в цьому пакеті; реалізація — в {@code internal}.
 * Дозволені залежності — таблиця R3 у docs/bank/modules.md.
 */
@ApplicationModule(
		displayName = "Auth",
		allowedDependencies = { "shared" })
package ua.kite.bank.auth;

import org.springframework.modulith.ApplicationModule;
