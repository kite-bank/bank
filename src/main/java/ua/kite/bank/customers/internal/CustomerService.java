package ua.kite.bank.customers.internal;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import jakarta.persistence.criteria.Predicate;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ua.kite.bank.customers.AccessStatus;
import ua.kite.bank.customers.KycChanged;
import ua.kite.bank.customers.KycStatus;
import ua.kite.bank.shared.DomainException;

@Service
@Transactional(readOnly = true)
class CustomerService {

	private final CustomerRepository customers;

	private final ApplicationEventPublisher events;

	CustomerService(CustomerRepository customers, ApplicationEventPublisher events) {
		this.customers = customers;
		this.events = events;
	}

	Customer get(UUID id) {
		return customers.findById(id).orElseThrow(() -> new DomainException.NotFound("Клієнта не знайдено"));
	}

	Page<Customer> search(String query, KycStatus kyc, AccessStatus access, int page, int size) {
		// id — щоб порядок був однозначним і рядки не «стрибали» між сторінками.
		Sort sort = Sort.by(Sort.Direction.DESC, "registeredAt").and(Sort.by("id"));
		return customers.findAll(matching(query, kyc, access), PageRequest.of(page, size, sort));
	}

	@Transactional
	Customer updateProfile(UUID id, String firstName, String lastName, String phone) {
		Customer customer = get(id);
		customer.updateProfile(firstName, lastName, phone);
		try {
			return customers.saveAndFlush(customer);
		}
		// Унікальність перевіряє індекс, а не exists() перед записом: так немає гонки. Інших
		// обмежень, які може порушити оновлення профілю, в таблиці немає.
		catch (DataIntegrityViolationException e) {
			throw new DomainException.Conflict("Цей телефон уже використовує інший клієнт");
		}
	}

	@Transactional
	Customer decideKyc(UUID id, KycStatus decision, UUID actorId, String reason) {
		Customer customer = get(id);
		KycStatus before = customer.getKycStatus();
		customer.decideKyc(decision);
		flush(customer);
		events.publishEvent(new KycChanged(id, before, decision, actorId, reason, Instant.now()));
		return customer;
	}

	private void flush(Customer customer) {
		try {
			customers.saveAndFlush(customer);
		}
		catch (OptimisticLockingFailureException e) {
			throw new DomainException.Conflict("Дані клієнта щойно змінив хтось інший. Оновіть сторінку");
		}
	}

	private static Specification<Customer> matching(String query, KycStatus kyc, AccessStatus access) {
		return (root, _, cb) -> {
			List<Predicate> all = new ArrayList<>();
			if (kyc != null) {
				all.add(cb.equal(root.get("kycStatus"), kyc));
			}
			if (access != null) {
				all.add(cb.equal(root.get("accessStatus"), access));
			}
			if (query != null && !query.isBlank()) {
				String pattern = "%" + escapeLike(query.strip().toLowerCase(Locale.ROOT)) + "%";
				var fullName = cb.concat(cb.concat(root.<String>get("firstName"), " "), root.get("lastName"));
				all.add(cb.or(
						cb.like(cb.lower(fullName), pattern, '\\'),
						cb.like(root.get("email"), pattern, '\\'),
						cb.like(root.get("phone"), pattern, '\\')));
			}
			return cb.and(all.toArray(Predicate[]::new));
		};
	}

	/** «_» і «%» у запиті — звичайні символи, а не шаблон. */
	private static String escapeLike(String text) {
		return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
	}

}
