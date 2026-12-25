package ua.kite.bank.customers.internal;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import ua.kite.bank.customers.AccessStatus;
import ua.kite.bank.customers.KycStatus;
import ua.kite.bank.shared.DomainException;

@Entity
@Table(schema = "customers", name = "customer")
class Customer {

	@Id
	private UUID id;

	/** Завжди в нижньому регістрі: email унікальний незалежно від регістру (CA-1). */
	private String email;

	private String firstName;

	private String lastName;

	private String phone;

	private LocalDate birthDate;

	@Enumerated(EnumType.STRING)
	private KycStatus kycStatus;

	@Enumerated(EnumType.STRING)
	private AccessStatus accessStatus;

	private Instant registeredAt;

	/** Оптимістичне блокування: два оператори не вирішать KYC одночасно. Для Spring Data null = новий рядок. */
	@Version
	private Long version;

	protected Customer() {
	}

	Customer(UUID id, String email, String firstName, String lastName, String phone, LocalDate birthDate,
			Instant registeredAt) {
		this.id = id;
		this.email = email.strip().toLowerCase(Locale.ROOT);
		this.firstName = firstName.strip();
		this.lastName = lastName.strip();
		this.phone = phone;
		this.birthDate = birthDate;
		this.kycStatus = KycStatus.PENDING;
		this.accessStatus = AccessStatus.ACTIVE;
		this.registeredAt = registeredAt;
	}

	/** {@code null} — поле не змінюється. */
	void updateProfile(String firstName, String lastName, String phone) {
		if (firstName != null) {
			this.firstName = firstName.strip();
		}
		if (lastName != null) {
			this.lastName = lastName.strip();
		}
		if (phone != null) {
			this.phone = phone;
		}
	}

	void decideKyc(KycStatus decision) {
		if (kycStatus != KycStatus.PENDING) {
			throw new DomainException.Conflict("Рішення щодо KYC уже ухвалено, змінити його не можна");
		}
		if (decision == KycStatus.PENDING) {
			throw new IllegalArgumentException("PENDING — не рішення");
		}
		kycStatus = decision;
	}

	UUID getId() {
		return id;
	}

	String getEmail() {
		return email;
	}

	String getFirstName() {
		return firstName;
	}

	String getLastName() {
		return lastName;
	}

	String getPhone() {
		return phone;
	}

	LocalDate getBirthDate() {
		return birthDate;
	}

	KycStatus getKycStatus() {
		return kycStatus;
	}

	AccessStatus getAccessStatus() {
		return accessStatus;
	}

	Instant getRegisteredAt() {
		return registeredAt;
	}

}
