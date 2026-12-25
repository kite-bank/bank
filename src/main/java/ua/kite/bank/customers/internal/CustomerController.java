package ua.kite.bank.customers.internal;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ua.kite.bank.auth.security.CurrentUser;
import ua.kite.bank.customers.AccessStatus;
import ua.kite.bank.customers.KycStatus;
import ua.kite.bank.shared.PageResponse;

/** Профіль клієнта і робота оператора з KYC (CA-3, CA-4). */
@RestController
@RequestMapping("/api/customers")
class CustomerController {

	private static final int MAX_PAGE_SIZE = 100;

	private final CustomerService service;

	CustomerController(CustomerService service) {
		this.service = service;
	}

	record CustomerResponse(UUID id, String email, String firstName, String lastName, String phone,
			LocalDate birthDate, KycStatus kycStatus, AccessStatus accessStatus, Instant registeredAt) {

		static CustomerResponse from(Customer c) {
			return new CustomerResponse(c.getId(), c.getEmail(), c.getFirstName(), c.getLastName(), c.getPhone(),
					c.getBirthDate(), c.getKycStatus(), c.getAccessStatus(), c.getRegisteredAt());
		}

	}

	/** Відсутнє поле не змінюється. KYC тут немає: клієнт не може змінити його сам. */
	record UpdateProfileRequest(
			@Pattern(regexp = "(?s).*\\S.*", message = "Вкажіть ім’я") @Size(max = 100, message = "До 100 символів") String firstName,
			@Pattern(regexp = "(?s).*\\S.*", message = "Вкажіть прізвище") @Size(max = 100, message = "До 100 символів") String lastName,
			@Pattern(regexp = "\\+380\\d{9}", message = "Вкажіть телефон у форматі +380XXXXXXXXX") String phone) {
	}

	record KycDecisionRequest(
			@NotNull(message = "Вкажіть рішення") KycStatus status,
			@NotBlank(message = "Вкажіть причину") @Size(max = 500, message = "До 500 символів") String reason) {

		@AssertTrue(message = "Рішення — VERIFIED або REJECTED")
		boolean isDecision() {
			return status != KycStatus.PENDING;
		}

	}

	@GetMapping("/me")
	CustomerResponse me(CurrentUser user) {
		return CustomerResponse.from(service.get(user.requireCustomerId()));
	}

	@PatchMapping("/me")
	CustomerResponse updateMe(CurrentUser user, @Valid @RequestBody UpdateProfileRequest body) {
		return CustomerResponse.from(service.updateProfile(user.requireCustomerId(), body.firstName(),
				body.lastName(), body.phone()));
	}

	@GetMapping
	PageResponse<CustomerResponse> search(CurrentUser user, @RequestParam(required = false) String query,
			@RequestParam(required = false) KycStatus kyc, @RequestParam(required = false) AccessStatus access,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "25") int size) {
		user.requireStaff();
		Page<Customer> found = service.search(query, kyc, access, Math.max(page, 0),
				Math.clamp(size, 1, MAX_PAGE_SIZE));
		return new PageResponse<>(found.map(CustomerResponse::from).getContent(), found.getNumber(),
				found.getSize(), found.getTotalElements());
	}

	@GetMapping("/{id}")
	CustomerResponse get(CurrentUser user, @PathVariable UUID id) {
		user.requireStaff();
		return CustomerResponse.from(service.get(id));
	}

	@PostMapping("/{id}/kyc")
	CustomerResponse decideKyc(CurrentUser user, @PathVariable UUID id, @Valid @RequestBody KycDecisionRequest body) {
		UUID actorId = user.requireStaff();
		return CustomerResponse.from(service.decideKyc(id, body.status(), actorId, body.reason().strip()));
	}

}
