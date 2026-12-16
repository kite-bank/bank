/**
 * Спільні типи без бізнес-логіки: {@code Money}, {@code Currency}, ідентифікатори.
 * <p>
 * Від shared можуть залежати всі модулі, а сам він — ні від кого (порожній список нижче).
 * Без Spring і JPA (R4, перевірить ArchUnit); виняток — майбутній {@code shared.jpa} (ADR-002).
 */
@ApplicationModule(
		displayName = "Shared",
		allowedDependencies = {})
package ua.kite.bank.shared;

import org.springframework.modulith.ApplicationModule;
