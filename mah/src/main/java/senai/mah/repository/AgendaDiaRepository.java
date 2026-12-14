package senai.mah.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import senai.mah.entity.AgendaDia;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AgendaDiaRepository extends JpaRepository<AgendaDia, LocalDate> {
	@Modifying
	@Query(value = "INSERT INTO agenda_dias (data_agenda, bloqueada) VALUES (:data, FALSE) ON DUPLICATE KEY UPDATE data_agenda = VALUES(data_agenda)", nativeQuery = true)
	void criarSeAusente(@Param("data") LocalDate data);
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select a from AgendaDia a where a.data = :data")
	Optional<AgendaDia> buscarParaAtualizacao(@Param("data") LocalDate data);
	List<AgendaDia> findAllByDataBetweenOrderByData(LocalDate inicio, LocalDate fim);
	boolean existsByDataAndBloqueadaTrue(LocalDate data);
}
