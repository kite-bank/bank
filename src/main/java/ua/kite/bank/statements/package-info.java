/**
 * Виписки — власна read-модель з OperationRecorded. Шар 4: на нього не залежить ніхто.
 * <p>
 * Публічний API модуля — класи прямо в цьому пакеті; реалізація — в {@code internal}.
 * Дозволені залежності — таблиця R3 у docs/bank/modules.md.
 */
@ApplicationModule(
		displayName = "Statements",
		allowedDependencies = { "ledger", "accounts", "shared" })
package ua.kite.bank.statements;

import org.springframework.modulith.ApplicationModule;
