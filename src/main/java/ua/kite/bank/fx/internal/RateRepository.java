package ua.kite.bank.fx.internal;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface RateRepository extends JpaRepository<Rate, UUID> {

	/** Найсвіжіший курс кожної пари: {@code distinct on} бере перший рядок групи й іде по індексу. */
	@Query(value = """
			select distinct on (from_currency, to_currency) *
			from fx.rate
			order by from_currency, to_currency, fetched_at desc
			""", nativeQuery = true)
	List<Rate> findLatest();

}
