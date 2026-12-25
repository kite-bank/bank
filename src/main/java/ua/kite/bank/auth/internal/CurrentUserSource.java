package ua.kite.bank.auth.internal;

import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;

import ua.kite.bank.auth.security.CurrentUser;

/**
 * Звідки береться поточний користувач. Справжня реалізація — з перевіреного JWT; поки її немає, є лише
 * {@link DevCurrentUserSource}, а без профілю {@code dev-auth} кожен запит отримує 401.
 */
interface CurrentUserSource {

	Optional<CurrentUser> resolve(HttpServletRequest request);

}
