package senai.mah.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import senai.mah.entity.Pedido;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
	Optional<Pedido> findByCodigo(String codigo);
	boolean existsByCodigo(String codigo);
	List<Pedido> findAllByTelefoneNormalizadoOrderByCriadoEmDesc(String telefoneNormalizado);
	long countByDataDesejada(LocalDate dataDesejada);
	List<Pedido> findAllByOrderByCriadoEmDesc();
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select p from Pedido p where p.dataDesejada = :data order by p.id")
	List<Pedido> findAllByDataDesejadaForUpdate(@Param("data") LocalDate data);
}
