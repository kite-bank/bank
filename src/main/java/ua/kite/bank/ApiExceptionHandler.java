package ua.kite.bank;

import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import ua.kite.bank.shared.DomainException;

/**
 * Помилки всіх модулів — у форматі ProblemDetail (RFC 9457). Живе в корені застосунку, бо спільний для
 * всіх, а {@code shared} не бачить Spring (R4).
 */
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	record FieldProblem(String field, String message) {
	}

	@ExceptionHandler
	ProblemDetail handle(DomainException e) {
		HttpStatus status = switch (e) {
			case DomainException.Unauthenticated _ -> HttpStatus.UNAUTHORIZED;
			case DomainException.Forbidden _ -> HttpStatus.FORBIDDEN;
			case DomainException.NotFound _ -> HttpStatus.NOT_FOUND;
			case DomainException.Conflict _ -> HttpStatus.CONFLICT;
		};
		return ProblemDetail.forStatusAndDetail(status, e.getMessage());
	}

	/** Стандартна відповідь Spring не каже, які поля хибні; додаємо {@code errors} з усіма одразу (CA-1). */
	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		ProblemDetail body = ProblemDetail.forStatusAndDetail(status, "Перевірте заповнені поля");
		List<FieldProblem> errors = e.getBindingResult().getFieldErrors().stream()
				.map(f -> new FieldProblem(f.getField(), f.getDefaultMessage()))
				.toList();
		body.setProperty("errors", errors);
		return handleExceptionInternal(e, body, headers, status, request);
	}

}
