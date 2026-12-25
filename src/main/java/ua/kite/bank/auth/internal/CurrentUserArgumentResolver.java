package ua.kite.bank.auth.internal;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import ua.kite.bank.auth.security.CurrentUser;
import ua.kite.bank.shared.DomainException;

/**
 * Дає контролерам параметр {@link CurrentUser}. Без джерела — 401.
 * <p>
 * Резолвер мусить бути зареєстрований завжди: інакше Spring зібрав би {@code CurrentUser} з параметрів
 * запиту, і {@code ?role=ADMIN} зробив би адміном будь-кого.
 */
@Component
class CurrentUserArgumentResolver implements HandlerMethodArgumentResolver, WebMvcConfigurer {

	private final ObjectProvider<CurrentUserSource> source;

	CurrentUserArgumentResolver(ObjectProvider<CurrentUserSource> source) {
		this.source = source;
	}

	@Override
	public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
		resolvers.add(this);
	}

	@Override
	public boolean supportsParameter(MethodParameter parameter) {
		return parameter.getParameterType() == CurrentUser.class;
	}

	@Override
	public CurrentUser resolveArgument(MethodParameter parameter, ModelAndViewContainer container,
			NativeWebRequest request, WebDataBinderFactory binderFactory) {
		CurrentUserSource available = source.getIfAvailable();
		if (available == null) {
			throw new DomainException.Unauthenticated();
		}
		return available.resolve(request.getNativeRequest(HttpServletRequest.class))
				.orElseThrow(DomainException.Unauthenticated::new);
	}

}
