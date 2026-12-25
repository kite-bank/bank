package ua.kite.bank.transfers.internal;

import org.springframework.data.jpa.repository.JpaRepository;

interface TariffRepository extends JpaRepository<Tariff, Short> {
}
